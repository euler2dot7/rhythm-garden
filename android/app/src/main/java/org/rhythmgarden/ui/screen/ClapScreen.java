package org.rhythmgarden.ui.screen;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.rhythmgarden.R;
import org.rhythmgarden.domain.game.ClapLevel;
import org.rhythmgarden.domain.game.MatchResult;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.domain.model.Rhythm;
import org.rhythmgarden.domain.port.ClapRecorder;
import org.rhythmgarden.presentation.ClapPresenter;
import org.rhythmgarden.ui.Celebration;
import org.rhythmgarden.ui.Screen;
import org.rhythmgarden.ui.draw.BeadsIcon;
import org.rhythmgarden.ui.draw.Palette;
import org.rhythmgarden.ui.draw.Ui;
import org.rhythmgarden.ui.widget.BeadsView;
import org.rhythmgarden.ui.widget.BeatRow;
import org.rhythmgarden.ui.widget.BeatView;
import org.rhythmgarden.ui.widget.IconButton;
import org.rhythmgarden.ui.widget.MeterView;
import org.rhythmgarden.ui.widget.StarCounter;

/** The rhythm to clap on top, what the microphone heard underneath. */
public final class ClapScreen implements Screen, ClapPresenter.View {
    private final Context context;
    private final Celebration celebration;
    private final LinearLayout root;
    private final BeatRow targetRow, heardRow;
    private final List<BeatView> targetBlocks = new ArrayList<>();
    private final List<BeatView> heardBlocks = new ArrayList<>();
    private final Map<ClapLevel, IconButton> levels = new EnumMap<>(ClapLevel.class);
    private final StarCounter stars;
    private final BeadsView countIn;
    private final IconButton mic;
    private final MeterView meter;
    private final TextView note;
    private ClapPresenter presenter;

    public ClapScreen(Context context, Celebration celebration) {
        this.context = context;
        this.celebration = celebration;

        LinearLayout header = Ui.row(context);
        for (final ClapLevel level : ClapLevel.values()) {
            int[] paints = new int[level.pool().size()];
            for (int i = 0; i < paints.length; i++) paints[i] = Palette.of(level.pool().get(i));
            IconButton button = new IconButton(context, 46, new BeadsIcon(paints), null);
            button.setContentDescription(context.getString(R.string.cd_level, level.ordinal() + 1));
            button.setOnClickListener(v -> presenter.onLevelChosen(level));
            levels.put(level, button);
            Ui.add(header, button, 4);
        }
        stars = new StarCounter(context);
        Ui.add(header, stars, 4);

        targetRow = new BeatRow(context);
        targetRow.setTray(true);
        targetRow.setMaxCellDp(220);
        countIn = new BeadsView(context, ClapRecorder.COUNT_IN);
        heardRow = new BeatRow(context);
        heardRow.setTray(true);
        heardRow.setMaxCellDp(140);

        LinearLayout controls = Ui.row(context);
        IconButton hear = IconButton.of(context, 60, R.drawable.ic_speaker);
        hear.setContentDescription(context.getString(R.string.cd_hear));
        hear.setOnClickListener(v -> presenter.onHearPressed());
        mic = IconButton.of(context, 78, R.drawable.ic_mic).tone(IconButton.Tone.CORAL);
        mic.setContentDescription(context.getString(R.string.cd_mic));
        mic.setOnClickListener(v -> presenter.onMicPressed());
        IconButton next = IconButton.of(context, 60, R.drawable.ic_dice);
        next.setContentDescription(context.getString(R.string.cd_surprise));
        next.setOnClickListener(v -> presenter.onNextPressed());
        Ui.add(controls, hear, 4);
        Ui.add(controls, mic, 4);
        Ui.add(controls, next, 4);

        meter = new MeterView(context);
        note = new TextView(context);
        note.setText(R.string.mic_blocked);
        note.setTextColor(Palette.CREAM);
        note.setGravity(Gravity.CENTER);
        note.setVisibility(View.GONE);

        LinearLayout blocks = Ui.column(context);
        if (Ui.isPortrait(context)) {
            Ui.add(blocks, header, 2);
            Ui.addStretch(blocks, targetRow, 3);
            Ui.add(blocks, countIn, 0);
            Ui.addStretch(blocks, heardRow, 2);
            Ui.add(blocks, controls, 0);
            Ui.add(blocks, meter, 4);
            Ui.addWide(blocks, note);
            root = blocks;
        } else {
            // Sideways (tablets, TVs): controls move to a side column so blocks keep their height.
            Ui.addStretch(blocks, targetRow, 3);
            Ui.addStretch(blocks, heardRow, 2);
            Ui.addWide(blocks, note);
            LinearLayout side = Ui.column(context);
            side.setGravity(Gravity.CENTER);
            Ui.add(side, header, 2);
            Ui.add(side, controls, 6);
            Ui.add(side, countIn, 2);
            Ui.add(side, meter, 6);
            root = Ui.row(context);
            Ui.addStretch(root, blocks, 1);
            root.addView(side, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT));
        }
    }

    public void bind(ClapPresenter presenter) {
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
    public void showLevel(ClapLevel level) {
        for (Map.Entry<ClapLevel, IconButton> entry : levels.entrySet()) {
            entry.getValue().setChecked(entry.getKey() == level);
        }
    }

    @Override
    public void showStars(int count) {
        stars.setStars(count);
    }

    @Override
    public void showTarget(Rhythm target) {
        fill(targetRow, targetBlocks, target.size());
        fill(heardRow, heardBlocks, target.size());
        for (int i = 0; i < target.size(); i++) show(targetBlocks.get(i), target.beat(i));
    }

    @Override
    public void showHeard(Rhythm heard, MatchResult result) {
        for (int i = 0; i < heardBlocks.size(); i++) {
            BeatView block = heardBlocks.get(i);
            if (heard == null) {
                show(block, null);
                block.setMark(BeatView.Mark.NONE);
            } else {
                show(block, heard.beat(i));
                block.setMark(result.matches(i) ? BeatView.Mark.HIT : BeatView.Mark.MISS);
            }
        }
    }

    private void show(BeatView block, Beat beat) {
        block.setBeat(beat);
        block.setContentDescription(BeatNames.of(context, beat));
    }

    /** Makes sure a row holds exactly {@code count} blocks. */
    private void fill(BeatRow row, List<BeatView> blocks, int count) {
        if (blocks.size() == count) return;
        row.removeAllViews();
        blocks.clear();
        for (int i = 0; i < count; i++) {
            BeatView block = new BeatView(context);
            row.addView(block);
            blocks.add(block);
        }
    }

    @Override
    public void showActiveBeat(int beatIndex) {
        for (int i = 0; i < targetBlocks.size(); i++) targetBlocks.get(i).setActive(i == beatIndex);
    }

    @Override
    public void popNote(int beatIndex, int noteIndex) {
        targetBlocks.get(beatIndex).popNote(noteIndex);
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
    public void showMicLevel(float level) {
        meter.setLevel(level);
    }

    @Override
    public void showClapHeard() {
        mic.bump();
    }

    @Override
    public void showMicBlocked(boolean blocked) {
        note.setVisibility(blocked ? View.VISIBLE : View.GONE);
    }

    @Override
    public void celebrate() {
        celebration.celebrate();
    }
}
