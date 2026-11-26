package org.rhythmgarden.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;
import java.util.Random;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.ui.draw.Palette;
import org.rhythmgarden.ui.draw.Ui;

/** A short shower of painted stars and beads over the whole screen. */
public final class ConfettiView extends View {
    private static final int PIECES = 18;
    private static final long MILLIS = 1500;

    private final Random random = new Random();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path star = new Path();
    private final float[] x = new float[PIECES], delay = new float[PIECES], spin = new float[PIECES];
    private final int[] color = new int[PIECES];
    private final boolean[] isStar = new boolean[PIECES];
    private long start = -1;

    public ConfettiView(Context context) {
        super(context);
    }

    public void burst() {
        for (int i = 0; i < PIECES; i++) {
            x[i] = random.nextFloat();
            delay[i] = random.nextFloat() * 0.25f;
            spin[i] = 200 + random.nextFloat() * 400;
            int pick = random.nextInt(Beat.values().length + 1);
            color[i] = pick == Beat.values().length ? Palette.GOLD : Palette.of(Beat.values()[pick]);
            isStar[i] = random.nextFloat() < 0.6f;
        }
        start = SystemClock.uptimeMillis();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (start < 0) return;
        float t = (SystemClock.uptimeMillis() - start) / (float) MILLIS;
        if (t >= 1) {
            start = -1;
            return;
        }
        float size = Ui.dp(getContext(), 16);
        for (int i = 0; i < PIECES; i++) {
            float progress = (t - delay[i]) / (1 - delay[i]);
            if (progress <= 0) continue;
            float cx = x[i] * getWidth();
            float cy = -size + progress * (getHeight() + 2 * size);
            paint.setColor(color[i]);
            canvas.save();
            canvas.rotate(progress * spin[i], cx, cy);
            if (isStar[i]) {
                StarCounter.starPath(star, cx, cy, size);
                canvas.drawPath(star, paint);
            } else {
                canvas.drawCircle(cx, cy, size * 0.6f, paint);
            }
            canvas.restore();
        }
        postInvalidateOnAnimation();
    }
}
