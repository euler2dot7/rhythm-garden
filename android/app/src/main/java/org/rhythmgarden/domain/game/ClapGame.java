package org.rhythmgarden.domain.game;

import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;

/** Rules of the clapping game: see a rhythm, clap it back. */
public final class ClapGame {
    public static final int BEATS = 4;
    public static final int STREAK_TO_PROMOTE = 3;

    private final RhythmGenerator generator;
    private ClapLevel level = ClapLevel.TA_AND_SH;
    private Rhythm target;
    private int streak;

    public ClapGame(RhythmGenerator generator) {
        this.generator = generator;
    }

    public ClapLevel level() {
        return level;
    }

    public void setLevel(ClapLevel level) {
        this.level = level;
        this.streak = 0;
    }

    public Rhythm target() {
        return target;
    }

    /**
     * A new rhythm to clap. It starts with a sound (easier to come in on),
     * uses the level's newest beat, and differs from the last one.
     */
    public Rhythm nextTarget() {
        Rhythm candidate;
        do {
            candidate = generator.generate(BEATS, level.pool());
        } while (candidate.beat(0) == Beat.SH
                || !candidate.contains(level.newest())
                || candidate.equals(target));
        target = candidate;
        return target;
    }

    /** Compares what was heard with the target and keeps count of the winning streak. */
    public MatchResult judge(Rhythm heard) {
        boolean[] matches = new boolean[target.size()];
        for (int i = 0; i < matches.length; i++) {
            matches[i] = i < heard.size() && heard.beat(i) == target.beat(i);
        }
        MatchResult result = new MatchResult(matches);
        streak = result.allCorrect() ? streak + 1 : 0;
        return result;
    }

    public boolean promoteIfReady() {
        if (streak < STREAK_TO_PROMOTE || level.isLast()) return false;
        setLevel(level.next());
        return true;
    }
}
