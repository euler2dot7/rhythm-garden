package org.rhythmgarden.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.View;
import org.rhythmgarden.ui.draw.Palette;
import org.rhythmgarden.ui.draw.Ui;

/** A gold star and the number of stars collected. */
public final class StarCounter extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path star = new Path();
    private int stars;

    public StarCounter(Context context) {
        super(context);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
    }

    public void setStars(int stars) {
        this.stars = stars;
        setContentDescription(String.valueOf(stars));
        invalidate();
    }

    /** A five-pointed star centred on (cx, cy). */
    public static void starPath(Path path, float cx, float cy, float radius) {
        path.reset();
        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2 + i * Math.PI / 5;
            float r = i % 2 == 0 ? radius : radius * 0.45f;
            float x = cx + (float) Math.cos(angle) * r, y = cy + (float) Math.sin(angle) * r;
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(Ui.dp(getContext(), 92), Ui.dp(getContext(), 40));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float h = getHeight(), radius = h * 0.42f;
        starPath(star, radius + 2, h / 2, radius);
        paint.setColor(Palette.GOLD);
        canvas.drawPath(star, paint);
        paint.setColor(Palette.CREAM);
        paint.setTextSize(h * 0.62f);
        canvas.drawText(String.valueOf(stars), radius * 2 + h * 0.25f,
                h / 2 - (paint.ascent() + paint.descent()) / 2, paint);
    }
}
