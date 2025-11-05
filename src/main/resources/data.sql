insert into category (id)
values ('java');
insert into category (id)
values ('spring');
insert into message (author, content, created_at, category_id, title, dtype, id)
values ('system', 'Do you feel like learning lots of stuff?', CURRENT_TIMESTAMP, null, 'How are you feeling today?',
        'Question', 0);
insert into user_details (username, password, birthday, roles)
values ('admin', '$2a$12$NpCabQjKivWO3UU3XceliOXjHt3SJWxyz8vuVZuQt4fXIK5yOIYAa', '2000-01-01', 'USER,API');
insert into user_details (username, password, birthday, roles)
values ('system', '$2a$12$NpCabQjKivWO3UU3XceliOXjHt3SJWxyz8vuVZuQt4fXIK5yOIYAa', '2000-01-01', 'USER,API');
insert into user_details (username, password, birthday, roles)
values ('john_doe', '$2a$12$NpCabQjKivWO3UU3XceliOXjHt3SJWxyz8vuVZuQt4fXIK5yOIYAa', '2000-01-01', 'USER');

insert into user_details (username, password, birthday, roles)
values ('pierre',    '$2a$12$NpCabQjKivWO3UU3XceliOXjHt3SJWxyz8vuVZuQt4fXIK5yOIYAa', '2000-01-01', 'USER');

