// FILE: ui/common/CircularEnergyView.java
package com.example.surya_shakti.ui.common;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.surya_shakti.R;

public class CircularEnergyView extends View {

    private Paint outerTrackPaint;
    private Paint outerFillPaint;
    private Paint innerTrackPaint;
    private Paint innerFillPaint;
    private Paint centerTextPaint;
    private Paint subLabelPaint;

    private RectF outerRect;
    private RectF innerRect;

    private float consumptionPercent = 0f;  // 0–100
    private float generationPercent = 0f;   // 0–100
    private float independenceScore = 0f;   // 0–100

    private float animatedConsumption = 0f;
    private float animatedGeneration = 0f;

    private static final float STROKE_WIDTH = 28f;
    private static final float INNER_STROKE_WIDTH = 22f;
    private static final float START_ANGLE = -90f;

    public CircularEnergyView(Context context) {
        super(context);
        init();
    }

    public CircularEnergyView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CircularEnergyView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Outer ring track (black/grey)
        outerTrackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        outerTrackPaint.setStyle(Paint.Style.STROKE);
        outerTrackPaint.setStrokeWidth(STROKE_WIDTH);
        outerTrackPaint.setColor(ContextCompat.getColor(getContext(), R.color.solar_grey));
        outerTrackPaint.setStrokeCap(Paint.Cap.ROUND);

        // Outer ring fill (yellow — consumption)
        outerFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        outerFillPaint.setStyle(Paint.Style.STROKE);
        outerFillPaint.setStrokeWidth(STROKE_WIDTH);
        outerFillPaint.setColor(ContextCompat.getColor(getContext(), R.color.solar_yellow));
        outerFillPaint.setStrokeCap(Paint.Cap.ROUND);

        // Inner ring track (black/grey)
        innerTrackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerTrackPaint.setStyle(Paint.Style.STROKE);
        innerTrackPaint.setStrokeWidth(INNER_STROKE_WIDTH);
        innerTrackPaint.setColor(ContextCompat.getColor(getContext(), R.color.solar_grey));
        innerTrackPaint.setStrokeCap(Paint.Cap.ROUND);

        // Inner ring fill (green — generation)
        innerFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerFillPaint.setStyle(Paint.Style.STROKE);
        innerFillPaint.setStrokeWidth(INNER_STROKE_WIDTH);
        innerFillPaint.setColor(ContextCompat.getColor(getContext(), R.color.solar_green));
        innerFillPaint.setStrokeCap(Paint.Cap.ROUND);

        // Center text (independence score %)
        centerTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerTextPaint.setColor(ContextCompat.getColor(getContext(), R.color.solar_yellow));
        centerTextPaint.setTextSize(64f);
        centerTextPaint.setTextAlign(Paint.Align.CENTER);
        centerTextPaint.setFakeBoldText(true);

        // Sub-label "Energy Independence"
        subLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subLabelPaint.setColor(ContextCompat.getColor(getContext(), R.color.solar_white));
        subLabelPaint.setTextSize(24f);
        subLabelPaint.setTextAlign(Paint.Align.CENTER);

        outerRect = new RectF();
        innerRect = new RectF();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float padding = STROKE_WIDTH + 8f;
        outerRect.set(padding, padding, w - padding, h - padding);

        float innerPadding = STROKE_WIDTH + INNER_STROKE_WIDTH + 16f;
        innerRect.set(innerPadding, innerPadding, w - innerPadding, h - innerPadding);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        // Draw outer ring (consumption)
        canvas.drawArc(outerRect, 0f, 360f, false, outerTrackPaint);
        float outerSweep = (animatedConsumption / 100f) * 360f;
        if (outerSweep > 0) {
            canvas.drawArc(outerRect, START_ANGLE, outerSweep, false, outerFillPaint);
        }

        // Draw inner ring (generation)
        canvas.drawArc(innerRect, 0f, 360f, false, innerTrackPaint);
        float innerSweep = (animatedGeneration / 100f) * 360f;
        if (innerSweep > 0) {
            canvas.drawArc(innerRect, START_ANGLE, innerSweep, false, innerFillPaint);
        }

        // Draw center text
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        String scoreText = String.format("%.0f%%", independenceScore);
        canvas.drawText(scoreText, centerX, centerY, centerTextPaint);

        // Draw sub-label
        canvas.drawText(getContext().getString(R.string.energy_independence), centerX, centerY + 40f, subLabelPaint);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredSize = 500;
        int width = resolveSize(desiredSize, widthMeasureSpec);
        int height = resolveSize(desiredSize, heightMeasureSpec);
        int size = Math.min(width, height);
        setMeasuredDimension(size, size);
    }

    /**
     * Bind data and animate arcs from 0 to target values.
     * @param consumption  percentage 0–100 for outer ring
     * @param generation   percentage 0–100 for inner ring
     * @param independence independence score 0–100
     */
    public void setData(float consumption, float generation, float independence) {
        this.consumptionPercent = Math.min(100f, Math.max(0f, consumption));
        this.generationPercent = Math.min(100f, Math.max(0f, generation));
        this.independenceScore = independence;
        animateArcs();
    }

    private void animateArcs() {
        // Animate outer ring (consumption)
        ValueAnimator outerAnimator = ValueAnimator.ofFloat(0f, consumptionPercent);
        outerAnimator.setDuration(1200);
        outerAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        outerAnimator.addUpdateListener(animation -> {
            animatedConsumption = (float) animation.getAnimatedValue();
            invalidate();
        });
        outerAnimator.start();

        // Animate inner ring (generation)
        ValueAnimator innerAnimator = ValueAnimator.ofFloat(0f, generationPercent);
        innerAnimator.setDuration(1200);
        innerAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        innerAnimator.addUpdateListener(animation -> {
            animatedGeneration = (float) animation.getAnimatedValue();
            invalidate();
        });
        innerAnimator.start();
    }
}
