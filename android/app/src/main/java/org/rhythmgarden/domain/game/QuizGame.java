package org.rhythmgarden.domain.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;

/** Rules of the listening quiz: hear a rhythm, pick its picture. */
public final class QuizGame {
    /** Right answers in a row needed to move up a level. */
    public static final int STREAK_TO_PROMOTE = 3;
    private static final int CHOICES = 3;
    private static final List<Beat> ALL_BEATS = Arrays.asList(Beat.values());

    private final RhythmGenerator generator;
    private final Random random;
    private QuizLevel level = QuizLevel.ONE_BEAT;
    private QuizRound round;
    private int streak;

    public QuizGame(RhythmGenerator generator, Random random) {
        this.generator = generator;
        this.random = random;
    }

    public QuizLevel level() {
        return level;
    }

    public void setLevel(QuizLevel level) {
        this.level = level;
        this.streak = 0;
    }

    /** Starts a new question, never the same rhythm twice in a row. */
    public QuizRound nextRound() {
        Rhythm previous = round == null ? null : round.target();
        Rhythm target;
        do {
            target = generator.generate(level.beats(), ALL_BEATS);
        } while (target.equals(previous) || (level.beats() > 1 && target.isSilent()));

        List<Rhythm> options = new ArrayList<>();
        if (level.beats() == 1) {
            for (Beat beat : Beat.values()) options.add(Rhythm.of(beat));
        } else {
            options.add(target);
            while (options.size() < CHOICES) {
                Rhythm decoy = generator.variation(target);
                if (!decoy.isSilent() && !options.contains(decoy)) options.add(decoy);
            }
        }
        Collections.shuffle(options, random);
        round = new QuizRound(target, options);
        return round;
    }

    /** Judges a choice and keeps count of the winning streak. */
    public boolean answer(Rhythm chosen) {
        boolean correct = round != null && round.target().equals(chosen);
        streak = correct ? streak + 1 : 0;
        return correct;
    }

    /** Moves to the next level after enough right answers in a row. */
    public boolean promoteIfReady() {
        if (streak < STREAK_TO_PROMOTE || level.isLast()) return false;
        setLevel(level.next());
        return true;
    }
}
