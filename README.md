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

The project can also be run using Docker and Docker Compose. This automatically downloads the required Docker images, creates the MariaDB database, imports the database schema and starts the Java application.

The database username and password are automatically configured using the credentials specified in the Docker Compose file.

### Dependencies

- Git
- Docker
- Docker Compose

The Java Development Kit (JDK), MariaDB Server and MariaDB JDBC Driver do not need to be installed separately when running the application using Docker.

### Preparing Docker

Ensure Docker is installed and running before starting the application.

Verify that Docker and Docker Compose are installed:

```bash
docker --version
docker compose version
```

**Windows and macOS**

Start Docker Desktop and ensure the Docker Engine is running.

**Linux (systemd-based distributions)**

Start the Docker service in the background:

```bash
sudo systemctl start docker
```

Optionally, configure Docker to start automatically when the operating system boots:

```bash
sudo systemctl enable docker
```

If you encounter a Docker permission error, you can add your user to the Docker group:

```bash
sudo usermod -aG docker $USER
newgrp docker
```

Note: Membership of the Docker group grants root-level privileges. Alternatively, Docker commands can be executed using `sudo`.

### Running the Application

1. Clone the repository:

   ```bash
   git clone https://github.com/benwood256/Construction_Project_Data_Management_System.git
   ```

2. Navigate into the project directory:

   ```bash
   cd Construction_Project_Data_Management_System
   ```

3. Ensure the database schema file has readable permissions (Linux and macOS only):

   ```bash
   chmod 644 database/schema.sql
   ```

   This allows the MariaDB container to read the SQL file during database initialisation. The Docker Compose configuration also includes SELinux-compatible volume labelling for distributions such as Fedora.

4. Start the MariaDB database in the background:

   ```bash
   docker compose up -d database
   ```

   The `-d` flag runs the container in detached mode, allowing you to continue using the terminal.

   On the first launch, MariaDB automatically creates the database, configures the database user and imports the database schema.

5. Check the database container status:

   ```bash
   docker compose ps
   ```

   The database container should eventually display a healthy status.

6. Run the Java application interactively:

   ```bash
   docker compose run --rm app
   ```

   Docker Compose waits for the database to become healthy before starting the Java application.

   The `--rm` flag automatically removes the application container when the program exits.

7. Enter the following database connection details when prompted:

   | Setting | Value |
   |---|---|
   | Database URL | `jdbc:mariadb://database:3306/poisePMS` |
   | Username | `poise_user` |
   | Password | `poise_password` |

   These credentials are predefined for local development and demonstration purposes.

### Stopping the Containers

To stop and remove the containers:

```bash
docker compose down
```

Database information is stored in a persistent Docker volume, so project data is retained when the containers are stopped or removed.

### Restarting the Application

To restart the application using the existing database:

```bash
docker compose up -d database
docker compose run --rm app
```

### Updating the Application

To download the latest version of the Java application from Docker Hub:

```bash
docker compose pull app
```

Then run the application:

```bash
docker compose run --rm app
```

### Troubleshooting

**Docker daemon is not running**

Ensure Docker Desktop is running on Windows or macOS, or start the Docker service on Linux:

```bash
sudo systemctl start docker
```

**Database container fails to start**

Inspect the MariaDB container logs:

```bash
docker compose logs database
```

**Database schema permission denied**

On Linux or macOS, ensure the database schema file has readable permissions:

```bash
chmod 644 database/schema.sql
```

**Database tables do not exist**

If database initialisation was interrupted or unsuccessful, MariaDB may retain a partially initialised database.

To completely reset the database and reimport the schema:

```bash
docker compose down -v
docker compose up -d database
docker compose run --rm app
```

**Warning:** The `-v` flag permanently removes the existing database volume and all stored database information. Only perform this step if the existing data is no longer required.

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
