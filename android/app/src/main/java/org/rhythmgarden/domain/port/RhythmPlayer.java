package org.rhythmgarden.domain.port;

import org.rhythmgarden.domain.model.Rhythm;
import org.rhythmgarden.domain.model.Tempo;

/** Makes a rhythm audible and reports, in time with the sound, what is playing. */
public interface RhythmPlayer {

    interface Listener {
        /** Beat {@code beatIndex} starts now. */
        void onBeat(int beatIndex);

        /** A note inside a beat sounds now. */
        void onNote(int beatIndex, int noteIndex);

        /** The rhythm ended by itself (never called after {@link #stop()} or when looping). */
        void onFinished();
    }

    /** Stops anything already playing, then plays {@code rhythm}; forever when {@code loop} is set. */
    void play(Rhythm rhythm, Tempo tempo, boolean loop, Listener listener);

    /** Silences playback at once; the listener hears nothing further. */
    void stop();
}
