/* password_hash values are Argon2 hashes made with the pepper in pepper.properties.
   Sample passwords: rgreen/hash_rachel, jlee/hash_jordan, alice/hash_alice, bob/hash_bob */

/*----------- Sample employees ---------------*/
INSERT INTO employees (first_name, last_name, date_of_birth, username, password_hash)
VALUES
    ('Rachel', 'Green', '1995-04-12', 'rgreen', '$argon2id$v=19$m=15360,t=2,p=1$/WD1ex9R5bfge9lgZHGKQLgeZspfXPDVgY0wrQUcQac$KhfM9mIfNK1vBTM8bZ/U9r+jXnXEHjdGGNu+8J1jeaY'),
    ('Jordan', 'Lee', '1990-09-03', 'jlee', '$argon2id$v=19$m=15360,t=2,p=1$9JnxAB/xbNSB1UVl/owtM+NYESRHyDrNkTBLBu9g6Yk$+VbDa995xK6PPhQ/VXniY3hh5hKeEwBWd0zqwNcxloo');

/*----------- Sample customers ---------------*/
INSERT INTO customers (first_name, last_name, date_of_birth, username, password_hash, ssn)
VALUES
    ('Alice', 'Nguyen', '1998-02-14', 'alice', '$argon2id$v=19$m=15360,t=2,p=1$S3cnZNTkHZlCFXz2KRyqbDVbPMtK7IoQLTjWJBgRSC0$0XJYQvAYDyX+3R6QQZe13dqUYqRNyJTt9Kun66qiN9M', '111-22-3333'),
    ('Bob', 'Martinez', '1992-07-21', 'bob', '$argon2id$v=19$m=15360,t=2,p=1$b57MyBFGf6MCWLJE3ymxuViSLE32LPoO6yZEpunRRQw$2vELQ0ekoUjS3YzvzBhIZCXIm41iXV8GXQTAvHdaqJo', '222-33-4444');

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