# AgriTech Maroc — TP1 Développement Mobile (Java & XML)

Ce projet Android Studio a été conçu et synchronisé avec le cours **Développement Mobile (Séance 1 & Chapitre 2)** afin de répondre à **100 % des exigences du TP1** pour le projet **AgriTech Maroc**.

---

## Correspondance Cours / TP1 / Code du Projet

| Notion du cours & TP1 | Fichier(s) concerné(s) | Détails d'implémentation |
| :--- | :--- | :--- |
| **Structure Empty Views Activity (Java + XML)** | Toutes les activités (`com.emsi.agritechmaroc`) | Héritage de `AppCompatActivity`, `setContentView()`, `findViewById()` |
| **Commentaires d'en-tête obligatoires** | Tous les fichiers `.java` et `.xml` | Modèle TP1 (`Projet`, `Fichier`, `Description`, `Responsable(s)`) |
| **FrameLayout (superposition)** | `activity_splash.xml` / `SplashActivity.java` | Fond dégradé + logo/slogan centrés + bouton *Commencer* en bas |
| **ConstraintLayout** | `activity_login.xml` / `LoginActivity.java` | Connexion avec contraintes `Start/End/Top/Bottom` et `0dp` |
| **LinearLayout + ScrollView** | `activity_register.xml`, `activity_main.xml`, `activity_diagnostic.xml`, `activity_history.xml` | Orientation verticale/horizontale et partage d'espace `layout_weight` |
| **TableLayout** | `activity_result.xml`, `activity_profile.xml` | Fiche technique du diagnostic et tableau d'informations profil (`stretchColumns="1"`) |
| **Widgets de base** | `LoginActivity`, `RegisterActivity`, `DiagnosticActivity` | `TextView`, `EditText`, `Button`, `ImageView`, `RadioGroup`/`RadioButton`, `CheckBox`, `Spinner` |
| **Données fictives + ListView + ArrayAdapter** | `HistoryActivity.java`, `ProfileActivity.java` | `ArrayList`, `simple_list_item_2` avec `getView()`, `simple_list_item_multiple_choice` + `SparseBooleanArray`, `notifyDataSetChanged()` |
| **Navigation & Intent** | Toutes les activités | `Intent` explicite, `putExtra()`, `getStringExtra()`, `getIntExtra()`, `finish()` |
| **Ressources centralisées & Shape** | `strings.xml`, `colors.xml`, `themes.xml`, `res/drawable/*.xml` | Formes `<shape>` (`bg_button_primary`, `bg_card_surface`, etc.), icônes vectorielles |
| **Toolbar & Options Menu** | `MainActivity.java`, `menu_options.xml` | `setSupportActionBar()`, `onCreateOptionsMenu()`, `onOptionsItemSelected()`, `onSupportNavigateUp()` |
| **PopupMenu** | `MainActivity.java`, `HistoryActivity.java` | `PopupMenu` associé aux boutons *Actions rapides* et *Options liste* |
| **Boîtes de dialogue** | `MainActivity`, `DiagnosticActivity`, `ResultActivity`, `HistoryActivity`, `ProfileActivity` | `AlertDialog` (confirmation, info, liste `setItems`), `DatePickerDialog`, `TimePickerDialog` |
| **Cycle de vie d'une Activity** | `MainActivity.java` | Redéfinition de `onStart()`, `onResume()`, `onPause()`, `onStop()`, `onRestart()`, `onDestroy()` (Logcat tag `CycleDeVie_Main` + affichage à l'écran) |

---

## Test du changement d'orientation (Partie 3.6 du TP1)
1. Lancez l'application et connectez-vous (téléphone quelconque + mot de passe d'au moins 5 caractères).
2. Sur `MainActivity`, ouvrez **Logcat** dans Android Studio et filtrez sur `CycleDeVie_Main`.
3. Effectuez une rotation de l'émulateur / téléphone (Portrait → Paysage) : vous observerez la destruction puis la recréation de l'activité (`onPause()` → `onStop()` → `onDestroy()` → `onCreate()` → `onStart()` → `onResume()`).
