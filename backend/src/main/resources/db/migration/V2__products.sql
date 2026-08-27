CREATE TABLE brands (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name       VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE categories (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name       VARCHAR(100) NOT NULL UNIQUE,
    slug       VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO categories (name, slug) VALUES
    ('Optical Frames', 'optical-frames'),
    ('Sunglasses', 'sunglasses'),
    ('Optical Lenses', 'optical-lenses'),
    ('Contact Lenses', 'contact-lenses'),
    ('Accessories', 'accessories'),
    ('Cases', 'cases'),
    ('Cleaning Products', 'cleaning-products'),
    ('Solutions', 'solutions'),
    ('Other', 'other');

CREATE TABLE products (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sku             VARCHAR(50) UNIQUE,
    barcode         VARCHAR(50) UNIQUE,
    name            VARCHAR(200) NOT NULL,
    description     TEXT,
    brand_id        UUID REFERENCES brands(id),
    category_id     UUID NOT NULL REFERENCES categories(id),
    purchase_price  NUMERIC(10, 2),
    selling_price   NUMERIC(10, 2) NOT NULL,
    vat_rate        NUMERIC(5, 2) NOT NULL DEFAULT 18.00,
    gender          VARCHAR(20),
    stock_quantity  INTEGER NOT NULL DEFAULT 0,
    min_stock       INTEGER NOT NULL DEFAULT 3,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX ix_products_category_id ON products (category_id);
CREATE INDEX ix_products_brand_id ON products (brand_id);
CREATE INDEX ix_products_active ON products (active);

CREATE TABLE product_images (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID REFERENCES products(id) ON DELETE CASCADE,
    url        TEXT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0
);

CREATE INDEX ix_product_images_product_id ON product_images (product_id);

CREATE TABLE frame_details (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID UNIQUE REFERENCES products(id) ON DELETE CASCADE,
    color      VARCHAR(50),
    size       VARCHAR(20),
    bridge     VARCHAR(10),
    temple     VARCHAR(10),
    material   VARCHAR(50),
    shape      VARCHAR(50)
);
