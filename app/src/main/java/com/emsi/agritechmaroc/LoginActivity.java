/*
 * Projet : AgriTech Maroc
 * Fichier : LoginActivity.java
 * Description : Activité de connexion (EditText, RadioGroup, CheckBox, validation et Intent)
 * Responsable(s) :
 * - Azalmi Aboubaker
 * - Jakani Mohamed
 */
package com.emsi.agritechmaroc;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 1. Récupération des composants graphiques avec findViewById()
        EditText etTelephone = findViewById(R.id.etTelephone);
        EditText etMotDePasse = findViewById(R.id.etMotDePasse);
        RadioGroup rgRole = findViewById(R.id.rgRole);
        CheckBox chkSeSouvenir = findViewById(R.id.chkSeSouvenir);
        Button btnConnexion = findViewById(R.id.btnConnexion);
        TextView tvInscription = findViewById(R.id.tvInscription);

        // Écouteur sur le changement de profil (RadioGroup)
        rgRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbAgriculteur) {
                Toast.makeText(LoginActivity.this, "Profil : Agriculteur", Toast.LENGTH_SHORT).show();
            } else if (checkedId == R.id.rbExpert) {
                Toast.makeText(LoginActivity.this, "Profil : Expert Agronome", Toast.LENGTH_SHORT).show();
            }
        });

        // 2. Gestion du clic sur le bouton Se connecter
        btnConnexion.setOnClickListener(v -> {
            String telephone = etTelephone.getText().toString().trim();
            String motDePasse = etMotDePasse.getText().toString().trim();

            // Vérification des champs obligatoires (comme dans le cours Séance 1)
            if (telephone.isEmpty() || motDePasse.isEmpty()) {
                Toast.makeText(this, getString(R.string.err_champs_vides), Toast.LENGTH_SHORT).show();
                return;
            }

            if (motDePasse.length() < 5) {
                Toast.makeText(this, getString(R.string.err_password_court), Toast.LENGTH_SHORT).show();
                return;
            }

            // Récupérer le rôle sélectionné dans le RadioGroup
            int idRole = rgRole.getCheckedRadioButtonId();
            String role = (idRole == R.id.rbExpert) ? "Expert Agronome" : "Agriculteur";

            // Vérifier l'état du CheckBox
            if (chkSeSouvenir.isChecked()) {
                Toast.makeText(this, "Session mémorisée", Toast.LENGTH_SHORT).show();
            }

            // 3. Créer l'Intent explicite et transmettre les données avec putExtra()
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("NOM", "Utilisateur");
            intent.putExtra("TELEPHONE", telephone);
            intent.putExtra("ROLE", role);
            intent.putExtra("REGION", "Casablanca-Settat");
            startActivity(intent);
            finish();
        });

        // 4. Lien vers l'écran d'inscription
        tvInscription.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}
