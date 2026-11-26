package org.rhythmgarden.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import org.rhythmgarden.ui.draw.Palette;
import org.rhythmgarden.ui.draw.Ui;

/** A thin bar showing how loud the microphone hears the room right now. */
public final class MeterView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float level;

    public MeterView(Context context) {
        super(context);
    }

    /** @param level 0..1 */
    public void setLevel(float level) {
        this.level = Math.max(0, Math.min(1, level));
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(Ui.dp(getContext(), 220), Ui.dp(getContext(), 10));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float h = getHeight(), radius = h / 2;
        paint.setColor(Palette.MAT_DEEP);
        canvas.drawRoundRect(0, 0, getWidth(), h, radius, radius, paint);
        if (level <= 0) return;
        paint.setColor(Palette.GOLD);
        canvas.drawRoundRect(0, 0, Math.max(h, getWidth() * level), h, radius, radius, paint);
    }
}
