-- 1. Create a class type for each existing class name
INSERT INTO gym_class_types (id, name, description, level, duration_minutes)
SELECT gen_random_uuid(), name, 'Description to complete.', 'ALL_LEVELS', 60
FROM (SELECT DISTINCT name FROM gym_classes) AS existing_names;

-- 2. Add the new columns, empty for now
ALTER TABLE gym_classes ADD COLUMN class_type_id UUID;
ALTER TABLE gym_classes ADD COLUMN room VARCHAR(100);

-- 3. Link each class to the class type with the same name, with a default room
UPDATE gym_classes
SET class_type_id = gym_class_types.id,
    room = 'Main room'
    FROM gym_class_types
WHERE gym_class_types.name = gym_classes.name;

-- 4. Make the columns required and add the foreign key
ALTER TABLE gym_classes ALTER COLUMN class_type_id SET NOT NULL;
ALTER TABLE gym_classes ALTER COLUMN room SET NOT NULL;
ALTER TABLE gym_classes
    ADD CONSTRAINT fk_gym_classes_class_type
        FOREIGN KEY (class_type_id) REFERENCES gym_class_types (id);

-- 5. Remove the old column
ALTER TABLE gym_classes DROP COLUMN name;