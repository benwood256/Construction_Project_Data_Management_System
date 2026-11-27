package JDBC;

import java.util.Scanner;
import java.sql.*;

public class JDBC {

	public static void main(String[] args) {

		Scanner input = null;

		try {
			//////////////////// Welcome & database Login //////////////////////

			input = new Scanner(System.in);

			System.out.println("\n******************** Welcome to PoisePMS ********************");
			System.out.println("\nEnter your MariaDB connection details\n");

			Connection connection = null;

			// Keep requesting database details until successfully connected
			while (connection == null) {

				System.out.print("Enter your database URL");
				System.out.print("Local machine -> jdbc:mariadb://localhost:3306/poisePMS");
				System.out.print("Docker image  -> jdbc:mariadb://database:3306/poisePMS\n");
				String url = input.nextLine();

				if (!url.startsWith("jdbc:mariadb://")) {
					System.out.println("Invalid MariaDB URL, re-enter\n");
					continue;
				}

				System.out.print("Enter your database username\n");
				String user = input.nextLine();

				System.out.print("Enter your database password\n");
				String password = input.nextLine();

				if (user.isBlank() || password.isBlank()) {
					System.out.println("Username and password cannot be blank, re-enter\n");
					continue;
				}

				//////////////////// Connect to MariaDB //////////////////////

				try {
					connection = DriverManager.getConnection(url, user, password);
					System.out.println("\nSuccessfully connected to MariaDB");

				} catch (SQLException e) {
					System.out.println("\nDatabase connection error");
					System.out.println("Check your URL, username, password and database details & try again\n");
				}
			}

			///////////////////////// Interact with user /////////////////////////

			try (Connection dbConnection = connection) {

				int choice = -1;
				boolean alreadyEntered = false;

				while (choice != 0) {

					if (!alreadyEntered) {
						System.out.println("\n******************** PoisePMS Menu ********************");
						System.out.println("\nType the corresponding number below to carry out the action\n");
					} else {
						System.out.println("\n\nWelcome back, select from the options below\n");
					}

					System.out.println("1. View Projects");
					System.out.println("2. Add New Projects");
					System.out.println("3. Update Project Information");
					System.out.println("4. Delete Project");
					System.out.println("5. Finalise Projects");
					System.out.println("6. Find Projects");
					System.out.println("7. Manage People");
					System.out.println("0. Exit\n");

					alreadyEntered = true;

					if (!input.hasNextInt()) {
						System.out.println("Enter an integer");
						input.nextLine();
						continue;
					}

					choice = input.nextInt();
					input.nextLine();

					if (choice < 0 || choice > 7) {
						System.out.println("Enter numbers 0 through 7 only");
						continue;
					}

					if (choice == 0) {
						System.out.println("\n********** Exiting Program **********");
					}
					else if (choice == 1) {
						System.out.println("\n********** View Projects **********\n");
						viewProjects(input, dbConnection);
					}
					else if (choice == 2) {
						System.out.println("\n********** Add New Projects **********\n");
						addProject(input, dbConnection);
					}
					else if (choice == 3) {
						System.out.println("\n********** Update Project Information **********\n");
						updateProject(input, dbConnection);
					}
					else if (choice == 4) {
						System.out.println("\n********** Delete Project **********\n");
						deleteProject(input, dbConnection);
					}
					else if (choice == 5) {
						System.out.println("\n********** Finalise Projects **********\n");
						finaliseProject(input, dbConnection);
					}
					else if (choice == 6) {
						System.out.println("\n********** Find Projects **********\n");
						findProjects(input, dbConnection);
					}
					else if (choice == 7) {
						System.out.println("\n********** Manage People **********\n");
						managePeople(input, dbConnection);
					}
				}
			}

		} catch (IllegalArgumentException e) {
			System.out.println(e.getMessage());

		} catch (SQLException e) {
			System.out.println("\nA database error occurred: " + e.getMessage());

		} finally {
			if (input != null) {
				input.close();
			}
		}
	}

		
	//////////////////// 1 entered -> View projects //////////////////////
	public static void viewProjects(Scanner input, Connection connection) // Connection -> allows me to create PreparedStatement's inside this function
		throws SQLException {                                             // Any SQL error's caught here are passed back to main
		
		int projectId = findProject(input, connection);

		// if there's no project (findProject method returns 0), exit
		if (projectId == 0) {
			System.out.println("\nExiting back to main menu\n");
			return;
		}
	}
	
