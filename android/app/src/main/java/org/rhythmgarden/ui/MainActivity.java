package org.rhythmgarden.ui;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;
import java.util.ArrayList;
import java.util.List;
import org.rhythmgarden.R;
import org.rhythmgarden.app.App;
import org.rhythmgarden.app.AppContainer;
import org.rhythmgarden.domain.model.Tempo;
import org.rhythmgarden.domain.port.MicAccess;
import org.rhythmgarden.presentation.ClapPresenter;
import org.rhythmgarden.presentation.CreatePresenter;
import org.rhythmgarden.presentation.EchoPresenter;
import org.rhythmgarden.presentation.LearnPresenter;
import org.rhythmgarden.presentation.ListenPresenter;
import org.rhythmgarden.ui.draw.FeltDrawable;
import org.rhythmgarden.ui.draw.Ui;
import org.rhythmgarden.ui.screen.ClapScreen;
import org.rhythmgarden.ui.screen.CreateScreen;
import org.rhythmgarden.ui.screen.EchoScreen;
import org.rhythmgarden.ui.screen.LearnScreen;
import org.rhythmgarden.ui.screen.ListenScreen;
import org.rhythmgarden.ui.widget.ConfettiView;
import org.rhythmgarden.ui.widget.IconButton;

/**
 * The only activity: a bar of tabs on top, the chosen screen below. It also
 * builds each screen together with its presenter, and answers for microphone
 * permission. Works with touch and with a TV remote.
 */
public final class MainActivity extends Activity implements MicAccess, Celebration {
    private static final String STATE_TAB = "tab";
    private static final int MIC_REQUEST = 1;
    /** On a TV, Back must be pressed twice within this time to leave. */
    private static final long EXIT_WINDOW_MS = 2500;
    private static final int LEARN = 0, LISTEN = 1, CREATE = 2, CLAP = 3, ECHO = 4;

