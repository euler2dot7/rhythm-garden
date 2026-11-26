package org.rhythmgarden.domain.port;

/** Runs small tasks a little later, so game flow can pause between steps. */
public interface Scheduler {
    void after(long millis, Runnable task);

    /** Forgets every task that has not run yet. */
    void cancelAll();
}
