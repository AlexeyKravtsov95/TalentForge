package io.github.alexeykravtsov95.talentforge.ui.share

import android.app.LocaleManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.LocaleList
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import io.github.alexeykravtsov95.talentforge.data.builds.BuildClock
import io.github.alexeykravtsov95.talentforge.data.builds.BuildLibraryOutcome
import io.github.alexeykravtsov95.talentforge.data.builds.LocalBuildIdGenerator
import io.github.alexeykravtsov95.talentforge.data.builds.LocalBuildRecord
import io.github.alexeykravtsov95.talentforge.data.builds.LocalBuildRepository
import io.github.alexeykravtsov95.talentforge.share.BuildShareCode
import io.github.alexeykravtsov95.talentforge.share.ShareCodeDecoding
import io.github.alexeykravtsov95.talentforge.share.ShareCodeEncoding
import io.github.alexeykravtsov95.talentforge.ui.MainActivity
import io.github.alexeykravtsov95.talentforge.ui.library.AndroidBuildLibraryStorage
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class AndroidBuildLinkUiTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val automation get() = instrumentation.uiAutomation

    @Test
    fun appLinkFilterMatchesOnlyTheExactHttpsRoute() {
        assertEquals(
            MainActivity::class.java.name,
            linkIntent(WARRIOR_CODE).resolveActivity(context.packageManager)?.className,
        )
        val otherUrls = listOf(
            "http://open.mythweld.com/build#$WARRIOR_CODE",
            "https://mythweld.com/build#$WARRIOR_CODE",
            "https://open.mythweld.com/build/#$WARRIOR_CODE",
            "https://open.mythweld.com/build/extra#$WARRIOR_CODE",
            "https://open.mythweld.com/builds#$WARRIOR_CODE",
        )
        otherUrls.forEach { url -> assertNull(browsableIntent(url).resolveActivity(context.packageManager), url) }
    }

    @Test
    fun coldAndWarmUrlsOpenTheImportFlow() {
        check(context.packageName.endsWith(".linkcheck")) { "Requires the isolated .linkcheck package" }
        val preferences = context.getSharedPreferences("talentforge_build_library", Context.MODE_PRIVATE)
        val localeManager = context.getSystemService(LocaleManager::class.java)
        val originalLocales = localeManager.applicationLocales
        val english = LocaleList.forLanguageTags("en-US")
        val storage = AndroidBuildLibraryStorage(context)
        val repository = LocalBuildRepository(storage, BuildClock { 0L }, LocalBuildIdGenerator { "unused" })
        val build = assertIs<ShareCodeDecoding.Decoded>(BuildShareCode.decode(WARRIOR_CODE)).build
        val missing = assertIs<ShareCodeEncoding.Encoded>(
            BuildShareCode.encode(build.copy(clientBuild = "1.60.1.69977")),
        ).code
        localeManager.applicationLocales = english
        check(preferences.edit().clear().commit())
        try {
            val activity = instrumentation.startActivitySync(
                linkIntent(WARRIOR_CODE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            try {
                instrumentation.runOnMainSync { activity.setShowWhenLocked(true) }

                fun deliver(fragment: String) {
                    context.startActivity(linkIntent(fragment).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }

                awaitText("Import this build?")
                awaitText("Game build 1.60.1.70374")
                awaitText("Points: 13 / 51")
                awaitText("Booming Voice")
                click("Cancel")
                awaitText("Continue")
                assertNull(storage.read())

                deliver("TF1043")
                awaitText("This build link is invalid or damaged.")
                assertNull(storage.read())

                deliver(missing)
                awaitText("This build uses talent data 1.60.1.69977, which this version of TalentForge doesn't include.")
                awaitText(missing)
                assertNull(storage.read())

                instrumentation.runOnMainSync { assertTrue(activity.moveTaskToBack(true)) }
                deliver(WARRIOR_CODE)
                awaitText("Import this build?")
                awaitText("Game build 1.60.1.70374")
                awaitText("Points: 13 / 51")
                awaitText("Booming Voice")
                instrumentation.runOnMainSync {
                    val resumed = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
                    assertSame(activity, resumed.single())
                }
                click("Import")
                awaitText("Warrior build")
                val draft = assertIs<BuildLibraryOutcome.Loaded<List<LocalBuildRecord>>>(repository.load()).value.single()
                assertNull(draft.name)
                assertEquals(build, draft.build)
                assertEquals(BuildExport.Ready(WARRIOR_CODE), exportPersistedBuild(repository, draft.localId))
            } finally {
                instrumentation.runOnMainSync { activity.finish() }
                instrumentation.waitForIdleSync()
            }
        } finally {
            preferences.edit().clear().commit()
            localeManager.applicationLocales = originalLocales
        }
    }

    private fun linkIntent(fragment: String) = browsableIntent("https://open.mythweld.com/build#$fragment")

    private fun browsableIntent(url: String) = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        .addCategory(Intent.CATEGORY_BROWSABLE)
        .setPackage(context.packageName)

    private fun click(text: String) {
        var node: AccessibilityNodeInfo? = awaitText(text)
        while (node != null) {
            if (node.isClickable && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            node = node.parent
        }
        error("No clickable node for '$text'")
    }

    private fun findText(text: String): AccessibilityNodeInfo? {
        automation.clearCache()
        val root = automation.rootInActiveWindow ?: return null
        val nodes = ArrayDeque(listOf(root))
        while (nodes.isNotEmpty()) {
            val node = nodes.removeFirst()
            if (node.text?.toString() == text && node.isVisibleToUser) return node
            for (index in 0 until node.childCount) {
                node.getChild(index)?.let(nodes::addLast)
            }
        }
        return null
    }

    private fun awaitText(text: String): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 15_000
        while (SystemClock.uptimeMillis() < deadline) {
            findText(text)?.let { return it }
            SystemClock.sleep(50)
        }
        error("No visible node with text '$text'")
    }

    private companion object {
        const val WARRIOR_CODE =
            "TF1043PCVVJCNV6AWGC64Q3CC1E64Q3EC1K6WT0ENT1A994JKTJVM40HMNV0TH96601088G40820411008206N3QGF90ABEE1AA"
    }
}
