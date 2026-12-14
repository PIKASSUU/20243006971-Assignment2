package com.assignment.whackamole;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

public class LeaderboardActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        LinearLayout entries = findViewById(R.id.leaderboard_entries);
        ArrayList<Player> players = Leaderboard.getInstance(this).getLeaderboard();
        if (players.isEmpty()) {
            TextView emptyState = new TextView(this);
            emptyState.setText(R.string.empty_leaderboard);
            emptyState.setTextSize(16);
            emptyState.setPadding(8, 24, 8, 8);
            entries.addView(emptyState);
            return;
        }

        for (int i = 0; i < players.size(); i++) {
            entries.addView(createPlayerRow(players.get(i)));
        }
    }

    private LinearLayout createPlayerRow(Player player) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(4, 4, 4, 4);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dpToPixels(56)));

        ImageView avatar = new ImageView(this);
        avatar.setImageResource(player.getPlayerAvatarResource());
        avatar.setContentDescription(player.getPlayerName() + " avatar");
        avatar.setScaleType(ImageView.ScaleType.FIT_CENTER);
        row.addView(avatar, new LinearLayout.LayoutParams(dpToPixels(42), dpToPixels(42)));

        TextView score = new TextView(this);
        score.setText(player.getPlayerName() + " scored: " + player.getPlayerScore());
        score.setTextSize(16);
        score.setTextColor(getColor(android.R.color.black));
        score.setPadding(dpToPixels(12), 0, 0, 0);
        row.addView(score, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return row;
    }

    private int dpToPixels(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
