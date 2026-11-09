ALTER TABLE listings ADD COLUMN project_id BIGINT REFERENCES projects (id);
ALTER TABLE listings ADD COLUMN role_name VARCHAR(160);
ALTER TABLE listings ADD COLUMN responsibilities VARCHAR(3000);
ALTER TABLE listings ADD COLUMN expectations VARCHAR(3000);
ALTER TABLE listings ADD COLUMN work_mode VARCHAR(20);
ALTER TABLE listings ADD COLUMN city VARCHAR(120);
ALTER TABLE listings ADD COLUMN weekly_hours INTEGER;
ALTER TABLE listings ADD COLUMN application_deadline TIMESTAMP WITH TIME ZONE;
ALTER TABLE listings ADD CONSTRAINT ck_listings_weekly_hours CHECK (weekly_hours IS NULL OR weekly_hours BETWEEN 1 AND 80);
ALTER TABLE listings ADD CONSTRAINT ck_listings_work_city CHECK (work_mode IS NULL OR work_mode = 'REMOTE' OR (work_mode IN ('OFFICE', 'HYBRID') AND city IS NOT NULL AND LENGTH(TRIM(city)) > 0));

CREATE TABLE listing_technologies (
    listing_id BIGINT NOT NULL REFERENCES listings (id),
    item_order INTEGER NOT NULL,
    name VARCHAR(50) NOT NULL,
    PRIMARY KEY (listing_id, item_order)
);

CREATE INDEX idx_listings_deadline ON listings (application_deadline);
CREATE INDEX idx_listings_owner_deadline ON listings (created_by, application_deadline);
CREATE INDEX idx_listings_project ON listings (project_id);

-- Legacy listings keep NULL deadline. They remain active until their owner sets a deadline.
