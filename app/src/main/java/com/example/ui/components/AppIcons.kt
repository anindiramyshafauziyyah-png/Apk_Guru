package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Lightweight bundled Material vector icons replacing `material-icons-extended`
 * so Android 8.0 devices avoid ~14 MB of extra DEX classes and slow cold start.
 */
object AppIcons {

    private fun buildIcon(
        name: String,
        autoMirror: Boolean = false,
        vararg paths: String
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror
    ).apply {
        val fill = SolidColor(Color.Black)
        for (pathData in paths) {
            addPath(pathData = addPathNodes(pathData), fill = fill)
        }
    }.build()

    val Assignment: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Assignment",
            autoMirror = true,
            "M19,3h-4.18C14.4,1.84 13.3,1 12,1c-1.3,0 -2.4,0.84 -2.82,2L5,3c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2L21,5c0,-1.1 -0.9,-2 -2,-2zM12,3c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM14,17L7,17v-2h7v2zM17,13L7,13v-2h10v2zM17,9L7,9L7,7h10v2z"
        )
    }

    val Backspace: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Backspace",
            autoMirror = true,
            "M22,3L7,3c-0.69,0 -1.23,0.35 -1.59,0.88L0,12l5.41,8.11c0.36,0.53 0.9,0.89 1.59,0.89h15c1.1,0 2,-0.9 2,-2L24,5c0,-1.1 -0.9,-2 -2,-2zM19,15.59L17.59,17 14,13.41 10.41,17 9,15.59 12.59,12 9,8.41 10.41,7 14,10.59 17.59,7 19,8.41 15.41,12 19,15.59z"
        )
    }

    val Logout: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Logout",
            autoMirror = true,
            "M17,7l-1.41,1.41L18.17,11H8v2h10.17l-2.58,2.58L17,17l5,-5zM4,5h8V3H4c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h8v-2H4V5z"
        )
    }

    val AccountBalance: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "AccountBalance",
            false,
            "M4,10h3v7H4zM10.5,10h3v7h-3zM2,19h20v3H2zM17,10h3v7h-3zM12,1L2,6v2h20V6z"
        )
    }

    val AdminPanelSettings: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "AdminPanelSettings",
            false,
            "M17,11c0.34,0 0.67,0.04 1,0.09V6.27L10.5,3L3,6.27v4.91c0,4.54 3.2,8.79 7.5,9.82c0.55,-0.13 1.08,-0.32 1.6,-0.55C11.41,19.47 11,18.28 11,17C11,13.69 13.69,11 17,11z",
            "M17,13c-2.21,0 -4,1.79 -4,4c0,2.21 1.79,4 4,4s4,-1.79 4,-4C21,14.79 19.21,13 17,13zM17,14.38c0.62,0 1.12,0.51 1.12,1.12s-0.51,1.12 -1.12,1.12s-1.12,-0.51 -1.12,-1.12S16.38,14.38 17,14.38zM17,19.75c-0.93,0 -1.74,-0.46 -2.24,-1.17c0.05,-0.72 1.51,-1.08 2.24,-1.08s2.19,0.36 2.24,1.08C18.74,19.29 17.93,19.75 17,19.75z"
        )
    }

    val Assessment: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Assessment",
            false,
            "M19,3H5C3.9,3 3,3.9 3,5v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V5C21,3.9 20.1,3 19,3zM9,17H7v-7h2V17zM13,17h-2V7h2V17zM17,17h-2v-4h2V17z"
        )
    }

    val Badge: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Badge",
            false,
            "M20,7h-5V4c0,-1.1 -0.9,-2 -2,-2h-2C9.9,2 9,2.9 9,4v3H4C2.9,7 2,7.9 2,9v11c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V9C22,7.9 21.1,7 20,7zM9,12c0.83,0 1.5,0.67 1.5,1.5S9.83,15 9,15s-1.5,-0.67 -1.5,-1.5S8.17,12 9,12zM12,18H6v-0.75c0,-1 2,-1.5 3,-1.5s3,0.5 3,1.5V18zM13,9h-2V4h2V9zM18,16.5h-4V15h4V16.5zM18,13.5h-4V12h4V13.5z"
        )
    }

    val CalendarMonth: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "CalendarMonth",
            false,
            "M19,4h-1V2h-2v2H8V2H6v2H5C3.89,4 3.01,4.9 3.01,6L3,20c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2V6C21,4.9 20.1,4 19,4zM19,20H5V10h14V20zM19,8H5V6h14V8zM9,14H7v-2h2V14zM13,14h-2v-2h2V14zM17,14h-2v-2h2V14zM9,18H7v-2h2V18zM13,18h-2v-2h2V18zM17,18h-2v-2h2V18z"
        )
    }

    val CalendarToday: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "CalendarToday",
            false,
            "M20,3h-1V1h-2v2H7V1H5v2H4C2.9,3 2,3.9 2,5v16c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V5C22,3.9 21.1,3 20,3zM20,21H4V8h16V21z"
        )
    }

    val ClassRoom: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "ClassRoom",
            false,
            "M18,2H6C4.9,2 4,2.9 4,4v16c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V4C20,2.9 19.1,2 18,2zM6,4h5v8l-2.5,-1.5L6,12V4z"
        )
    }

    val CloudDownload: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "CloudDownload",
            false,
            "M19.35,10.04C18.67,6.59 15.64,4 12,4C9.11,4 6.6,5.64 5.35,8.04C2.34,8.36 0,10.91 0,14c0,3.31 2.69,6 6,6h13c2.76,0 5,-2.24 5,-5C24,12.36 21.95,10.22 19.35,10.04zM17,13l-5,5l-5,-5h3V9h4v4H17z"
        )
    }

    val CloudSync: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "CloudSync",
            false,
            "M19.35,10.04C18.67,6.59 15.64,4 12,4C9.11,4 6.6,5.64 5.35,8.04C2.34,8.36 0,10.91 0,14c0,3.31 2.69,6 6,6h13c2.76,0 5,-2.24 5,-5C24,12.36 21.95,10.22 19.35,10.04zM12,18c-2.21,0 -4,-1.79 -4,-4h2l-2.5,-2.5L5,14h2c0,2.76 2.24,5 5,5c1.13,0 2.16,-0.39 3,-1.03l-0.75,-0.75C13.62,17.71 12.84,18 12,18zM16.5,14l2.5,-2.5H17c0,-2.76 -2.24,-5 -5,-5c-1.13,0 -2.16,0.39 -3,1.03l0.75,0.75C10.38,8.29 11.16,8 12,8c2.21,0 4,1.79 4,4h-2L16.5,14z"
        )
    }

    val Dashboard: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Dashboard",
            false,
            "M3,13h8V3H3V13zM3,21h8v-6H3V21zM13,21h8V11h-8V21zM13,3v6h8V3H13z"
        )
    }

    val DeleteOutline: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "DeleteOutline",
            false,
            "M6,19c0,1.1 0.9,2 2,2h8c1.1,0 2,-0.9 2,-2V7H6V19zM8,9h8v10H8V9zM15.5,4l-1,-1h-5l-1,1H5v2h14V4H15.5z"
        )
    }

    val Description: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Description",
            false,
            "M14,2H6C4.9,2 4,2.9 4,4v16c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V8L14,2zM16,18H8v-2h8V18zM16,14H8v-2h8V14zM13,9V3.5L18.5,9H13z"
        )
    }

    val Dialpad: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Dialpad",
            false,
            "M12,19c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S13.1,19 12,19zM6,1C4.9,1 4,1.9 4,3s0.9,2 2,2s2,-0.9 2,-2S7.1,1 6,1zM6,7C4.9,7 4,7.9 4,9s0.9,2 2,2s2,-0.9 2,-2S7.1,7 6,7zM6,13c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S7.1,13 6,13zM18,5c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2s-2,0.9 -2,2S16.9,5 18,5zM12,13c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S13.1,13 12,13zM18,13c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S19.1,13 18,13zM18,7c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S19.1,7 18,7zM12,7c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S13.1,7 12,7zM12,1c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S13.1,1 12,1z"
        )
    }

    val DoneAll: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "DoneAll",
            false,
            "M18,7l-1.41,-1.41 -6.34,6.34 1.41,1.41L18,7zM22.24,5.59L11.66,16.17 7.48,12l-1.41,1.41L11.66,19l12,-12 -1.42,-1.41zM0.41,13.41L6,19l1.41,-1.41L1.83,12 0.41,13.41z"
        )
    }

    val Download: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Download",
            false,
            "M5,20h14v-2H5V20zM19,9h-4V3H9v6H5l7,7L19,9z"
        )
    }

    val EmojiEvents: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "EmojiEvents",
            false,
            "M19,5h-2V3H7v2H5C3.9,5 3,5.9 3,7v1c0,2.55 1.92,4.63 4.39,4.94c0.63,1.5 1.98,2.63 3.61,2.96V19H7v2h10v-2h-4v-3.1c1.63,-0.33 2.98,-1.46 3.61,-2.96C19.08,12.63 21,10.55 21,8V7C21,5.9 20.1,5 19,5zM5,8V7h2v3.82C5.84,10.4 5,9.3 5,8zM19,8c0,1.3 -0.84,2.4 -2,2.82V7h2V8z"
        )
    }

    val Event: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Event",
            false,
            "M17,12h-5v5h5V12zM16,1v2H8V1H6v2H5C3.89,3 3.01,3.9 3.01,5L3,19c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2h-1V1H16zM19,19H5V8h14V19z"
        )
    }

    val FileUpload: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "FileUpload",
            false,
            "M9,16h6v-6h4l-7,-7 -7,7h4V16zM5,18h14v2H5V18z"
        )
    }

    val Grading: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Grading",
            false,
            "M4,7h16v2H4V7zM4,13h16v-2H4V13zM4,17h7v-2H4V17zM4,21h7v-2H4V21zM15.41,18.17L14,16.75l-1.41,1.41L15.41,21L20,16.42L18.58,15L15.41,18.17zM4,3v2h16V3H4z"
        )
    }

    val GridView: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "GridView",
            false,
            "M3,3v8h8V3H3zM9,9H5V5h4V9zM3,13v8h8v-8H3zM9,19H5v-4h4V19zM13,3v8h8V3H13zM19,9h-4V5h4V9zM13,13v8h8v-8H13zM19,19h-4v-4h4V19z"
        )
    }

    val Groups: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Groups",
            false,
            "M12,12.75c1.63,0 3.07,0.39 4.24,0.9c1.08,0.48 1.76,1.56 1.76,2.73L18,18H6v-1.61c0,-1.18 0.68,-2.26 1.76,-2.73C8.93,13.14 10.37,12.75 12,12.75zM4,13c1.1,0 2,-0.9 2,-2c0,-1.1 -0.9,-2 -2,-2s-2,0.9 -2,2C2,12.1 2.9,13 4,13zM5.13,14.1C4.76,14.04 4.39,14 4,14c-0.99,0 -1.93,0.21 -2.78,0.58C0.48,14.9 0,15.62 0,16.43V18h4.5v-1.61C4.5,15.56 4.73,14.78 5.13,14.1zM20,13c1.1,0 2,-0.9 2,-2c0,-1.1 -0.9,-2 -2,-2s-2,0.9 -2,2C18,12.1 18.9,13 20,13zM24,16.43c0,-0.81 -0.48,-1.53 -1.22,-1.85C21.93,14.21 20.99,14 20,14c-0.39,0 -0.76,0.04 -1.13,0.1c0.4,0.68 0.63,1.46 0.63,2.29V18H24V16.43zM12,6c1.66,0 3,1.34 3,3c0,1.66 -1.34,3 -3,3s-3,-1.34 -3,-3C9,7.34 10.34,6 12,6z"
        )
    }

    val HowToReg: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "HowToReg",
            false,
            "M9,17l3,-2.94c-0.39,-0.04 -0.68,-0.06 -1,-0.06 -2.67,0 -8,1.34 -8,4v2h9l-3,-3zM11,12c2.21,0 4,-1.79 4,-4s-1.79,-4 -4,-4 -4,1.79 -4,4 1.79,4 4,4zM15.47,20.5L12,17l1.4,-1.41 2.07,2.08 5.13,-5.17 1.4,1.41z"
        )
    }

    val Key: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Key",
            false,
            "M12.65,10C11.83,7.67 9.61,6 7,6c-3.31,0 -6,2.69 -6,6s2.69,6 6,6c2.61,0 4.83,-1.67 5.65,-4H17v4h4v-4h2v-4H12.65zM7,14c-1.1,0 -2,-0.9 -2,-2s0.9,-2 2,-2s2,0.9 2,2S8.1,14 7,14z"
        )
    }

    val LockReset: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "LockReset",
            false,
            "M13,3c-4.97,0 -9,4.03 -9,9H1l4,4l4,-4H6c0,-3.86 3.14,-7 7,-7s7,3.14 7,7s-3.14,7 -7,7c-1.9,0 -3.62,-0.76 -4.88,-1.99L6.7,18.42C8.32,20.01 10.55,21 13,21c4.97,0 9,-4.03 9,-9S17.97,3 13,3zM15,11v-1c0,-1.1 -0.9,-2 -2,-2s-2,0.9 -2,2v1c-0.55,0 -1,0.45 -1,1v3c0,0.55 0.45,1 1,1h4c0.55,0 1,-0.45 1,-1v-3C16,11.45 15.55,11 15,11zM14,11h-2v-1c0,-0.55 0.45,-1 1,-1s1,0.45 1,1V11z"
        )
    }

    val MenuBook: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "MenuBook",
            false,
            "M21,5c-1.11,-0.35 -2.33,-0.5 -3.5,-0.5c-1.95,0 -4.05,0.4 -5.5,1.5c-1.45,-1.1 -3.55,-1.5 -5.5,-1.5S2.45,4.9 1,6v14.65c0,0.25 0.25,0.5 0.5,0.5c0.1,0 0.15,-0.05 0.25,-0.05C3.1,20.45 5.05,20 6.5,20c1.95,0 4.05,0.4 5.5,1.5c1.35,-0.85 3.8,-1.5 5.5,-1.5c1.65,0 3.35,0.3 4.75,1.05c0.1,0.05 0.15,0.05 0.25,0.05c0.25,0 0.5,-0.25 0.5,-0.5V6C22.4,5.55 21.75,5.25 21,5zM21,18.5c-1.1,-0.35 -2.3,-0.5 -3.5,-0.5c-1.7,0 -4.15,0.65 -5.5,1.5V8c1.35,-0.85 3.8,-1.5 5.5,-1.5c1.2,0 2.4,0.15 3.5,0.5V18.5z"
        )
    }

    val PersonAdd: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "PersonAdd",
            false,
            "M15,12c2.21,0 4,-1.79 4,-4s-1.79,-4 -4,-4s-4,1.79 -4,4S12.79,12 15,12zM6,10V7H4v3H1v2h3v3h2v-3h3v-2H6zM15,14c-2.67,0 -8,1.34 -8,4v2h16v-2C23,15.34 17.67,14 15,14z"
        )
    }

    val PhotoLibrary: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "PhotoLibrary",
            false,
            "M22,16V4c0,-1.1 -0.9,-2 -2,-2H8C6.9,2 6,2.9 6,4v12c0,1.1 0.9,2 2,2h12C21.1,18 22,17.1 22,16zM11,12l2.03,2.71L16,11l4,5H8L11,12zM2,6v14c0,1.1 0.9,2 2,2h14v-2H4V6H2z"
        )
    }

    val PictureAsPdf: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "PictureAsPdf",
            false,
            "M20,2H8C6.9,2 6,2.9 6,4v12c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V4C22,2.9 21.1,2 20,2zM11.5,9.5c0,0.83 -0.67,1.5 -1.5,1.5H9v2H7.5V7H10c0.83,0 1.5,0.67 1.5,1.5V9.5zM16.5,11.5c0,0.83 -0.67,1.5 -1.5,1.5h-2.5V7H15c0.83,0 1.5,0.67 1.5,1.5V11.5zM20.5,8.5H19v1h1.5V11H19v2h-1.5V7h3V8.5zM9,9.5h1v-1H9V9.5zM4,6H2v14c0,1.1 0.9,2 2,2h14v-2H4V6zM14,11.5h1v-3h-1V11.5z"
        )
    }

    val Print: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Print",
            false,
            "M19,8H5C3.34,8 2,9.34 2,11v6h4v4h12v-4h4v-6C22,9.34 20.66,8 19,8zM16,19H8v-5h8V19zM19,12c-0.55,0 -1,-0.45 -1,-1s0.45,-1 1,-1s1,0.45 1,1S19.55,12 19,12zM18,3H6v4h12V3z"
        )
    }

    val Quiz: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Quiz",
            false,
            "M4,6H2v14c0,1.1 0.9,2 2,2h14v-2H4V6zM20,2H8C6.9,2 6,2.9 6,4v12c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V4C22,2.9 21.1,2 20,2zM14.01,15c-0.59,0 -1.05,-0.47 -1.05,-1.05c0,-0.59 0.47,-1.04 1.05,-1.04c0.59,0 1.04,0.45 1.04,1.04C15.04,14.53 14.6,15 14.01,15zM16.51,8.83c-0.63,0.93 -1.23,1.21 -1.56,1.81c-0.13,0.24 -0.18,0.4 -0.18,1.18h-1.52c0,-0.41 -0.06,-1.08 0.26,-1.65c0.41,-0.73 1.18,-1.16 1.63,-1.8c0.48,-0.68 0.21,-1.94 -1.14,-1.94c-0.88,0 -1.32,0.67 -1.5,1.23l-1.37,-0.57C11.51,5.96 12.52,5 13.99,5c1.23,0 2.08,0.56 2.51,1.26C16.87,6.87 17.08,7.99 16.51,8.83z"
        )
    }

    val RestartAlt: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "RestartAlt",
            false,
            "M12,5V2L8,6l4,4V7c3.31,0 6,2.69 6,6c0,2.97 -2.17,5.43 -5,5.91v2.02c3.95,-0.49 7,-3.85 7,-7.93C19,8.58 15.87,5 12,5zM6,13c0,-1.65 0.67,-3.15 1.76,-4.24L6.34,7.34C4.9,8.79 4,10.79 4,13c0,4.08 3.05,7.44 7,7.93v-2.02C8.17,18.43 6,15.97 6,13z"
        )
    }

    val Room: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Room",
            false,
            "M12,2C8.13,2 5,5.13 5,9c0,5.25 7,13 7,13s7,-7.75 7,-13C19,5.13 15.87,2 12,2zM12,11.5c-1.38,0 -2.5,-1.12 -2.5,-2.5s1.12,-2.5 2.5,-2.5s2.5,1.12 2.5,2.5S13.38,11.5 12,11.5z"
        )
    }

    val Save: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Save",
            false,
            "M17,3H5C3.89,3 3,3.9 3,5v14c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2V7L17,3zM12,19c-1.66,0 -3,-1.34 -3,-3s1.34,-3 3,-3s3,1.34 3,3S13.66,19 12,19zM15,9H5V5h10V9z"
        )
    }

    val Schedule: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Schedule",
            false,
            "M11.99,2C6.47,2 2,6.48 2,12s4.47,10 9.99,10C17.52,22 22,17.52 22,12S17.52,2 11.99,2zM12,20c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8s8,3.58 8,8S16.42,20 12,20zM12.5,7H11v6l5.25,3.15l0.75,-1.23l-4.5,-2.67V7z"
        )
    }

    val School: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "School",
            false,
            "M5,13.18v4L12,21l7,-3.82v-4L12,17L5,13.18zM12,3L1,9l11,6l9,-4.91V17h2V9L12,3z"
        )
    }

    val Security: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Security",
            false,
            "M12,1L3,5v6c0,5.55 3.84,10.74 9,12c5.16,-1.26 9,-6.45 9,-12V5L12,1zM12,11.99h7c-0.53,4.12 -3.28,7.79 -7,8.94V12H5V6.3l7,-3.11V11.99z"
        )
    }

    val Shield: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Shield",
            false,
            "M12,1L3,5v6c0,5.55 3.84,10.74 9,12c5.16,-1.26 9,-6.45 9,-12V5L12,1z"
        )
    }

    val TableChart: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "TableChart",
            false,
            "M10,10.02h5V21h-5V10.02zM17,21h3c1.1,0 2,-0.9 2,-2v-9h-5V21zM20,3H5C3.9,3 3,3.9 3,5v3h19V5C22,3.9 21.1,3 20,3zM3,19c0,1.1 0.9,2 2,2h3V10H3V19z"
        )
    }

    val Verified: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Verified",
            false,
            "M23,12l-2.44,-2.79l0.34,-3.69l-3.61,-0.82L15.4,1.5L12,2.96L8.6,1.5L6.71,4.69L3.1,5.5L3.44,9.2L1,12l2.44,2.79l-0.34,3.7l3.61,0.82L8.6,22.5l3.4,-1.47l3.4,1.46l1.89,-3.19l3.61,-0.82l-0.34,-3.69L23,12zM10.09,16.72l-3.8,-3.81l1.48,-1.48l2.32,2.33l5.85,-5.87l1.48,1.48L10.09,16.72z"
        )
    }

    val VerifiedUser: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "VerifiedUser",
            false,
            "M12,1L3,5v6c0,5.55 3.84,10.74 9,12c5.16,-1.26 9,-6.45 9,-12V5L12,1zM10,17l-4,-4l1.41,-1.41L10,14.17l6.59,-6.59L18,9L10,17z"
        )
    }

    val Visibility: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "Visibility",
            false,
            "M12,4.5C7,4.5 2.73,7.61 1,12c1.73,4.39 6,7.5 11,7.5s9.27,-3.11 11,-7.5C21.27,7.61 17,4.5 12,4.5zM12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5s5,2.24 5,5S14.76,17 12,17zM12,9c-1.66,0 -3,1.34 -3,3s1.34,3 3,3s3,-1.34 3,-3S13.66,9 12,9z"
        )
    }

    val VisibilityOff: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        buildIcon(
            "VisibilityOff",
            false,
            "M12,7c2.76,0 5,2.24 5,5c0,0.65 -0.13,1.26 -0.36,1.83l2.92,2.92C21.07,15.49 22.27,13.86 23,12c-1.73,-4.39 -6,-7.5 -11,-7.5c-1.4,0 -2.74,0.25 -3.98,0.7l2.16,2.16C10.74,7.13 11.35,7 12,7zM2,4.27l2.28,2.28l0.46,0.46C3.08,8.3 1.78,10.02 1,12c1.73,4.39 6,7.5 11,7.5c1.55,0 3.03,-0.3 4.38,-0.84l0.42,0.42L19.73,22L21,20.73L3.27,3L2,4.27zM7.53,9.8l1.55,1.55C9.03,11.56 9,11.78 9,12c0,1.66 1.34,3 3,3c0.22,0 0.44,-0.03 0.65,-0.08l1.55,1.55c-0.67,0.33 -1.41,0.53 -2.2,0.53c-2.76,0 -5,-2.24 -5,-5C7,11.21 7.2,10.47 7.53,9.8zM11.84,9.02l3.15,3.15l0.02,-0.16c0,-1.66 -1.34,-3 -3,-3L11.84,9.02z"
        )
    }
}
