package com.rahat.glasschat.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Complete set of 24 crisp, resolution-independent vector icons matching the 4 screenshots
 * (SF Symbols / Lucide 24x24 grid, 1.85dp rounded stroke). Zero external icon library bloat.
 */
object GlassIcons {

    private fun strokedIcon(
        name: String,
        strokeWidth: Float = 1.9f,
        block: PathBuilder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }.build()

    val MenuStaggered: ImageVector by lazy {
        strokedIcon("MenuStaggered", 2.1f) {
            moveTo(4f, 9f); lineTo(20f, 9f)
            moveTo(4f, 15f); lineTo(14f, 15f)
        }
    }

    val VoiceWave: ImageVector by lazy {
        strokedIcon("VoiceWave", 2.1f) {
            moveTo(4f, 10f); lineTo(4f, 14f)
            moveTo(8f, 7f); lineTo(8f, 17f)
            moveTo(12f, 4f); lineTo(12f, 20f)
            moveTo(16f, 8f); lineTo(16f, 16f)
            moveTo(20f, 10.5f); lineTo(20f, 13.5f)
        }
    }

    val MoreVert: ImageVector by lazy {
        ImageVector.Builder("MoreVert", 24.dp, 24.dp, 24f, 24f).apply {
            listOf(6f, 12f, 18f).forEach { cy ->
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, cy - 1.6f)
                    arcTo(1.6f, 1.6f, 0f, true, true, 11.99f, cy - 1.6f)
                    close()
                }
            }
        }.build()
    }

    val Plus: ImageVector by lazy {
        strokedIcon("Plus", 2.0f) {
            moveTo(12f, 5f); lineTo(12f, 19f)
            moveTo(5f, 12f); lineTo(19f, 12f)
        }
    }

    val Mic: ImageVector by lazy {
        strokedIcon("Mic", 1.85f) {
            // Capsule
            moveTo(12f, 3f)
            arcTo(3f, 3f, 0f, false, true, 15f, 6f)
            lineTo(15f, 11f)
            arcTo(3f, 3f, 0f, false, true, 9f, 11f)
            lineTo(9f, 6f)
            arcTo(3f, 3f, 0f, false, true, 12f, 3f)
            close()
            // U-arc
            moveTo(5.5f, 11f)
            arcTo(6.5f, 6.5f, 0f, false, false, 18.5f, 11f)
            // Stem & base
            moveTo(12f, 17.5f); lineTo(12f, 21f)
            moveTo(9f, 21f); lineTo(15f, 21f)
        }
    }

    val SendArrow: ImageVector by lazy {
        strokedIcon("SendArrow", 2.2f) {
            moveTo(12f, 19f); lineTo(12f, 5f)
            moveTo(6.5f, 10.5f); lineTo(12f, 5f); lineTo(17.5f, 10.5f)
        }
    }

    val Copy: ImageVector by lazy {
        strokedIcon("Copy", 1.75f) {
            moveTo(9f, 9f); lineTo(19f, 9f)
            arcTo(2f, 2f, 0f, false, true, 21f, 11f)
            lineTo(21f, 19f)
            arcTo(2f, 2f, 0f, false, true, 19f, 21f)
            lineTo(11f, 21f)
            arcTo(2f, 2f, 0f, false, true, 9f, 19f)
            close()
            moveTo(5f, 15f)
            arcTo(2f, 2f, 0f, false, true, 3f, 13f)
            lineTo(3f, 5f)
            arcTo(2f, 2f, 0f, false, true, 5f, 3f)
            lineTo(13f, 3f)
            arcTo(2f, 2f, 0f, false, true, 15f, 5f)
        }
    }

    val ThumbUp: ImageVector by lazy {
        strokedIcon("ThumbUp", 1.75f) {
            moveTo(7f, 10f); lineTo(7f, 20f)
            moveTo(7f, 20f); lineTo(4f, 20f)
            arcTo(1f, 1f, 0f, false, true, 3f, 19f)
            lineTo(3f, 11f)
            arcTo(1f, 1f, 0f, false, true, 4f, 10f)
            lineTo(7f, 10f)
            lineTo(11f, 3.5f)
            arcTo(2f, 2f, 0f, false, true, 14f, 5.2f)
            lineTo(13.5f, 9.5f)
            lineTo(19f, 9.5f)
            arcTo(2f, 2f, 0f, false, true, 20.9f, 12f)
            lineTo(19.5f, 18.2f)
            arcTo(2f, 2f, 0f, false, true, 17.5f, 20f)
            lineTo(7f, 20f)
        }
    }

    val ThumbDown: ImageVector by lazy {
        strokedIcon("ThumbDown", 1.75f) {
            moveTo(17f, 14f); lineTo(17f, 4f)
            moveTo(17f, 4f); lineTo(20f, 4f)
            arcTo(1f, 1f, 0f, false, true, 21f, 5f)
            lineTo(21f, 13f)
            arcTo(1f, 1f, 0f, false, true, 20f, 14f)
            lineTo(17f, 14f)
            lineTo(13f, 20.5f)
            arcTo(2f, 2f, 0f, false, true, 10f, 18.8f)
            lineTo(10.5f, 14.5f)
            lineTo(5f, 14.5f)
            arcTo(2f, 2f, 0f, false, true, 3.1f, 12f)
            lineTo(4.5f, 5.8f)
            arcTo(2f, 2f, 0f, false, true, 6.5f, 4f)
            lineTo(17f, 4f)
        }
    }

    val Speaker: ImageVector by lazy {
        strokedIcon("Speaker", 1.75f) {
            moveTo(11f, 5f); lineTo(6f, 9f); lineTo(3f, 9f); lineTo(3f, 15f); lineTo(6f, 15f); lineTo(11f, 19f); close()
            moveTo(15.5f, 8.5f); arcTo(5f, 5f, 0f, false, true, 15.5f, 15.5f)
            moveTo(18.5f, 6f); arcTo(8.5f, 8.5f, 0f, false, true, 18.5f, 18f)
        }
    }

    val Share: ImageVector by lazy {
        strokedIcon("Share", 1.8f) {
            // Three circles
            moveTo(18f, 3f); arcTo(2.5f, 2.5f, 0f, true, true, 17.99f, 3f); close()
            moveTo(6f, 9.5f); arcTo(2.5f, 2.5f, 0f, true, true, 5.99f, 9.5f); close()
            moveTo(18f, 16f); arcTo(2.5f, 2.5f, 0f, true, true, 17.99f, 16f); close()
            // Connectors
            moveTo(8.2f, 10.8f); lineTo(15.8f, 6.7f)
            moveTo(8.2f, 13.2f); lineTo(15.8f, 17.3f)
        }
    }

    val HomeOutline: ImageVector by lazy {
        strokedIcon("HomeOutline", 1.9f) {
            moveTo(3.5f, 10.5f); lineTo(12f, 3.5f); lineTo(20.5f, 10.5f)
            lineTo(20.5f, 19.5f)
            arcTo(1.5f, 1.5f, 0f, false, true, 19f, 21f)
            lineTo(5f, 21f)
            arcTo(1.5f, 1.5f, 0f, false, true, 3.5f, 19.5f)
            close()
            moveTo(9.5f, 21f); lineTo(9.5f, 14.5f); lineTo(14.5f, 14.5f); lineTo(14.5f, 21f)
        }
    }

    val HomeFilled: ImageVector by lazy {
        ImageVector.Builder("HomeFilled", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f)
                lineTo(3.5f, 10.2f)
                lineTo(3.5f, 19.5f)
                arcTo(1.5f, 1.5f, 0f, false, false, 5f, 21f)
                lineTo(9.5f, 21f)
                lineTo(9.5f, 14.8f)
                arcTo(1f, 1f, 0f, false, true, 10.5f, 13.8f)
                lineTo(13.5f, 13.8f)
                arcTo(1f, 1f, 0f, false, true, 14.5f, 14.8f)
                lineTo(14.5f, 21f)
                lineTo(19f, 21f)
                arcTo(1.5f, 1.5f, 0f, false, false, 20.5f, 19.5f)
                lineTo(20.5f, 10.2f)
                close()
            }
        }.build()
    }

    val DotsCloud: ImageVector by lazy {
        strokedIcon("DotsCloud", 1.85f) {
            moveTo(7.5f, 18.5f)
            arcTo(4.2f, 4.2f, 0f, false, true, 4.5f, 11.2f)
            arcTo(4.5f, 4.5f, 0f, false, true, 12f, 5.5f)
            arcTo(4.5f, 4.5f, 0f, false, true, 19.5f, 11.2f)
            arcTo(4.2f, 4.2f, 0f, false, true, 16.5f, 18.5f)
            close()
            moveTo(9.5f, 12.2f); arcTo(1.1f, 1.1f, 0f, false, true, 11.5f, 12.2f)
            moveTo(13.2f, 12.2f); arcTo(1.1f, 1.1f, 0f, false, true, 15.2f, 12.2f)
        }
    }

    val GridMore: ImageVector by lazy {
        strokedIcon("GridMore", 1.85f) {
            moveTo(7.5f, 4.5f); arcTo(3f, 3f, 0f, true, true, 7.49f, 4.5f); close()
            moveTo(16.5f, 4.5f); arcTo(3f, 3f, 0f, true, true, 16.49f, 4.5f); close()
            moveTo(7.5f, 13.5f); arcTo(3f, 3f, 0f, true, true, 7.49f, 13.5f); close()
            moveTo(16.5f, 13.5f); arcTo(3f, 3f, 0f, true, true, 16.49f, 13.5f); close()
        }
    }

    val ComposeEdit: ImageVector by lazy {
        strokedIcon("ComposeEdit", 1.85f) {
            moveTo(11f, 4f); lineTo(5f, 4f)
            arcTo(2f, 2f, 0f, false, false, 3f, 6f)
            lineTo(3f, 19f)
            arcTo(2f, 2f, 0f, false, false, 5f, 21f)
            lineTo(18f, 21f)
            arcTo(2f, 2f, 0f, false, false, 20f, 19f)
            lineTo(20f, 13f)
            moveTo(18.5f, 3.5f)
            arcTo(1.8f, 1.8f, 0f, false, true, 21f, 6f)
            lineTo(12f, 15f)
            lineTo(8.5f, 15.5f)
            lineTo(9f, 12f)
            close()
        }
    }

    val Pin: ImageVector by lazy {
        strokedIcon("Pin", 1.85f) {
            moveTo(14.5f, 3.5f); lineTo(20.5f, 9.5f)
            moveTo(15.5f, 4.5f); lineTo(10.5f, 9.5f); lineTo(6.5f, 10.5f); lineTo(13.5f, 17.5f); lineTo(14.5f, 13.5f); lineTo(19.5f, 8.5f)
            moveTo(10f, 14f); lineTo(4f, 20f)
        }
    }

    val Lock: ImageVector by lazy {
        strokedIcon("Lock", 1.85f) {
            moveTo(5f, 11f); lineTo(19f, 11f)
            arcTo(2f, 2f, 0f, false, true, 21f, 13f)
            lineTo(21f, 19f)
            arcTo(2f, 2f, 0f, false, true, 19f, 21f)
            lineTo(5f, 21f)
            arcTo(2f, 2f, 0f, false, true, 3f, 19f)
            lineTo(3f, 13f)
            arcTo(2f, 2f, 0f, false, true, 5f, 11f)
            close()
            moveTo(7.5f, 11f); lineTo(7.5f, 7.5f)
            arcTo(4.5f, 4.5f, 0f, false, true, 16.5f, 7.5f)
            lineTo(16.5f, 11f)
        }
    }

    val FolderPlus: ImageVector by lazy {
        strokedIcon("FolderPlus", 1.85f) {
            moveTo(3f, 7f)
            arcTo(2f, 2f, 0f, false, true, 5f, 5f)
            lineTo(9.5f, 5f); lineTo(11.5f, 7.5f); lineTo(19f, 7.5f)
            arcTo(2f, 2f, 0f, false, true, 21f, 9.5f)
            lineTo(21f, 18f)
            arcTo(2f, 2f, 0f, false, true, 19f, 20f)
            lineTo(5f, 20f)
            arcTo(2f, 2f, 0f, false, true, 3f, 18f)
            close()
            moveTo(12f, 11f); lineTo(12f, 16.5f)
            moveTo(9.25f, 13.75f); lineTo(14.75f, 13.75f)
        }
    }

    val Plugin: ImageVector by lazy {
        strokedIcon("Plugin", 1.85f) {
            moveTo(12f, 3f); arcTo(9f, 9f, 0f, true, true, 11.99f, 3f); close()
            moveTo(9.5f, 9f); lineTo(9.5f, 12.5f)
            moveTo(14.5f, 9f); lineTo(14.5f, 12.5f)
            moveTo(8.5f, 12.5f); lineTo(15.5f, 12.5f)
            moveTo(12f, 12.5f); lineTo(12f, 17f)
        }
    }

    val Paperclip: ImageVector by lazy {
        strokedIcon("Paperclip", 1.85f) {
            moveTo(16.5f, 6.5f)
            lineTo(8.5f, 14.5f)
            arcTo(2.2f, 2.2f, 0f, false, false, 11.6f, 17.6f)
            lineTo(19f, 10.2f)
            arcTo(4f, 4f, 0f, false, false, 13.3f, 4.5f)
            lineTo(5.8f, 12f)
            arcTo(5.5f, 5.5f, 0f, false, false, 13.6f, 19.8f)
            lineTo(19.5f, 13.9f)
        }
    }

    val Search: ImageVector by lazy {
        strokedIcon("Search", 1.95f) {
            moveTo(11f, 4f); arcTo(7f, 7f, 0f, true, true, 10.99f, 4f); close()
            moveTo(16.2f, 16.2f); lineTo(20.5f, 20.5f)
        }
    }

    val Archive: ImageVector by lazy {
        strokedIcon("Archive", 1.85f) {
            moveTo(3f, 5f); lineTo(21f, 5f); lineTo(21f, 9f); lineTo(3f, 9f); close()
            moveTo(5f, 9f); lineTo(5f, 19f)
            arcTo(1.5f, 1.5f, 0f, false, false, 6.5f, 20.5f)
            lineTo(17.5f, 20.5f)
            arcTo(1.5f, 1.5f, 0f, false, false, 19f, 19f)
            lineTo(19f, 9f)
            moveTo(9.5f, 13f); lineTo(14.5f, 13f)
        }
    }

    val Trash: ImageVector by lazy {
        strokedIcon("Trash", 1.85f) {
            moveTo(4f, 6.5f); lineTo(20f, 6.5f)
            moveTo(9f, 6.5f); lineTo(9f, 4.5f)
            arcTo(1f, 1f, 0f, false, true, 10f, 3.5f)
            lineTo(14f, 3.5f)
            arcTo(1f, 1f, 0f, false, true, 15f, 4.5f)
            lineTo(15f, 6.5f)
            moveTo(6f, 6.5f); lineTo(7f, 19.5f)
            arcTo(1.5f, 1.5f, 0f, false, false, 8.5f, 21f)
            lineTo(15.5f, 21f)
            arcTo(1.5f, 1.5f, 0f, false, false, 17f, 19.5f)
            lineTo(18f, 6.5f)
            moveTo(10f, 11f); lineTo(10f, 16.5f)
            moveTo(14f, 11f); lineTo(14f, 16.5f)
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokedIcon("ChevronRight", 1.9f) {
            moveTo(9f, 6f); lineTo(15f, 12f); lineTo(9f, 18f)
        }
    }

    val SettingsGear: ImageVector by lazy {
        strokedIcon("SettingsGear", 1.8f) {
            // Center hole
            moveTo(12f, 9f); arcTo(3f, 3f, 0f, true, true, 11.99f, 9f); close()
            // Outer 8-tooth cog silhouette
            moveTo(19.4f, 15f)
            lineTo(20.9f, 13.7f); lineTo(20.9f, 10.3f); lineTo(19.4f, 9f)
            lineTo(19.8f, 7f); lineTo(17.4f, 4.6f); lineTo(15.4f, 5f)
            lineTo(13.7f, 3.1f); lineTo(10.3f, 3.1f); lineTo(8.6f, 5f)
            lineTo(6.6f, 4.6f); lineTo(4.2f, 7f); lineTo(4.6f, 9f)
            lineTo(3.1f, 10.3f); lineTo(3.1f, 13.7f); lineTo(4.6f, 15f)
            lineTo(4.2f, 17f); lineTo(6.6f, 19.4f); lineTo(8.6f, 19f)
            lineTo(10.3f, 20.9f); lineTo(13.7f, 20.9f); lineTo(15.4f, 19f)
            lineTo(17.4f, 19.4f); lineTo(19.8f, 17f)
            close()
        }
    }
}
