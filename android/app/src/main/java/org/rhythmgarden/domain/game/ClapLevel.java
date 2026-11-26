package org.rhythmgarden.domain.game;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.rhythmgarden.domain.model.Beat;

/** Difficulty of the clapping game: each level adds one new kind of beat. */
public enum ClapLevel {
    TA_AND_SH(Beat.SH, Beat.TA, Beat.SH),
    WITH_TI_TI(Beat.TI_TI, Beat.TA, Beat.SH, Beat.TI_TI),
    WITH_TIRI_TIRI(Beat.TIRI_TIRI, Beat.TA, Beat.SH, Beat.TI_TI, Beat.TIRI_TIRI);

    private final Beat newest;
    private final List<Beat> pool;

    ClapLevel(Beat newest, Beat... pool) {
        this.newest = newest;
        this.pool = Collections.unmodifiableList(Arrays.asList(pool));
    }

    /** Beats that may appear on this level. */
    public List<Beat> pool() {
        return pool;
    }

    /** The beat this level introduces; every rhythm of the level contains it. */
    public Beat newest() {
        return newest;
    }

    public boolean isLast() {
        return ordinal() == values().length - 1;
    }

    public ClapLevel next() {
        return isLast() ? this : values()[ordinal() + 1];
    }
}
