package com.assignment.whackamole;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

public class GameActivity extends Activity {
    private GameLogic gameLogic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        ArrayList<ImageView> moleViews = new ArrayList<>();
        int[] moleViewIds = {
                R.id.iv_mole_0, R.id.iv_mole_1, R.id.iv_mole_2,
                R.id.iv_mole_3, R.id.iv_mole_4, R.id.iv_mole_5,
                R.id.iv_mole_6, R.id.iv_mole_7, R.id.iv_mole_8
        };
        for (int i = 0; i < moleViewIds.length; i++) {
            final int moleIndex = i;
            ImageView moleView = findViewById(moleViewIds[i]);
            moleView.setOnClickListener(view -> gameLogic.onMoleTapped(moleIndex));
            moleViews.add(moleView);
        }

        TextView scoreText = findViewById(R.id.tv_score_text);
        TextView timerText = findViewById(R.id.tv_timer_text);
        gameLogic = new GameLogic(this, moleViews, scoreText, timerText);
        gameLogic.setGameListener(finalScore -> {
            Intent intent = new Intent(GameActivity.this, PlayerActivity.class);
            intent.putExtra(PlayerActivity.EXTRA_FINAL_SCORE, finalScore);
            startActivity(intent);
            finish();
        });
        gameLogic.startGame();
    }

    @Override
    protected void onDestroy() {
        if (gameLogic != null) {
            gameLogic.stopGame();
        }
        super.onDestroy();
    }
}
