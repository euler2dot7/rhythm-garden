package org.rhythmgarden.ui.draw;

import android.content.Context;
import android.content.res.Configuration;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

/** Small layout helpers so screens read as a description of what is on them. */
public final class Ui {
    private Ui() {
    }

    public static int dp(Context context, float dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    /** True when the screen is taller than wide (an upright phone or tablet). */
    public static boolean isPortrait(Context context) {
        return context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT;
    }

    public static LinearLayout row(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        return row;
    }

    public static LinearLayout column(Context context) {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        return column;
    }

    /** Adds a child at its natural size with a margin around it. */
    public static void add(LinearLayout parent, View child, int marginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        int margin = dp(parent.getContext(), marginDp);
        params.setMargins(margin, margin, margin, margin);
        parent.addView(child, params);
    }

    /** Adds a child that takes a share of the space left along the parent's direction. */
    public static void addStretch(LinearLayout parent, View child, float weight) {
        boolean vertical = parent.getOrientation() == LinearLayout.VERTICAL;
        parent.addView(child, new LinearLayout.LayoutParams(
                vertical ? LinearLayout.LayoutParams.MATCH_PARENT : 0,
                vertical ? 0 : LinearLayout.LayoutParams.MATCH_PARENT,
                weight));
    }

    /** Adds a child as wide as the parent and as tall as it needs. */
    public static void addWide(LinearLayout parent, View child) {
        parent.addView(child, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }
}
