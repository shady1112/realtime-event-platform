CREATE TABLE events (
    id          UUID PRIMARY KEY,
    tenant_id   VARCHAR(64)  NOT NULL,
    type        VARCHAR(128) NOT NULL,
    payload     TEXT         NOT NULL,
    status      VARCHAR(32)  NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL,
    version     BIGINT
);

CREATE INDEX idx_events_tenant_created ON events (tenant_id, created_at);
CREATE INDEX idx_events_tenant_status  ON events (tenant_id, status);
