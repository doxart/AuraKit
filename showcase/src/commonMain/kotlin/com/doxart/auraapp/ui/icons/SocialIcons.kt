package com.doxart.auraapp.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object SocialIcons {

    private val strokeBrush = SolidColor(Color.Black)

    val HeartOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "HeartOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 20.5f)
                curveTo(12f, 20.5f, 3.5f, 15.2f, 3.5f, 9.2f)
                curveTo(3.5f, 6.1f, 5.9f, 3.8f, 8.8f, 3.8f)
                curveTo(10.5f, 3.8f, 11.5f, 4.7f, 12f, 5.7f)
                curveTo(12.5f, 4.7f, 13.5f, 3.8f, 15.2f, 3.8f)
                curveTo(18.1f, 3.8f, 20.5f, 6.1f, 20.5f, 9.2f)
                curveTo(20.5f, 15.2f, 12f, 20.5f, 12f, 20.5f)
                close()
            }
        }.build()
    }

    val HeartFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "HeartFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = strokeBrush,
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(12f, 21f)
                curveTo(11.7f, 21f, 11.4f, 20.9f, 11.1f, 20.7f)
                curveTo(10.3f, 20.2f, 3f, 15.4f, 3f, 9.2f)
                curveTo(3f, 5.8f, 5.6f, 3.3f, 8.8f, 3.3f)
                curveTo(10.3f, 3.3f, 11.4f, 4.0f, 12f, 4.9f)
                curveTo(12.6f, 4.0f, 13.7f, 3.3f, 15.2f, 3.3f)
                curveTo(18.4f, 3.3f, 21f, 5.8f, 21f, 9.2f)
                curveTo(21f, 15.4f, 13.7f, 20.2f, 12.9f, 20.7f)
                curveTo(12.6f, 20.9f, 12.3f, 21f, 12f, 21f)
                close()
            }
        }.build()
    }

    val Comment: ImageVector by lazy {
        ImageVector.Builder(
            name = "Comment",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.5f, 11.8f)
                curveTo(20.5f, 16.4f, 16.7f, 20.1f, 12f, 20.1f)
                curveTo(10.6f, 20.1f, 9.3f, 19.8f, 8.2f, 19.2f)
                lineTo(3.8f, 20.3f)
                lineTo(4.9f, 16.2f)
                curveTo(4.0f, 14.9f, 3.5f, 13.4f, 3.5f, 11.8f)
                curveTo(3.5f, 7.2f, 7.3f, 3.5f, 12f, 3.5f)
                curveTo(16.7f, 3.5f, 20.5f, 7.2f, 20.5f, 11.8f)
                close()
            }
        }.build()
    }

    val PaperPlane: ImageVector by lazy {
        ImageVector.Builder(
            name = "PaperPlane",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21f, 3.5f)
                lineTo(10.5f, 14f)
                moveTo(21f, 3.5f)
                lineTo(14.5f, 20.5f)
                lineTo(10.5f, 14f)
                lineTo(3.5f, 10f)
                lineTo(21f, 3.5f)
                close()
            }
        }.build()
    }

    val BookmarkOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "BookmarkOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 4.5f)
                curveTo(6f, 3.9f, 6.4f, 3.5f, 7f, 3.5f)
                horizontalLineTo(17f)
                curveTo(17.6f, 3.5f, 18f, 3.9f, 18f, 4.5f)
                verticalLineTo(20.5f)
                lineTo(12f, 16.5f)
                lineTo(6f, 20.5f)
                verticalLineTo(4.5f)
                close()
            }
        }.build()
    }

    val BookmarkFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "BookmarkFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = strokeBrush) {
                moveTo(6f, 4.5f)
                curveTo(6f, 3.7f, 6.7f, 3f, 7.5f, 3f)
                horizontalLineTo(16.5f)
                curveTo(17.3f, 3f, 18f, 3.7f, 18f, 4.5f)
                verticalLineTo(20.5f)
                curveTo(18f, 21f, 17.4f, 21.3f, 17f, 21f)
                lineTo(12f, 17.3f)
                lineTo(7f, 21f)
                curveTo(6.6f, 21.3f, 6f, 21f, 6f, 20.5f)
                verticalLineTo(4.5f)
                close()
            }
        }.build()
    }

    val Compass: ImageVector by lazy {
        ImageVector.Builder(
            name = "Compass",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 21f)
                curveTo(16.97f, 21f, 21f, 16.97f, 21f, 12f)
                curveTo(21f, 7.03f, 16.97f, 3f, 12f, 3f)
                curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
                curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
                close()
                moveTo(15.8f, 8.2f)
                lineTo(13.6f, 13.6f)
                lineTo(8.2f, 15.8f)
                lineTo(10.4f, 10.4f)
                lineTo(15.8f, 8.2f)
                close()
            }
        }.build()
    }

    val ReelsPlay: ImageVector by lazy {
        ImageVector.Builder(
            name = "ReelsPlay",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 3.5f)
                horizontalLineTo(17.5f)
                curveTo(19.2f, 3.5f, 20.5f, 4.8f, 20.5f, 6.5f)
                verticalLineTo(17.5f)
                curveTo(20.5f, 19.2f, 19.2f, 20.5f, 17.5f, 20.5f)
                horizontalLineTo(6.5f)
                curveTo(4.8f, 20.5f, 3.5f, 19.2f, 3.5f, 17.5f)
                verticalLineTo(6.5f)
                curveTo(3.5f, 4.8f, 4.8f, 3.5f, 6.5f, 3.5f)
                close()
                moveTo(3.5f, 8.5f)
                horizontalLineTo(20.5f)
                moveTo(9.5f, 3.5f)
                lineTo(11.5f, 8.5f)
                moveTo(15f, 3.5f)
                lineTo(17f, 8.5f)
                moveTo(10f, 11.8f)
                lineTo(15.2f, 14.6f)
                lineTo(10f, 17.4f)
                verticalLineTo(11.8f)
                close()
            }
        }.build()
    }

    val Person: ImageVector by lazy {
        ImageVector.Builder(
            name = "Person",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 12f)
                curveTo(14.49f, 12f, 16.5f, 9.99f, 16.5f, 7.5f)
                curveTo(16.5f, 5.01f, 14.49f, 3f, 12f, 3f)
                curveTo(9.51f, 3f, 7.5f, 5.01f, 7.5f, 7.5f)
                curveTo(7.5f, 9.99f, 9.51f, 12f, 12f, 12f)
                close()
                moveTo(4.5f, 20.5f)
                curveTo(4.5f, 17.1f, 7.8f, 15f, 12f, 15f)
                curveTo(16.2f, 15f, 19.5f, 17.1f, 19.5f, 20.5f)
            }
        }.build()
    }

    val MoreHorizontal: ImageVector by lazy {
        ImageVector.Builder(
            name = "MoreHorizontal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            listOf(6f, 12f, 18f).forEach { cx ->
                path(fill = strokeBrush) {
                    moveTo(cx + 1.6f, 12f)
                    curveTo(cx + 1.6f, 12.88f, cx + 0.88f, 13.6f, cx, 13.6f)
                    curveTo(cx - 0.88f, 13.6f, cx - 1.6f, 12.88f, cx - 1.6f, 12f)
                    curveTo(cx - 1.6f, 11.12f, cx - 0.88f, 10.4f, cx, 10.4f)
                    curveTo(cx + 0.88f, 10.4f, cx + 1.6f, 11.12f, cx + 1.6f, 12f)
                    close()
                }
            }
        }.build()
    }

    val Verified: ImageVector by lazy {
        ImageVector.Builder(
            name = "Verified",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = strokeBrush,
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(12f, 2f)
                lineTo(14.6f, 3.8f)
                lineTo(17.8f, 3.6f)
                lineTo(19.1f, 6.5f)
                lineTo(21.7f, 8.4f)
                lineTo(21.1f, 11.6f)
                lineTo(22.2f, 14.6f)
                lineTo(19.8f, 16.8f)
                lineTo(19.1f, 19.9f)
                lineTo(15.9f, 20.5f)
                lineTo(13.6f, 22.6f)
                lineTo(10.4f, 21.5f)
                lineTo(7.4f, 22.1f)
                lineTo(5.6f, 19.4f)
                lineTo(2.7f, 18.2f)
                lineTo(3.1f, 15f)
                lineTo(1.5f, 12.2f)
                lineTo(3.5f, 9.7f)
                lineTo(3.7f, 6.5f)
                lineTo(6.7f, 5.4f)
                lineTo(8.9f, 3.1f)
                close()
                // Cutout checkmark (punched cleanly via EvenOdd)
                moveTo(15.3f, 8.6f)
                lineTo(16.8f, 10.1f)
                lineTo(10.9f, 16.0f)
                lineTo(7.2f, 12.3f)
                lineTo(8.7f, 10.8f)
                lineTo(10.9f, 13.0f)
                close()
            }
        }.build()
    }

    val Grid: ImageVector by lazy {
        ImageVector.Builder(
            name = "Grid",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 4f)
                horizontalLineTo(20f)
                verticalLineTo(20f)
                horizontalLineTo(4f)
                close()
                moveTo(9.33f, 4f)
                verticalLineTo(20f)
                moveTo(14.66f, 4f)
                verticalLineTo(20f)
                moveTo(4f, 9.33f)
                horizontalLineTo(20f)
                moveTo(4f, 14.66f)
                horizontalLineTo(20f)
            }
        }.build()
    }

    val Tagged: ImageVector by lazy {
        ImageVector.Builder(
            name = "Tagged",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 6f)
                horizontalLineTo(9.2f)
                lineTo(12f, 3.2f)
                lineTo(14.8f, 6f)
                horizontalLineTo(19f)
                curveTo(19.8f, 6f, 20.5f, 6.7f, 20.5f, 7.5f)
                verticalLineTo(18.5f)
                curveTo(20.5f, 19.3f, 19.8f, 20f, 19f, 20f)
                horizontalLineTo(5f)
                curveTo(4.2f, 20f, 3.5f, 19.3f, 3.5f, 18.5f)
                verticalLineTo(7.5f)
                curveTo(3.5f, 6.7f, 4.2f, 6f, 5f, 6f)
                close()
                moveTo(12f, 13.5f)
                curveTo(13.38f, 13.5f, 14.5f, 12.38f, 14.5f, 11f)
                curveTo(14.5f, 9.62f, 13.38f, 8.5f, 12f, 8.5f)
                curveTo(10.62f, 8.5f, 9.5f, 9.62f, 9.5f, 11f)
                curveTo(9.5f, 12.38f, 10.62f, 13.5f, 12f, 13.5f)
                close()
                moveTo(7.5f, 19.5f)
                curveTo(8.1f, 17.1f, 9.9f, 15.8f, 12f, 15.8f)
                curveTo(14.1f, 15.8f, 15.9f, 17.1f, 16.5f, 19.5f)
            }
        }.build()
    }

    val MusicNote: ImageVector by lazy {
        ImageVector.Builder(
            name = "MusicNote",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 18f)
                verticalLineTo(6.5f)
                lineTo(19f, 4.5f)
                verticalLineTo(16f)
                moveTo(6.5f, 20.5f)
                curveTo(7.88f, 20.5f, 9f, 19.38f, 9f, 18f)
                curveTo(9f, 16.62f, 7.88f, 15.5f, 6.5f, 15.5f)
                curveTo(5.12f, 15.5f, 4f, 16.62f, 4f, 18f)
                curveTo(4f, 19.38f, 5.12f, 20.5f, 6.5f, 20.5f)
                close()
                moveTo(16.5f, 18.5f)
                curveTo(17.88f, 18.5f, 19f, 17.38f, 19f, 16f)
                curveTo(19f, 14.62f, 17.88f, 13.5f, 16.5f, 13.5f)
                curveTo(15.12f, 13.5f, 14f, 14.62f, 14f, 16f)
                curveTo(14f, 17.38f, 15.12f, 18.5f, 16.5f, 18.5f)
                close()
            }
        }.build()
    }

    val VolumeOn: ImageVector by lazy {
        ImageVector.Builder(
            name = "VolumeOn",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 5.5f)
                lineTo(6.5f, 9.2f)
                horizontalLineTo(3.5f)
                verticalLineTo(14.8f)
                horizontalLineTo(6.5f)
                lineTo(11f, 18.5f)
                verticalLineTo(5.5f)
                close()
                moveTo(15.2f, 8.8f)
                curveTo(16.8f, 10.4f, 16.8f, 13.6f, 15.2f, 15.2f)
                moveTo(18.2f, 6.2f)
                curveTo(21.2f, 9.2f, 21.2f, 14.8f, 18.2f, 17.8f)
            }
        }.build()
    }

    val VolumeOff: ImageVector by lazy {
        ImageVector.Builder(
            name = "VolumeOff",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 5.5f)
                lineTo(6.5f, 9.2f)
                horizontalLineTo(3.5f)
                verticalLineTo(14.8f)
                horizontalLineTo(6.5f)
                lineTo(11f, 18.5f)
                verticalLineTo(5.5f)
                close()
                moveTo(16f, 9.5f)
                lineTo(20.5f, 14.5f)
                moveTo(20.5f, 9.5f)
                lineTo(16f, 14.5f)
            }
        }.build()
    }

    val Moon: ImageVector by lazy {
        ImageVector.Builder(
            name = "Moon",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.2f, 14.4f)
                curveTo(19.1f, 14.9f, 17.9f, 15.2f, 16.6f, 15.2f)
                curveTo(12.2f, 15.2f, 8.6f, 11.6f, 8.6f, 7.2f)
                curveTo(8.6f, 5.9f, 8.9f, 4.7f, 9.4f, 3.6f)
                curveTo(5.9f, 4.7f, 3.5f, 8.0f, 3.5f, 11.9f)
                curveTo(3.5f, 16.7f, 7.4f, 20.5f, 12.2f, 20.5f)
                curveTo(16.1f, 20.5f, 19.3f, 18.0f, 20.2f, 14.4f)
                close()
            }
        }.build()
    }

    val Camera: ImageVector by lazy {
        ImageVector.Builder(
            name = "Camera",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 8.5f)
                curveTo(4f, 7.4f, 4.9f, 6.5f, 6f, 6.5f)
                horizontalLineTo(8.2f)
                lineTo(9.6f, 4.5f)
                horizontalLineTo(14.4f)
                lineTo(15.8f, 6.5f)
                horizontalLineTo(18f)
                curveTo(19.1f, 6.5f, 20f, 7.4f, 20f, 8.5f)
                verticalLineTo(17.5f)
                curveTo(20f, 18.6f, 19.1f, 19.5f, 18f, 19.5f)
                horizontalLineTo(6f)
                curveTo(4.9f, 19.5f, 4f, 18.6f, 4f, 17.5f)
                verticalLineTo(8.5f)
                close()
                moveTo(12f, 16f)
                curveTo(13.93f, 16f, 15.5f, 14.43f, 15.5f, 12.5f)
                curveTo(15.5f, 10.57f, 13.93f, 9f, 12f, 9f)
                curveTo(10.07f, 9f, 8.5f, 10.57f, 8.5f, 12.5f)
                curveTo(8.5f, 14.43f, 10.07f, 16f, 12f, 16f)
                close()
            }
        }.build()
    }

    val Sparkles: ImageVector by lazy {
        ImageVector.Builder(
            name = "Sparkles",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(13.8f, 8.7f)
                lineTo(19.5f, 10.5f)
                lineTo(13.8f, 12.3f)
                lineTo(12f, 18f)
                lineTo(10.2f, 12.3f)
                lineTo(4.5f, 10.5f)
                lineTo(10.2f, 8.7f)
                close()
                moveTo(18.5f, 15f)
                lineTo(19.3f, 17.2f)
                lineTo(21.5f, 18f)
                lineTo(19.3f, 18.8f)
                lineTo(18.5f, 21f)
                lineTo(17.7f, 18.8f)
                lineTo(15.5f, 18f)
                lineTo(17.7f, 17.2f)
                close()
            }
        }.build()
    }

    val Lock: ImageVector by lazy {
        ImageVector.Builder(
            name = "Lock",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 11f)
                horizontalLineTo(17.5f)
                curveTo(18.6f, 11f, 19.5f, 11.9f, 19.5f, 13f)
                verticalLineTo(18.5f)
                curveTo(19.5f, 19.6f, 18.6f, 20.5f, 17.5f, 20.5f)
                horizontalLineTo(6.5f)
                curveTo(5.4f, 20.5f, 4.5f, 19.6f, 4.5f, 18.5f)
                verticalLineTo(13f)
                curveTo(4.5f, 11.9f, 5.4f, 11f, 6.5f, 11f)
                close()
                moveTo(8.5f, 11f)
                verticalLineTo(7.5f)
                curveTo(8.5f, 5.57f, 10.07f, 4f, 12f, 4f)
                curveTo(13.93f, 4f, 15.5f, 5.57f, 15.5f, 7.5f)
                verticalLineTo(11f)
            }
        }.build()
    }

    val MapPin: ImageVector by lazy {
        ImageVector.Builder(
            name = "MapPin",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = strokeBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 21f)
                curveTo(12f, 21f, 18.5f, 15.2f, 18.5f, 10f)
                curveTo(18.5f, 6.41f, 15.59f, 3.5f, 12f, 3.5f)
                curveTo(8.41f, 3.5f, 5.5f, 6.41f, 5.5f, 10f)
                curveTo(5.5f, 15.2f, 12f, 21f, 12f, 21f)
                close()
                moveTo(12f, 12.2f)
                curveTo(13.22f, 12.2f, 14.2f, 11.22f, 14.2f, 10f)
                curveTo(14.2f, 8.78f, 13.22f, 7.8f, 12f, 7.8f)
                curveTo(10.78f, 7.8f, 9.8f, 8.78f, 9.8f, 10f)
                curveTo(9.8f, 11.22f, 10.78f, 12.2f, 12f, 12.2f)
                close()
            }
        }.build()
    }
}
