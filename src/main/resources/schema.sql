CREATE TABLE credit_request (
    id UUID PRIMARY KEY,
    customer_ref VARCHAR(64) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    term_months INT NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING'
);

CREATE TABLE decision_log (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    request_id UUID NOT NULL REFERENCES credit_request(id),
    outcome VARCHAR(16) NOT NULL,
    reviewer VARCHAR(64) NOT NULL,
    reason VARCHAR(255),
    decided_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
