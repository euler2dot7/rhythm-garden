package org.rhythmgarden.ui.screen;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.rhythmgarden.R;
import org.rhythmgarden.domain.game.EchoLevel;
import org.rhythmgarden.domain.game.MatchResult;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.presentation.EchoPresenter;
import org.rhythmgarden.ui.Celebration;
import org.rhythmgarden.ui.Screen;
import org.rhythmgarden.ui.draw.BeadsIcon;
import org.rhythmgarden.ui.draw.Palette;
import org.rhythmgarden.ui.draw.Ui;
import org.rhythmgarden.ui.widget.BeatRow;
import org.rhythmgarden.ui.widget.BeatView;
import org.rhythmgarden.ui.widget.IconButton;
import org.rhythmgarden.ui.widget.StarCounter;

/** An empty tray to rebuild the hidden rhythm in, a "hear it" button, and a palette of blocks. */
public final class EchoScreen implements Screen, EchoPresenter.View {
    private final Context context;
    private final Celebration celebration;
    private final LinearLayout root;
    private final BeatRow slotRow;
    private final List<BeatView> slots = new ArrayList<>();
    private final Map<EchoLevel, IconButton> levels = new EnumMap<>(EchoLevel.class);
    private final StarCounter stars;
    private final IconButton hear;
    private EchoPresenter presenter;

    public EchoScreen(Context context, Celebration celebration) {
        this.context = context;
        this.celebration = celebration;

        LinearLayout header = Ui.row(context);
        for (final EchoLevel level : EchoLevel.values()) {
            IconButton button = new IconButton(context, 46, BeadsIcon.plain(level.beats(), Palette.BARK), null);
            button.setContentDescription(context.getString(R.string.cd_level, level.ordinal() + 1));
            button.setOnClickListener(v -> presenter.onLevelChosen(level));
            levels.put(level, button);
            Ui.add(header, button, 4);
        }
        stars = new StarCounter(context);
        Ui.add(header, stars, 4);

        slotRow = new BeatRow(context);
        slotRow.setTray(true);
        slotRow.setMaxCellDp(220);

        hear = IconButton.of(context, 88, R.drawable.ic_speaker).tone(IconButton.Tone.GOLD);
        hear.setContentDescription(context.getString(R.string.cd_hear));
        hear.setOnClickListener(v -> presenter.onHearPressed());

        BeatRow palette = new BeatRow(context);
        palette.setMaxCellDp(150);
        for (final Beat beat : Beat.values()) {
            BeatView block = new BeatView(context);
            block.setBeat(beat);
            block.setContentDescription(BeatNames.of(context, beat));
            block.makeButton(v -> presenter.onPaletteTapped(beat));
            palette.addView(block);
        }

        LinearLayout blocks = Ui.column(context);
        if (Ui.isPortrait(context)) {
            Ui.add(blocks, header, 2);
            Ui.addStretch(blocks, slotRow, 3);
            Ui.add(blocks, hear, 6);
            Ui.addStretch(blocks, palette, 2);
            root = blocks;
        } else {
            // Sideways (tablets, TVs): controls move to a side column so blocks keep their height.
            Ui.addStretch(blocks, slotRow, 3);
            Ui.addStretch(blocks, palette, 2);
            LinearLayout side = Ui.column(context);
            side.setGravity(Gravity.CENTER);
            Ui.add(side, header, 2);
            Ui.add(side, hear, 8);
            root = Ui.row(context);
            Ui.addStretch(root, blocks, 1);
            root.addView(side, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT));
        }
    }

    public void bind(EchoPresenter presenter) {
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
    public void showLevel(EchoLevel level) {
        for (Map.Entry<EchoLevel, IconButton> entry : levels.entrySet()) {
            entry.getValue().setChecked(entry.getKey() == level);
        }
    }

    @Override
    public void showStars(int count) {
        stars.setStars(count);
    }

    @Override
    public void showSlots(List<Beat> beats) {
        if (slots.size() != beats.size()) buildSlots(beats.size());
        for (int i = 0; i < beats.size(); i++) {
            slots.get(i).setBeat(beats.get(i));
            slots.get(i).setContentDescription(BeatNames.of(context, beats.get(i)));
        }
    }

    private void buildSlots(int count) {
        boolean hadFocus = slotRow.hasFocus(); // a TV remote was on the old row
        slotRow.removeAllViews();
        slots.clear();
        for (int i = 0; i < count; i++) {
            final int slot = i;
            BeatView view = new BeatView(context);
            view.makeButton(v -> presenter.onSlotTapped(slot));
            slotRow.addView(view);
            slots.add(view);
        }
        if (hadFocus) hear.requestFocus();
    }

    @Override
    public void showVerdict(MatchResult result) {
        for (int i = 0; i < slots.size(); i++) {
            slots.get(i).setMark(result == null ? BeatView.Mark.NONE
                    : result.matches(i) ? BeatView.Mark.HIT : BeatView.Mark.MISS);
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
    public void setHearing(boolean hearing) {
        hear.setTone(hearing ? IconButton.Tone.GREEN : IconButton.Tone.GOLD);
    }

    @Override
    public void celebrate() {
        celebration.celebrate();
    }
}
