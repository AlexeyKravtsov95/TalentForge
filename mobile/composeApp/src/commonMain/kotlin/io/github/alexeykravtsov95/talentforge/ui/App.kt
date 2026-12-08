package io.github.alexeykravtsov95.talentforge.ui

import androidx.compose.runtime.key
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.alexeykravtsov95.talentforge.data.DatasetBundleId
import io.github.alexeykravtsov95.talentforge.data.TalentDatasetRepository
import io.github.alexeykravtsov95.talentforge.data.builds.BuildClock
import io.github.alexeykravtsov95.talentforge.data.builds.BuildLibraryStorage
import io.github.alexeykravtsov95.talentforge.data.builds.LocalBuildIdGenerator
import io.github.alexeykravtsov95.talentforge.data.builds.LocalBuildRepository
import io.github.alexeykravtsov95.talentforge.data.builds.RandomLocalBuildIdGenerator
import io.github.alexeykravtsov95.talentforge.ui.about.AboutScreen
import io.github.alexeykravtsov95.talentforge.ui.about.AppVersion
import io.github.alexeykravtsov95.talentforge.ui.about.LicensesScreen
import io.github.alexeykravtsov95.talentforge.ui.about.platformBackupStatement
import io.github.alexeykravtsov95.talentforge.ui.about.platformOpenSourceNoticesPath
import io.github.alexeykravtsov95.talentforge.ui.about.platformPrivacyPolicy
import io.github.alexeykravtsov95.talentforge.ui.about.privacyPolicyUrlOf
import io.github.alexeykravtsov95.talentforge.ui.assets.ComposeResourceDatasetAssetSource
import io.github.alexeykravtsov95.talentforge.ui.builds.AllBuildsScreen
import io.github.alexeykravtsov95.talentforge.ui.builds.BuildMigrationController
import io.github.alexeykravtsov95.talentforge.ui.home.HelpScreen
import io.github.alexeykravtsov95.talentforge.ui.home.HomeScreen
import io.github.alexeykravtsov95.talentforge.ui.lang.appLanguage
import io.github.alexeykravtsov95.talentforge.ui.library.BuildAutosaveCoordinator
import io.github.alexeykravtsov95.talentforge.ui.library.platformBuildClock
import io.github.alexeykravtsov95.talentforge.ui.navigation.BackSwipeStack
import io.github.alexeykravtsov95.talentforge.ui.navigation.EdgeSwipeBackDispatcher
import io.github.alexeykravtsov95.talentforge.ui.navigation.LocalEdgeSwipeBackDispatcher
import io.github.alexeykravtsov95.talentforge.ui.navigation.PlatformBackHandler
import io.github.alexeykravtsov95.talentforge.ui.navigation.PlatformEdgeSwipeInput
import io.github.alexeykravtsov95.talentforge.ui.ota.DatasetResolution
import io.github.alexeykravtsov95.talentforge.ui.ota.DatasetLeaseHolder
import io.github.alexeykravtsov95.talentforge.ui.ota.EditorDatasetAccess
import io.github.alexeykravtsov95.talentforge.ui.ota.OtaRuntime
import io.github.alexeykravtsov95.talentforge.ui.ota.SessionDatasets
import io.github.alexeykravtsov95.talentforge.ui.newbuild.NewBuildScreen
import io.github.alexeykravtsov95.talentforge.ui.share.BuildCodeSharing
import io.github.alexeykravtsov95.talentforge.ui.share.ImportBuildScreen
import io.github.alexeykravtsov95.talentforge.ui.share.IncomingBuildLinks
import io.github.alexeykravtsov95.talentforge.ui.share.rememberPlatformBuildCodeSharing
import io.github.alexeykravtsov95.talentforge.ui.theme.TalentForgeTheme
import io.github.alexeykravtsov95.talentforge.ui.tree.TalentTreeBuildScreen
import kotlinx.coroutines.launch

