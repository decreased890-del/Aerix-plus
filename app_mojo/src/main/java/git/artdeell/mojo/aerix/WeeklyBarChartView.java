package git.artdeell.mojo.aerix;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

/**
 * Minimalist rounded warm-cream Mon–Sun bar chart for Playtime Stats & Journal.
 */
public class WeeklyBarChartView extends View {
    private static final String[] DAYS = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};
    private float[] mHours = new float[]{0, 0, 0, 0, 0, 0, 0};
    private final Paint mBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mTrackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mGridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public WeeklyBarChartView(Context context) {
        super(context);
        init();
    }

    public WeeklyBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        mBarPaint.setColor(0xFFEDE8DF);
        mTrackPaint.setColor(0xFF232328);
        mGridPaint.setColor(0xFF222227);
        mGridPaint.setStrokeWidth(1.5f);
        mTextPaint.setColor(0xFF8A867E);
        mTextPaint.setTextAlign(Paint.Align.CENTER);
        mTextPaint.setTextSize(10f * getResources().getDisplayMetrics().scaledDensity);
    }

    public void setHours(float[] hours) {
        if (hours != null && hours.length == 7) {
            mHours = hours;
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        float d = getResources().getDisplayMetrics().density;
        float w = getWidth();
        float h = getHeight();
        float topPad = 14f * d;
        float bottomPad = 24f * d;
        float chartH = Math.max(10f, h - topPad - bottomPad);

        float maxH = 1f;
        for (float v : mHours) if (v > maxH) maxH = v;

        for (int i = 0; i <= 3; i++) {
            float y = topPad + chartH * (i / 3f);
            c.drawLine(8f * d, y, w - 8f * d, y, mGridPaint);
        }

        float slotW = (w - 16f * d) / 7f;
        float barW = Math.min(28f * d, slotW * 0.56f);
        for (int i = 0; i < 7; i++) {
            float cx = 8f * d + slotW * (i + 0.5f);
            RectF track = new RectF(cx - barW / 2f, topPad, cx + barW / 2f, topPad + chartH);
            c.drawRoundRect(track, 5f * d, 5f * d, mTrackPaint);

            float frac = mHours[i] / maxH;
            if (frac > 0.01f) {
                float bh = Math.max(6f * d, chartH * frac);
                RectF bar = new RectF(cx - barW / 2f, topPad + chartH - bh, cx + barW / 2f, topPad + chartH);
                c.drawRoundRect(bar, 5f * d, 5f * d, mBarPaint);
            }
            c.drawText(DAYS[i], cx, h - 6f * d, mTextPaint);
        }
    }
}