    private AppContainer app;
    private FrameLayout content;
    private ConfettiView confetti;
    private IconButton tempoButton;
    private final List<IconButton> tabs = new ArrayList<>();
    private final Screen[] screens = new Screen[5];
    private Screen current;
    private int currentTab = -1;
    private boolean paused;
    private boolean tv;
    private long lastBackPress;
    private MicAccess.Callback pendingMicCallback;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        app = ((App) getApplication()).container();
        boolean roomy = getResources().getConfiguration().screenWidthDp >= 600;
        tv = getPackageManager().hasSystemFeature(PackageManager.FEATURE_LEANBACK);
        if (tv && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::onTvBack);
        }

        LinearLayout bar = Ui.row(this);
        addTab(bar, LEARN, R.drawable.ic_eye, R.string.tab_learn, roomy);
        addTab(bar, LISTEN, R.drawable.ic_ear, R.string.tab_listen, roomy);
        addTab(bar, ECHO, R.drawable.ic_echo, R.string.tab_echo, roomy);
        addTab(bar, CREATE, R.drawable.ic_blocks, R.string.tab_create, roomy);
        if (isAvailable()) addTab(bar, CLAP, R.drawable.ic_mic, R.string.tab_clap, roomy);
        tempoButton = IconButton.of(this, roomy ? 56 : 48, R.drawable.ic_turtle);
        tempoButton.setContentDescription(getString(R.string.cd_tempo));
        tempoButton.setOnClickListener(v -> showTempo(app.tempo.toggle()));
        Ui.add(bar, tempoButton, 4);
        showTempo(app.tempo.get());
        keepSidewaysFocusInside(bar);

        content = new FrameLayout(this);
        int gutter = Ui.dp(this, 10);
        content.setPadding(gutter, 0, gutter, gutter);

        final LinearLayout root = Ui.column(this);
        Ui.addWide(root, bar);
        Ui.addStretch(root, content, 1);

        confetti = new ConfettiView(this);
        FrameLayout frame = new FrameLayout(this);
        frame.setBackground(new FeltDrawable(getResources().getDisplayMetrics().density));
        frame.addView(root, match());
        frame.addView(confetti, match());
        setContentView(frame);
        keepClearOfScreenEdges(root);

        select(saved == null ? LEARN : saved.getInt(STATE_TAB, LEARN));
        for (IconButton button : tabs) if ((int) button.getTag() == currentTab) button.requestFocus();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt(STATE_TAB, currentTab);
    }

    @Override
    protected void onPause() {
        super.onPause();
        paused = true;
        if (current != null) current.hide(); // never keep making sound in the background
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (paused && current != null) current.show();
        paused = false;
    }

    // ---- leaving the app on a TV ----

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (tv) onTvBack();
        else super.onBackPressed();
    }

    /**
     * A remote's Back key is easy for a child to hit by accident, so on a TV
     * the first press only shows a hint and a second press soon after leaves.
     */
    private void onTvBack() {
        long now = SystemClock.uptimeMillis();
        if (now - lastBackPress < EXIT_WINDOW_MS) {
            finish();
            return;
        }
        lastBackPress = now;
        Toast.makeText(this, R.string.back_again_to_exit, Toast.LENGTH_SHORT).show();
    }

    // ---- tabs ----

    private void addTab(LinearLayout bar, final int tab, int icon, int label, boolean withLabel) {
        IconButton button = new IconButton(this, withLabel ? 56 : 48, getDrawable(icon),
                withLabel ? getString(label) : null);
        button.setContentDescription(getString(label));
        button.setTag(tab);
        button.setOnClickListener(v -> select(tab));
        tabs.add(button);
        Ui.add(bar, button, 4);
    }

    private void select(int tab) {
        if (tab == CLAP && !isAvailable()) tab = LEARN;
        if (tab == currentTab) return;
        if (current != null) current.hide();
        currentTab = tab;
        if (screens[tab] == null) screens[tab] = createScreen(tab);
        current = screens[tab];
        content.removeAllViews();
        content.addView(current.view(), match());
        for (IconButton button : tabs) button.setChecked((int) button.getTag() == tab);
        current.show();
    }

    /** Builds a screen and the presenter that drives it. */
    private Screen createScreen(int tab) {
        switch (tab) {
            case LISTEN: {
                ListenScreen screen = new ListenScreen(this, this);
                screen.bind(new ListenPresenter(screen, app.quizGame, app.scoreboard, app.player,
                        app.sounds, app.tempo, new HandlerScheduler()));
                return screen;
            }
            case ECHO: {
                EchoScreen screen = new EchoScreen(this, this);
                screen.bind(new EchoPresenter(screen, app.echoGame, app.scoreboard, app.player,
                        app.sounds, app.tempo, new HandlerScheduler()));
                return screen;
            }
            case CREATE: {
                CreateScreen screen = new CreateScreen(this);
                screen.bind(new CreatePresenter(screen, app.composition, app.generator, app.player,
                        app.recorder, this, app.sounds, app.tempo));
                return screen;
            }
            case CLAP: {
                ClapScreen screen = new ClapScreen(this, this);
                screen.bind(new ClapPresenter(screen, app.clapGame, app.scoreboard, app.player,
                        app.recorder, this, app.sounds, app.tempo, new HandlerScheduler()));
                return screen;
            }
            default: {
                LearnScreen screen = new LearnScreen(this);
                screen.bind(new LearnPresenter(screen, app.player, app.tempo));
                return screen;
            }
        }
    }

    private void showTempo(Tempo tempo) {
        tempoButton.setIcon(tempo == Tempo.SLOW ? R.drawable.ic_turtle : R.drawable.ic_rabbit);
    }

    // ---- Celebration ----

    @Override
    public void celebrate() {
        confetti.burst();
    }

    // ---- MicAccess ----

    /**
     * Many TVs have a microphone but do not declare the "microphone" feature,
     * so the audio system is also asked which sound inputs really exist.
     */
    @Override
    public boolean isAvailable() {
        if (getPackageManager().hasSystemFeature(PackageManager.FEATURE_MICROPHONE)) return true;
        AudioManager audio = getSystemService(AudioManager.class);
        for (AudioDeviceInfo input : audio.getDevices(AudioManager.GET_DEVICES_INPUTS)) {
            switch (input.getType()) {
                case AudioDeviceInfo.TYPE_BUILTIN_MIC:
                case AudioDeviceInfo.TYPE_WIRED_HEADSET:
                case AudioDeviceInfo.TYPE_USB_DEVICE:
                case AudioDeviceInfo.TYPE_USB_HEADSET:
                case AudioDeviceInfo.TYPE_BLUETOOTH_SCO:
                    return true;
                default:
                    break;
            }
        }
        return false;
    }

    @Override
    public void request(MicAccess.Callback callback) {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            callback.onResult(true);
            return;
        }
        pendingMicCallback = callback;
        requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, MIC_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        if (requestCode != MIC_REQUEST || pendingMicCallback == null) return;
        MicAccess.Callback callback = pendingMicCallback;
        pendingMicCallback = null;
        callback.onResult(results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED);
    }

    // ---- layout details ----

    /** With a TV remote, LEFT and RIGHT at the ends of the tab bar stay on the bar. */
    private static void keepSidewaysFocusInside(LinearLayout bar) {
        for (int i = 0; i < bar.getChildCount(); i++) bar.getChildAt(i).setId(android.view.View.generateViewId());
        android.view.View first = bar.getChildAt(0), last = bar.getChildAt(bar.getChildCount() - 1);
        first.setNextFocusLeftId(first.getId());
        last.setNextFocusRightId(last.getId());
    }

    private static FrameLayout.LayoutParams match() {
        return new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /** Pads the content away from status bars, notches, and the cut-off edge of TV screens. */
    @SuppressWarnings("deprecation")
    private void keepClearOfScreenEdges(final LinearLayout root) {
        final int side = Ui.dp(this, tv ? 32 : 0), top = Ui.dp(this, tv ? 18 : 4);
        root.setPadding(side, top, side, top);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int left, up, right, down;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                left = bars.left;
                up = bars.top;
                right = bars.right;
                down = bars.bottom;
            } else {
                left = insets.getSystemWindowInsetLeft();
                up = insets.getSystemWindowInsetTop();
                right = insets.getSystemWindowInsetRight();
                down = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(side + left, top + up, side + right, top + down);
            return insets;
        });
    }
}
