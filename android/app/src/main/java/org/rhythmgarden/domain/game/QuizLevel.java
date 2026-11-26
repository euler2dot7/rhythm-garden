package org.rhythmgarden.domain.game;

/** Difficulty of the listening quiz: how many beats must be recognised. */
public enum QuizLevel {
    ONE_BEAT(1),
    TWO_BEATS(2),
    FOUR_BEATS(4);

    private final int beats;

    QuizLevel(int beats) {
        this.beats = beats;
    }

    public int beats() {
        return beats;
    }

    public boolean isLast() {
        return ordinal() == values().length - 1;
    }

    public QuizLevel next() {
        return isLast() ? this : values()[ordinal() + 1];
    }
}
