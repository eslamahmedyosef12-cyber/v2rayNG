package com.v2ray.ang.ui.goo

import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The same six shots with the device locale set to Arabic, which is what the user's phone uses.
 * Files land next to the English ones with an ar- prefix.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [33],
    qualifiers = "ar-rEG-w360dp-h800dp-xhdpi",
    application = GooTestApplication::class
)
class GooHomeScreenArabicRenderTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun empty() = GooShots.home(composeRule, "ar-1-empty", GooHomeModel(state = GooConnState.Idle))

    @Test
    fun listIdle() = GooShots.home(
        composeRule,
        "ar-2-list",
        GooHomeModel(state = GooConnState.Idle, configs = GooShots.demo, activeGuid = "1")
    )

    @Test
    fun connecting() = GooShots.home(
        composeRule,
        "ar-3-connecting",
        GooHomeModel(
            state = GooConnState.Connecting,
            statusLine = "سيرفر ألمانيا · ws+tls",
            configs = GooShots.demo,
            activeGuid = "1"
        )
    )

    @Test
    fun connected() = GooShots.home(
        composeRule,
        "ar-4-connected",
        GooHomeModel(
            state = GooConnState.Connected,
            statusLine = "00:12:45 · 34.2 ميجا · 180 كيلو/ث",
            configs = GooShots.demo,
            activeGuid = "1"
        )
    )

    @Test
    fun failed() = GooShots.home(
        composeRule,
        "ar-5-failed",
        GooHomeModel(
            state = GooConnState.Failed,
            failureReason = "السيرفر ماردش على 443",
            configs = GooShots.demo,
            activeGuid = "1"
        )
    )

    @Test
    fun menu() = GooShots.menu(composeRule, "ar-6-menu", GooShots.demo[0])
}
