/*
 * Projet : AgriTech Maroc
 * Fichier : RegisterActivity.java
 * Description : Activité d'inscription (Spinner des régions, RadioGroup, CheckBox et Intent)
 * Responsable(s) :
 * - Azalmi Aboubaker
 * - Jakani Mohamed
 */
package com.emsi.agritechmaroc;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class RegisterActivity extends AppCompatActivity {

    private String regionSelectionnee = "Casablanca-Settat";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Configuration de la Toolbar avec flèche de retour (Navigation Up)
        Toolbar toolbar = findViewById(R.id.toolbarRegister);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.register_title));
        }

        // Récupération des champs du formulaire
        EditText etPrenom = findViewById(R.id.etPrenom);
        EditText etNom = findViewById(R.id.etNom);
        EditText etPhone = findViewById(R.id.etPhoneRegister);
        EditText etPassword = findViewById(R.id.etPasswordRegister);
        Spinner spinnerRegion = findViewById(R.id.spinnerRegion);
        RadioGroup rgRole = findViewById(R.id.rgRoleRegister);
        CheckBox chkConditions = findViewById(R.id.chkConditions);
        Button btnCreerCompte = findViewById(R.id.btnCreerCompte);
        TextView tvRetourConnexion = findViewById(R.id.tvRetourConnexion);

        // Initialisation des régions marocaines dans un tableau Java + ArrayAdapter
        String[] regions = {
                "Casablanca-Settat",
                "Rabat-Salé-Kénitra",
                "Fès-Meknès",
                "Marrakech-Safi",
                "Souss-Massa",
                "Tanger-Tétouan-Al Hoceïma",
                "Oriental"
        };

        ArrayAdapter<String> adapterRegion = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                regions
        );
        adapterRegion.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRegion.setAdapter(adapterRegion);

        spinnerRegion.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                regionSelectionnee = regions[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Bouton Créer mon compte
        btnCreerCompte.setOnClickListener(v -> {
            String prenom = etPrenom.getText().toString().trim();
            String nom = etNom.getText().toString().trim();
            String telephone = etPhone.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (prenom.isEmpty() || nom.isEmpty() || telephone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, getString(R.string.err_champs_vides), Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 5) {
                Toast.makeText(this, getString(R.string.err_password_court), Toast.LENGTH_SHORT).show();
                return;
            }

            if (!chkConditions.isChecked()) {
                Toast.makeText(this, getString(R.string.err_conditions), Toast.LENGTH_SHORT).show();
                return;
            }

            int idRole = rgRole.getCheckedRadioButtonId();
            String role = (idRole == R.id.rbExpertReg) ? "Expert Agronome" : "Agriculteur";

            // Navigation vers MainActivity avec les informations saisies
            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
            intent.putExtra("NOM", prenom + " " + nom);
            intent.putExtra("TELEPHONE", telephone);
            intent.putExtra("ROLE", role);
            intent.putExtra("REGION", regionSelectionnee);
            startActivity(intent);
            finish();
        });

        // Retour à l'écran de connexion
        tvRetourConnexion.setOnClickListener(v -> finish());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
