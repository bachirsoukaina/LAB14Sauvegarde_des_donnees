package com.example.lab14sauvegardedesdonnes.external;

import android.content.Context;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class ExternalBackup {

    private ExternalBackup() {}

    public static String exportToExternal(Context ctx, String fileName, String content) throws Exception {
        File extDir = ctx.getExternalFilesDir(null);
        if (extDir == null) throw new Exception("Stockage externe indisponible.");
        File dest = new File(extDir, fileName);
        Files.writeString(dest.toPath(), content, StandardCharsets.UTF_8);
        return dest.getAbsolutePath();
    }

    public static String importFromExternal(Context ctx, String fileName) throws Exception {
        File extDir = ctx.getExternalFilesDir(null);
        if (extDir == null) return null;
        File src = new File(extDir, fileName);
        return src.exists() ? Files.readString(src.toPath(), StandardCharsets.UTF_8) : null;
    }

    public static boolean removeExternal(Context ctx, String fileName) {
        File extDir = ctx.getExternalFilesDir(null);
        if (extDir == null) return false;
        return new File(extDir, fileName).delete();
    }
}