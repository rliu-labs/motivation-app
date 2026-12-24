/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

/** Les familles de récompenses de l'appli, achetées avec l'or. */
enum class CosmeticKind { THEME, AVATAR, CONFETTI, ACCESSORY }

/**
 * Une récompense de l'appli. [id] est stocké dans le journal du jeu (ref_id de l'achat) : il ne change jamais.
 * [color] est la couleur de l'aperçu (et la couleur principale d'un thème) ; [icon] un nom de GameIcons.
 * Les articles de prix 0 sont offerts dès le départ.
 */
data class Cosmetic(
    val id: Int,
    val key: String,
    val kind: CosmeticKind,
    val name: String,
    val cost: Int,
    val color: Long,
    val icon: String = "star",
)

object Cosmetics {
    val all: List<Cosmetic> by lazy {
        listOf(
            // Thèmes de couleurs. Le premier garde les couleurs d'origine (celles du téléphone si possible).
            Cosmetic(100, "theme_default", CosmeticKind.THEME, tr("Défi du Jour", "Défi du Jour"), 0, 0xFF2E7D5B),
            Cosmetic(101, "theme_ocean", CosmeticKind.THEME, tr("Océan", "Ocean"), 60, 0xFF1E6FA8),
            Cosmetic(102, "theme_sunset", CosmeticKind.THEME, tr("Coucher de soleil", "Sunset"), 60, 0xFFD9622B),
            Cosmetic(103, "theme_lavender", CosmeticKind.THEME, tr("Lavande", "Lavender"), 80, 0xFF7B5EA7),
            Cosmetic(104, "theme_cherry", CosmeticKind.THEME, tr("Cerisier", "Cherry blossom"), 80, 0xFFC2457A),
            // Icônes de profil, montrées à côté du niveau.
            Cosmetic(200, "avatar_default", CosmeticKind.AVATAR, tr("Étoile", "Star"), 0, 0xFFE0A100, "star"),
            Cosmetic(201, "avatar_rocket", CosmeticKind.AVATAR, tr("Fusée", "Rocket"), 40, 0xFF5C6BC0, "rocket"),
            Cosmetic(202, "avatar_fire", CosmeticKind.AVATAR, tr("Flamme", "Flame"), 40, 0xFFF4511E, "fire"),
            Cosmetic(203, "avatar_trophy", CosmeticKind.AVATAR, tr("Trophée", "Trophy"), 50, 0xFFE0A100, "trophy"),
            Cosmetic(204, "avatar_moon", CosmeticKind.AVATAR, tr("Lune", "Moon"), 50, 0xFF5E6FA8, "moon"),
            Cosmetic(205, "avatar_leaf", CosmeticKind.AVATAR, tr("Feuille", "Leaf"), 50, 0xFF2E7D5B, "leaf"),
            // Effets de confettis.
            Cosmetic(300, "confetti_default", CosmeticKind.CONFETTI, tr("Classique", "Classic"), 0, 0xFF2E7D5B),
            Cosmetic(301, "confetti_gold", CosmeticKind.CONFETTI, tr("Pluie d'or", "Golden rain"), 50, 0xFFE0A100),
            Cosmetic(302, "confetti_pastel", CosmeticKind.CONFETTI, tr("Pastel", "Pastel"), 70, 0xFFF48FB1),
            Cosmetic(303, "confetti_party", CosmeticKind.CONFETTI, tr("Feu d'artifice", "Fireworks"), 100, 0xFFAB47BC),
            // Accessoires du compagnon.
            Cosmetic(400, "accessory_none", CosmeticKind.ACCESSORY, tr("Au naturel", "Just as is"), 0, 0xFF8D8D8D),
            Cosmetic(401, "accessory_bowtie", CosmeticKind.ACCESSORY, tr("Nœud papillon", "Bow tie"), 30, 0xFFD32F2F),
            Cosmetic(402, "accessory_flower", CosmeticKind.ACCESSORY, tr("Fleur", "Flower"), 40, 0xFFEC407A),
            Cosmetic(403, "accessory_glasses", CosmeticKind.ACCESSORY, tr("Lunettes", "Glasses"), 60, 0xFF37474F),
            Cosmetic(404, "accessory_scarf", CosmeticKind.ACCESSORY, tr("Écharpe", "Scarf"), 80, 0xFF1E88E5),
            Cosmetic(405, "accessory_cap", CosmeticKind.ACCESSORY, tr("Casquette", "Cap"), 120, 0xFF2E7D5B),
        )
    }

    fun of(kind: CosmeticKind): List<Cosmetic> = all.filter { it.kind == kind }

    fun byKey(key: String?): Cosmetic? = all.firstOrNull { it.key == key }

    fun byId(id: Long): Cosmetic? = all.firstOrNull { it.id.toLong() == id }

    fun default(kind: CosmeticKind): Cosmetic = all.first { it.kind == kind && it.cost == 0 }

    /** Palette des confettis de chaque effet (couleurs ARGB). */
    fun confettiColors(key: String): List<Long> = when (key) {
        "confetti_gold" -> listOf(0xFFE0A100, 0xFFFFC107, 0xFFFFD54F, 0xFFFF8F00, 0xFFFFE082)
        "confetti_pastel" -> listOf(0xFFF48FB1, 0xFF90CAF9, 0xFFA5D6A7, 0xFFFFCC80, 0xFFCE93D8)
        "confetti_party" -> listOf(0xFFEF5350, 0xFF42A5F5, 0xFFFFEB3B, 0xFF66BB6A, 0xFFAB47BC, 0xFFFF9800, 0xFFFFFFFF)
        else -> listOf(0xFF2E7D5B, 0xFFE0A100, 0xFFEF5350, 0xFF42A5F5, 0xFFAB47BC, 0xFF26A69A, 0xFFFF9800)
    }
}

/** Ce que l'utilisateur a équipé (les valeurs par défaut sont toujours possibles). */
data class Equipped(
    val theme: Cosmetic = Cosmetics.default(CosmeticKind.THEME),
    val avatar: Cosmetic = Cosmetics.default(CosmeticKind.AVATAR),
    val confetti: Cosmetic = Cosmetics.default(CosmeticKind.CONFETTI),
    val accessory: Cosmetic = Cosmetics.default(CosmeticKind.ACCESSORY),
)
