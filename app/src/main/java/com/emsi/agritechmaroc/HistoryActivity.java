/*
 * Projet : AgriTech Maroc
 * Fichier : HistoryActivity.java
 * Description : Historique & Catalogue avec ListView, ArrayAdapter (simple_list_item_2), notifyDataSetChanged(), PopupMenu et AlertDialog
 * Responsable(s) :
 * - Azalmi Aboubaker
 * - Jakani Mohamed
 */
package com.emsi.agritechmaroc;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    private ArrayList<String> listeMaladies;
    private ArrayList<String> listeDetails;
    private ArrayAdapter<String> adapter;

    private String nomUtilisateur;
    private String telephoneUtilisateur;
    private String roleUtilisateur;
    private String regionUtilisateur;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Configuration de la Toolbar avec flèche retour
        Toolbar toolbar = findViewById(R.id.toolbarHistory);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.title_historique));
        }

        Intent intentRecu = getIntent();
        if (intentRecu != null) {
            nomUtilisateur = intentRecu.getStringExtra("NOM");
            telephoneUtilisateur = intentRecu.getStringExtra("TELEPHONE");
            roleUtilisateur = intentRecu.getStringExtra("ROLE");
            regionUtilisateur = intentRecu.getStringExtra("REGION");
        }

        // Récupération des composants graphiques
        EditText etNouvelleObservation = findViewById(R.id.etNouvelleObservation);
        Button btnAjouterObservation = findViewById(R.id.btnAjouterObservation);
        Button btnPopupHistorique = findViewById(R.id.btnPopupHistorique);
        ListView listViewHistorique = findViewById(R.id.listViewHistorique);

        // 1. Initialisation des données fictives dans des ArrayList
        listeMaladies = new ArrayList<>();
        listeDetails = new ArrayList<>();
        initialiserDonneesFictives();

        // 2. Création de l'ArrayAdapter avec simple_list_item_2 et redéfinition de getView()
        adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_2,
                android.R.id.text1,
                listeMaladies
        ) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View ligne = super.getView(position, convertView, parent);
                TextView text2 = ligne.findViewById(android.R.id.text2);
                text2.setText(listeDetails.get(position));
                return ligne;
            }
        };

        listViewHistorique.setAdapter(adapter);

        // 3. Sélection d'un élément dans le ListView -> affichage des détails et option de suppression
        listViewHistorique.setOnItemClickListener((parent, view, position, id) -> {
            String maladie = listeMaladies.get(position);
            String detail = listeDetails.get(position);

            new AlertDialog.Builder(this)
                    .setTitle(maladie)
                    .setMessage("Détails enregistrés :\n" + detail)
                    .setPositiveButton("Fermer", (dialog, which) -> dialog.dismiss())
                    .setNegativeButton(getString(R.string.dialog_supprimer), (dialog, which) ->
                            confirmerSuppression(position))
                    .show();
        });

        // 4. Ajout d'une nouvelle observation et actualisation avec notifyDataSetChanged()
        btnAjouterObservation.setOnClickListener(v -> {
            String observation = etNouvelleObservation.getText().toString().trim();
            if (observation.isEmpty()) {
                Toast.makeText(this, "Veuillez saisir le nom d'une observation", Toast.LENGTH_SHORT).show();
                return;
            }

            listeMaladies.add(0, observation);
            listeDetails.add(0, "Ajout manuel • Statut : En attente d'analyse");
            adapter.notifyDataSetChanged(); // Actualisation obligatoire de l'affichage
            etNouvelleObservation.setText("");
            Toast.makeText(this, "Observation ajoutée : " + observation, Toast.LENGTH_SHORT).show();
        });

        // 5. PopupMenu sur le bouton Options liste
        btnPopupHistorique.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(HistoryActivity.this, btnPopupHistorique);
            popup.getMenuInflater().inflate(R.menu.menu_popup_history, popup.getMenu());

            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.popup_ajouter_exemple) {
                    listeMaladies.add("Rouille brune du blé");
                    listeDetails.add("Blé • Confiance : 88% • 03/12/2026");
                    adapter.notifyDataSetChanged();
                    return true;
                } else if (id == R.id.popup_supprimer_dernier) {
                    if (!listeMaladies.isEmpty()) {
                        confirmerSuppression(listeMaladies.size() - 1);
                    } else {
                        Toast.makeText(this, "La liste est déjà vide", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (id == R.id.popup_reinitialiser) {
                    initialiserDonneesFictives();
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Liste réinitialisée", Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            });

            popup.show();
        });
    }

    private void initialiserDonneesFictives() {
        listeMaladies.clear();
        listeDetails.clear();

        listeMaladies.add("Mildiou de la tomate");
        listeDetails.add("Tomate • Confiance : 92% • 01/12/2026");

        listeMaladies.add("Oïdium de la vigne");
        listeDetails.add("Vigne • Confiance : 74% (Escalade Expert) • 28/11/2026");

        listeMaladies.add("Œil de paon de l'olivier");
        listeDetails.add("Olivier • Confiance : 89% • 25/11/2026");

        listeMaladies.add("Alternariose (Pomme de terre)");
        listeDetails.add("Pomme de terre • Confiance : 85% • 20/11/2026");

        listeMaladies.add("Feuille saine (Agrumes)");
        listeDetails.add("Agrumes • Confiance : 97% • 18/11/2026");
    }

    private void confirmerSuppression(int position) {
        String nom = listeMaladies.get(position);
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_confirm_titre))
                .setMessage("Supprimer « " + nom + " » de l'historique ?")
                .setPositiveButton(getString(R.string.dialog_supprimer), (dialog, which) -> {
                    listeMaladies.remove(position);
                    listeDetails.remove(position);
                    adapter.notifyDataSetChanged(); // Actualisation après suppression
                    Toast.makeText(this, "Élément supprimé", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.dialog_annuler), (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_profil) {
            Intent profileIntent = new Intent(HistoryActivity.this, ProfileActivity.class);
            if (nomUtilisateur != null) profileIntent.putExtra("NOM", nomUtilisateur);
            if (telephoneUtilisateur != null) profileIntent.putExtra("TELEPHONE", telephoneUtilisateur);
            if (roleUtilisateur != null) profileIntent.putExtra("ROLE", roleUtilisateur);
            if (regionUtilisateur != null) profileIntent.putExtra("REGION", regionUtilisateur);
            startActivity(profileIntent);
            return true;
        } else if (id == R.id.action_apropos) {
            new AlertDialog.Builder(this)
                    .setTitle("À propos d'AgriTech Maroc")
                    .setMessage("Application de diagnostic phytosanitaire destinée aux agriculteurs marocains.\n\nModule Développement Mobile - TP1 (EMSI).")
                    .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                    .show();
            return true;
        } else if (id == R.id.action_deconnexion) {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.dialog_confirm_titre))
                    .setMessage(getString(R.string.dialog_logout_msg))
                    .setPositiveButton(getString(R.string.dialog_oui), (dialog, which) -> {
                        Intent loginIntent = new Intent(HistoryActivity.this, LoginActivity.class);
                        loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(loginIntent);
                        finish();
                    })
                    .setNegativeButton(getString(R.string.dialog_non), (dialog, which) -> dialog.dismiss())
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
