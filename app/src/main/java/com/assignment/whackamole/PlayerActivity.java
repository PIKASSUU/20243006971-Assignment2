package com.assignment.whackamole;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Map;

public class PlayerActivity extends Activity {
    public static final String EXTRA_FINAL_SCORE = "final_score";

    private final Map<Integer, Integer> avatarResources = new HashMap<>();
    private EditText playerName;
    private int finalScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        finalScore = getIntent().getIntExtra(EXTRA_FINAL_SCORE, 0);
        TextView scoreText = findViewById(R.id.tv_player_score);
        scoreText.setText("Score: " + finalScore);
        playerName = findViewById(R.id.et_player_name);
        RadioGroup avatarGroup = findViewById(R.id.rg_avatar);
        avatarResources.put(R.id.rb_grey, R.drawable.img_grey_mole);
        avatarResources.put(R.id.rb_blue, R.drawable.img_blue_mole);
        avatarResources.put(R.id.rb_orange, R.drawable.img_orange_mole);
        avatarResources.put(R.id.rb_green, R.drawable.img_green_mole);
        avatarResources.put(R.id.rb_purple, R.drawable.img_purple_mole);
        avatarResources.put(R.id.rb_pink, R.drawable.img_pink_mole);
        avatarGroup.check(R.id.rb_grey);

        Button submitButton = findViewById(R.id.btn_submit);
        submitButton.setOnClickListener(view -> submitPlayer(avatarGroup));
    }

    private void submitPlayer(RadioGroup avatarGroup) {
        String name = playerName.getText().toString().trim();
        if (name.isEmpty()) {
            playerName.setError("Enter your name");
            playerName.requestFocus();
            return;
        }

        Integer avatarResource = avatarResources.get(avatarGroup.getCheckedRadioButtonId());
        if (avatarResource == null) {
            throw new IllegalStateException("Select an avatar before submitting your score.");
        }

        Leaderboard.getInstance(this).updateLeaderboard(
                new Player(name, avatarResource, finalScore));
        startActivity(new Intent(this, LeaderboardActivity.class));
        finish();
    }
}
