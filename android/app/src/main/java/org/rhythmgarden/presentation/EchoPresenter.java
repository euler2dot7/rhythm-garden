package org.rhythmgarden.presentation;

import java.util.List;
import org.rhythmgarden.domain.game.EchoGame;
import org.rhythmgarden.domain.game.EchoLevel;
import org.rhythmgarden.domain.game.MatchResult;
import org.rhythmgarden.domain.game.Scoreboard;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;
import org.rhythmgarden.domain.model.TempoSwitch;
import org.rhythmgarden.domain.port.RhythmPlayer;
import org.rhythmgarden.domain.port.Scheduler;
import org.rhythmgarden.domain.port.SoundEffects;

/** "Echo" screen: a hidden rhythm plays, the player rebuilds it from memory with blocks. */
public final class EchoPresenter {

    public interface View {
        void showLevel(EchoLevel level);

        void showStars(int stars);

        /** Shows the answer row; an empty slot is {@code null}. */
        void showSlots(List<Beat> slots);

        /** Shows which blocks are right and wrong; {@code null} clears the marks. */
        void showVerdict(MatchResult result);

        /** Highlights the slot whose beat is sounding; -1 for none. */
        void showActiveSlot(int slot);

        void popSlotNote(int slot, int noteIndex);

        /** The hidden rhythm is sounding (or not). */
        void setHearing(boolean hearing);

        void celebrate();
    }

    private static final long BEFORE_HEARING_MS = 450;
    private static final long BEFORE_CHECK_MS = 350;
    private static final long BEFORE_REPLAY_MS = 600;
    private static final long SHOW_MISTAKES_MS = 1300;
    private static final long BEFORE_NEXT_ROUND_MS = 600;

    private final View view;
    private final EchoGame game;
    private final Scoreboard scoreboard;
    private final RhythmPlayer player;
    private final SoundEffects sounds;
    private final TempoSwitch tempo;
    private final Scheduler scheduler;
    /** True while an answer is being judged; the row cannot be changed then. */
    private boolean judging;

    public EchoPresenter(View view, EchoGame game, Scoreboard scoreboard, RhythmPlayer player,
            SoundEffects sounds, TempoSwitch tempo, Scheduler scheduler) {
        this.view = view;
        this.game = game;
        this.scoreboard = scoreboard;
        this.player = player;
        this.sounds = sounds;
        this.tempo = tempo;
        this.scheduler = scheduler;
    }

    public void start() {
        view.showLevel(game.level());
        view.showStars(scoreboard.stars());
        if (game.target() == null || game.answer().isFull()) {
            newRound();
            return;
        }
        // Coming back to a half-built answer: carry on where the player left off.
        judging = false;
        showAnswer(null);
        scheduler.after(BEFORE_HEARING_MS, this::hear);
    }

    public void stop() {
        scheduler.cancelAll();
        silence();
    }

    public void onLevelChosen(EchoLevel level) {
        stop();
        game.setLevel(level);
        view.showLevel(level);
        newRound();
    }

    public void onHearPressed() {
        if (judging) return;
        scheduler.cancelAll();
        hear();
    }

    public void onPaletteTapped(final Beat beat) {
        if (judging) return;
        final int slot = game.answer().place(beat);
        if (slot < 0) return;
        scheduler.cancelAll();
        silence();
        showAnswer(null);
        final boolean complete = game.answer().isFull();
        if (complete) judging = true;
        // Let the player hear the block they just placed, then judge a full row.
        player.play(Rhythm.of(beat), tempo.get(), false, new SlotPlayback() {
            @Override
            public void onBeat(int beatIndex) {
                view.showActiveSlot(slot);
            }

            @Override
            public void onNote(int beatIndex, int noteIndex) {
                view.popSlotNote(slot, noteIndex);
            }

            @Override
            public void onFinished() {
                view.showActiveSlot(-1);
                if (complete) scheduler.after(BEFORE_CHECK_MS, EchoPresenter.this::judge);
            }
        });
    }

    public void onSlotTapped(int slot) {
        if (judging) return;
        game.answer().clear(slot);
        showAnswer(null);
    }

    private void newRound() {
        judging = false;
        game.nextTarget();
        showAnswer(null);
        scheduler.after(BEFORE_HEARING_MS, this::hear);
    }

    private void hear() {
        view.setHearing(true);
        // The slots light up in turn, so the player can tell which beat is which.
        player.play(game.target(), tempo.get(), false, new SlotPlayback() {
            @Override
            public void onNote(int beatIndex, int noteIndex) {
            }

            @Override
            public void onFinished() {
                view.showActiveSlot(-1);
                view.setHearing(false);
            }
        });
    }

    private void judge() {
        final MatchResult result = game.check();
        view.showVerdict(result);
        if (result.allCorrect()) {
            scoreboard.award();
            view.showStars(scoreboard.stars());
            view.celebrate();
            sounds.cheer();
            scheduler.after(BEFORE_REPLAY_MS, this::replayAnswer);
            return;
        }
        sounds.oops();
        scheduler.after(SHOW_MISTAKES_MS, () -> {
            game.removeWrong(result);
            judging = false;
            showAnswer(null);
            hear();
        });
    }

    /** Plays the finished answer once more with its notes dancing, then moves on. */
    private void replayAnswer() {
        player.play(game.target(), tempo.get(), false, new SlotPlayback() {
            @Override
            public void onFinished() {
                view.showActiveSlot(-1);
                scheduler.after(BEFORE_NEXT_ROUND_MS, () -> {
                    if (game.promoteIfReady()) view.showLevel(game.level());
                    newRound();
                });
            }
        });
    }

    private void showAnswer(MatchResult verdict) {
        view.showSlots(game.answer().slots());
        view.showVerdict(verdict);
    }

    private void silence() {
        player.stop();
        view.setHearing(false);
        view.showActiveSlot(-1);
    }

    /** Playback shown on the answer row: each beat lights its own slot. */
    private abstract class SlotPlayback implements RhythmPlayer.Listener {
        @Override
        public void onBeat(int beatIndex) {
            view.showActiveSlot(beatIndex);
        }

        @Override
        public void onNote(int beatIndex, int noteIndex) {
            view.popSlotNote(beatIndex, noteIndex);
        }
    }
}