/**
 * The app's destination model (UX/UI spec 02 §1 — "Root: Home. No persistent
 * navigation; native system back everywhere"):
 *
 * - Home → New build → pick class: the tree REPLACES New build, so Back from
 *   a new draft goes to Home;
 * - Home → Continue / Recent → tree (push): Back → Home;
 * - Home → Builds → tree (push): Back → Builds;
 * - Home or Builds → Import build (push, M5.SHARE.2): Back → where it was
 *   opened; a confirmed import REPLACES the import screen with the new
 *   record's editor, so Back from it returns to Home or Builds likewise;
 * - Home → How to use (push, M6.UX.2): Back → Home;
 * - Home → About (push, M5.RC.2b): Back → Home;
 * - About → Open-source licenses (push, M5.UI.ABOUT.1): Back → About; a
 *   group or licence text opened inside it closes first (M5.UI.ABOUT.2).
 *
 * The editor opens by opaque local build id — never by passing mutable UI
 * state between screens. Navigation state is not the persistence model: the
 * back stack persists ONLY these navigation facts (see [DestinationStackSaver])
 * across configuration restoration, never editor/build state — the editing
 * session restores through its own M4.3 saveable form.
 */
sealed interface AppDestination {
    data object Home : AppDestination

    data object NewBuild : AppDestination

    data object AllBuilds : AppDestination

    data object ImportBuild : AppDestination

    data object Help : AppDestination

    data object About : AppDestination

    data object Licenses : AppDestination

    data class Editor(
        val localId: String,
        val openedFrom: EditorOrigin,
    ) : AppDestination
}

enum class EditorOrigin { CreatedNew, FromHome, FromAllBuilds, Imported }

/**
 * Save/restore of the back stack as plain strings (`home`, `new-build`,
 * `all-builds`, `import-build`, `help`, `about`, `licenses`, `editor␟localId␟origin`). A decoded stack must be non-empty
 * and rooted at Home — anything else (blank, malformed entries, a stack that
 * does not start with Home) fails closed to the initial Home-only stack:
 * navigation state is not user data, and a corrupt bundle must never restore
 * a wrong or rootless screen.
 */
internal val DestinationStackSaver = listSaver<List<AppDestination>, String>(
    save = { stack -> stack.map(::encodeDestination) },
    restore = { values -> decodeDestinations(values) ?: listOf(AppDestination.Home) },
)

private const val DESTINATION_SEPARATOR = ""

internal fun encodeDestination(destination: AppDestination): String = when (destination) {
    AppDestination.Home -> "home"
    AppDestination.NewBuild -> "new-build"
    AppDestination.AllBuilds -> "all-builds"
    AppDestination.ImportBuild -> "import-build"
    AppDestination.Help -> "help"
    AppDestination.About -> "about"
    AppDestination.Licenses -> "licenses"
    is AppDestination.Editor ->
        "editor$DESTINATION_SEPARATOR${destination.localId}$DESTINATION_SEPARATOR${destination.openedFrom.name}"
}

internal fun decodeDestinations(values: List<String>): List<AppDestination>? {
    // the stack is always rooted at Home; a rootless/plain-value payload is
    // corrupt and must not restore anything
    if (values.isEmpty() || values.first() != encodeDestination(AppDestination.Home)) return null
    val decoded = values.map { value ->
        when (value) {
            "home" -> AppDestination.Home
            "new-build" -> AppDestination.NewBuild
            "all-builds" -> AppDestination.AllBuilds
            "import-build" -> AppDestination.ImportBuild
            "help" -> AppDestination.Help
            "about" -> AppDestination.About
            "licenses" -> AppDestination.Licenses
            else -> {
                val parts = value.split(DESTINATION_SEPARATOR)
                val localId = parts.getOrNull(1)
                val origin = parts.getOrNull(2)
                    ?.let { part -> EditorOrigin.entries.firstOrNull { it.name == part } }
                // exactly three fields — trailing drift fails closed to Home
                if (parts.size != 3 || parts.first() != "editor" || localId.isNullOrEmpty() || origin == null) {
                    null
                } else {
                    AppDestination.Editor(localId = localId, openedFrom = origin)
                }
            }
        }
    }
    return if (decoded.any { it == null }) null else decoded.filterNotNull()
}

