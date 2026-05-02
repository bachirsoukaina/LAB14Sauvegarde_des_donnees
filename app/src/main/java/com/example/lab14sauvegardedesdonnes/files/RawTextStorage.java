package com.example.lab14sauvegardedesdonnes.files;

import android.content.Context;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public final class RawTextStorage {

    private RawTextStorage() {}

    public static void saveText(Context ctx, String fileName, String content) throws Exception {
        try (FileOutputStream fos = ctx.openFileOutput(fileName, Context.MODE_PRIVATE)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static String loadText(Context ctx, String fileName) throws Exception {
        try (FileInputStream fis = ctx.openFileInput(fileName)) {
            return new String(fis.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public static boolean removeFile(Context ctx, String fileName) {
        return ctx.deleteFile(fileName);
    }
}