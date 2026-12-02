package com.blth.module;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Set;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodHook.MethodHookParam;
import de.robv.android.xposed.XposedBridge;

public final class RetrofitProbe {

    private static final Set<String> DUMPED = new HashSet<>();
    private static final int MAX_LINES = 80;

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
            Method mm = (Method) p.method;
            if (!DUMPED.add(mm.getName())) return;

            Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
            int[] lines = new int[]{0};
            Object self = p.thisObject;
            LogOverlay.log(MainHook.TAG + " RP c this=" + (self == null ? "null" : self.getClass().getName()));

            if (p.args != null) {
                int i = 0;
                for (Object a : p.args) {
                    if (a instanceof Object[]) {
                        Object[] arr = (Object[]) a;
                        LogOverlay.log(MainHook.TAG + " RP 实参数组 长度=" + arr.length);
                        for (int k = 0; k < arr.length && k < 30; k++) {
                            Object e = arr[k];
                            LogOverlay.log(MainHook.TAG + " RP   [" + k + "] "
                                    + (e == null ? "null" : (e.getClass().getSimpleName() + " = " + e)));
                        }
                    } else {
                        LogOverlay.log(MainHook.TAG + " RP   arg" + i + " "
                                + (a == null ? "null" : (a.getClass().getSimpleName() + " = " + a)));
                    }
                    i++;
                }
            }

            if (self != null) dump(self, 1, seen, lines);
            if (p.args != null) {
                for (Object a : p.args) {
                    if (a == null || !seen.add(a)) continue;
                    dump(a, 1, seen, lines);
                }
            }
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " RP 解析失败: " + t);
        }
    }

    private static void dump(Object o, int depth, Set<Object> seen, int[] lines) {
        if (o == null || depth > 3 || lines[0] > MAX_LINES) return;
        Class<?> c = o.getClass();
        if (!seen.add(o)) return;
        for (Field f : c.getDeclaredFields()) {
            if (lines[0] > MAX_LINES) return;
            StringBuilder sb = new StringBuilder();
            sb.append("RP ");
            for (int i = 0; i < depth; i++) sb.append(' ');
            sb.append(c.getSimpleName()).append('.').append(f.getName())
                    .append(" : ").append(f.getType().getSimpleName());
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
