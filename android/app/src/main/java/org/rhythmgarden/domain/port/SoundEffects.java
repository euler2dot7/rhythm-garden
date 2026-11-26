package org.rhythmgarden.domain.port;

/** Short feedback sounds. */
public interface SoundEffects {
    /** Well done. */
    void cheer();

    /** Not quite, try again. */
    void oops();

    /** Something was accepted. */
    void chime();
}
