package com.example.lab14sauvegardedesdonnes.files;

import android.content.Context;
import com.example.lab14sauvegardedesdonnes.model.Book;
import org.json.JSONArray;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class CatalogueStore {

    public static final String CATALOGUE_FILE = "catalogue.json";

    private CatalogueStore() {}

    public static void saveCatalogue(Context ctx, List<Book> books) throws Exception {
        JSONArray arr = new JSONArray();
        for (Book b : books) {
            JSONObject o = new JSONObject();
            o.put("bookId",      b.bookId);
            o.put("title",       b.title);
            o.put("author",      b.author);
            o.put("publishYear", b.publishYear);
            arr.put(o);
        }
        try (var fos = ctx.openFileOutput(CATALOGUE_FILE, Context.MODE_PRIVATE)) {
            fos.write(arr.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    public static List<Book> loadCatalogue(Context ctx) {
        try (var fis = ctx.openFileInput(CATALOGUE_FILE)) {
            JSONArray arr = new JSONArray(new String(fis.readAllBytes(), StandardCharsets.UTF_8));
            List<Book> out = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                out.add(new Book(
                        o.getInt("bookId"),
                        o.getString("title"),
                        o.getString("author"),
                        o.getInt("publishYear")
                ));
            }
            return out;
        } catch (Exception e) {
            return List.of();
        }
    }

    public static boolean removeCatalogue(Context ctx) {
        return ctx.deleteFile(CATALOGUE_FILE);
    }
}