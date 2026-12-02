package com.blth.module;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodHook.MethodHookParam;
import de.robv.android.xposed.XposedBridge;

public final class RetrofitProbe {

    private static final Set<String> DUMPED = new HashSet<>();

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

            StringBuilder sb = new StringBuilder();
            Object self = p.thisObject;
            sb.append(mm.getName()).append(" this=")
                    .append(self == null ? "null" : self.getClass().getName());
            if (p.args != null) {
                sb.append(" 实参=[");
                for (Object o : p.args) {
                    sb.append(o == null ? "null" : (o.getClass().getSimpleName() + "=" + o)).append(" | ");
                }
                sb.append(']');
            }
            LogOverlay.log(MainHook.TAG + " RP " + sb);

            if (self == null) return;
            Class<?> c = self.getClass();
            for (Field f : c.getDeclaredFields()) {
                StringBuilder fs = new StringBuilder();
                fs.append("RP 字段 ").append(c.getSimpleName()).append('.').append(f.getName())
                        .append(" : ").append(f.getType().getName());
                try {
                    f.setAccessible(true);
                    Object v = f.get(self);
                    fs.append(" 值=").append(v == null ? "null" : v.getClass().getName());
                    if (v instanceof Method) {
                        Method tm = (Method) v;
                        fs.append(" -> ").append(tm.getDeclaringClass().getName()).append('#')
                                .append(tm.getName()).append(" 注解=");
                        for (Object an : tm.getAnnotations()) {
                            fs.append('[').append(String.valueOf(an)).append(']');
                        }
                    }
                } catch (Throwable t) {
                    fs.append(" <读取失败 ").append(t).append('>');
                }
                LogOverlay.log(MainHook.TAG + " " + fs);
            }
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " RP 解析失败: " + t);
        }
    }
}
