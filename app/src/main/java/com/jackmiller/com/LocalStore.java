package com.jackmiller.com;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public final class LocalStore {
    private static final String PREFS = "jc_assistant_local";
    private final SharedPreferences prefs;

    public LocalStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public synchronized void addMessage(String text, boolean fromUser) {
        JSONArray list = messages();
        JSONObject item = new JSONObject();
        try {
            item.put("text", text);
            item.put("user", fromUser);
            item.put("time", System.currentTimeMillis());
            list.put(item);
            prefs.edit().putString("messages", list.toString()).apply();
        } catch (JSONException ignored) { }
    }

    public synchronized List<JSONObject> getMessages() {
        JSONArray list = messages();
        List<JSONObject> result = new ArrayList<>();
        for (int i = 0; i < list.length(); i++) {
            JSONObject item = list.optJSONObject(i);
            if (item != null) result.add(item);
        }
        return result;
    }

    public synchronized void clearMessages() {
        prefs.edit().remove("messages").apply();
    }

    public String getTheme() {
        return prefs.getString("theme", "Colossal Premium");
    }

    public void setTheme(String theme) {
        prefs.edit().putString("theme", theme).apply();
    }

    public String getLanguage() {
        return prefs.getString("language", "Indonesia");
    }

    public void setLanguage(String language) {
        prefs.edit().putString("language", language).apply();
    }

    public synchronized void addProject(String name) {
        JSONArray list = projects();
        list.put(name);
        prefs.edit().putString("projects", list.toString()).apply();
    }

    public synchronized List<String> getProjects() {
        JSONArray list = projects();
        List<String> result = new ArrayList<>();
        for (int i = 0; i < list.length(); i++) {
            String value = list.optString(i, "");
            if (!value.isEmpty()) result.add(value);
        }
        return result;
    }

    public String getOption(String key, String fallback) {
        return prefs.getString("option_" + key, fallback);
    }

    public void setOption(String key, String value) {
        prefs.edit().putString("option_" + key, value).apply();
    }

    private JSONArray messages() {
        try { return new JSONArray(prefs.getString("messages", "[]")); }
        catch (JSONException e) { return new JSONArray(); }
    }

    private JSONArray projects() {
        try { return new JSONArray(prefs.getString("projects", "[]")); }
        catch (JSONException e) { return new JSONArray(); }
    }
}
