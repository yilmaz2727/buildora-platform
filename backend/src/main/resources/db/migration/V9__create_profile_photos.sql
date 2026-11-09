CREATE TABLE profile_photos (
    user_id BIGINT PRIMARY KEY REFERENCES users (id),
    data BYTEA NOT NULL,
    content_type VARCHAR(40) NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);
