# Use Java 11 image
FROM eclipse-temurin:17

# Set working directory
WORKDIR /app

# Copy project files
COPY . /app

# Compile Java files
RUN javac -d . JDBC.java

# Executes Main class
CMD ["java", "task_19.JDBC"]