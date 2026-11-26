package org.rhythmgarden.ui.draw;

import java.util.EnumMap;
import java.util.Map;
import org.rhythmgarden.domain.model.Beat;

/** Hands out the picture for each kind of beat. Add a beat: add one line here. */
public final class BeatArts {
    private static final Map<Beat, BeatArt> ARTS = new EnumMap<>(Beat.class);

    static {
        ARTS.put(Beat.TA, new NoteArt(13.5f, 0, 54f));
        ARTS.put(Beat.TI_TI, new NoteArt(12f, 1, 33f, 79f));
        ARTS.put(Beat.TIRI_TIRI, new NoteArt(10.5f, 2, 15f, 41f, 67f, 93f));
        ARTS.put(Beat.SH, new RestArt());
    }

    private BeatArts() {
    }

    public static BeatArt of(Beat beat) {
        return ARTS.get(beat);
    }
}
