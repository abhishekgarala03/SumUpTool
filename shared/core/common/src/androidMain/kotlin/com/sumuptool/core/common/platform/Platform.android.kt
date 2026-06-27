package com.sumuptool.core.common.platform

import android.os.Build

public actual object Platform {
    public actual val type: PlatformType = PlatformType.ANDROID
    public actual val name: String = "Android"
    public actual val version: String = Build.VERSION.RELEASE ?: "unknown"
    public actual val density: Float = android.content.res.Resources.getSystem().displayMetrics.density
    public actual val isDebug: Boolean = android.os.Build.TYPE == "user" || android.os.Build.TYPE == "eng"
}