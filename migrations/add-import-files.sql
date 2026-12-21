ALTER TABLE import_item
    ADD COLUMN IF NOT EXISTS object_key VARCHAR(255) UNIQUE,
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid = 'import_item'::regclass AND contype = 'p') THEN
        ALTER TABLE import_item ADD PRIMARY KEY (id);
    END IF;
END $$;
