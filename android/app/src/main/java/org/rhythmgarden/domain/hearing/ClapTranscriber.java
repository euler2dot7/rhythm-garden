package org.rhythmgarden.domain.hearing;

import java.util.List;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;

/**
 * Turns clap times into a rhythm. A beat is named by how many claps fell in
 * it (none = sh, one = ta, two = ti-ti, more = tiri-tiri), which is far more
 * forgiving for small hands than judging exact timing.
 */
public final class ClapTranscriber {
    /**
     * A clap up to this many seconds before a beat still belongs to that beat.
     * Everything after it, until the same point before the next beat, is "late
     * but still this beat": children lag far more often than they rush.
     */
    public static final double EARLY_SECONDS = 0.13;

    /**
     * @param clapTimes   when each clap happened, in seconds
     * @param firstBeat   when the first listened beat started, same clock
     * @param beatSeconds length of one beat
     * @param beats       number of beats listened to
     */
    public Transcription transcribe(List<Double> clapTimes, double firstBeat, double beatSeconds, int beats) {
        int[] counts = new int[beats];
        int inside = 0;
        for (double time : clapTimes) {
            int index = (int) Math.floor((time - firstBeat + EARLY_SECONDS) / beatSeconds);
            if (index >= 0 && index < beats) {
                counts[index]++;
                inside++;
            }
        }
        Beat[] heard = new Beat[beats];
        for (int i = 0; i < beats; i++) heard[i] = Beat.fromNoteCount(counts[i]);
        return new Transcription(Rhythm.of(heard), inside);
    }
}
