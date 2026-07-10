-- ========================
-- HRM Database Schema
-- ========================

-- 1. Users Table (for authentication)
CREATE TABLE users (
    user_id      INT PRIMARY KEY AUTO_INCREMENT,
    email        VARCHAR(150) NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    role         VARCHAR(20)  NOT NULL
);

-- 2. Employees Table
CREATE TABLE employees (
    employee_id  INT PRIMARY KEY AUTO_INCREMENT,
    name         VARCHAR(100) NOT NULL,
    email        VARCHAR(150) NOT NULL UNIQUE,
    department   VARCHAR(100) NOT NULL,
    designation  VARCHAR(100) NOT NULL,
    phone        VARCHAR(15),
    joining_date DATE         NOT NULL,
    user_id      INT UNIQUE,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE SET NULL
);

-- 3. Tasks Table
CREATE TABLE tasks (
    task_id      INT PRIMARY KEY AUTO_INCREMENT,
    title        VARCHAR(255) NOT NULL,
    description  TEXT,
    status       ENUM('PENDING','IN_PROGRESS','COMPLETED') NOT NULL DEFAULT 'PENDING',
    priority     ENUM('LOW','MEDIUM','HIGH')               NOT NULL DEFAULT 'MEDIUM',
    due_date     DATE,
    employee_id  INT NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
        ON DELETE CASCADE
);

-- 4. Leaves Table
CREATE TABLE leaves (
    leave_id     INT PRIMARY KEY AUTO_INCREMENT,
    leave_type   ENUM('SICK','CASUAL','ANNUAL')            NOT NULL,
    start_date   DATE                                      NOT NULL,
    end_date     DATE                                      NOT NULL,
    reason       TEXT,
    status       ENUM('PENDING','APPROVED','REJECTED')     NOT NULL DEFAULT 'PENDING',
    employee_id  INT NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
        ON DELETE CASCADE,
    CHECK (end_date >= start_date)
);

-- ========================
-- Indexes
-- ========================
CREATE INDEX idx_employees_email      ON employees(email);
CREATE INDEX idx_tasks_employee_id    ON tasks(employee_id);
CREATE INDEX idx_tasks_status         ON tasks(status);
CREATE INDEX idx_leaves_employee_id   ON leaves(employee_id);
CREATE INDEX idx_leaves_status        ON leaves(status);