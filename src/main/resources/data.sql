
INSERT INTO category (id)
SELECT 'java'
WHERE NOT EXISTS (SELECT 1 FROM category WHERE id = 'java');
INSERT INTO category (id)
SELECT 'spring'
WHERE NOT EXISTS (SELECT 1 FROM category WHERE id = 'spring');


INSERT INTO message (author, content, created_at, category_id, title, dtype, id)
SELECT 'system',
       'Do you feel like learning lots of stuff?',
       CURRENT_TIMESTAMP,
       NULL,
       'How are you feeling today?',
       'Question',
       0
WHERE NOT EXISTS (SELECT 1 FROM message WHERE id = 0);


INSERT INTO user_details (username, password, birthday, roles)
SELECT 'admin',
       '$2a$12$NpCabQjKivWO3UU3XceliOXjHt3SJWxyz8vuVZuQt4fXIK5yOIYAa',
       DATE '2000-01-01',
       'USER,API'
WHERE NOT EXISTS (SELECT 1 FROM user_details WHERE username = 'admin');

INSERT INTO user_details (username, password, birthday, roles)
SELECT 'system',
       '$2a$12$NpCabQjKivWO3UU3XceliOXjHt3SJWxyz8vuVZuQt4fXIK5yOIYAa',
       DATE '2000-01-01',
       'USER,API'
WHERE NOT EXISTS (SELECT 1 FROM user_details WHERE username = 'system');

INSERT INTO user_details (username, password, birthday, roles)
SELECT 'john_doe',
       '$2a$12$NpCabQjKivWO3UU3XceliOXjHt3SJWxyz8vuVZuQt4fXIK5yOIYAa',
       DATE '2000-01-01',
       'USER'
WHERE NOT EXISTS (SELECT 1 FROM user_details WHERE username = 'john_doe');

INSERT INTO user_details (username, password, birthday, roles)
SELECT 'pierre',
       '$2a$12$NpCabQjKivWO3UU3XceliOXjHt3SJWxyz8vuVZuQt4fXIK5yOIYAa',
       DATE '2000-01-01',
       'USER'
WHERE NOT EXISTS (SELECT 1 FROM user_details WHERE username = 'pierre');
