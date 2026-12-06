/*
 * Projet : AgriTech Maroc
 * Fichier : SplashActivity.java
 * Description : Activité de démarrage avec FrameLayout et redirection vers la connexion
 * Responsable(s) :
 * - Azalmi Aboubaker
 * - Jakani Mohamed
 */
package com.emsi.agritechmaroc;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Récupérer le bouton Commencer déclaré dans le FrameLayout
        Button btnCommencer = findViewById(R.id.btnCommencer);

        // Ouvrir LoginActivity lors du clic sur Commencer
        btnCommencer.setOnClickListener(v -> {
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
