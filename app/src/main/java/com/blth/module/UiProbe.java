package com.blth.module;

import android.app.Activity;
import android.os.Bundle;

import java.util.HashSet;
import java.util.Set;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

public final class UiProbe {

    private static final Set<String> SEEN = new HashSet<>();

    private UiProbe() {
    }

    public static void install() {
        try {
            XposedHelpers.findAndHookMethod(Activity.class, "onCreate", Bundle.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Object o = param.thisObject;
                    if (o == null) return;
                    String cls = o.getClass().getName();
                    if (SEEN.add(cls)) {
                        XposedBridge.log(MainHook.TAG + " ACT 进入: " + cls);
                    }
                }
            });
            XposedBridge.log(MainHook.TAG + " UiProbe 已挂载");
        } catch (Throwable t) {
            XposedBridge.log(MainHook.TAG + " UiProbe 挂载失败: " + t);
        }
    }
}
