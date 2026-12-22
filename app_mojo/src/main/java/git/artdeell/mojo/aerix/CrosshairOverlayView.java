package git.artdeell.mojo.aerix;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

/**
 * Lightweight touch-through custom crosshair view used both in GameActivity and live preview.
 */
public class CrosshairOverlayView extends View {
    private AerixStore.CrosshairSettings mSettings = new AerixStore.CrosshairSettings();
    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mOutlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public CrosshairOverlayView(Context context) {
        super(context);
        init();
    }

    public CrosshairOverlayView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setClickable(false);
        setFocusable(false);
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeCap(Paint.Cap.ROUND);
        mOutlinePaint.setStyle(Paint.Style.STROKE);
        mOutlinePaint.setStrokeCap(Paint.Cap.ROUND);
        mOutlinePaint.setColor(Color.BLACK);
    }

    public void setSettings(AerixStore.CrosshairSettings s) {
        mSettings = s == null ? new AerixStore.CrosshairSettings() : s;
        setVisibility(mSettings.enabled ? VISIBLE : GONE);
        invalidate();
    }

    public void setPreviewSettings(AerixStore.CrosshairSettings s) {
        mSettings = s == null ? new AerixStore.CrosshairSettings() : s;
        setVisibility(VISIBLE);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float d = getResources().getDisplayMetrics().density;
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float size = Math.max(2f, mSettings.sizePx * d * 0.85f);
        float thick = Math.max(1f, mSettings.thicknessPx * d * 0.75f);
        float gap = Math.max(0f, mSettings.gapPx * d * 0.75f);
        int alpha = Math.max(15, Math.min(255, (int) (mSettings.opacityPercent * 2.55f)));

        int col = (mSettings.color & 0x00FFFFFF) | (alpha << 24);
        mPaint.setColor(col);
        mPaint.setStrokeWidth(thick);
        mOutlinePaint.setColor(Color.argb(alpha, 0, 0, 0));
        mOutlinePaint.setStrokeWidth(thick + Math.max(1.5f, d));

        String shape = mSettings.shape == null ? "cross" : mSettings.shape;
        if ("dot".equals(shape)) {
            if (mSettings.outline) {
                mOutlinePaint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy, Math.max(2f, thick * 1.6f) + d, mOutlinePaint);
                mOutlinePaint.setStyle(Paint.Style.STROKE);
            }
            mPaint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(cx, cy, Math.max(2f, thick * 1.6f), mPaint);
            mPaint.setStyle(Paint.Style.STROKE);
        } else if ("circle".equals(shape)) {
            float r = Math.max(4f, size * 0.8f);
            if (mSettings.outline) canvas.drawCircle(cx, cy, r, mOutlinePaint);
            canvas.drawCircle(cx, cy, r, mPaint);
        } else {
            boolean isT = "tshape".equals(shape);
            if (mSettings.outline) {
                drawLines(canvas, cx, cy, size, gap, isT, mOutlinePaint);
            }
            drawLines(canvas, cx, cy, size, gap, isT, mPaint);
        }
    }

    private void drawLines(Canvas c, float cx, float cy, float size, float gap, boolean isT, Paint p) {
        c.drawLine(cx - gap - size, cy, cx - gap, cy, p);
        c.drawLine(cx + gap, cy, cx + gap + size, cy, p);
        c.drawLine(cx, cy + gap, cx, cy + gap + size, p);
        if (!isT) {
            c.drawLine(cx, cy - gap - size, cx, cy - gap, p);
        }
    }
}
