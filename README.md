# PoisePMS – Construction Project Data Management System

## Description

PoisePMS is a Java-based project management application developed using JDBC (Java Database Connectivity) and MariaDB.

The application allows users to manage construction projects by storing and retrieving project information from a MariaDB database.

Users can create new projects, view existing projects, update project information, delete projects and finalise completed projects. The application also allows users to manage people associated with projects, including architects, contractors and customers.

The application uses JDBC to establish a connection between the Java program and the MariaDB database, allowing project and people information to be stored persistently.

## Features

* View existing projects using their project ID.
* Add new construction projects to the database.
* Update existing project information.
* Delete projects from the database.
* Finalise completed projects and record their completion dates.
* Search for projects using their project ID.
* Manage people associated with projects, including architects, contractors and customers.
* Store project and people information persistently using MariaDB.
* Validate user input and database connection details.

## Project Structure

```text
PoisePMS/
│
├── database/
│   └── schema.sql
│
├── lib/
│   └── mariadb-java-client-3.5.10.jar
│
├── src/
│   └── JDBC.java
│
├── Dockerfile
└── README.md
```

## Installation & Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/benwood256/Construction_Project_Data_Management_System
   ```

2. Navigate into the project directory:

   ```bash
   cd Construction_Project_Data_Management_System
   ```

3. Install the dependencies:

   * Java Development Kit (JDK 17 or later).
   * MariaDB Server.
   * MariaDB JDBC Driver (included in the `lib` directory).

4. Start the MariaDB service:

   ```bash
   sudo systemctl start mariadb
   ```

5. Set up the database:

   * Open MariaDB:

     ```bash
     sudo mariadb
     ```

   * Create a database user (replace `poise_user` and `your_password` with your own):

     ```sql
     CREATE USER 'poise_user'@'localhost' IDENTIFIED BY 'your_password';
     ```

   * Exit MariaDB:

     ```sql
     EXIT;
     ```

   * Execute the database schema from the project root:

     ```bash
     sudo mariadb < database/schema.sql
     ```

   * Reopen MariaDB:

     ```bash
     sudo mariadb
     ```

   * Grant the user the necessary database permissions:

     ```sql
     GRANT SELECT, INSERT, UPDATE, DELETE
     ON poisePMS.*
     TO 'poise_user'@'localhost';

     FLUSH PRIVILEGES;
     ```

   * Exit MariaDB:

     ```sql
     EXIT;
     ```

   * The schema automatically creates the `poisePMS` database and all required tables and relationships.

6. Compile the Java application:

   ```bash
   mkdir -p out
   javac -cp "lib/mariadb-java-client-3.5.10.jar" -d out src/JDBC.java
   ```

7. Run the application:

   ```bash
   java -cp "out:lib/mariadb-java-client-3.5.10.jar" JDBC.JDBC
   ```

## Docker Setup

The project can also be run using Docker and Docker Compose. This automatically creates the MariaDB database, imports the database schema and starts the Java application. You can't create your own username or password, it automatically creates them for you.

### Dependencies
- Docker
- Docker Compose

### Running the Application

1. Clone the repository:

   ```bash
   git clone https://github.com/benwood256/Construction_Project_Data_Management_System.git
   cd Construction_Project_Data_Management_System
   ```

2. Start the MariaDB database:

   ```bash
   docker compose up -d database
   ```

3. Run the Java application interactively:

   ```bash
   docker compose run --rm app
   ```

4. Enter the following database connection details when prompted:

   | Setting | Value |
   |---|---|
   | Database URL | `jdbc:mariadb://database:3306/poisePMS` |
   | Username | `poise_user` |
   | Password | `poise_password` |

### Stopping the Containers

To stop and remove the containers:

```bash
docker compose down
```

Database information is stored in a Docker volume, so project data persists when the containers are stopped.

### Docker Hub

The application image is available on Docker Hub:

[benwood256/construction_project_data_management_system](https://hub.docker.com/r/benwood256/construction_project_data_management_system)

## Usage

* Launch the application using the run command provided above.
* Enter your MariaDB connection URL when prompted (e.g. `jdbc:mariadb://localhost:3306/poisePMS`).
* Enter your MariaDB database username and password.
* Once successfully connected, select an option from the main menu to manage projects or people.
* Follow the prompts to enter project information, search for existing records or make changes to the database.
* Select `0` from the main menu to exit the application.