package io.github.alexeykravtsov95.talentforge.ui

import androidx.compose.ui.window.ComposeUIViewController
import io.github.alexeykravtsov95.talentforge.ui.about.bundleAppVersion
import io.github.alexeykravtsov95.talentforge.ui.library.IosBuildLibraryStorage
import io.github.alexeykravtsov95.talentforge.ui.ota.IosOta
import io.github.alexeykravtsov95.talentforge.ui.share.IncomingBuildLinks
import platform.UIKit.UIViewController

fun MainViewController(incomingBuildLinks: IncomingBuildLinks): UIViewController {
    val storage = IosBuildLibraryStorage()
    val appVersion = bundleAppVersion()
    // null unless this build enables OTA (M5.OTA.3; disabled by default, OD-17)
    val ota = IosOta.runtime()
    return ComposeUIViewController {
        App(
            storage = storage,
            appVersion = appVersion,
            ota = ota,
            incomingBuildLinks = incomingBuildLinks,
        )
    }
}