/**
 * App entry shared by the Android, iOS and desktop hosts.
 *
 * Since M5.1 the app is a local multi-build application: the host injects its
 * platform [storage] and its installed [appVersion] (About; `null` when the
 * host cannot report one) (and, in tests, a fixed clock/id generator); Home is the
 * production root and a small explicit back stack — no navigation framework
 * for four local screens — routes Home, New Build, All Builds and the
 * dataset-bound editor. The stack is `rememberSaveable`, so a configuration
 * change (Activity recreation) restores the exact destination. Android's
 * system back and the visible back affordances share one pop, at most one pop
 * is ever in flight (repeated Back during an autosave flush is a no-op), and
 * popping an editor first FLUSHES the app-level autosave coordinator:
 * navigation completes only after the newest current BuildState is confirmed
 * persisted — if the newest save failed, navigation visibly stays put with
 * the retryable error notice (the in-memory build never rolls back).
 *
 * iOS has no system Back button: its left-edge swipe takes the top screen back
 * through [BackSwipeStack] — the screen follows the finger over the one
 * beneath, and a completed swipe performs this same pop (flush first, one at a
 * time, staying put on a failed save), a cancelled one leaves everything as it
 * was. Sheets, dialogs and running operations take the swipe first, by the
 * same rules as Android's Back.
 */
