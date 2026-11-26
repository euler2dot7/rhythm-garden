package org.rhythmgarden.presentation;

import org.rhythmgarden.domain.game.ClapGame;
import org.rhythmgarden.domain.game.ClapLevel;
import org.rhythmgarden.domain.game.MatchResult;
import org.rhythmgarden.domain.game.Scoreboard;
import org.rhythmgarden.domain.model.Rhythm;
import org.rhythmgarden.domain.model.TempoSwitch;
import org.rhythmgarden.domain.port.ClapRecorder;
import org.rhythmgarden.domain.port.MicAccess;
import org.rhythmgarden.domain.port.RhythmPlayer;
import org.rhythmgarden.domain.port.Scheduler;
import org.rhythmgarden.domain.port.SoundEffects;

/** "Clap" screen: a rhythm is shown, the player claps it into the microphone. */
public final class ClapPresenter {

    public interface View {
        void showLevel(ClapLevel level);

        void showStars(int stars);

        void showTarget(Rhythm target);

        /** Shows what the microphone heard and which beats match; {@code null} clears it. */
        void showHeard(Rhythm heard, MatchResult result);

        /** Highlights the target beat that is sounding or expected; -1 for none. */
        void showActiveBeat(int beatIndex);

        void popNote(int beatIndex, int noteIndex);

        void setRecording(boolean recording);

        /** Count-in before clapping: {@code step} of ClapRecorder.COUNT_IN, 0 for none. */
        void showCountIn(int step);

        void showMicLevel(float level);

        void showClapHeard();

        void showMicBlocked(boolean blocked);

        void celebrate();
    }

    private static final long BEFORE_NEXT_TARGET_MS = 2200;

    private final View view;
    private final ClapGame game;
    private final Scoreboard scoreboard;
    private final RhythmPlayer player;
    private final ClapRecorder recorder;
    private final MicAccess mic;
    private final SoundEffects sounds;
    private final TempoSwitch tempo;
    private final Scheduler scheduler;
    private boolean recording;

    public ClapPresenter(View view, ClapGame game, Scoreboard scoreboard, RhythmPlayer player,
            ClapRecorder recorder, MicAccess mic, SoundEffects sounds, TempoSwitch tempo,
            Scheduler scheduler) {
        this.view = view;
        this.game = game;
        this.scoreboard = scoreboard;
        this.player = player;
        this.recorder = recorder;
        this.mic = mic;
        this.sounds = sounds;
        this.tempo = tempo;
        this.scheduler = scheduler;
    }

    public void start() {
        view.showLevel(game.level());
        view.showStars(scoreboard.stars());
        if (game.target() == null) newTarget();
        else {
            view.showTarget(game.target());
            view.showHeard(null, null);
        }
    }

    public void stop() {
        halt();
    }

    public void onLevelChosen(ClapLevel level) {
        halt();
        game.setLevel(level);
        view.showLevel(level);
        newTarget();
    }

    public void onNextPressed() {
        halt();
        newTarget();
    }

    public void onHearPressed() {
        halt();
        player.play(game.target(), tempo.get(), false, new RhythmPlayer.Listener() {
            @Override
            public void onBeat(int beatIndex) {
                view.showActiveBeat(beatIndex);
            }

            @Override
            public void onNote(int beatIndex, int noteIndex) {
                view.popNote(beatIndex, noteIndex);
            }

            @Override
            public void onFinished() {
                view.showActiveBeat(-1);
            }
        });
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

    private void newTarget() {
        view.showTarget(game.nextTarget());
        view.showHeard(null, null);
    }

    private void listen() {
        halt();
        recording = true;
        view.setRecording(true);
        view.showHeard(null, null);
        recorder.record(game.target().size(), tempo.get(), new ClapRecorder.Listener() {
            @Override
            public void onCountIn(int step) {
                view.showCountIn(step);
            }

            @Override
            public void onBeat(int beatIndex) {
                view.showCountIn(0);
                view.showActiveBeat(beatIndex);
            }

            @Override
            public void onClap() {
                view.showClapHeard();
            }

            @Override
            public void onLevel(float level) {
                view.showMicLevel(level);
            }

            @Override
            public void onHeard(Rhythm heard, int claps) {
                halt();
                judge(heard);
            }

            @Override
            public void onFailed() {
                halt();
                view.showMicBlocked(true);
            }
        });
    }

    private void judge(Rhythm heard) {
        MatchResult result = game.judge(heard);
        view.showHeard(heard, result);
        if (!result.allCorrect()) {
            sounds.oops();
            return;
        }
        scoreboard.award();
        view.showStars(scoreboard.stars());
        view.celebrate();
        sounds.cheer();
        scheduler.after(BEFORE_NEXT_TARGET_MS, () -> {
            if (game.promoteIfReady()) view.showLevel(game.level());
            newTarget();
        });
    }

    private void halt() {
        scheduler.cancelAll();
        player.stop();
        recorder.stop();
        recording = false;
        view.setRecording(false);
        view.showActiveBeat(-1);
        view.showCountIn(0);
        view.showMicLevel(0);
    }
}
