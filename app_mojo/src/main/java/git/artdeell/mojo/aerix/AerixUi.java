package git.artdeell.mojo.aerix;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.widget.SwitchCompat;

import git.artdeell.mojo.R;

/**
 * Shared dark charcoal + warm cream UI builders matching the AERIX mockups across all feature tabs.
 */
public final class AerixUi {
    public static final int BG_DARK = 0xFF0D0D0F;
    public static final int CARD_BG = 0xFF16161A;
    public static final int CARD_ALT = 0xFF111114;
    public static final int BORDER = 0xFF2A2A2F;
    public static final int BORDER_STRONG = 0xFF42403C;
    public static final int CREAM = 0xFFEDE8DF;
    public static final int INK = 0xFF101012;
    public static final int TEXT = 0xFFF1EDE6;
    public static final int MUTED = 0xFF9C978E;
    public static final int SUBTLE = 0xFF6B6862;
    public static final int DANGER = 0xFFD9746D;
    public static final int OK = 0xFF6FD08C;

    private AerixUi() {}

    public static int bgForTheme(Context c) {
        return AerixStore.hasCustomBackground(c) ? 0x3808080A : BG_DARK;
    }

    public static int cardForTheme(Context c) {
        return AerixStore.hasCustomBackground(c) ? 0x99121216 : CARD_BG;
    }

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable roundRect(int fill, int stroke, float radiusPx, int strokePx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(radiusPx);
        if (strokePx > 0) gd.setStroke(strokePx, stroke);
        return gd;
    }

    public static LinearLayout card(Context c, int padDp) {
        LinearLayout ll = new LinearLayout(c);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setBackground(roundRect(CARD_BG, BORDER, dp(c, 12), Math.max(1, dp(c, 1))));
        int p = dp(c, padDp);
        ll.setPadding(p, p, p, p);
        return ll;
    }

    public static TextView label(Context c, String text) {
        TextView tv = new TextView(c);
        tv.setText(text);
        tv.setTextColor(MUTED);
        tv.setTextSize(10.5f);
        tv.setAllCaps(true);
        tv.setLetterSpacing(0.14f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return tv;
    }

    public static TextView title(Context c, String text, float sp) {
        TextView tv = new TextView(c);
        tv.setText(text);
        tv.setTextColor(TEXT);
        tv.setTextSize(sp);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return tv;
    }

    public static TextView body(Context c, String text, float sp, int color) {
        TextView tv = new TextView(c);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(sp);
        return tv;
    }

    public static Button primaryButton(Context c, String text) {
        Button b = new Button(c);
        b.setText(text);
        b.setAllCaps(true);
        b.setTextSize(11.5f);
        b.setTextColor(INK);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setLetterSpacing(0.08f);
        b.setBackground(roundRect(CREAM, CREAM, dp(c, 9), 0));
        b.setMinHeight(dp(c, 36));
        b.setMinimumHeight(dp(c, 36));
        b.setPadding(dp(c, 14), 0, dp(c, 14), 0);
        return b;
    }

    public static Button outlineButton(Context c, String text) {
        Button b = new Button(c);
        b.setText(text);
        b.setAllCaps(true);
        b.setTextSize(11f);
        b.setTextColor(TEXT);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setLetterSpacing(0.08f);
        b.setBackground(roundRect(CARD_ALT, BORDER_STRONG, dp(c, 9), Math.max(1, dp(c, 1))));
        b.setMinHeight(dp(c, 36));
        b.setMinimumHeight(dp(c, 36));
        b.setPadding(dp(c, 12), 0, dp(c, 12), 0);
        return b;
    }

    public static ImageButton iconButton(Context c, int resId) {
        ImageButton b = new ImageButton(c);
        b.setImageResource(resId);
        b.setBackground(roundRect(CARD_ALT, BORDER, dp(c, 9), Math.max(1, dp(c, 1))));
        b.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int p = dp(c, 8);
        b.setPadding(p, p, p, p);
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(c, 36), dp(c, 36)));
        return b;
    }

    public static EditText input(Context c, String hint) {
        EditText et = new EditText(c);
        et.setHint(hint);
        et.setTextColor(TEXT);
        et.setHintTextColor(SUBTLE);
        et.setTextSize(13f);
        et.setBackground(roundRect(CARD_ALT, BORDER, dp(c, 9), Math.max(1, dp(c, 1))));
        et.setPadding(dp(c, 12), dp(c, 8), dp(c, 12), dp(c, 8));
        et.setSingleLine(true);
        return et;
    }

    public static TextView badge(Context c, String text, int fg, int bg) {
        TextView tv = new TextView(c);
        tv.setText(text);
        tv.setTextColor(fg);
        tv.setTextSize(10f);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setBackground(roundRect(bg, BORDER, dp(c, 6), Math.max(1, dp(c, 1))));
        tv.setPadding(dp(c, 8), dp(c, 3), dp(c, 8), dp(c, 3));
        return tv;
    }

    public static LinearLayout header(Context c, String titleText, View.OnClickListener backClick) {
        LinearLayout h = new LinearLayout(c);
        h.setOrientation(LinearLayout.HORIZONTAL);
        h.setGravity(Gravity.CENTER_VERTICAL);
        h.setPadding(0, 0, 0, dp(c, 10));
        if (backClick != null) {
            ImageButton back = iconButton(c, R.drawable.ic_aerix_back);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(c, 34), dp(c, 34));
            blp.setMarginEnd(dp(c, 10));
            back.setOnClickListener(backClick);
            h.addView(back, blp);
        }
        TextView t = title(c, titleText, 15.5f);
        t.setLetterSpacing(0.16f);
        t.setAllCaps(true);
        h.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return h;
    }

    public static SwitchCompat switchRow(Context c, LinearLayout parent, String text, boolean checked,
                                         CompoundButton.OnCheckedChangeListener listener) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(c, 5), 0, dp(c, 5));
        TextView tv = body(c, text, 12.5f, TEXT);
        row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        SwitchCompat sw = new SwitchCompat(c);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener(listener);
        row.addView(sw);
        parent.addView(row);
        return sw;
    }

    public interface IntConsumer { void accept(int val); }

    public static void sliderRow(Context c, LinearLayout parent, String text, int min, int max, int value,
                                 String suffix, IntConsumer onChange) {
        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setPadding(0, dp(c, 6), 0, 0);
        TextView lbl = label(c, text);
        top.addView(lbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView valTv = body(c, value + suffix, 12f, CREAM);
        top.addView(valTv);
        parent.addView(top);

        SeekBar sb = new SeekBar(c);
        sb.setMax(Math.max(1, max - min));
        sb.setProgress(Math.max(0, Math.min(max - min, value - min)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int v = min + progress;
                valTv.setText(v + suffix);
                if (onChange != null) onChange.accept(v);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        parent.addView(sb, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    public static View.OnClickListener stylePill(Context c, Button b, boolean active) {
        b.setBackground(roundRect(active ? CREAM : CARD_ALT, active ? CREAM : BORDER, dp(c, 8), Math.max(1, dp(c, 1))));
        b.setTextColor(active ? INK : MUTED);
        return null;
    }

    public static LinearLayout spaceH(Context c, int dpVal) {
        LinearLayout v = new LinearLayout(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(c, dpVal), 1));
        return v;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(Color.parseColor("#232328"));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 1)));
        lp.setMargins(0, dp(c, 6), 0, dp(c, 6));
        v.setLayoutParams(lp);
        return v;
    }
}
