package org.rhythmgarden.domain.model;

/**
 * One beat of music, filled in one of four ways. Each value knows where its
 * notes fall inside the beat (0 = start of the beat, 1 = start of the next).
 */
public enum Beat {
    /** Quarter note: one sound. */
    TA(0f),
    /** Two eighth notes. */
    TI_TI(0f, .5f),
    /** Four sixteenth notes. */
    TIRI_TIRI(0f, .25f, .5f, .75f),
    /** Quarter rest: no note. */
    SH();

    private final float[] hits;

    Beat(float... hits) {
        this.hits = hits;
    }

    public int noteCount() {
        return hits.length;
    }

    /** Position of note {@code index} inside the beat, 0..1. */
    public float hit(int index) {
        return hits[index];
    }

    public boolean isRest() {
        return hits.length == 0;
    }

    /** The beat that has this many sounds in it (3 is rounded up to four sixteenths). */
    public static Beat fromNoteCount(int count) {
        if (count <= 0) return SH;
        if (count == 1) return TA;
        if (count == 2) return TI_TI;
        return TIRI_TIRI;
    }
}
