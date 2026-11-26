package org.rhythmgarden.presentation;

import java.util.Arrays;
import java.util.List;
import org.rhythmgarden.domain.game.Composition;
import org.rhythmgarden.domain.game.RhythmGenerator;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;
import org.rhythmgarden.domain.model.TempoSwitch;
import org.rhythmgarden.domain.port.ClapRecorder;
import org.rhythmgarden.domain.port.MicAccess;
import org.rhythmgarden.domain.port.RhythmPlayer;
import org.rhythmgarden.domain.port.SoundEffects;

/** "Create" screen: build a rhythm from blocks, or clap one in, and play it. */
public final class CreatePresenter {

    public interface View {
        /** Shows the row; an empty slot is {@code null}. */
        void showSlots(List<Beat> slots);

        /** Highlights the slot that is sounding; -1 for none. */
        void showActiveSlot(int slot);

        void popSlotNote(int slot, int noteIndex);

        void setPlaying(boolean playing);

        void setLooping(boolean looping);

        void setRecording(boolean recording);

        /** Count-in before clapping: {@code step} of ClapRecorder.COUNT_IN, 0 for none. */
        void showCountIn(int step);

        void setMicVisible(boolean visible);

        /** The row is full: nothing more fits. */
        void showRowFull();

        void showClapHeard();

        void showMicBlocked(boolean blocked);
    }

    private static final List<Beat> ALL_BEATS = Arrays.asList(Beat.values());

    private final View view;
    private final Composition composition;
    private final RhythmGenerator generator;
    private final RhythmPlayer player;
    private final ClapRecorder recorder;
    private final MicAccess mic;
    private final SoundEffects sounds;
    private final TempoSwitch tempo;
    private boolean playing;
    private boolean looping;
    private boolean recording;

    public CreatePresenter(View view, Composition composition, RhythmGenerator generator,
            RhythmPlayer player, ClapRecorder recorder, MicAccess mic, SoundEffects sounds,
            TempoSwitch tempo) {
        this.view = view;
        this.composition = composition;
        this.generator = generator;
        this.player = player;
        this.recorder = recorder;
        this.mic = mic;
        this.sounds = sounds;
        this.tempo = tempo;
    }

    public void start() {
        view.setMicVisible(mic.isAvailable());
        view.setLooping(looping);
        view.showSlots(composition.slots());
    }

    public void stop() {
        halt();
    }

    public void onPaletteTapped(final Beat beat) {
        final int slot = composition.place(beat);
        if (slot < 0) {
            view.showRowFull();
            return;
        }
        halt();
        view.showSlots(composition.slots());
        // Let the player hear the block they just placed.
        player.play(Rhythm.of(beat), tempo.get(), false, new SlotListener(slot) {
            @Override
            public void onFinished() {
                view.showActiveSlot(-1);
            }
        });
    }

    public void onSlotTapped(int slot) {
        halt();
        composition.clear(slot);
        view.showSlots(composition.slots());
    }

    public void onPlayPressed() {
        if (playing) halt();
        else play();
    }

    public void onLoopPressed() {
        looping = !looping;
        view.setLooping(looping);
        if (playing) play();
    }

    public void onClearPressed() {
        halt();
        composition.clearAll();
        view.showSlots(composition.slots());
    }

    public void onSurprisePressed() {
        Rhythm surprise;
        do {
            surprise = generator.generate(composition.size(), ALL_BEATS);
        } while (surprise.isSilent());
        composition.fill(surprise);
        view.showSlots(composition.slots());
        play();
    }

    public void onLengthPressed() {
        halt();
        composition.toggleLength();
        view.showSlots(composition.slots());
    }

    public void onMicPressed() {
        if (recording) {
            halt();
            return;
        }
        mic.request(granted -> {
            view.showMicBlocked(!granted);
            if (granted) listen();
        });
    }

    private void play() {
        halt();
        playing = true;
        view.setPlaying(true);
        player.play(composition.toRhythm(), tempo.get(), looping, new SlotListener(0) {
            @Override
            public void onBeat(int beatIndex) {
                view.showActiveSlot(beatIndex);
            }

            @Override
            public void onNote(int beatIndex, int noteIndex) {
                view.popSlotNote(beatIndex, noteIndex);
            }

            @Override
            public void onFinished() {
                playing = false;
                view.setPlaying(false);
                view.showActiveSlot(-1);
            }
        });
    }

    private void listen() {
        halt();
        recording = true;
        view.setRecording(true);
        recorder.record(composition.size(), tempo.get(), new ClapRecorder.Listener() {
            @Override
            public void onCountIn(int step) {
                view.showCountIn(step);
            }

            @Override
            public void onBeat(int beatIndex) {
                view.showCountIn(0);
                view.showActiveSlot(beatIndex);
            }

            @Override
            public void onClap() {
                view.showClapHeard();
            }

            @Override
            public void onLevel(float level) {
            }

            @Override
            public void onHeard(Rhythm heard, int claps) {
                halt();
                if (claps == 0) return; // nothing was clapped: keep the row as it was
                composition.fill(heard);
                view.showSlots(composition.slots());
                sounds.chime();
            }

            @Override
            public void onFailed() {
                halt();
                view.showMicBlocked(true);
            }
        });
    }

    private void halt() {
        player.stop();
        recorder.stop();
        playing = false;
        recording = false;
        view.setPlaying(false);
        view.setRecording(false);
        view.showActiveSlot(-1);
        view.showCountIn(0);
    }

    /** Listener that shows playback on one fixed slot unless overridden. */
    private abstract class SlotListener implements RhythmPlayer.Listener {
        private final int slot;

        SlotListener(int slot) {
            this.slot = slot;
        }

        @Override
        public void onBeat(int beatIndex) {
            view.showActiveSlot(slot);
        }

        @Override
        public void onNote(int beatIndex, int noteIndex) {
            view.popSlotNote(slot, noteIndex);
        }
    }
}
