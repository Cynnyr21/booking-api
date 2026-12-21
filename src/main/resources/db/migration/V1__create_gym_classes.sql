CREATE TABLE gym_classes (
    id UUID PRIMARY KEY,
    capacity INTEGER NOT NULL,
    coach VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    start_time TIMESTAMP(6) NOT NULL
);

CREATE TABLE  gym_class_members (
    gym_class_id UUID NOT NULL REFERENCES gym_classes (id),
    email VARCHAR(255) NOT NULL,
    PRIMARY KEY (gym_class_id, email)
);