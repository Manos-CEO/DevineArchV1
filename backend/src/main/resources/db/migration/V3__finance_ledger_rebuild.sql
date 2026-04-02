CREATE TABLE ledger_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    code VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    account_type VARCHAR(50) NOT NULL,
    system_account BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_ledger_accounts_tenant_code UNIQUE (tenant_id, code),
    CONSTRAINT fk_ledger_accounts_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
);

CREATE TABLE finance_vouchers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    member_id BIGINT NULL,
    church_id BIGINT NULL,
    branch_id BIGINT NULL,
    created_by_user_id BIGINT NULL,
    voucher_number VARCHAR(100) NOT NULL,
    voucher_type VARCHAR(50) NOT NULL,
    voucher_date DATE NOT NULL,
    reference VARCHAR(255) NULL,
    description TEXT NULL,
    category VARCHAR(255) NULL,
    payment_method VARCHAR(100) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_finance_vouchers_tenant_number UNIQUE (tenant_id, voucher_number),
    CONSTRAINT fk_finance_vouchers_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_finance_vouchers_member FOREIGN KEY (member_id) REFERENCES members(id),
    CONSTRAINT fk_finance_vouchers_church FOREIGN KEY (church_id) REFERENCES churches(id),
    CONSTRAINT fk_finance_vouchers_branch FOREIGN KEY (branch_id) REFERENCES branches(id),
    CONSTRAINT fk_finance_vouchers_created_by FOREIGN KEY (created_by_user_id) REFERENCES users(id)
);

CREATE TABLE ledger_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    voucher_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    side VARCHAR(20) NOT NULL,
    amount DECIMAL(14, 2) NOT NULL,
    line_description VARCHAR(255) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_ledger_entries_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_ledger_entries_voucher FOREIGN KEY (voucher_id) REFERENCES finance_vouchers(id),
    CONSTRAINT fk_ledger_entries_account FOREIGN KEY (account_id) REFERENCES ledger_accounts(id)
);

CREATE TABLE finance_automation_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    debit_account_id BIGINT NOT NULL,
    credit_account_id BIGINT NOT NULL,
    member_id BIGINT NULL,
    church_id BIGINT NULL,
    branch_id BIGINT NULL,
    created_by_user_id BIGINT NULL,
    rule_name VARCHAR(255) NOT NULL,
    rule_type VARCHAR(50) NOT NULL,
    match_value VARCHAR(255) NULL,
    voucher_type VARCHAR(50) NOT NULL,
    description_template VARCHAR(255) NULL,
    reference_template VARCHAR(255) NULL,
    payment_method VARCHAR(100) NULL,
    fixed_amount DECIMAL(14, 2) NULL,
    recurrence_frequency VARCHAR(50) NULL,
    next_run_date DATE NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_finance_automation_rules_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_finance_automation_rules_debit FOREIGN KEY (debit_account_id) REFERENCES ledger_accounts(id),
    CONSTRAINT fk_finance_automation_rules_credit FOREIGN KEY (credit_account_id) REFERENCES ledger_accounts(id),
    CONSTRAINT fk_finance_automation_rules_member FOREIGN KEY (member_id) REFERENCES members(id),
    CONSTRAINT fk_finance_automation_rules_church FOREIGN KEY (church_id) REFERENCES churches(id),
    CONSTRAINT fk_finance_automation_rules_branch FOREIGN KEY (branch_id) REFERENCES branches(id),
    CONSTRAINT fk_finance_automation_rules_created_by FOREIGN KEY (created_by_user_id) REFERENCES users(id)
);

INSERT INTO ledger_accounts (tenant_id, code, name, account_type, system_account, created_at, updated_at)
SELECT tenant.id, 'ASSET_CASH', 'Cash on Hand', 'ASSET', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM tenants tenant
WHERE NOT EXISTS (
    SELECT 1 FROM ledger_accounts account WHERE account.tenant_id = tenant.id AND account.code = 'ASSET_CASH'
);

INSERT INTO ledger_accounts (tenant_id, code, name, account_type, system_account, created_at, updated_at)
SELECT tenant.id, 'ASSET_BANK', 'Bank Account', 'ASSET', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM tenants tenant
WHERE NOT EXISTS (
    SELECT 1 FROM ledger_accounts account WHERE account.tenant_id = tenant.id AND account.code = 'ASSET_BANK'
);

