CREATE TABLE IF NOT EXISTS users (
                                     id SERIAL PRIMARY KEY,
                                     login VARCHAR(255) UNIQUE NOT NULL,
                                     password_hash VARCHAR(40) NOT NULL
);

CREATE SEQUENCE IF NOT EXISTS route_id_seq START 1;

CREATE TABLE IF NOT EXISTS routes (

                                      id BIGINT PRIMARY KEY DEFAULT nextval('route_id_seq'),
                                      name TEXT NOT NULL CHECK (name <> ''),
                                      creation_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                      distance BIGINT NOT NULL CHECK (distance > 1),

                                      coords_x INTEGER NOT NULL CHECK (coords_x > -414),
                                      coords_y INTEGER NOT NULL CHECK (coords_y > -275),

                                      loc_from_x DOUBLE PRECISION,
                                      loc_from_y INTEGER,
                                      loc_from_z DOUBLE PRECISION,

                                      addr_to_x INTEGER NOT NULL,
                                      addr_to_y INTEGER NOT NULL,
                                      addr_to_z BIGINT NOT NULL,
                                      addr_to_name VARCHAR(385) NOT NULL,

                                      owner_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE
);


