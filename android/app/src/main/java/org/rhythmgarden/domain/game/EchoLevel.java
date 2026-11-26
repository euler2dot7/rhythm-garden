package org.rhythmgarden.domain.game;

/** Difficulty of the echo game: how many beats must be remembered. */
public enum EchoLevel {
    TWO_BEATS(2),
    THREE_BEATS(3),
    FOUR_BEATS(4);

    private final int beats;

    EchoLevel(int beats) {
        this.beats = beats;
    }

    public int beats() {
        return beats;
    }

    public boolean isLast() {
        return ordinal() == values().length - 1;
    }

    public EchoLevel next() {
        return isLast() ? this : values()[ordinal() + 1];
    }
}
