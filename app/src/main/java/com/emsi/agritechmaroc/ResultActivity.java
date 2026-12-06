/*
 * Projet : AgriTech Maroc
 * Fichier : ResultActivity.java
 * Description : Affichage du résultat de diagnostic dans un TableLayout et escalade expert
 * Responsable(s) :
 * - Azalmi Aboubaker
 * - Jakani Mohamed
 */
package com.emsi.agritechmaroc;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Configuration de la Toolbar avec flèche retour
        Toolbar toolbar = findViewById(R.id.toolbarResult);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.title_resultat));
        }

        // Récupération des vues du TableLayout et de la fiche
        ImageView ivResultFeuille = findViewById(R.id.ivResultFeuille);
        TextView txtResCulture = findViewById(R.id.txtResCulture);
        TextView txtResMaladie = findViewById(R.id.txtResMaladie);
        TextView txtResScore = findViewById(R.id.txtResScore);
        TextView txtResGravite = findViewById(R.id.txtResGravite);
        TextView txtResDate = findViewById(R.id.txtResDate);
        TextView txtResStatut = findViewById(R.id.txtResStatut);
        TextView txtResTraitement = findViewById(R.id.txtResTraitement);

        Button btnEscaladeExpert = findViewById(R.id.btnEscaladeExpert);
        Button btnRetourAccueil = findViewById(R.id.btnRetourAccueil);

        // Récupérer les données transmises par Intent
        Intent intent = getIntent();
        String culture = intent.getStringExtra("CULTURE");
        String maladie = intent.getStringExtra("MALADIE");
        int score = intent.getIntExtra("SCORE", 85);
        String gravite = intent.getStringExtra("GRAVITE");
        String dateHeure = intent.getStringExtra("DATE_HEURE");
        String statut = intent.getStringExtra("STATUT");
        String traitement = intent.getStringExtra("TRAITEMENT");
        int imageRes = intent.getIntExtra("IMAGE_RES", R.drawable.ic_leaf_mildiou);
        String photoUriStr = intent.getStringExtra("PHOTO_URI");
        String photoPath = intent.getStringExtra("PHOTO_PATH");

        // Affichage des informations reçues (photo capturée en priorité, sinon drawable par défaut)
        Bitmap capturedBitmap = ImageUtils.decodeScaledBitmap(photoPath, 1080);
        if (capturedBitmap != null) {
            ivResultFeuille.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivResultFeuille.setImageBitmap(capturedBitmap);
        } else if (photoUriStr != null) {
            ivResultFeuille.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivResultFeuille.setImageURI(Uri.parse(photoUriStr));
        } else {
            ivResultFeuille.setImageResource(imageRes);
        }
        txtResCulture.setText(culture != null ? culture : "Tomate");
        txtResMaladie.setText(maladie != null ? maladie : "Mildiou");
        txtResScore.setText(score + " %");
        txtResGravite.setText(gravite != null ? gravite : "Modérée");
        txtResDate.setText(dateHeure != null ? dateHeure : "03/12/2026 14:30");
        txtResStatut.setText(statut != null ? statut : "Validé");
        txtResTraitement.setText(traitement != null ? traitement : "Consulter un agronome.");

        // Escalade vers un expert agronome confirmée par AlertDialog
        btnEscaladeExpert.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Escalade Expert")
                    .setMessage("Voulez-vous envoyer ce diagnostic (" + txtResMaladie.getText() + ") à un expert agronome ?")
                    .setPositiveButton("Envoyer", (dialog, which) -> {
                        txtResStatut.setText("En attente de validation expert");
                        Toast.makeText(this, "Dossier transmis à l'expert agronome", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        // Bouton retour à l'accueil
        btnRetourAccueil.setOnClickListener(v -> {
            Intent homeIntent = new Intent(ResultActivity.this, MainActivity.class);
            homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(homeIntent);
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
