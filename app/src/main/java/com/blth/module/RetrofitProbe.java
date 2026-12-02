package com.blth.module;

import java.lang.reflect.Method;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

public final class RetrofitProbe {

    private RetrofitProbe() {
    }

    public static void install(ClassLoader cl) {
        try {
            Class<?> cls = Class.forName("retrofit2.f$a", false, cl);
            Method[] ms = cls.getDeclaredMethods();
            int hooked = 0;

            for (Method m : ms) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 3
                        && pt[0] == Object.class
                        && pt[1] == Method.class
                        && pt[2] == Object[].class) {
                    XposedBridge.hookMethod(m, new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam p) {
                            try {
                                Method target = (Method) p.args[1];
                                Object[] a = (Object[]) p.args[2];

                                boolean want = false;
                                for (Object an : target.getAnnotations()) {
                                    if (String.valueOf(an).contains("dM/sendmsg")) {
                                        want = true;
                                        break;
                                    }
                                }
                                if (!want) return;

                                StringBuilder sb = new StringBuilder();
                                sb.append(target.getDeclaringClass().getName())
                                        .append('#').append(target.getName())
                                        .append(" 返回=").append(target.getReturnType().getSimpleName())
                                        .append(" 参数=[");
                                for (Class<?> c : target.getParameterTypes()) {
                                    sb.append(c.getSimpleName()).append(',');
                                }
                                sb.append("] 实参=[");
                                if (a != null) {
                                    for (Object o : a) {
                                        sb.append(o == null ? "null"
                                                : (o.getClass().getSimpleName() + "=" + o)).append(" | ");
                                    }
                                }
                                sb.append(']');
                                LogOverlay.log(MainHook.TAG + " RFT " + sb);
                            } catch (Throwable t) {
                                LogOverlay.log(MainHook.TAG + " RFT 解析失败: " + t);
                            }
                        }
                    });
                    hooked++;
                }
            }

            LogOverlay.log(MainHook.TAG + " RetrofitProbe 挂载 命中=" + hooked);
        } catch (Throwable t) {
            LogOverlay.log(MainHook.TAG + " RetrofitProbe 失败: " + t);
        }
    }
}
