INSERT INTO Country (name, description)
VALUES ('Океания', 'супергосударство, охватывающее Америку, Британские острова, Австралазию и юг Африки'),
       ('Евразия', 'государство, охватывающее территории Советского Союза, континентальной Европы и Турции'),
       ('Востазия', 'государство, охватывающее Китай, Японию и Корею');

INSERT INTO Doctrine (name, description)
VALUES ('Ангсоц', 'официальная идеология Океании');

INSERT INTO Department (name)
VALUES ('Исторический отдел');

INSERT INTO Party (type, description)
VALUES ('Внутренняя', 'привилегированная верхушка'), ('Внешняя', 'среднее звено');

INSERT INTO Event (name, date)
VALUES ('Двухминутка ненависти', '1984-04-04 11:00:00');

INSERT INTO Crime (name)
VALUES ('Мыслепреступление');

INSERT INTO Person (name, gender, job_title, appearance, clothes, qualities, department_id, party_id)
VALUES ('Уинстон Смит', 'мужской', 'Сотрудник архива', 'худой', 'синий комбинезон', 'задумчивый', 1, 2);

INSERT INTO Person (name, gender, job_title, appearance, clothes, qualities, department_id, party_id)
VALUES ('О''Брайен', 'мужской', 'важный пост', 'крупный, с толстой шеей и грубым лицом', 'черный комбинезон, очки на носу', 'интеллигентность', 1, 1);

INSERT INTO Person (name, gender, job_title, appearance, qualities, party_id)
VALUES ('Темноволосая девушка', 'женский', 'отрудник отдела литературы', 'темные волосы', 'агрессивная', 2);

INSERT INTO ideological_person (name, role, is_alive, voice, country_id)
VALUES ('Большой Брат', 'лидер партии', true, 'властный', 1),
       ('Гольдштейн', 'враг народа', false, 'блеющий', 1);

INSERT INTO Person_event (person_id, event_id) VALUES (1, 1), (2, 1);

INSERT INTO Person_crime (person_id, crime_id) VALUES (1, 1);

INSERT INTO Ideological_doctrine (ideological_person_id, doctrine_id) VALUES (2, 1);