SELECT d.name AS "Отдел", p.name AS "Сотрудник"
FROM Department d LEFT JOIN Person p ON d.id = p.department_id;

SELECT p.name
FROM Person p
WHERE NOT EXISTS (
    SELECT 1
    FROM Person_crime pc
    WHERE pc.person_id = p.id
);
--Уникальность на несколько полей
ALTER TABLE Event
    ADD CONSTRAINT unique_date UNIQUE (date, name);

SELECT p.name AS "Имя", d.name AS "Отдел", e.name AS "Событие"
FROM Person p
         JOIN Party pr ON p.party_id = pr.id
         JOIN Person_event pe ON p.id = pe.person_id
         JOIN Event e ON pe.event_id = e.id
         JOIN Department d ON p.department_id = d.id
WHERE pr.type = 'Внутренняя' and e.name = 'Двухминутка ненависти';

SELECT ip.name AS "Лидер", d.name AS "Отдел"
FROM ideological_person ip
         JOIN Country c ON ip.country_id = c.id
         JOIN Party pr ON pr.country_id = c.id
         JOIN Person p ON p.party_id = pr.id
         JOIN Department d ON p.department_id = d.id
WHERE ip.role = 'Лидер партии' AND d.name = 'Исторический отдел';



SELECT p.type AS "Партия", COUNT(pp.id) AS "Количество людей"
FROM Party p
         LEFT JOIN Person pp ON p.id = pp.party_id
GROUP BY p.type;

SELECT ip.name AS "Имя идеолога"
FROM ideological_person ip
         JOIN Country c ON c.id = ip.country_id
         JOIN Person p ON p.country_id = c.id
WHERE p.name = 'Уинстон Смит';

SELECT c.name AS "Страна", COUNT(p.id) AS "Количество людей"
FROM Country c
         LEFT JOIN Person p ON p.country_id = c.id
GROUP BY c.name
ORDER BY c.name;

SELECT c.name AS "Преступление"
FROM Country c
         JOIN Person p ON p.country_id = c.id
WHERE p.qualities = 'интеллигентность'

SELECT c.name AS "Преступление"
FROM Country c
WHERE c.id IN (SELECT p.id FROM Person p WHERE p.qualities = 'интеллигентность');

SELECT p.name, c.name, pr.type, ip.name
FROM Person p
         JOIN Person_crime pc ON p.id = pc.person_id
         JOIN Crime c ON c.id = pc.crime_id
         JOIN Party pr ON p.party_id = pr.id
         JOIN Country cnt ON cnt.id = p.country_id
         JOIN Ideological_person ip ON ip.country_id = cnt.id

SELECT c.name AS "Название стран"
FROM Country c
         JOIN Person p ON p.country_id = p.id
         JOIN Person_crime pc ON pc.person_id = p.id
         JOIN Crime cr ON cr.id = pc.crime_id
WHERE cr.name LIKE 'Мысль'
GROUP BY c.name
HAVING COUNT(*) > 2;

SELECT p.name
FROM Person p
WHERE NOT EXISTS (
    SELECT 1
    FROM Person_event pe
    WHERE pe.person_id = p.id
);

SELECT p.name
FROM Person p
         LEFT JOIN Person_event pe ON pe.person_id = p.id
WHERE pe.person_id IS NULL;

ALTER TABLE ideological_person
    ADD CONSTRAINT chk_role
        CHECK (role IN ('Лидер партии', 'Враг народа'));

SELECT *
FROM Person
ORDER BY id DESC
LIMIT 3;

SELECT d.name
FROM Department d
         LEFT JOIN Person p ON p.department_id = d.id
WHERE p.department_id IS NULL;

ALTER TABLE person ALTER COLUMN qualities SET NOT NULL;

CREATE SEQUENCE Doctrine;

SELECT name FROM Person
ORDER BY id
LIMIT 10
    OFFSET 10;
ALTER TABLE Event
ADD CONSTRAINT unique_date UNIQUE (date, name);



SELECT d.name, COUNT(p.id)
FROM Department d
         JOIN Person p ON p.department_id = d.id
GROUP BY d.name
ORDER BY name;