package org.rhythmgarden.audio;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.util.ArrayList;
import java.util.List;
import org.rhythmgarden.domain.hearing.ClapTranscriber;
import org.rhythmgarden.domain.hearing.OnsetDetector;
import org.rhythmgarden.domain.hearing.Transcription;
import org.rhythmgarden.domain.model.Tempo;
import org.rhythmgarden.domain.port.ClapRecorder;

/**
 * Listens through the device microphone while a count-in and a steady beat
 * play. Sound is read on a background thread; every listener call is made on
 * the main thread. The caller must already hold the RECORD_AUDIO permission.
 */
public final class MicClapRecorder implements ClapRecorder {
    private static final int RATE = WoodSynth.SAMPLE_RATE;
    private static final int CHUNK = RATE / 100; // 10 ms
    /** The player hears the beat late and we hear the clap late; together about this much. */
    private static final double ROUND_TRIP_LAG = 0.08;

    private final WoodSynth synth;
    private final ClapTranscriber transcriber;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Session session;

    public MicClapRecorder(WoodSynth synth, ClapTranscriber transcriber) {
        this.synth = synth;
        this.transcriber = transcriber;
    }

    @Override
    public void record(int beats, Tempo tempo, Listener listener) {
        stop();
        AudioRecord recorder = openMicrophone();
        if (recorder == null) {
            listener.onFailed();
            return;
        }
        session = new Session(recorder, beats, tempo.beatSeconds(), listener);
        session.start();
    }

    @Override
    public void stop() {
        if (session != null) session.cancel();
        session = null;
    }

    private static AudioRecord openMicrophone() {
        int minimum = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT);
        if (minimum <= 0) return null;
        try {
            AudioRecord recorder = new AudioRecord(MediaRecorder.AudioSource.MIC, RATE,
                    AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
                    Math.max(minimum, RATE / 2));
            if (recorder.getState() == AudioRecord.STATE_INITIALIZED) return recorder;
            recorder.release();
        } catch (SecurityException | IllegalArgumentException ignored) {
            // no permission, or this device cannot record in this format
        }
        return null;
    }

    /** One listening turn. */
    private final class Session implements Runnable {
        private final AudioRecord recorder;
        private final AudioTrack backing;
        private final int beats;
        private final double beatSeconds;
        private final Listener listener;
        private final Object token = new Object();
        private volatile boolean cancelled;

        Session(AudioRecord recorder, int beats, double beatSeconds, Listener listener) {
            this.recorder = recorder;
            this.beats = beats;
            this.beatSeconds = beatSeconds;
            this.listener = listener;
            this.backing = Pcm.track(synth.clapBacking(COUNT_IN, beats, beatSeconds));
        }

        void start() {
            recorder.startRecording();
            backing.play();
            long begin = SystemClock.uptimeMillis() + AudioTrackRhythmPlayer.OUTPUT_LAG_MS;
            double beatMs = beatSeconds * 1000;
            for (int i = 0; i < COUNT_IN; i++) {
                final int step = i + 1;
                handler.postAtTime(() -> listener.onCountIn(step), token, begin + Math.round(i * beatMs));
            }
            for (int i = 0; i < beats; i++) {
                final int beatIndex = i;
                handler.postAtTime(() -> listener.onBeat(beatIndex), token,
                        begin + Math.round((COUNT_IN + i) * beatMs));
            }
            new Thread(this, "clap-listener").start();
        }

        void cancel() {
            cancelled = true;
            handler.removeCallbacksAndMessages(token);
            Pcm.release(backing);
        }

        @Override
        public void run() {
            final List<Double> claps = new ArrayList<>();
            final double firstBeat = COUNT_IN * beatSeconds;
            final double listenFrom = firstBeat - ClapTranscriber.EARLY_SECONDS;
            final double end = firstBeat + beats * beatSeconds + 0.05;
            OnsetDetector detector = new OnsetDetector(RATE);
            short[] chunk = new short[CHUNK];
            long framesRead = 0;
            int chunks = 0;
            boolean complete = false;
            try {
                while (!cancelled) {
                    int count = recorder.read(chunk, 0, chunk.length);
                    if (count <= 0) break;
                    double time = framesRead / (double) RATE;
                    framesRead += count;
                    boolean clap = detector.feed(chunk, count, time);
                    if (clap && time - ROUND_TRIP_LAG >= listenFrom) {
                        claps.add(time - ROUND_TRIP_LAG);
                        post(listener::onClap);
                    }
                    if (++chunks % 3 == 0) {
                        final float level = detector.level();
                        post(() -> listener.onLevel(level));
                    }
                    if (time >= end) {
                        complete = true;
                        break;
                    }
                }
            } finally {
                try {
                    recorder.stop();
                } catch (IllegalStateException ignored) {
                    // was never recording
                }
                recorder.release();
            }
            if (complete) {
                final Transcription heard = transcriber.transcribe(claps, firstBeat, beatSeconds, beats);
                post(() -> listener.onHeard(heard.rhythm(), heard.claps()));
            } else if (!cancelled) {
                post(listener::onFailed);
            }
        }

        private void post(final Runnable call) {
            handler.postAtTime(() -> {
                if (!cancelled) call.run();
            }, token, SystemClock.uptimeMillis());
        }
    }
}
