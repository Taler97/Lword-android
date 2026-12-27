package com.retain.word.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Line icons copied from the reviewed HTML drafts (24-unit viewbox, round caps). */
object RetainIcons {
    private fun strokeIcon(
        name: String,
        strokeWidth: Float = 1.8f,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()

    val ArrowRight: ImageVector by lazy {
        strokeIcon("ArrowRight") { moveTo(5f, 12f); horizontalLineTo(19f); moveTo(13f, 6f); lineTo(19f, 12f); lineTo(13f, 18f) }
    }
    val ArrowLeft: ImageVector by lazy {
        strokeIcon("ArrowLeft", 2f) { moveTo(20f, 12f); horizontalLineTo(4f); moveTo(4f, 12f); lineTo(11f, 5f); moveTo(4f, 12f); lineTo(11f, 19f) }
    }
    val ChevronRight: ImageVector by lazy {
        strokeIcon("ChevronRight") { moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f) }
    }
    val ChevronLeft: ImageVector by lazy {
        strokeIcon("ChevronLeft") { moveTo(15f, 5f); lineTo(8f, 12f); lineTo(15f, 19f) }
    }
    val ArrowUpRight: ImageVector by lazy {
        strokeIcon("ArrowUpRight") { moveTo(7f, 17f); lineTo(17f, 7f); moveTo(8f, 7f); horizontalLineTo(17f); verticalLineTo(16f) }
    }
    val Check: ImageVector by lazy {
        strokeIcon("Check") { moveTo(5f, 12f); lineTo(9f, 16f); lineTo(19f, 6f) }
    }
    val Calendar: ImageVector by lazy {
        strokeIcon("Calendar") {
            moveTo(5f, 5f); horizontalLineTo(19f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, dx1 = 2f, dy1 = 2f)
            verticalLineTo(19f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
            horizontalLineTo(5f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
            verticalLineTo(7f)
            arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
            moveTo(16f, 3f); verticalLineTo(7f); moveTo(8f, 3f); verticalLineTo(7f); moveTo(3f, 10f); horizontalLineTo(21f)
        }
    }
    val BookOpen: ImageVector by lazy {
        strokeIcon("BookOpen") {
            moveTo(12f, 7f); verticalLineTo(21f)
            moveTo(3f, 18f)
            arcToRelative(1f, 1f, 0f, false, true, -1f, -1f)
            verticalLineTo(4f)
            arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
            horizontalLineToRelative(5f)
            arcToRelative(4f, 4f, 0f, false, true, 4f, 4f)
            arcToRelative(4f, 4f, 0f, false, true, 4f, -4f)
            horizontalLineToRelative(5f)
            arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
            verticalLineToRelative(13f)
            arcToRelative(1f, 1f, 0f, false, true, -1f, 1f)
            horizontalLineToRelative(-6f)
            arcToRelative(3f, 3f, 0f, false, false, -3f, 3f)
            arcToRelative(3f, 3f, 0f, false, false, -3f, -3f)
            close()
        }
    }
    val Bookmark: ImageVector by lazy {
        strokeIcon("Bookmark") {
            moveTo(6f, 3.5f); horizontalLineTo(18f); verticalLineTo(20.5f); lineTo(12f, 16.5f); lineTo(6f, 20.5f); close()
            moveTo(9f, 8f); horizontalLineTo(15f)
        }
    }
    val Person: ImageVector by lazy {
        strokeIcon("Person") {
            moveTo(8f, 8f)
            arcToRelative(4f, 4f, 0f, true, true, 8f, 0f)
            arcToRelative(4f, 4f, 0f, true, true, -8f, 0f)
            close()
            moveTo(4f, 21f); arcToRelative(8f, 8f, 0f, false, true, 16f, 0f)
        }
    }
    val Speaker: ImageVector by lazy {
        strokeIcon("Speaker", 2f) {
            moveTo(4f, 9.5f); horizontalLineTo(7f); lineTo(11f, 6.5f); verticalLineTo(17.5f); lineTo(7f, 14.5f); horizontalLineTo(4f); close()
            moveTo(15f, 9f); arcToRelative(4.2f, 4.2f, 0f, false, true, 0f, 6f)
            moveTo(17.7f, 6.3f); arcToRelative(8.2f, 8.2f, 0f, false, true, 0f, 11.4f)
        }
    }
    val Close: ImageVector by lazy {
        strokeIcon("Close", 2f) { moveTo(6f, 6f); lineTo(18f, 18f); moveTo(18f, 6f); lineTo(6f, 18f) }
    }
    val More: ImageVector by lazy {
        ImageVector.Builder(
            name = "More", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            listOf(5f to 12f, 12f to 12f, 19f to 12f).forEach { (x, y) ->
                path(fill = SolidColor(Color.Black)) {
                    moveTo(x - 1.7f, y)
                    arcToRelative(1.7f, 1.7f, 0f, true, true, 3.4f, 0f)
                    arcToRelative(1.7f, 1.7f, 0f, true, true, -3.4f, 0f)
                    close()
                }
            }
        }.build()
    }
}
