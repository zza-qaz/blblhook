package com.blth.module;

import java.lang.reflect.Method;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

public final class DanmakuAuto {

    private static final long[] ROOMS = new long[]{21669525L, 23227293L};
    private static final int PER_ROOM = 3;
    private static final long INTERVAL_MS = 6000L;

    private static final ThreadLocal<Boolean> SELF = new ThreadLocal<>();
    private static final Object LOCK = new Object();

    private static boolean started = false;
    private static ClassLoader sCl;

    private static String sUrl;
    private static List<String> sNames;
    private static List<String> sValues;
    private static String sBody;
    private static long sBaseRoom = -1L;
    private static Object sClient;
    private static Method sCall;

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
            if (Boolean.TRUE.equals(SELF.get())) return;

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

            long room = roomOf(bodyStr);
            if (room <= 0) return;

            List<String> names = new ArrayList<>();
            List<String> values = new ArrayList<>();
            Object headers = XposedHelpers.callMethod(req, "headers");
            int n = (Integer) XposedHelpers.callMethod(headers, "size");
            for (int i = 0; i < n; i++) {
                names.add(String.valueOf(XposedHelpers.callMethod(headers, "name", i)));
                values.add(String.valueOf(XposedHelpers.callMethod(headers, "value", i)));
            }

            synchronized (LOCK) {
                if (started) return;
                started = true;
                sUrl = url;
                sNames = names;
                sValues = values;
                sBody = bodyStr;
                sBaseRoom = room;
                sClient = p.thisObject;
                sCall = m;
            }

            LogOverlay.log(MainHook.TAG + " DanmakuAuto 已存模板 原房间=" + room
                    + " 目标=" + ROOMS.length + "个房 每房" + PER_ROOM + "条");

            new Thread(new Runnable() {
                @Override
                public void run() {
                    for (int r = 0; r < ROOMS.length; r++) {
                        long target = ROOMS[r];
                        for (int i = 1; i <= PER_ROOM; i++) {
                            try {
                                Thread.sleep(INTERVAL_MS);
                            } catch (InterruptedException ignored) {
                            }
                            String line = sendOnce(target, "模测" + target + "-" + i);
                            LogOverlay.log(MainHook.TAG + " DanmakuAuto 房间" + target
                                    + " 第" + i + "条 " + line);
                        }
                    }
                    LogOverlay.log(MainHook.TAG + " DanmakuAuto 本轮结束");
                }
            }).start();
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " DanmakuAuto 抓取失败: " + t);
        }
    }

    private static long roomOf(String body) {
        int idx = body.indexOf("cid=");
        if (idx < 0) return -1L;
        int start = idx + 4;
        int end = body.indexOf('&', start);
        if (end < 0) end = body.length();
        try {
            return Long.parseLong(body.substring(start, end));
        } catch (Throwable t) {
            return -1L;
        }
    }

    private static String sendOnce(long room, String text) {
        SELF.set(Boolean.TRUE);
        try {
            Class<?> builderCls = XposedHelpers.findClass("okhttp3.Request$Builder", sCl);
            Object b = XposedHelpers.newInstance(builderCls, new Object[0]);
            XposedHelpers.callMethod(b, "url", sUrl);
            for (int i = 0; i < sNames.size(); i++) {
                String k = sNames.get(i);
                if ("Content-Length".equalsIgnoreCase(k)) continue;
                if ("Content-Type".equalsIgnoreCase(k)) continue;
                if ("Transfer-Encoding".equalsIgnoreCase(k)) continue;
                XposedHelpers.callMethod(b, "addHeader", k, sValues.get(i));
            }

            String body = sBody.replace(String.valueOf(sBaseRoom), String.valueOf(room));
            XposedHelpers.callMethod(b, "post", buildForm(replaceMsg(body, text)));
            Object newReq = XposedHelpers.callMethod(b, "build");

            Object ret = sCall.invoke(sClient, newReq);
            Object resp = XposedHelpers.callMethod(ret, "execute");
            int code = (Integer) XposedHelpers.callMethod(resp, "code");
            Object rb = XposedHelpers.callMethod(resp, "body");
            String rs = String.valueOf(XposedHelpers.callMethod(rb, "string"));
            if (rs.length() > 120) rs = rs.substring(0, 120) + "...";
            return "HTTP " + code + " " + rs;
        } catch (Throwable t) {
            return "失败 " + t;
        } finally {
            SELF.set(Boolean.FALSE);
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
