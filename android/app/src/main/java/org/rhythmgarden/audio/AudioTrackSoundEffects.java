package org.rhythmgarden.audio;

import android.media.AudioTrack;
import org.rhythmgarden.domain.port.SoundEffects;

/** Feedback jingles, rendered once and replayed. */
public final class AudioTrackSoundEffects implements SoundEffects {
    private final short[] cheer;
    private final short[] oops;
    private final short[] chime;
    private AudioTrack track;

    public AudioTrackSoundEffects(WoodSynth synth) {
        cheer = synth.jingle(0.09, 0.25, 523, 659, 784, 1047);
        oops = synth.jingle(0.14, 0.22, 196, 147);
        chime = synth.jingle(0.10, 0.25, 659, 880);
    }

    @Override
    public void cheer() {
        play(cheer);
    }

    @Override
    public void oops() {
        play(oops);
    }

    @Override
    public void chime() {
        play(chime);
    }

    private void play(short[] pcm) {
        Pcm.release(track);
        track = Pcm.track(pcm);
        track.play();
    }
}
