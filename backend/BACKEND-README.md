# StoreForge Backend

Java 21, Spring Boot 3, Maven. H2 is used by default; MySQL is optional.

## Run

    mvn test              # run the API tests
    mvn spring-boot:run   # http://localhost:8080

No Maven installed? Open `pom.xml` as a project in IntelliJ IDEA (it bundles Maven),
then run `StoreForgeApplication`. Internet is needed the first time to download libraries.

MySQL: set `DB_USER` / `DB_PASSWORD`, then
`mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"`

## API

| Method | URL | Success | Errors |
|---|---|---|---|
| GET | /api/modules | 200, list of `{id, name, description, dependencies}` | |
| POST | /api/builds | 201 `{success, buildId, message}` | 400 |
| GET | /api/builds/{id} | 200 `{buildId, projectName, selectedModules, status, createdAt}` | 404 |
| POST | /api/builds/{id}/generate | 200 `{success, message}` | 404, 500 |
| GET | /api/builds/{id}/zip | 200 ZIP file | 404 |

Request for POST /api/builds:

    {"projectName": "MyStore", "selectedModules": ["PRODUCTS", "ACCOUNTS", "CART"]}

Errors look like `{"success": false, "message": "Invalid module: XYZ"}`.

`projectName` starts with a letter; letters, digits, `-`, `_`; max 50.

## Module dependencies

| Module | Requires |
|---|---|
| PRODUCTS | - |
| ACCOUNTS | - |
| CART | PRODUCTS, ACCOUNTS |
| ORDERS | CART, ACCOUNTS |
| CHECKOUT | CART, ACCOUNTS, ORDERS |
| ADMIN | PRODUCTS, ACCOUNTS, ORDERS |

## Database

Tables: `modules`, `module_dependencies`, `builds`, `build_modules`, `generation_jobs`, `artifacts`.
`DataInitializer` adds the module data at startup without creating duplicates.

If you ran an older version of this project, delete the `data/` folder first (H2 schema changed).

## Service methods

| Need | Method |
|---|---|
| All modules | `ModuleService.getAvailableModules()` |
| Validate selection | `DependencyService.validate(names)` |
| Auto-resolve | `DependencyService.resolve(names)` |
| Create / get build | `BuildService.create(request)`, `get(id)` |
| Generation jobs | `GenerationRecordService.startJob`, `finishJob`, `getJobs` |
| Artifacts | `GenerationRecordService.saveArtifact`, `getLatestArtifact` |

## Team ownership

| Files | Owner |
|---|---|
| controller, exception, WebConfig, BuildService, request/response DTOs | Vanshika |
| entity, repository, DataInitializer, DependencyService, ModuleService, GenerationRecordService | Ayush |
| ProjectGeneratorService, resources/storefront (simple version) | Rausan |

If a teammate already has one of these classes, keep only one copy.
