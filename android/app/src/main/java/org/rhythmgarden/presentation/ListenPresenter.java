package org.rhythmgarden.presentation;

import java.util.List;
import org.rhythmgarden.domain.game.QuizGame;
import org.rhythmgarden.domain.game.QuizLevel;
import org.rhythmgarden.domain.game.QuizRound;
import org.rhythmgarden.domain.game.Scoreboard;
import org.rhythmgarden.domain.model.Rhythm;
import org.rhythmgarden.domain.model.TempoSwitch;
import org.rhythmgarden.domain.port.RhythmPlayer;
import org.rhythmgarden.domain.port.Scheduler;
import org.rhythmgarden.domain.port.SoundEffects;

/** "Listen" screen: a rhythm plays, the player picks the picture that matches. */
public final class ListenPresenter {

    public interface View {
        void showLevel(QuizLevel level);

        void showStars(int stars);

        /** Shows a fresh set of choices and {@code beats} beat counters. */
        void showRound(List<Rhythm> options, int beats);

        /** The rhythm is sounding (or not). */
        void setHearing(boolean hearing);

        /** Lights the counter of the beat being heard; -1 for none. */
        void showHeardBeat(int beatIndex);

        void markOption(int option, boolean right);

        /** Highlights one beat of an option while it is replayed; -1 for none. */
        void showOptionBeat(int option, int beatIndex);

        void popOptionNote(int option, int beatIndex, int noteIndex);

        void celebrate();
    }

    private static final long BEFORE_FIRST_HEARING_MS = 450;
    private static final long BEFORE_REPLAY_ON_PICTURE_MS = 600;
    private static final long BEFORE_NEXT_ROUND_MS = 500;
    private static final long BEFORE_RETRY_MS = 800;

    private final View view;
    private final QuizGame game;
    private final Scoreboard scoreboard;
    private final RhythmPlayer player;
    private final SoundEffects sounds;
    private final TempoSwitch tempo;
    private final Scheduler scheduler;
    private QuizRound round;
    private boolean answered;

    public ListenPresenter(View view, QuizGame game, Scoreboard scoreboard, RhythmPlayer player,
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
        newRound();
    }

    public void stop() {
        scheduler.cancelAll();
        silence();
    }

    public void onLevelChosen(QuizLevel level) {
        stop();
        game.setLevel(level);
        view.showLevel(level);
        newRound();
    }

    public void onHearPressed() {
        if (!answered && round != null) hear();
    }

    public void onOptionChosen(final int option) {
        if (answered || round == null) return;
        scheduler.cancelAll();
        silence();
        if (game.answer(round.options().get(option))) {
            answered = true;
            scoreboard.award();
            view.showStars(scoreboard.stars());
            view.markOption(option, true);
            view.celebrate();
            sounds.cheer();
            // Play it once more on the winning picture, so sound and notes connect.
            scheduler.after(BEFORE_REPLAY_ON_PICTURE_MS, () -> replayOn(option));
        } else {
            view.markOption(option, false);
            sounds.oops();
            scheduler.after(BEFORE_RETRY_MS, this::hear);
        }
    }

    private void newRound() {
        answered = false;
        round = game.nextRound();
        view.showRound(round.options(), round.target().size());
        scheduler.after(BEFORE_FIRST_HEARING_MS, this::hear);
    }

    private void hear() {
        view.setHearing(true);
        player.play(round.target(), tempo.get(), false, new RhythmPlayer.Listener() {
            @Override
            public void onBeat(int beatIndex) {
                view.showHeardBeat(beatIndex);
            }

            @Override
            public void onNote(int beatIndex, int noteIndex) {
            }

            @Override
            public void onFinished() {
                view.showHeardBeat(-1);
                view.setHearing(false);
            }
        });
    }

    private void replayOn(final int option) {
        player.play(round.target(), tempo.get(), false, new RhythmPlayer.Listener() {
            @Override
            public void onBeat(int beatIndex) {
                view.showOptionBeat(option, beatIndex);
            }

            @Override
            public void onNote(int beatIndex, int noteIndex) {
                view.popOptionNote(option, beatIndex, noteIndex);
            }

            @Override
            public void onFinished() {
                view.showOptionBeat(option, -1);
                scheduler.after(BEFORE_NEXT_ROUND_MS, ListenPresenter.this::advance);
            }
        });
    }

    private void advance() {
        if (game.promoteIfReady()) view.showLevel(game.level());
        newRound();
    }

    private void silence() {
        player.stop();
        view.setHearing(false);
        view.showHeardBeat(-1);
    }
}
