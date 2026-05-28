package com.example.moviesapp_elkamili;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.Ndef;
import android.nfc.tech.NdefFormatable;
import android.os.Bundle;
import android.os.Parcelable;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.nio.charset.StandardCharsets;

/**
 * NFCActivity — Lire et écrire des tags NFC avec des infos de films
 * Fonctionnalités :
 *  - Détecter si NFC est disponible et activé
 *  - Lire un tag NFC et afficher les données
 *  - Écrire les infos d'un film sur un tag NFC (ID + titre)
 *  - Ouvrir MovieDetailActivity si tag contient un movieId
 *
 * Usage MVP3 : partager un film avec un autre téléphone en approchant les deux
 */
public class NFCActivity extends AppCompatActivity {

    private static final String TAG = "NFCActivity";

    private NfcAdapter nfcAdapter;
    private PendingIntent pendingIntent;

    private TextView tvNfcStatus, tvNfcData, tvMovieToWrite;
    private Button   btnWrite, btnClear;

    private int    movieIdToWrite  = -1;
    private String movieTitleToWrite = "";
    private boolean writeMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nfc);

        tvNfcStatus    = findViewById(R.id.tvNfcStatus);
        tvNfcData      = findViewById(R.id.tvNfcData);
        tvMovieToWrite = findViewById(R.id.tvMovieToWrite);
        btnWrite       = findViewById(R.id.btnWriteMode);
        btnClear       = findViewById(R.id.btnClearTag);

        // Récupérer le film à écrire (si lancé depuis MovieDetailActivity)
        movieIdToWrite    = getIntent().getIntExtra("movieId", -1);
        movieTitleToWrite = getIntent().getStringExtra("movieTitle");

        if (movieIdToWrite != -1) {
            tvMovieToWrite.setText("🎬 Film à écrire : " + movieTitleToWrite
                    + " (ID: " + movieIdToWrite + ")");
        }

        // Init NFC
        nfcAdapter = NfcAdapter.getDefaultAdapter(this);

        if (nfcAdapter == null) {
            tvNfcStatus.setText("❌ NFC non disponible sur cet appareil");
            btnWrite.setEnabled(false);
            return;
        }

        if (!nfcAdapter.isEnabled()) {
            tvNfcStatus.setText("⚠️ NFC désactivé — Activez-le dans les paramètres");
            btnWrite.setEnabled(false);
        } else {
            tvNfcStatus.setText("✅ NFC activé — Approchez un tag NFC");
        }

        // PendingIntent pour intercepter les tags NFC quand l'app est au premier plan
        Intent nfcIntent = new Intent(this, getClass())
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        pendingIntent = PendingIntent.getActivity(this, 0, nfcIntent,
                PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        // Mode écriture
        btnWrite.setOnClickListener(v -> {
            if (movieIdToWrite == -1) {
                Toast.makeText(this, "Aucun film sélectionné à écrire", Toast.LENGTH_SHORT).show();
                return;
            }
            writeMode = !writeMode;
            if (writeMode) {
                btnWrite.setText("❌ Annuler écriture");
                tvNfcStatus.setText("📝 Mode écriture — Approchez un tag NFC vierge");
            } else {
                btnWrite.setText("✍️ Écrire film sur tag NFC");
                tvNfcStatus.setText("📖 Mode lecture — Approchez un tag NFC");
            }
        });

        // Bouton retour
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Activer le foreground dispatch : l'app intercepte les tags NFC
        if (nfcAdapter != null && nfcAdapter.isEnabled()) {
            nfcAdapter.enableForegroundDispatch(this, pendingIntent, null, null);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (nfcAdapter != null) {
            nfcAdapter.disableForegroundDispatch(this);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // Un tag NFC a été détecté !
        String action = intent.getAction();
        if (NfcAdapter.ACTION_NDEF_DISCOVERED.equals(action)
                || NfcAdapter.ACTION_TAG_DISCOVERED.equals(action)
                || NfcAdapter.ACTION_TECH_DISCOVERED.equals(action)) {

            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag == null) return;

            if (writeMode && movieIdToWrite != -1) {
                // ── ÉCRITURE ──
                writeMovieToTag(tag);
            } else {
                // ── LECTURE ──
                readFromTag(intent, tag);
            }
        }
    }

    // ── LECTURE ───────────────────────────────────────────────────────────────
    private void readFromTag(Intent intent, Tag tag) {
        Parcelable[] rawMessages = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES);
        if (rawMessages == null || rawMessages.length == 0) {
            tvNfcData.setText("🏷️ Tag vide ou format non NDEF");
            return;
        }

        NdefMessage message = (NdefMessage) rawMessages[0];
        NdefRecord[] records = message.getRecords();

        StringBuilder sb = new StringBuilder();
        for (NdefRecord record : records) {
            byte[] payload = record.getPayload();
            if (payload.length == 0) continue;

            // Décoder le texte (format NDEF Text Record)
            String text;
            if (record.getTnf() == NdefRecord.TNF_WELL_KNOWN
                    && java.util.Arrays.equals(record.getType(), NdefRecord.RTD_TEXT)) {
                // Offset 1 byte (status) + lang code length
                int langCodeLen = payload[0] & 0x3F;
                text = new String(payload, 1 + langCodeLen,
                        payload.length - 1 - langCodeLen, StandardCharsets.UTF_8);
            } else {
                text = new String(payload, StandardCharsets.UTF_8);
            }

            sb.append(text).append("\n");

            // Si le tag contient un movieId, ouvrir le détail
            if (text.startsWith("movieId:")) {
                try {
                    int id = Integer.parseInt(text.replace("movieId:", "").trim());
                    Toast.makeText(this, "🎬 Film détecté ! Ouverture...", Toast.LENGTH_SHORT).show();
                    Intent detailIntent = new Intent(this, MovieDetailActivity.class);
                    detailIntent.putExtra("movieId", id);
                    startActivity(detailIntent);
                } catch (NumberFormatException e) {
                    // ignore
                }
            }
        }

        tvNfcData.setText("📖 Tag lu :\n" + sb.toString().trim());
        tvNfcStatus.setText("✅ Tag lu avec succès !");
    }

    // ── ÉCRITURE ──────────────────────────────────────────────────────────────
    private void writeMovieToTag(Tag tag) {
        // Créer le message NDEF avec les infos du film
        String content = "movieId:" + movieIdToWrite + "\ntitle:" + movieTitleToWrite;

        // Créer un NDEF Text Record
        byte[] langCode = "fr".getBytes(StandardCharsets.US_ASCII);
        byte[] textBytes = content.getBytes(StandardCharsets.UTF_8);
        byte[] payload = new byte[1 + langCode.length + textBytes.length];
        payload[0] = (byte) langCode.length; // status byte
        System.arraycopy(langCode, 0, payload, 1, langCode.length);
        System.arraycopy(textBytes, 0, payload, 1 + langCode.length, textBytes.length);

        NdefRecord record = new NdefRecord(
                NdefRecord.TNF_WELL_KNOWN, NdefRecord.RTD_TEXT, new byte[0], payload);
        NdefMessage message = new NdefMessage(new NdefRecord[]{record});

        try {
            // Essai avec NDEF
            Ndef ndef = Ndef.get(tag);
            if (ndef != null) {
                ndef.connect();
                if (!ndef.isWritable()) {
                    Toast.makeText(this, "❌ Tag en lecture seule", Toast.LENGTH_SHORT).show();
                    ndef.close();
                    return;
                }
                if (ndef.getMaxSize() < message.toByteArray().length) {
                    Toast.makeText(this, "❌ Tag trop petit", Toast.LENGTH_SHORT).show();
                    ndef.close();
                    return;
                }
                ndef.writeNdefMessage(message);
                ndef.close();
            } else {
                // Essai formatage si tag vierge
                NdefFormatable formatable = NdefFormatable.get(tag);
                if (formatable != null) {
                    formatable.connect();
                    formatable.format(message);
                    formatable.close();
                } else {
                    Toast.makeText(this, "❌ Tag non compatible NDEF", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            writeMode = false;
            btnWrite.setText("✍️ Écrire film sur tag NFC");
            tvNfcStatus.setText("✅ Film écrit sur le tag NFC !");
            tvNfcData.setText("✅ Écrit :\nmovieId: " + movieIdToWrite
                    + "\ntitle: " + movieTitleToWrite);
            Toast.makeText(this, "🎉 Tag NFC écrit avec succès !", Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Toast.makeText(this, "❌ Erreur écriture NFC : " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.wrap(newBase));
    }
}
