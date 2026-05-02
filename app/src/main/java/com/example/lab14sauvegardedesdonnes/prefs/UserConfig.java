package com.example.lab14sauvegardedesdonnes.prefs;

import android.content.Context;
import android.content.SharedPreferences;

public final class UserConfig {

    private static final String CONFIG_FILE   = "bibliotheque_config";
    private static final String KEY_LIBRARIAN = "cfg_librarian";
    private static final String KEY_SECTION   = "cfg_section";
    private static final String KEY_NIGHT     = "cfg_night";

    private UserConfig() {}

    public static boolean persist(Context ctx, String librarian, String section,
                                  boolean nightMode, boolean forceSync) {
        SharedPreferences sp = ctx.getSharedPreferences(CONFIG_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = sp.edit()
                .putString(KEY_LIBRARIAN, librarian)
                .putString(KEY_SECTION, section)
                .putBoolean(KEY_NIGHT, nightMode);
        if (forceSync) return ed.commit();
        ed.apply();
        return true;
    }

    public static Snapshot retrieve(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(CONFIG_FILE, Context.MODE_PRIVATE);
        return new Snapshot(
                sp.getString(KEY_LIBRARIAN, ""),
                sp.getString(KEY_SECTION, "Romans"),
                sp.getBoolean(KEY_NIGHT, false)
        );
    }

    public static void wipe(Context ctx) {
        ctx.getSharedPreferences(CONFIG_FILE, Context.MODE_PRIVATE).edit().clear().apply();
    }

    public static final class Snapshot {
        public final String  librarian;
        public final String  section;
        public final boolean nightMode;

        public Snapshot(String librarian, String section, boolean nightMode) {
            this.librarian = librarian;
            this.section   = section;
            this.nightMode = nightMode;
        }
    }
}