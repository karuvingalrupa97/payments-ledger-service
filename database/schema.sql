
CREATE TABLE accounts (
                          account_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

                          account_holder VARCHAR(100) NOT NULL,

                          balance NUMERIC(19, 2) NOT NULL DEFAULT 0.00,

                          created_at TIMESTAMP WITH TIME ZONE
                                                      NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT chk_account_balance
                              CHECK (balance >= 0)
);


CREATE TABLE ledger_entries (
                                entry_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

                                transaction_id UUID NOT NULL,

                                account_id BIGINT NOT NULL,

                                entry_type VARCHAR(10) NOT NULL,

                                amount NUMERIC(19, 2) NOT NULL,

                                created_at TIMESTAMP WITH TIME ZONE
                                    NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                CONSTRAINT fk_ledger_account
                                    FOREIGN KEY (account_id)
                                        REFERENCES accounts(account_id),

                                CONSTRAINT chk_entry_type
                                    CHECK (entry_type IN ('DEBIT', 'CREDIT')),

                                CONSTRAINT chk_entry_amount
                                    CHECK (amount > 0)
);

CREATE INDEX idx_ledger_account_created
    ON ledger_entries(account_id, created_at DESC);

CREATE INDEX idx_ledger_transaction
    ON ledger_entries(transaction_id);