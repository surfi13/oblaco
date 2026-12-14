package com.example.oblaco;

import android.content.Context;
import android.content.SharedPreferences;

public class DraftManager {

    private static final String PREF_NAME = "drafts";
    private static final String KEY_PREFIX = "draft_";

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static void saveDraft(Context ctx, String dialogId, String text) {
        if (dialogId == null) return;
        SharedPreferences.Editor e = prefs(ctx).edit();
        if (text == null || text.trim().isEmpty()) {
            e.remove(KEY_PREFIX + dialogId);
        } else {
            e.putString(KEY_PREFIX + dialogId, text);
        }
        e.apply();
    }

    public static String getDraft(Context ctx, String dialogId) {
        if (dialogId == null) return "";
        return prefs(ctx).getString(KEY_PREFIX + dialogId, "");
    }

    public static void clearDraft(Context ctx, String dialogId) {
        if (dialogId == null) return;
        prefs(ctx).edit().remove(KEY_PREFIX + dialogId).apply();
    }
}