INSERT INTO ledger_accounts (tenant_id, code, name, account_type, system_account, created_at, updated_at)
SELECT tenant.id, 'INCOME_GENERAL_OFFERING', 'General Offering Income', 'INCOME', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM tenants tenant
WHERE NOT EXISTS (
    SELECT 1 FROM ledger_accounts account WHERE account.tenant_id = tenant.id AND account.code = 'INCOME_GENERAL_OFFERING'
);

INSERT INTO ledger_accounts (tenant_id, code, name, account_type, system_account, created_at, updated_at)
SELECT tenant.id, 'EXPENSE_OPERATIONS', 'Operations Expense', 'EXPENSE', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM tenants tenant
WHERE NOT EXISTS (
    SELECT 1 FROM ledger_accounts account WHERE account.tenant_id = tenant.id AND account.code = 'EXPENSE_OPERATIONS'
);

INSERT INTO ledger_accounts (tenant_id, code, name, account_type, system_account, created_at, updated_at)
SELECT tenant.id, 'EQUITY_UNRESTRICTED', 'Unrestricted Fund Balance', 'EQUITY', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM tenants tenant
WHERE NOT EXISTS (
    SELECT 1 FROM ledger_accounts account WHERE account.tenant_id = tenant.id AND account.code = 'EQUITY_UNRESTRICTED'
);

INSERT INTO finance_vouchers (
    tenant_id,
    member_id,
    church_id,
    branch_id,
    voucher_number,
    voucher_type,
    voucher_date,
    reference,
    description,
    category,
    payment_method,
    created_at,
    updated_at
)
SELECT donation.tenant_id,
       donation.member_id,
       member.church_id,
       member.branch_id,
       CONCAT('DON-', donation.id),
       'DONATION',
       donation.date,
       CONCAT('LEGACY-DONATION-', donation.id),
       CONCAT('Imported donation ', donation.type),
       donation.type,
       donation.payment_mode,
       donation.created_at,
       COALESCE(donation.updated_at, donation.created_at, CURRENT_TIMESTAMP)
FROM donations donation
LEFT JOIN members member ON member.id = donation.member_id
WHERE NOT EXISTS (
    SELECT 1
    FROM finance_vouchers voucher
    WHERE voucher.tenant_id = donation.tenant_id
      AND voucher.reference = CONCAT('LEGACY-DONATION-', donation.id)
);

INSERT INTO finance_vouchers (
    tenant_id,
    voucher_number,
    voucher_type,
    voucher_date,
    reference,
    description,
    category,
    payment_method,
    created_at,
    updated_at
)
SELECT expense.tenant_id,
       CONCAT('EXP-', expense.id),
       'EXPENSE',
       expense.date,
       CONCAT('LEGACY-EXPENSE-', expense.id),
       CONCAT('Imported expense ', expense.category),
       expense.category,
       'Cash',
       expense.created_at,
       COALESCE(expense.updated_at, expense.created_at, CURRENT_TIMESTAMP)
FROM expenses expense
WHERE NOT EXISTS (
    SELECT 1
    FROM finance_vouchers voucher
    WHERE voucher.tenant_id = expense.tenant_id
      AND voucher.reference = CONCAT('LEGACY-EXPENSE-', expense.id)
);

INSERT INTO ledger_entries (tenant_id, voucher_id, account_id, side, amount, line_description, created_at, updated_at)
SELECT voucher.tenant_id,
       voucher.id,
       account.id,
       'DEBIT',
       donation.amount,
       CONCAT('Imported donation ', donation.type),
       voucher.created_at,
       voucher.updated_at
FROM donations donation
JOIN finance_vouchers voucher
    ON voucher.tenant_id = donation.tenant_id
   AND voucher.reference = CONCAT('LEGACY-DONATION-', donation.id)
JOIN ledger_accounts account
    ON account.tenant_id = voucher.tenant_id
   AND account.code = CASE
       WHEN LOWER(COALESCE(donation.payment_mode, '')) IN ('bank', 'transfer', 'card', 'online') THEN 'ASSET_BANK'
       ELSE 'ASSET_CASH'
   END
WHERE NOT EXISTS (
    SELECT 1 FROM ledger_entries entry_line WHERE entry_line.voucher_id = voucher.id AND entry_line.side = 'DEBIT'
);

INSERT INTO ledger_entries (tenant_id, voucher_id, account_id, side, amount, line_description, created_at, updated_at)
SELECT voucher.tenant_id,
       voucher.id,
       account.id,
       'CREDIT',
       donation.amount,
       CONCAT('Imported donation income ', donation.type),
       voucher.created_at,
       voucher.updated_at