	//////////////////// 2 entered -> Create new project //////////////////////
	public static void addProject(Scanner input, Connection connection)
	        throws SQLException {
			
			System.out.println("***** Creating a new project *****\n");
			
			//////////////////// Collect project information ////////////////////
			System.out.println("\nEnter the projects ID (or 0 to return to the main menu)");
			int projectId = input.nextInt();
			input.nextLine();

			// if findProject method receives 0, it returns to main menu (so user can't pass 0 here)
			// this prevents that option
			if (projectId == 0) {
				System.out.println("\nReturning to main menu.\n");
    			return;
			}
			
			System.out.println("\nEnter the projects name");
			String projectName = input.nextLine();
			
			System.out.println("Enter the building type");
			String buildingType = input.nextLine();
			
			System.out.println("Enter the physical address");
			String address = input.nextLine();
			
			System.out.println("Enter the ERF number");
			String erfNumber = input.nextLine();
			
			System.out.println("Enter the total fee");
			float totalFee = input.nextFloat();
			input.nextLine();
			
			System.out.println("Enter the amount paid");
			float amountPaid = input.nextFloat();
			input.nextLine();
			
			System.out.println("Enter the deadline date (YYYY-MM-DD)");
			String deadline = input.nextLine();
						
			
			//////////////////// Insert data into table ////////////////////
			
			System.out.println("\n******* Inserting project data into the database *******\n");
			
			// SQL query to insert the new project
			String sql = """
			    INSERT INTO projects
			        (project_id, project_name, building_type, physical_address,
			         erf_number, total_fee, amount_paid, deadline)
			    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
			    """;

			// Execute the above query
			try (PreparedStatement statement = connection.prepareStatement(sql)) {

			    statement.setInt(1, projectId);
			    statement.setString(2, projectName);
			    statement.setString(3, buildingType);
			    statement.setString(4, address);
			    statement.setString(5, erfNumber);
			    statement.setFloat(6, totalFee);
			    statement.setFloat(7, amountPaid);
			    statement.setDate(8, java.sql.Date.valueOf(deadline));

			    // Insert the project into the database
			    statement.executeUpdate();
			}

			System.out.println("Project successfully added to the database!\n");
			
			//////////////////// Assign people to the project ////////////////////
			System.out.println("\nThis project requires a Project Manager, Architect, Customer & Structural Engineer assigned to it\n");
			assignPerson(input, connection, projectId, "Architect");
			assignPerson(input, connection, projectId, "Structural Engineer");
			assignPerson(input, connection, projectId, "Project Manager");
			assignPerson(input, connection, projectId, "Customer");
			
			
			//////////////////// Assign project name (if required) ////////////////////
			if (projectName.isBlank()) {

				// Find the person who is the customer for this project, retrieve their name
			    String customerSql = """
				    SELECT people.name
				    FROM people
				    JOIN project_people
				        ON people.person_id = project_people.person_id
				    WHERE project_people.project_id = ?
				        AND project_people.role = 'Customer'
				    """;
			    
			    // Execute the above query
			    try (PreparedStatement statement = connection.prepareStatement(customerSql)) {
			        statement.setInt(1, projectId);

			        // Retrieve customer information
			        try (ResultSet results = statement.executeQuery()) {

			        	// ensure customer was found
			            if (results.next()) {
			                String customerName = results.getString("name");

			                // new project name
			                String newProjectName = buildingType + " " + customerName;

			                // Query to update the 'projects' table with the new name
			                String updateSql =
			                    "UPDATE projects SET project_name = ? WHERE project_id = ?";

			                // Carry out the above query
			                try (PreparedStatement update = connection.prepareStatement(updateSql)) {
			                    update.setString(1, newProjectName);
			                    update.setInt(2, projectId);
			                    update.executeUpdate();
			                }
			            }
			        }
			    }
			}
	}

