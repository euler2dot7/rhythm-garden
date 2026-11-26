package org.rhythmgarden.domain.game;

import java.util.List;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;

/** Invents rhythms for the games. */
public interface RhythmGenerator {
    /** A rhythm of {@code length} beats using only beats from {@code pool}. */
    Rhythm generate(int length, List<Beat> pool);

    /** A rhythm that differs from {@code original} in exactly one beat. */
    Rhythm variation(Rhythm original);
}
