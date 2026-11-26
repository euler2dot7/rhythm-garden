package org.rhythmgarden.ui;

import android.view.View;

/** One page of the app, shown under a tab. */
public interface Screen {
    View view();

    /** The page became visible: start its game. */
    void show();

    /** The page is going away: stop every sound and timer. */
    void hide();
}
