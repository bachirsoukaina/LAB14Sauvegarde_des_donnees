package com.example.lab14sauvegardedesdonnes.cache;

import android.content.Context;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class TempLogCache {

    private TempLogCache() {}

    public static void writeLog(Context ctx, String fileName, String content) throws Exception {
        Files.writeString(new File(ctx.getCacheDir(), fileName).toPath(),
                content, StandardCharsets.UTF_8);
    }

    public static String readLog(Context ctx, String fileName) throws Exception {
        File f = new File(ctx.getCacheDir(), fileName);
        return f.exists() ? Files.readString(f.toPath(), StandardCharsets.UTF_8) : null;
    }

    public static int flushAll(Context ctx) {
        File[] entries = ctx.getCacheDir().listFiles();
        if (entries == null) return 0;
        int count = 0;
        for (File f : entries) if (f.isFile() && f.delete()) count++;
        return count;
    }
}