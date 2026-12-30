"""Parcours réel de la sauvegarde sur un émulateur Android (lancé par GitHub Actions).

Vérifie que : la mise à jour depuis la version publiée garde toutes les données ; la copie de nuit est chiffrée,
tourne en tâche de fond et ne garde que trois jours ; les copies survivent à une désinstallation ; un mot de passe
faux, un fichier abîmé ou une coupure ne font rien perdre ; la restauration rend exactement les mêmes données.

Usage : python3 sauvegarde.py ANCIEN.apk NOUVEAU.apk
Les données et le mot de passe sont inventés pour le test.
"""
import re
import secrets
import sqlite3
import subprocess
import sys
import tempfile
import time
import xml.etree.ElementTree as ET
from pathlib import Path

APP = "app.sentier"
DATA = f"/data/data/{APP}"
DB = f"{DATA}/databases/sentier.db"
PREFS = f"{DATA}/files/datastore/reglages.preferences_pb"
FOLDER = "/sdcard/Documents/Défi du Jour"
PASSWORD = "essai-" + secrets.token_hex(8)
TMP = Path(tempfile.mkdtemp())
TABLES = ["task_list", "task", "habit", "habit_log", "habit_note", "mood", "daily_steps", "game_event", "reward", "reward_purchase"]


def adb(*args, check=True):
    r = subprocess.run(["adb", *args], capture_output=True, timeout=120)
    if check and r.returncode != 0:
        raise RuntimeError(f"adb {args}: {r.stderr.decode()} {r.stdout.decode()}")
    return r.stdout


def sh(command, check=True):
    return adb("shell", command, check=check).decode(errors="replace").strip()


def step(text):
    print(f"\n== {text}", flush=True)


# --- Écran -------------------------------------------------------------------------------------------------

def nodes():
    for _ in range(8):
        sh("uiautomator dump /sdcard/ecran.xml", check=False)
        raw = adb("exec-out", "cat", "/sdcard/ecran.xml", check=False)
        try:
            return list(ET.fromstring(raw).iter("node"))
        except ET.ParseError:
            time.sleep(1)
    raise RuntimeError("écran illisible")


def find(*texts, exact=False):
    for n in nodes():
        for value in (n.get("text", ""), n.get("content-desc", "")):
            for t in texts:
                if value and (value.lower() == t.lower() if exact else t.lower() in value.lower()):
                    return n
    return None


def wait(*texts, timeout=60, exact=False, scroll=False):
    end = time.time() + timeout
    tries = 0
    while time.time() < end:
        n = find(*texts, exact=exact)
        if n is not None:
            return n
        # Félicitations (niveau, badge, trésor…) : elles recouvrent l'écran, on les ferme comme le ferait quelqu'un.
        party = find("Génial !", "Super !", exact=True)
        if party is not None:
            press(party)
            continue
        if scroll:
            down = tries % 8 < 4
            sh(f"input swipe 160 {450 if down else 250} 160 {250 if down else 450} 300")
        tries += 1
        time.sleep(1)
    visible = [n.get("text") or n.get("content-desc") for n in nodes()]
    raise AssertionError(f"« {texts} » introuvable. À l'écran : {[v for v in visible if v]}")


def center(n):
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds")))
    return f"{(x1 + x2) // 2} {(y1 + y2) // 2}"


def press(n):
    sh(f"input tap {center(n)}")
    time.sleep(1)


def tap(*texts, **kw):
    press(wait(*texts, **kw))


def tap_switch():
    switch = next((n for n in nodes() if n.get("checkable") == "true"), None)
    if switch is None:
        raise AssertionError("interrupteur introuvable")
    press(switch)


def describe():
    """L'écran en texte, pour comprendre un échec depuis le journal (données inventées, rien de privé)."""
    print("\nÉcran au moment de l'échec :", sh("dumpsys activity activities | grep -m1 ResumedActivity", check=False))
    for n in nodes():
        label = n.get("text") or n.get("content-desc")
        if label or n.get("checkable") == "true":
            print("  ", n.get("bounds"), n.get("class"), "| cochable" if n.get("checkable") == "true" else "", "|", label)
    print(adb("logcat", "-d", "-b", "crash", check=False).decode(errors="replace")[-4000:], flush=True)


def fill(label, text):
    tap(label, exact=True, scroll=True)
    sh(f"input text '{text}'")
    if "mInputShown=true" in sh("dumpsys input_method | grep mInputShown", check=False):
        sh("input keyevent 4")
    time.sleep(1)


