package org.rhythmgarden.ui;

import android.os.Handler;
import android.os.Looper;
import org.rhythmgarden.domain.port.Scheduler;

/** Runs delayed tasks on the main thread. */
public final class HandlerScheduler implements Scheduler {
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public void after(long millis, Runnable task) {
        handler.postDelayed(task, millis);
    }

    @Override
    public void cancelAll() {
        handler.removeCallbacksAndMessages(null);
    }
}
