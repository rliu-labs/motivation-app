/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

/** Une routine : un enchaînement d'habitudes à faire d'une traite, le matin ou le soir. */
enum class RoutineKind(val emoji: String) {
    MORNING("🌅"), EVENING("🌙");

    val title: String get() = if (this == MORNING) tr("Routine du matin", "Morning routine") else tr("Routine du soir", "Evening routine")
}
