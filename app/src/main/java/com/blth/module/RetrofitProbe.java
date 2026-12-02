package com.blth.module;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodHook.MethodHookParam;
import de.robv.android.xposed.XposedBridge;

public final class RetrofitProbe {

    private static final int MAX_LOG = 40;
    private static int count = 0;
    private static boolean dumped = false;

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
            Object[] arr = findArray(p.args);
            if (arr == null || arr.length == 0) return;
            if (count >= MAX_LOG) return;
            count++;

            Method mm = (Method) p.method;
            StringBuilder sb = new StringBuilder();
            sb.append("RP 调用 ").append(mm.getName()).append(" 参").append(arr.length).append("= ");
            for (int i = 0; i < arr.length && i < 20; i++) {
                Object e = arr[i];
                String s = e == null ? "null" : String.valueOf(e);
                if (s.length() > 70) s = s.substring(0, 70) + "...";
                sb.append('[').append(i).append(']')
                        .append(e == null ? "" : e.getClass().getSimpleName())
                        .append('=').append(s).append(' ');
            }
            LogOverlay.log(MainHook.TAG + " " + sb);

            if (!dumped) {
                dumped = true;
                Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
                int[] lines = new int[]{0};
                dump(p.thisObject, 1, seen, lines);
                dump(arr, 1, seen, lines);
            }
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " RP 解析失败: " + t);
        }
    }

    private static Object[] findArray(Object[] args) {
        if (args == null) return null;
        for (Object o : args) {
            if (o instanceof Object[]) return (Object[]) o;
        }
        return null;
    }

    private static void dump(Object o, int depth, Set<Object> seen, int[] lines) {
        if (o == null || depth > 2 || lines[0] > 40) return;
        Class<?> c = o.getClass();
        if (!seen.add(o)) return;
        for (Field f : c.getDeclaredFields()) {
            if (lines[0] > 40) return;
            StringBuilder sb = new StringBuilder();
            sb.append("RP ");
            for (int i = 0; i < depth; i++) sb.append(' ');
            sb.append(c.getSimpleName()).append('.').append(f.getName())
                    .append(" : ").append(f.getType().getName());
            Object v = null;
            boolean ok = false;
            try {
                f.setAccessible(true);
                v = f.get(o);
                ok = true;
            } catch (Throwable t) {
                sb.append(" <不可读>");
            }
            if (ok) {
                sb.append(" = ").append(v == null ? "null" : v.getClass().getName());
                if (v instanceof Method) {
                    Method tm = (Method) v;
                    sb.append(" -> ").append(tm.getDeclaringClass().getName()).append('#').append(tm.getName());
                    for (Object an : tm.getAnnotations()) {
                        sb.append(" [").append(String.valueOf(an)).append(']');
                    }
                }
            }
            lines[0]++;
            LogOverlay.log(MainHook.TAG + " " + sb);
            if (ok && v != null && !(v instanceof String) && !(v instanceof Number)
                    && !(v instanceof Boolean) && !(v instanceof Class)
                    && !(v instanceof Method) && !(v instanceof Enum)) {
                dump(v, depth + 1, seen, lines);
            }
        }
    }
}
