package com.example.lab14sauvegardedesdonnes.prefs;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public final class VaultAccess {

    private static final String VAULT_FILE = "vault_secure";
    private static final String KEY_ACCESS = "vault_access_key";

    private VaultAccess() {}

    private static SharedPreferences openVault(Context ctx) throws Exception {
        MasterKey mk = new MasterKey.Builder(ctx)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();
        return EncryptedSharedPreferences.create(
                ctx, VAULT_FILE, mk,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    public static void storeKey(Context ctx, String accessKey) throws Exception {
        openVault(ctx).edit().putString(KEY_ACCESS, accessKey).apply();
    }

    public static String fetchKey(Context ctx) throws Exception {
        return openVault(ctx).getString(KEY_ACCESS, "");
    }

    public static void destroyVault(Context ctx) throws Exception {
        openVault(ctx).edit().clear().apply();
    }
}