package git.artdeell.mojo.aerix;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

/**
 * Minimalist glowing warm-cream concentric waveform orb for Aerix AI Live Voice Chat.
 */
public class VoiceOrbView extends View {
    private final Paint mRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mCorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float mPhase = 0f;
    private float mAmplitude = 0.25f;
    private boolean mActive = false;

    private final Runnable mTick = new Runnable() {
        @Override
        public void run() {
            mPhase += mActive ? 0.09f : 0.025f;
            invalidate();
            if (isAttachedToWindow()) postDelayed(this, 32);
        }
    };

    public VoiceOrbView(Context context) {
        super(context);
        init();
    }

    public VoiceOrbView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        mRingPaint.setStyle(Paint.Style.STROKE);
        mRingPaint.setColor(0xFFEDE8DF);
    }

    public void setActive(boolean active) {
        mActive = active;
    }

    public void setAmplitude(float rmsDb) {
        float norm = Math.max(0.15f, Math.min(1f, (rmsDb + 2f) / 12f));
        mAmplitude = mAmplitude * 0.65f + norm * 0.35f;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        post(mTick);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(mTick);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float maxR = Math.min(cx, cy) * 0.92f;
        float coreR = maxR * (0.20f + (mActive ? 0.05f * (float) Math.sin(mPhase * 1.8f) : 0f));

        mCorePaint.setShader(new RadialGradient(cx, cy, coreR * 1.9f,
                new int[]{0xFFFFFBF2, 0xCCEDE8DF, 0x00EDE8DF},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, coreR * 1.9f, mCorePaint);

        int rings = 6;
        for (int i = 0; i < rings; i++) {
            float t = (i + 1) / (float) rings;
            float wave = (float) Math.sin(mPhase - i * 0.65f) * (mActive ? 10f * mAmplitude : 2.5f);
            float r = coreR + (maxR - coreR) * t + wave;
            int alpha = (int) ((1f - t * 0.78f) * (mActive ? 175 : 95));
            mRingPaint.setAlpha(Math.max(12, Math.min(200, alpha)));
            mRingPaint.setStrokeWidth(Math.max(1.2f, 2.6f - t * 1.4f));
            canvas.drawCircle(cx, cy, Math.max(coreR, r), mRingPaint);
        }
    }
}
