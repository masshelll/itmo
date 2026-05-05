select l.ФАМИЛИЯ, o.НЗК, u.ИД
from Н_ЛЮДИ l
         left join Н_УЧЕНИКИ u ON u.ЧЛВК_ИД = l.ИД
         left join Н_ОБУЧЕНИЯ o ON u.ЧЛВК_ИД = o.ЧЛВК_ИД
WHERE l.ФАМИЛИЯ > 'Иванов'
  AND o.ЧЛВК_ИД < 105590
  AND u.НАЧАЛО::text LIKE '1996-09-01%';

select l.ИД AS "НОМЕР", l.ФАМИЛИЯ ||' '|| l.ИМЯ ||' '|| l.ОТЧЕСТВО AS "ФИО", AVG(v.ОЦЕНКА::numeric) AS "Ср_оценка"
FROM Н_ЛЮДИ l
         JOIN Н_ВЕДОМОСТИ v ON v.ЧЛВК_ИД = l.ИД
         JOIN Н_СЕССИЯ s ON s.ЧЛВК_ИД = l.ИД
WHERE s.ГРУППА = '4100'
  AND v.ОЦЕНКА IN ('2', '3', '4', '5')
GROUP BY l.ИД, l.ФАМИЛИЯ, l.ИМЯ, l.ОТЧЕСТВО
HAVING AVG(v.ОЦЕНКА::numeric) >= (SELECT MIN(v2.ОЦЕНКА::numeric)
                                  FROM Н_ВЕДОМОСТИ v2
                                           JOIN Н_СЕССИЯ s2 ON v2.ЧЛВК_ИД = s2.ЧЛВК_ИД
                                  WHERE s2.ГРУППА = '1101'
                                    AND v2.ОЦЕНКА IN ('2', '3', '4', '5'));

SELECT
    u.ГРУППА AS "Номер группы",
    l.ИД AS "Номер студента",
    l.ФАМИЛИЯ,
    l.ИМЯ,
    l.ОТЧЕСТВО,
    u.ИД AS "Номер пункта приказа",
    u.СОСТОЯНИЕ AS "Состояние пункта"
FROM Н_ЛЮДИ l
         JOIN Н_УЧЕНИКИ u ON l.ИД = u.ЧЛВК_ИД
         JOIN Н_ГРУППЫ_ПЛАНОВ gp ON u.ГРУППА = gp.ГРУППА
WHERE u.НАЧАЛО > '2012-09-01'
  AND EXISTS (
    SELECT 1
    FROM Н_ПЛАНЫ pl
             JOIN Н_ФОРМЫ_ОБУЧЕНИЯ fo ON pl.ФО_ИД = fo.ИД
    WHERE pl.ИД = gp.ПЛАН_ИД
      AND pl.КУРС = '1'
      AND fo.НАИМЕНОВАНИЕ = 'Очная'
);

DROP TABLE IF EXISTS Н_В_СВЯЗИ_С_ПРИКАЗОМ CASCADE;
DROP TABLE IF EXISTS Н_ВЕДОМОСТИ CASCADE;
DROP TABLE IF EXISTS Н_СЕССИЯ CASCADE;
DROP TABLE IF EXISTS Н_ОБУЧЕНИЯ CASCADE;
DROP TABLE IF EXISTS Н_УЧЕНИКИ CASCADE;
DROP TABLE IF EXISTS Н_ГРУППЫ_ПЛАНОВ CASCADE;
DROP TABLE IF EXISTS Н_ПЛАНЫ CASCADE;
DROP TABLE IF EXISTS Н_ЛЮДИ CASCADE;
DROP TABLE IF EXISTS Н_ФОРМЫ_ОБУЧЕНИЯ CASCADE;
DROP TABLE IF EXISTS Н_ОЦЕНКИ CASCADE;
DROP TABLE IF EXISTS Н_ВИДЫ_ОБУЧЕНИЯ CASCADE;
DROP TABLE IF EXISTS Н_ВИДЫ_РАБОТ CASCADE;
DROP TABLE IF EXISTS Н_ДИСЦИПЛИНЫ CASCADE;

DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
GRANT ALL ON SCHEMA public TO postgres;
GRANT ALL ON SCHEMA public TO public;