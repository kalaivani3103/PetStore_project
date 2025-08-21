

# **Pet Store API**

This project is a Spring Boot-based RESTful API designed to manage pets, customers, and their orders, including purchasing and returning pets. It offers full CRUD (Create, Read, Update, Delete) operations for both pets and customers, and supports robust order workflows with built-in business-level validations.

## **Technologies Used:**

* Java: 17+ (Programming Language)

* Spring Boot: (RESTful Web Service Framework)

* Maven: (Build and Dependency Management)

* Spring Data JPA: (ORM and Database Access)

* MySQL: (Relational Database)

* H2 Database: (In-memory Database for development/testing)

* Swagger-UI (OpenAPI): (API Documentation)

* Lombok: (Boilerplate Code Reduction)
 
* ModelMapper / MapStruct: (DTO leftrightarrow Entity Conversion)
 
* JUnit / Mockito: (Testing Frameworks)
 
* Log4j2: (Logging Library)

* Spring Security: (Authentication and Authorization)


DataBase Structure:
![img.png](img.png)

Project Structure:

The project adheres to a clean, layered architecture for better organization and separation of concerns:

src/main/java/com/petstore/api

├── controller             # REST Controllers: Handles incoming HTTP requests and routes them to appropriate services.

├── service                # Business Logic: Contains core business rules and orchestrates operations.

├── repository             # Spring Data JPA Repositories: Provides interfaces for database interactions.

├── dto                    # Data Transfer Objects: Objects used for transferring data between layers and clients.

├── entity                 # JPA Entities: Represents database tables.

├── exception              # Custom Exception Classes: Defines specific exceptions for validation and business rules.

├── config                 # Configuration Classes: Includes Swagger and ModelMapper configurations.

├── dao                    # Data Access Objects: (Optional, can be integrated with repositories)

├── filter                 # Security Filters: Implements JWT authentication filters.

└── util                   # Utility Classes: Helper methods and common functionalities.

Features:

Pet Management: Perform full CRUD operations (Add, View, Update, Delete) for pets.

Customer Management: Perform full CRUD operations (Add, View, Update, Delete) for customers.

Order Management:

* Customers can purchase multiple pets in a single order.
* Purchased pets are automatically removed from the general listing.
* Pets can be returned within 7 days of purchase; attempts to return after this period will result in an exception.
* Returned pets are automatically added back to the general listing.
* Customers can view a list of their purchased pets.

Input Validation & Exception Handling: Custom exceptions are implemented for robust validation and handling of business rules.

API Documentation: Integrated Swagger UI for interactive API documentation and testing.

Database Support: Supports both H2 (in-memory) for development and MySQL for production environments.

Entity-DTO Conversion: Seamless conversion between JPA entities and Data Transfer Objects (DTOs) using ModelMapper or MapStruct.

Security: Implemented JWT-based authentication and authorization using Spring Security.

Logging: Utilizes SLF4J and Log4j2 for comprehensive application logging.

Clean Architecture: Follows a layered architecture with a clear separation of concerns for maintainability and scalability.

API Endpoints:

All secure endpoints require a valid JWT token in the Authorization header (e.g., Bearer <JWT_TOKEN>).

Security Endpoints:

POST     /user_info/register         #Register a new customer

POST     /user_info/login      #Authenticate a customer & retrieve JWT token

Pet Endpoints:

GET     /pets        #Retrieve all available pets

POST    /pets        #Add a new pet

PUT     /pets/{id}   #Update pet details

DELETE  /pets/{id}   #Delete a pet

Customer Endpoints:

GET     /customers       #Retrieve all available customers

POST    /customers       #Add a new customer

PUT     /customers/{id}  #Update customer details

DELETE  /customers/{id}  #Delete a customer

Order Endpoints:

GET    /orders/orderPetList    #Retrieve purchased pets for a customer

POST   /orders/createOrder     #Create a new order with selected pets

PUT    /orders/returnOrder     #Return a pet within 7 days of purchase

Application Run Instruction:

Follow these instructions to set up and run the Pet Store API on your local machine.

spring.datasource.url=jdbc:mysql://localhost:3306/your_database_name?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC

spring.datasource.username=your_username

spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update # or create, none

spring.jpa.show-sql=true

Remember to replace your_database_name, your_username, and your_password with your actual MySQL credentials.

API Documentation (Swagger UI):

Once the application is running, you can access the interactive API documentation provided by Swagger UI at:

http://localhost:8080/swagger-ui.html

This interface allows you to explore all available endpoints, their request/response schemas, and even test them directly from your browser.

Security:

This API implements JWT-based authentication and authorization using Spring Security.

Registration: New customers can register via the /user_info/register endpoint.

Login: Upon successful login to /user_info/login, a JSON Web Token (JWT) is issued.

Authorized Access: This JWT token must be included in the Authorization header of subsequent requests to protected endpoints (e.g.,3 Bearer <JWT_TOKEN>). Spring Security filters will validate this token for access control.

Logging:

The application uses SLF4J as a logging facade with Log4j2 as the underlying implementation. Logs are configured to provide detailed insights into application flow, errors, and debugging information. You can configure logging levels and appenders in the log4j2.xml (or similar) configuration file.

Testing:

The project includes unit and integration tests using JUnit and Mockito to ensure the reliability and correctness of the API's functionalities.

