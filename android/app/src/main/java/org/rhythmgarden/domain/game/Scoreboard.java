package org.rhythmgarden.domain.game;

import org.rhythmgarden.domain.port.ProgressStore;

/** The stars the player has collected, remembered between launches. */
public final class Scoreboard {
    private final ProgressStore store;
    private int stars;

    public Scoreboard(ProgressStore store) {
        this.store = store;
        this.stars = store.loadStars();
    }

    public int stars() {
        return stars;
    }

    public void award() {
        stars++;
        store.saveStars(stars);
    }
}
