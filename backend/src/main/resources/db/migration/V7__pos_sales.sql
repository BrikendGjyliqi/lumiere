CREATE SEQUENCE sale_number_seq;

CREATE TABLE sales (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sale_number  VARCHAR(20) UNIQUE NOT NULL,
    cashier_id   UUID NOT NULL REFERENCES users(id),
    customer_id  UUID REFERENCES users(id), -- nullable: walk-in sale without a customer account is allowed in POS
    subtotal     NUMERIC(10, 2) NOT NULL,
    discount     NUMERIC(10, 2) NOT NULL DEFAULT 0,
    vat_total    NUMERIC(10, 2) NOT NULL,
    total        NUMERIC(10, 2) NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'COMPLETED', -- COMPLETED | HELD | REFUNDED | VOIDED
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX ix_sales_cashier_id ON sales (cashier_id);
CREATE INDEX ix_sales_status ON sales (status);
CREATE INDEX ix_sales_created_at ON sales (created_at);

CREATE TABLE sale_items (
    id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sale_id                UUID REFERENCES sales(id) ON DELETE CASCADE,
    product_id             UUID REFERENCES products(id),
    product_name_snapshot  VARCHAR(200),
    unit_price_snapshot    NUMERIC(10, 2),
    quantity               INTEGER NOT NULL,
    discount               NUMERIC(10, 2) DEFAULT 0,
    line_total             NUMERIC(10, 2),
    refunded               BOOLEAN NOT NULL DEFAULT FALSE -- prevents the same line being refunded twice
);

CREATE INDEX ix_sale_items_sale_id ON sale_items (sale_id);

CREATE TABLE sale_payments (
    id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sale_id  UUID REFERENCES sales(id) ON DELETE CASCADE,
    amount   NUMERIC(10, 2) NOT NULL,
    method   VARCHAR(20) NOT NULL, -- CASH | CARD | BANK
    paid_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX ix_sale_payments_sale_id ON sale_payments (sale_id);

CREATE TABLE refunds (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sale_id     UUID NOT NULL REFERENCES sales(id),
    amount      NUMERIC(10, 2) NOT NULL,
    reason      TEXT,
    by_user_id  UUID REFERENCES users(id),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX ix_refunds_sale_id ON refunds (sale_id);
