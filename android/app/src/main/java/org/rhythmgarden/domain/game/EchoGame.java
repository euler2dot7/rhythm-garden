package org.rhythmgarden.domain.game;

import java.util.Arrays;
import java.util.List;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;

/**
 * Rules of the echo game (rhythm dictation): a rhythm is heard but not
 * shown, and the player rebuilds it from memory, block by block. Wrong
 * blocks are taken away and right ones stay, so every attempt gets closer.
 */
public final class EchoGame {
    /** Rhythms rebuilt at the first attempt, in a row, needed to move up a level. */
    public static final int STREAK_TO_PROMOTE = 3;
    private static final List<Beat> ALL_BEATS = Arrays.asList(Beat.values());

    private final RhythmGenerator generator;
    private final Composition answer = new Composition(EchoLevel.TWO_BEATS.beats());
    private EchoLevel level = EchoLevel.TWO_BEATS;
    private Rhythm target;
    private int streak;

    public EchoGame(RhythmGenerator generator) {
        this.generator = generator;
    }

    public EchoLevel level() {
        return level;
    }

    public void setLevel(EchoLevel level) {
        this.level = level;
        this.streak = 0;
    }

    /** The hidden rhythm, or null before the first round. */
    public Rhythm target() {
        return target;
    }

    /** The row in which the player rebuilds the rhythm. */
    public Composition answer() {
        return answer;
    }

    /** Starts a round: a new hidden rhythm and an empty answer row of the same length. */
    public Rhythm nextTarget() {
        Rhythm candidate;
        do {
            candidate = generator.generate(level.beats(), ALL_BEATS);
        } while (candidate.isSilent() || candidate.equals(target));
        target = candidate;
        answer.resize(level.beats());
        return target;
    }

    /** Compares the answer row with the hidden rhythm and keeps count of the winning streak. */
    public MatchResult check() {
        List<Beat> built = answer.slots();
        boolean[] matches = new boolean[target.size()];
        for (int i = 0; i < matches.length; i++) matches[i] = built.get(i) == target.beat(i);
        MatchResult result = new MatchResult(matches);
        streak = result.allCorrect() ? streak + 1 : 0;
        return result;
    }

    /** Takes the wrong blocks out of the answer row; the right ones stay. */
    public void removeWrong(MatchResult result) {
        for (int i = 0; i < answer.size(); i++) if (!result.matches(i)) answer.clear(i);
    }

    public boolean promoteIfReady() {
        if (streak < STREAK_TO_PROMOTE || level.isLast()) return false;
        setLevel(level.next());
        return true;
    }
}