def open_app(screen=None):
    extra = f" --es app.sentier.OUVRIR {screen}" if screen else ""
    sh(f"am start -W -n {APP}/.MainActivity{extra}")
    time.sleep(3)


def stop():
    sh(f"am force-stop {APP}")
    time.sleep(1)


# --- Données -----------------------------------------------------------------------------------------------

def pull_db():
    """Copie la base (et son journal) sur la machine, sans toucher à celle du téléphone."""
    where = Path(tempfile.mkdtemp(dir=TMP))
    for suffix in ("", "-wal"):
        raw = adb("exec-out", f"cat {DB}{suffix} 2>/dev/null", check=False)
        if raw:
            (where / f"base.db{suffix}").write_bytes(raw)
    return where / "base.db"


def snapshot():
    c = sqlite3.connect(pull_db())
    c.row_factory = sqlite3.Row
    # Par nom de colonne : l'ordre des colonnes n'est pas le même après une migration ou une installation neuve.
    out = {t: sorted(repr(sorted(dict(r).items())) for r in c.execute(f"SELECT * FROM {t}")) for t in TABLES}
    c.close()
    return out


def change_db(statements):
    local = pull_db()
    c = sqlite3.connect(local)
    for sql, args in statements:
        c.execute(sql, args)
    c.commit()
    c.execute("PRAGMA wal_checkpoint(TRUNCATE)")
    c.close()
    owner = sh(f"stat -c %u:%g {DATA}")
    adb("push", str(local), "/data/local/tmp/base.db")
    sh(f"rm -f {DB}-wal {DB}-shm; cp /data/local/tmp/base.db {DB}; chown {owner} {DB}; restorecon {DB}; rm /data/local/tmp/base.db")


def add_settings(texts=(), flags=()):
    """Ajoute des réglages au fichier DataStore (un dictionnaire Protocol Buffers : ajouter à la fin suffit)."""
    def field(number, raw):
        return bytes([number << 3 | 2, len(raw)]) + raw
    raw = adb("exec-out", f"cat {PREFS} 2>/dev/null", check=False)
    for key, value in texts:
        raw += field(1, field(1, key.encode()) + field(2, field(5, value.encode())))
    for key in flags:
        raw += field(1, field(1, key.encode()) + field(2, b"\x08\x01"))
    (TMP / "prefs").write_bytes(raw)
    owner = sh(f"stat -c %u:%g {DATA}")
    adb("push", str(TMP / "prefs"), "/data/local/tmp/prefs")
    folder = PREFS.rsplit("/", 1)[0]
    sh(f"mkdir -p {folder}; cp /data/local/tmp/prefs {PREFS}; chown -R {owner} {DATA}/files; restorecon -R {DATA}/files; rm /data/local/tmp/prefs")


def settings_contain(text):
    return text.encode() in adb("exec-out", f"cat {PREFS}")


def copies():
    return sorted(n for n in sh(f"ls '{FOLDER}'", check=False).splitlines() if n)


