package org.rhythmgarden.domain.game;

/** How well an attempt (clapped or built) matched the wanted rhythm, beat by beat. */
public final class MatchResult {
    private final boolean[] matches;

    MatchResult(boolean[] matches) {
        this.matches = matches;
    }

    public boolean matches(int beatIndex) {
        return matches[beatIndex];
    }

    public boolean allCorrect() {
        for (boolean m : matches) if (!m) return false;
        return true;
    }
}
