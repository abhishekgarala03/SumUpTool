package com.sumuptool.core.common.platform

import platform.Foundation.NSBundle
import platform.UIKit.UIDevice

public actual object Platform {
    public actual val type: PlatformType = PlatformType.IOS
    public actual val name: String = UIDevice.currentDevice.systemName()
    public actual val version: String = UIDevice.currentDevice.systemVersion
    public actual val density: Float
        get() = when (UIDevice.currentDevice.userInterfaceIdiom) {
            platform.UIKit.UIUserInterfaceIdiomPad -> 2.0f
            else -> 3.0f
        }
    public actual val isDebug: Boolean
        get() = NSBundle.mainBundle.bundlePath.contains(".app", ignoreCase = true).not()
}