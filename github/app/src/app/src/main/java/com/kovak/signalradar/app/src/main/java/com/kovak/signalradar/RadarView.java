package com.kovak.signalradar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

public class RadarView extends View {
    private Paint paint;
    private float heading = 0;
    private List<Device> devices = new ArrayList<>();
    private long startTime = System.currentTimeMillis();

    public static class Device {
        public String ssid, mac;
        public int rssi;
        public Device(String s, String m, int r) { ssid = s; mac = m; rssi = r; }
    }

    public RadarView(Context context) {
        super(context);
        paint = new Paint();
        paint.setAntiAlias(true);
        paint.setColor(Color.CYAN);
        paint.setStyle(Paint.Style.STROKE);
    }

    public void updateHeading(float h) { this.heading = h; invalidate(); }
    public void updateDevices(List<Device> d) { this.devices = d; invalidate(); }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        int cx = w / 2, cy = h / 2;
        int r = Math.min(cx, cy) - 20;

        // پس‌زمینه
        canvas.drawColor(Color.BLACK);

        // حلقه‌ها
        paint.setStrokeWidth(2);
        paint.setColor(Color.parseColor("#003333"));
        canvas.drawCircle(cx, cy, r, paint);
        canvas.drawCircle(cx, cy, r * 0.66f, paint);
        canvas.drawCircle(cx, cy, r * 0.33f, paint);

        // خطوط
        canvas.drawLine(cx - r, cy, cx + r, cy, paint);
        canvas.drawLine(cx, cy - r, cx, cy + r, paint);

        // خط اسکن چرخان
        float sweepAngle = (System.currentTimeMillis() - startTime) / 10f % 360;
        paint.setColor(Color.CYAN);
        paint.setStrokeWidth(4);
        double rad = Math.toRadians(sweepAngle - 90);
        canvas.drawLine(cx, cy, cx + (float)(r * Math.cos(rad)), cy + (float)(r * Math.sin(rad)), paint);

        // نمایش دستگاه‌ها
        paint.setStyle(Paint.Style.FILL);
        paint.setTextSize(30);
        for (int i = 0; i < devices.size(); i++) {
            Device d = devices.get(i);
            // فاصله بر اساس RSSI
            float strength = (d.rssi + 100) / 70f; 
            if (strength > 1) strength = 1; if (strength < 0.1f) strength = 0.1f;
            float dist = r * (1.1f - strength); 

            // زاویه (چون فعلاً bearing نداریم، پخش‌شون می‌کنیم)
            double angle = Math.toRadians((i * 137.5 + heading) % 360 - 90);
            
            float x = cx + (float)(dist * Math.cos(angle));
            float y = cy + (float)(dist * Math.sin(angle));

            paint.setColor(d.ssid.startsWith("NE*") ? Color.GREEN : Color.MAGENTA);
            canvas.drawCircle(x, y, 10, paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(25);
            canvas.drawText(d.ssid.length() > 8 ? d.ssid.substring(0,8) : d.ssid, x + 15, y + 8, paint);
        }

        // نقطه مرکز
        paint.setColor(Color.WHITE);
        canvas.drawCircle(cx, cy, 8, paint);

        invalidate(); // رفرش مداوم
    }
          }
