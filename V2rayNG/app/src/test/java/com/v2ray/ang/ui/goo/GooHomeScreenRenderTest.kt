package com.v2ray.ang.ui.goo

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Renders the real screen on the JVM with Robolectric's native graphics and writes the PNGs
 * into build/reports/tests/, which the Test workflow uploads as an artifact. This is how we
 * look at the actual composables without a phone or an emulator.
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

    private fun shot(name: String, model: GooHomeModel) {
        composeRule.setContent {
            GooTheme {
                GooHomeScreen(
                    model = model,
                    onToggle = {},
                    onRetry = {},
                    onOpenLog = {},
                    onOpenSettings = {},
                    onOpenMenu = {},
                    onAdd = {},
                    onPickFastest = {},
                    onSearch = {},
                    onLongPress = {}
                )
            }
        }
        composeRule.waitForIdle()
        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/reports/tests/goo-screens")
        dir.mkdirs()
        FileOutputStream(File(dir, "$name.png")).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    private val demo = listOf(
        GooConfigRow("1", "سيرفر ألمانيا", "8.6.112.0:443 · ws+tls", "42 ms", true, true),
        GooConfigRow("2", "سيرفر اليابان", "104.21.219.160:443 · ws+tls", "180 ms", false, false),
        GooConfigRow("3", "سيرفر هولندا", "196.196.148.85:443 · reality", null, false, false)
    )

    @Test
    fun empty() = shot("1-empty", GooHomeModel(state = GooConnState.Idle))

    @Test
    fun listIdle() = shot(
        "2-list",
        GooHomeModel(state = GooConnState.Idle, configs = demo, activeGuid = "1")
    )

    @Test
    fun connecting() = shot(
        "3-connecting",
        GooHomeModel(state = GooConnState.Connecting, statusLine = "سيرفر ألمانيا · ws+tls", configs = demo, activeGuid = "1")
    )

    @Test
    fun connected() = shot(
        "4-connected",
        GooHomeModel(
            state = GooConnState.Connected,
            statusLine = "00:12:45 · 34.2 ميجا · 180 كيلو/ث",
            configs = demo,
            activeGuid = "1"
        )
    )

    @Test
    fun failed() = shot(
        "5-failed",
        GooHomeModel(
            state = GooConnState.Failed,
            failureReason = "السيرفر ماردش على 443",
            configs = demo,
            activeGuid = "1"
        )
    )

    @Test
    fun menu() = shot(
        "6-menu",
        GooHomeModel(state = GooConnState.Connected, statusLine = "00:12:45 · 34.2 ميجا", configs = demo, activeGuid = "1")
    )
}
