package com.blth.module;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodHook.MethodHookParam;
import de.robv.android.xposed.XposedBridge;

public final class RetrofitProbe {

    private static final Set<String> LOGGED = new HashSet<>();
    private static final Set<String> HIT = new HashSet<>();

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
            String name = mm.getName();

            boolean first;
            synchronized (LOGGED) {
                first = LOGGED.add(name);
            }
            if (first) {
                StringBuilder sb = new StringBuilder();
                for (Class<?> c : mm.getParameterTypes()) {
                    sb.append(c.getSimpleName()).append(',');
                }
                LogOverlay.log(MainHook.TAG + " RP 方法 " + name + "(" + sb + ") 实参个数="
                        + (p.args == null ? 0 : p.args.length));
            }

            Method target = findMethodField(p.thisObject);
            if (target == null) return;

            boolean want = false;
            for (Object an : target.getAnnotations()) {
                if (String.valueOf(an).contains("dM/sendmsg")) {
                    want = true;
                    break;
                }
            }
            if (!want) return;

            if (!HIT.add(target.getName())) return;

            StringBuilder sb = new StringBuilder();
            sb.append(target.getDeclaringClass().getName()).append('#').append(target.getName())
                    .append(" 返回=").append(target.getReturnType().getSimpleName())
                    .append(" 参数=[");
            for (Class<?> c : target.getParameterTypes()) {
                sb.append(c.getSimpleName()).append(',');
            }
            sb.append("] 实参=[");
            Object[] a = extractArgs(p);
            if (a != null) {
                for (Object o : a) {
                    sb.append(o == null ? "null" : (o.getClass().getSimpleName() + "=" + o)).append(" | ");
                }
            }
            sb.append(']');
            LogOverlay.log(MainHook.TAG + " RFT " + sb);
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " RFT 解析失败: " + t);
        }
    }

    private static Method findMethodField(Object obj) {
        if (obj == null) return null;
        for (Field f : obj.getClass().getDeclaredFields()) {
            if (f.getType() == Method.class) {
                try {
                    f.setAccessible(true);
                    Object v = f.get(obj);
                    if (v instanceof Method) return (Method) v;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static Object[] extractArgs(MethodHookParam p) {
        if (p.args == null) return null;
        for (Object o : p.args) {
            if (o instanceof Object[]) return (Object[]) o;
        }
        return p.args;
    }
}
