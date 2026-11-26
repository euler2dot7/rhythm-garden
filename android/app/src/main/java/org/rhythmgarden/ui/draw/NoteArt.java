package org.rhythmgarden.ui.draw;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * Real note shapes whose heads are little faces: one head and a stem is a
 * quarter note, heads joined by one beam are eighths, by two beams sixteenths.
 */
final class NoteArt implements BeatArt {
    private static final float HEAD_Y = 76f;
    private static final float STEM_TOP = 20f;
    private static final float BEAM_HEIGHT = 8.5f;
    private static final float BEAM_STEP = 13f;

    private final float[] headXs;
    private final float headRadius;
    private final int beams;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stem = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    NoteArt(float headRadius, int beams, float... headXs) {
        this.headXs = headXs;
        this.headRadius = headRadius;
        this.beams = beams;
        stem.setStyle(Paint.Style.STROKE);
        stem.setStrokeCap(Paint.Cap.ROUND);
        stem.setStrokeWidth(3.8f);
        stem.setColor(Palette.BARK);
    }

    @Override
    public void draw(Canvas canvas, RectF box, int color, int poppedNote, float pop) {
        float scale = Math.min(box.width() / GRID_WIDTH, box.height() / GRID_HEIGHT);
        canvas.save();
        canvas.translate(box.centerX() - GRID_WIDTH / 2 * scale, box.centerY() - GRID_HEIGHT / 2 * scale);
        canvas.scale(scale, scale);

        for (float x : headXs) canvas.drawLine(stemX(x), HEAD_Y - 3, stemX(x), STEM_TOP, stem);
        fill.setColor(Palette.BARK);
        for (int b = 0; b < beams; b++) {
            float top = STEM_TOP - 2 + b * BEAM_STEP;
            canvas.drawRect(stemX(headXs[0]) - 1.9f, top, stemX(headXs[headXs.length - 1]) + 1.9f,
                    top + BEAM_HEIGHT, fill);
        }
        for (int i = 0; i < headXs.length; i++) {
            canvas.save();
            if (i == poppedNote) {
                canvas.translate(0, -5 * pop);
                canvas.scale(1 + 0.5f * pop, 1 + 0.5f * pop, headXs[i], HEAD_Y);
            }
            head(canvas, headXs[i], color);
            canvas.restore();
        }
        canvas.restore();
    }

    private float stemX(float headX) {
        return headX + headRadius * 0.9f;
    }

    private void head(Canvas canvas, float x, int color) {
        float ry = headRadius * 0.78f;
        canvas.save();
        canvas.rotate(-18, x, HEAD_Y);
        oval.set(x - headRadius, HEAD_Y - ry, x + headRadius, HEAD_Y + ry);
        fill.setColor(color);
        canvas.drawOval(oval, fill);
        canvas.restore();

        float gap = headRadius * 0.3f, eye = headRadius * 0.25f;
        fill.setColor(0xFFFFFFFF);
        canvas.drawCircle(x - gap, HEAD_Y - 1f, eye, fill);
        canvas.drawCircle(x + gap, HEAD_Y - 2.2f, eye, fill);
        fill.setColor(Palette.BARK);
        canvas.drawCircle(x - gap + eye * 0.35f, HEAD_Y - 0.8f, eye * 0.52f, fill);
        canvas.drawCircle(x + gap + eye * 0.35f, HEAD_Y - 2f, eye * 0.52f, fill);
    }
}
