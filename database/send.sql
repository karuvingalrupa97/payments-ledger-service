
-- Insert sample accounts

INSERT INTO accounts (account_holder, balance)
VALUES
    ('Alice Johnson', 1000.00),
    ('Bob Smith', 500.00);

-- Record opening balances in the ledger

INSERT INTO ledger_entries
(transaction_id, account_id, entry_type, amount)
SELECT
    '11111111-1111-4111-8111-111111111111',
    account_id,
    'CREDIT',
    1000.00
FROM accounts
WHERE account_holder = 'Alice Johnson';

INSERT INTO ledger_entries
(transaction_id, account_id, entry_type, amount)
SELECT
    '22222222-2222-4222-8222-222222222222',
    account_id,
    'CREDIT',
    500.00
FROM accounts
WHERE account_holder = 'Bob Smith';
