package org.rhythmgarden.audio;

/** A mono sound buffer that sounds are added into, then turned into 16-bit PCM. */
final class Mixer {
    private static final float MASTER = 0.9f;

    private final float[] data;
    private final boolean wrap;

    /** @param wrap when set, sound running past the end continues at the start (for seamless loops) */
    Mixer(int frames, boolean wrap) {
        this.data = new float[Math.max(frames, 1)];
        this.wrap = wrap;
    }

    void add(int index, float value) {
        if (index < 0) return;
        if (index >= data.length) {
            if (!wrap) return;
            index %= data.length;
        }
        data[index] += value;
    }

    short[] toPcm() {
        short[] pcm = new short[data.length];
        for (int i = 0; i < pcm.length; i++) {
            float v = Math.max(-1f, Math.min(1f, data[i] * MASTER));
            pcm[i] = (short) (v * 32767);
        }
        return pcm;
    }
}
