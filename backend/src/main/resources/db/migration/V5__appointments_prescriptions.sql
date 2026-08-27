CREATE TABLE appointments (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id       UUID NOT NULL REFERENCES users(id),
    type              VARCHAR(30) NOT NULL,
    scheduled_at      TIMESTAMPTZ NOT NULL,
    duration_minutes  INTEGER NOT NULL DEFAULT 30,
    status            VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    notes             TEXT,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX ix_appointments_scheduled_at ON appointments (scheduled_at);
CREATE INDEX ix_appointments_customer_status ON appointments (customer_id, status);

-- The real concurrency guard: two requests racing to book the exact same slot can only ever
-- have one succeed — the second gets a unique-violation, which the service maps to a 409.
-- (Cancelled appointments free the slot back up, hence the partial index.)
CREATE UNIQUE INDEX ux_appointments_active_slot ON appointments (scheduled_at) WHERE status <> 'CANCELLED';

CREATE TABLE prescriptions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id         UUID NOT NULL REFERENCES users(id),
    doctor_name         VARCHAR(150),
    issued_at           DATE NOT NULL,
    od_sph              NUMERIC(4, 2),
    od_cyl              NUMERIC(4, 2),
    od_axis             INTEGER,
    od_add              NUMERIC(4, 2),
    od_pd               NUMERIC(4, 1),
    od_prism            NUMERIC(4, 2),
    od_base             VARCHAR(10),
    os_sph              NUMERIC(4, 2),
    os_cyl              NUMERIC(4, 2),
    os_axis             INTEGER,
    os_add              NUMERIC(4, 2),
    os_pd               NUMERIC(4, 1),
    os_prism            NUMERIC(4, 2),
    os_base             VARCHAR(10),
    binocular_pd        NUMERIC(4, 1),
    near_pd             NUMERIC(4, 1),
    segment_height      NUMERIC(4, 1),
    vertex_distance     NUMERIC(4, 1),
    pantoscopic_angle   NUMERIC(4, 1),
    face_form_angle     NUMERIC(4, 1),
    notes               TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- No update endpoint exists at the service layer by design — a corrected prescription is
-- always a new row, so history is never lost.
CREATE INDEX ix_prescriptions_customer_issued_at ON prescriptions (customer_id, issued_at DESC);
