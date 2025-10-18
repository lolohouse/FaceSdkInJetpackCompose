package com.example.testfaceid.extensions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

@Composable
@ReadOnlyComposable
fun Int.toStringResource(vararg formatArgs: Any): String {
    val resources = LocalContext.current.resources
    return resources.getString(this, *formatArgs)
}


@Composable
@ReadOnlyComposable
fun Int.toDimension(): Dp {
    val context = LocalContext.current
    val density = LocalDensity.current
    val pxValue = context.resources.getDimension(this)
    return Dp(pxValue / density.density)
}