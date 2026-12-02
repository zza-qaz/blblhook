package com.blth.module;

import java.lang.reflect.Method;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

public final class DanmakuAuto {

    private static final Object LOCK = new Object();
    private static boolean armed = false;
    private static ClassLoader sCl;

    private DanmakuAuto() {
    }

    public static void install(ClassLoader cl) {
        sCl = cl;
        try {
            Class<?> reqCls = XposedHelpers.findClass("okhttp3.Request", cl);
            Class<?> clientCls = XposedHelpers.findClass("okhttp3.OkHttpClient", cl);
            int hooked = 0;
            for (Method m : clientCls.getDeclaredMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 1 && pt[0] == reqCls) {
                    XposedBridge.hookMethod(m, new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam p) {
                            capture(m, p);
                        }
                    });
                    hooked++;
                }
            }
            LogOverlay.log(MainHook.TAG + " DanmakuAuto 挂载 命中=" + hooked);
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " DanmakuAuto 失败: " + t);
        }
    }

    private static void capture(Method m, XC_MethodHook.MethodHookParam p) {
        try {
            Object req = p.args[0];
            if (req == null || p.thisObject == null) return;

            Object httpUrl = XposedHelpers.callMethod(req, "url");
            String url = String.valueOf(httpUrl);
            if (!url.contains("dM/sendmsg")) return;
            if (!url.contains("sign=")) return;

            Object body = XposedHelpers.callMethod(req, "body");
            if (body == null) return;
            String bodyStr = readBody(body);
            if (bodyStr == null || !bodyStr.contains("msg=")) return;

            synchronized (LOCK) {
                if (armed) return;
                armed = true;
            }

            List<String> names = new ArrayList<>();
            List<String> values = new ArrayList<>();
            try {
                Object headers = XposedHelpers.callMethod(req, "headers");
                int n = (Integer) XposedHelpers.callMethod(headers, "size");
                for (int i = 0; i < n; i++) {
                    names.add(String.valueOf(XposedHelpers.callMethod(headers, "name", i)));
                    values.add(String.valueOf(XposedHelpers.callMethod(headers, "value", i)));
                }
            } catch (Throwable t) {
                LogOverlay.log(MainHook.TAG + " DanmakuAuto 读头失败: " + t);
            }

            LogOverlay.log(MainHook.TAG + " DanmakuAuto 已存模板 body长度=" + bodyStr.length()
                    + " 头数=" + names.size() + " url长度=" + url.length());

            final Object client = p.thisObject;
            final Method call = m;
            final String newBody = replaceMsg(bodyStr, "模块自测");
            final List<String> hn = new ArrayList<>(names);
            final List<String> hv = new ArrayList<>(values);

            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException ignored) {
                    }
                    try {
                        Class<?> builderCls = XposedHelpers.findClass("okhttp3.Request$Builder", sCl);
                        Object b = XposedHelpers.newInstance(builderCls, new Object[0]);
                        XposedHelpers.callMethod(b, "url", url);
                        for (int i = 0; i < hn.size(); i++) {
                            String k = hn.get(i);
                            if ("Content-Length".equalsIgnoreCase(k)) continue;
                            if ("Content-Type".equalsIgnoreCase(k)) continue;
                            if ("Transfer-Encoding".equalsIgnoreCase(k)) continue;
                            XposedHelpers.callMethod(b, "addHeader", k, hv.get(i));
                        }
                        Object form = buildForm(newBody);
                        XposedHelpers.callMethod(b, "post", form);
                        Object newReq = XposedHelpers.callMethod(b, "build");

                        Object nu = XposedHelpers.callMethod(newReq, "url");
                        String ns = String.valueOf(nu);
                        LogOverlay.log(MainHook.TAG + " DanmakuAuto 新请求 url长度=" + ns.length()
                                + " 带签名=" + ns.contains("sign="));

                        Object ret = call.invoke(client, newReq);
                        LogOverlay.log(MainHook.TAG + " DanmakuAuto newCall 返回="
                                + (ret == null ? "null" : ret.getClass().getName()));

                        Object resp = XposedHelpers.callMethod(ret, "execute");
                        int code = (Integer) XposedHelpers.callMethod(resp, "code");
                        Object rb = XposedHelpers.callMethod(resp, "body");
                        String rs = String.valueOf(XposedHelpers.callMethod(rb, "string"));
                        if (rs.length() > 200) rs = rs.substring(0, 200) + "...";
                        LogOverlay.log(MainHook.TAG + " DanmakuAuto HTTP " + code + " " + rs);
                    } catch (Throwable t) {
                        LogOverlay.log(MainHook.TAG + " DanmakuAuto 发送失败: " + t);
                    }
                }
            }).start();
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " DanmakuAuto 抓取失败: " + t);
        }
    }

    private static String readBody(Object body) {
        Class<?> bufCls = XposedHelpers.findClass("okio.Buffer", sCl);
        Object buf = XposedHelpers.newInstance(bufCls, new Object[0]);
        XposedHelpers.callMethod(body, "writeTo", buf);
        return String.valueOf(XposedHelpers.callMethod(buf, "readUtf8"));
    }

    private static String replaceMsg(String body, String text) {
        List<String> out = new ArrayList<>();
        for (String part : body.split("&")) {
            if (part.startsWith("msg=")) {
                try {
                    out.add("msg=" + URLEncoder.encode(text, "UTF-8"));
                } catch (Throwable t) {
                    out.add(part);
                }
            } else {
                out.add(part);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < out.size(); i++) {
            if (i > 0) sb.append('&');
            sb.append(out.get(i));
        }
        return sb.toString();
    }

    private static Object buildForm(String encoded) throws Throwable {
        Class<?> builderCls = XposedHelpers.findClass("okhttp3.FormBody$Builder", sCl);
        Object builder = XposedHelpers.newInstance(builderCls, new Object[0]);
        for (String part : encoded.split("&")) {
            int eq = part.indexOf('=');
            if (eq < 0) continue;
            XposedHelpers.callMethod(builder, "addEncoded",
                    part.substring(0, eq), part.substring(eq + 1));
        }
        return XposedHelpers.callMethod(builder, "build");
    }
}
