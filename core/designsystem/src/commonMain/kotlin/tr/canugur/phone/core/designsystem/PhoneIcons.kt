package tr.canugur.phone.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Crisp 24dp Material Symbols vector icons (zero emoji fallbacks, zero extended-icon APK bloat).
 */
object PhoneIcons {

    val Phone: ImageVector by lazy {
        materialIcon("Phone") {
            moveTo(6.62f, 10.79f)
            curveToRelative(1.44f, 2.83f, 3.76f, 5.14f, 6.59f, 6.59f)
            lineToRelative(2.2f, -2.2f)
            curveToRelative(0.27f, -0.27f, 0.67f, -0.36f, 1.02f, -0.24f)
            curveToRelative(1.12f, 0.37f, 2.33f, 0.57f, 3.57f, 0.57f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            verticalLineTo(20f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            curveToRelative(-9.39f, 0f, -17f, -7.61f, -17f, -17f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(3.5f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            curveToRelative(0f, 1.25f, 0.2f, 2.45f, 0.57f, 3.57f)
            curveToRelative(0.11f, 0.35f, 0.03f, 0.74f, -0.25f, 1.02f)
            lineToRelative(-2.2f, 2.2f)
            close()
        }
    }

    val CallEnd: ImageVector by lazy {
        materialIcon("CallEnd") {
            moveTo(12f, 9f)
            curveToRelative(-1.6f, 0f, -3.15f, 0.25f, -4.6f, 0.72f)
            verticalLineToRelative(3.1f)
            curveToRelative(0f, 0.39f, -0.23f, 0.74f, -0.56f, 0.9f)
            curveToRelative(-0.98f, 0.49f, -1.87f, 1.12f, -2.66f, 1.85f)
            curveToRelative(-0.18f, 0.18f, -0.43f, 0.28f, -0.7f, 0.28f)
            curveToRelative(-0.28f, 0f, -0.53f, -0.11f, -0.71f, -0.29f)
            lineTo(0.29f, 13.08f)
            curveToRelative(-0.18f, -0.17f, -0.29f, -0.42f, -0.29f, -0.7f)
            curveToRelative(0f, -0.28f, 0.11f, -0.53f, 0.29f, -0.71f)
            curveToRelative(3.34f, -3.27f, 7.83f, -5.29f, 11.71f, -5.29f)
            reflectiveCurveToRelative(8.37f, 2.02f, 11.71f, 5.29f)
            curveToRelative(0.18f, 0.18f, 0.29f, 0.43f, 0.29f, 0.71f)
            curveToRelative(0f, 0.28f, -0.11f, 0.53f, -0.29f, 0.7f)
            lineToRelative(-2.48f, 2.48f)
            curveToRelative(-0.18f, 0.18f, -0.43f, 0.29f, -0.71f, 0.29f)
            curveToRelative(-0.27f, 0f, -0.52f, -0.11f, -0.7f, -0.28f)
            curveToRelative(-0.79f, -0.74f, -1.69f, -1.36f, -2.67f, -1.85f)
            curveToRelative(-0.33f, -0.16f, -0.56f, -0.5f, -0.56f, -0.9f)
            verticalLineToRelative(-3.1f)
            curveTo(15.15f, 9.25f, 13.6f, 9f, 12f, 9f)
            close()
        }
    }

    val Home: ImageVector by lazy {
        materialIcon("Home") {
            moveTo(10f, 20f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(-8f)
            horizontalLineToRelative(3f)
            lineTo(12f, 3f)
            lineTo(2f, 12f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(8f)
            close()
        }
    }

    val Dialpad: ImageVector by lazy {
        materialIcon("Dialpad") {
            circle(6f, 5f, 2f)
            circle(12f, 5f, 2f)
            circle(18f, 5f, 2f)
            circle(6f, 11f, 2f)
            circle(12f, 11f, 2f)
            circle(18f, 11f, 2f)
            circle(6f, 17f, 2f)
            circle(12f, 17f, 2f)
            circle(18f, 17f, 2f)
            circle(12f, 22f, 1.7f)
        }
    }

    val GraphicEq: ImageVector by lazy {
        materialIcon("GraphicEq") {
            moveTo(7f, 18f)
            horizontalLineToRelative(2f)
            verticalLineTo(6f)
            horizontalLineTo(7f)
            verticalLineToRelative(12f)
            close()
            moveTo(11f, 22f)
            horizontalLineToRelative(2f)
            verticalLineTo(2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(20f)
            close()
            moveTo(3f, 14f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-4f)
            horizontalLineTo(3f)
            verticalLineToRelative(4f)
            close()
            moveTo(15f, 18f)
            horizontalLineToRelative(2f)
            verticalLineTo(6f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(12f)
            close()
            moveTo(19f, 10f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-2f)
            close()
        }
    }

    val CloudSync: ImageVector by lazy {
        materialIcon("CloudSync") {
            moveTo(19.35f, 10.04f)
            curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
            curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
            curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
            curveToRelative(0f, 3.31f, 2.69f, 6f, 6f, 6f)
            horizontalLineToRelative(13f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            curveToRelative(0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
            close()
        }
    }

    val Search: ImageVector by lazy {
        materialIcon("Search") {
            moveTo(15.5f, 14f)
            horizontalLineToRelative(-0.79f)
            lineToRelative(-0.28f, -0.27f)
            curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
            curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
            reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
            reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
            curveToRelative(1.61f, 0f, 3.09f, -0.59f, 4.23f, -1.57f)
            lineToRelative(0.27f, 0.28f)
            verticalLineToRelative(0.79f)
            lineToRelative(5f, 4.99f)
            lineTo(20.49f, 19f)
            lineToRelative(-4.99f, -5f)
            close()
            moveTo(9.5f, 14f)
            curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
            reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
            reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
            reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
            close()
        }
    }

    val Close: ImageVector by lazy {
        materialIcon("Close") {
            moveTo(19f, 6.41f)
            lineTo(17.59f, 5f)
            lineTo(12f, 10.59f)
            lineTo(6.41f, 5f)
            lineTo(5f, 6.41f)
            lineTo(10.59f, 12f)
            lineTo(5f, 17.59f)
            lineTo(6.41f, 19f)
            lineTo(12f, 13.41f)
            lineTo(17.59f, 19f)
            lineTo(19f, 17.59f)
            lineTo(13.41f, 12f)
            close()
        }
    }

    val Backspace: ImageVector by lazy {
        materialIcon("Backspace") {
            moveTo(22f, 3f)
            horizontalLineTo(7f)
            curveToRelative(-0.69f, 0f, -1.23f, 0.35f, -1.59f, 0.88f)
            lineTo(0f, 12f)
            lineToRelative(5.41f, 8.11f)
            curveToRelative(0.36f, 0.53f, 0.9f, 0.89f, 1.59f, 0.89f)
            horizontalLineToRelative(15f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(19f, 15.59f)
            lineTo(17.59f, 17f)
            lineTo(14f, 13.41f)
            lineTo(10.41f, 17f)
            lineTo(9f, 15.59f)
            lineTo(12.59f, 12f)
            lineTo(9f, 8.41f)
            lineTo(10.41f, 7f)
            lineTo(14f, 10.59f)
            lineTo(17.59f, 7f)
            lineTo(19f, 8.41f)
            lineTo(15.41f, 12f)
            lineTo(19f, 15.59f)
            close()
        }
    }

    val CallReceived: ImageVector by lazy {
        materialIcon("CallReceived") {
            moveTo(20f, 5.41f)
            lineTo(18.59f, 4f)
            lineTo(7f, 15.59f)
            verticalLineTo(9f)
            horizontalLineTo(5f)
            verticalLineToRelative(10f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(-2f)
            horizontalLineTo(8.41f)
            close()
        }
    }

    val CallMade: ImageVector by lazy {
        materialIcon("CallMade") {
            moveTo(9f, 5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(6.59f)
            lineTo(4f, 18.59f)
            lineTo(5.41f, 20f)
            lineTo(17f, 8.41f)
            verticalLineTo(15f)
            horizontalLineToRelative(2f)
            verticalLineTo(5f)
            close()
        }
    }

    val CallMissed: ImageVector by lazy {
        materialIcon("CallMissed") {
            moveTo(19.59f, 7f)
            lineTo(12f, 14.59f)
            lineTo(6.41f, 9f)
            horizontalLineTo(11f)
            verticalLineTo(7f)
            horizontalLineTo(3f)
            verticalLineToRelative(8f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-4.59f)
            lineToRelative(7f, 7f)
            lineToRelative(9f, -9f)
            close()
        }
    }

    val Mic: ImageVector by lazy {
        materialIcon("Mic") {
            moveTo(12f, 14f)
            curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            reflectiveCurveTo(9f, 3.34f, 9f, 5f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
            close()
            moveTo(17f, 11f)
            curveToRelative(0f, 2.76f, -2.24f, 5f, -5f, 5f)
            reflectiveCurveToRelative(-5f, -2.24f, -5f, -5f)
            horizontalLineTo(5f)
            curveToRelative(0f, 3.53f, 2.61f, 6.43f, 6f, 6.92f)
            verticalLineTo(21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-3.08f)
            curveToRelative(3.39f, -0.49f, 6f, -3.39f, 6f, -6.92f)
            horizontalLineToRelative(-2f)
            close()
        }
    }

    val MicOff: ImageVector by lazy {
        materialIcon("MicOff") {
            moveTo(19f, 11f)
            horizontalLineToRelative(-1.7f)
            curveToRelative(0f, 0.74f, -0.16f, 1.43f, -0.43f, 2.05f)
            lineToRelative(1.23f, 1.23f)
            curveToRelative(0.56f, -0.98f, 0.9f, -2.09f, 0.9f, -3.28f)
            close()
            moveTo(14.98f, 11.17f)
            curveToRelative(0f, -0.06f, 0.02f, -0.11f, 0.02f, -0.17f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            reflectiveCurveTo(9f, 3.34f, 9f, 5f)
            verticalLineToRelative(0.18f)
            lineToRelative(5.98f, 5.99f)
            close()
            moveTo(4.27f, 3f)
            lineTo(3f, 4.27f)
            lineToRelative(6.01f, 6.01f)
            verticalLineTo(11f)
            curveToRelative(0f, 1.66f, 1.33f, 3f, 2.99f, 3f)
            curveToRelative(0.22f, 0f, 0.44f, -0.03f, 0.65f, -0.08f)
            lineToRelative(1.66f, 1.66f)
            curveToRelative(-0.71f, 0.33f, -1.5f, 0.52f, -2.31f, 0.52f)
            curveToRelative(-2.76f, 0f, -5.3f, -2.1f, -5.3f, -5.1f)
            horizontalLineTo(5f)
            curveToRelative(0f, 3.41f, 2.72f, 6.23f, 6f, 6.72f)
            verticalLineTo(21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-3.28f)
            curveToRelative(0.91f, -0.13f, 1.77f, -0.45f, 2.54f, -0.9f)
            lineTo(19.73f, 21f)
            lineTo(21f, 19.73f)
            lineTo(4.27f, 3f)
            close()
        }
    }

    val VolumeUp: ImageVector by lazy {
        materialIcon("VolumeUp") {
            moveTo(3f, 9f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(4f)
            lineToRelative(5f, 5f)
            verticalLineTo(4f)
            lineTo(7f, 9f)
            horizontalLineTo(3f)
            close()
            moveTo(16.5f, 12f)
            curveToRelative(0f, -1.77f, -1.02f, -3.29f, -2.5f, -4.03f)
            verticalLineToRelative(8.05f)
            curveToRelative(1.48f, -0.73f, 2.5f, -2.25f, 2.5f, -4.02f)
            close()
            moveTo(14f, 3.23f)
            verticalLineToRelative(2.06f)
            curveToRelative(2.89f, 0.86f, 5f, 3.54f, 5f, 6.71f)
            reflectiveCurveToRelative(-2.11f, 5.85f, -5f, 6.71f)
            verticalLineToRelative(2.06f)
            curveToRelative(4.01f, -0.91f, 7f, -4.49f, 7f, -8.77f)
            reflectiveCurveToRelative(-2.99f, -7.86f, -7f, -8.77f)
            close()
        }
    }

    val RecordDot: ImageVector by lazy {
        materialIcon("RecordDot") {
            circle(12f, 12f, 7f)
        }
    }

    val Stop: ImageVector by lazy {
        materialIcon("Stop") {
            moveTo(6f, 6f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(12f)
            horizontalLineTo(6f)
            close()
        }
    }

    val Pause: ImageVector by lazy {
        materialIcon("Pause") {
            moveTo(6f, 19f)
            horizontalLineToRelative(4f)
            verticalLineTo(5f)
            horizontalLineTo(6f)
            verticalLineToRelative(14f)
            close()
            moveTo(14f, 5f)
            verticalLineToRelative(14f)
            horizontalLineToRelative(4f)
            verticalLineTo(5f)
            horizontalLineToRelative(-4f)
            close()
        }
    }

    val PlayArrow: ImageVector by lazy {
        materialIcon("PlayArrow") {
            moveTo(8f, 5f)
            verticalLineToRelative(14f)
            lineToRelative(11f, -7f)
            close()
        }
    }

    val Delete: ImageVector by lazy {
        materialIcon("Delete") {
            moveTo(6f, 19f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(7f)
            horizontalLineTo(6f)
            verticalLineToRelative(12f)
            close()
            moveTo(19f, 4f)
            horizontalLineToRelative(-3.5f)
            lineToRelative(-1f, -1f)
            horizontalLineToRelative(-5f)
            lineToRelative(-1f, 1f)
            horizontalLineTo(5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            verticalLineTo(4f)
            close()
        }
    }

    val Refresh: ImageVector by lazy {
        materialIcon("Refresh") {
            moveTo(17.65f, 6.35f)
            curveTo(16.2f, 4.9f, 14.21f, 4f, 12f, 4f)
            curveToRelative(-4.42f, 0f, -7.99f, 3.58f, -7.99f, 8f)
            reflectiveCurveToRelative(3.57f, 8f, 7.99f, 8f)
            curveToRelative(3.73f, 0f, 6.84f, -2.55f, 7.73f, -6f)
            horizontalLineToRelative(-2.08f)
            curveToRelative(-0.82f, 2.33f, -3.04f, 4f, -5.65f, 4f)
            curveToRelative(-3.31f, 0f, -6f, -2.69f, -6f, -6f)
            reflectiveCurveToRelative(2.69f, -6f, 6f, -6f)
            curveToRelative(1.66f, 0f, 3.14f, 0.69f, 4.22f, 1.78f)
            lineTo(13f, 11f)
            horizontalLineToRelative(7f)
            verticalLineTo(4f)
            lineToRelative(-2.35f, 2.35f)
            close()
        }
    }

    val Star: ImageVector by lazy {
        materialIcon("Star") {
            moveTo(12f, 17.27f)
            lineTo(18.18f, 21f)
            lineToRelative(-1.64f, -7.03f)
            lineTo(22f, 9.24f)
            lineToRelative(-7.19f, -0.61f)
            lineTo(12f, 2f)
            lineTo(9.19f, 8.63f)
            lineTo(2f, 9.24f)
            lineToRelative(5.46f, 4.73f)
            lineTo(5.82f, 21f)
            close()
        }
    }

    val Schedule: ImageVector by lazy {
        materialIcon("Schedule") {
            moveTo(11.99f, 2f)
            curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 9.99f, 10f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 11.99f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.42f, 0f, -8f, -3.58f, -8f, -8f)
            reflectiveCurveToRelative(3.58f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
            reflectiveCurveToRelative(-3.58f, 8f, -8f, 8f)
            close()
            moveTo(12.5f, 7f)
            horizontalLineTo(11f)
            verticalLineToRelative(6f)
            lineToRelative(5.25f, 3.15f)
            lineToRelative(0.75f, -1.23f)
            lineToRelative(-4.5f, -2.67f)
            close()
        }
    }

    val People: ImageVector by lazy {
        materialIcon("People") {
            moveTo(16f, 11f)
            curveToRelative(1.66f, 0f, 2.99f, -1.34f, 2.99f, -3f)
            reflectiveCurveTo(17.66f, 5f, 16f, 5f)
            reflectiveCurveToRelative(-3f, 1.34f, -3f, 3f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            close()
            moveTo(8f, 11f)
            curveToRelative(1.66f, 0f, 2.99f, -1.34f, 2.99f, -3f)
            reflectiveCurveTo(9.66f, 5f, 8f, 5f)
            reflectiveCurveTo(5f, 6.34f, 5f, 8f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            close()
            moveTo(8f, 13f)
            curveToRelative(-2.33f, 0f, -7f, 1.17f, -7f, 3.5f)
            verticalLineTo(19f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2.5f)
            curveToRelative(0f, -2.33f, -4.67f, -3.5f, -7f, -3.5f)
            close()
            moveTo(16f, 13f)
            curveToRelative(-0.29f, 0f, -0.62f, 0.02f, -0.97f, 0.05f)
            curveToRelative(1.16f, 0.84f, 1.97f, 1.97f, 1.97f, 3.45f)
            verticalLineTo(19f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-2.5f)
            curveToRelative(0f, -2.33f, -4.67f, -3.5f, -7f, -3.5f)
            close()
        }
    }

    val AddCall: ImageVector by lazy {
        materialIcon("AddCall") {
            moveTo(20f, 15.5f)
            curveToRelative(-1.25f, 0f, -2.45f, -0.2f, -3.57f, -0.57f)
            curveToRelative(-0.35f, -0.11f, -0.74f, -0.03f, -1.02f, 0.24f)
            lineToRelative(-2.2f, 2.2f)
            curveToRelative(-2.83f, -1.44f, -5.15f, -3.75f, -6.59f, -6.59f)
            lineToRelative(2.2f, -2.21f)
            curveToRelative(0.28f, -0.26f, 0.36f, -0.65f, 0.25f, -1f)
            curveTo(8.7f, 6.45f, 8.5f, 5.25f, 8.5f, 4f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            horizontalLineTo(4f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            curveToRelative(0f, 9.39f, 7.61f, 17f, 17f, 17f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-3.5f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            close()
            moveTo(21f, 6f)
            horizontalLineToRelative(-3f)
            verticalLineTo(3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(2f)
            verticalLineTo(8f)
            horizontalLineToRelative(3f)
            close()
        }
    }

    val CloudDone: ImageVector by lazy {
        materialIcon("CloudDone") {
            moveTo(19.35f, 10.04f)
            curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
            curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
            curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
            curveToRelative(0f, 3.31f, 2.69f, 6f, 6f, 6f)
            horizontalLineToRelative(13f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            curveToRelative(0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
            close()
            moveTo(10f, 17f)
            lineToRelative(-3.5f, -3.5f)
            lineToRelative(1.41f, -1.41f)
            lineTo(10f, 14.17f)
            lineTo(15.18f, 9f)
            lineToRelative(1.41f, 1.41f)
            lineTo(10f, 17f)
            close()
        }
    }

    private inline fun materialIcon(
        name: String,
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero,
        pathBuilder = block,
    ).build()

    private fun androidx.compose.ui.graphics.vector.PathBuilder.circle(cx: Float, cy: Float, r: Float) {
        moveTo(cx - r, cy)
        arcToRelative(r, r, 0f, true, false, r * 2f, 0f)
        arcToRelative(r, r, 0f, true, false, -r * 2f, 0f)
        close()
    }
}
