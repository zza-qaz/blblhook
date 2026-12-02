package com.blth.module;

import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

public final class LiveRoomHook {

    private static final String ROOM_CLASS =
            "com.bilibili.bililive.room.ui.roomv3.LiveRoomActivityV3";

    private LiveRoomHook() {
    }

    public static void install(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod(ROOM_CLASS, cl, "onCreate",
                    android.os.Bundle.class, new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            XposedBridge.log(MainHook.TAG + " 直播间已接管: " + ROOM_CLASS);
                            new Handler(Looper.getMainLooper()).post(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        Toast.makeText(
                                                (android.content.Context) param.thisObject,
                                                "BLTH: 直播间已接管",
                                                Toast.LENGTH_SHORT
                                        ).show();
                                    } catch (Throwable ignore) {
                                    }
                                }
                            });
                        }
                    });

            XposedBridge.log(MainHook.TAG + " LiveRoomHook 已挂载");
        } catch (Throwable t) {
            XposedBridge.log(MainHook.TAG + " LiveRoomHook 失败: " + t);
        }
    }
}
