package org.rhythmgarden.presentation;

import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;
import org.rhythmgarden.domain.model.TempoSwitch;
import org.rhythmgarden.domain.port.RhythmPlayer;

/** "Learn" screen: tap a block to hear what it sounds like. */
public final class LearnPresenter {

    public interface View {
        void setActive(Beat beat, boolean active);

        void popNote(Beat beat, int noteIndex);
    }

    private final View view;
    private final RhythmPlayer player;
    private final TempoSwitch tempo;

    public LearnPresenter(View view, RhythmPlayer player, TempoSwitch tempo) {
        this.view = view;
        this.player = player;
        this.tempo = tempo;
    }

    public void onBeatTapped(final Beat beat) {
        stop();
        player.play(Rhythm.of(beat), tempo.get(), false, new RhythmPlayer.Listener() {
            @Override
            public void onBeat(int beatIndex) {
                view.setActive(beat, true);
            }

            @Override
            public void onNote(int beatIndex, int noteIndex) {
                view.popNote(beat, noteIndex);
            }

            @Override
            public void onFinished() {
                view.setActive(beat, false);
            }
        });
    }

    public void stop() {
        player.stop();
        for (Beat beat : Beat.values()) view.setActive(beat, false);
    }
}
