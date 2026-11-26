package org.rhythmgarden.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.ui.draw.BeatArts;
import org.rhythmgarden.ui.draw.Palette;
import org.rhythmgarden.ui.draw.WoodPainter;

/**
 * One painted wooden block showing a beat, or an empty slot waiting for one.
 * The block hops while its beat sounds, and its note faces jump one by one.
 */
public final class BeatView extends View {
    /** Verdict shown on a block after clapping. */
    public enum Mark { NONE, HIT, MISS }

    /** Height of a plain block relative to its width. */
    public static final float ASPECT = 0.9f;
    /** Height of a block with a caption under it, relative to its width. */
    public static final float ASPECT_WITH_CAPTION = 1.1f;

    private static final long POP_MILLIS = 200;
    /** Blocks sit slightly crooked, as if placed by hand (degrees, by beat). */
    private static final float[] TILT = {-1.4f, 1f, -0.8f, 1.5f};

    private final WoodPainter wood = new WoodPainter();
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF face = new RectF();
    private final RectF box = new RectF();

    private Beat beat;
    private String caption;
    private boolean active;
    private Mark mark = Mark.NONE;
    private int poppedNote = -1;
    private long popStart;

    public BeatView(Context context) {
        super(context);
        stroke.setStyle(Paint.Style.STROKE);
        text.setColor(Palette.CREAM);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(Typeface.DEFAULT_BOLD);
    }

    /** Shows a beat, or an empty slot when {@code beat} is null. */
    public void setBeat(Beat beat) {
        if (this.beat == beat) return;
        this.beat = beat;
        poppedNote = -1;
        invalidate();
    }

    public Beat beat() {
        return beat;
    }

    public void setCaption(String caption) {
        this.caption = caption;
        invalidate();
    }

    /** Makes the block hop (its beat is sounding) or settle again. */
    public void setActive(boolean active) {
        if (this.active == active) return;
        this.active = active;
        if (active && beat != null && beat.isRest()) popNote(0);
        invalidate();
    }

    public void setMark(Mark mark) {
        this.mark = mark;
        invalidate();
    }

    /** Makes one note face jump. */
    public void popNote(int noteIndex) {
        poppedNote = noteIndex;
        popStart = SystemClock.uptimeMillis();
        invalidate();
    }

    /** Turns the block into a button that also works with a TV remote. */
    public void makeButton(OnClickListener listener) {
        setOnClickListener(listener);
        setFocusable(true);
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate(); // pressed and focused looks are drawn by hand
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float captionHeight = caption == null ? 0 : w * (ASPECT_WITH_CAPTION - ASPECT);
        float margin = w * 0.06f, hop = w * 0.05f, thickness = w * 0.045f, radius = w * 0.1f;
        float ring = w * 0.035f;
        face.set(margin, margin + hop, w - margin, h - captionHeight - margin - thickness);

        if (caption != null) {
            text.setTextSize(w * 0.15f);
            canvas.drawText(caption, w / 2, h - w * 0.05f, text);
        }
        if (beat == null) {
            drawEmptySlot(canvas, radius, ring);
            return;
        }

        boolean pressed = isPressed() && !active;
        int save = mark == Mark.MISS ? canvas.saveLayerAlpha(0, 0, w, h, 115) : canvas.save();
        canvas.rotate(TILT[beat.ordinal()], w / 2, h / 2);
        canvas.translate(0, active ? -hop : pressed ? thickness * 0.6f : 0);
        wood.slab(canvas, face, radius, pressed ? thickness * 0.4f : thickness, Palette.WOOD, Palette.WOOD_EDGE);

        int color = Palette.of(beat);
        stroke.setPathEffect(null);
        stroke.setColor(color);
        stroke.setStrokeWidth(ring);
        box.set(face);
        box.inset(ring / 2, ring / 2);
        canvas.drawRoundRect(box, radius - ring / 2, radius - ring / 2, stroke);

        boolean glowing = active || mark == Mark.HIT;
        if (glowing || isFocused()) {
            stroke.setColor(glowing ? Palette.GOLD : Palette.CREAM);
            stroke.setStrokeWidth(ring * 1.2f);
            box.set(face);
            box.inset(-ring * 0.6f, -ring * 0.6f);
            canvas.drawRoundRect(box, radius + ring * 0.6f, radius + ring * 0.6f, stroke);
        }

        box.set(face);
        box.inset(ring * 1.6f, ring * 1.6f);
        BeatArts.of(beat).draw(canvas, box, color, poppedNote, popAmount());
        canvas.restoreToCount(save);

        if (poppedNote >= 0) postInvalidateOnAnimation();
    }

    private void drawEmptySlot(Canvas canvas, float radius, float ring) {
        fill.setColor(active ? 0x55FFC93C : 0x22000000);
        canvas.drawRoundRect(face, radius, radius, fill);
        stroke.setColor(active ? Palette.GOLD : isFocused() ? Palette.CREAM : 0x55FBEED3);
        stroke.setStrokeWidth(ring * 0.8f);
        stroke.setPathEffect(new DashPathEffect(new float[]{ring * 2.6f, ring * 2f}, 0));
        canvas.drawRoundRect(face, radius, radius, stroke);
        stroke.setPathEffect(null);
    }

    /** 0 → 1 → 0 over the life of a pop. */
    private float popAmount() {
        if (poppedNote < 0) return 0;
        float t = (SystemClock.uptimeMillis() - popStart) / (float) POP_MILLIS;
        if (t >= 1) {
            poppedNote = -1;
            return 0;
        }
        return (float) Math.sin(Math.PI * t);
    }
}
