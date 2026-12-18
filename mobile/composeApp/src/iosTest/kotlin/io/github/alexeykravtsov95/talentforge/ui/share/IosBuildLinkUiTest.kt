package io.github.alexeykravtsov95.talentforge.ui.share

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.uikit.LocalUIViewController
import io.github.alexeykravtsov95.talentforge.data.builds.BuildClock
import io.github.alexeykravtsov95.talentforge.data.builds.BuildLibraryOutcome
import io.github.alexeykravtsov95.talentforge.data.builds.BuildLibraryStorage
import io.github.alexeykravtsov95.talentforge.data.builds.LocalBuildIdGenerator
import io.github.alexeykravtsov95.talentforge.data.builds.LocalBuildRecord
import io.github.alexeykravtsov95.talentforge.data.builds.LocalBuildRepository
import io.github.alexeykravtsov95.talentforge.share.BuildShareCode
import io.github.alexeykravtsov95.talentforge.share.ShareCodeDecoding
import io.github.alexeykravtsov95.talentforge.share.ShareCodeEncoding
import io.github.alexeykravtsov95.talentforge.ui.App
import platform.Foundation.NSURL
import platform.UIKit.UIViewController
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class IosBuildLinkUiTest {
    @Test
    fun coldAndWarmUrlsOpenTheImportFlow() = runSkikoComposeUiTest(size = Size(390f, 844f)) {
        val links = IncomingBuildLinks()
        // Deliver URLs to the same entry point as SwiftUI's onOpenURL, before and after Compose starts.
        fun deliver(fragment: String) {
            val url = requireNotNull(NSURL.URLWithString("https://open.mythweld.com/build#$fragment"))
            links.open(requireNotNull(url.absoluteString))
        }
        fun awaitText(text: String) = waitUntil(conditionDescription = text, timeoutMillis = 15_000) {
            onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
        fun assertWarriorPreview() {
            awaitText("Import this build?")
            onNodeWithText("Game build 1.60.1.70374").assertExists()
            onNodeWithText("Points: 13 / 51").assertExists()
            onNodeWithText("Booming Voice").assertExists()
        }

        val storage = MemoryStorage()
        val clock = BuildClock { 0L }
        val ids = LocalBuildIdGenerator { "ios-link-test" }
        val repository = LocalBuildRepository(storage, clock, ids)
        val build = assertIs<ShareCodeDecoding.Decoded>(BuildShareCode.decode(WARRIOR_CODE)).build
        deliver(WARRIOR_CODE)
        val host = UIViewController()
        setContent {
            CompositionLocalProvider(LocalUIViewController provides host) {
                App(storage = storage, clock = clock, ids = ids, incomingBuildLinks = links)
            }
        }

        assertWarriorPreview()
        onNodeWithText("Cancel").performClick()
        onNodeWithText("Import this build?").assertDoesNotExist()
        assertNull(storage.payload)

        runOnIdle { deliver("TF1043") }
        awaitText("This build link is invalid or damaged.")
        onNodeWithText("Import this build?").assertDoesNotExist()
        assertNull(storage.payload)

        val missing = assertIs<ShareCodeEncoding.Encoded>(
            BuildShareCode.encode(build.copy(clientBuild = "1.60.1.69977")),
        ).code
        runOnIdle { deliver(missing) }
        awaitText("This build uses talent data 1.60.1.69977, which this version of TalentForge doesn't include.")
        onNodeWithText(missing).assertExists()
        onNodeWithText("Import this build?").assertDoesNotExist()
        assertNull(storage.payload)

        runOnIdle { deliver(WARRIOR_CODE) }
        assertWarriorPreview()
        onNodeWithText("Import").performClick()
        awaitText("Warrior build")
        val draft = assertIs<BuildLibraryOutcome.Loaded<List<LocalBuildRecord>>>(repository.load()).value.single()
        assertNull(draft.name)
        assertEquals(build, draft.build)
        assertEquals(BuildExport.Ready(WARRIOR_CODE), exportPersistedBuild(repository, draft.localId))
    }

    private class MemoryStorage : BuildLibraryStorage {
        var payload: String? = null

        override fun read(): String? = payload

        override fun write(payload: String) {
            this.payload = payload
        }
    }

    private companion object {
        const val WARRIOR_CODE =
            "TF1043PCVVJCNV6AWGC64Q3CC1E64Q3EC1K6WT0ENT1A994JKTJVM40HMNV0TH96601088G40820411008206N3QGF90ABEE1AA"
    }
}
