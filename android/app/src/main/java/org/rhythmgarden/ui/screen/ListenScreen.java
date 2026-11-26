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
import org.rhythmgarden.domain.game.QuizLevel;
import org.rhythmgarden.domain.model.Rhythm;
import org.rhythmgarden.presentation.ListenPresenter;
import org.rhythmgarden.ui.Celebration;
import org.rhythmgarden.ui.Screen;
import org.rhythmgarden.ui.draw.BeadsIcon;
import org.rhythmgarden.ui.draw.Palette;
import org.rhythmgarden.ui.draw.Ui;
import org.rhythmgarden.ui.widget.BeadsView;
import org.rhythmgarden.ui.widget.BeatRow;
import org.rhythmgarden.ui.widget.BeatView;
import org.rhythmgarden.ui.widget.IconButton;
import org.rhythmgarden.ui.widget.StarCounter;

/** A big "hear it" button, beat counters, and trays of blocks to choose from. */
public final class ListenScreen implements Screen, ListenPresenter.View {
    private final Context context;
    private final Celebration celebration;
    private final LinearLayout root;
    private final LinearLayout options;
    private final IconButton hear;
    private final BeadsView beads;
    private final StarCounter stars;
    private final Map<QuizLevel, IconButton> levels = new EnumMap<>(QuizLevel.class);
    /** The tappable thing for each option, and the blocks inside it. */
    private final List<View> optionViews = new ArrayList<>();
    private final List<List<BeatView>> optionBlocks = new ArrayList<>();
    private ListenPresenter presenter;

    public ListenScreen(Context context, Celebration celebration) {
        this.context = context;
        this.celebration = celebration;
        boolean landscape = !Ui.isPortrait(context);

        LinearLayout header = Ui.row(context);
        for (final QuizLevel level : QuizLevel.values()) {
            IconButton button = new IconButton(context, 46, BeadsIcon.plain(level.beats(), Palette.BARK), null);
            button.setContentDescription(context.getString(R.string.cd_level, level.ordinal() + 1));
            button.setOnClickListener(v -> presenter.onLevelChosen(level));
            levels.put(level, button);
            Ui.add(header, button, 4);
        }
        stars = new StarCounter(context);
        Ui.add(header, stars, 4);

        hear = IconButton.of(context, 100, R.drawable.ic_speaker).tone(IconButton.Tone.GOLD);
        hear.setContentDescription(context.getString(R.string.cd_hear));
        hear.setOnClickListener(v -> presenter.onHearPressed());
        beads = new BeadsView(context, 1);

        LinearLayout side = Ui.column(context);
        side.setGravity(Gravity.CENTER);
        Ui.add(side, header, 2);
        Ui.add(side, hear, 6);
        Ui.add(side, beads, 2);

        options = Ui.column(context);
        // Side by side on wide screens (tablets, TVs), stacked on upright phones.
        root = landscape ? Ui.row(context) : Ui.column(context);
        if (landscape) {
            Ui.addStretch(root, side, 2);
            Ui.addStretch(root, options, 3);
        } else {
            Ui.addWide(root, side);
            Ui.addStretch(root, options, 1);
        }
    }

    public void bind(ListenPresenter presenter) {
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
    public void showLevel(QuizLevel level) {
        for (Map.Entry<QuizLevel, IconButton> entry : levels.entrySet()) {
            entry.getValue().setChecked(entry.getKey() == level);
        }
    }

    @Override
    public void showStars(int count) {
        stars.setStars(count);
    }

    @Override
    public void showRound(List<Rhythm> choices, int beats) {
        beads.setCount(beats);
        boolean hadFocus = options.hasFocus(); // a TV remote was on the old choices
        options.removeAllViews();
        optionViews.clear();
        optionBlocks.clear();
        if (beats == 1) showSingleBlocks(choices);
        else showTrays(choices);
        if (hadFocus) optionViews.get(0).requestFocus();
    }

    /** One-beat level: every choice is a single block, all in one row. */
    private void showSingleBlocks(List<Rhythm> choices) {
        BeatRow row = new BeatRow(context);
        row.setMaxCellDp(180);
        if (Ui.isPortrait(context)) row.setColumns(2);
        for (int i = 0; i < choices.size(); i++) {
            final int option = i;
            BeatView block = block(choices.get(i), 0);
            block.makeButton(v -> presenter.onOptionChosen(option));
            row.addView(block);
            optionViews.add(block);
            List<BeatView> single = new ArrayList<>();
            single.add(block);
            optionBlocks.add(single);
        }
        Ui.addStretch(options, row, 1);
    }

    /** Longer levels: every choice is a tray holding a row of blocks. */
    private void showTrays(List<Rhythm> choices) {
        int margin = Ui.dp(context, 4);
        for (int i = 0; i < choices.size(); i++) {
            final int option = i;
            Rhythm choice = choices.get(i);
            BeatRow tray = new BeatRow(context);
            tray.setTray(true);
            tray.setMaxCellDp(150);
            tray.setFocusable(true);
            tray.setOnClickListener(v -> presenter.onOptionChosen(option));
            StringBuilder spoken = new StringBuilder();
            List<BeatView> blocks = new ArrayList<>();
            for (int b = 0; b < choice.size(); b++) {
                BeatView block = block(choice, b);
                tray.addView(block);
                blocks.add(block);
                spoken.append(BeatNames.of(context, choice.beat(b))).append(' ');
            }
            tray.setContentDescription(spoken.toString().trim());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
            params.setMargins(0, margin, 0, margin);
            options.addView(tray, params);
            optionViews.add(tray);
            optionBlocks.add(blocks);
        }
    }

    private BeatView block(Rhythm rhythm, int beatIndex) {
        BeatView block = new BeatView(context);
        block.setBeat(rhythm.beat(beatIndex));
        block.setContentDescription(BeatNames.of(context, rhythm.beat(beatIndex)));
        return block;
    }

    @Override
    public void setHearing(boolean hearing) {
        hear.setTone(hearing ? IconButton.Tone.GREEN : IconButton.Tone.GOLD);
    }

    @Override
    public void showHeardBeat(int beatIndex) {
        beads.showOnly(beatIndex);
    }

    @Override
    public void markOption(int option, boolean right) {
        View view = optionViews.get(option);
        if (!right) {
            // Fade it and stop it answering, but leave it focusable so a TV
            // remote's focus does not jump away.
            view.setAlpha(0.3f);
            view.setOnClickListener(null);
        } else if (view instanceof BeatRow) {
            ((BeatRow) view).setGlow(true);
        } else {
            ((BeatView) view).setMark(BeatView.Mark.HIT);
        }
    }

    @Override
    public void showOptionBeat(int option, int beatIndex) {
        List<BeatView> blocks = optionBlocks.get(option);
        for (int i = 0; i < blocks.size(); i++) blocks.get(i).setActive(i == beatIndex);
    }

    @Override
    public void popOptionNote(int option, int beatIndex, int noteIndex) {
        optionBlocks.get(option).get(beatIndex).popNote(noteIndex);
    }

    @Override
    public void celebrate() {
        celebration.celebrate();
    }
}
