package com.blth.module;

import java.lang.reflect.Method;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

public final class DanmakuAuto {

    private static final long[] ROOMS = new long[]{21669525L, 23227293L};
    private static final long START_DELAY_MS = 5000L;
    private static final long INTERVAL_MS = 6000L;

    private static final String TEMPLATE_URL =
            "https://api.live.bilibili.com/xlive/app-room/v1/dM/sendmsg?access_key=cfbd8a5a01e4188ff2012aaf537b87c1CjCWiVpSjrpVSHLaWmTV6DIgFy61nS_JQjEJJxtnkpMnYcoKwtduMh-nlb5HfF679OISVnBVZTZudFpkcmN6LVVmME9ITzdRbVJzZnFrTHBlNDMwZVZwX1VYX0szTlVXdFNHY2tUdHNQektpNnpkYW9sQnVqUWJIQnhoS2lnOFRzbTlnSWx0Q3p3IIEC&actionKey=appkey&appkey=1d8b6e7d45233436&build=7800300&c_locale=zh-Hans_CN&channel=alifenfa&device=android&disable_rcmd=0&mobi_app=android&platform=android&s_locale=zh-Hans_CN&statistics=%7B%22appId%22%3A1%2C%22platform%22%3A3%2C%22version%22%3A%227.80.0%22%2C%22abtest%22%3A%22%22%7D&ts=1796204302&sign=6b5c7fdfc81aab88c8afab7fc70744c0";

    private static final String TEMPLATE_BODY =
            "data_extend=%7B%22from_launch_id%22%3A%22-99998%22%2C%22from_session_id%22%3A%22-99998%22%2C%22live_key%22%3A%22748328167938354077%22%2C%22sub_session_key%22%3A%22748328167938354077sub_time%3A1794464993%22%7D&bubble=0&msg_type=0&room_type=0&live_statistics=%7B%22buvid%22%3A%22XX0E8480A056D48E6E476FC13C98D9409A9A8%22%2C%22session_id%22%3A%22-99998%22%2C%22launch_id%22%3A%22-99998%22%2C%22jumpfrom%22%3A%2230000%22%2C%22jumpfrom_extend%22%3A%22-99998%22%2C%22screen_status%22%3A%222%22%2C%22live_status%22%3A%22live%22%2C%22av_id%22%3A%22-99998%22%2C%22flow_extend%22%3A%22%7B%5C%22position%5C%22%3A%5C%221%5C%22%2C%5C%22s_position%5C%22%3A%5C%221%5C%22%2C%5C%22slide_direction%5C%22%3A%5C%22-99998%5C%22%7D%22%2C%22bussiness_extend%22%3A%22%7B%5C%22broadcast_type%5C%22%3A%5C%220%5C%22%2C%5C%22stream_scale%5C%22%3A%5C%222%5C%22%2C%5C%22watch_ui_type%5C%22%3A%5C%222%5C%22%7D%22%2C%22data_extend%22%3A%22%7B%5C%22from_launch_id%5C%22%3A%5C%22-99998%5C%22%2C%5C%22from_session_id%5C%22%3A%5C%22-99998%5C%22%2C%5C%22live_key%5C%22%3A%5C%22748328167938354077%5C%22%2C%5C%22sub_session_key%5C%22%3A%5C%22748328167938354077sub_time%3A1794464993%5C%22%7D%22%2C%22spm_id%22%3A%22-99998%22%2C%22up_id%22%3A%22404828731%22%2C%22room_id%22%3A%2223227293%22%2C%22parent_area_id%22%3A%222%22%2C%22area_id%22%3A%22107%22%2C%22simple_id%22%3A%22b942dfec-7af7-43af-8ab4-90691e1dca12%22%2C%22room_category%22%3A%220%22%2C%22official_channel%22%3A%22-99998%22%2C%22gift_method%22%3A%22-99998%22%2C%22gift_position%22%3A%22-99998%22%2C%22gift_subname%22%3A%22-99998%22%7D&live_status=live&launch_id=-99998&reply_attr=0&reply_mid=0&jumpfrom=30000&cid=23227293&mid=1234738343&msg=%E6%A8%A1%E6%B5%8B23227293-2&rnd=94708446&mode=1&pool=0&type=json&av_id=-99998&color=16777215&fontsize=25&bussiness_extend=%7B%22broadcast_type%22%3A%220%22%2C%22stream_scale%22%3A%222%22%2C%22watch_ui_type%22%3A%222%22%7D&flow_extend=%7B%22position%22%3A%221%22%2C%22s_position%22%3A%221%22%2C%22slide_direction%22%3A%22-99998%22%7D&jumpfrom_extend=-99998&screen_status=2&session_id=-99998&dm_type=0&playTime=0.0";


