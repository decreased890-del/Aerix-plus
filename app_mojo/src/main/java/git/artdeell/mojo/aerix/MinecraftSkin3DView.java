package git.artdeell.mojo.aerix;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * Hardware-accelerated OpenGL ES 2.0 3D rotatable Minecraft player model view.
 * Supports smooth 360-degree drag rotation with momentum inertia, subtle idle
 * breathing animation, real account skin loading (with local cache), and a
 * built-in dark AERIX ninja default skin.
 */
public class MinecraftSkin3DView extends GLSurfaceView {
    private final SkinRenderer mRenderer;
    private final GestureDetector mGestureDetector;
    private final ExecutorService mExec = Executors.newSingleThreadExecutor();

    private float mPrevX;
    private float mPrevY;
    private long mLastTouchTime;
    private float mVelYaw;
    private float mVelPitch;
    private String mLoadedUsername = "";

    public MinecraftSkin3DView(Context context) {
        this(context, null);
    }

    public MinecraftSkin3DView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setEGLContextClientVersion(2);
        setEGLConfigChooser(8, 8, 8, 8, 16, 0);
        getHolder().setFormat(PixelFormat.TRANSLUCENT);
        setZOrderOnTop(false);
        setPreserveEGLContextOnPause(true);

        mRenderer = new SkinRenderer(createDefaultAerixSkin());
        setRenderer(mRenderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);

        mGestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                mRenderer.resetView();
                return true;
            }
        });
    }

    /** Load the given Minecraft username's skin asynchronously with caching. */
    public void loadSkinForUsername(String username) {
        String clean = username == null ? "" : username.trim();
        if (clean.isEmpty() || clean.equalsIgnoreCase(mLoadedUsername)) return;
        mLoadedUsername = clean;
        mExec.execute(() -> {
            Bitmap bmp = null;
            File cacheDir = new File(getContext().getCacheDir(), "aerix_skins");
            if (!cacheDir.exists()) //noinspection ResultOfMethodCallIgnored
                cacheDir.mkdirs();
            File cached = new File(cacheDir, clean.toLowerCase().replaceAll("[^a-z0-9_]", "_") + ".png");
            if (cached.isFile() && System.currentTimeMillis() - cached.lastModified() < 24L * 3600L * 1000L) {
                bmp = BitmapFactory.decodeFile(cached.getAbsolutePath());
            }
            if (bmp == null) {
                HttpURLConnection conn = null;
                try {
                    String url = "https://mc-heads.net/skin/" + URLEncoder.encode(clean, "UTF-8");
                    conn = (HttpURLConnection) new URL(url).openConnection();
                    conn.setConnectTimeout(6000);
                    conn.setReadTimeout(8000);
                    conn.setRequestProperty("User-Agent", "AERIX-Launcher");
                    if (conn.getResponseCode() == 200) {
                        try (InputStream is = conn.getInputStream()) {
                            bmp = BitmapFactory.decodeStream(is);
                        }
                        if (bmp != null) {
                            try (FileOutputStream fos = new FileOutputStream(cached)) {
                                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
                            }
                        }
                    }
                } catch (Exception ignored) {
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }
            if (bmp != null) {
                Bitmap normalized = normalizeSkinBitmap(bmp);
                mRenderer.queueSkinBitmap(normalized);
            }
        });
    }

    /** Load a local skin PNG file directly onto the 3D character. */
    public void loadSkinFromFile(String path) {
        if (path == null || path.isEmpty()) return;
        mLoadedUsername = "";
        mExec.execute(() -> {
            Bitmap bmp = BitmapFactory.decodeFile(path);
            if (bmp != null) {
                mRenderer.queueSkinBitmap(normalizeSkinBitmap(bmp));
            }
        });
    }

    /** Force-reload skin for a username even if it was previously loaded. */
    public void forceLoadSkinForUsername(String username) {
        mLoadedUsername = "";
        loadSkinForUsername(username);
    }

    /** Apply an already-decoded skin bitmap immediately. */
    public void setSkinBitmap(Bitmap bmp) {
        if (bmp != null) {
            mRenderer.queueSkinBitmap(normalizeSkinBitmap(bmp));
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        mGestureDetector.onTouchEvent(event);
        float x = event.getX();
        float y = event.getY();
        long now = System.currentTimeMillis();

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                mPrevX = x;
                mPrevY = y;
                mLastTouchTime = now;
                mVelYaw = 0f;
                mVelPitch = 0f;
                mRenderer.setDragging(true);
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            case MotionEvent.ACTION_MOVE: {
                float dx = x - mPrevX;
                float dy = y - mPrevY;
                float dt = Math.max(1f, now - mLastTouchTime) / 16.67f;
                float scale = 0.42f;
                mRenderer.addRotation(dx * scale, dy * scale * 0.65f);
                mVelYaw = (dx * scale) / dt;
                mVelPitch = (dy * scale * 0.65f) / dt;
                mPrevX = x;
                mPrevY = y;
                mLastTouchTime = now;
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                mRenderer.setDragging(false);
                mRenderer.setVelocity(mVelYaw, mVelPitch);
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        mExec.shutdownNow();
    }

    /** Ensures 64x64 RGBA skin bitmap (upgrades legacy 64x32 skins cleanly). */
    private static Bitmap normalizeSkinBitmap(Bitmap src) {
        Bitmap out = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint();
        p.setFilterBitmap(false);
        p.setAntiAlias(false);
        if (src.getWidth() == 64 && src.getHeight() == 64) {
            c.drawBitmap(src, 0, 0, p);
            return out;
        }
        c.drawBitmap(src, 0, 0, p);
        if (src.getWidth() == 64 && src.getHeight() == 32) {
            // Mirror legacy leg -> left leg & legacy arm -> left arm
            c.drawBitmap(src, new android.graphics.Rect(0, 16, 16, 32), new android.graphics.Rect(16, 48, 32, 64), p);
            c.drawBitmap(src, new android.graphics.Rect(40, 16, 56, 32), new android.graphics.Rect(32, 48, 48, 64), p);
        }
        return out;
    }

    /** Crisp procedural 64x64 dark AERIX ninja/knight skin matching the launcher aesthetic. */
    private static Bitmap createDefaultAerixSkin() {
        Bitmap bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint();
        p.setAntiAlias(false);

        int obsidian = 0xFF1F2024;
        int darkSteel = 0xFF2B2D33;
        int slate = 0xFF393C44;
        int cream = 0xFFEDE8DF;
        int skin = 0xFFE6C8AE;
        int strap = 0xFF5A4030;
        int eyes = 0xFF17171A;
        int accent = 0xFF474A54;

        // Fill base body boxes
        fillBox(c, p, 0, 0, 8, 8, 8, obsidian);       // Head
        fillBox(c, p, 16, 16, 8, 12, 4, obsidian);    // Torso
        fillBox(c, p, 40, 16, 4, 12, 4, darkSteel);   // Right arm
        fillBox(c, p, 32, 48, 4, 12, 4, darkSteel);   // Left arm
        fillBox(c, p, 0, 16, 4, 12, 4, obsidian);     // Right leg
        fillBox(c, p, 16, 48, 4, 12, 4, obsidian);    // Left leg

        // Texture pixel variation (armor plates)
        for (int i = 0; i < 64; i += 2) {
            p.setColor((i % 4 == 0) ? slate : darkSteel);
            c.drawPoint(8 + (i % 8), 8 + ((i * 3) % 8), p);
            c.drawPoint(20 + (i % 8), 20 + ((i * 3) % 12), p);
            c.drawPoint(44 + (i % 4), 20 + ((i * 5) % 12), p);
            c.drawPoint(36 + (i % 4), 52 + ((i * 5) % 12), p);
        }

        // Face opening & eyes on Head front (8..16, 8..16)
        p.setColor(skin);
        c.drawRect(9, 11, 15, 13, p);
        p.setColor(eyes);
        c.drawRect(9, 11, 11, 13, p);
        c.drawRect(13, 11, 15, 13, p);
        p.setColor(cream);
        c.drawPoint(10, 11, p);
        c.drawPoint(14, 11, p);

        // Hood / mask rim on Hat outer layer (32..64, 0..16)
        p.setColor(0xFF16171A);
        c.drawRect(40, 8, 48, 10, p);
        c.drawRect(40, 13, 48, 16, p);
        c.drawRect(32, 8, 40, 16, p);
        c.drawRect(48, 8, 56, 16, p);
        c.drawRect(56, 8, 64, 16, p);
        c.drawRect(40, 0, 48, 8, p);
        p.setColor(accent);
        c.drawRect(40, 13, 48, 14, p);

        // Chest diagonal strap + AERIX buckle on Torso front (20..28, 20..32)
        p.setColor(strap);
        for (int t = 0; t < 8; t++) {
            c.drawPoint(20 + t, 20 + t, p);
            if (t + 1 < 8) c.drawPoint(21 + t, 20 + t, p);
        }
        p.setColor(cream);
        c.drawRect(23, 23, 25, 25, p);
        p.setColor(slate);
        c.drawRect(20, 29, 28, 30, p);
        p.setColor(cream);
        c.drawRect(23, 29, 25, 30, p);

        // Shoulder pads & gloves on arms
        p.setColor(slate);
        c.drawRect(44, 20, 48, 22, p);
        c.drawRect(36, 52, 40, 54, p);
        p.setColor(accent);
        c.drawRect(44, 29, 48, 32, p);
        c.drawRect(36, 61, 40, 64, p);

        // Boots on legs
        p.setColor(0xFF141417);
        c.drawRect(4, 29, 8, 32, p);
        c.drawRect(20, 61, 24, 64, p);
        p.setColor(slate);
        c.drawRect(4, 28, 8, 29, p);
        c.drawRect(20, 60, 24, 61, p);

        return bmp;
    }

    private static void fillBox(Canvas c, Paint p, int u, int v, int w, int h, int d, int color) {
        p.setColor(color);
        c.drawRect(u + d, v, u + d + w * 2, v + d, p); // top + bottom
        c.drawRect(u, v + d, u + (w + d) * 2, v + d + h, p); // all 4 sides
    }

    private static final class SkinRenderer implements GLSurfaceView.Renderer {
        private static final String VERT_SHADER =
                "uniform mat4 uMvp;" +
                "uniform mat4 uModel;" +
                "attribute vec3 aPos;" +
                "attribute vec2 aUv;" +
                "attribute vec3 aNormal;" +
                "varying vec2 vUv;" +
                "varying vec3 vNormal;" +
                "void main() {" +
                "  vUv = aUv;" +
                "  vNormal = mat3(uModel) * aNormal;" +
                "  gl_Position = uMvp * vec4(aPos, 1.0);" +
                "}";

        private static final String FRAG_SHADER =
                "precision mediump float;" +
                "uniform sampler2D uTex;" +
                "varying vec2 vUv;" +
                "varying vec3 vNormal;" +
                "void main() {" +
                "  vec4 col = texture2D(uTex, vUv);" +
                "  if (col.a < 0.1) discard;" +
                "  vec3 n = normalize(vNormal);" +
                "  vec3 keyLight = normalize(vec3(0.35, 0.75, 0.65));" +
                "  vec3 rimLight = normalize(vec3(-0.6, 0.3, -0.7));" +
                "  float diff = max(dot(n, keyLight), 0.0);" +
                "  float rim = max(dot(n, rimLight), 0.0) * 0.25;" +
                "  float shade = 0.56 + diff * 0.48 + rim;" +
                "  gl_FragColor = vec4(col.rgb * shade, col.a);" +
                "}";

        private int mProgram;
        private int mTexId;
        private int mPosLoc, mUvLoc, mNormLoc, mMvpLoc, mModelLoc, mTexLoc;

        private FloatBuffer mPosBuf, mUvBuf, mNormBuf;
        private int mVertexCount;

        private volatile Bitmap mPendingSkin;
        private volatile float mYaw = -18f;
        private volatile float mPitch = 6f;
        private volatile float mVelYaw = 0f;
        private volatile float mVelPitch = 0f;
        private volatile boolean mDragging = false;
        private volatile boolean mResetting = false;

        private final float[] mProj = new float[16];
        private final float[] mView = new float[16];
        private final float[] mModel = new float[16];
        private final float[] mTmp = new float[16];
        private final float[] mMvp = new float[16];
        private long mStartTime = System.currentTimeMillis();

        SkinRenderer(Bitmap initialSkin) {
            mPendingSkin = initialSkin;
        }

        void queueSkinBitmap(Bitmap bmp) {
            mPendingSkin = bmp;
        }

        void addRotation(float dyaw, float dpitch) {
            mResetting = false;
            mYaw += dyaw;
            mPitch = Math.max(-40f, Math.min(40f, mPitch + dpitch));
        }

        void setDragging(boolean d) {
            mDragging = d;
        }

        void setVelocity(float vy, float vp) {
            mVelYaw = Math.max(-10f, Math.min(10f, vy));
            mVelPitch = Math.max(-4f, Math.min(4f, vp));
        }

        void resetView() {
            mResetting = true;
            mVelYaw = 0f;
            mVelPitch = 0f;
        }

        @Override
        public void onSurfaceCreated(GL10 gl, EGLConfig config) {
            GLES20.glClearColor(0f, 0f, 0f, 0f);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            GLES20.glEnable(GLES20.GL_BLEND);
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);

            int vs = compile(GLES20.GL_VERTEX_SHADER, VERT_SHADER);
            int fs = compile(GLES20.GL_FRAGMENT_SHADER, FRAG_SHADER);
            mProgram = GLES20.glCreateProgram();
            GLES20.glAttachShader(mProgram, vs);
            GLES20.glAttachShader(mProgram, fs);
            GLES20.glLinkProgram(mProgram);

            mPosLoc = GLES20.glGetAttribLocation(mProgram, "aPos");
            mUvLoc = GLES20.glGetAttribLocation(mProgram, "aUv");
            mNormLoc = GLES20.glGetAttribLocation(mProgram, "aNormal");
            mMvpLoc = GLES20.glGetUniformLocation(mProgram, "uMvp");
            mModelLoc = GLES20.glGetUniformLocation(mProgram, "uModel");
            mTexLoc = GLES20.glGetUniformLocation(mProgram, "uTex");

            int[] tex = new int[1];
            GLES20.glGenTextures(1, tex, 0);
            mTexId = tex[0];
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mTexId);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);

            buildPlayerMesh();
        }

        @Override
        public void onSurfaceChanged(GL10 gl, int width, int height) {
            GLES20.glViewport(0, 0, width, height);
            float ratio = height == 0 ? 1f : (float) width / (float) height;
            Matrix.perspectiveM(mProj, 0, 32f, ratio, 0.5f, 100f);
            Matrix.setLookAtM(mView, 0, 0f, 1.0f, 52f, 0f, -1.0f, 0f, 0f, 1f, 0f);
        }

        @Override
        public void onDrawFrame(GL10 gl) {
            Bitmap pending = mPendingSkin;
            if (pending != null) {
                mPendingSkin = null;
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mTexId);
                GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, pending, 0);
            }

            if (mResetting) {
                float targetYaw = -18f;
                float targetPitch = 6f;
                mYaw += (targetYaw - mYaw) * 0.14f;
                mPitch += (targetPitch - mPitch) * 0.14f;
                if (Math.abs(mYaw - targetYaw) < 0.2f && Math.abs(mPitch - targetPitch) < 0.2f) {
                    mYaw = targetYaw;
                    mPitch = targetPitch;
                    mResetting = false;
                }
            } else if (!mDragging) {
                if (Math.abs(mVelYaw) > 0.02f || Math.abs(mVelPitch) > 0.02f) {
                    mYaw += mVelYaw;
                    mPitch = Math.max(-40f, Math.min(40f, mPitch + mVelPitch));
                    mVelYaw *= 0.92f;
                    mVelPitch *= 0.90f;
                } else {
                    mYaw += 0.18f; // subtle smooth showcase rotation
                }
            }

            float t = (System.currentTimeMillis() - mStartTime) / 1000f;
            float bob = (float) Math.sin(t * 2.0f) * 0.45f;

            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
            GLES20.glUseProgram(mProgram);

            Matrix.setIdentityM(mModel, 0);
            Matrix.translateM(mModel, 0, 0f, -1.0f + bob, 0f);
            Matrix.rotateM(mModel, 0, mPitch, 1f, 0f, 0f);
            Matrix.rotateM(mModel, 0, mYaw, 0f, 1f, 0f);

            Matrix.multiplyMM(mTmp, 0, mView, 0, mModel, 0);
            Matrix.multiplyMM(mMvp, 0, mProj, 0, mTmp, 0);

            GLES20.glUniformMatrix4fv(mMvpLoc, 1, false, mMvp, 0);
            GLES20.glUniformMatrix4fv(mModelLoc, 1, false, mModel, 0);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mTexId);
            GLES20.glUniform1i(mTexLoc, 0);

            GLES20.glEnableVertexAttribArray(mPosLoc);
            GLES20.glVertexAttribPointer(mPosLoc, 3, GLES20.GL_FLOAT, false, 0, mPosBuf);
            GLES20.glEnableVertexAttribArray(mUvLoc);
            GLES20.glVertexAttribPointer(mUvLoc, 2, GLES20.GL_FLOAT, false, 0, mUvBuf);
            GLES20.glEnableVertexAttribArray(mNormLoc);
            GLES20.glVertexAttribPointer(mNormLoc, 3, GLES20.GL_FLOAT, false, 0, mNormBuf);

            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mVertexCount);

            GLES20.glDisableVertexAttribArray(mPosLoc);
            GLES20.glDisableVertexAttribArray(mUvLoc);
            GLES20.glDisableVertexAttribArray(mNormLoc);
        }

        private void buildPlayerMesh() {
            List<Float> pos = new ArrayList<>();
            List<Float> uv = new ArrayList<>();
            List<Float> norm = new ArrayList<>();

            // Standard Minecraft proportions centered vertically around y=0
            // Base body
            addBox(pos, uv, norm, 0f, 12f, 0f, 8f, 8f, 8f, 0, 0, 0f);      // Head
            addBox(pos, uv, norm, 0f, 2f, 0f, 8f, 12f, 4f, 16, 16, 0f);    // Torso
            addBox(pos, uv, norm, -6f, 2f, 0f, 4f, 12f, 4f, 40, 16, 0f);   // Right Arm
            addBox(pos, uv, norm, 6f, 2f, 0f, 4f, 12f, 4f, 32, 48, 0f);    // Left Arm
            addBox(pos, uv, norm, -2f, -10f, 0f, 4f, 12f, 4f, 0, 16, 0f);  // Right Leg
            addBox(pos, uv, norm, 2f, -10f, 0f, 4f, 12f, 4f, 16, 48, 0f);  // Left Leg

            // Outer skin layers (hat, jacket, sleeves, pants) slightly inflated
            addBox(pos, uv, norm, 0f, 12f, 0f, 8f, 8f, 8f, 32, 0, 0.55f);    // Hat
            addBox(pos, uv, norm, 0f, 2f, 0f, 8f, 12f, 4f, 16, 32, 0.30f);   // Jacket
            addBox(pos, uv, norm, -6f, 2f, 0f, 4f, 12f, 4f, 40, 32, 0.28f);  // Right Sleeve
            addBox(pos, uv, norm, 6f, 2f, 0f, 4f, 12f, 4f, 48, 48, 0.28f);   // Left Sleeve
            addBox(pos, uv, norm, -2f, -10f, 0f, 4f, 12f, 4f, 0, 32, 0.28f); // Right Pant
            addBox(pos, uv, norm, 2f, -10f, 0f, 4f, 12f, 4f, 0, 48, 0.28f);  // Left Pant

            mVertexCount = pos.size() / 3;
            mPosBuf = toBuffer(pos);
            mUvBuf = toBuffer(uv);
            mNormBuf = toBuffer(norm);
        }

        private static void addBox(List<Float> pos, List<Float> uv, List<Float> norm,
                                   float cx, float cy, float cz,
                                   float w, float h, float d,
                                   int texU, int texV, float inflate) {
            float hw = w * 0.5f + inflate;
            float hh = h * 0.5f + inflate;
            float hd = d * 0.5f + inflate;
            float S = 64f;

            float x0 = cx - hw, x1 = cx + hw;
            float y0 = cy - hh, y1 = cy + hh;
            float z0 = cz - hd, z1 = cz + hd;

            // Front (+Z)
            addQuad(pos, uv, norm,
                    x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1,
                    (texU + d) / S, (texV + d) / S, (texU + d + w) / S, (texV + d + h) / S,
                    0, 0, 1);
            // Back (-Z)
            addQuad(pos, uv, norm,
                    x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0,
                    (texU + d + w + d) / S, (texV + d) / S, (texU + d + w + d + w) / S, (texV + d + h) / S,
                    0, 0, -1);
            // Left (-X)
            addQuad(pos, uv, norm,
                    x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0,
                    texU / S, (texV + d) / S, (texU + d) / S, (texV + d + h) / S,
                    -1, 0, 0);
            // Right (+X)
            addQuad(pos, uv, norm,
                    x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1,
                    (texU + d + w) / S, (texV + d) / S, (texU + d + w + d) / S, (texV + d + h) / S,
                    1, 0, 0);
            // Top (+Y)
            addQuad(pos, uv, norm,
                    x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0,
                    (texU + d) / S, texV / S, (texU + d + w) / S, (texV + d) / S,
                    0, 1, 0);
            // Bottom (-Y)
            addQuad(pos, uv, norm,
                    x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1,
                    (texU + d + w) / S, texV / S, (texU + d + w + w) / S, (texV + d) / S,
                    0, -1, 0);
        }

        private static void addQuad(List<Float> pos, List<Float> uv, List<Float> norm,
                                    float x0, float y0, float z0,
                                    float x1, float y1, float z1,
                                    float x2, float y2, float z2,
                                    float x3, float y3, float z3,
                                    float u0, float v0, float u1, float v1,
                                    float nx, float ny, float nz) {
            // Note: Android Bitmap top is v0 (y=0), so top vertices (v2,v3) get v0 and bottom (v0,v1) get v1
            float[] px = {x0, x1, x2, x0, x2, x3};
            float[] py = {y0, y1, y2, y0, y2, y3};
            float[] pz = {z0, z1, z2, z0, z2, z3};
            float[] tu = {u0, u1, u1, u0, u1, u0};
            float[] tv = {v1, v1, v0, v1, v0, v0};
            for (int i = 0; i < 6; i++) {
                pos.add(px[i]); pos.add(py[i]); pos.add(pz[i]);
                uv.add(tu[i]); uv.add(tv[i]);
                norm.add(nx); norm.add(ny); norm.add(nz);
            }
        }

        private static FloatBuffer toBuffer(List<Float> list) {
            ByteBuffer bb = ByteBuffer.allocateDirect(list.size() * 4);
            bb.order(ByteOrder.nativeOrder());
            FloatBuffer fb = bb.asFloatBuffer();
            for (float f : list) fb.put(f);
            fb.position(0);
            return fb;
        }

        private static int compile(int type, String src) {
            int s = GLES20.glCreateShader(type);
            GLES20.glShaderSource(s, src);
            GLES20.glCompileShader(s);
            return s;
        }
    }
}
