package org.rhythmgarden.domain.hearing;

import org.rhythmgarden.domain.model.Rhythm;

/** What the claps of one listening turn amount to. */
public final class Transcription {
    private final Rhythm rhythm;
    private final int claps;

    Transcription(Rhythm rhythm, int claps) {
        this.rhythm = rhythm;
        this.claps = claps;
    }

    public Rhythm rhythm() {
        return rhythm;
    }

    /** Number of claps that fell inside the listened beats. */
    public int claps() {
        return claps;
    }
}
