package org.rhythmgarden.domain.port;

import org.rhythmgarden.domain.model.Rhythm;
import org.rhythmgarden.domain.model.Tempo;

/** Counts the player in, then listens to them clapping along to a steady beat. */
public interface ClapRecorder {
    /** Number of "get ready" clicks before listening starts. */
    int COUNT_IN = 4;

    interface Listener {
        /** Count-in click {@code step} of {@link #COUNT_IN} sounds now (1-based). */
        void onCountIn(int step);

        /** Listening beat {@code beatIndex} starts now. */
        void onBeat(int beatIndex);

        /** A clap was just heard. */
        void onClap();

        /** Current loudness at the microphone, 0..1. */
        void onLevel(float level);

        /** Listening is over. {@code claps} is how many claps were heard in total. */
        void onHeard(Rhythm heard, int claps);

        /** The microphone could not be used. */
        void onFailed();
    }

    void record(int beats, Tempo tempo, Listener listener);

    /** Aborts listening; the listener hears nothing further. */
    void stop();
}
