# Library Management System (Beginner-Friendly)

A console Java CRUD application built with:
- Java 17
- MySQL 8+
- JDBC
- Maven
- Entity + DAO + DAOImpl layers

## Features
- Category CRUD
- Book CRUD
- Member CRUD
- Issue books and track due dates
- Return books and update available inventory
- View issue history
- PreparedStatements for database input
- Transactional issue/return operations

## Project structure
```text
LibraryManagementSystem/
├── database/library_db.sql
├── src/main/java/com/library/
│   ├── Main.java
│   ├── entity/       # Plain Java model classes
│   ├── dao/          # Interfaces: method contracts
│   ├── daoimpl/      # JDBC and SQL implementations
│   └── util/         # Database connection
└── pom.xml
```

## Fedora setup

### 1. Install Java and Maven
```bash
sudo dnf install java-17-openjdk-devel maven
java -version
mvn -version
```

Install and configure MySQL Server for your Fedora version if it is not already installed.

### 2. Create schema
From the extracted project folder:
```bash
mysql -u root -p < database/library_db.sql
```

### 3. Create application database user
Open MySQL:
```bash
mysql -u root -p
```
Run:
```sql
CREATE USER 'library_user'@'localhost' IDENTIFIED BY 'change_me';
GRANT SELECT, INSERT, UPDATE, DELETE ON library_db.* TO 'library_user'@'localhost';
FLUSH PRIVILEGES;
```

### 4. Configure connection
Edit:
`src/main/java/com/library/util/DBConnection.java`

Set `USERNAME` and `PASSWORD` to your MySQL credentials. The supplied password is a placeholder for local learning only. Do not commit real credentials to source control.

### 5. Build and run
```bash
mvn clean compile
mvn exec:java
```

## First test sequence
1. Main menu -> Categories -> List categories (sample categories are inserted by SQL).
2. Books -> Add book. Choose an existing category ID such as 1.
3. Members -> Register member.
4. Issue/Return -> Issue book, enter book ID/member ID/loan days.
5. Issue/Return -> Show issue history. Note the Issue ID.
6. Issue/Return -> Return book using that Issue ID.
7. Books -> List books to verify available copy count changed.

## Understanding the layers
- Entity: fields and getters/setters for one data record.
- DAO interface: declares operations such as add, list, update, delete.
- DAOImpl: contains JDBC connection, SQL, PreparedStatement and ResultSet logic.
- Main: displays menu and calls DAO methods.
- DBConnection: central place to open MySQL connections.

## Notes
- Duplicate category names and member emails are rejected by database constraints.
- ISBN is unique when provided; leave it blank if you don't have one.
- Foreign keys prevent deleting categories/books/members still referenced by related rows.
- The project is a learning sample. For production, add a service layer, stronger validation, configuration via environment variables, logging and automated tests.
