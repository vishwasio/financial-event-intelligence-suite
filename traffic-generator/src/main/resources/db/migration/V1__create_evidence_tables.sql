CREATE TABLE customers (
                           id UUID PRIMARY KEY,
                           display_name VARCHAR(255) NOT NULL
);

CREATE TABLE bank_accounts (
                               id UUID PRIMARY KEY,
                               owner_id UUID NOT NULL REFERENCES customers(id),
                               bank_identifier VARCHAR(255) NOT NULL,
                               account_number VARCHAR(255) NOT NULL
);

CREATE TABLE payment_requests (
                                  id UUID PRIMARY KEY,
                                  customer_id UUID NOT NULL REFERENCES customers(id),
                                  bank_account_id UUID NOT NULL REFERENCES bank_accounts(id),
                                  amount NUMERIC(19, 4) NOT NULL,
                                  currency_code VARCHAR(3) NOT NULL,
                                  status VARCHAR(32) NOT NULL,
                                  created_at TIMESTAMPTZ NOT NULL,
                                  settled_at TIMESTAMPTZ
);

CREATE TABLE processing_attempts (
                                     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                     payment_request_id UUID NOT NULL REFERENCES payment_requests(id),
                                     hop VARCHAR(32) NOT NULL,
                                     outcome VARCHAR(16) NOT NULL,
                                     failure_reason VARCHAR(32),
                                     occurred_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_processing_attempts_payment_request_id ON processing_attempts(payment_request_id);
CREATE INDEX idx_bank_accounts_owner_id ON bank_accounts(owner_id);
