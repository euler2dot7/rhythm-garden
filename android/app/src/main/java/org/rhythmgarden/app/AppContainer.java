package org.rhythmgarden.app;

import android.content.Context;
import java.util.Random;
import org.rhythmgarden.audio.AudioTrackRhythmPlayer;
import org.rhythmgarden.audio.AudioTrackSoundEffects;
import org.rhythmgarden.audio.MicClapRecorder;
import org.rhythmgarden.audio.WoodSynth;
import org.rhythmgarden.data.PrefsProgressStore;
import org.rhythmgarden.domain.game.ClapGame;
import org.rhythmgarden.domain.game.Composition;
import org.rhythmgarden.domain.game.EchoGame;
import org.rhythmgarden.domain.game.QuizGame;
import org.rhythmgarden.domain.game.RandomRhythmGenerator;
import org.rhythmgarden.domain.game.RhythmGenerator;
import org.rhythmgarden.domain.game.Scoreboard;
import org.rhythmgarden.domain.hearing.ClapTranscriber;
import org.rhythmgarden.domain.model.TempoSwitch;
import org.rhythmgarden.domain.port.ClapRecorder;
import org.rhythmgarden.domain.port.RhythmPlayer;
import org.rhythmgarden.domain.port.SoundEffects;

/**
 * Composition root: the one place that knows which concrete class stands
 * behind each interface. Everything else receives its collaborators through
 * constructors. Lives as long as the app process, so games survive rotation.
 */
public final class AppContainer {
    public final TempoSwitch tempo = new TempoSwitch();
    public final RhythmGenerator generator;
    public final RhythmPlayer player;
    public final SoundEffects sounds;
    public final ClapRecorder recorder;
    public final Scoreboard scoreboard;
    public final QuizGame quizGame;
    public final ClapGame clapGame;
    public final EchoGame echoGame;
    public final Composition composition = new Composition();

    AppContainer(Context context) {
        Random random = new Random();
        WoodSynth synth = new WoodSynth();
        generator = new RandomRhythmGenerator(random);
        player = new AudioTrackRhythmPlayer(synth);
        sounds = new AudioTrackSoundEffects(synth);
        recorder = new MicClapRecorder(synth, new ClapTranscriber());
        scoreboard = new Scoreboard(new PrefsProgressStore(context));
        quizGame = new QuizGame(generator, random);
        clapGame = new ClapGame(generator);
        echoGame = new EchoGame(generator);
    }
}
