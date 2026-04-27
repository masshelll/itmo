CREATE TABLE Department (
                            id SERIAL PRIMARY KEY,
                            name VARCHAR(255) NOT NULL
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
                        gender VARCHAR(30),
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

ALTER TABLE person ADD COLUMN country_id integer REFERENCES country(id);

UPDATE person
SET country_id = 1
WHERE name IN ('Уинстон Смит', 'О''Брайен', 'Темноволосая девушка');

SELECT d.name AS "Отдел", p.name AS "Сотрудник"
FROM Department d LEFT JOIN Person p ON d.id = p.department_id;

SELECT p.name
FROM Person p
WHERE NOT EXISTS (
    SELECT 1
    FROM Person_crime pc
    WHERE pc.person_id = p.id
);

ALTER TABLE Event
ADD CONSTRAINT unique_date UNIQUE (date, name);

CREATE SEQUENCE Doctrine;

SELECT name FROM Person
ORDER BY id
LIMIT 10
OFFSET 10;

SELECT d.name, COUNT(p.id)
FROM Department d
JOIN Person p ON p.department_id = d.id
GROUP BY d.name
ORDER BY name;
