package com.blth.module;

import android.app.Activity;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import de.robv.android.xposed.XposedBridge;

public final class LogOverlay {

    private static final int MAX_LINES = 14;
    private static final Object LOCK = new Object();
    private static final StringBuilder BUF = new StringBuilder();

    private static TextView sView;
    private static Activity sAct;
    private static boolean sVisible = true;

    private LogOverlay() {
    }

    public static void log(String msg) {
        XposedBridge.log(msg);
        append(msg);
    }

    private static void append(String msg) {
        String t = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        synchronized (LOCK) {
            BUF.append(t).append(' ').append(msg).append('\n');
            if (BUF.length() > 20000) {
                BUF.delete(0, BUF.length() - 12000);
            }
        }
        refresh();
    }

    private static void refresh() {
        final TextView v = sView;
        if (v == null) return;
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                String text;
                synchronized (LOCK) {
                    String[] lines = BUF.toString().split("\n");
                    int from = Math.max(0, lines.length - MAX_LINES);
                    StringBuilder sb = new StringBuilder();
                    for (int i = from; i < lines.length; i++) {
                        sb.append(lines[i]).append('\n');
                    }
                    text = sb.toString();
                }
                try {
                    v.setText(text);
                } catch (Throwable ignore) {
                }
            }
        });
    }

    public static void attach(final Activity act) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (sView != null && sAct == act) return;

                    if (sView != null) {
                        try {
                            ((ViewGroup) sView.getParent()).removeView(sView);
                        } catch (Throwable ignore) {
                        }
                        sView = null;
                    }

                    TextView tv = new TextView(act);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9);
                    tv.setTextColor(Color.WHITE);
                    tv.setBackgroundColor(0xCC000000);
                    tv.setPadding(14, 14, 14, 14);
                    tv.setText("BLTH 日志\n");
                    tv.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            sVisible = !sVisible;
                            v.setVisibility(sVisible ? View.VISIBLE : View.GONE);
                        }
                    });

                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.leftMargin = 18;
                    lp.rightMargin = 18;
                    lp.bottomMargin = 220;
                    lp.gravity = Gravity.BOTTOM;

                    ((ViewGroup) act.getWindow().getDecorView()).addView(tv, lp);

                    sView = tv;
                    sAct = act;
                    sVisible = true;

                    XposedBridge.log(MainHook.TAG + " 悬浮日志已挂载");
                    refresh();
                } catch (Throwable t) {
                    XposedBridge.log(MainHook.TAG + " 悬浮日志失败: " + t);
                }
            }
        });
    }
}
