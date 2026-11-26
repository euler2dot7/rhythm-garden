package org.rhythmgarden.ui.screen;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import org.rhythmgarden.R;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.port.ClapRecorder;
import org.rhythmgarden.presentation.CreatePresenter;
import org.rhythmgarden.ui.Screen;
import org.rhythmgarden.ui.draw.Palette;
import org.rhythmgarden.ui.draw.Ui;
import org.rhythmgarden.ui.widget.BeadsView;
import org.rhythmgarden.ui.widget.BeatRow;
import org.rhythmgarden.ui.widget.BeatView;
import org.rhythmgarden.ui.widget.IconButton;

/** A tray of slots to fill, round wooden controls, and a palette of blocks. */
public final class CreateScreen implements Screen, CreatePresenter.View {
    private static final int SLOTS_PER_ROW = 4;

    private final Context context;
    private final LinearLayout root;
    private final LinearLayout slotRows;
    private final List<BeatView> slots = new ArrayList<>();
    private final IconButton play, loop, length, mic;
    private final BeadsView countIn;
    private final TextView note;
    private CreatePresenter presenter;

    public CreateScreen(Context context) {
        this.context = context;
        boolean narrow = context.getResources().getConfiguration().screenWidthDp < 480;
        int small = narrow ? 46 : 60, big = narrow ? 60 : 78;

        slotRows = Ui.column(context);

        IconButton clear = button(small, R.drawable.ic_trash, R.string.cd_clear);
        clear.setOnClickListener(v -> presenter.onClearPressed());
        IconButton surprise = button(small, R.drawable.ic_dice, R.string.cd_surprise);
        surprise.setOnClickListener(v -> presenter.onSurprisePressed());
        play = button(big, R.drawable.ic_play, R.string.cd_play).tone(IconButton.Tone.GREEN);
        play.setOnClickListener(v -> presenter.onPlayPressed());
        loop = button(small, R.drawable.ic_loop, R.string.cd_loop);
        loop.setOnClickListener(v -> presenter.onLoopPressed());
        length = new IconButton(context, small, null, "4");
        length.setContentDescription(context.getString(R.string.cd_length));
        length.setOnClickListener(v -> presenter.onLengthPressed());
        mic = button(small, R.drawable.ic_mic, R.string.cd_mic).tone(IconButton.Tone.CORAL);
        mic.setOnClickListener(v -> presenter.onMicPressed());

        countIn = new BeadsView(context, ClapRecorder.COUNT_IN);

        BeatRow palette = new BeatRow(context);
        palette.setMaxCellDp(150);
        for (final Beat beat : Beat.values()) {
            BeatView block = new BeatView(context);
            block.setBeat(beat);
            block.setContentDescription(BeatNames.of(context, beat));
            block.makeButton(v -> presenter.onPaletteTapped(beat));
            palette.addView(block);
        }

        note = new TextView(context);
        note.setText(R.string.mic_blocked);
        note.setTextColor(Palette.CREAM);
        note.setGravity(Gravity.CENTER);
        note.setVisibility(View.GONE);

        boolean portrait = Ui.isPortrait(context);
        LinearLayout blocks = Ui.column(context);
        Ui.addStretch(blocks, slotRows, 3);
        if (portrait) {
            // Upright: controls sit in one line between the row and the palette.
            LinearLayout controls = Ui.row(context);
            for (IconButton b : new IconButton[]{clear, surprise, play, loop, length, mic}) Ui.add(controls, b, 3);
            Ui.add(blocks, controls, 2);
            Ui.add(blocks, countIn, 0);
        }
        Ui.addStretch(blocks, palette, 2);
        Ui.addWide(blocks, note);

        if (portrait) {
            root = blocks;
        } else {
            // Sideways (tablets, TVs): controls move to a side column so blocks keep their height.
            LinearLayout side = Ui.column(context);
            side.setGravity(Gravity.CENTER);
            Ui.add(side, play, 4);
            Ui.add(side, pair(loop, mic), 0);
            Ui.add(side, pair(clear, surprise), 0);
            Ui.add(side, length, 4);
            Ui.add(side, countIn, 2);
            root = Ui.row(context);
            Ui.addStretch(root, blocks, 1);
            root.addView(side, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT));
        }
    }

    private LinearLayout pair(View first, View second) {
        LinearLayout row = Ui.row(context);
        Ui.add(row, first, 4);
        Ui.add(row, second, 4);
        return row;
    }

    private IconButton button(int sizeDp, int icon, int description) {
        IconButton button = IconButton.of(context, sizeDp, icon);
        button.setContentDescription(context.getString(description));
        return button;
    }

    public void bind(CreatePresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public View view() {
        return root;
    }

    @Override
    public void show() {
        presenter.start();
    }

    @Override
    public void hide() {
        presenter.stop();
    }

    @Override
    public void showSlots(List<Beat> beats) {
        if (slots.size() != beats.size()) buildSlots(beats.size());
        for (int i = 0; i < beats.size(); i++) {
            slots.get(i).setBeat(beats.get(i));
            slots.get(i).setContentDescription(BeatNames.of(context, beats.get(i)));
        }
        length.setLabel(String.valueOf(beats.size()));
    }

    private void buildSlots(int count) {
        slotRows.removeAllViews();
        slots.clear();
        BeatRow row = null;
        for (int i = 0; i < count; i++) {
            if (i % SLOTS_PER_ROW == 0) {
                row = new BeatRow(context);
                row.setTray(true);
                row.setMaxCellDp(220);
                Ui.addStretch(slotRows, row, 1);
            }
            final int slot = i;
            BeatView view = new BeatView(context);
            view.makeButton(v -> presenter.onSlotTapped(slot));
            row.addView(view);
            slots.add(view);
        }
    }

    @Override
    public void showActiveSlot(int slot) {
        for (int i = 0; i < slots.size(); i++) slots.get(i).setActive(i == slot);
    }

    @Override
    public void popSlotNote(int slot, int noteIndex) {
        if (slot < slots.size()) slots.get(slot).popNote(noteIndex);
    }

    @Override
    public void setPlaying(boolean playing) {
        play.setIcon(playing ? R.drawable.ic_stop : R.drawable.ic_play);
    }

    @Override
    public void setLooping(boolean looping) {
        loop.setChecked(looping);
    }

    @Override
    public void setRecording(boolean recording) {
        mic.setTone(recording ? IconButton.Tone.RED : IconButton.Tone.CORAL);
    }

    @Override
    public void showCountIn(int step) {
        countIn.showFirst(step);
    }

    @Override
    public void setMicVisible(boolean visible) {
        mic.setVisibility(visible ? View.VISIBLE : View.GONE);
        countIn.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    @Override
    public void showRowFull() {
        slotRows.animate().cancel();
        slotRows.setTranslationX(Ui.dp(context, 10));
        slotRows.animate().translationX(0).setDuration(250).start();
    }

    @Override
    public void showClapHeard() {
        mic.bump();
    }

    @Override
    public void showMicBlocked(boolean blocked) {
        note.setVisibility(blocked ? View.VISIBLE : View.GONE);
    }
}
