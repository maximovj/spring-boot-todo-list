-- Crear tablas si no existen
CREATE TABLE IF NOT EXISTS tbl_users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100),
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN DEFAULT true,
    role VARCHAR(20) DEFAULT 'USER'
);

CREATE TABLE IF NOT EXISTS tbl_tasks (
    id SERIAL PRIMARY KEY,
    task_name VARCHAR(100) NOT NULL,
    task_description TEXT,
    task_status VARCHAR(20) DEFAULT 'PENDING',
    user_id INTEGER REFERENCES tbl_users(id)
);

CREATE TABLE IF NOT EXISTS user_tasks (
    user_id INTEGER REFERENCES tbl_users(id),
    task_id INTEGER REFERENCES tbl_tasks(id)
);