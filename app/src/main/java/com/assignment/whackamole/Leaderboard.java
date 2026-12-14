package com.assignment.whackamole;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public final class Leaderboard {
    private static final String PREFERENCES_NAME = "whack_a_mole_scores";
    private static final String SCORES_KEY = "scores";
    private static final int MAX_LEADERBOARD_SIZE = 5;

    private static Leaderboard leaderboardInstance;
    private final SharedPreferences preferences;

    private Leaderboard(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized Leaderboard getInstance(Context context) {
        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard(context);
        }
        return leaderboardInstance;
    }

    public synchronized void updateLeaderboard(Player newPlayer) {
        if (newPlayer == null) {
            throw new IllegalArgumentException("Player must not be null.");
        }

        ArrayList<Player> players = getLeaderboard();
        players.add(newPlayer);
        Collections.sort(players, new Comparator<Player>() {
            @Override
            public int compare(Player first, Player second) {
                return Integer.compare(second.getPlayerScore(), first.getPlayerScore());
            }
        });

        if (players.size() > MAX_LEADERBOARD_SIZE) {
            players.subList(MAX_LEADERBOARD_SIZE, players.size()).clear();
        }
        save(players);
    }

    public synchronized ArrayList<Player> getLeaderboard() {
        String encodedScores = preferences.getString(SCORES_KEY, "[]");
        try {
            JSONArray scores = new JSONArray(encodedScores);
            ArrayList<Player> players = new ArrayList<>();
            for (int i = 0; i < scores.length(); i++) {
                JSONObject entry = scores.getJSONObject(i);
                players.add(new Player(
                        entry.getString("name"),
                        entry.getInt("avatar"),
                        entry.getInt("score")));
            }
            return players;
        } catch (JSONException exception) {
            throw new IllegalStateException("Saved leaderboard data is invalid.", exception);
        }
    }

    private void save(ArrayList<Player> players) {
        JSONArray scores = new JSONArray();
        for (Player player : players) {
            JSONObject entry = new JSONObject();
            try {
                entry.put("name", player.getPlayerName());
                entry.put("avatar", player.getPlayerAvatarResource());
                entry.put("score", player.getPlayerScore());
            } catch (JSONException exception) {
                throw new IllegalStateException("Unable to encode leaderboard entry.", exception);
            }
            scores.put(entry);
        }
        preferences.edit().putString(SCORES_KEY, scores.toString()).apply();
    }
}
