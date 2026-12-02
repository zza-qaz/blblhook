package com.blth.module;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodHook.MethodHookParam;
import de.robv.android.xposed.XposedBridge;

public final class RetrofitProbe {

    private static final Set<String> SEEN = new HashSet<>();
    private static final int MAX_LOG = 150;
    private static int count = 0;

    private RetrofitProbe() {
    }

    public static void install(ClassLoader cl) {
        try {
            Class<?> cls = Class.forName("retrofit2.f$a", false, cl);
            int hooked = 0;
            for (Method m : cls.getDeclaredMethods()) {
                XposedBridge.hookMethod(m, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam p) {
                        inspect(p);
                    }
                });
                hooked++;
            }
            LogOverlay.log(MainHook.TAG + " RetrofitProbe 挂载 方法数=" + hooked);
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " RetrofitProbe 失败: " + t);
        }
    }

    private static void inspect(MethodHookParam p) {
        try {
            if (p.thisObject == null) return;
            if (count >= MAX_LOG) return;

            String notes = annotations(p.thisObject);
            String retType = field0(p.thisObject, "a");
            String key = notes + "|" + retType;

            Object[] arr = findArray(p.args);
            int n = arr == null ? -1 : arr.length;

            boolean isSend = notes.contains("sendmsg") || notes.contains("/dM/");
            if (!isSend) {
                synchronized (SEEN) {
                    if (!SEEN.add(key)) return;
                }
            }
            count++;

            StringBuilder sb = new StringBuilder();
            sb.append(isSend ? "★RFT " : "RP ").append(n < 0 ? "无参数" : ("参" + n));
            sb.append(" 返回=").append(retType);
            sb.append(" 注解=").append(notes);
            LogOverlay.log(MainHook.TAG + " " + sb);

            if (n > 0) {
                StringBuilder ab = new StringBuilder();
                ab.append("RP  实参");
                for (int i = 0; i < n && i < 25; i++) {
                    Object e = arr[i];
                    String s = e == null ? "null" : String.valueOf(e);
                    if (s.length() > 60) s = s.substring(0, 60) + "..";
                    ab.append(" [").append(i).append(']')
                            .append(e == null ? "" : e.getClass().getSimpleName())
                            .append('=').append(s);
                }
                LogOverlay.log(MainHook.TAG + " " + ab);
            }
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " RP 解析失败: " + t);
        }
    }

    private static String annotations(Object o) {
        try {
            Field f = o.getClass().getDeclaredField("b");
            f.setAccessible(true);
            Object v = f.get(o);
            if (!(v instanceof Object[])) return String.valueOf(v);
            StringBuilder sb = new StringBuilder();
            for (Object an : (Object[]) v) {
                sb.append(String.valueOf(an)).append(' ');
            }
            return sb.toString().trim();
        } catch (Throwable t) {
            return "<" + t + ">";
        }
    }

    private static String field0(Object o, String name) {
        try {
            Field f = o.getClass().getDeclaredField(name);
            f.setAccessible(true);
            Object v = f.get(o);
            return v == null ? "null" : String.valueOf(v);
        } catch (Throwable t) {
            return "<" + t + ">";
        }
    }

    private static Object[] findArray(Object[] args) {
        if (args == null) return null;
        for (Object o : args) {
            if (o instanceof Object[]) return (Object[]) o;
        }
        return null;
    }
}
