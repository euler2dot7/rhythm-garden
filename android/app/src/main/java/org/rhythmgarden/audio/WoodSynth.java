package org.rhythmgarden.audio;

import java.util.Random;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;
import org.rhythmgarden.dsp.Biquad;

/**
 * Synthesizes every sound of the app, so no audio files are shipped.
 *
 * A struck piece of wood is a few short, inharmonic sine "rings" plus a tiny
 * noise click from the stick. Longer notes use a bigger, lower block.
 */
public final class WoodSynth {
    public static final int SAMPLE_RATE = 44100;
    private static final double TAIL_SECONDS = 0.35;
    private static final double SHH_VOLUME = 0.07;

    private final Random noise = new Random(7);

    /** A whole rhythm: a low knock on every beat, wood blocks on the notes, a whisper on rests. */
    public short[] rhythm(Rhythm rhythm, double beatSeconds, boolean loop) {
        int frames = frames(rhythm.size() * beatSeconds + (loop ? 0 : TAIL_SECONDS));
        Mixer mix = new Mixer(frames, loop);
        for (int i = 0; i < rhythm.size(); i++) {
            Beat beat = rhythm.beat(i);
            int start = frames(i * beatSeconds);
            if (beat.isRest()) {
                shh(mix, start, Math.min(beatSeconds * 0.7, 0.6));
                continue;
            }
            knock(mix, start);
            for (int n = 0; n < beat.noteCount(); n++) {
                block(mix, start + frames(beat.hit(n) * beatSeconds), beat);
            }
        }
        return mix.toPcm();
    }

    /** Backing for a clapping turn: bright count-in clicks, then a plain knock on every beat. */
    public short[] clapBacking(int countIn, int beats, double beatSeconds) {
        Mixer mix = new Mixer(frames((countIn + beats) * beatSeconds + TAIL_SECONDS), false);
        for (int i = 0; i < countIn; i++) block(mix, frames(i * beatSeconds), Beat.TI_TI);
        for (int i = 0; i < beats; i++) knock(mix, frames((countIn + i) * beatSeconds));
        return mix.toPcm();
    }

    /** A little tune of soft tones, one every {@code stepSeconds}. */
    public short[] jingle(double stepSeconds, double volume, double... frequencies) {
        Mixer mix = new Mixer(frames(frequencies.length * stepSeconds + 0.3), false);
        for (int i = 0; i < frequencies.length; i++) {
            int start = frames(i * stepSeconds);
            int length = frames(0.27);
            for (int s = 0; s < length; s++) {
                double t = s / (double) SAMPLE_RATE;
                double envelope = volume * Math.min(1, t / 0.01) * Math.exp(-6.9 * t / 0.25);
                mix.add(start + s, (float) (Math.sin(2 * Math.PI * frequencies[i] * t) * envelope));
            }
        }
        return mix.toPcm();
    }

    private void block(Mixer mix, int start, Beat beat) {
        double frequency, seconds, volume;
        switch (beat) {
            case TA: // big low block that rings
                frequency = 620; seconds = 0.26; volume = 0.75;
                break;
            case TIRI_TIRI: // tiny, very short block
                frequency = 1480; seconds = 0.045; volume = 0.55;
                break;
            default: // small short block
                frequency = 990; seconds = 0.085; volume = 0.65;
                break;
        }
        ring(mix, start, frequency, volume, seconds);
        ring(mix, start, frequency * 2.42, volume * 0.3, seconds * 0.4);
        ring(mix, start, frequency * 3.9, volume * 0.12, seconds * 0.25);
        stick(mix, start, frequency * 2, 2.5, 0.5, 0.018);
    }

    /** Soft low log-drum that marks the beat. */
    private void knock(Mixer mix, int start) {
        ring(mix, start, 205, 0.3, 0.13);
        ring(mix, start, 205 * 2.42, 0.07, 0.05);
        stick(mix, start, 500, 2, 0.12, 0.02);
    }

    /** Whispered "shh": hissy noise that swells and fades. */
    private void shh(Mixer mix, int start, double seconds) {
        Biquad hiss = Biquad.highPass(SAMPLE_RATE, 1800, 0.707);
        int length = frames(seconds);
        for (int s = 0; s < length; s++) {
            double t = s / (double) SAMPLE_RATE;
            double hold = seconds * 0.55;
            double envelope = t < 0.06 ? t / 0.06
                    : t < hold ? 1
                    : Math.exp(-6.9 * (t - hold) / (seconds - hold));
            mix.add(start + s, (float) (hiss.process(noise.nextDouble() * 2 - 1) * envelope * SHH_VOLUME));
        }
    }

    private void ring(Mixer mix, int start, double frequency, double volume, double seconds) {
        int length = frames(seconds + 0.02);
        double phase = 0;
        for (int s = 0; s < length; s++) {
            double t = s / (double) SAMPLE_RATE;
            double bend = 1 + 0.03 * Math.max(0, 1 - t / 0.015); // pitch drops a hair after the hit
            phase += 2 * Math.PI * frequency * bend / SAMPLE_RATE;
            double envelope = volume * Math.min(1, t / 0.0015) * Math.exp(-6.9 * t / seconds);
            mix.add(start + s, (float) (Math.sin(phase) * envelope));
        }
    }

    private void stick(Mixer mix, int start, double frequency, double q, double volume, double seconds) {
        Biquad band = Biquad.bandPass(SAMPLE_RATE, frequency, q);
        int length = frames(seconds + 0.01);
        for (int s = 0; s < length; s++) {
            double t = s / (double) SAMPLE_RATE;
            double envelope = volume * Math.exp(-6.9 * t / seconds);
            mix.add(start + s, (float) (band.process(noise.nextDouble() * 2 - 1) * envelope));
        }
    }

    private static int frames(double seconds) {
        return (int) Math.round(seconds * SAMPLE_RATE);
    }
}
