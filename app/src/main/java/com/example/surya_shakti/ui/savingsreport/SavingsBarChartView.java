// FILE: ui/savingsreport/SavingsBarChartView.java
package com.example.surya_shakti.ui.savingsreport;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.surya_shakti.R;
import com.example.surya_shakti.data.model.EnergyLog;
import com.example.surya_shakti.data.model.WeatherCondition;
import com.example.surya_shakti.util.DateUtils;
import com.example.surya_shakti.util.EnergyCalculator;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SavingsBarChartView extends View {

    private Paint barPositivePaint, barNegativePaint, barNoDataPaint;
    private Paint axisPaint, labelPaint, yAxisLabelPaint;
    private float BAR_WIDTH, BAR_SPACING;
    private float PAD_LEFT, PAD_BOTTOM, PAD_TOP, PAD_RIGHT;
    private List<DayData> days = new ArrayList<>();
    private float maxSavings = 1f;
    private float animProgress = 0f;
    private boolean animated = false;
    private GestureDetector gd;
    private float scrollOff = 0f, maxScroll = 0f;

    public SavingsBarChartView(Context c) { super(c); init(); }
    public SavingsBarChartView(Context c, @Nullable AttributeSet a) { super(c, a); init(); }
    public SavingsBarChartView(Context c, @Nullable AttributeSet a, int d) { super(c, a, d); init(); }

    private void init() {
        float dp = getResources().getDisplayMetrics().density;
        BAR_WIDTH = 48f * dp; BAR_SPACING = 12f * dp;
        PAD_LEFT = 56f * dp; PAD_BOTTOM = 56f * dp; PAD_TOP = 20f * dp; PAD_RIGHT = 16f * dp;

        barPositivePaint = makePaint(R.color.solar_yellow);
        barNegativePaint = makePaint(R.color.solar_red);
        barNoDataPaint = makePaint(R.color.solar_grey);
        axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        axisPaint.setColor(ContextCompat.getColor(getContext(), R.color.solar_grey));
        axisPaint.setStrokeWidth(2f * dp);
        labelPaint = makeTextPaint(R.color.solar_white, 10f * dp, Paint.Align.CENTER);
        yAxisLabelPaint = makeTextPaint(R.color.solar_white, 10f * dp, Paint.Align.RIGHT);

        gd = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onScroll(@Nullable MotionEvent e1, @NonNull MotionEvent e2, float dx, float dy) {
                scrollOff = Math.max(0, Math.min(maxScroll, scrollOff + dx)); invalidate(); return true;
            }
            @Override public boolean onSingleTapUp(@NonNull MotionEvent e) { handleTap(e.getX(), e.getY()); return true; }
        });
    }

    private Paint makePaint(int colorRes) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setColor(ContextCompat.getColor(getContext(), colorRes)); p.setStyle(Paint.Style.FILL); return p;
    }
    private Paint makeTextPaint(int colorRes, float size, Paint.Align align) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setColor(ContextCompat.getColor(getContext(), colorRes)); p.setTextSize(size); p.setTextAlign(align); return p;
    }

    public void setData(List<EnergyLog> logs) {
        days.clear();
        Map<Long, EnergyLog> map = new HashMap<>();
        if (logs != null) for (EnergyLog l : logs) map.put(DateUtils.getStartOfDayTimestamp(new java.util.Date(l.getDate())), l);
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0);
        maxSavings = 1f;
        for (int i = 29; i >= 0; i--) {
            Calendar dc = (Calendar) cal.clone(); dc.add(Calendar.DAY_OF_YEAR, -i);
            long ts = dc.getTimeInMillis();
            DayData dd = new DayData(); dd.date = ts; dd.dateLabel = DateUtils.formatShortDate(ts);
            EnergyLog log = map.get(ts);
            if (log != null) {
                dd.hasData = true; dd.gen = log.getGeneratedKwh(); dd.con = log.getConsumedKwh();
                dd.savings = EnergyCalculator.calculateSavings(dd.gen, dd.con, log.getPerUnitRateRupees());
                dd.independence = EnergyCalculator.calculateGreenIndependenceScore(dd.gen, dd.con);
                dd.positive = dd.gen >= dd.con; dd.weather = log.getWeatherCondition();
                maxSavings = Math.max(maxSavings, Math.abs(dd.savings));
            }
            days.add(dd);
        }
        maxScroll = Math.max(0, PAD_LEFT + (days.size() * (BAR_WIDTH + BAR_SPACING)) + PAD_RIGHT - getWidth());
        if (!animated) { animated = true; ValueAnimator a = ValueAnimator.ofFloat(0f, 1f); a.setDuration(1200); a.setInterpolator(new AccelerateDecelerateInterpolator());
            a.addUpdateListener(an -> { animProgress = (float) an.getAnimatedValue(); invalidate(); }); a.start();
        } else { animProgress = 1f; invalidate(); }
    }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        maxScroll = Math.max(0, PAD_LEFT + (days.size() * (BAR_WIDTH + BAR_SPACING)) + PAD_RIGHT - w);
    }

    @Override protected void onDraw(@NonNull Canvas c) {
        super.onDraw(c); if (days.isEmpty()) return;
        float dp = getResources().getDisplayMetrics().density;
        float ch = getHeight() - PAD_TOP - PAD_BOTTOM, cb = getHeight() - PAD_BOTTOM;
        c.drawLine(PAD_LEFT, PAD_TOP, PAD_LEFT, cb, axisPaint);
        c.drawLine(PAD_LEFT, cb, getWidth(), cb, axisPaint);
        for (int i = 0; i <= 4; i++) {
            float v = (maxSavings / 4) * i, y = cb - (ch / 4) * i;
            c.drawText(String.format(Locale.getDefault(), "₹%.0f", v), PAD_LEFT - 8f, y + 4f, yAxisLabelPaint);
            if (i > 0) { Paint gp = new Paint(); gp.setColor(ContextCompat.getColor(getContext(), R.color.solar_grey)); gp.setAlpha(60); c.drawLine(PAD_LEFT, y, getWidth(), y, gp); }
        }
        c.save(); c.clipRect(PAD_LEFT, 0, getWidth(), getHeight());
        for (int i = 0; i < days.size(); i++) {
            DayData d = days.get(i);
            float bl = PAD_LEFT + (i * (BAR_WIDTH + BAR_SPACING)) + BAR_SPACING / 2 - scrollOff, br = bl + BAR_WIDTH;
            if (br < PAD_LEFT || bl > getWidth()) continue;
            Paint bp; float bh;
            if (!d.hasData) { bp = barNoDataPaint; bh = ch * 0.05f * animProgress; }
            else { bp = d.positive ? barPositivePaint : barNegativePaint; bh = (Math.abs(d.savings) / maxSavings) * ch * animProgress; }
            bh = Math.max(bh, 4f); float bt = cb - bh;
            c.drawRoundRect(new RectF(bl, bt, br, cb), 4f * dp, 4f * dp, bp);
            c.drawText(d.dateLabel, bl + BAR_WIDTH / 2, cb + 14f * dp, labelPaint);
        }
        c.restore();
    }

    @Override protected void onMeasure(int wms, int hms) {
        int h = (int)(220 * getResources().getDisplayMetrics().density);
        setMeasuredDimension(MeasureSpec.getSize(wms), resolveSize(h, hms));
    }

    @Override public boolean onTouchEvent(MotionEvent e) { return gd.onTouchEvent(e) || super.onTouchEvent(e); }

    private void handleTap(float x, float y) {
        float cb = getHeight() - PAD_BOTTOM;
        for (int i = 0; i < days.size(); i++) {
            DayData d = days.get(i);
            float bl = PAD_LEFT + (i * (BAR_WIDTH + BAR_SPACING)) + BAR_SPACING / 2 - scrollOff;
            if (x >= bl && x <= bl + BAR_WIDTH && y <= cb && d.hasData) { showTooltip(d, bl + BAR_WIDTH / 2, y); break; }
        }
    }

    private void showTooltip(DayData d, float ax, float ay) {
        float dp = getResources().getDisplayMetrics().density;
        TextView tv = new TextView(getContext());
        tv.setPadding((int)(12*dp),(int)(8*dp),(int)(12*dp),(int)(8*dp));
        tv.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.solar_dark_surface));
        tv.setTextColor(ContextCompat.getColor(getContext(), R.color.solar_white)); tv.setTextSize(12f);
        String we = d.weather == WeatherCondition.PARTLY_CLOUDY ? "🌤" : d.weather == WeatherCondition.CLOUDY ? "☁" : "☀";
        tv.setText(String.format(Locale.getDefault(), "%s %s\nGen: %.1f kWh | Con: %.1f kWh\nSavings: ₹%.2f\nIndependence: %.0f%%",
                DateUtils.formatDisplayDate(d.date), we, d.gen, d.con, d.savings, d.independence));
        PopupWindow pw = new PopupWindow(tv, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, true);
        pw.setElevation(8f*dp); int[] loc = new int[2]; getLocationOnScreen(loc);
        pw.showAtLocation(this, Gravity.NO_GRAVITY, loc[0]+(int)ax-80, loc[1]+(int)ay-(int)(100*dp));
        postDelayed(pw::dismiss, 3000);
    }

    static class DayData {
        long date; String dateLabel; boolean hasData; float gen, con, savings, independence; boolean positive; WeatherCondition weather;
    }
}