FROM donations donation
JOIN finance_vouchers voucher
    ON voucher.tenant_id = donation.tenant_id
   AND voucher.reference = CONCAT('LEGACY-DONATION-', donation.id)
JOIN ledger_accounts account
    ON account.tenant_id = voucher.tenant_id
   AND account.code = 'INCOME_GENERAL_OFFERING'
WHERE NOT EXISTS (
    SELECT 1 FROM ledger_entries entry_line WHERE entry_line.voucher_id = voucher.id AND entry_line.side = 'CREDIT'
);

INSERT INTO ledger_entries (tenant_id, voucher_id, account_id, side, amount, line_description, created_at, updated_at)
SELECT voucher.tenant_id,
       voucher.id,
       account.id,
       'DEBIT',
       expense.amount,
       CONCAT('Imported expense ', expense.category),
       voucher.created_at,
       voucher.updated_at
FROM expenses expense
JOIN finance_vouchers voucher
    ON voucher.tenant_id = expense.tenant_id
   AND voucher.reference = CONCAT('LEGACY-EXPENSE-', expense.id)
JOIN ledger_accounts account
    ON account.tenant_id = voucher.tenant_id
   AND account.code = 'EXPENSE_OPERATIONS'
WHERE NOT EXISTS (
    SELECT 1 FROM ledger_entries entry_line WHERE entry_line.voucher_id = voucher.id AND entry_line.side = 'DEBIT'
);

INSERT INTO ledger_entries (tenant_id, voucher_id, account_id, side, amount, line_description, created_at, updated_at)
SELECT voucher.tenant_id,
       voucher.id,
       account.id,
       'CREDIT',
       expense.amount,
       CONCAT('Imported cash payment ', expense.category),
       voucher.created_at,
       voucher.updated_at
FROM expenses expense
JOIN finance_vouchers voucher
    ON voucher.tenant_id = expense.tenant_id
   AND voucher.reference = CONCAT('LEGACY-EXPENSE-', expense.id)
JOIN ledger_accounts account
    ON account.tenant_id = voucher.tenant_id
   AND account.code = 'ASSET_CASH'
WHERE NOT EXISTS (
    SELECT 1 FROM ledger_entries entry_line WHERE entry_line.voucher_id = voucher.id AND entry_line.side = 'CREDIT'
);

INSERT INTO finance_automation_rules (
    tenant_id,
    debit_account_id,
    credit_account_id,
    rule_name,
    rule_type,
    match_value,
    voucher_type,
    description_template,
    active,
    created_at,
    updated_at
)
SELECT tenant.id,
       cash_account.id,
       income_account.id,
       'Default donation mapping',
       'DONATION_MAPPING',
       '*',
       'DONATION',
       'Donation posted from finance workflow',
       TRUE,
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
FROM tenants tenant
JOIN ledger_accounts cash_account
    ON cash_account.tenant_id = tenant.id
   AND cash_account.code = 'ASSET_CASH'
JOIN ledger_accounts income_account
    ON income_account.tenant_id = tenant.id
   AND income_account.code = 'INCOME_GENERAL_OFFERING'
WHERE NOT EXISTS (
    SELECT 1
    FROM finance_automation_rules rule_item
    WHERE rule_item.tenant_id = tenant.id
      AND rule_item.rule_name = 'Default donation mapping'
);

INSERT INTO finance_automation_rules (
    tenant_id,
    debit_account_id,
    credit_account_id,
    rule_name,
    rule_type,
    match_value,
    voucher_type,
    description_template,
    active,
    created_at,
    updated_at
)
SELECT tenant.id,
       expense_account.id,
       cash_account.id,
       'Default expense mapping',
       'EXPENSE_MAPPING',
       '*',
       'EXPENSE',
       'Expense posted from finance workflow',
       TRUE,
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
FROM tenants tenant
JOIN ledger_accounts expense_account
    ON expense_account.tenant_id = tenant.id
   AND expense_account.code = 'EXPENSE_OPERATIONS'
JOIN ledger_accounts cash_account
    ON cash_account.tenant_id = tenant.id
   AND cash_account.code = 'ASSET_CASH'
WHERE NOT EXISTS (
    SELECT 1
    FROM finance_automation_rules rule_item
    WHERE rule_item.tenant_id = tenant.id
      AND rule_item.rule_name = 'Default expense mapping'
);
