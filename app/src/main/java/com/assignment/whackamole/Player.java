package com.assignment.whackamole;

import android.content.Context;
import android.graphics.drawable.Drawable;

public class Player {
    private final String playerName;
    private final int playerAvatarResource;
    private final int playerScore;

    public Player(String name, int avatarResource, int score) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name must not be empty.");
        }
        if (score < 0) {
            throw new IllegalArgumentException("Player score must not be negative.");
        }
        playerName = name.trim();
        playerAvatarResource = avatarResource;
        playerScore = score;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Drawable getPlayerAvatar(Context context) {
        return context.getDrawable(playerAvatarResource);
    }

    public int getPlayerAvatarResource() {
        return playerAvatarResource;
    }

    public int getPlayerScore() {
        return playerScore;
    }
}
