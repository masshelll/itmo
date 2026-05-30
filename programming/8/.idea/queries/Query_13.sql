CREATE TABLE Н_ЛЮДИ (
                        ИД INTEGER PRIMARY KEY,
                        ФАМИЛИЯ VARCHAR(100),
                        ИМЯ VARCHAR(100),
                        ОТЧЕСТВО VARCHAR(100),
                        ДАТА_РОЖДЕНИЯ TIMESTAMP
);

CREATE TABLE Н_ФОРМЫ_ОБУЧЕНИЯ (
                                  ИД INTEGER PRIMARY KEY,
                                  НАИМЕНОВАНИЕ VARCHAR(200)
);

CREATE TABLE Н_ПЛАНЫ
(
    ИД    INTEGER PRIMARY KEY,
    ФО_ИД INTEGER REFERENCES Н_ФОРМЫ_ОБУЧЕНИЯ (ИД),
    КУРС  VARCHAR(2)
);
CREATE TABLE Н_ГРУППЫ_ПЛАНОВ (
                                 ИД INTEGER PRIMARY KEY,
                                 ГРУППА VARCHAR(20),
                                 ПЛАН_ИД INTEGER REFERENCES Н_ПЛАНЫ(ИД)
);

CREATE TABLE Н_УЧЕНИКИ (
                           ИД INTEGER PRIMARY KEY,
                           ЧЛВК_ИД INTEGER REFERENCES Н_ЛЮДИ(ИД),
                           ГРУППА VARCHAR(20),
                           НАЧАЛО TIMESTAMP,
                           СОСТОЯНИЕ VARCHAR(50)
);

CREATE TABLE Н_ВИДЫ_ОБУЧЕНИЯ (
                                 ИД INTEGER PRIMARY KEY,
                                 НАИМЕНОВАНИЕ VARCHAR(200)
);

CREATE TABLE Н_ОБУЧЕНИЯ (
                            ЧЛВК_ИД INTEGER REFERENCES Н_ЛЮДИ(ИД),
                            ВИД_ОБУЧ_ИД INTEGER REFERENCES Н_ВИДЫ_ОБУЧЕНИЯ(ИД),
                            НЗК VARCHAR(20),
                            PRIMARY KEY (ЧЛВК_ИД, ВИД_ОБУЧ_ИД)
);

CREATE TABLE Н_ВЕДОМОСТИ (
                             ИД INTEGER PRIMARY KEY,
                             ЧЛВК_ИД INTEGER REFERENCES Н_ЛЮДИ(ИД),
                             НОМЕР_ДОКУМЕНТА VARCHAR(40),
                             ОЦЕНКА VARCHAR(8),
                             СРОК_СДАЧИ TIMESTAMP,
                             ДАТА TIMESTAMP,
                             СЭС_ИД INTEGER,
                             ТВ_ИД INTEGER,
                             ВЕД_ИД INTEGER,
                             СОСТОЯНИЕ VARCHAR(12),
                             ОТД_ИД INTEGER,
                             БУКВА VARCHAR(8)
);

CREATE TABLE Н_СЕССИЯ (
                          ИД INTEGER PRIMARY KEY,
                          ЧЛВК_ИД INTEGER REFERENCES Н_ЛЮДИ(ИД),
                          ГРУППА VARCHAR(20)
);

DROP TABLE IF EXISTS Н_ВЕДОМОСТИ CASCADE;