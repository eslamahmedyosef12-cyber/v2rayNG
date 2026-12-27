package com.v2ray.ang.ui.goo

import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the real GOO screen on the JVM, in the default (English) locale.
 * See GooHomeScreenArabicRenderTest for the Arabic pass.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [33],
    qualifiers = "w360dp-h800dp-xhdpi",
    application = GooTestApplication::class
)
class GooHomeScreenRenderTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun empty() = GooShots.home(composeRule, "1-empty", GooHomeModel(state = GooConnState.Idle))

    @Test
    fun listIdle() = GooShots.home(
        composeRule,
        "2-list",
        GooHomeModel(state = GooConnState.Idle, configs = GooShots.demo, activeGuid = "1")
    )

    @Test
    fun connecting() = GooShots.home(
        composeRule,
        "3-connecting",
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
        "4-connected",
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
        "5-failed",
        GooHomeModel(
            state = GooConnState.Failed,
            failureReason = "السيرفر ماردش على 443",
            configs = GooShots.demo,
            activeGuid = "1"
        )
    )

    /** The long-press sheet, rendered on its own: it lives in GooMainScreen, above GooHomeScreen. */
    @Test
    fun menu() = GooShots.menu(composeRule, "6-menu", GooShots.demo[0])
}
