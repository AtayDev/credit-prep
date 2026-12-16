CREATE TABLE credit_request (
    id UUID PRIMARY KEY,
    customer_ref VARCHAR(64) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    term_months INT NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING'
);
