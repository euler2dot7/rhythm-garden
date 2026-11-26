package org.rhythmgarden.domain.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;

/** The row of slots in which the player builds their own rhythm. */
public final class Composition {
    public static final int SHORT = 4;
    public static final int LONG = 8;

    private Beat[] slots;

    public Composition() {
        this(SHORT);
    }

    public Composition(int size) {
        slots = new Beat[size];
    }

    public int size() {
        return slots.length;
    }

    /** Current slots in order; an empty slot is {@code null}. */
    public List<Beat> slots() {
        return Collections.unmodifiableList(new ArrayList<>(Arrays.asList(slots)));
    }

    /** Puts a beat in the first empty slot. Returns its index, or -1 when the row is full. */
    public int place(Beat beat) {
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] == null) {
                slots[i] = beat;
                return i;
            }
        }
        return -1;
    }

    public void clear(int index) {
        slots[index] = null;
    }

    public void clearAll() {
        Arrays.fill(slots, null);
    }

    /** Starts over with an empty row of {@code size} slots. */
    public void resize(int size) {
        slots = new Beat[size];
    }

    public boolean isFull() {
        for (Beat slot : slots) if (slot == null) return false;
        return true;
    }

    /** Switches between the short and the long row, keeping what fits. */
    public void toggleLength() {
        slots = Arrays.copyOf(slots, slots.length == SHORT ? LONG : SHORT);
    }

    /** Replaces the whole row with a rhythm. */
    public void fill(Rhythm rhythm) {
        for (int i = 0; i < slots.length; i++) {
            slots[i] = i < rhythm.size() ? rhythm.beat(i) : null;
        }
    }

    /** The row as a playable rhythm; an empty slot is a beat of rest. */
    public Rhythm toRhythm() {
        Beat[] beats = new Beat[slots.length];
        for (int i = 0; i < beats.length; i++) beats[i] = slots[i] == null ? Beat.SH : slots[i];
        return Rhythm.of(beats);
    }
}
