# 04 – Conception de la base de données

## 1. Présentation

La base de données du projet Gestion des accords de coopération permet de centraliser les informations relatives aux accords signés entre l'UNCHK et ses partenaires nationaux et internationaux.

Le système utilise PostgreSQL comme système de gestion de base de données relationnelle.

## 2. Nom de la base de données

`gestion_accords_cooperation`

## 3. Tables créées

La base de données comporte sept tables principales :

- **partenaire** : informations sur les partenaires de coopération.
- **accord** : informations relatives aux accords de coopération.
- **document_accord** : documents numérisés associés aux accords.
- **comite_suivi** : informations sur les comités de suivi.
- **accord_comite** : association entre les accords et les comités.
- **activite** : activités prévues ou réalisées dans le cadre des accords.
- **utilisateur** : comptes des personnes autorisées à utiliser l'application.

## 4. Relations principales

- Un partenaire peut être associé à plusieurs accords.
- Un accord peut posséder plusieurs documents.
- Un accord peut comporter plusieurs activités.
- Un accord peut être suivi par plusieurs comités.
- Un comité peut suivre plusieurs accords.

## 5. Contraintes et sécurité des données

La base utilise des clés primaires, des clés étrangères, des contraintes d'unicité et des contrôles sur certaines valeurs afin de préserver la cohérence des données.

Les mots de passe des utilisateurs devront être stockés sous forme de condensats sécurisés et non en texte brut.

## 6. État d'avancement

La base de données PostgreSQL a été créée avec succès. Les sept tables ont été vérifiées à l'aide de la commande `\dt` dans PostgreSQL.