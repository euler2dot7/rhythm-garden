package org.rhythmgarden.domain.model;

/** How fast the beats go. */
public enum Tempo {
    SLOW(50),
    FAST(60);

    private final int beatsPerMinute;

    Tempo(int beatsPerMinute) {
        this.beatsPerMinute = beatsPerMinute;
    }

    public double beatSeconds() {
        return 60.0 / beatsPerMinute;
    }
}
