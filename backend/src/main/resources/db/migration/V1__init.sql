CREATE TABLE projet (
    id           BIGSERIAL PRIMARY KEY,
    nom          VARCHAR(160) NOT NULL,
    client_nom   VARCHAR(160) NOT NULL,
    description  VARCHAR(2000),
    token_client VARCHAR(64) NOT NULL UNIQUE,
    statut       VARCHAR(20) NOT NULL,
    cree_le      TIMESTAMP NOT NULL,
    cloture_le   TIMESTAMP
);

CREATE TABLE point_recette (
    id           BIGSERIAL PRIMARY KEY,
    projet_id    BIGINT NOT NULL REFERENCES projet(id) ON DELETE CASCADE,
    ordre        INT NOT NULL,
    titre        VARCHAR(200) NOT NULL,
    description  VARCHAR(2000),
    statut       VARCHAR(20) NOT NULL,
    commentaire  VARCHAR(2000),
    capture      BYTEA,
    capture_type VARCHAR(30),
    decide_le    TIMESTAMP
);
CREATE INDEX idx_point_projet ON point_recette(projet_id, ordre);

-- Journal : chaque décision du client est conservée, même si elle est ensuite revue.
CREATE TABLE decision (
    id           BIGSERIAL PRIMARY KEY,
    point_id     BIGINT NOT NULL REFERENCES point_recette(id) ON DELETE CASCADE,
    statut       VARCHAR(20) NOT NULL,
    commentaire  VARCHAR(2000),
    avec_capture BOOLEAN NOT NULL,
    prise_le     TIMESTAMP NOT NULL
);
