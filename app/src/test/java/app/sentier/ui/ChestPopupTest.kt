package app.sentier.ui

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.runtime.mutableStateOf
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.sentier.domain.ChestKind
import app.sentier.domain.ChestReward
import app.sentier.domain.GameRules
import app.sentier.ui.celebrate.ChestPopup
import app.sentier.ui.celebrate.ChestPopupDialog
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Le popup du coffre annonce le bon gain, pour chacun des quatre types. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class ChestPopupTest {

    @get:Rule
    val rule = createComposeRule()

    private val shown = mutableStateOf<ChestPopup?>(null)
    private var dismissed = 0

    private fun popup(kind: ChestKind, xp: Int, gold: Int) =
        ChestPopup(ChestReward(kind, xp, gold), gold = 954, level = GameRules.levelOf(120), freezes = 2)

    @Test
    fun eachRewardIsAnnounced() {
        rule.setContent { shown.value?.let { ChestPopupDialog(it, onDismiss = { dismissed++ }) } }
        val cases = listOf(
            popup(ChestKind.GOLD, 0, 23) to listOf("+23 or", "Solde : 954 or"),
            popup(ChestKind.XP, 32, 0) to listOf("+32 XP", "Niveau 2"),
            popup(ChestKind.BOTH, 25, 25) to listOf("Gros coffre !", "+25 XP", "+25 or", "JACKPOT"),
            popup(ChestKind.FREEZE, 0, 0) to listOf("Gel de série !", "Gels en réserve : 2 / 2", "★ RARE ★"),
        )
        for ((value, texts) in cases) {
            shown.value = value
            rule.waitForIdle()
            texts.forEach { assertEquals(it, 1, rule.onAllNodes(hasText(it)).fetchSemanticsNodes().size) }
        }
        rule.onNodeWithText("Génial !").performClick()
        assertEquals(1, dismissed)
    }
}
