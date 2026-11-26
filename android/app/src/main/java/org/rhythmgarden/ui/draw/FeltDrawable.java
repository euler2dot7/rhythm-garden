package org.rhythmgarden.ui.draw;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/** The green felt play-mat behind everything: flat colour with a faint speckle. */
public final class FeltDrawable extends Drawable {
    private final Paint paint = new Paint();

    public FeltDrawable(float density) {
        int size = Math.max(8, Math.round(15 * density));
        Bitmap tile = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(tile);
        canvas.drawColor(Palette.MAT);
        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setColor(0x10FFFFFF);
        canvas.drawCircle(size * 0.25f, size * 0.3f, density, dot);
        dot.setColor(0x1A000000);
        canvas.drawCircle(size * 0.75f, size * 0.8f, density, dot);
        paint.setShader(new BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.drawPaint(paint);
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
        return PixelFormat.OPAQUE;
    }
}
