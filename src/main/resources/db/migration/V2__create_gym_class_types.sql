CREATE TABLE gym_class_types (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    level VARCHAR(20) NOT NULL,
    duration_minutes INTEGER NOT NULL
);