package com.v2ray.ang.ui.goo

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import java.io.File
import java.io.FileOutputStream

/**
 * Shared render helpers for the GOO screenshot tests.
 *
 * Each shot is written to build/reports/tests/goo-screens/, which the Test workflow uploads as
 * the test-results artifact. That is how we look at the real composables without a phone.
 */
object GooShots {

    val demo = listOf(
        GooConfigRow("1", "سيرفر ألمانيا", "8.6.112.0:443 · ws+tls", "42 ms", true, true),
        GooConfigRow("2", "سيرفر اليابان", "104.21.219.160:443 · ws+tls", "180 ms", false, false),
        GooConfigRow("3", "سيرفر هولندا", "196.196.148.85:443 · reality", null, false, false)
    )

    private fun capture(rule: ComposeContentTestRule, name: String, content: @Composable () -> Unit) {
        rule.setContent { GooTheme { content() } }
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/reports/tests/goo-screens")
        dir.mkdirs()
        FileOutputStream(File(dir, "$name.png")).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    fun home(rule: ComposeContentTestRule, name: String, model: GooHomeModel) = capture(rule, name) {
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

    fun menu(rule: ComposeContentTestRule, name: String, row: GooConfigRow) = capture(rule, name) {
        Box(Modifier.fillMaxSize()) {
            GooConfigMenu(
                row = row,
                onDismiss = {},
                onEdit = {},
                onSetActive = {},
                onCopyLink = {},
                onShare = {},
                onDelete = {}
            )
        }
    }
}
