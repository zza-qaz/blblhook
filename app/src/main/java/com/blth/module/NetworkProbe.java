package com.blth.module;

import java.lang.reflect.Method;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

public final class NetworkProbe {

    private static ClassLoader sCl;

    private NetworkProbe() {
    }

    public static void install(ClassLoader cl) {
        sCl = cl;
        try {
            Class<?> reqCls = XposedHelpers.findClass("okhttp3.Request", cl);
            Class<?> clientCls = XposedHelpers.findClass("okhttp3.OkHttpClient", cl);

            Method[] methods = clientCls.getDeclaredMethods();
            int hooked = 0;
            for (Method m : methods) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 1 && pt[0] == reqCls) {
                    XposedBridge.hookMethod(m, new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam p) {
                            dump(p.args[0]);
                        }
                    });
                    hooked++;
                }
            }

            XposedBridge.log(MainHook.TAG + " NetworkProbe 已挂载 命中=" + hooked);
        } catch (Throwable t) {
            XposedBridge.log(MainHook.TAG + " NetworkProbe 失败: " + t);
        }
    }

    private static void dump(Object req) {
        String url;
        String method;
        try {
            Object httpUrl = XposedHelpers.callMethod(req, "url");
            url = String.valueOf(XposedHelpers.callMethod(httpUrl, "toString"));
            method = String.valueOf(XposedHelpers.callMethod(req, "method"));
        } catch (Throwable t) {
            url = String.valueOf(req);
            method = "?";
        }

        boolean danmu = url.contains("dM/sendmsg") || url.contains("/msg/send");

        if (danmu) {
            XposedBridge.log(MainHook.TAG + " === 弹幕请求 ===");
            XposedBridge.log(MainHook.TAG + " DMM " + method + " " + url);

            try {
                Object headers = XposedHelpers.callMethod(req, "headers");
                String hs = String.valueOf(XposedHelpers.callMethod(headers, "toString"));
                for (String line : hs.split("\n")) {
                    XposedBridge.log(MainHook.TAG + " HDR " + line.trim());
                }
            } catch (Throwable t) {
                XposedBridge.log(MainHook.TAG + " HDR 读取失败: " + t);
            }

            try {
                Object body = XposedHelpers.callMethod(req, "body");
                if (body != null) {
                    Class<?> bufCls = XposedHelpers.findClass("okio.Buffer", sCl);
                    Object buf = XposedHelpers.newInstance(bufCls, new Object[]{});
                    XposedHelpers.callMethod(body, "writeTo", buf);
                    String s = String.valueOf(XposedHelpers.callMethod(buf, "readUtf8"));
                    XposedBridge.log(MainHook.TAG + " BODY " + s);
                }
            } catch (Throwable t) {
                XposedBridge.log(MainHook.TAG + " BODY 读取失败: " + t);
            }
            return;
        }

        boolean hit = url.contains("xlive") || url.contains("api.live")
                || url.contains("heartbeat") || url.contains("/live/");
        if (hit) {
            XposedBridge.log(MainHook.TAG + " NET " + method + " " + url);
        }
    }
}
