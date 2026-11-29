package dev.local.reelblock;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import java.util.Random;

// One burst of paper when a milestone is passed. It draws nothing until burst() is called, and nothing at
// all when the user turned on "Remove animations". The pieces use brand colours, so it never looks foreign.
// The random seed is fixed, so every burst falls the same way and a screenshot of it is the same every time.
public class Confetti extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF piece = new RectF();
    private final int[] colors;
    private final int count;
    private final float size;
    private float t = -1; // -1: nothing to draw
    private float[] x, delay, spin, drift;

    public Confetti(Context c, AttributeSet a) {
        super(c, a);
        colors = new int[]{c.getColor(R.color.primary), c.getColor(R.color.warning),
            c.getColor(R.color.success), c.getColor(R.color.on_primary_container)};
        count = getResources().getInteger(R.integer.confetti_pieces);
        size = getResources().getDimension(R.dimen.confetti_piece);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setVisibility(INVISIBLE);
    }

    void burst() {
        if (!Ui.animate()) return;
        Random r = new Random(7);
        x = new float[count];
        delay = new float[count];
        spin = new float[count];
        drift = new float[count];
        for (int i = 0; i < count; i++) {
            x[i] = r.nextFloat();
            delay[i] = r.nextFloat() * 0.35f;
            spin[i] = (r.nextFloat() - 0.5f) * 1440;
            drift[i] = (r.nextFloat() - 0.5f) * 0.18f;
        }
        setVisibility(VISIBLE);
        ValueAnimator va = ValueAnimator.ofFloat(0, 1);
        va.setDuration(Ui.ms(getContext(), R.integer.confetti_duration));
        va.addUpdateListener(a -> {
            t = (float) a.getAnimatedValue();
            if (t >= 1) {
                t = -1;
                setVisibility(INVISIBLE);
            }
            invalidate();
        });
        va.start();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (t < 0 || x == null) return;
        float w = getWidth(), h = getHeight();
        for (int i = 0; i < count; i++) {
            // Each piece starts a little later, falls the full height and fades out at the end.
            float p = (t - delay[i]) / (1 - delay[i]);
            if (p <= 0) continue;
            paint.setColor(colors[i % colors.length]);
            paint.setAlpha(p > 0.7f ? (int) (255 * (1 - p) / 0.3f) : 255);
            float cx = w * (x[i] + drift[i] * p), cy = h * p * p; // p*p: gravity, not a constant speed
            c.save();
            c.rotate(spin[i] * p, cx, cy);
            piece.set(cx - size / 2, cy - size, cx + size / 2, cy + size);
            c.drawRoundRect(piece, size / 3, size / 3, paint);
            c.restore();
        }
    }
}
