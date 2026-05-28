package com.example.moviesapp_elkamili;

import android.Manifest;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.common.util.concurrent.ListenableFuture;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * CameraActivity — Caméra CameraX pour prendre un selfie "Au Cinéma"
 * Fonctionnalités :
 *  - Prévisualisation en temps réel (CameraX Preview)
 *  - Capture photo et sauvegarde dans la galerie (MediaStore)
 *  - Switch caméra avant/arrière
 *  - Affichage de la dernière photo prise
 *  - Partage de la photo via Intent.ACTION_SEND
 */
public class CameraActivity extends AppCompatActivity {

    private static final String TAG = "CameraActivity";
    private static final int CAMERA_PERMISSION_CODE = 2001;

    private PreviewView    previewView;
    private ImageView      imgLastCapture;
    private ImageButton btnCapture, btnSwitchCamera, btnGallery;
    private Button      btnShare, btnBack;    private TextView       tvMovieTitle;

    private ImageCapture   imageCapture;
    private ExecutorService cameraExecutor;
    private int            lensFacing = CameraSelector.LENS_FACING_BACK;
    private Uri            lastPhotoUri;
    private String         movieTitle = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);

        previewView    = findViewById(R.id.previewView);
        imgLastCapture = findViewById(R.id.imgLastCapture);
        btnCapture      = findViewById(R.id.btnCapture);
        btnSwitchCamera = findViewById(R.id.btnSwitchCamera);
        btnShare        = (Button) findViewById(R.id.btnShare);
        btnGallery      = findViewById(R.id.btnGallery);
        tvMovieTitle   = findViewById(R.id.tvMovieTitle);

        // Récupérer le titre du film depuis l'Intent
        movieTitle = getIntent().getStringExtra("movieTitle");
        if (movieTitle != null && !movieTitle.isEmpty()) {
            tvMovieTitle.setText("📸 Selfie — " + movieTitle);
        }

        cameraExecutor = Executors.newSingleThreadExecutor();

        // Vérifier permission caméra
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        }

        btnCapture.setOnClickListener(v -> takePhoto());
        btnSwitchCamera.setOnClickListener(v -> switchCamera());
        btnShare.setOnClickListener(v -> sharePhoto());
        btnGallery.setOnClickListener(v -> openGallery());

        // Bouton retour
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                // Preview
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                // ImageCapture
                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                // Caméra avant ou arrière
                CameraSelector cameraSelector = new CameraSelector.Builder()
                        .requireLensFacing(lensFacing)
                        .build();

                // Unbind avant de rebinder
                cameraProvider.unbindAll();

                // Bind lifecycle
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture);

            } catch (Exception e) {
                Log.e(TAG, "Erreur démarrage caméra", e);
                Toast.makeText(this, "Erreur caméra : " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void takePhoto() {
        if (imageCapture == null) return;

        // Nom du fichier avec timestamp
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        String fileName = "MOVIESAPP_" + timestamp + ".jpg";

        // Sauvegarder dans la galerie via MediaStore
        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
        contentValues.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MoviesApp");

        ImageCapture.OutputFileOptions outputOptions = new ImageCapture.OutputFileOptions.Builder(
                getContentResolver(),
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
        ).build();

        // Animation bouton capture
        btnCapture.animate().scaleX(0.8f).scaleY(0.8f).setDuration(100)
                .withEndAction(() -> btnCapture.animate().scaleX(1f).scaleY(1f).setDuration(100).start())
                .start();

        imageCapture.takePicture(outputOptions, ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults results) {
                        lastPhotoUri = results.getSavedUri();
                        // Afficher la miniature
                        if (lastPhotoUri != null) {
                            Glide.with(CameraActivity.this)
                                    .load(lastPhotoUri)
                                    .centerCrop()
                                    .into(imgLastCapture);
                        }
                        btnShare.setEnabled(true);
                        Toast.makeText(CameraActivity.this, "📸 Photo saved to gallery!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException exception) {
                        Log.e(TAG, "Erreur capture", exception);
                        Toast.makeText(CameraActivity.this, "Error: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void switchCamera() {
        lensFacing = (lensFacing == CameraSelector.LENS_FACING_BACK)
                ? CameraSelector.LENS_FACING_FRONT
                : CameraSelector.LENS_FACING_BACK;
        startCamera();
        // Animation rotation
        btnSwitchCamera.animate().rotationBy(180f).setDuration(300).start();
    }

    private void sharePhoto() {
        if (lastPhotoUri == null) {
            Toast.makeText(this, "Take a photo first!", Toast.LENGTH_SHORT).show();            return;
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("image/jpeg");
        shareIntent.putExtra(Intent.EXTRA_STREAM, lastPhotoUri);
        shareIntent.putExtra(Intent.EXTRA_TEXT, "🎬 Watching '" + movieTitle + "'! #MoviesApp #Cinema");
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(shareIntent, "Share via..."));    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.wrap(newBase));
    }
}
