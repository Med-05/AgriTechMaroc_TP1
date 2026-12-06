/*
 * Projet : AgriTech Maroc
 * Fichier : DiagnosticActivity.java
 * Description : Écran Nouveau Diagnostic (caméra, DatePickerDialog, TimePickerDialog, aperçu photo)
 * Responsable(s) :
 * - Azalmi Aboubaker
 * - Jakani Mohamed
 */
package com.emsi.agritechmaroc;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DiagnosticActivity extends AppCompatActivity {

    private static final String STATE_PENDING_PATH = "state_pending_path";
    private static final String STATE_PENDING_URI = "state_pending_uri";
    private static final String STATE_CAPTURED_PATH = "state_captured_path";
    private static final String STATE_CAPTURED_URI = "state_captured_uri";
    private static final String STATE_DATE = "state_date";
    private static final String STATE_HEURE = "state_heure";

    private ImageView ivPhotoPlante;
    private TextView txtCameraHint;
    private TextView txtDate;
    private TextView txtHeure;
    private Button btnAnalyser;
    private BottomNavigationView bottomNavDiagnostic;

    private String pendingPhotoPath;
    private Uri pendingPhotoUri;
    private String capturedPhotoPath;
    private Uri capturedPhotoUri;
    private String dateSelectionnee;
    private String heureSelectionnee;

    private String nomUtilisateur;
    private String telephoneUtilisateur;
    private String roleUtilisateur;
    private String regionUtilisateur;

    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    lancerCamera();
                } else {
                    Toast.makeText(this, getString(R.string.err_camera_permission), Toast.LENGTH_LONG).show();
                }
            });

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && pendingPhotoPath != null) {
                    File file = new File(pendingPhotoPath);
                    if (file.exists() && file.length() > 0) {
                        capturedPhotoPath = pendingPhotoPath;
                        capturedPhotoUri = pendingPhotoUri;
                        afficherPhotoCapturee(capturedPhotoPath);
                        return;
                    }
                }
                supprimerFichierTemporaire(pendingPhotoPath);
                pendingPhotoPath = null;
                pendingPhotoUri = null;
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diagnostic);

        ivPhotoPlante = findViewById(R.id.ivPhotoPlante);
        txtCameraHint = findViewById(R.id.txtCameraHint);
        txtDate = findViewById(R.id.txtDate);
        txtHeure = findViewById(R.id.txtHeure);
        Button btnNouveauDiagnosticCamera = findViewById(R.id.btnNouveauDiagnosticCamera);
        Button btnDate = findViewById(R.id.btnDate);
        Button btnHeure = findViewById(R.id.btnHeure);
        btnAnalyser = findViewById(R.id.btnAnalyser);
        bottomNavDiagnostic = findViewById(R.id.bottomNavDiagnostic);

        Intent intentRecu = getIntent();
        if (intentRecu != null) {
            nomUtilisateur = intentRecu.getStringExtra("NOM");
            telephoneUtilisateur = intentRecu.getStringExtra("TELEPHONE");
            roleUtilisateur = intentRecu.getStringExtra("ROLE");
            regionUtilisateur = intentRecu.getStringExtra("REGION");
        }

        Date maintenant = new Date();
        dateSelectionnee = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(maintenant);
        heureSelectionnee = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(maintenant);

        if (savedInstanceState != null) {
            pendingPhotoPath = savedInstanceState.getString(STATE_PENDING_PATH);
            String pendingUriStr = savedInstanceState.getString(STATE_PENDING_URI);
            if (pendingUriStr != null) {
                pendingPhotoUri = Uri.parse(pendingUriStr);
            }
            capturedPhotoPath = savedInstanceState.getString(STATE_CAPTURED_PATH);
            String capturedUriStr = savedInstanceState.getString(STATE_CAPTURED_URI);
            if (capturedUriStr != null) {
                capturedPhotoUri = Uri.parse(capturedUriStr);
            }
            if (savedInstanceState.getString(STATE_DATE) != null) {
                dateSelectionnee = savedInstanceState.getString(STATE_DATE);
            }
            if (savedInstanceState.getString(STATE_HEURE) != null) {
                heureSelectionnee = savedInstanceState.getString(STATE_HEURE);
            }
            if (capturedPhotoPath != null && new File(capturedPhotoPath).exists()) {
                afficherPhotoCapturee(capturedPhotoPath);
            }
        }

        txtDate.setText(dateSelectionnee);
        txtHeure.setText(heureSelectionnee);

        btnNouveauDiagnosticCamera.setOnClickListener(v -> verifierPermissionEtLancerCamera());

        btnDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            DatePickerDialog d = new DatePickerDialog(
                    this,
                    (view, y, m, j) -> {
                        dateSelectionnee = String.format(Locale.getDefault(), "%02d/%02d/%04d", j, (m + 1), y);
                        txtDate.setText(dateSelectionnee);
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            );
            d.show();
        });

        btnHeure.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(
                    this,
                    (view, heure, minute) -> {
                        heureSelectionnee = String.format(Locale.getDefault(), "%02d:%02d", heure, minute);
                        txtHeure.setText(heureSelectionnee);
                    },
                    c.get(Calendar.HOUR_OF_DAY),
                    c.get(Calendar.MINUTE),
                    true
            ).show();
        });

        btnAnalyser.setOnClickListener(v -> {
            if (capturedPhotoUri == null || capturedPhotoPath == null) {
                Toast.makeText(this, getString(R.string.err_photo_requise), Toast.LENGTH_SHORT).show();
                return;
            }
            ouvrirResultat();
        });

        configurerNavigationInferieure();
    }

    private void configurerNavigationInferieure() {
        bottomNavDiagnostic.setSelectedItemId(R.id.nav_diagnostic);
        bottomNavDiagnostic.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_diagnostic) {
                return true;
            } else if (id == R.id.nav_accueil) {
                Intent homeIntent = new Intent(DiagnosticActivity.this, MainActivity.class);
                homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(homeIntent);
                finish();
                return true;
            } else if (id == R.id.nav_historique) {
                Intent historyIntent = new Intent(DiagnosticActivity.this, HistoryActivity.class);
                ajouterInfosUtilisateur(historyIntent);
                startActivity(historyIntent);
                return true;
            } else if (id == R.id.nav_profil) {
                Intent profileIntent = new Intent(DiagnosticActivity.this, ProfileActivity.class);
                ajouterInfosUtilisateur(profileIntent);
                startActivity(profileIntent);
                return true;
            }
            return false;
        });
    }

    private void ajouterInfosUtilisateur(Intent intent) {
        if (nomUtilisateur != null) intent.putExtra("NOM", nomUtilisateur);
        if (telephoneUtilisateur != null) intent.putExtra("TELEPHONE", telephoneUtilisateur);
        if (roleUtilisateur != null) intent.putExtra("ROLE", roleUtilisateur);
        if (regionUtilisateur != null) intent.putExtra("REGION", regionUtilisateur);
    }

    private void verifierPermissionEtLancerCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            lancerCamera();
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void lancerCamera() {
        File photoFile;
        try {
            photoFile = creerFichierImage();
        } catch (IOException e) {
            Toast.makeText(this, "Erreur lors de la création du fichier photo", Toast.LENGTH_SHORT).show();
            return;
        }

        pendingPhotoPath = photoFile.getAbsolutePath();
        pendingPhotoUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                photoFile
        );

        try {
            takePictureLauncher.launch(pendingPhotoUri);
        } catch (ActivityNotFoundException e) {
            supprimerFichierTemporaire(pendingPhotoPath);
            pendingPhotoPath = null;
            pendingPhotoUri = null;
            Toast.makeText(this, getString(R.string.err_no_camera), Toast.LENGTH_LONG).show();
        }
    }

    private File creerFichierImage() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }
        return File.createTempFile("plante_" + timeStamp + "_", ".jpg", storageDir);
    }

    private void afficherPhotoCapturee(String photoPath) {
        Bitmap bitmap = ImageUtils.decodeScaledBitmap(photoPath, 1080);
        if (bitmap != null) {
            ivPhotoPlante.setImageBitmap(bitmap);
        } else if (capturedPhotoUri != null) {
            ivPhotoPlante.setImageURI(capturedPhotoUri);
        }
        txtCameraHint.setVisibility(View.GONE);
        ivPhotoPlante.setVisibility(View.VISIBLE);
        btnAnalyser.setVisibility(View.VISIBLE);
    }

    private void supprimerFichierTemporaire(String path) {
        if (path != null) {
            File f = new File(path);
            if (f.exists()) {
                f.delete();
            }
        }
    }

    private void ouvrirResultat() {
        String dateHeure = dateSelectionnee + " " + heureSelectionnee;

        Intent intent = new Intent(DiagnosticActivity.this, ResultActivity.class);
        intent.putExtra("CULTURE", "Plante capturée");
        intent.putExtra("MALADIE", "Mildiou (analyse photo)");
        intent.putExtra("SCORE", 89);
        intent.putExtra("GRAVITE", "Modérée");
        intent.putExtra("DATE_HEURE", dateHeure);
        intent.putExtra("STATUT", "Validé par l'IA");
        intent.putExtra("TRAITEMENT", "Pulvériser un fongicide cuprique (bouillie bordelaise) et retirer les feuilles atteintes.");
        intent.putExtra("IMAGE_RES", R.drawable.ic_leaf_mildiou);
        intent.putExtra("PHOTO_URI", capturedPhotoUri.toString());
        intent.putExtra("PHOTO_PATH", capturedPhotoPath);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavDiagnostic != null && bottomNavDiagnostic.getSelectedItemId() != R.id.nav_diagnostic) {
            bottomNavDiagnostic.setSelectedItemId(R.id.nav_diagnostic);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_PENDING_PATH, pendingPhotoPath);
        if (pendingPhotoUri != null) {
            outState.putString(STATE_PENDING_URI, pendingPhotoUri.toString());
        }
        outState.putString(STATE_CAPTURED_PATH, capturedPhotoPath);
        if (capturedPhotoUri != null) {
            outState.putString(STATE_CAPTURED_URI, capturedPhotoUri.toString());
        }
        outState.putString(STATE_DATE, dateSelectionnee);
        outState.putString(STATE_HEURE, heureSelectionnee);
    }
}
