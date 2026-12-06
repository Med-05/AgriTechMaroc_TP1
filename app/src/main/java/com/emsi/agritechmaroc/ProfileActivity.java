/*
 * Projet : AgriTech Maroc
 * Fichier : ProfileActivity.java
 * Description : Profil utilisateur (réception Intent, ListView CHOICE_MODE_MULTIPLE et AlertDialog)
 * Responsable(s) :
 * - Azalmi Aboubaker
 * - Jakani Mohamed
 */
package com.emsi.agritechmaroc;

import android.content.Intent;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Configuration de la Toolbar avec flèche retour
        Toolbar toolbar = findViewById(R.id.toolbarProfile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.title_profile));
        }

        TextView txtProfilNom = findViewById(R.id.txtProfilNom);
        TextView txtProfilTelephone = findViewById(R.id.txtProfilTelephone);
        TextView txtProfilRole = findViewById(R.id.txtProfilRole);
        TextView txtProfilRegion = findViewById(R.id.txtProfilRegion);
        ListView listViewCultures = findViewById(R.id.listViewCultures);
        Button btnEnregistrerCultures = findViewById(R.id.btnEnregistrerCultures);
        Button btnDeconnexionProfil = findViewById(R.id.btnDeconnexionProfil);

        // 1. Récupération des données de l'utilisateur transmises par Intent
        Intent intent = getIntent();
        String nom = intent.getStringExtra("NOM");
        String telephone = intent.getStringExtra("TELEPHONE");
        String role = intent.getStringExtra("ROLE");
        String region = intent.getStringExtra("REGION");

        txtProfilNom.setText(nom != null ? nom : "Agriculteur");
        txtProfilTelephone.setText(telephone != null ? telephone : "0600000000");
        txtProfilRole.setText(role != null ? role : "Agriculteur");
        txtProfilRegion.setText(region != null ? region : "Casablanca-Settat");

        // 2. Configuration du ListView en mode choix multiple (Chapitre 2 - ArrayAdapter)
        String[] cultures = {"Tomate", "Olivier", "Agrumes", "Pomme de terre", "Vigne", "Blé"};
        listViewCultures.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_multiple_choice,
                cultures
        );
        listViewCultures.setAdapter(adapter);
        listViewCultures.setItemChecked(0, true); // Tomate cochée par défaut

        // 3. Parcourir les éléments cochés avec SparseBooleanArray
        btnEnregistrerCultures.setOnClickListener(v -> {
            SparseBooleanArray selected = listViewCultures.getCheckedItemPositions();
            StringBuilder choix = new StringBuilder();
            for (int i = 0; i < cultures.length; i++) {
                if (selected.get(i)) {
                    if (choix.length() > 0) {
                        choix.append(", ");
                    }
                    choix.append(cultures[i]);
                }
            }

            if (choix.length() == 0) {
                Toast.makeText(this, "Aucune culture sélectionnée", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Cultures suivies : " + choix.toString(), Toast.LENGTH_LONG).show();
            }
        });

        // 4. Déconnexion avec AlertDialog de confirmation
        btnDeconnexionProfil.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.dialog_confirm_titre))
                    .setMessage(getString(R.string.dialog_logout_msg))
                    .setPositiveButton(getString(R.string.dialog_oui), (dialog, which) -> {
                        Intent loginIntent = new Intent(ProfileActivity.this, LoginActivity.class);
                        loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(loginIntent);
                        finish();
                    })
                    .setNegativeButton(getString(R.string.dialog_non), (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
