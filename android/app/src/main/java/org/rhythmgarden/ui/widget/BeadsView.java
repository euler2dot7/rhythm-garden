package org.rhythmgarden.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import org.rhythmgarden.ui.draw.Palette;
import org.rhythmgarden.ui.draw.Ui;

/** A string of wooden beads that count beats: lit beads turn gold and lift. */
public final class BeadsView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int bead, gap;
    private int count;
    private int litFrom, litTo; // beads in [litFrom, litTo) are lit

    public BeadsView(Context context, int count) {
        super(context);
        this.count = count;
        bead = Ui.dp(context, 22);
        gap = Ui.dp(context, 12);
    }

    public void setCount(int count) {
        this.count = count;
        litFrom = litTo = 0;
        requestLayout();
        invalidate();
    }

    /** Lights exactly one bead; -1 lights none. */
    public void showOnly(int index) {
        litFrom = Math.max(index, 0);
        litTo = index < 0 ? 0 : index + 1;
        invalidate();
    }

    /** Lights the first {@code howMany} beads. */
    public void showFirst(int howMany) {
        litFrom = 0;
        litTo = howMany;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(count * bead + Math.max(count - 1, 0) * gap + bead, bead + bead / 2);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float radius = bead / 2f;
        float x = radius + bead / 2f;
        float baseline = getHeight() - radius - 1;
        for (int i = 0; i < count; i++) {
            boolean lit = i >= litFrom && i < litTo;
            float y = lit ? baseline - bead * 0.3f : baseline;
            float r = lit ? radius * 1.15f : radius;
            paint.setColor(0x40000000);
            canvas.drawCircle(x, baseline + radius * 0.18f, radius * 0.95f, paint);
            paint.setColor(lit ? Palette.GOLD : 0xFFC9995A);
            canvas.drawCircle(x, y, r, paint);
            paint.setColor(lit ? 0xFFFFF1B8 : 0xFFF2DDB4);
            canvas.drawCircle(x - r * 0.28f, y - r * 0.3f, r * 0.42f, paint);
            x += bead + gap;
        }
    }
}
