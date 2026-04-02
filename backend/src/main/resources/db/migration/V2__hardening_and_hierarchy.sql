ALTER TABLE users
    ADD COLUMN username VARCHAR(100) NULL AFTER tenant_id,
    ADD COLUMN updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER created_at;

UPDATE users
SET username = SUBSTRING_INDEX(email, '@', 1),
    updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP)
WHERE username IS NULL;

ALTER TABLE users
    MODIFY COLUMN username VARCHAR(100) NOT NULL;

ALTER TABLE users
    DROP INDEX email;

ALTER TABLE users
    ADD CONSTRAINT uq_users_tenant_username UNIQUE (tenant_id, username),
    ADD CONSTRAINT uq_users_tenant_email UNIQUE (tenant_id, email);

ALTER TABLE donations
    ADD COLUMN updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER created_at;

UPDATE donations
SET updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP);

ALTER TABLE expenses
    ADD COLUMN updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER created_at;

UPDATE expenses
SET updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP);

ALTER TABLE events
    ADD COLUMN location VARCHAR(255) NULL AFTER type,
    ADD COLUMN updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER created_at;

UPDATE events
SET updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP),
    location = COALESCE(location, 'Main Sanctuary');

ALTER TABLE attendance
    ADD COLUMN updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER created_at;

UPDATE attendance
SET updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP);

ALTER TABLE notifications
    CHANGE COLUMN type channel VARCHAR(50) NOT NULL,
    ADD COLUMN retry_count INT NOT NULL DEFAULT 0 AFTER status,
    ADD COLUMN next_attempt_at TIMESTAMP NULL DEFAULT NULL AFTER retry_count,
    ADD COLUMN last_error TEXT NULL AFTER next_attempt_at,
    ADD COLUMN provider_message_id VARCHAR(255) NULL AFTER last_error,
    ADD COLUMN updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER created_at;

UPDATE notifications
SET updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP);

ALTER TABLE members
    ADD COLUMN choir_name VARCHAR(255) NULL AFTER occupation,
    ADD COLUMN member_status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE' AFTER choir_name,
    ADD COLUMN member_role VARCHAR(100) NOT NULL DEFAULT 'ROLE_MEMBER' AFTER member_status;

ALTER TABLE asset_maintenance_logs
    ADD COLUMN tenant_id BIGINT NULL AFTER id,
    ADD COLUMN updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER created_at;

UPDATE asset_maintenance_logs log_entry
JOIN assets asset ON asset.id = log_entry.asset_id
SET log_entry.tenant_id = asset.tenant_id,
    log_entry.updated_at = COALESCE(log_entry.updated_at, log_entry.created_at, CURRENT_TIMESTAMP)
WHERE log_entry.tenant_id IS NULL;

ALTER TABLE asset_maintenance_logs
    MODIFY COLUMN tenant_id BIGINT NOT NULL,
    ADD CONSTRAINT fk_asset_maintenance_logs_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id);

CREATE TABLE dioceses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    code VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_dioceses_tenant_code UNIQUE (tenant_id, code),
    CONSTRAINT fk_dioceses_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
);

CREATE TABLE churches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    diocese_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    code VARCHAR(100) NOT NULL,
    is_mother_church BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_churches_tenant_code UNIQUE (tenant_id, code),
    CONSTRAINT fk_churches_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_churches_diocese FOREIGN KEY (diocese_id) REFERENCES dioceses(id)
);

CREATE TABLE branches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    church_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    code VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_branches_tenant_code UNIQUE (tenant_id, code),
    CONSTRAINT fk_branches_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_branches_church FOREIGN KEY (church_id) REFERENCES churches(id)
);

ALTER TABLE users
    ADD COLUMN diocese_id BIGINT NULL AFTER tenant_id,
    ADD COLUMN church_id BIGINT NULL AFTER diocese_id,
    ADD COLUMN branch_id BIGINT NULL AFTER church_id,
    ADD CONSTRAINT fk_users_diocese FOREIGN KEY (diocese_id) REFERENCES dioceses(id),
    ADD CONSTRAINT fk_users_church FOREIGN KEY (church_id) REFERENCES churches(id),
    ADD CONSTRAINT fk_users_branch FOREIGN KEY (branch_id) REFERENCES branches(id);

ALTER TABLE members
    ADD COLUMN church_id BIGINT NULL AFTER tenant_id,
    ADD COLUMN branch_id BIGINT NULL AFTER church_id,
    ADD CONSTRAINT fk_members_church FOREIGN KEY (church_id) REFERENCES churches(id),
    ADD CONSTRAINT fk_members_branch FOREIGN KEY (branch_id) REFERENCES branches(id);

ALTER TABLE events
    ADD COLUMN church_id BIGINT NULL AFTER tenant_id,
    ADD COLUMN branch_id BIGINT NULL AFTER church_id,
    ADD CONSTRAINT fk_events_church FOREIGN KEY (church_id) REFERENCES churches(id),
    ADD CONSTRAINT fk_events_branch FOREIGN KEY (branch_id) REFERENCES branches(id);

CREATE TABLE library_songs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    number VARCHAR(100) NOT NULL,
    title VARCHAR(255) NOT NULL,
    source VARCHAR(100) NOT NULL,
    musical_key VARCHAR(50) NOT NULL,
    tempo VARCHAR(100) NOT NULL,
    meter VARCHAR(100) NOT NULL,
    tags TEXT,
    lyrics TEXT NOT NULL,
    audio_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_library_songs_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
);

CREATE TABLE service_schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    note VARCHAR(255),
    service_time TIME NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_service_schedules_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
);

CREATE TABLE service_schedule_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    schedule_id BIGINT NOT NULL,
    song_id BIGINT NOT NULL,
    position_index INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_service_schedule_song UNIQUE (schedule_id, song_id),
    CONSTRAINT fk_service_schedule_items_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_service_schedule_items_schedule FOREIGN KEY (schedule_id) REFERENCES service_schedules(id),
    CONSTRAINT fk_service_schedule_items_song FOREIGN KEY (song_id) REFERENCES library_songs(id)
);

CREATE TABLE practice_reminders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    group_name VARCHAR(255) NOT NULL,
    schedule_label VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    channel VARCHAR(50) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_practice_reminders_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
);

CREATE TABLE photo_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    caption TEXT,
    tone VARCHAR(50) NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_photo_items_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    actor_user_id BIGINT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id BIGINT NULL,
    summary TEXT NOT NULL,
    metadata_json TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_logs_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_audit_logs_actor FOREIGN KEY (actor_user_id) REFERENCES users(id)
);
