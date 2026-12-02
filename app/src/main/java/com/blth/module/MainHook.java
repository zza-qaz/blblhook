package com.blth.module;

import android.app.Application;
import android.os.Process;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    public static final String TAG = "BLTH-HOOK";

    private static final String TARGET_PKG = "tv.danmaku.bili";
    private static final String TARGET_PROC = "tv.danmaku.bili";

    private boolean started = false;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET_PKG.equals(lpparam.packageName)) return;

        XposedBridge.log(TAG + " 注入成功 pkg=" + lpparam.packageName
                + " proc=" + lpparam.processName
                + " pid=" + Process.myPid());

        if (!TARGET_PROC.equals(lpparam.processName)) return;

        try {
            XposedHelpers.findAndHookMethod(Application.class, "onCreate", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (started) return;
                    started = true;
                    XposedBridge.log(TAG + " Application.onCreate 已触发，模块链路正常");
                    LiveTaskHook.install(lpparam);
                    UiProbe.install();
                    LiveRoomHook.install(lpparam.classLoader);
                    NetworkProbe.install(lpparam.classLoader);
                    RetrofitProbe.install(lpparam.classLoader);
                    DanmakuAuto.install(lpparam.classLoader);
                }
            });
        } catch (Throwable t) {
            XposedBridge.log(TAG + " 探针挂载失败: " + t);
        }
    }
}
