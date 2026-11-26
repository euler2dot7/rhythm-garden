package org.rhythmgarden.domain.port;

/** Whether the device has a microphone and whether the player lets us use it. */
public interface MicAccess {

    interface Callback {
        void onResult(boolean granted);
    }

    /** False on devices without a microphone (many TVs). */
    boolean isAvailable();

    /** Asks for permission if needed; answers immediately when it is already given. */
    void request(Callback callback);
}
