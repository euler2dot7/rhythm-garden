package org.rhythmgarden.domain.port;

/** Keeps the player's progress between launches. */
public interface ProgressStore {
    int loadStars();

    void saveStars(int stars);
}
