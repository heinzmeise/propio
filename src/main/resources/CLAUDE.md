# AI TOOL GUIDANCE

This file provides guidance when working with code in this repository.

## Project Purpose

**Propio** is a property management application (Immobilienverwaltung) for managing real estate properties. The application is being developed incrementally, feature by feature.

## Technology Stack

This is a Vaadin application built with:
- Java 21
- Spring Boot 4.0
- Vaadin 25
- Spring Data JPA with H2 database
- Gradle build system

## Development Commands

### Running the Application
```bash
./gradlew bootRun                # Start in development mode
./gradlew clean bootRun          # Clean start (recommended if switching from production)
./gradlew vaadinClean bootRun    # Full clean including Vaadin frontend cache
```

The application will be available at http://localhost:8080

### Building for Production
```bash
./gradlew -Pvaadin.productionMode build    # Build production JAR
docker build -t my-application:latest .    # Build Docker image
```

### Testing
```bash
./gradlew test                                        # Run all tests
./gradlew test --tests TaskServiceTest                # Run a single test class
./gradlew test --tests TaskServiceTest.testMethod     # Run a single test method
```

## Architecture

This project follows a **feature-based package structure** rather than traditional layered architecture. Code is organized by functional units (features), not by technical layers.

### Package Structure

- **`de.propio.base`**: Reusable components and base classes for all features
  - `base.ui.MainLayout`: AppLayout with drawer navigation using SideNav, automatically populated from @Menu annotations
  - `base.ui.component.ViewToolbar`: Reusable toolbar component for views

- **`de.propio.examplefeature`**: Example feature demonstrating the structure
  - `Task.java`: JPA entity with validation
  - `TaskRepository.java`: Spring Data JPA repository
  - `TaskService.java`: Service layer with @Transactional methods
  - `ui.TaskListView.java`: Vaadin Flow view component (server-side UI)
  - `TaskServiceTest.java`: Integration test using @SpringBootTest

- **`Application.java`**: Main entry point, annotated with @SpringBootApplication and @Theme("default")

### Key Architecture Patterns

1. **Feature Packages**: Each feature is self-contained with its own UI, business logic, data access, and tests
2. **Navigation**: Views use `@Route` and `@Menu` annotations. MainLayout automatically builds navigation from menu entries
3. **Service Layer**: Use `@Transactional` for write operations and `@Transactional(readOnly = true)` for read operations
4. **Validation**: Domain validation in entity setters (see Task.setDescription)
5. **Dependency Injection**: Constructor injection throughout (no @Autowired on fields)

## Adding New Features

When creating a new feature:
1. Make sure the main branch is checked out
2. create a new Branch with the pattern "feature/" + Name of the feature
3. Create a new package under `de.propio` (e.g., `de.propio.myfeature`)
4. Include: Entity, Repository, Service, and UI view classes
5. Use the `examplefeature` package as a reference
6. Once your features are complete, **delete the `examplefeature` package entirely**

## Vaadin-Specific Notes

- **Server-side rendering**: UI components are Java classes extending Vaadin components
- **Grid lazy loading**: Use `VaadinSpringDataHelpers.toSpringPageRequest(query)` for pagination
- **Themes**: Located in `src/main/frontend/themes/default/`, based on Lumo theme
- **Routing**: `@Route("")` for root path, `@Route("path")` for specific paths
- **Menu**: `@Menu` annotation controls navigation items (order, icon, title)

## Database

- H2 in-memory database for development
- JPA entities use `@GeneratedValue(strategy = GenerationType.SEQUENCE)`
- Entity equality based on ID (see Task.equals/hashCode pattern)