def seed():
    day = int(time.time() // 86400)
    now = int(time.time() * 1000)
    rows = [
        ("INSERT INTO task_list (id, name, color, position) VALUES (50, 'Projet été ☀', 4281236827, 3)", ()),
        ("INSERT INTO habit (id, name, color, icon, type, target, unit, freq_num, freq_den, difficulty, position, archived, created_day, reminder_minute, weekdays) "
         "VALUES (70, 'Boire de l''eau', 4281236827, 'water', 1, 8.0, 'verres', 1, 1, 1, 0, 0, ?, 570, 31)", (day - 90,)),
        ("INSERT INTO habit_note (habit_id, day, text, updated_at) VALUES (70, ?, 'Note « privée » : ça aide', ?)", (day, now)),
        ("INSERT INTO reward (id, name, cost, icon, position) VALUES (80, 'Un café en terrasse', 25, 'gift', 9)", ()),
        ("INSERT INTO reward_purchase (reward_id, name, icon, cost, day, created_at) VALUES (80, 'Un café en terrasse', 'gift', 25, ?, ?)", (day - 1, now)),
    ]
    for i in range(300):
        rows.append((
            "INSERT INTO task (id, title, notes, list_id, priority, difficulty, due_day, repeat_from_completion, completion_count, created_at, position) "
            "VALUES (?, ?, ?, 50, ?, 1, ?, 0, 0, ?, ?)", (1000 + i, f"Dentiste {i} é", "détail" * (i % 5), i % 4, day + 30 + i, now, i)))
    for i in range(90):
        rows += [
            ("INSERT INTO habit_log (habit_id, day, value) VALUES (70, ?, ?)", (day - i, 5.5 + i % 4)),
            ("INSERT INTO mood (day, level, updated_at) VALUES (?, ?, ?)", (day - i, 1 + i % 5, now)),
            ("INSERT OR REPLACE INTO daily_steps (day, steps) VALUES (?, ?)", (day - i, 4000 + 37 * i)),
            ("INSERT INTO game_event (kind, ref_id, day, xp, gold, created_at) VALUES (2, 70, ?, 10, 2, ?)", (day - i, now)),
        ]
    change_db(rows)
    add_settings([("companion_name", "Pixel"), ("routine_morning", "70")], ["onboarded"])


def same(before, after, what):
    for t in TABLES:
        assert before[t] == after[t], f"{what} : la table {t} a changé ({len(before[t])} lignes avant, {len(after[t])} après)"
    print(f"   {what} : {sum(map(len, after.values()))} lignes identiques", flush=True)


def pick_file(name):
    open_app("sauvegarde")
    tap("Restaurer une copie", scroll=True)
    time.sleep(3)
    # Selon le téléphone, le sélecteur s'ouvre sur Documents ou déjà dans le bon dossier.
    if find(name) is None and find("Défi du Jour") is not None:
        tap("Défi du Jour", timeout=30)
        time.sleep(2)
    tap(name, timeout=40, exact=True, scroll=True)  # Exact : « Preview the file … » ouvrirait un aperçu.
    wait("Mot de passe de cette copie")


def run_night_job():
    """Avance l'horloge d'un jour et demande à Android de lancer les tâches de fond, appli fermée."""
    sh("input keyevent 3")
    sh(f"am kill {APP}")
    sh("settings put global auto_time 0")
    sh(f"date @{int(time.time()) + 86400 + 3600}")
    dump = sh(f"dumpsys jobscheduler {APP}")
    ids = set(re.findall(r"u0a\d+/(\d+)", dump))
    if not ids:
        print(dump[:6000])
        raise AssertionError("aucune tâche de fond programmée")
    for i in ids:
        for namespace in ("-n androidx.work.systemjobscheduler ", ""):
            print("  ", i, sh(f"cmd jobscheduler run -f {namespace}{APP} {i} 2>&1", check=False))


def main(old, new):
    adb("root")
    adb("wait-for-device")
    time.sleep(3)
    adb("logcat", "-c", check=False)

    step("Mise à jour depuis la version publiée")
    adb("uninstall", APP, check=False)
    adb("install", old)
    open_app()
    stop()
    seed()
    open_app()
    stop()
    before = snapshot()
    assert len(before["task"]) >= 300
    adb("install", "-r", new)
    open_app()
    stop()
    same(before, snapshot(), "Mise à jour")
    assert settings_contain("Pixel")

    step("Choix du mot de passe et du dossier, première copie")
    open_app("sauvegarde")
    wait("Aucune copie réussie")
    tap_switch()
    wait("Choisis un mot de passe")
    fill("Mot de passe", PASSWORD)
    fill("Encore une fois", PASSWORD)
    tap("J'ai noté mon mot de passe", scroll=True)
    tap("Valider", exact=True)
    tap("Use this folder", timeout=60)
    tap("Allow", exact=True, timeout=30)
    # Android 13 et plus : autorisation des notifications, demandée une fois la copie en place.
    time.sleep(5)
    if find("send you notifications") is not None:
        tap("Allow", exact=True)
    wait("Copie chiffrée enregistrée")
    wait("Dernière copie réussie")
    files = copies()
    assert len(files) == 1 and files[0].endswith(".ddj"), files
    raw = adb("exec-out", f"cat '{FOLDER}/{files[0]}'")
    assert raw.startswith(b"DEFIJOUR\x01") and b"Dentiste" not in raw and b"task" not in raw
    first = files[0]
    print(f"   {first} : {len(raw)} octets, chiffrés")

    step("Trois jours gardés, le reste effacé, les autres fichiers intacts")
    for old_day in ("2020-01-01", "2020-01-02", "2020-01-03"):
        sh(f"cp '{FOLDER}/{first}' '{FOLDER}/defi-du-jour-{old_day}-020000.ddj'")
    sh(f"echo perso > '{FOLDER}/mes notes.txt'")
    tap("Sauvegarder maintenant", scroll=True)
    end = time.time() + 40
    while time.time() < end and (first in copies() or any("partiel" in n for n in copies())):
        time.sleep(2)
    files = copies()
    assert len(files) == 4 and "mes notes.txt" in files and "defi-du-jour-2020-01-01-020000.ddj" not in files and first not in files, files

    step("Copie de nuit en tâche de fond, appli fermée")
    kept = set(files)
    run_night_job()
    end = time.time() + 90
    while time.time() < end and not set(copies()) - kept:
        time.sleep(3)
    night = sorted(set(copies()) - kept)
    assert len(night) == 1 and night[0].endswith(".ddj"), copies()
    print(f"   {night[0]}")

    step("Envoi : la feuille de partage d'Android s'ouvre")
    open_app("sauvegarde")
    tap("Envoyer vers Proton Drive", scroll=True)
    time.sleep(8)
    assert "ChooserActivity" in sh("dumpsys activity activities"), "partage non ouvert"
    sh("input keyevent 4")
    stop()

    step("Désinstallation : les copies restent")
    before = snapshot()
    listing = copies()
    adb("uninstall", APP)
    assert copies() == listing, copies()
    adb("install", new)
    open_app()
    stop()
    add_settings(flags=["onboarded"])
    change_db([("INSERT INTO task_list (id, name, color, position) VALUES (900, 'À garder', 1, 9)", ())])
    fresh = snapshot()
    assert fresh != before

    step("Mot de passe faux : rien ne change")
    pick_file(night[0])
    fill("Mot de passe", "mauvais-mot-de-passe")
    tap("Ouvrir", exact=True)
    wait("Mot de passe faux")
    tap("Annuler", exact=True)
    stop()
    same(fresh, snapshot(), "Mot de passe faux")

    step("Fichier abîmé : rien ne change")
    raw = bytearray(adb("exec-out", f"cat '{FOLDER}/{night[0]}'"))
    raw[len(raw) // 2] ^= 1
    (TMP / "abime.ddj").write_bytes(raw)
    adb("push", str(TMP / "abime.ddj"), f"{FOLDER}/abime.ddj")
    pick_file("abime.ddj")
    fill("Mot de passe", PASSWORD)
    tap("Ouvrir", exact=True)
    wait("fichier abîmé")
    stop()
    same(fresh, snapshot(), "Fichier abîmé")

    step("Restauration coupée net : tout l'ancien ou tout le nouveau, jamais un mélange")
    for delay in (0.0, 0.05, 0.15):
        pick_file(night[0])
        fill("Mot de passe", PASSWORD)
        tap("Ouvrir", exact=True)
        where = center(wait("Tout remplacer", exact=True))
        pid = sh(f"pidof {APP}")
        sh(f"input tap {where}; sleep {delay}; kill -9 {pid}", check=False)
        time.sleep(1)
        open_app()
        stop()
        now = snapshot()
        assert now in (fresh, before), f"mélange après une coupure à {delay} s"
        assert settings_contain("Pixel") == (now == before), "réglages et données ne vont pas ensemble"
        print(f"   coupure à {delay} s : {'restauré' if now == before else 'inchangé'}")

    step("Bonne restauration : toutes les données reviennent")
    pick_file(night[0])
    fill("Mot de passe", PASSWORD)
    tap("Ouvrir", exact=True)
    tap("Tout remplacer", exact=True)
    wait("Données restaurées")
    stop()
    same(before, snapshot(), "Restauration")
    assert settings_contain("Pixel") and settings_contain("routine_morning")

    crash = adb("logcat", "-d", "-b", "crash").decode(errors="replace")
    assert APP not in crash, crash
    logs = adb("logcat", "-d").decode(errors="replace")
    assert PASSWORD not in logs, "le mot de passe apparaît dans les journaux"
    print("\nTout est bon.")


if __name__ == "__main__":
    try:
        main(*sys.argv[1:3])
    except BaseException:
        try:
            describe()
        except Exception as e:  # Ne doit pas cacher l'échec d'origine.
            print("écran illisible :", e)
        Path("e2e").mkdir(exist_ok=True)
        subprocess.run("adb exec-out screencap -p > e2e/ecran.png; adb exec-out cat /sdcard/ecran.xml > e2e/ecran.xml; adb logcat -d > e2e/logcat.txt", shell=True)
        raise
