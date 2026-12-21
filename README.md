# URL Shortener and Link Analytics REST API

A Spring Boot backend that turns a long web address into a six-character code. Opening the short link redirects the visitor to the original URL. A separate endpoint reports the click count without increasing it.

**Stack** — Java 27, Spring Boot 4.2.1, Spring MVC, Spring Data JPA, Hibernate, MySQL and Maven. Tested manually with Postman and MySQL Workbench.

## API at a glance

| Method | Path | Successful response |
| --- | --- | --- |
| POST | `/shorten` | 200 with the saved URL record |
| GET | `/{shortCode}` | 302 with the destination in the `Location` header |
| GET | `/stats/{shortCode}` | 200 with the URL record and current click count |

## Run locally

1. Clone this repository and open `demo/pom.xml` as a Maven project in IntelliJ IDEA. Select JDK 27.
2. Start MySQL and create the database.

```sql
CREATE DATABASE IF NOT EXISTS url_shortener;
```

3. Check that `spring.datasource.url` in `src/main/resources/application.properties` points to your MySQL instance. The project uses `jdbc:mysql://localhost:3308/url_shortener`. If your MySQL server listens on port 3306, change 3308 to 3306 in that property.
4. In the IntelliJ run configuration for `DemoApplication`, set `DB_PASSWORD` to your local MySQL password. Set `DB_USERNAME` if your MySQL user differs from the default user, `root`. Keep credentials out of version control.
5. Run `DemoApplication`. Hibernate uses the entity mapping to create or update the `urls` table. The examples below assume port 8080.

## Try it in Postman

### 1. Create a short code

Send `POST http://localhost:8080/shorten`. Choose **Body → raw → Text** and paste the URL without quotes. The request uses `Content-Type: text/plain`.

```text
https://example.org/articles/java?topic=spring
```

Example response

```json
{
  "id": 1,
  "originalUrl": "https://example.org/articles/java?topic=spring",
  "shortCode": "abc123",
  "clickCount": 0
}
```

Use the returned `shortCode` in place of `abc123` below. The API returns the code, so the client builds the short link by appending it to the server address.

### 2. Follow the link

Open `http://localhost:8080/abc123` in a browser. To inspect the 302 response in Postman, turn off **Automatically follow redirects** and send a GET request to the same address.

### 3. Verify the count

Send `GET http://localhost:8080/stats/abc123`. After one redirect request, expect `clickCount` to be 1. Repeat the stats request and confirm that it stays at 1.

| Additional check | Expected status |
| --- | --- |
| POST `hello bro` as plain text to `/shorten` | 400 Bad Request |
| GET a short code missing from the database | 404 Not Found |
| GET statistics for a missing code | 404 Not Found |

## Implementation notes

- **Code generation.** The service uses `SecureRandom` to select six lowercase letters or digits. It checks the repository for collisions and retries if a code already exists. A unique database constraint prevents duplicate codes. Two concurrent creations can still race between the check and the insert.
- **Validation.** The service parses the input with Java's `URI` class and requires an HTTP or HTTPS scheme and a host. It does not check whether the destination is reachable.
- **Click tracking.** A transactional service method calls a JPQL update that increments the counter in the database. This avoids losing increments when two requests read the same initial value. The counter measures redirect requests, including repeat visits.

## Debugging a double increment

During testing, a single request moved the counter from 12 to 14. The service changed the managed entity with a setter and also ran a JPQL increment. Hibernate could flush the first change before executing the second. Removing the setter left one database increment per redirect request. Repeating the test confirmed the fix.

## Local demo scope

Links using `localhost` work on the machine running the application. The statistics endpoint exposes the destination and click count to anyone who can access it and knows the code. Use non-sensitive URLs for demos.
