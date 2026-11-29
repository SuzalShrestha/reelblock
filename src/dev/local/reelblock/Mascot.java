package dev.local.reelblock;

import android.animation.ValueAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;

// Pip, the mascot: the launcher face with a head around it (res/drawable/mascot_*.xml). It breathes with a
// slow up-and-down and, when it is awake, it blinks. That is the whole animation: two cheap loops, no frames.
// Both stop when the view leaves the screen, and neither starts when the user turned on "Remove animations".
public class Mascot extends ImageView {
    private int face, blink; // drawable ids: open eyes, shut eyes (0 = this face never blinks)
    private ValueAnimator bob;
    private final Runnable shut = () -> {
        setImageResource(blink);
        postDelayed(this.open, Ui.ms(getContext(), R.integer.mascot_blink_shut));
    };
    private final Runnable open = () -> {
        setImageResource(face);
        scheduleBlink();
    };

    public Mascot(Context c, AttributeSet a) {
        super(c, a);
    }

    // The face for the current state. `blinking` is 0 for a face with no open eyes (asleep, startled).
    void setFace(int newFace, int blinking) {
        if (face == newFace && blink == blinking) return;
        stopBlink();
        face = newFace;
        blink = blinking;
        setImageResource(face);
        if (isAttachedToWindow()) scheduleBlink();
    }

    private void scheduleBlink() {
        if (blink == 0 || !Ui.animate()) return;
        postDelayed(shut, Ui.ms(getContext(), R.integer.mascot_blink_period));
    }

    private void stopBlink() {
        removeCallbacks(shut);
        removeCallbacks(open);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!Ui.animate()) return;
        scheduleBlink();
        bob = ValueAnimator.ofFloat(0, -getResources().getDimension(R.dimen.mascot_bob));
        bob.setDuration(Ui.ms(getContext(), R.integer.mascot_bob_period));
        bob.setRepeatMode(ValueAnimator.REVERSE);
        bob.setRepeatCount(ValueAnimator.INFINITE);
        bob.setInterpolator(new AccelerateDecelerateInterpolator());
        bob.addUpdateListener(a -> setTranslationY((float) a.getAnimatedValue()));
        bob.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopBlink();
        if (bob != null) {
            bob.cancel();
            bob = null;
        }
        setTranslationY(0);
        super.onDetachedFromWindow();
    }
}
