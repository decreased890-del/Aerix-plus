package git.artdeell.mojo.aerix.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight custom vector icon set for Aurora Console Liquid Glass UI.
 * Avoids bundling the multi-megabyte material-icons-extended dependency.
 */
object AuroraIcons {
    private fun strokeIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }

    val Play: ImageVector by lazy {
        strokeIcon("AuroraPlay") {
            path(fill = SolidColor(Color.White)) {
                moveTo(7f, 5f)
                lineTo(19f, 12f)
                lineTo(7f, 19f)
                close()
            }
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("AuroraSettings") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 9f)
                arcTo(3f, 3f, 0f, false, true, 15f, 12f)
                arcTo(3f, 3f, 0f, false, true, 12f, 15f)
                arcTo(3f, 3f, 0f, false, true, 9f, 12f)
                arcTo(3f, 3f, 0f, false, true, 12f, 9f)
                close()
                moveTo(19.4f, 15f)
                lineTo(20.9f, 16.2f)
                lineTo(19f, 19.5f)
                lineTo(17.1f, 18.8f)
                lineTo(15.6f, 19.7f)
                lineTo(15.2f, 21.6f)
                lineTo(11.4f, 21.6f)
                lineTo(11f, 19.7f)
                lineTo(9.4f, 18.8f)
                lineTo(7.6f, 19.5f)
                lineTo(5.7f, 16.2f)
                lineTo(7.2f, 15f)
                lineTo(7.2f, 13.1f)
                lineTo(7.2f, 10.9f)
                lineTo(5.7f, 9.7f)
                lineTo(7.6f, 6.4f)
                lineTo(9.4f, 7.1f)
                lineTo(11f, 6.2f)
                lineTo(11.4f, 4.3f)
                lineTo(15.2f, 4.3f)
                lineTo(15.6f, 6.2f)
                lineTo(17.1f, 7.1f)
                lineTo(19f, 6.4f)
                lineTo(20.9f, 9.7f)
                lineTo(19.4f, 10.9f)
                close()
            }
        }
    }

    val Back: ImageVector by lazy {
        strokeIcon("AuroraBack") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15f, 5f)
                lineTo(8f, 12f)
                lineTo(15f, 19f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        strokeIcon("AuroraPlus") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("AuroraSearch") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(11f, 4.5f)
                arcTo(6.5f, 6.5f, 0f, false, true, 17.5f, 11f)
                arcTo(6.5f, 6.5f, 0f, false, true, 11f, 17.5f)
                arcTo(6.5f, 6.5f, 0f, false, true, 4.5f, 11f)
                arcTo(6.5f, 6.5f, 0f, false, true, 11f, 4.5f)
                close()
                moveTo(16f, 16f); lineTo(20f, 20f)
            }
        }
    }

    val Edit: ImageVector by lazy {
        strokeIcon("AuroraEdit") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 20f)
                lineTo(5f, 15.5f)
                lineTo(15.5f, 5f)
                lineTo(19f, 8.5f)
                lineTo(8.5f, 19f)
                close()
                moveTo(13.5f, 7f); lineTo(17f, 10.5f)
            }
        }
    }

    val Sparkle: ImageVector by lazy {
        strokeIcon("AuroraSparkle") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 3f)
                quadTo(13.2f, 9.8f, 20f, 11f)
                quadTo(13.2f, 12.2f, 12f, 19f)
                quadTo(10.8f, 12.2f, 4f, 11f)
                quadTo(10.8f, 9.8f, 12f, 3f)
                close()
            }
        }
    }

    val Clock: ImageVector by lazy {
        strokeIcon("AuroraClock") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 4f)
                arcTo(8f, 8f, 0f, false, true, 20f, 12f)
                arcTo(8f, 8f, 0f, false, true, 12f, 20f)
                arcTo(8f, 8f, 0f, false, true, 4f, 12f)
                arcTo(8f, 8f, 0f, false, true, 12f, 4f)
                close()
                moveTo(12f, 7.5f); lineTo(12f, 12.5f); lineTo(15.5f, 14.2f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("AuroraRefresh") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 12f)
                arcTo(7f, 7f, 0f, true, true, 16.5f, 6.7f)
                moveTo(19f, 4.5f); lineTo(19f, 8.5f); lineTo(15f, 8.5f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        strokeIcon("AuroraTrash") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(9f, 7f); lineTo(9f, 4.5f); lineTo(15f, 4.5f); lineTo(15f, 7f)
                moveTo(6.5f, 7f); lineTo(7.5f, 19.5f); lineTo(16.5f, 19.5f); lineTo(17.5f, 7f)
            }
        }
    }

    val Crosshair: ImageVector by lazy {
        strokeIcon("AuroraCrosshair") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 5f)
                arcTo(7f, 7f, 0f, false, true, 19f, 12f)
                arcTo(7f, 7f, 0f, false, true, 12f, 19f)
                arcTo(7f, 7f, 0f, false, true, 5f, 12f)
                arcTo(7f, 7f, 0f, false, true, 12f, 5f)
                close()
                moveTo(12f, 2.5f); lineTo(12f, 7f)
                moveTo(12f, 17f); lineTo(12f, 21.5f)
                moveTo(2.5f, 12f); lineTo(7f, 12f)
                moveTo(17f, 12f); lineTo(21.5f, 12f)
            }
        }
    }

    val Layers: ImageVector by lazy {
        strokeIcon("AuroraLayers") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4f); lineTo(20f, 8.5f); lineTo(12f, 13f); lineTo(4f, 8.5f); close()
                moveTo(4f, 12.5f); lineTo(12f, 17f); lineTo(20f, 12.5f)
                moveTo(4f, 16.5f); lineTo(12f, 21f); lineTo(20f, 16.5f)
            }
        }
    }

    val Gamepad: ImageVector by lazy {
        strokeIcon("AuroraGamepad") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 8f); lineTo(18f, 8f)
                quadTo(21f, 8f, 21f, 12f)
                quadTo(21f, 17f, 17.5f, 17f)
                lineTo(15f, 14.5f); lineTo(9f, 14.5f); lineTo(6.5f, 17f)
                quadTo(3f, 17f, 3f, 12f)
                quadTo(3f, 8f, 6f, 8f)
                close()
                moveTo(8f, 11f); lineTo(8f, 13f)
                moveTo(7f, 12f); lineTo(9f, 12f)
            }
        }
    }

    val Mic: ImageVector by lazy {
        strokeIcon("AuroraMic") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4f)
                quadTo(15f, 4f, 15f, 7f); lineTo(15f, 11f)
                quadTo(15f, 14f, 12f, 14f)
                quadTo(9f, 14f, 9f, 11f); lineTo(9f, 7f)
                quadTo(9f, 4f, 12f, 4f); close()
                moveTo(6f, 11f); arcTo(6f, 6f, 0f, false, false, 18f, 11f)
                moveTo(12f, 17f); lineTo(12f, 20.5f)
            }
        }
    }

    val Grid: ImageVector by lazy {
        strokeIcon("AuroraGrid") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 4f); lineTo(10f, 4f); lineTo(10f, 10f); lineTo(4f, 10f); close()
                moveTo(14f, 4f); lineTo(20f, 4f); lineTo(20f, 10f); lineTo(14f, 10f); close()
                moveTo(4f, 14f); lineTo(10f, 14f); lineTo(10f, 20f); lineTo(4f, 20f); close()
                moveTo(14f, 14f); lineTo(20f, 14f); lineTo(20f, 20f); lineTo(14f, 20f); close()
            }
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("AuroraCheck") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 7f)
            }
        }
    }

    val Image: ImageVector by lazy {
        strokeIcon("AuroraImage") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 5f); lineTo(20f, 5f); lineTo(20f, 19f); lineTo(4f, 19f); close()
                moveTo(4f, 15.5f); lineTo(9f, 10.5f); lineTo(13.5f, 15f); lineTo(16.5f, 12f); lineTo(20f, 15.5f)
            }
        }
    }

    val User: ImageVector by lazy {
        strokeIcon("AuroraUser") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 5f)
                arcTo(3.5f, 3.5f, 0f, false, true, 15.5f, 8.5f)
                arcTo(3.5f, 3.5f, 0f, false, true, 12f, 12f)
                arcTo(3.5f, 3.5f, 0f, false, true, 8.5f, 8.5f)
                arcTo(3.5f, 3.5f, 0f, false, true, 12f, 5f)
                close()
                moveTo(5f, 19.5f)
                quadTo(5f, 14.5f, 12f, 14.5f)
                quadTo(19f, 14.5f, 19f, 19.5f)
            }
        }
    }

    val Person: ImageVector get() = User

    val Home: ImageVector by lazy {
        strokeIcon("AuroraHome") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 10.5f)
                lineTo(12f, 3.5f)
                lineTo(20.5f, 10.5f)
                moveTo(5.5f, 9.5f)
                lineTo(5.5f, 19.5f)
                lineTo(18.5f, 19.5f)
                lineTo(18.5f, 9.5f)
                moveTo(10f, 19.5f)
                lineTo(10f, 14f)
                lineTo(14f, 14f)
                lineTo(14f, 19.5f)
            }
        }
    }

    val Download: ImageVector by lazy {
        strokeIcon("AuroraDownload") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4f)
                lineTo(12f, 15f)
                moveTo(7.5f, 10.5f)
                lineTo(12f, 15.5f)
                lineTo(16.5f, 10.5f)
                moveTo(5f, 19.5f)
                lineTo(19f, 19.5f)
            }
        }
    }

    val Globe: ImageVector by lazy {
        strokeIcon("AuroraGlobe") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, false, true, 12f, 20.5f)
                arcTo(8.5f, 8.5f, 0f, false, true, 12f, 3.5f)
                close()
                moveTo(3.5f, 12f)
                lineTo(20.5f, 12f)
                moveTo(12f, 3.5f)
                quadTo(7.5f, 12f, 12f, 20.5f)
                moveTo(12f, 3.5f)
                quadTo(16.5f, 12f, 12f, 20.5f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokeIcon("AuroraChevronRight") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.5f, 6f)
                lineTo(15.5f, 12f)
                lineTo(9.5f, 18f)
            }
        }
    }

    val Folder: ImageVector by lazy {
        strokeIcon("AuroraFolder") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 7f)
                lineTo(9f, 7f)
                lineTo(11f, 9f)
                lineTo(20.5f, 9f)
                lineTo(20.5f, 18.5f)
                lineTo(3.5f, 18.5f)
                close()
            }
        }
    }

    val Palette: ImageVector by lazy {
        strokeIcon("AuroraPalette") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, false, true, 20.5f, 12f)
                arcTo(3f, 3f, 0f, false, true, 17.5f, 15f)
                lineTo(15f, 15f)
                arcTo(2f, 2f, 0f, false, false, 13f, 17f)
                lineTo(13f, 18.5f)
                arcTo(2f, 2f, 0f, false, true, 11f, 20.5f)
                arcTo(8.5f, 8.5f, 0f, false, true, 12f, 3.5f)
                close()
            }
        }
    }
}
