package io.github.alexeykravtsov95.talentforge.ui.share

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.alexeykravtsov95.talentforge.share.BuildShareCode

/** Hands off the latest URL from the platform callback to the active import screen. Main-thread only. */
class IncomingBuildLinks {
    internal var pending: BuildLinkRequest? by mutableStateOf(null)
        private set

    fun open(url: String) {
        pending = parseBuildLink(url)
    }

    internal fun consume(request: BuildLinkRequest) {
        if (pending === request) pending = null
    }
}

internal sealed interface BuildLinkRequest {
    class Code(val value: String) : BuildLinkRequest
    data object Invalid : BuildLinkRequest
}

private const val BUILD_LINK_PREFIX = "https://open.mythweld.com/build#"

internal fun parseBuildLink(url: String): BuildLinkRequest {
    // Match the exact route against the original URL, before any URI or TF1 whitespace normalization.
    val codeLength = url.length - BUILD_LINK_PREFIX.length
    if (codeLength !in 1..BuildShareCode.MAX_CODE_LENGTH || !url.startsWith(BUILD_LINK_PREFIX)) {
        return BuildLinkRequest.Invalid
    }
    val code = url.substring(BUILD_LINK_PREFIX.length)
    if (code.any { it !in '0'..'9' && it !in 'A'..'Z' }) return BuildLinkRequest.Invalid
    // The existing TF decoder checks the alphabet, version, canonical encoding and checksum.
    return BuildLinkRequest.Code(code)
}
