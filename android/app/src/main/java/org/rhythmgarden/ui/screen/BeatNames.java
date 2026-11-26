package org.rhythmgarden.ui.screen;

import android.content.Context;
import org.rhythmgarden.R;
import org.rhythmgarden.domain.model.Beat;

/** The syllable said for each beat, in the user's language. */
final class BeatNames {
    private BeatNames() {
    }

    static String of(Context context, Beat beat) {
        if (beat == null) return context.getString(R.string.cd_empty);
        switch (beat) {
            case TA:
                return context.getString(R.string.say_ta);
            case TI_TI:
                return context.getString(R.string.say_ti_ti);
            case TIRI_TIRI:
                return context.getString(R.string.say_tiri_tiri);
            default:
                return context.getString(R.string.say_sh);
        }
    }
}