	//////////////////// 3 entered -> Update project data //////////////////////
	public static void updateProject(Scanner input, Connection connection)
	        throws SQLException {
		
		int projectId = findProject(input, connection);

		if (projectId == 0) {
			System.out.println("\nExiting back to main menu\n");
			return;
		}
		
		//////////////////// Get New Project Data //////////////////////
		
		System.out.println("\nLeave any field blank to keep its current value\n");
		
		System.out.println("Enter new project name");
		String projectName = input.nextLine();
		
		System.out.println("Enter new building type");
		String buildingType = input.nextLine();
		
		System.out.println("Enter new physical address");
		String address = input.nextLine();
		
		System.out.println("Enter new ERF number");
		String erfNumber = input.nextLine();
		
		System.out.println("Enter new total fee");
		String totalFee = input.nextLine();
		
		System.out.println("Enter new amount paid");
		String amountPaid = input.nextLine();
		
		System.out.println("Enter new deadline (YYYY-MM-DD)");
		String deadline = input.nextLine();
			
		//////////////////// Update database //////////////////////
		
		// SQL query
		String updateSql = """
			UPDATE projects
			SET project_name = COALESCE(?, project_name),
				building_type = COALESCE(?, building_type),
				physical_address = COALESCE(?, physical_address),
				erf_number = COALESCE(?, erf_number),
				total_fee = COALESCE(?, total_fee),
				amount_paid = COALESCE(?, amount_paid),
				deadline = COALESCE(?, deadline)
			WHERE project_id = ?
			""";
		
		// Run SQL query
		try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
		
			// Text fields -> if empty pass null, if user changed it, swap it with their input
			statement.setString(1, projectName.isBlank() ? null : projectName); // null means it keeps it's current value
			statement.setString(2, buildingType.isBlank() ? null : buildingType);
			statement.setString(3, address.isBlank() ? null : address);
			statement.setString(4, erfNumber.isBlank() ? null : erfNumber);
			
			// Numeric fields
			if (totalFee.isBlank()) {
				statement.setNull(5, java.sql.Types.DECIMAL);
			} else {
				statement.setBigDecimal(5, new java.math.BigDecimal(totalFee));
			}
			
			if (amountPaid.isBlank()) {
				statement.setNull(6, java.sql.Types.DECIMAL);
			} else {
				statement.setBigDecimal(6, new java.math.BigDecimal(amountPaid));
			}
			
			// Date field
			if (deadline.isBlank()) {
				statement.setNull(7, java.sql.Types.DATE);
			} else {
				statement.setDate(7, java.sql.Date.valueOf(deadline));
			}
			
			// Bug fix -> projectId still needs to be passed back to the database
			statement.setInt(8, projectId);
			
			// Execute update
			statement.executeUpdate();
		}
		
