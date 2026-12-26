CREATE TABLE permissions
(
    code        varchar(100) PRIMARY KEY,
    category    varchar(100) NOT NULL,
    description varchar(255) NOT NULL
);

CREATE TABLE roles
(
    id          int PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    name        varchar(255)             NOT NULL UNIQUE,
    description varchar(255)             NOT NULL,
    is_system   boolean                  NOT NULL DEFAULT false,
    created_at  timestamp with time zone NOT NULL DEFAULT now(),
    updated_at  timestamp with time zone NOT NULL DEFAULT now()
);

CREATE TABLE role_permissions
(
    role_id         int          NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    permission_code varchar(100) NOT NULL REFERENCES permissions (code) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_code)
);

CREATE TABLE users
(
    id              uuid PRIMARY KEY         DEFAULT uuidv7(),
    is_enabled      boolean                  NOT NULL DEFAULT true,
    role_id         int                      REFERENCES roles (id) ON DELETE RESTRICT,
    full_name       varchar(255)             NOT NULL,
    email           varchar(255)             NOT NULL,
    hashed_password varchar(255)             NOT NULL,
    created_at      timestamp with time zone NOT NULL DEFAULT now(),
    updated_at      timestamp with time zone NOT NULL DEFAULT now(),
    last_login      timestamp with time zone
);

CREATE UNIQUE INDEX idx_users_email_lower ON users (lower(email));