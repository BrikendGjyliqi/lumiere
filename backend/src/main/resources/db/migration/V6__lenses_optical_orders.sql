CREATE TABLE lenses (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    manufacturer    VARCHAR(100),
    brand           VARCHAR(100),
    lens_type       VARCHAR(30) NOT NULL,
    material        VARCHAR(20),
    design          VARCHAR(50),
    diameter        NUMERIC(4, 1),
    base_curve      NUMERIC(4, 1),
    purchase_price  NUMERIC(10, 2),
    selling_price   NUMERIC(10, 2) NOT NULL,
    supplier_id     UUID, -- no FK yet: suppliers table doesn't exist until a later phase
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX ix_lenses_lens_type ON lenses (lens_type);
CREATE INDEX ix_lenses_active ON lenses (active);

CREATE TABLE lens_coatings (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(50) NOT NULL,
    extra_price NUMERIC(10, 2) NOT NULL DEFAULT 0
);

CREATE SEQUENCE optical_order_number_seq;

CREATE TABLE optical_orders (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_number      VARCHAR(20) UNIQUE NOT NULL,
    customer_id       UUID NOT NULL REFERENCES users(id),
    frame_product_id  UUID REFERENCES products(id),
    prescription_id   UUID REFERENCES prescriptions(id),
    right_lens_id     UUID REFERENCES lenses(id),
    left_lens_id      UUID REFERENCES lenses(id),
    status            VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    total             NUMERIC(10, 2) NOT NULL,
    deposit_paid      NUMERIC(10, 2) NOT NULL DEFAULT 0,
    notes             TEXT,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX ix_optical_orders_customer_id ON optical_orders (customer_id);
CREATE INDEX ix_optical_orders_status ON optical_orders (status);
CREATE INDEX ix_optical_orders_created_at ON optical_orders (created_at);

CREATE TABLE optical_order_coatings (
    optical_order_id UUID NOT NULL REFERENCES optical_orders(id) ON DELETE CASCADE,
    lens_coating_id  UUID NOT NULL REFERENCES lens_coatings(id),
    PRIMARY KEY (optical_order_id, lens_coating_id)
);

CREATE TABLE optical_order_status_history (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    optical_order_id  UUID REFERENCES optical_orders(id) ON DELETE CASCADE,
    status            VARCHAR(30),
    changed_by        UUID REFERENCES users(id),
    changed_at        TIMESTAMPTZ DEFAULT NOW(),
    note              TEXT
);

CREATE INDEX ix_optical_order_status_history_order_id ON optical_order_status_history (optical_order_id);

-- Let the existing payments table serve both regular and optical orders: order_id was
-- already nullable (no NOT NULL in V4), so only the new column + a guard are needed here.
ALTER TABLE payments ADD COLUMN optical_order_id UUID REFERENCES optical_orders(id) ON DELETE CASCADE;

ALTER TABLE payments ADD CONSTRAINT chk_payments_single_reference
    CHECK ((order_id IS NOT NULL AND optical_order_id IS NULL) OR (order_id IS NULL AND optical_order_id IS NOT NULL));

CREATE INDEX ix_payments_optical_order_id ON payments (optical_order_id);

INSERT INTO lens_coatings (name, extra_price) VALUES
    ('Anti-reflective', 15.00),
    ('Blue filter', 20.00),
    ('UV', 10.00),
    ('Photochromic', 45.00),
    ('Scratch resistant', 12.00);

INSERT INTO lenses (manufacturer, brand, lens_type, material, design, diameter, base_curve, purchase_price, selling_price, active) VALUES
    ('Essilor', 'Varilux',    'SINGLE_VISION', '1.50',          'Standard',        65.0, 6.0, 18.00, 45.00,  TRUE),
    ('Essilor', 'Airwear',    'SINGLE_VISION', 'POLYCARBONATE', 'Impact-resistant',65.0, 6.0, 28.00, 68.00,  TRUE),
    ('Zeiss',   'Precision',  'SINGLE_VISION', '1.56',          'Standard',        65.0, 6.0, 22.00, 55.00,  TRUE),
    ('Zeiss',   'DuraVision', 'SINGLE_VISION', '1.74',          'Ultra-thin',      60.0, 6.0, 75.00, 180.00, TRUE),
    ('Essilor', 'Varilux',    'PROGRESSIVE',   '1.60',          'Comfort',         70.0, 6.0, 60.00, 150.00, TRUE),
    ('Hoya',    'Sync III',   'PROGRESSIVE',   '1.67',          'Premium',         70.0, 6.0, 90.00, 220.00, TRUE),
    ('Zeiss',   'Precision',  'BIFOCAL',       '1.60',          'Flat-top',        70.0, 6.0, 40.00, 95.00,  TRUE),
    ('Hoya',    'Nulux',      'OFFICE',        '1.50',          'Standard',        65.0, 6.0, 25.00, 60.00,  TRUE),
    ('Rodenstock', 'ColorLens','READING',      '1.50',          'Standard',        60.0, 6.0, 15.00, 38.00,  TRUE),
    ('Rodenstock', 'ScreenPro','COMPUTER',     '1.56',          'Standard',        65.0, 6.0, 20.00, 50.00,  TRUE);
