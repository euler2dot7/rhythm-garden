package org.rhythmgarden.ui.draw;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** The quarter-rest squiggle, fast asleep with "z z" drifting off it. */
final class RestArt implements BeatArt {
    private final Path squiggle = new Path();
    private final Path snore = new Path();
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);

    RestArt() {
        squiggle.moveTo(48, 15);
        squiggle.lineTo(65, 38);
        squiggle.quadTo(51, 49, 62, 63);
        squiggle.lineTo(67, 70);
        squiggle.quadTo(49, 63, 50, 76);
        squiggle.quadTo(51, 84, 59, 88);

        snore.moveTo(78, 30);
        snore.rLineTo(11, 0);
        snore.rLineTo(-11, 12);
        snore.rLineTo(11, 0);
        snore.moveTo(95, 14);
        snore.rLineTo(8, 0);
        snore.rLineTo(-8, 9);
        snore.rLineTo(8, 0);

        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override
    public void draw(Canvas canvas, RectF box, int color, int poppedNote, float pop) {
        float scale = Math.min(box.width() / GRID_WIDTH, box.height() / GRID_HEIGHT);
        float wake = poppedNote >= 0 ? pop : 0;
        canvas.save();
        canvas.translate(box.centerX() - GRID_WIDTH / 2 * scale, box.centerY() - GRID_HEIGHT / 2 * scale);
        canvas.scale(scale, scale);

        canvas.save();
        canvas.rotate(9 * wake, 58, 52); // the sleeper stirs on its beat
        stroke.setColor(color);
        stroke.setStrokeWidth(8.5f);
        canvas.drawPath(squiggle, stroke);
        canvas.restore();

        canvas.save();
        canvas.scale(1 + 0.3f * wake, 1 + 0.3f * wake, 78, 42);
        stroke.setColor(Color.argb(Math.round(140 + 115 * wake), Color.red(color), Color.green(color), Color.blue(color)));
        stroke.setStrokeWidth(3.2f);
        canvas.drawPath(snore, stroke);
        canvas.restore();

        canvas.restore();
    }
}
