package org.rhythmgarden.ui.draw;

import android.graphics.Canvas;
import android.graphics.RectF;

/** Knows how to draw the picture of one kind of beat. */
public interface BeatArt {
    /** Pictures are designed on a grid this wide and tall, then scaled to fit. */
    float GRID_WIDTH = 120f;
    float GRID_HEIGHT = 100f;

    /**
     * @param box        where to draw
     * @param color      the beat's paint colour
     * @param poppedNote index of the note that is jumping right now, or -1
     * @param pop        how far through its jump that note is, 0..1..0
     */
    void draw(Canvas canvas, RectF box, int color, int poppedNote, float pop);
}
