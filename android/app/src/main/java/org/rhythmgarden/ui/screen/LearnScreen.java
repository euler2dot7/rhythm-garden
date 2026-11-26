package org.rhythmgarden.ui.screen;

import android.content.Context;
import android.view.View;
import java.util.EnumMap;
import java.util.Map;
import org.rhythmgarden.domain.model.Beat;
import org.rhythmgarden.presentation.LearnPresenter;
import org.rhythmgarden.ui.Screen;
import org.rhythmgarden.ui.draw.Ui;
import org.rhythmgarden.ui.widget.BeatRow;
import org.rhythmgarden.ui.widget.BeatView;

/** Four big blocks with their syllables; tap one to hear it. */
public final class LearnScreen implements Screen, LearnPresenter.View {
    private final BeatRow row;
    private final Map<Beat, BeatView> blocks = new EnumMap<>(Beat.class);
    private LearnPresenter presenter;

    public LearnScreen(Context context) {
        row = new BeatRow(context);
        row.setCellAspect(BeatView.ASPECT_WITH_CAPTION);
        row.setMaxCellDp(280);
        if (Ui.isPortrait(context)) row.setColumns(2); // bigger blocks on an upright phone
        for (final Beat beat : Beat.values()) {
            BeatView block = new BeatView(context);
            block.setBeat(beat);
            block.setCaption(BeatNames.of(context, beat));
            block.setContentDescription(BeatNames.of(context, beat));
            block.makeButton(v -> presenter.onBeatTapped(beat));
            blocks.put(beat, block);
            row.addView(block);
        }
    }

    public void bind(LearnPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public View view() {
        return row;
    }

    @Override
    public void show() {
    }

    @Override
    public void hide() {
        presenter.stop();
    }

    @Override
    public void setActive(Beat beat, boolean active) {
        blocks.get(beat).setActive(active);
    }

    @Override
    public void popNote(Beat beat, int noteIndex) {
        blocks.get(beat).popNote(noteIndex);
    }
}
