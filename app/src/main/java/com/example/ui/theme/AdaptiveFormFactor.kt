package com.example.ui.theme

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class DeviceFormFactor(val label: String) {
    WATCH("Uhr"),
    PHONE("Handy"),
    TABLET("Tablet")
}

enum class FormFactorOverride(val label: String) {
    AUTO("Auto"),
    PHONE("Handy"),
    TABLET("Tablet"),
    WATCH("Uhr")
}

val LocalFormFactor = compositionLocalOf { DeviceFormFactor.PHONE }

fun isWatchHardware(context: Context): Boolean =
    context.packageManager.hasSystemFeature(PackageManager.FEATURE_WATCH)

fun resolveFormFactor(
    context: Context,
    maxWidth: Dp,
    maxHeight: Dp,
    override: FormFactorOverride
): DeviceFormFactor {
    return when (override) {
        FormFactorOverride.WATCH -> DeviceFormFactor.WATCH
        FormFactorOverride.PHONE -> DeviceFormFactor.PHONE
        FormFactorOverride.TABLET -> DeviceFormFactor.TABLET
        FormFactorOverride.AUTO -> {
            when {
                isWatchHardware(context) || (maxWidth < 340.dp && maxHeight < 360.dp) -> DeviceFormFactor.WATCH
                maxWidth >= 600.dp -> DeviceFormFactor.TABLET
                else -> DeviceFormFactor.PHONE
            }
        }
    }
}
