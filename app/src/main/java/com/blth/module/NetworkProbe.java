package com.blth.module;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

public final class NetworkProbe {

    private NetworkProbe() {
    }

    public static void install(ClassLoader cl) {
        try {
            Class<?> reqCls = XposedHelpers.findClass("okhttp3.Request", cl);
            Class<?> clientCls = XposedHelpers.findClass("okhttp3.OkHttpClient", cl);

            XposedHelpers.findAndHookMethod(clientCls, "newCall", reqCls, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    try {
                        Object req = param.args[0];
                        Object httpUrl = XposedHelpers.callMethod(req, "url");
                        String url = String.valueOf(XposedHelpers.callMethod(httpUrl, "toString"));
                        String method = (String) XposedHelpers.callMethod(req, "method");

                        boolean hit = url.contains("/xlive/")
                                || url.contains("api.live")
                                || url.contains("/live/")
                                || url.contains("room/")
                                || url.contains("heartbeat");

                        if (hit) {
                            XposedBridge.log(MainHook.TAG + " NET " + method + " " + url);
                        }
                    } catch (Throwable t) {
                        XposedBridge.log(MainHook.TAG + " NET 解析失败: " + t);
                    }
                }
            });

            XposedBridge.log(MainHook.TAG + " NetworkProbe 已挂载");
        } catch (Throwable t) {
            XposedBridge.log(MainHook.TAG + " NetworkProbe 失败: " + t);
        }
    }
}
