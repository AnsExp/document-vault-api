# Document Vault API

REST API to upload and retrieve documents using Spring Boot + MySQL.

## Project Scope

This is an intentionally clean and minimal portfolio application.

- Goal: store and retrieve documents.
- It does not include authentication or authorization.
- It does not include roles, advanced security, or extra modules.
- It is designed to demonstrate one concrete end-to-end functionality.

## Requirements

- Java 25 (defined in pom.xml as java.version=25)
- MySQL 8.x or compatible
- Maven Wrapper (included in the project: mvnw and mvnw.cmd)

## Configuration

The application uses these properties in src/main/resources/application.yml:
```yml
spring:
    application:
    name: api

    servlet:
    multipart:
        max-file-size: 50MB
        max-request-size: 200MB

    datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/document_vault?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: root
    password: admin

    jpa:
    hibernate:
        ddl-auto: update
    show-sql: true

app:
    documents:
    storage-path: C:/document_vault_storage
```

### Important Variables and Values

- spring.datasource.url: MySQL JDBC URL.
- spring.datasource.username: database username.
- spring.datasource.password: database password.
- spring.jpa.hibernate.ddl-auto=update: automatically creates/updates the documents table.
- app.documents.storage-path: folder where a physical copy of files is stored.

## Prepare MySQL

1. Start your MySQL server.
2. Create the database:

    CREATE DATABASE IF NOT EXISTS document_vault;

3. Update username and password in application.yml so they match your credentials.

## Run the Application

On Windows (PowerShell or CMD):

`
mvnw.cmd spring-boot:run
`

On Linux/macOS:

`
./mvnw spring-boot:run
`

The API will be available at:

- http://localhost:8080

## Available Endpoints

### 1) Upload one or multiple documents

- Method: POST
- URL: /documents
- Content-Type: multipart/form-data
- Expected field: documents (can be repeated for multiple files)

Example with cURL (Windows PowerShell):

```
curl -X POST "http://localhost:8080/documents" ^
    -F "documents=@C:/path/file1.pdf" ^
    -F "documents=@C:/path/file2.png"
```

Example with cURL (Linux/macOS):

```
    curl -X POST "http://localhost:8080/documents" \
      -F "documents=@/path/file1.pdf" \
      -F "documents=@/path/file2.png"
```

Expected response (JSON):

```json
[
    {
    "id": "cf0f2f8f-4a13-4f5c-8d4d-20f6f6613f3e",
    "filesize": 12345,
    "filepath": "C:\\document_vault_storage\\cf0f2f8f-4a13-4f5c-8d4d-20f6f6613f3e_file1.pdf",
    "filename": "file1.pdf",
    "url": "http://localhost:8080/documents/cf0f2f8f-4a13-4f5c-8d4d-20f6f6613f3e"
    }
]
```

If you do not send files:

- Status: 400 Bad Request
- Body:

```json
{
    "error": "Empty file list"
}
```

### 2) Retrieve/download document by ID

- Method: GET
- URL: /documents/{id}
- Response: file bytes
- Relevant headers:
  - Content-Type: stored file MIME type
  - Content-Disposition: inline; filename=...

Example:

```
curl -X GET "http://localhost:8080/documents/cf0f2f8f-4a13-4f5c-8d4d-20f6f6613f3e" --output downloaded_file
```

## Useful Notes

- The app stores the file content and also keeps a physical copy on disk (app.documents.storage-path).
- The filename is sanitized to avoid unwanted paths.
- Max size per file is 50MB, and max size per request is 200MB.
- The lack of security is deliberate to keep the focus on core functionality.