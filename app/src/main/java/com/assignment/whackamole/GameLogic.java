package com.assignment.whackamole;

import android.content.Context;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

public class GameLogic {
    public interface GameListener {
        void onGameFinished(int finalScore);
    }

    private static final long MOLE_DISPLAY_TIME = 750L;
    private static final long GAME_DURATION = 30_000L;

    private final ArrayList<Mole> moles = new ArrayList<>();
    private final TextView scoreTextView;
    private final TextView timerTextView;
    private final Handler moleHandler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private final Context context;
    private final Runnable moleRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isGameRunning) {
                return;
            }
            hideMole();
            int nextIndex = random.nextInt(moles.size());
            while (moles.size() > 1 && nextIndex == currentMoleIndex) {
                nextIndex = random.nextInt(moles.size());
            }
            showMole(nextIndex);
            moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
        }
    };

    private CountDownTimer gameTimer;
    private GameListener listener;
    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex = -1;
    private boolean isGameRunning;

    public GameLogic(Context context, ArrayList<ImageView> moleViews,
                     TextView scoreTextView, TextView timerTextView) {
        if (moleViews == null || moleViews.isEmpty()) {
            throw new IllegalArgumentException("The game needs at least one mole hole.");
        }
        this.context = context.getApplicationContext();
        this.scoreTextView = scoreTextView;
        this.timerTextView = timerTextView;
        for (int i = 0; i < moleViews.size(); i++) {
            moles.add(new Mole(i, moleViews.get(i)));
        }
    }

    public void setGameListener(GameListener listener) {
        this.listener = listener;
    }

    public void startGame() {
        if (isGameRunning) {
            return;
        }
        currentScore = 0;
        timeRemaining = (int) (GAME_DURATION / 1_000L);
        currentMoleIndex = -1;
        isGameRunning = true;
        updateScoreText();
        timerTextView.setText("Time: " + timeRemaining);
        startTimer();
        startMoleLoop();
    }

    public void startTimer() {
        if (gameTimer != null) {
            gameTimer.cancel();
        }
        gameTimer = new CountDownTimer(GAME_DURATION, 1_000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = (int) Math.ceil(millisUntilFinished / 1_000.0);
                timerTextView.setText("Time: " + timeRemaining);
            }

            @Override
            public void onFinish() {
                timeRemaining = 0;
                timerTextView.setText("Time: 0");
                stopMoleLoop();
                isGameRunning = false;
                if (listener != null) {
                    listener.onGameFinished(currentScore);
                }
            }
        }.start();
    }

    public boolean onMoleTapped(int index) {
        if (!isGameRunning || index < 0 || index >= moles.size()
                || index != currentMoleIndex || !moles.get(index).isVisible()) {
            return false;
        }
        moles.get(index).setVisible(false);
        currentMoleIndex = -1;
        currentScore++;
        updateScoreText();
        return true;
    }

    public int getCurrentScore() {
        return currentScore;
    }

    public void stopGame() {
        isGameRunning = false;
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
        stopMoleLoop();
    }

    private void startMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
        moleHandler.post(moleRunnable);
    }

    private void stopMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
        hideMole();
    }

    private void showMole(int index) {
        currentMoleIndex = index;
        moles.get(index).setVisible(true);
    }

    private void hideMole() {
        if (currentMoleIndex >= 0 && currentMoleIndex < moles.size()) {
            moles.get(currentMoleIndex).setVisible(false);
        }
        currentMoleIndex = -1;
    }

    private void updateScoreText() {
        scoreTextView.setText("Score: " + currentScore);
    }
}
