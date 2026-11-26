package org.rhythmgarden.ui.draw;

import org.rhythmgarden.domain.model.Beat;

/** Every colour of the wooden-toy look, in one place. */
public final class Palette {
    public static final int MAT = 0xFF1D4843;
    public static final int MAT_DEEP = 0xFF153733;
    public static final int CREAM = 0xFFFBEED3;
    public static final int WOOD = 0xFFEFD3A2;
    public static final int WOOD_EDGE = 0xFFB07F45;
    public static final int BARK = 0xFF3A2717;
    public static final int GOLD = 0xFFFFC93C;
    public static final int GOLD_EDGE = 0xFFC48A12;
    public static final int GREEN = 0xFF7FD08A;
    public static final int GREEN_EDGE = 0xFF3F8F4B;
    public static final int CORAL = 0xFFF39A86;
    public static final int CORAL_EDGE = 0xFFB9503C;
    public static final int RED = 0xFFFF5A45;

    private static final int[] BEAT_PAINT = {0xFFD9442B, 0xFF2A9D63, 0xFF2F7FC1, 0xFF8457B8};

    private Palette() {
    }

    /** The paint colour of a beat: red ta, green ti-ti, blue tiri-tiri, purple sh. */
    public static int of(Beat beat) {
        return BEAT_PAINT[beat.ordinal()];
    }
}
