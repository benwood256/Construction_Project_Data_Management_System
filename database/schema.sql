-- =====================================================
-- PoisePMS Database Schema
-- Creates the database and tables for the JDBC project
-- =====================================================

-- Create the database
CREATE DATABASE IF NOT EXISTS poisePMS
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Select the database
USE poisePMS;


-- =====================================================
-- Projects table
-- Stores information about each construction project
-- =====================================================

CREATE TABLE IF NOT EXISTS projects (
    project_id INT PRIMARY KEY,
    project_name VARCHAR(255) NOT NULL,
    building_type VARCHAR(100) NOT NULL,
    physical_address VARCHAR(255) NOT NULL,
    erf_number VARCHAR(100) NOT NULL,
    total_fee DECIMAL(12,2) NOT NULL,
    amount_paid DECIMAL(12,2) NOT NULL,
    deadline DATE NOT NULL,
    finalised BOOLEAN NOT NULL DEFAULT FALSE,
    completion_date DATE DEFAULT NULL
) ENGINE=InnoDB;


-- =====================================================
-- People table
-- Stores information about customers and professionals
-- =====================================================

CREATE TABLE IF NOT EXISTS people (
    person_id INT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    telephone VARCHAR(30) NOT NULL,
    email VARCHAR(255) NOT NULL,
    physical_address VARCHAR(255) NOT NULL
) ENGINE=InnoDB;


-- =====================================================
-- Project_People table
-- Connects people to projects and records their roles
-- =====================================================

CREATE TABLE IF NOT EXISTS project_people (
    project_id INT NOT NULL,
    person_id INT NOT NULL,
    role VARCHAR(100) NOT NULL,

    PRIMARY KEY (project_id, person_id),

    CONSTRAINT fk_project_people_project
        FOREIGN KEY (project_id)
        REFERENCES projects(project_id),

    CONSTRAINT fk_project_people_person
        FOREIGN KEY (person_id)
        REFERENCES people(person_id)

) ENGINE=InnoDB;