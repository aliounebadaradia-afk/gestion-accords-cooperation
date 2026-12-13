# 05 – Guide d'installation et d'utilisation

## 1. Prérequis techniques

- **Java JDK 21** et **Apache Maven** (ou wrapper `mvnw.cmd`)
- **Node.js (v20+)** et **npm (v10+)**
- **PostgreSQL 16 / 18**
- **Navigateur web moderne**

---

## 2. Configuration de la base de données PostgreSQL

1. Créer la base de données `gestion_accords_cooperation` :
   ```sql
   CREATE DATABASE gestion_accords_cooperation;
   ```
2. Exécuter le script SQL d'initialisation [schema.sql](file:///c:/Users/HP/Documents/gestion-accords-cooperation/database/schema.sql) sur la base `gestion_accords_cooperation` afin de créer les 7 tables (`partenaire`, `accord`, `document_accord`, `comite_suivi`, `accord_comite`, `activite`, `utilisateur`) et les index associés.

---

## 3. Démarrage du backend Spring Boot (port 8081)

Le fichier [application.properties](file:///c:/Users/HP/Documents/gestion-accords-cooperation/backend/gestion-accords-api/src/main/resources/application.properties) lit le mot de passe PostgreSQL depuis la variable d'environnement `DB_PASSWORD`, et [SecurityConfig.java](file:///c:/Users/HP/Documents/gestion-accords-cooperation/backend/gestion-accords-api/src/main/java/sn/unchk/gestionaccords/config/SecurityConfig.java) lit le mot de passe administrateur depuis `ADMIN_PASSWORD`.

Dans un terminal PowerShell :

```powershell
cd backend\gestion-accords-api
$env:DB_PASSWORD="votre_mot_de_passe_postgres"
$env:ADMIN_PASSWORD="votre_mot_de_passe_admin"
mvn spring-boot:run
```

L'API REST est alors accessible sur `http://localhost:8081/api`.
Les fichiers PDF téléversés sont enregistrés dans le répertoire configuré par `app.upload.dir` (par défaut `uploads/documents`).

---

## 4. Démarrage du frontend Angular (port 4200)

Dans un second terminal :

```powershell
cd frontend
npm install
npm start
```

L'application web est accessible sur `http://localhost:4200`.

---

## 5. Guide d'utilisation

### A. Espace public (sans connexion)
- **Tableau de bord** : vue synthétique des accords publiés, répartition par statut et principaux pays partenaires.
- **Accès public** : consultation des accords dont le champ `publie` est à `true`, avec filtrage rapide et ouverture de la fiche détaillée.
- **Recherche multicritère** : recherche sur les accords publiés par référence, titre, partenaire, pays, statut, type d'accord et date de signature.

### B. Espace administrateur (après connexion)
1. Cliquer sur **Connexion administrateur** dans le menu latéral ou **Se connecter** dans l'en-tête.
2. Saisir l'identifiant `admin` et le mot de passe défini dans `ADMIN_PASSWORD`.
3. Fonctionnalités disponibles :
   - **Accords** : créer, modifier, consulter la fiche détaillée, publier/dépublier ou supprimer (avec confirmation) un accord.
   - **Fiche détaillée d'un accord** : consultation complète des métadonnées, coordonnées du partenaire, onglets intégrés **Activités**, **Comités de suivi** et **Documents PDF**.
   - **Activités** : planifier des activités liées à un accord, suivre et modifier leurs statuts (`PROGRAMMEE`, `EN_COURS`, `REALISEE`, `ANNULEE`), modifier ou supprimer une activité.
   - **Comités de suivi** : créer, modifier, supprimer des comités et les associer ou dissocier aux accords.
   - **Documents PDF** : joindre des fichiers PDF (contrôle d'extension, signature `%PDF-` et taille max 20 Mo), les consulter dans le navigateur, les télécharger ou les supprimer.
   - **Partenaires** : ajouter, modifier et supprimer les établissements partenaires.
   - **Recherche multicritère** : recherche combinée sur tous les accords (publiés et privés) avec bouton de réinitialisation.

---

## 6. Vérification et tests

- **Backend (tests unitaires des services)** :
  ```powershell
  cd backend\gestion-accords-api
  mvn test "-Dtest=AccordServiceTest,ActiviteEtDocumentServiceTest"
  ```
- **Frontend (tests unitaires Vitest et build de production)** :
  ```powershell
  cd frontend
  npm test -- --watch=false
  npm run build
  ```