    private static final String[][] HEADERS = new String[][]{
            {"Buvid", "XX0E8480A056D48E6E476FC13C98D9409A9A8"},
            {"User-Agent", "Mozilla/5.0 BiliDroid/7.80.0 (bbcallen@gmail.com)"},
            {"fp_local", "79e61f4aaf9fb4694c61bb6708b98d4b20261129115601e1524b0558c50281a6"},
            {"fp_remote", "79e61f4aaf9fb4694c61bb6708b98d4b20261129115601e1524b0558c50281a6"},
            {"session_id", "5db32e21"},
            {"GuestId", "27139212658538"}
    };

    private static ClassLoader sCl;

    private DanmakuAuto() {
    }

    public static void install(ClassLoader cl) {
        sCl = cl;
        installMedalProbe(cl);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(START_DELAY_MS);
                } catch (InterruptedException ignored) {
                }
                try {
                    Object client = XposedHelpers.newInstance(
                            XposedHelpers.findClass("okhttp3.OkHttpClient", sCl), new Object[0]);
                    Method newCall = null;
                    Class<?> reqCls = XposedHelpers.findClass("okhttp3.Request", sCl);
                    for (Method m : client.getClass().getDeclaredMethods()) {
                        Class<?>[] pt = m.getParameterTypes();
                        if (pt.length == 1 && pt[0] == reqCls) {
                            newCall = m;
                            break;
                        }
                    }
                    if (newCall == null) {
                        LogOverlay.log(MainHook.TAG + " DanmakuAuto 找不到 newCall");
                        return;
                    }
                    LogOverlay.log(MainHook.TAG + " DanmakuAuto 启动 目标=" + ROOMS.length + "个房");
                    for (int r = 0; r < ROOMS.length; r++) {
                        long target = ROOMS[r];
                        try {
                            Thread.sleep(INTERVAL_MS);
                        } catch (InterruptedException ignored) {
                        }
                        String line = sendOnce(client, newCall, target, "模测" + target);
                        LogOverlay.log(MainHook.TAG + " DanmakuAuto 房间" + target + " " + line);
                    }
                    LogOverlay.log(MainHook.TAG + " DanmakuAuto 本轮结束");
                } catch (Throwable t) {
                    LogOverlay.log(MainHook.TAG + " DanmakuAuto 失败: " + t);
                }
            }
        }).start();
    }


    private static final Object LOCK = new Object();
    private static boolean sMedalDone = false;
    private static String sMedalUrl;
    private static List<String> sMedalNames;
    private static List<String> sMedalValues;

    private static String readBody(Object body) {
        try {
            Object buf = XposedHelpers.newInstance(
                    XposedHelpers.findClass("okio.Buffer", sCl), new Object[0]);
            XposedHelpers.callMethod(body, "writeTo", buf);
            return (String) XposedHelpers.callMethod(buf, "readUtf8");
        } catch (Throwable t) {
            return "";
        }
    }

    private static void installMedalProbe(final ClassLoader cl) {
        try {
            final Class<?> reqCls = XposedHelpers.findClass("okhttp3.Request", cl);
            Class<?> clientCls = XposedHelpers.findClass("okhttp3.OkHttpClient", cl);
            int hooked = 0;
            for (Method m : clientCls.getDeclaredMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 1 && pt[0] == reqCls) {
                    de.robv.android.xposed.XposedBridge.hookMethod(m,
                            new de.robv.android.xposed.XC_MethodHook() {
                                @Override
                                protected void beforeHookedMethod(MethodHookParam p) {
                                    medalCapture(p);
                                }
                            });
                    hooked++;
                }
            }
            LogOverlay.log(MainHook.TAG + " MedalProbe 挂载 命中=" + hooked);
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " MedalProbe 失败: " + t);
        }
    }

    private static void medalCapture(de.robv.android.xposed.XC_MethodHook.MethodHookParam p) {
        try {
            Object req = p.args[0];
            if (req == null) return;
            String url = String.valueOf(XposedHelpers.callMethod(req, "url"));
            String lower = url.toLowerCase();
            if (!lower.contains("medal")) return;
            if (!url.contains("sign=")) return;

            Object body = null;
            try {
                body = XposedHelpers.callMethod(req, "body");
            } catch (Throwable ignored) {
            }
            if (body != null && readBody(body).length() > 0) return;

            List<String> names = new ArrayList<>();
            List<String> values = new ArrayList<>();
            Object headers = XposedHelpers.callMethod(req, "headers");
            int n = (Integer) XposedHelpers.callMethod(headers, "size");
            for (int i = 0; i < n; i++) {
                names.add(String.valueOf(XposedHelpers.callMethod(headers, "name", i)));
                values.add(String.valueOf(XposedHelpers.callMethod(headers, "value", i)));
            }

            synchronized (LOCK) {
                if (sMedalDone) return;
                sMedalDone = true;
                sMedalUrl = url;
                sMedalNames = names;
                sMedalValues = values;
            }
            LogOverlay.log(MainHook.TAG + " MedalProbe 已存 url长度=" + url.length());
            Thread t = new Thread(new Runnable() {
                @Override
                public void run() {
                    replayMedal();
                }
            });
            t.start();
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " MedalProbe 抓取失败: " + t);
        }
    }

    private static void replayMedal() {
        try {
            Object client = XposedHelpers.newInstance(
                    XposedHelpers.findClass("okhttp3.OkHttpClient", sCl), new Object[0]);
            Class<?> builderCls = XposedHelpers.findClass("okhttp3.Request$Builder", sCl);
            Object b = XposedHelpers.newInstance(builderCls, new Object[0]);
            XposedHelpers.callMethod(b, "url", sMedalUrl);
            for (int i = 0; i < sMedalNames.size(); i++) {
                String k = sMedalNames.get(i);
                if ("Content-Length".equalsIgnoreCase(k)) continue;
                if ("Transfer-Encoding".equalsIgnoreCase(k)) continue;
                XposedHelpers.callMethod(b, "addHeader", k, sMedalValues.get(i));
            }
            XposedHelpers.callMethod(b, "get");
            Object newReq = XposedHelpers.callMethod(b, "build");

            Object ret = XposedHelpers.callMethod(client, "newCall", newReq);
            Object resp = XposedHelpers.callMethod(ret, "execute");
            int code = (Integer) XposedHelpers.callMethod(resp, "code");
            Object rb = XposedHelpers.callMethod(resp, "body");
            String rs = String.valueOf(XposedHelpers.callMethod(rb, "string"));
            LogOverlay.log(MainHook.TAG + " MedalProbe HTTP " + code + " 长度=" + rs.length());

            java.util.regex.Pattern pr = java.util.regex.Pattern.compile("\"room_id\":(\\d+)");
            java.util.regex.Pattern pt = java.util.regex.Pattern.compile("\"target_id\":(\\d+)");
            java.util.regex.Matcher mr = pr.matcher(rs);
            java.util.regex.Matcher mt = pt.matcher(rs);
            int cnt = 0;
            while (mr.find() && cnt < 60) {
                String rid = mr.group(1);
                String pid = mt.find() ? mt.group(1) : "?";
                LogOverlay.log(MainHook.TAG + " 勋章 room=" + rid + " up=" + pid);
                cnt++;
            }
            LogOverlay.log(MainHook.TAG + " MedalProbe 解析条数=" + cnt);
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " MedalProbe 重放失败: " + t);
        }
    }

    private static String sendOnce(Object client, Method newCall, long room, String text) {
        try {
            Class<?> builderCls = XposedHelpers.findClass("okhttp3.Request$Builder", sCl);
            Object b = XposedHelpers.newInstance(builderCls, new Object[0]);
            XposedHelpers.callMethod(b, "url", TEMPLATE_URL);
            for (String[] h : HEADERS) {
                XposedHelpers.callMethod(b, "addHeader", h[0], h[1]);
            }
            XposedHelpers.callMethod(b, "post", buildForm(replaceRoomAndMsg(room, text)));
            Object newReq = XposedHelpers.callMethod(b, "build");

            Object ret = newCall.invoke(client, newReq);
            Object resp = XposedHelpers.callMethod(ret, "execute");
            int code = (Integer) XposedHelpers.callMethod(resp, "code");
            Object rb = XposedHelpers.callMethod(resp, "body");
            String rs = String.valueOf(XposedHelpers.callMethod(rb, "string"));
            if (rs.length() > 120) rs = rs.substring(0, 120) + "...";
            return "HTTP " + code + " " + rs;
        } catch (Throwable t) {
            return "失败 " + t;
        }
    }

    private static String replaceRoomAndMsg(long room, String text) {
        String base = String.valueOf(23227293L);
        List<String> out = new ArrayList<>();
        String body = TEMPLATE_BODY.replace(base, String.valueOf(room));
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
