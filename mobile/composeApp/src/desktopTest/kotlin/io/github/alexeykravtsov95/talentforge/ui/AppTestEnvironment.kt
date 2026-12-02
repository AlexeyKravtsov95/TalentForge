package io.github.alexeykravtsov95.talentforge.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.alexeykravtsov95.talentforge.data.builds.BuildClock
import io.github.alexeykravtsov95.talentforge.data.builds.BuildLibraryReadException
import io.github.alexeykravtsov95.talentforge.data.builds.BuildLibraryStorage
import io.github.alexeykravtsov95.talentforge.data.builds.BuildLibraryWriteException
import io.github.alexeykravtsov95.talentforge.data.builds.LocalBuildIdGenerator
import io.github.alexeykravtsov95.talentforge.ui.tree.TALENT_TREE_HEADER_TITLE_TAG

internal fun SemanticsNodeInteractionsProvider.onAllEditorTitles(title: String) =
    onAllNodes(hasTestTag(TALENT_TREE_HEADER_TITLE_TAG) and hasText(title), useUnmergedTree = true)

internal fun SemanticsNodeInteractionsProvider.performTalentHistoryAction(
    label: String,
    menuLabel: String = "open build actions",
) {
    if (onAllNodesWithContentDescription(label).fetchSemanticsNodes().isNotEmpty()) {
        onNodeWithContentDescription(label).performClick()
    } else {
        onNodeWithContentDescription(menuLabel).performClick()
        onNodeWithText(label).performClick()
    }
}

internal fun SemanticsNodeInteractionsProvider.assertCompactHistoryActionEnabled(label: String, enabled: Boolean) {
    onNodeWithContentDescription("open build actions").performClick()
    val action = onNodeWithText(label)
    if (enabled) action.assertIsEnabled() else action.assertIsNotEnabled()
    onNode(SemanticsMatcher("close build actions") {
        it.config.getOrNull(SemanticsActions.OnClick)?.label == "close build actions"
    }).performClick()
}

/**
 * Deterministic desktop-test doubles for the M5.1 app environment: an
 * in-memory storage shared across "app instances" (the restart tests) with
 * controllable failures, a fixed/advancing clock and sequential ids.
 */
class FakeBuildLibraryStorage(
    var payload: String? = null,
    var failReads: Boolean = false,
    var failWrites: Boolean = false,
    /** Artificial write latency, so tests can hold an autosave flush in flight. */
    var writeDelayMillis: Long = 0,
) : BuildLibraryStorage {

    var writeCount: Int = 0
        private set

    override fun read(): String? {
        if (failReads) throw BuildLibraryReadException("injected read failure")
        return payload
    }

    override fun write(payload: String) {
        if (failWrites) throw BuildLibraryWriteException("injected write failure")
        if (writeDelayMillis > 0) Thread.sleep(writeDelayMillis)
        this.payload = payload
        writeCount += 1
    }
}

class FixedClock(startMillis: Long = 1_000L) : BuildClock {
    private var now: Long = startMillis

    fun advanceBy(millis: Long) {
        now += millis
    }

    override fun nowMillis(): Long = now
}

class SequentialIds : LocalBuildIdGenerator {
    private var next: Int = 0

    override fun next(): String = "local-${++next}"
}
