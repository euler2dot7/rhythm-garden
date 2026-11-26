package org.rhythmgarden.domain.model;

/** The tempo currently chosen by the player; shared by every screen. */
public final class TempoSwitch {
    private Tempo tempo = Tempo.SLOW;

    public Tempo get() {
        return tempo;
    }

    public Tempo toggle() {
        tempo = tempo == Tempo.SLOW ? Tempo.FAST : Tempo.SLOW;
        return tempo;
    }
}
