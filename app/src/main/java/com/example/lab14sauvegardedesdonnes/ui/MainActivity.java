package com.example.lab14sauvegardedesdonnes.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.lab14sauvegardedesdonnes.R;
import com.example.lab14sauvegardedesdonnes.cache.TempLogCache;
import com.example.lab14sauvegardedesdonnes.external.ExternalBackup;
import com.example.lab14sauvegardedesdonnes.files.CatalogueStore;
import com.example.lab14sauvegardedesdonnes.files.RawTextStorage;
import com.example.lab14sauvegardedesdonnes.model.Book;
import com.example.lab14sauvegardedesdonnes.prefs.UserConfig;
import com.example.lab14sauvegardedesdonnes.prefs.VaultAccess;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String LOG_TAG   = "BiblioLab14";
    private static final String MEMO_FILE = "memo_catalogue.txt";

    private final List<String> sections = Arrays.asList("Romans", "Sciences", "Histoire", "Jeunesse");

    private EditText inputBiblioName;
    private EditText inputAccessKey;
    private Spinner  dropdownSection;
    private Switch   toggleNightMode;
    private TextView zoneAffichage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputBiblioName = findViewById(R.id.inputBiblioName);
        inputAccessKey  = findViewById(R.id.inputAccessKey);
        dropdownSection = findViewById(R.id.dropdownSection);
        toggleNightMode = findViewById(R.id.toggleNightMode);
        zoneAffichage   = findViewById(R.id.zoneAffichage);

        dropdownSection.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, sections));

        findViewById(R.id.btnEnregistrerConfig).setOnClickListener(v -> enregistrerConfig());
        findViewById(R.id.btnRestaurerConfig).setOnClickListener(v   -> restaurerConfig());
        findViewById(R.id.btnExporterCatalogue).setOnClickListener(v -> exporterCatalogue());
        findViewById(R.id.btnImporterCatalogue).setOnClickListener(v -> importerCatalogue());
        findViewById(R.id.btnExportExterne).setOnClickListener(v     -> exporterVersExterne());
        findViewById(R.id.btnToutEffacer).setOnClickListener(v       -> toutEffacer());

        restaurerConfig();
    }

    private void enregistrerConfig() {
        String  nom     = inputBiblioName.getText().toString().trim();
        String  section = sections.get(Math.max(0, dropdownSection.getSelectedItemPosition()));
        boolean nuit    = toggleNightMode.isChecked();

        UserConfig.persist(this, nom, section, nuit, false);

        String cle = inputAccessKey.getText().toString();
        if (!cle.isBlank()) {
            try { VaultAccess.storeKey(this, cle); }
            catch (Exception e) { afficher("Erreur chiffrement : " + e.getMessage()); return; }
        }

        try { TempLogCache.writeLog(this, "session.txt",
                "nom=" + nom + " section=" + section + " nuit=" + nuit); }
        catch (Exception ignored) {}

        Log.d(LOG_TAG, "Config enregistree nom=" + nom + " section=" + section + " nuit=" + nuit);
        afficher("Configuration enregistree\nBibliothecaire : " + nom
                + "\nSection : " + section + "\nMode nuit : " + nuit
                + "\nCle : " + (cle.isBlank() ? "inchangee" : "stockee chiffree"));
    }

    private void restaurerConfig() {
        UserConfig.Snapshot snap = UserConfig.retrieve(this);
        inputBiblioName.setText(snap.librarian);
        toggleNightMode.setChecked(snap.nightMode);
        int idx = sections.indexOf(snap.section);
        dropdownSection.setSelection(idx >= 0 ? idx : 0);

        int keyLen = 0;
        try { String k = VaultAccess.fetchKey(this); keyLen = k == null ? 0 : k.length(); }
        catch (Exception ignored) {}

        Log.d(LOG_TAG, "Config restauree nom=" + snap.librarian + " keyLength=" + keyLen);
        afficher("Configuration restauree\nBibliothecaire : " + snap.librarian
                + "\nSection : " + snap.section + "\nMode nuit : " + snap.nightMode
                + "\nLongueur cle : " + keyLen);
    }

    private void exporterCatalogue() {
        List<Book> livres = Arrays.asList(
                new Book(1, "Le Petit Prince", "Saint-Exupery", 1943),
                new Book(2, "1984",            "Orwell",        1949),
                new Book(3, "Dune",            "Herbert",       1965),
                new Book(4, "L Etranger",      "Camus",         1942)
        );
        try {
            CatalogueStore.saveCatalogue(this, livres);
            RawTextStorage.saveText(this, MEMO_FILE,
                    "Catalogue exporte : " + livres.size() + " livres.");
        } catch (Exception e) { afficher("Erreur export : " + e.getMessage()); return; }

        Log.d(LOG_TAG, "catalogue.json ecrit livres=" + livres.size());
        afficher("Catalogue exporte (" + livres.size() + " livres)\nFichiers : catalogue.json + " + MEMO_FILE);
    }

    private void importerCatalogue() {
        List<Book> livres = CatalogueStore.loadCatalogue(this);
        String memo = "(memo absent)";
        try { String m = RawTextStorage.loadText(this, MEMO_FILE); if (m != null) memo = m; }
        catch (Exception ignored) {}

        StringBuilder sb = new StringBuilder("Catalogue importe\nMemo : ").append(memo)
                .append("\nLivres : ").append(livres.size()).append("\n");
        for (Book b : livres) sb.append("  - ").append(b).append("\n");

        Log.d(LOG_TAG, "catalogue.json lu livres=" + livres.size());
        afficher(sb.toString());
    }

    private void exporterVersExterne() {
        String contenu = "Backup bibliotheque\nBibliothecaire : "
                + inputBiblioName.getText().toString().trim();
        try {
            String chemin = ExternalBackup.exportToExternal(this, "backup_biblio.txt", contenu);
            Log.d(LOG_TAG, "Export externe chemin=" + chemin);
            afficher("Export externe reussi\nChemin : " + chemin);
        } catch (Exception e) { afficher("Erreur export externe : " + e.getMessage()); }
    }

    private void toutEffacer() {
        UserConfig.wipe(this);
        try { VaultAccess.destroyVault(this); } catch (Exception ignored) {}
        CatalogueStore.removeCatalogue(this);
        RawTextStorage.removeFile(this, MEMO_FILE);
        ExternalBackup.removeExternal(this, "backup_biblio.txt");
        int nbCache = TempLogCache.flushAll(this);

        inputBiblioName.setText("");
        inputAccessKey.setText("");
        toggleNightMode.setChecked(false);
        dropdownSection.setSelection(0);

        Log.d(LOG_TAG, "Nettoyage complet cache=" + nbCache);
        afficher("Nettoyage complet\n- Prefs effacees\n- Vault detruit\n- catalogue.json supprime\n- "
                + MEMO_FILE + " supprime\n- backup_biblio.txt supprime\n- Cache purge : " + nbCache + " fichier(s)");
    }

    private void afficher(String msg) { zoneAffichage.setText(msg); }
}