package io.github.alexeykravtsov95.talentforge.ui.tree

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.alexeykravtsov95.talentforge.data.ClassToken
import io.github.alexeykravtsov95.talentforge.data.builds.LocalBuildRepository
import io.github.alexeykravtsov95.talentforge.ui.ShellCopy
import io.github.alexeykravtsov95.talentforge.ui.lang.AppLanguage
import io.github.alexeykravtsov95.talentforge.ui.lang.AppLanguageRule
import io.github.alexeykravtsov95.talentforge.ui.library.buildDisplayTitle
import io.github.alexeykravtsov95.talentforge.ui.theme.TalentForgeTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule

@OptIn(ExperimentalTestApi::class)
class TalentTreeHeaderLayoutUiTest {

    @get:Rule val language = AppLanguageRule()

    @Test
    fun toolbarKeepsItsControlsAndCounterAtPhoneAndTabletWidths() {
        val windows = listOf(
            320 to 568, 360 to 740, 390 to 844, 412 to 915,
            568 to 320, 599 to 800, 600 to 800, 915 to 412, 1280 to 800,
        )
        for (locale in AppLanguage.entries) {
            language.language = locale
            val copy = ShellCopy.of(locale)
            val labels = EditorCopy.of(locale)
            for ((width, height) in windows) {
                val wide = width >= 600
                for (scale in listOf(1f, 1.3f, 2f)) {
                    val tokens = copy.unnamedTitles.keys.toList()
                    var token by mutableStateOf(tokens.first())
                    var name by mutableStateOf<String?>(null)
                    var spent by mutableStateOf(51)
                    runDesktopComposeUiTest(width = width, height = height) {
                        setContent {
                            CompositionLocalProvider(LocalDensity provides Density(1f, scale)) {
                                TalentForgeTheme {
                                    val tabs = if (wide && width > height && height < 600) {
                                        talentTreeLandscapeTabs(width.toFloat(), scale, tabCount = 3)
                                    } else {
                                        null
                                    }
                                    TalentTreeHeaderBar(
                                        title = buildDisplayTitle(name, ClassToken(token), copy.className(token)),
                                        isDraft = name == null,
                                        spentPoints = spent,
                                        pointBudget = 51,
                                        showHistoryInHeader = wide,
                                        canUndo = true,
                                        canRedo = true,
                                        onBack = {},
                                        modifier = Modifier.testTag("toolbar"),
                                        onUndo = {},
                                        onRedo = {},
                                        onOpenBuildActions = {},
                                        onNameDraft = if (name == null) ({}) else null,
                                        tabs = if (tabs?.placement == TalentTreeLandscapeTabsPlacement.IN_HEADER) ({}) else null,
                                        tabsWidth = (tabs?.tabsWidthDp ?: 0f).dp,
                                    )
                                }
                            }
                        }

                        val title = onNodeWithTag(TALENT_TREE_HEADER_TITLE_TAG, useUnmergedTree = true)
                        val points = onNodeWithTag(TALENT_TREE_HEADER_POINTS_TAG, useUnmergedTree = true)
                        val window = "$locale ${width}x$height at $scale"
                        val toolbar = onNodeWithTag("toolbar")
                        val back = onNodeWithContentDescription(labels.goBack)
                        val menu = onNodeWithContentDescription(labels.buildActionsOpen)
                        for (classToken in tokens) {
                            runOnIdle { token = classToken }
                            val where = "$window $classToken"
                            val titleLayout = title.textLayout()
                            assertEquals(copy.unnamedTitle(classToken), titleLayout.layoutInput.text.text, where)
                            if (wide || (width > 320 && scale == 1f)) {
                                titleLayout.assertFullyVisible("$where title")
                            }
                            if (!wide) {
                                if (scale == 1f) assertEquals(52f, toolbar.bounds().height, where)
                                assertEquals(1, titleLayout.lineCount, where)
                                assertTrue(back.bounds().right <= title.bounds().left, where)
                                assertTrue(title.bounds().right <= points.bounds().left, where)
                                assertTrue(points.bounds().right <= menu.bounds().left, where)
                            }
                            points.textLayout().assertFullyVisible("$where counter")
                            if (width == 320 && scale == 2f) {
                                assertTrue(title.bounds().top < points.bounds().bottom && points.bounds().top < title.bounds().bottom, where)
                            }
                            if (width == 1280 && scale == 1f) {
                                assertTrue(title.bounds().top < points.bounds().bottom && points.bounds().top < title.bounds().bottom, where)
                            }
                        }

                        val longName = "A".repeat(LocalBuildRepository.MAX_BUILD_NAME_LENGTH)
                        runOnIdle { name = longName }
                        val layout = title.textLayout()
                        assertEquals(longName, layout.layoutInput.text.text, window)
                        assertEquals(1, layout.lineCount, window)
                        assertEquals(TextOverflow.Ellipsis, layout.layoutInput.overflow, window)
                        if (width <= 412) {
                            assertTrue(layout.getLineEnd(0, visibleEnd = true) < longName.length, window)
                        }
                        points.textLayout().assertFullyVisible("$window counter")
                        val titleBounds = title.bounds()
                        val counterBounds = points.bounds()
                        val history = listOf(labels.undoAction, labels.redoAction).map { onNodeWithContentDescription(it) }
                        val controls = listOf(back, menu) + if (wide) history else emptyList()
                        if (!wide) history.forEach { it.assertDoesNotExist() }
                        if (!wide && scale == 1f) assertEquals(52f, toolbar.bounds().height, window)
                        for (node in controls) {
                            val control = node.bounds()
                            assertTrue(control.width >= 48f && control.height >= 48f, window)
                            assertFalse(control.overlaps(titleBounds) || control.overlaps(counterBounds), window)
                        }
                        val toolbarHeight = toolbar.bounds().height
                        runOnIdle { spent = 9 }
                        onNodeWithText("9 / 51").assertExists()
                        assertEquals(toolbarHeight, toolbar.bounds().height, "$window the number of rows stays stable")
                        assertEquals(titleBounds.topLeft, title.bounds().topLeft, "$window the title stays in place")
                    }
                }
            }
        }
    }

    private fun SemanticsNodeInteraction.textLayout(): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()
        performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        return layouts.single()
    }

    private fun TextLayoutResult.assertFullyVisible(where: String) {
        val lastLine = lineCount - 1
        assertEquals(layoutInput.text.length, getLineEnd(lastLine), where)
        assertFalse(isLineEllipsized(lastLine), where)
        // Skia reports subpixel differences between its glyph extents and its integer layout size.
        for (line in 0..lastLine) assertTrue(getLineRight(line) <= size.width + 1f, where)
        assertTrue(getLineBottom(lastLine) <= size.height + 1f, where)
    }

    private fun SemanticsNodeInteraction.bounds(): Rect = fetchSemanticsNode().boundsInRoot
}
