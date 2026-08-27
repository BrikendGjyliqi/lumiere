CREATE TABLE carts (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE cart_items (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cart_id    UUID REFERENCES carts(id) ON DELETE CASCADE,
    product_id UUID REFERENCES products(id),
    quantity   INTEGER NOT NULL CHECK (quantity > 0),
    UNIQUE (cart_id, product_id)
);

CREATE INDEX ix_cart_items_cart_id ON cart_items (cart_id);

CREATE TABLE addresses (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID REFERENCES users(id) ON DELETE CASCADE,
    label       VARCHAR(30),
    full_name   VARCHAR(150),
    phone       VARCHAR(30),
    street      VARCHAR(200),
    city        VARCHAR(100),
    postal_code VARCHAR(20),
    country     VARCHAR(100),
    is_default  BOOLEAN DEFAULT FALSE
);

CREATE INDEX ix_addresses_user_id ON addresses (user_id);

CREATE SEQUENCE order_number_seq;

CREATE TABLE orders (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_number        VARCHAR(20) UNIQUE NOT NULL,
    user_id             UUID NOT NULL REFERENCES users(id),
    status              VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    subtotal            NUMERIC(10, 2) NOT NULL,
    discount            NUMERIC(10, 2) NOT NULL DEFAULT 0,
    vat_total           NUMERIC(10, 2) NOT NULL,
    shipping_fee        NUMERIC(10, 2) NOT NULL DEFAULT 0,
    total               NUMERIC(10, 2) NOT NULL,
    shipping_address_id UUID REFERENCES addresses(id),
    notes               TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX ix_orders_user_id ON orders (user_id);
CREATE INDEX ix_orders_status ON orders (status);
CREATE INDEX ix_orders_created_at ON orders (created_at);

CREATE TABLE order_items (
    id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id               UUID REFERENCES orders(id) ON DELETE CASCADE,
    product_id             UUID REFERENCES products(id),
    product_name_snapshot  VARCHAR(200),
    unit_price_snapshot    NUMERIC(10, 2),
    quantity               INTEGER NOT NULL,
    line_total             NUMERIC(10, 2)
);

CREATE INDEX ix_order_items_order_id ON order_items (order_id);

CREATE TABLE order_status_history (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id   UUID REFERENCES orders(id) ON DELETE CASCADE,
    status     VARCHAR(30),
    changed_by UUID REFERENCES users(id),
    changed_at TIMESTAMPTZ DEFAULT NOW(),
    note       TEXT
);

CREATE INDEX ix_order_status_history_order_id ON order_status_history (order_id);

CREATE TABLE payments (
    id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id UUID REFERENCES orders(id) ON DELETE CASCADE,
    amount   NUMERIC(10, 2) NOT NULL,
    method   VARCHAR(30),
    paid_at  TIMESTAMPTZ DEFAULT NOW(),
    notes    TEXT
);

CREATE INDEX ix_payments_order_id ON payments (order_id);
