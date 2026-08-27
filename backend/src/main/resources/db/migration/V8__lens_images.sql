CREATE TABLE lens_images (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    lens_id    UUID REFERENCES lenses(id) ON DELETE CASCADE,
    url        TEXT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0
);

CREATE INDEX ix_lens_images_lens_id ON lens_images (lens_id);
