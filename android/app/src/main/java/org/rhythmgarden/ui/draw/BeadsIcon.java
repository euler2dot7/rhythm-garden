package org.rhythmgarden.ui.draw;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** A row of coloured beads, used as the picture on level buttons. */
public final class BeadsIcon extends Drawable {
    private static final int BEAD = 10;
    /** Taller than a bead, so beads stay the same size however many there are. */
    private static final int HEIGHT = 18;
    private static final int GAP = 4;

    private final int[] colors;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public BeadsIcon(int... colors) {
        this.colors = colors;
    }

    /** {@code count} beads of the same colour. */
    public static BeadsIcon plain(int count, int color) {
        int[] colors = new int[count];
        java.util.Arrays.fill(colors, color);
        return new BeadsIcon(colors);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        float unit = bounds.height() / (float) HEIGHT;
        float radius = BEAD / 2f * unit * 0.9f;
        for (int i = 0; i < colors.length; i++) {
            paint.setColor(colors[i]);
            canvas.drawCircle(bounds.left + (i * (BEAD + GAP) + BEAD / 2f) * unit, bounds.exactCenterY(), radius, paint);
        }
    }

    @Override
    public int getIntrinsicWidth() {
        return colors.length * BEAD + (colors.length - 1) * GAP;
    }

    @Override
    public int getIntrinsicHeight() {
        return HEIGHT;
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
