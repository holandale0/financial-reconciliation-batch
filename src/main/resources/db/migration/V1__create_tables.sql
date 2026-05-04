CREATE TABLE IF NOT EXISTS transactions (
    id          VARCHAR(36)    PRIMARY KEY,
    external_id VARCHAR(100)   NOT NULL,
    amount      NUMERIC(19, 2) NOT NULL,
    status      VARCHAR(20)    NOT NULL,
    date        TIMESTAMP,
    CONSTRAINT uq_transactions_external_id UNIQUE (external_id)
);

CREATE TABLE IF NOT EXISTS reconciliation_results (
    id              VARCHAR(36)    PRIMARY KEY,
    transaction_id  VARCHAR(36),
    external_id     VARCHAR(100),
    amount_internal NUMERIC(19, 2),
    amount_external NUMERIC(19, 2),
    status_internal VARCHAR(20),
    status_external VARCHAR(20),
    result          VARCHAR(50)    NOT NULL,
    reason          VARCHAR(255),
    created_at      TIMESTAMP      NOT NULL DEFAULT NOW()
);
