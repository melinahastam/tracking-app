-- Documentation-only schema. Production names, indexes and policies are private.

CREATE TABLE dbo.users (
    id              INT IDENTITY(1,1) PRIMARY KEY,
    personnel_code  NVARCHAR(100) NOT NULL UNIQUE,
    display_name    NVARCHAR(200) NOT NULL,
    is_active       BIT NOT NULL DEFAULT (1)
);

CREATE TABLE dbo.locations (
    id              BIGINT IDENTITY(1,1) PRIMARY KEY,
    event_id        UNIQUEIDENTIFIER NOT NULL UNIQUE,
    user_id         INT NOT NULL,
    latitude        FLOAT NOT NULL,
    longitude       FLOAT NOT NULL,
    recorded_at     DATETIME2 NOT NULL,
    received_at     DATETIME2 NOT NULL DEFAULT (SYSUTCDATETIME()),
    CONSTRAINT FK_locations_users
        FOREIGN KEY (user_id) REFERENCES dbo.users(id),
    CONSTRAINT CK_locations_latitude
        CHECK (latitude BETWEEN -90 AND 90),
    CONSTRAINT CK_locations_longitude
        CHECK (longitude BETWEEN -180 AND 180)
);

CREATE INDEX IX_locations_user_received
    ON dbo.locations (user_id, received_at DESC);
