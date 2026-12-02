package com.blth.module;

import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class LiveTaskHook {

    private LiveTaskHook() {
    }

    public static void install(XC_LoadPackage.LoadPackageParam lpparam) {
        XposedBridge.log(MainHook.TAG + " LiveTaskHook.install() 被调用，等待接入业务逻辑");
    }
}
