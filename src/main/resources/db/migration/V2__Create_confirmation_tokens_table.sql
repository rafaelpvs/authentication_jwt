CREATE TABLE confirmation_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    token VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT email_length CHECK (LENGTH(email) <= 255)
);

CREATE INDEX idx_confirmation_tokens_email ON confirmation_tokens(email);
CREATE INDEX idx_confirmation_tokens_token ON confirmation_tokens(token);
