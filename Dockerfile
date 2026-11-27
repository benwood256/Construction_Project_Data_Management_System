# java 17
FROM eclipse-temurin:17-jdk

# sets working directory (i.e. these files)
WORKDIR /app

# copies java source files
COPY src/ /app/src/

# copies MariaDB JDBC driver
COPY lib/ /app/lib/

# compiles Java file
RUN javac -cp "lib/mariadb-java-client-3.5.10.jar" -d out src/JDBC.java

# Runs application
CMD ["java", "-cp", "out:lib/mariadb-java-client-3.5.10.jar", "JDBC.JDBC"]