package org.rhythmgarden.ui.draw;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Paints a slab of wood: a face with grain, standing on a darker edge. */
public final class WoodPainter {
    private static final int GRAIN = 0x228C5824;
    private static final int SHINE = 0x2AFFFFFF;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint grain = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final RectF edge = new RectF();

    public WoodPainter() {
        grain.setStyle(Paint.Style.STROKE);
        grain.setColor(GRAIN);
    }

    /**
     * @param face      where the top of the slab is drawn
     * @param radius    corner rounding
     * @param thickness how far the edge shows below the face
     */
    public void slab(Canvas canvas, RectF face, float radius, float thickness, int faceColor, int edgeColor) {
        edge.set(face);
        edge.offset(0, thickness);
        fill.setColor(edgeColor);
        canvas.drawRoundRect(edge, radius, radius, fill);
        fill.setColor(faceColor);
        canvas.drawRoundRect(face, radius, radius, fill);

        canvas.save();
        clip.reset();
        clip.addRoundRect(face, radius, radius, Path.Direction.CW);
        canvas.clipPath(clip);
        float step = Math.max(face.height() / 9f, 4f);
        float slope = face.width() * 0.1f;
        grain.setStrokeWidth(Math.max(1f, face.height() * 0.012f));
        for (float y = face.top + step * 0.6f; y < face.bottom + slope; y += step) {
            canvas.drawLine(face.left, y, face.right, y - slope, grain);
        }
        fill.setColor(SHINE);
        canvas.drawRect(face.left, face.top, face.right, face.top + face.height() * 0.2f, fill);
        canvas.restore();
    }
}
