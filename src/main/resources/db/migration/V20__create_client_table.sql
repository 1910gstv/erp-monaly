CREATE TABLE clients (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         company_id UUID NOT NULL,
                         name VARCHAR(150) NOT NULL,
                         lastname VARCHAR(150) NOT NULL,
                         document VARCHAR(11),
                         email VARCHAR(255),
                         phone VARCHAR(255),
                         created_at TIMESTAMP NOT NULL,
                         updated_at TIMESTAMP NOT NULL,
                         deleted_at TIMESTAMP,

                         CONSTRAINT uq_clients_document UNIQUE (document),
                         CONSTRAINT chk_clients_name_not_blank CHECK (btrim(name) <> ''),
                         CONSTRAINT chk_clients_lastname_not_blank CHECK (btrim(lastname) <> ''),
                         CONSTRAINT chk_clients_timestamps CHECK (updated_at >= created_at),
                         CONSTRAINT chk_clients_deleted_at CHECK (deleted_at IS NULL OR deleted_at >= created_at)
);

CREATE INDEX idx_clients_company_id ON clients (company_id);
CREATE INDEX idx_clients_deleted_at ON clients (deleted_at);