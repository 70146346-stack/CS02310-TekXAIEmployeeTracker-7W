package com.tekxai.tracker.util;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tekxai.tracker.R;

public final class UiUtils {
    private UiUtils() {}

    public static class StatItem {
        public final int icon;
        public final String value;
        public final String label;

        public StatItem(int icon, String value, String label) {
            this.icon = icon;
            this.value = value;
            this.label = label;
        }
    }

    public static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    /** Renders stat cards in rows of two inside the given vertical container. */
    public static void renderStats(Context ctx, LinearLayout container, StatItem... items) {
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(ctx);
        LinearLayout row = null;
        int margin = dp(ctx, 6);
        for (int i = 0; i < items.length; i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                container.addView(row);
            }
            View card = inflater.inflate(R.layout.item_stat, row, false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(margin, margin, margin, margin);
            card.setLayoutParams(lp);
            ((ImageView) card.findViewById(R.id.ivIcon)).setImageResource(items[i].icon);
            ((TextView) card.findViewById(R.id.tvValue)).setText(items[i].value);
            ((TextView) card.findViewById(R.id.tvLabel)).setText(items[i].label);
            row.addView(card);
        }
    }
}
