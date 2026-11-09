CREATE TABLE user_profiles (
    user_id BIGINT PRIMARY KEY,
    bio VARCHAR(1000),
    github_url VARCHAR(2048),
    portfolio_url VARCHAR(2048),
    CONSTRAINT fk_user_profiles_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE user_profile_skills (
    user_id BIGINT NOT NULL,
    skill_order INTEGER NOT NULL,
    skill VARCHAR(50) NOT NULL,
    CONSTRAINT pk_user_profile_skills PRIMARY KEY (user_id, skill_order),
    CONSTRAINT uk_user_profile_skills_skill UNIQUE (user_id, skill),
    CONSTRAINT fk_user_profile_skills_profile FOREIGN KEY (user_id) REFERENCES user_profiles (user_id)
);
