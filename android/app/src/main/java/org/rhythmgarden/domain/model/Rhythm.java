package org.rhythmgarden.domain.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** An immutable sequence of beats. */
public final class Rhythm {
    private final Beat[] beats;

    private Rhythm(Beat[] beats) {
        this.beats = beats;
    }

    public static Rhythm of(Beat... beats) {
        return new Rhythm(beats.clone());
    }

    public static Rhythm fromList(List<Beat> beats) {
        return new Rhythm(beats.toArray(new Beat[0]));
    }

    public static Rhythm repeat(Beat beat, int times) {
        Beat[] all = new Beat[times];
        Arrays.fill(all, beat);
        return new Rhythm(all);
    }

    public int size() {
        return beats.length;
    }

    public Beat beat(int index) {
        return beats[index];
    }

    public List<Beat> beats() {
        return Collections.unmodifiableList(new ArrayList<>(Arrays.asList(beats)));
    }

    /** A copy with one beat replaced. */
    public Rhythm with(int index, Beat beat) {
        Beat[] copy = beats.clone();
        copy[index] = beat;
        return new Rhythm(copy);
    }

    public boolean contains(Beat beat) {
        for (Beat b : beats) if (b == beat) return true;
        return false;
    }

    /** True when there is nothing to hear: only rests. */
    public boolean isSilent() {
        for (Beat b : beats) if (!b.isRest()) return false;
        return true;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Rhythm && Arrays.equals(beats, ((Rhythm) other).beats);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(beats);
    }

    @Override
    public String toString() {
        return Arrays.toString(beats);
    }
}