		System.out.println("\nProject successfully updated!");

	}

	//////////////////// 4 entered -> Delete projects //////////////////////
	public static void deleteProject(Scanner input, Connection connection)
	        throws SQLException {
		
	        // Find the project and return its ID
	        int projectId = findProject(input, connection);

			if (projectId == 0) {
				System.out.println("\nExiting back to main menu\n");
				return;
			}

	        // Confirm the user wants to delete the project
	        System.out.println("\nAre you sure you want to delete this project? (yes/no)");
	        String confirm = input.nextLine();

	        if (confirm.equalsIgnoreCase("yes")) {

	            // Delete the project's relationships with people first
	            String peopleSql = "DELETE FROM project_people WHERE project_id = ?";

	            // Delete the project itself
	            String projectSql = "DELETE FROM projects WHERE project_id = ?";

	            // Run both queries as a transaction
	            boolean previousAutoCommit = connection.getAutoCommit();

	            try {
	                connection.setAutoCommit(false);

	                // Bug fix -> you need to remove the people or they'll be assigned to an empty project
	                try (PreparedStatement statement = connection.prepareStatement(peopleSql)) {
	                    statement.setInt(1, projectId);
	                    statement.executeUpdate();
	                }

	                try (PreparedStatement statement = connection.prepareStatement(projectSql)) {
	                    statement.setInt(1, projectId);
	                    statement.executeUpdate();
	                }

	                connection.commit();
	                System.out.println("\nProject successfully deleted!");

	            } catch (SQLException e) {
	                connection.rollback();
	                throw e;

	            } finally {
	                connection.setAutoCommit(previousAutoCommit);
	            }

	        } else {
	            System.out.println("\nDeletion cancelled.");
	        }  
	}


	//////////////////// 5 entered -> Convert project to 'finalised' //////////////////////
	public static void finaliseProject(Scanner input, Connection connection)
			throws SQLException {
	
		// Find project and store its ID
		int projectId = findProject(input, connection);

		if (projectId == 0) {
			System.out.println("\nExiting back to main menu\n");
			return;
		}
		
		// Ask for completion date
		System.out.println("\nEnter the completion date (YYYY-MM-DD)");
		String completionDate = input.nextLine();
		
		// SQL query to mark the project as finalised
		String sql = """
			    UPDATE projects
			    SET finalised = TRUE,
			        completion_date = ?
			    WHERE project_id = ?
			    AND finalised = FALSE
		    """;
		
		// Execute SQL query
		try (PreparedStatement statement = connection.prepareStatement(sql)) {
		
			// Convert the user's date into an SQL date
			statement.setDate(1, java.sql.Date.valueOf(completionDate));
			
			// Specify which project to finalise
			statement.setInt(2, projectId);
			
			// Update the database
			int rowsAffected = statement.executeUpdate();

			if (rowsAffected > 0) {
			    System.out.println("\nProject successfully finalised!");
			} else {
			    System.out.println("\nProject is already finalised.");
			}
		}
	}

	//////////////////// 6 entered -> Search for projects //////////////////////
	public static void findProjects(Scanner input, Connection connection)
		throws SQLException {
		
		while (true) {
			
			System.out.println("\n***** Search Projects *****");
			System.out.println("1. View incomplete projects");
			System.out.println("2. View overdue projects");
			System.out.println("0. Return to main menu");
			
			String choice = input.nextLine();
			
			if (choice.equals("0")) {
				break;
			}
			
			String sql;
			
			if (choice.equals("1")) {
			
				// Find projects that haven't been finalised
				sql = "SELECT * FROM projects WHERE finalised = FALSE";
			
			} else if (choice.equals("2")) {
			
				// Find projects past their deadline that haven't been finalised
				sql = """
					SELECT * FROM projects
					WHERE deadline < CURDATE()
					AND finalised = FALSE
				""";
			
			} else {
				System.out.println("Invalid selection. Enter 0, 1 or 2.");
				continue;
			}
			
			// Execute the selected query
			try (PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet results = statement.executeQuery()) {
				
				boolean projectsFound = false;
				
				while (results.next()) {
					projectsFound = true;
					
					System.out.println("\nProject ID: " + results.getInt("project_id"));
					System.out.println("Project Name: " + results.getString("project_name"));
					System.out.println("Deadline: " + results.getDate("deadline"));
					System.out.println("Finalised: " + results.getBoolean("finalised"));
				}
			
				if (!projectsFound) {
				System.out.println("\nNo matching projects found.");
				}
			}
		}
	}

	
	//////////////////// 7 entered -> Manage the 'people' table //////////////////////
	public static void managePeople(Scanner input, Connection connection)
		throws SQLException {
		
		// Create a sub-table as there are a few different options required to manage this table
		while (true) {
		
			System.out.println("\n***** Manage People *****");
			System.out.println("1. View all people");
			System.out.println("2. Add a new person");
			System.out.println("3. Delete a person");
			System.out.println("0. Return to main menu");
			
			// Store what the user entered
			String choice = input.nextLine();
			
			// if statements to call the correct function depending on what the user chooses
			if (choice.equals("1")) {
				displayAllPeople(connection);
			}
			else if (choice.equals("2")) {
				addPerson(input, connection); // Reused method created for creating a new project (option 2 from the main menu)
			}
			else if (choice.equals("3")) {
				deletePerson(input, connection);
			}
			// Return to main menu
			else if (choice.equals("0")) {
				break;
			}
			// handle edge cases
			else {
				System.out.println("Invalid selection. Enter 0-3.");
			}
		}
	}
	
	
	////////////////////////// People assisting methods //////////////////////////
		
	// Collect the data for a person & then passes that data into the 'people' table
	public static int addPerson(Scanner input, Connection connection)
	        throws SQLException {

		// Collect the 'person's' data
	    System.out.println("\nEnter the person's ID");
	    int personId = input.nextInt();
	    input.nextLine();

	    System.out.println("Enter their name");
	    String name = input.nextLine();

	    System.out.println("Enter their telephone");
	    String telephone = input.nextLine();

	    System.out.println("Enter their email");
	    String email = input.nextLine();

	    System.out.println("Enter their physical address");
	    String address = input.nextLine();

	    // Create SQL query
	    String sql = """
	        INSERT INTO people
	        (person_id, name, telephone, email, physical_address)
	        VALUES (?, ?, ?, ?, ?)
	        """;

	    // Insert values into 'person' table in MariaDB
	    try (PreparedStatement statement = connection.prepareStatement(sql)) {
	        statement.setInt(1, personId);
	        statement.setString(2, name);
	        statement.setString(3, telephone);
	        statement.setString(4, email);
	        statement.setString(5, address);

	        statement.executeUpdate();
	    }

	    return personId; // can then be used so I can assign this person to a project
	}
	
	// Displays current people from the table & allows a user to find one
	public static int findPerson(Scanner input, Connection connection, int projectId)
	        throws SQLException {

		// SQL query to search for person_id & name columns from the 'people' table
		String displaySql = "SELECT person_id, name FROM people WHERE person_id NOT IN ("
				+ "SELECT person_id FROM project_people WHERE project_id = ?)";
		
		// check if a person exists (& make sure that person hasn't already been assigned to this project)
	    String checkSql = "SELECT person_id, name FROM people WHERE person_id = ? AND person_id NOT IN ("
	    		+ "SELECT person_id FROM project_people WHERE project_id = ?)";
	    
	    // Bug fix -> ensure the 'people' table has data in it, otherwise the user can get stuck in an infinite loop below, repeatedly asking for an ID
	    boolean peopleExist = false;

	    // Display existing 'people' to the terminal -> so the user can select them
	    try (PreparedStatement statement = connection.prepareStatement(displaySql)) {

	        statement.setInt(1, projectId);

	        try (ResultSet results = statement.executeQuery()) {

	            System.out.println("\nAvailable people");

	            while (results.next()) {
	                peopleExist = true;

	                System.out.println(
	                    results.getInt("person_id") + " - " +
	                    results.getString("name")
	                );
	            }
	        }
	    }

	    // If no people exist, create a new person instead -> then continue below (now there is definitely data in the people table)
	    if (!peopleExist) {
	        System.out.println("No existing people found. Creating a new person.");
	        return addPerson(input, connection);
	    }

	    // Loop to ensure a correct ID is entered & person is selected
	    while (true) {
	        System.out.println("\nEnter the ID of the person to assign");
	        int personId = input.nextInt();
	        input.nextLine();

	        // Check if the person's ID exists, if not, ask again for an ID
	        try (PreparedStatement statement = connection.prepareStatement(checkSql)) {

	            statement.setInt(1, personId);
	            statement.setInt(2, projectId);

	            try (ResultSet results = statement.executeQuery()) {

	                if (results.next()) {
	                    return personId;
	                }
	                else {
	                    System.out.println("Person not found or already assigned to this project.");
	                }
	            }
	        }
	    }
	}
	
	// The handler for addPerson() & findPerson() methods -> can be called by the numbered methods & then this calls the 2 above 'Person' as needed
	// Assign a new or existing person to a project with a specific role
	public static void assignPerson(Scanner input, Connection connection,
	        int projectId, String role) throws SQLException {

	    // Ask the user to create a new person or select an existing one
	    System.out.println("\nAssigning " + role);

	    // Both called methods below return an int -> the person's ID, store this
	    int personId;

	    // Retrieve the person ID from either method
	    while (true) {
		    System.out.println("1. Create a new person");
		    System.out.println("2. Select an existing person");
		    
		    // Store response -> easier to use String instead of int, so it doesn't cause an error if letters are entered (but the block handles the data in the same way)
		    String choice = input.nextLine();
	    
		    if (choice.equals("1")) {
		        personId = addPerson(input, connection);
		        break;
		    }
		    else if (choice.equals("2")) {
		        personId = findPerson(input, connection, projectId);
		        break;
		    }
		    // Force person to keep passing data until they enter either 1 or 2
		    else {
		        System.out.println("Invalid selection, Enter 1 or 2");
		    }
	    }

	    // SQL query to associate the person with the project
	    String sql = """
	        INSERT INTO project_people
	        (project_id, person_id, role)
	        VALUES (?, ?, ?)
	        """;

	    // Insert the project ID, person ID and role into the database
	    try (PreparedStatement statement = connection.prepareStatement(sql)) {
	        statement.setInt(1, projectId);
	        statement.setInt(2, personId);
	        statement.setString(3, role);

	        statement.executeUpdate();
	    }

	    System.out.println(role + " successfully assigned!");
	}
	
	////////////////////////// Further people methods //////////////////////////
	 
	// Used to display all the details about a specific id from the 'people' table
	public static void displayAllPeople(Connection connection)
		throws SQLException {
		
		// Create SQL
		String sql = "SELECT * FROM people ORDER BY person_id";
		
		// Create prepared statement
		try (PreparedStatement statement = connection.prepareStatement(sql);
			ResultSet results = statement.executeQuery()) {
			
			boolean peopleFound = false;
			
			// Return to the terminal the results
			while (results.next()) {
				peopleFound = true;
				
				System.out.println("\nPerson ID: " + results.getInt("person_id"));
				System.out.println("Name: " + results.getString("name"));
				System.out.println("Telephone: " + results.getString("telephone"));
				System.out.println("Email: " + results.getString("email"));
				System.out.println("Address: " + results.getString("physical_address"));
			}
			
			// If no one found, return this to the terminal
			if (!peopleFound) {
				System.out.println("\nNo people found.");
			}
		}
	}


	// Handle removing a 'people' row from the table
	public static void deletePerson(Scanner input, Connection connection)
		throws SQLException {
		
		displayAllPeople(connection);

		// Check whether there are any people to delete
		String checkPeopleSql = "SELECT COUNT(*) FROM people";

		try (PreparedStatement statement = connection.prepareStatement(checkPeopleSql);
			ResultSet results = statement.executeQuery()) {

			if (results.next() && results.getInt(1) == 0) {
				System.out.println("\nNo people found to delete");
				return;
			}
		}
		
		// Allow user to enter the ID after displaying all options, then store what they entered
		System.out.println("\nEnter the ID of the person to delete");
		int personId = Integer.parseInt(input.nextLine());
		
		// Check whether the person is assigned to any projects
		String checkSql = "SELECT COUNT(*) FROM project_people WHERE person_id = ?";
		
		// Create statement to carry out query
		try (PreparedStatement statement = connection.prepareStatement(checkSql)) {
		
			// pass the personId entered to the ? in the query
			statement.setInt(1, personId);
			
			// Call the query
			try (ResultSet results = statement.executeQuery()) {
			
				if (results.next() && results.getInt(1) > 0) {
					System.out.println("\nThis person is assigned to a project.");
					System.out.println("Remove their project assignments before deleting them.");
					return;
				}
			}
		}
		
		// Create query to remove person
		String deleteSql = "DELETE FROM people WHERE person_id = ?";
		
		try (PreparedStatement statement = connection.prepareStatement(deleteSql)) {
		
			statement.setInt(1, personId);
		
			// Carry out query
			int rowsAffected = statement.executeUpdate();
			
			// If statement to check if person was successfully removed
			if (rowsAffected > 0) {
				System.out.println("\nPerson successfully deleted!");
			} else {
				System.out.println("\nPerson not found.");
			}
		}
	}

	
	////////////////////////// Project assisting methods //////////////////////////

	// Can be used to display all projects (initially I was repeating a lot of code, this method simplifies the project)
	public static boolean displayAllProjects(Connection connection)
		throws SQLException {
		
		// Retrieve all project IDs and names
		String sql = "SELECT project_id, project_name FROM projects ORDER BY project_id";
		
		// Execute the query
		try (PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet results = statement.executeQuery()) {
		
			System.out.println("Existing Projects\n");
			System.out.println("ID   | Name"); // spaced out evenly assuming the ID is 4 digits long (i.e. 1001)
		
			boolean projectsExist = false;
		
			// Display each project
			while (results.next()) {
				projectsExist = true;
		
				System.out.println(
					results.getInt("project_id") + " | " +
					results.getString("project_name")
				);
			}
				
			// Check if the table is empty
			if (!projectsExist) {
				System.out.println("No projects found.");
			}
			
			return projectsExist;
		}
	}
	

	// Used to search for a project after receiving a user's ID & then return the project's details in the terminal
	public static int findProject(Scanner input, Connection connection)
			throws SQLException {
	
		boolean projectFound = false;
		int projectId = 0;
		
		// Display available projects
		boolean projectExists = displayAllProjects(connection);
		
		if (!projectExists) {
			return 0;
		}
		
		System.out.println("\nEnter the project ID");
		
		// Loop until a valid project ID has been entered
		while (!projectFound) {
		
			// Ensure an integer is entered
			if (!input.hasNextInt()) {
				System.out.println("Enter a valid project ID");
				input.nextLine();
				continue;
			}
	
			// Store user input
			projectId = input.nextInt();
			input.nextLine();
			
			// Check whether the project exists
			String sql = "SELECT * FROM projects WHERE project_id = ?";
			
			try (PreparedStatement statement = connection.prepareStatement(sql)) {
		
				statement.setInt(1, projectId);
				
				try (ResultSet results = statement.executeQuery()) {
					
					if (results.next()) {
					   projectFound = true;
					
					   // Display the selected project's information
					   System.out.println("\n***** Current Project Information *****");
					
					   System.out.println("Project ID: " + results.getInt("project_id"));
					   System.out.println("Project Name: " + results.getString("project_name"));
					   System.out.println("Building Type: " + results.getString("building_type"));
					   System.out.println("Physical Address: " + results.getString("physical_address"));
					   System.out.println("ERF Number: " + results.getString("erf_number"));
					   System.out.println("Total Fee: " + results.getBigDecimal("total_fee"));
					   System.out.println("Amount Paid: " + results.getBigDecimal("amount_paid"));
					   System.out.println("Deadline: " + results.getDate("deadline"));
					   System.out.println("Finalised: " + results.getBoolean("finalised"));
					   System.out.println("Completion Date: " + results.getDate("completion_date"));
					}
					else {
					   System.out.println("Project not found. Enter another ID");
					}
				}
			}
		}
	
		// Return the validated project ID to the calling method
		return projectId;
	}
}