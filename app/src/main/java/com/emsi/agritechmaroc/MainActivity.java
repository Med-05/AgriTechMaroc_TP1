/*
 * Projet : AgriTech Maroc
 * Fichier : MainActivity.java
 * Description : Écran d'accueil épuré (navigation inférieure, AlertDialog déconnexion et suivi du cycle de vie)
 * Responsable(s) :
 * - Azalmi Aboubaker
 * - Jakani Mohamed
 */
package com.emsi.agritechmaroc;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "CycleDeVie_Main";

    private String nomUtilisateur = "Utilisateur";
    private String telephoneUtilisateur = "0600000000";
    private String roleUtilisateur = "Agriculteur";
    private String regionUtilisateur = "Casablanca-Settat";

    private BottomNavigationView bottomNavMain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView txtBienvenue = findViewById(R.id.txtBienvenue);
        Button btnNouveauDiagnostic = findViewById(R.id.btnNouveauDiagnostic);
        Button btnVoirHistorique = findViewById(R.id.btnVoirHistorique);
        Button btnDeconnexionAccueil = findViewById(R.id.btnDeconnexionAccueil);
        bottomNavMain = findViewById(R.id.bottomNavMain);

        // Récupération des données envoyées par Intent depuis Login/Register
        Intent intentRecu = getIntent();
        if (intentRecu != null) {
            if (intentRecu.getStringExtra("NOM") != null) {
                nomUtilisateur = intentRecu.getStringExtra("NOM");
            }
            if (intentRecu.getStringExtra("TELEPHONE") != null) {
                telephoneUtilisateur = intentRecu.getStringExtra("TELEPHONE");
            }
            if (intentRecu.getStringExtra("ROLE") != null) {
                roleUtilisateur = intentRecu.getStringExtra("ROLE");
            }
            if (intentRecu.getStringExtra("REGION") != null) {
                regionUtilisateur = intentRecu.getStringExtra("REGION");
            }
        }

        txtBienvenue.setText("Marhba " + nomUtilisateur + " !");

        btnNouveauDiagnostic.setOnClickListener(v -> ouvrirDiagnostic());
        btnVoirHistorique.setOnClickListener(v -> ouvrirHistorique());
        btnDeconnexionAccueil.setOnClickListener(v -> confirmerDeconnexion());

        // Configuration de la barre de navigation inférieure
        bottomNavMain.setSelectedItemId(R.id.nav_accueil);
        bottomNavMain.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_accueil) {
                return true;
            } else if (id == R.id.nav_historique) {
                ouvrirHistorique();
                return true;
            } else if (id == R.id.nav_diagnostic) {
                ouvrirDiagnostic();
                return true;
            } else if (id == R.id.nav_profil) {
                ouvrirProfil();
                return true;
            }
            return false;
        });

        Log.d(TAG, "Méthode appelée : onCreate()");
    }

    private void ouvrirDiagnostic() {
        Intent intent = new Intent(MainActivity.this, DiagnosticActivity.class);
        ajouterInfosUtilisateur(intent);
        startActivity(intent);
    }

    private void ouvrirHistorique() {
        Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
        ajouterInfosUtilisateur(intent);
        startActivity(intent);
    }

    private void ouvrirProfil() {
        Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
        ajouterInfosUtilisateur(intent);
        startActivity(intent);
    }

    private void ajouterInfosUtilisateur(Intent intent) {
        intent.putExtra("NOM", nomUtilisateur);
        intent.putExtra("TELEPHONE", telephoneUtilisateur);
        intent.putExtra("ROLE", roleUtilisateur);
        intent.putExtra("REGION", regionUtilisateur);
    }

    private void confirmerDeconnexion() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_confirm_titre))
                .setMessage(getString(R.string.dialog_logout_msg))
                .setPositiveButton(getString(R.string.dialog_oui), (dialog, which) -> {
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(getString(R.string.dialog_non), (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "Méthode appelée : onStart()");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavMain != null && bottomNavMain.getSelectedItemId() != R.id.nav_accueil) {
            bottomNavMain.setSelectedItemId(R.id.nav_accueil);
        }
        Log.d(TAG, "Méthode appelée : onResume()");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "Méthode appelée : onPause()");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "Méthode appelée : onStop()");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "Méthode appelée : onRestart()");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "Méthode appelée : onDestroy() (ex: rotation d'écran ou fermeture)");
        Toast.makeText(getApplicationContext(), "MainActivity : onDestroy()", Toast.LENGTH_SHORT).show();
    }
}
