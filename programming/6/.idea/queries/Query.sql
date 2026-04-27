CREATE TABLE Department (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE Party (
    id SERIAL PRIMARY KEY,
    type VARCHAR(255) NOT NULL,
    description TEXT
);

CREATE TABLE Crime (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE Event (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    date TIMESTAMP NOT NULL
);

CREATE TABLE Country (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT
);

CREATE TABLE Doctrine (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT
);

CREATE TABLE Person (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    gender VARCHAR(30) CHECK (gender IN ('Мужской', 'Женский')),
    job_title VARCHAR(255),
    appearance TEXT,
    clothes TEXT,
    qualities TEXT,
    department_id INT,
    party_id INT,
    CONSTRAINT fk_person_department FOREIGN KEY (department_id) REFERENCES Department(id),
    CONSTRAINT fk_person_party FOREIGN KEY (party_id) REFERENCES Party(id)

);

CREATE TABLE ideological_person (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,
    is_alive BOOLEAN DEFAULT TRUE,
    voice VARCHAR(255),
    country_id INT,
    CONSTRAINT fk_ideological_country FOREIGN KEY (country_id) REFERENCES Country(id)
);

CREATE TABLE Person_crime (
    person_id INT,
    crime_id INT,
    PRIMARY KEY (person_id, crime_id),
    CONSTRAINT fk_pc_person FOREIGN KEY (person_id) REFERENCES Person(id) ON DELETE CASCADE,
    CONSTRAINT fk_pc_crime FOREIGN KEY (crime_id) REFERENCES Crime(id) ON DELETE CASCADE
);

CREATE TABLE Person_event (
    person_id INT,
    event_id INT,
    PRIMARY KEY (person_id, event_id),
    CONSTRAINT fk_pe_person FOREIGN KEY (person_id) REFERENCES Person(id) ON DELETE CASCADE,
    CONSTRAINT fk_pe_event FOREIGN KEY (event_id) REFERENCES Event(id) ON DELETE CASCADE
);

CREATE TABLE Ideological_doctrine (
    ideological_person_id INT,
    doctrine_id INT,
    PRIMARY KEY (ideological_person_id, doctrine_id),
    CONSTRAINT fk_id_person FOREIGN KEY (ideological_person_id) REFERENCES ideological_person(id) ON DELETE CASCADE,
    CONSTRAINT fk_id_doctrine FOREIGN KEY (doctrine_id) REFERENCES Doctrine(id) ON DELETE CASCADE
);

SELECT p.name AS "Имя", pr.type AS "Партия"
FROM Person p
JOIN Party pr ON p.party_id = pr.id;

CREATE VIEW v_perspn_public_info AS
SELECT name, job_title
FROM Person;

SELECT c.name AS "Преступление"
FROM Crime c
JOIN Person_crime p ON p.person_id = c.id
JOIN Person pp ON pp.id = p.person_id
WHERE pp.name = 'Уинстон Смит';

SELECT p.name AS "Имя"
FROM Person p
JOIN Person_event pe ON pe.person_id = p.id
JOIN Event e ON e.id = pe.event_id
JOIN Department d ON d.id = p.department_id
WHERE d.name = 'Исторический отдел' AND e.name = 'Двухминутка ненависти';

SELECT e.name AS "Название"
FROM Event e
JOIN Person_event pe ON pe.event_id = e.id
JOIN Person p ON p.id = pe.person_id
JOIN Party par ON par.id = p.party_id
WHERE par.type = 'Внутренняя' AND p.qualities = 'интеллигентность';

SELECT name FROM Person
WHERE id IN (SELECT person_id FROM Person_crime);


SELECT name FROM Event
WHERE id IN(SELECT event_id FROM Person_event
            WHERE event_id IN(SELECT id FROM Person
                              WHERE id IN(SELECT person_id FROM Person_crime
                                          WHERE crime_id IN(SELECT id FROM Crime))));
