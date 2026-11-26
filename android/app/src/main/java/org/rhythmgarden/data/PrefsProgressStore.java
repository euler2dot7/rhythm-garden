package org.rhythmgarden.data;

import android.content.Context;
import android.content.SharedPreferences;
import org.rhythmgarden.domain.port.ProgressStore;

/** Stores progress in the app's private preferences; nothing leaves the device. */
public final class PrefsProgressStore implements ProgressStore {
    private static final String FILE = "progress";
    private static final String STARS = "stars";

    private final SharedPreferences preferences;

    public PrefsProgressStore(Context context) {
        preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    @Override
    public int loadStars() {
        return preferences.getInt(STARS, 0);
    }

    @Override
    public void saveStars(int stars) {
        preferences.edit().putInt(STARS, stars).apply();
    }
}
