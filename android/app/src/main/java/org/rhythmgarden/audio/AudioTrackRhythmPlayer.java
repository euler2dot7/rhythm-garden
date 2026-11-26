package org.rhythmgarden.audio;

import android.media.AudioTrack;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;
import org.rhythmgarden.domain.model.Tempo;
import org.rhythmgarden.domain.port.RhythmPlayer;

/** Plays rhythms rendered by {@link WoodSynth}; listener calls arrive on the main thread. */
public final class AudioTrackRhythmPlayer implements RhythmPlayer {
    /** Rough time between asking for sound and hearing it. */
    static final long OUTPUT_LAG_MS = 60;

    private final WoodSynth synth;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Object token = new Object();
    private AudioTrack track;

    public AudioTrackRhythmPlayer(WoodSynth synth) {
        this.synth = synth;
    }

    @Override
    public void play(Rhythm rhythm, Tempo tempo, boolean loop, Listener listener) {
        stop();
        short[] pcm = synth.rhythm(rhythm, tempo.beatSeconds(), loop);
        track = Pcm.track(pcm);
        if (loop) track.setLoopPoints(0, pcm.length, -1);
        track.play();
        scheduleBar(rhythm, tempo.beatSeconds() * 1000, loop, listener,
                SystemClock.uptimeMillis() + OUTPUT_LAG_MS);
    }

    @Override
    public void stop() {
        handler.removeCallbacksAndMessages(token);
        Pcm.release(track);
        track = null;
    }

    /** Queues the listener calls for one pass through the rhythm. */
    private void scheduleBar(final Rhythm rhythm, final double beatMs, final boolean loop,
            final Listener listener, final long start) {
        for (int i = 0; i < rhythm.size(); i++) {
            final int beatIndex = i;
            final Beat beat = rhythm.beat(i);
            final long beatTime = start + Math.round(i * beatMs);
            at(beatTime, () -> listener.onBeat(beatIndex));
            for (int n = 0; n < beat.noteCount(); n++) {
                final int noteIndex = n;
                at(beatTime + Math.round(beat.hit(n) * beatMs), () -> listener.onNote(beatIndex, noteIndex));
            }
        }
        final long end = start + Math.round(rhythm.size() * beatMs);
        if (loop) at(end - 1, () -> scheduleBar(rhythm, beatMs, true, listener, end));
        else at(end, listener::onFinished);
    }

    private void at(long uptimeMillis, Runnable task) {
        handler.postAtTime(task, token, uptimeMillis);
    }
}