@Composable
fun App(
    storage: BuildLibraryStorage,
    clock: BuildClock = remember { platformBuildClock() },
    ids: LocalBuildIdGenerator = remember(clock) { RandomLocalBuildIdGenerator(clock) },
    sharing: BuildCodeSharing = rememberPlatformBuildCodeSharing(),
    appVersion: AppVersion? = null,
    /**
     * M5.OTA.3: the OTA client of this process, already recovered (`OtaRuntime.open`), or `null`
     * when the platform's OTA configuration is disabled — then the app runs exactly as before,
     * on its bundled datasets only.
     */
    ota: OtaRuntime? = null,
    incomingBuildLinks: IncomingBuildLinks? = null,
) {
    val environment = remember(storage, clock, ids) {
        AppEnvironment(
            repository = LocalBuildRepository(storage, clock, ids),
            // One session per app run without OTA: decoded icons are cached across editor opens.
            bundled = SessionDatasets.bundled(ComposeResourceDatasetAssetSource()),
        )
    }
    // With OTA every published snapshot gets its own collaborators (loaders cache per snapshot,
    // so two releases are never mixed); each screen takes the current one when it opens.
    val snapshot = ota?.snapshot?.collectAsState()?.value
    val latestSession = remember(environment, snapshot) {
        if (snapshot == null) environment.bundled else SessionDatasets.of(snapshot)
    }
    val otaStatus = ota?.status?.collectAsState()?.value
    if (ota != null) {
        // background check after the first frame, never before: the UI never waits for the network
        LaunchedEffect(ota) {
            withFrameNanos { }
            ota.coordinator.onAppStarted()
        }
        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner, ota) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_START -> ota.coordinator.onForeground()
                    Lifecycle.Event.ON_STOP -> ota.coordinator.onBackground()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
    }
    val appScope = rememberCoroutineScope()
    // The autosave pipeline lives ABOVE every destination: leaving the editor
    // never cancels a pending save (its consumer runs in the app scope).
    val autosave = remember(environment) {
        BuildAutosaveCoordinator(environment.repository, appScope)
    }
    val migration = remember(environment, autosave, ota) {
        BuildMigrationController(environment.repository, autosave, environment.bundled, ota?.activation)
    }
    var destinations by rememberSaveable(stateSaver = DestinationStackSaver) {
        mutableStateOf<List<AppDestination>>(listOf(AppDestination.Home))
    }

    // One logical pop at a time: repeated Back (chevron or Android system
    // back) while a pop's autosave flush is still suspended must not launch a
    // second pop — two concurrent pops could remove Home and leave an empty
    // stack. The flag is set synchronously in the click handler (before any
    // suspension), and only the coroutine that set it clears it. Plain
    // remember, deliberately not saveable: a composition that dies mid-flush
    // never popped, and a fresh composition starts with no pop in flight.
    val popInFlight = remember { mutableStateOf(false) }
    val pendingLink = incomingBuildLinks?.pending
    LaunchedEffect(pendingLink, destinations.last(), popInFlight.value) {
        if (pendingLink != null && !popInFlight.value && destinations.last() != AppDestination.ImportBuild) {
            destinations = destinations + AppDestination.ImportBuild
        }
    }

    /**
     * Pops the screen at [level] once the newest save is confirmed; `true` when
     * it popped. The caller has set [popInFlight], which this clears. Nothing
     * is popped when the newest build is not on storage (the editor stays, its
     * save-error notice visible and retryable) or when the stack moved on
     * while the flush was suspended — Home can never be removed.
     */
    suspend fun popAfterFlush(level: Int): Boolean {
        try {
            val result = autosave.flush()
            if (result != null && result.failed) return false
            if (level < 1 || destinations.lastIndex != level) return false
            destinations = destinations.dropLast(1)
            return true
        } finally {
            popInFlight.value = false
        }
    }

    fun navigateUp() {
        if (destinations.size <= 1) return
        if (popInFlight.value) return
        popInFlight.value = true
        val level = destinations.lastIndex
        appScope.launch { popAfterFlush(level) }
    }

    /** The iOS edge swipe's pop of the screen it started on: the same guard as [navigateUp]. */
    suspend fun swipeUp(level: Int): Boolean {
        if (popInFlight.value || destinations.lastIndex != level) return false
        popInFlight.value = true
        return popAfterFlush(level)
    }

    val edgeSwipe = LocalEdgeSwipeBackDispatcher.current ?: remember { EdgeSwipeBackDispatcher() }
    PlatformEdgeSwipeInput(edgeSwipe)

    CompositionLocalProvider(LocalEdgeSwipeBackDispatcher provides edgeSwipe) {
        // the edge swipe pops through BackSwipeStack below, which follows the finger
        PlatformBackHandler(enabled = destinations.size > 1, edgeSwipe = false, onBack = ::navigateUp)

        TalentForgeTheme {
            BackSwipeStack(
                depth = destinations.lastIndex,
                enabled = !popInFlight.value,
                // the screen beneath is shown only once the newest build is on storage
                onPrepareBack = { autosave.flush()?.failed != true },
                onBack = ::swipeUp,
            ) { level ->
                val destination = destinations.getOrNull(level) ?: return@BackSwipeStack
                // the screen keeps the session it opened with (client design §4.5): an activation while
                // it is shown publishes a new snapshot only for screens opened afterwards
                val session = remember(destination, level) { latestSession }
                when (destination) {
                    AppDestination.Home -> HomeScreen(
                        repository = environment.repository,
                        datasets = latestSession.datasets,
                        clockMillis = clock::nowMillis,
                        onOpenBuild = { localId ->
                            destinations = destinations + AppDestination.Editor(localId, EditorOrigin.FromHome)
                        },
                        onAllBuilds = { destinations = destinations + AppDestination.AllBuilds },
                        onNewBuild = { destinations = destinations + AppDestination.NewBuild },
                        onImportBuild = { destinations = destinations + AppDestination.ImportBuild },
                        onAbout = { destinations = destinations + AppDestination.About },
                        onHelp = { destinations = destinations + AppDestination.Help },
                        autosave = autosave,
                        sharing = sharing,
                        // Home names the active product; editors keep their leased session.
                        product = latestSession.product,
                        dataUpdatedTo = otaStatus?.updatedTo,
                        onDismissDataUpdate = { ota?.coordinator?.acknowledgeUpdate() },
                        migration = migration,
                    )

                    AppDestination.Help -> HelpScreen(onBack = ::navigateUp, otaEnabled = ota != null)

                    AppDestination.About -> AboutScreen(
                        appVersion = appVersion,
                        backupStatement = platformBackupStatement,
                        privacyPolicyUrl = privacyPolicyUrlOf(platformPrivacyPolicy, appLanguage()),
                        onBack = ::navigateUp,
                        onOpenLicenses = { destinations = destinations + AppDestination.Licenses },
                        otaStatus = otaStatus,
                        onCheckForUpdates = ota?.let { runtime -> { appScope.launch { runtime.coordinator.checkNow() } } },
                    )

                    AppDestination.Licenses -> LicensesScreen(
                        noticesPath = platformOpenSourceNoticesPath,
                        onBack = ::navigateUp,
                    )

                    AppDestination.NewBuild -> NewBuildScreen(
                        repository = environment.repository,
                        datasets = session.datasets,
                        product = session.product,
                        onBack = ::navigateUp,
                        onDraftCreated = { localId ->
                            // the tree REPLACES New build (spec 02 §1): pop this screen
                            // and push the editor, so Back from the new draft → Home
                            destinations = destinations.dropLast(1) +
                                AppDestination.Editor(localId, EditorOrigin.CreatedNew)
                        },
                    )

                    AppDestination.AllBuilds -> AllBuildsScreen(
                        repository = environment.repository,
                        datasets = latestSession.datasets,
                        clockMillis = clock::nowMillis,
                        onBack = ::navigateUp,
                        onOpenBuild = { localId ->
                            destinations = destinations + AppDestination.Editor(localId, EditorOrigin.FromAllBuilds)
                        },
                        onNewBuild = { destinations = destinations + AppDestination.NewBuild },
                        onImportBuild = { destinations = destinations + AppDestination.ImportBuild },
                        sharing = sharing,
                        autosave = autosave,
                        activeProduct = latestSession.product,
                        migration = migration,
                    )

                    AppDestination.ImportBuild -> ImportBuildScreen(
                        incomingBuildLinks = incomingBuildLinks.takeIf { level == destinations.lastIndex && !popInFlight.value },
                        repository = environment.repository,
                        datasets = session.datasets,
                        sharing = sharing,
                        onBack = ::navigateUp,
                        resolveDataset = ota?.let { runtime ->
                            // a snapshot downloaded for the preview stays leased while this screen is open
                            val leases = remember(destination, level) { DatasetLeaseHolder() }
                            val resolve: suspend (DatasetBundleId) -> TalentDatasetRepository? = { bundle ->
                                (runtime.resolver.resolve(bundle) as? DatasetResolution.Available)?.let {
                                    leases.hold(it.lease)
                                    SessionDatasets.of(it.snapshot).datasets
                                }
                            }
                            resolve
                        },
                        onImported = { localId ->
                            // storage has confirmed the record: the editor REPLACES the
                            // import screen, so Back from it returns to Home or Builds.
                            // Were the stack to have moved on meanwhile, the record
                            // simply stays listed in All Builds.
                            if (destinations.last() == AppDestination.ImportBuild) {
                                destinations = destinations.dropLast(1) +
                                    AppDestination.Editor(localId, EditorOrigin.Imported)
                            }
                        },
                    )

                    is AppDestination.Editor -> key(destination.localId) {
                        // an open editor leases the releases of the snapshot it actually reads — the one
                        // it opened with, or the one its build is downloaded into — until it closes (§4.5)
                        val access = remember(destination, level) { ota?.let { EditorDatasetAccess.open(it, session) } }
                        val editorSession = access?.session ?: session
                        TalentTreeBuildScreen(
                            localId = destination.localId,
                            repository = environment.repository,
                            datasets = editorSession.datasets,
                            autosave = autosave,
                            onBack = ::navigateUp,
                            icons = editorSession.icons,
                            descriptions = editorSession.descriptions,
                            localization = editorSession.localization,
                            sharing = sharing,
                            datasetAccess = access,
                            activeProduct = latestSession.product,
                            migration = migration,
                            onMigrated = { localId ->
                                if (destinations.lastOrNull() == destination) {
                                    destinations = destinations.dropLast(1) + destination.copy(localId = localId)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

/** The app's data collaborators, built once per app run. */
private data class AppEnvironment(
    val repository: LocalBuildRepository,
    /** The bundled-only session (OTA disabled): today's wiring, unchanged. */
    val bundled: SessionDatasets,
)
