/*----------- Sample employees ---------------*/
INSERT INTO employees (first_name, last_name, date_of_birth, username, password_hash)
VALUES
    ('Rachel', 'Green', '1995-04-12', 'rgreen', 'hash_rachel'),
    ('Jordan', 'Lee', '1990-09-03', 'jlee', 'hash_jordan');

/*----------- Sample customers ---------------*/
INSERT INTO customers (first_name, last_name, date_of_birth, username, password_hash, ssn)
VALUES
    ('Alice', 'Nguyen', '1998-02-14', 'alice', 'hash_alice', '111-22-3333'),
    ('Bob', 'Martinez', '1992-07-21', 'bob', 'hash_bob', '222-33-4444');

/*----------- Sample accounts ---------------*/
INSERT INTO accounts (account_num, routing_num, customer_id, account_type, status, balance)
VALUES
    (1000000001, '021000021', 1, 'CHECKING', 'ACTIVE', 1500.00),
    (1000000002, '021000021', 1, 'SAVINGS',  'ACTIVE', 5000.00),
    (1000000003, '021000021', 2, 'CHECKING', 'ACTIVE', 800.00);

/*----------- Sample transactions ---------------*/
INSERT INTO transactions (
    transaction_type, amount, resulting_balance,
    sender_account_num, sender_routing,
    receiver_account_num, receiver_routing,
    initiated_by_employee_id
)
VALUES
    -- Alice checking: deposit $500 -> balance 1500
    ('DEPOSIT', 500.00, 1500.00,
     1000000001, '021000021',
     NULL, NULL,
     1),

    -- Alice savings: deposit $1000 -> balance 5000
    ('DEPOSIT', 1000.00, 5000.00,
     1000000002, '021000021',
     NULL, NULL,
     NULL),

    -- Transfer $200 from Alice checking -> Bob checking
    ('TRANSFER_OUT', 200.00, 1300.00,
     1000000001, '021000021',
     1000000003, '021000021',
     NULL),

    ('TRANSFER_IN', 200.00, 1000.00,
     1000000003, '021000021',
     1000000001, '021000021',
     NULL);