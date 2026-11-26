package org.rhythmgarden.domain.game;

import java.util.Collections;
import java.util.List;
import org.rhythmgarden.domain.model.Rhythm;

/** One question of the listening quiz: a rhythm to hear and pictures to choose from. */
public final class QuizRound {
    private final Rhythm target;
    private final List<Rhythm> options;

    QuizRound(Rhythm target, List<Rhythm> options) {
        this.target = target;
        this.options = Collections.unmodifiableList(options);
    }

    public Rhythm target() {
        return target;
    }

    /** The choices, exactly one of which equals {@link #target()}. */
    public List<Rhythm> options() {
        return options;
    }
}
