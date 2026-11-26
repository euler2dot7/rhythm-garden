package org.rhythmgarden.app;

import android.app.Application;

/** Application entry point; owns the {@link AppContainer}. */
public final class App extends Application {
    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        container = new AppContainer(this);
    }

    public AppContainer container() {
        return container;
    }
}
