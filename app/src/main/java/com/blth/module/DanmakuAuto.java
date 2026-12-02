package com.blth.module;

import java.lang.reflect.Method;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

public final class DanmakuAuto {

    private static final long[] ROOMS = new long[]{22971736L, 1929354969L, 21669525L, 23966955L, 4945462L,
            23722638L, 13611387L, 2059863L, 25398130L, 3676295L, 25721937L, 506515L, 1718749125L,
            1738673759L, 32197497L, 1780365305L, 1881084481L, 122306L, 70292L, 23939275L, 2088946L,
            10485304L, 31731078L, 2160129L, 27288982L, 14552270L, 27742701L, 21520876L, 25918758L,
            1888541120L, 26297837L, 3715397L, 25678962L, 2448210L, 23567756L, 157713L, 24876215L, 22603245L,
            21842568L, 881519L, 4249838L, 5297962L, 1791699582L, 1774685703L, 30013108L, 24078537L, 865961L,
            30513533L, 22230707L, 23918645L, 32607684L, 22259633L, 24401076L, 27831438L, 22816111L, 544843L,
            23172269L, 1889484347L, 30791102L, 10339545L, 9530913L, 23205090L, 25415274L, 11409365L,
            7156976L, 4778539L, 12517803L, 9427247L, 1759875582L, 1833995193L, 25168691L, 139072L, 27839448L,
            5321739L, 1923353040L, 1708410708L, 22950495L, 1816694309L, 5084304L, 23866607L, 1866954239L,
            30187629L, 12770317L, 25123657L, 21780687L, 1975559629L, 1924296466L, 7851379L, 22051372L,
            21369082L, 545190L, 27810976L, 1063868L, 23224057L, 3627679L, 22473713L, 23048293L, 23419996L,
            1860192L, 1948971501L, 31306322L, 26470254L, 441396L, 4888267L, 30708084L, 22661476L, 31420669L,
            1785945952L, 21310114L, 200601L, 30790643L, 1933652860L, 5019582L, 733747L, 22647542L, 7979923L,
            3971337L, 1851655406L, 21209682L, 22480286L, 32605023L, 15014902L, 10137552L, 98188L, 32352630L,
            1975891327L, 27911922L, 5995961L, 21336766L, 30690158L, 1899230886L, 6942565L, 25361609L,
            22668114L, 25384898L, 2907165L, 7439898L, 22615207L, 23391476L, 25995100L, 1022803L, 23700595L,
            30810251L, 832274L, 1279577L, 10569420L, 907059L, 25267637L, 31649125L, 23584368L, 25192283L,
            1916951628L, 3131036L, 23954842L, 27658544L, 1829183828L, 27647083L, 25942348L, 544586L,
            21551548L, 32318220L, 26055171L, 1839142790L, 22707698L, 21437825L, 24532073L, 1539733L,
            21878574L, 21663890L, 24817751L, 1884223861L, 22334134L, 27501363L, 1393938L, 1199157L,
            23058934L, 14073160L, 1736192619L, 26470230L, 22915753L, 5867219L, 32028260L, 30403778L,
            1847878599L, 24291640L, 25303624L, 4642679L, 22627423L, 3933559L, 8469040L, 24049582L, 26998019L,
            21017005L, 9946868L, 1889487487L, 4089610L, 92133L, 1361615L, 22504289L, 7223493L, 883151L,
            1817648694L, 1942247224L, 1609760L, 1828271160L, 10951969L, 22529805L, 1892865686L};
    private static final long START_DELAY_MS = 5000L;
    private static final long INTERVAL_MS = 1000L;
    private static final long PROBE_ROOM = 21669525L;
    private static final int PROBE_BATCH = 10;
    private static final long PROBE_START_MS = 1000L;
    private static final long PROBE_MIN_MS = 200L;
    private static final long PROBE_MAX_MS = 8000L;
    private static final long PROBE_GAP_MS = 100L;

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
                    LogOverlay.log(MainHook.TAG + " DanmakuAuto 探测开始 房间=" + PROBE_ROOM
                            + " 每轮=" + PROBE_BATCH + "条 起始间隔=" + PROBE_START_MS + "ms");
                    runProbe(client, newCall);
                    LogOverlay.log(MainHook.TAG + " DanmakuAuto 探测流程结束");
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

    private static void runProbe(Object client, Method newCall) {
        long good = 0L;
        long bad = 0L;
        long cur = PROBE_START_MS;
        String lastBase = "";
        int dup = 0;
        for (int round = 1; round <= 16; round++) {
            int ok = 0;
            for (int i = 0; i < PROBE_BATCH; i++) {
                try {
                    Thread.sleep(cur);
                } catch (InterruptedException ignored) {
                }
                String base = new java.text.SimpleDateFormat("HH:mm:ss",
                        java.util.Locale.US).format(new java.util.Date());
                if (base.equals(lastBase)) {
                    dup++;
                } else {
                    lastBase = base;
                    dup = 0;
                }
                String text = dup == 0 ? base : base + "(" + dup + ")";
                String line = sendOnce(client, newCall, PROBE_ROOM, text);
                int code = parseCode(line);
                if (code == 0) {
                    ok++;
                }
                LogOverlay.log(MainHook.TAG + " 探测 第" + round + "轮 " + (i + 1) + "/"
                        + PROBE_BATCH + " 间隔=" + cur + "ms msg=" + text + " code=" + code);
            }
            LogOverlay.log(MainHook.TAG + " 探测 第" + round + "轮 间隔=" + cur
                    + "ms 成功=" + ok + "/" + PROBE_BATCH);

            boolean fullOk = ok == PROBE_BATCH;
            if (fullOk) {
                good = cur;
                if (bad == 0L) {
                    cur = Math.max(PROBE_MIN_MS, cur / 2);
                    if (cur == good) {
                        LogOverlay.log(MainHook.TAG + " 探测结束 已到下限 " + good + "ms");
                        return;
                    }
                } else {
                    if (bad - good <= PROBE_GAP_MS) {
                        LogOverlay.log(MainHook.TAG + " 探测结束 最低可用≈" + good
                                + "ms (失败点" + bad + "ms)");
                        return;
                    }
                    cur = (good + bad) / 2;
                }
            } else {
                bad = cur;
                if (good == 0L) {
                    if (cur >= PROBE_MAX_MS) {
                        LogOverlay.log(MainHook.TAG + " 探测结束 起始间隔即被限流，建议≥"
                                + PROBE_MAX_MS + "ms");
                        return;
                    }
                    cur = Math.min(PROBE_MAX_MS, cur * 2);
                } else {
                    if (bad - good <= PROBE_GAP_MS) {
                        LogOverlay.log(MainHook.TAG + " 探测结束 最低可用≈" + good
                                + "ms (失败点" + bad + "ms)");
                        return;
                    }
                    cur = (good + bad) / 2;
                }
            }
        }
        LogOverlay.log(MainHook.TAG + " 探测结束 轮次用尽 最低可用≈" + good + "ms");
    }

    private static int parseCode(String line) {
        try {
            int i = line.indexOf("code\":");
            if (i < 0) return -99999;
            int start = i + 6;
            int end = start;
            while (end < line.length()
                    && (Character.isDigit(line.charAt(end)) || line.charAt(end) == '-')) {
                end++;
            }
            return Integer.parseInt(line.substring(start, end));
        } catch (Throwable t) {
            return -99999;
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
