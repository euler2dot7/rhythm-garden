package org.rhythmgarden.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.View;
import org.rhythmgarden.ui.draw.Palette;
import org.rhythmgarden.ui.draw.Ui;
import org.rhythmgarden.ui.draw.WoodPainter;

/**
 * A wooden button: a round disc with a picture, or a plaque with a picture
 * and a word. Shows a clear outline when focused with a TV remote.
 */
public final class IconButton extends View {
    /** The paint on the wood. */
    public enum Tone {
        WOOD(Palette.WOOD, Palette.WOOD_EDGE),
        GOLD(Palette.GOLD, Palette.GOLD_EDGE),
        GREEN(Palette.GREEN, Palette.GREEN_EDGE),
        CORAL(Palette.CORAL, Palette.CORAL_EDGE),
        RED(Palette.RED, Palette.CORAL_EDGE);

        final int face, edge;

        Tone(int face, int edge) {
            this.face = face;
            this.edge = edge;
        }
    }

    private final WoodPainter wood = new WoodPainter();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF face = new RectF();
    private final int size;
    private Drawable icon;
    private String label;
    private Tone restTone = Tone.WOOD;
    private Tone tone = Tone.WOOD;

    public IconButton(Context context, int sizeDp, Drawable icon, String label) {
        super(context);
        this.size = Ui.dp(context, sizeDp);
        this.icon = icon;
        this.label = label;
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextAlign(Paint.Align.LEFT);
        setFocusable(true);
        setClickable(true);
    }

    public static IconButton of(Context context, int sizeDp, int drawableRes) {
        return new IconButton(context, sizeDp, context.getDrawable(drawableRes), null);
    }

    public void setIcon(int drawableRes) {
        icon = getContext().getDrawable(drawableRes);
        invalidate();
    }

    public void setLabel(String label) {
        this.label = label;
        requestLayout();
        invalidate();
    }

    /** The colour this button has when it is not checked. */
    public IconButton tone(Tone tone) {
        this.restTone = tone;
        this.tone = tone;
        invalidate();
        return this;
    }

    public void setTone(Tone tone) {
        this.tone = tone;
        invalidate();
    }

    /** Checked buttons are painted gold. */
    public void setChecked(boolean checked) {
        setTone(checked ? Tone.GOLD : restTone);
        setSelected(checked);
    }

    /** A quick "I felt that" bounce. */
    public void bump() {
        animate().cancel();
        setScaleX(1.18f);
        setScaleY(1.18f);
        animate().scaleX(1f).scaleY(1f).setDuration(140).start();
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(Math.max(size, Math.round(contentWidth() + size * 0.6f)), size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float outline = h * 0.06f, thickness = h * 0.09f;
        boolean pressed = isPressed();
        face.set(outline, outline, w - outline, h - outline - thickness);
        if (pressed) face.offset(0, thickness * 0.6f);
        boolean round = w - h < 1;
        float radius = round ? face.height() / 2 : h * 0.26f;
        if (round) face.bottom = face.top + face.width(); // keep discs circular
        if (face.bottom > h - outline) face.offset(0, h - outline - face.bottom);

        wood.slab(canvas, face, radius, pressed ? thickness * 0.4f : thickness, tone.face, tone.edge);
        if (isFocused()) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(outline);
            paint.setColor(Palette.CREAM);
            canvas.drawRoundRect(face, radius, radius, paint);
        }

        float x = face.centerX() - contentWidth() / 2;
        if (icon != null) {
            float iconHeight = iconHeight(), iconWidth = iconWidth();
            int top = Math.round(face.centerY() - iconHeight / 2);
            icon.setBounds(Math.round(x), top, Math.round(x + iconWidth), Math.round(top + iconHeight));
            icon.draw(canvas);
            x += iconWidth + size * 0.14f;
        }
        if (label != null) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Palette.BARK);
            paint.setTextSize(textSize());
            canvas.drawText(label, x, face.centerY() - (paint.ascent() + paint.descent()) / 2, paint);
        }
    }

    private float iconHeight() {
        return icon == null ? 0 : size * 0.48f;
    }

    private float iconWidth() {
        if (icon == null) return 0;
        return iconHeight() * icon.getIntrinsicWidth() / Math.max(icon.getIntrinsicHeight(), 1);
    }

    private float textSize() {
        return size * (icon == null ? 0.42f : 0.32f);
    }

    private float contentWidth() {
        float width = iconWidth();
        if (label != null) {
            paint.setTextSize(textSize());
            width += paint.measureText(label) + (icon == null ? 0 : size * 0.14f);
        }
        return width;
    }
}
