package org.rhythmgarden.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.ViewGroup;
import org.rhythmgarden.ui.draw.Palette;
import org.rhythmgarden.ui.draw.Ui;

/**
 * Lays its children out as a centred row of equal cells (or a grid, when a
 * column count is set). The cells are as big as both the width and the
 * height allow, so the same row fits a phone in portrait and a TV in
 * landscape. Can draw a tray pressed into the mat.
 */
public final class BeatRow extends ViewGroup {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF content = new RectF();
    private float aspect = BeatView.ASPECT;
    private int maxCell = Integer.MAX_VALUE;
    private final int gap;
    private boolean tray;
    private boolean glow;
    private int columns; // 0 = everything in one row
    private int cellWidth, cellHeight;

    public BeatRow(Context context) {
        super(context);
        gap = Ui.dp(context, 6);
        setWillNotDraw(false);
    }

    /** Height of a cell relative to its width. */
    public void setCellAspect(float aspect) {
        this.aspect = aspect;
        requestLayout();
    }

    /** Wraps the children into a grid this many cells wide. */
    public void setColumns(int columns) {
        this.columns = columns;
        requestLayout();
    }

    private int columnCount() {
        int count = getChildCount();
        return columns > 0 ? Math.min(columns, Math.max(count, 1)) : Math.max(count, 1);
    }

    private int rowCount() {
        return (getChildCount() + columnCount() - 1) / columnCount();
    }

    public void setMaxCellDp(int dp) {
        maxCell = Ui.dp(getContext(), dp);
        requestLayout();
    }

    /** Draws a recessed tray behind the cells. */
    public void setTray(boolean tray) {
        this.tray = tray;
        int pad = tray ? Ui.dp(getContext(), 10) : 0;
        setPadding(pad, pad, pad, pad);
        invalidate();
    }

    /** Gold outline: this is the right one. */
    public void setGlow(boolean glow) {
        this.glow = glow;
        invalidate();
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int count = getChildCount(), cols = columnCount(), rows = Math.max(rowCount(), 1);
        int horizontalPad = getPaddingLeft() + getPaddingRight();
        int verticalPad = getPaddingTop() + getPaddingBottom();
        int width = MeasureSpec.getMode(widthSpec) == MeasureSpec.UNSPECIFIED
                ? Ui.dp(getContext(), 120) * cols + horizontalPad
                : MeasureSpec.getSize(widthSpec);

        int cell = count == 0 ? 0 : (width - horizontalPad - gap * (cols - 1)) / cols;
        cell = Math.min(cell, maxCell);
        if (MeasureSpec.getMode(heightSpec) != MeasureSpec.UNSPECIFIED) {
            int availableHeight = MeasureSpec.getSize(heightSpec) - verticalPad - gap * (rows - 1);
            cell = Math.min(cell, (int) (availableHeight / rows / aspect));
        }
        cellWidth = Math.max(cell, 0);
        cellHeight = (int) (cellWidth * aspect);

        int cellWidthSpec = MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY);
        int cellHeightSpec = MeasureSpec.makeMeasureSpec(cellHeight, MeasureSpec.EXACTLY);
        for (int i = 0; i < count; i++) getChildAt(i).measure(cellWidthSpec, cellHeightSpec);

        int height = MeasureSpec.getMode(heightSpec) == MeasureSpec.EXACTLY
                ? MeasureSpec.getSize(heightSpec)
                : rows * cellHeight + gap * (rows - 1) + verticalPad;
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int count = getChildCount(), cols = columnCount(), rows = rowCount();
        int totalWidth = cols * cellWidth + (cols - 1) * gap;
        int totalHeight = rows * cellHeight + Math.max(rows - 1, 0) * gap;
        int left = (getWidth() - totalWidth) / 2;
        int top = getPaddingTop() + (getHeight() - getPaddingTop() - getPaddingBottom() - totalHeight) / 2;
        content.set(left - getPaddingLeft(), top - getPaddingTop(),
                left + totalWidth + getPaddingRight(), top + totalHeight + getPaddingBottom());
        for (int i = 0; i < count; i++) {
            int x = left + (i % cols) * (cellWidth + gap);
            int y = top + (i / cols) * (cellHeight + gap);
            getChildAt(i).layout(x, y, x + cellWidth, y + cellHeight);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (!tray) return;
        float radius = Ui.dp(getContext(), 20);
        float line = Ui.dp(getContext(), 4);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Palette.MAT_DEEP);
        canvas.drawRoundRect(content, radius, radius, paint);
        if (glow || isFocused() || isPressed()) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(line);
            paint.setColor(glow ? Palette.GOLD : Palette.CREAM);
            content.inset(line / 2, line / 2);
            canvas.drawRoundRect(content, radius, radius, paint);
            content.inset(-line / 2, -line / 2);
        }
    }
}
