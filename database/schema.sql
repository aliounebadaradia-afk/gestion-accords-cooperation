
-- ============================================================
-- PROJET : Gestion des accords de coopération
-- Base de données : gestion_accords_cooperation
-- SGBD : PostgreSQL 18
-- Version : 1.0
-- ============================================================

-- 1. TABLE DES PARTENAIRES
CREATE TABLE IF NOT EXISTS partenaire (
    id_partenaire BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    type_partenaire VARCHAR(50) NOT NULL,
    pays VARCHAR(100) NOT NULL,
    ville VARCHAR(100),
    adresse TEXT,
    email VARCHAR(150),
    telephone VARCHAR(30),
    site_web VARCHAR(255),
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. TABLE DES ACCORDS
CREATE TABLE IF NOT EXISTS accord (
    id_accord BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reference VARCHAR(100) NOT NULL UNIQUE,
    titre VARCHAR(200) NOT NULL,
    objet TEXT NOT NULL,
    type_accord VARCHAR(100),
    date_signature DATE NOT NULL,
    date_debut DATE,
    date_fin DATE,
    statut VARCHAR(30) NOT NULL DEFAULT 'ACTIF',
    publie BOOLEAN NOT NULL DEFAULT FALSE,
    observations TEXT,
    id_partenaire BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_accord_partenaire
        FOREIGN KEY (id_partenaire)
        REFERENCES partenaire(id_partenaire),

    CONSTRAINT chk_accord_dates
        CHECK (
            date_fin IS NULL
            OR date_debut IS NULL
            OR date_fin >= date_debut
        ),

    CONSTRAINT chk_accord_statut
        CHECK (statut IN (
            'EN_PREPARATION',
            'ACTIF',
            'EXPIRE',
            'SUSPENDU',
            'RESILIE'
        ))
);

-- 3. TABLE DES DOCUMENTS SCANNES
CREATE TABLE IF NOT EXISTS document_accord (
    id_document BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom_fichier VARCHAR(255) NOT NULL,
    chemin_stockage VARCHAR(500) NOT NULL,
    type_mime VARCHAR(100),
    taille_octets BIGINT,
    date_ajout TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_accord BIGINT NOT NULL,

    CONSTRAINT fk_document_accord
        FOREIGN KEY (id_accord)
        REFERENCES accord(id_accord)
        ON DELETE CASCADE,

    CONSTRAINT chk_document_taille
        CHECK (taille_octets IS NULL OR taille_octets >= 0)
);

-- 4. TABLE DES COMITES DE SUIVI
CREATE TABLE IF NOT EXISTS comite_suivi (
    id_comite BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    responsable VARCHAR(150),
    email_contact VARCHAR(150),
    telephone_contact VARCHAR(30),
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 5. TABLE D'ASSOCIATION ACCORD / COMITE
CREATE TABLE IF NOT EXISTS accord_comite (
    id_accord BIGINT NOT NULL,
    id_comite BIGINT NOT NULL,
    date_association DATE NOT NULL DEFAULT CURRENT_DATE,
    observations TEXT,

    PRIMARY KEY (id_accord, id_comite),

    CONSTRAINT fk_ac_id_accord
        FOREIGN KEY (id_accord)
        REFERENCES accord(id_accord)
        ON DELETE CASCADE,

    CONSTRAINT fk_ac_id_comite
        FOREIGN KEY (id_comite)
        REFERENCES comite_suivi(id_comite)
        ON DELETE CASCADE
);

-- 6. TABLE DES ACTIVITES
CREATE TABLE IF NOT EXISTS activite (
    id_activite BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    intitule VARCHAR(200) NOT NULL,
    description TEXT,
    date_prevue DATE,
    date_realisation DATE,
    statut VARCHAR(30) NOT NULL DEFAULT 'PROGRAMMEE',
    responsable VARCHAR(150),
    observations TEXT,
    id_accord BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_activite_accord
        FOREIGN KEY (id_accord)
        REFERENCES accord(id_accord)
        ON DELETE CASCADE,

    CONSTRAINT chk_activite_statut
        CHECK (statut IN (
            'PROGRAMMEE',
            'EN_COURS',
            'REALISEE',
            'ANNULEE'
        ))
);

-- 7. TABLE DES UTILISATEURS
CREATE TABLE IF NOT EXISTS utilisateur (
    id_utilisateur BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom_complet VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'LECTEUR',
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_utilisateur_role
        CHECK (role IN (
            'ADMINISTRATEUR',
            'GESTIONNAIRE',
            'LECTEUR'
        ))
);

-- ============================================================
-- 8. INDEX POUR ACCELERER LES RECHERCHES
-- ============================================================

CREATE INDEX IF NOT EXISTS idx_accord_reference
    ON accord(reference);

CREATE INDEX IF NOT EXISTS idx_accord_titre
    ON accord(titre);

CREATE INDEX IF NOT EXISTS idx_accord_date_signature
    ON accord(date_signature);

CREATE INDEX IF NOT EXISTS idx_accord_statut
    ON accord(statut);

CREATE INDEX IF NOT EXISTS idx_accord_partenaire
    ON accord(id_partenaire);

CREATE INDEX IF NOT EXISTS idx_accord_publication
    ON accord(publie);

CREATE INDEX IF NOT EXISTS idx_partenaire_pays
    ON partenaire(pays);

CREATE INDEX IF NOT EXISTS idx_activite_accord
    ON activite(id_accord);

CREATE INDEX IF NOT EXISTS idx_document_accord
    ON document_accord(id_accord);

-- ============================================================
-- FIN DU SCRIPT
-- ============================================================
