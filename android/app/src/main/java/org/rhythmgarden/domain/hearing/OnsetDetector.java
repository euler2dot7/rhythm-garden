package org.rhythmgarden.domain.hearing;

import org.rhythmgarden.dsp.Biquad;

/**
 * Decides when a clap happens in a stream of microphone sound.
 *
 * Claps (and "t" sounds) are bright, so the low part of the sound is thrown
 * away first; that also removes the beat knock coming from the loudspeaker.
 * A clap is then a sudden jump in loudness above the room noise.
 */
public final class OnsetDetector {
    private static final double CUTOFF_HZ = 1400;
    /**
     * Quietest sound that can count as a clap (full scale = 1). Low enough for
     * a TV microphone across the room; measured on a real TV, the app's own
     * beat knock leaks in at well under half of this.
     */
    private static final float MIN_LEVEL = 0.02f;
    /** Two claps cannot be closer together than this, in seconds. */
    private static final double MIN_GAP = 0.11;
    /** How many times louder than a moment ago a clap must be. */
    private static final float JUMP = 1.8f;

    private final Biquad highPass;
    private float envelope;
    private float roomNoise = 0.01f;
    private float level;
    private double lastOnset = -1;

    public OnsetDetector(int sampleRate) {
        highPass = Biquad.highPass(sampleRate, CUTOFF_HZ, 0.707);
    }

    /**
     * Feeds the next short piece of sound (about 10 ms of 16-bit samples).
     *
     * @param time when this piece starts, in seconds
     * @return true if a new clap begins in it
     */
    public boolean feed(short[] samples, int count, double time) {
        float peak = 0;
        for (int i = 0; i < count; i++) {
            float v = (float) Math.abs(highPass.process(samples[i] / 32768.0));
            if (v > peak) peak = v;
        }
        roomNoise += (Math.min(peak, 0.2f) - roomNoise) * 0.012f;
        float threshold = Math.max(MIN_LEVEL, roomNoise * 4);
        boolean onset = peak > threshold && peak > envelope * JUMP && time - lastOnset > MIN_GAP;
        if (onset) lastOnset = time;
        envelope = Math.max(peak, envelope * 0.8f);
        level = Math.min(1f, peak / 0.2f); // scaled so a far-away microphone still moves the meter
        return onset;
    }

    /** Loudness of the last piece of sound, 0..1, for a level meter. */
    public float level() {
        return level;
    }
}
