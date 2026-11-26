package org.rhythmgarden.domain.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;

/** Picks beats at random. */
public final class RandomRhythmGenerator implements RhythmGenerator {
    private final Random random;

    public RandomRhythmGenerator(Random random) {
        this.random = random;
    }

    @Override
    public Rhythm generate(int length, List<Beat> pool) {
        List<Beat> beats = new ArrayList<>(length);
        for (int i = 0; i < length; i++) beats.add(pool.get(random.nextInt(pool.size())));
        return Rhythm.fromList(beats);
    }

    @Override
    public Rhythm variation(Rhythm original) {
        int index = random.nextInt(original.size());
        Beat[] all = Beat.values();
        Beat replacement;
        do {
            replacement = all[random.nextInt(all.length)];
        } while (replacement == original.beat(index));
        return original.with(index, replacement);
    }
}
