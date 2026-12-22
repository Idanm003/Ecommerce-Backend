# IM-Tech — Ecommerce Backend

REST API for **IM-Tech**, an electronics shopping website. Users browse and search items, keep a favorites list, and build an order that they pay for. The service handles authentication, stock and the full order lifecycle.

The React frontend is in [Ecommerce-Frontend](https://github.com/Idanm003/Ecommerce-Frontend).

## Tech Stack

- **Java 17**
- **Spring Boot 4.2** (Web MVC, JDBC, Security)
- **Spring Security + JWT** (`jjwt 0.9.1`), stateless authentication with an HttpOnly cookie
- **H2** database saved to a file (MySQL mode) with the H2 console
- **JdbcTemplate + RowMappers** for all data access (no ORM)
- **Spring Cache** with **Redis** for the item list (Redis only when running in Docker)
- **Docker & Docker Compose** (optional way to run the backend with Redis)
- **Gradle** (wrapper included)

## Getting Started

1. Create a `.env` file in this folder (next to `build.gradle`). It is git-ignored:

   ```
   JWT_SECRET=<a long random Base64 string>
   ```

   `jjwt 0.9.1` reads the secret as **Base64**. Characters outside the Base64 alphabet are silently skipped, so use a real Base64 value, for example the output of `openssl rand -base64 48`.

2. Run the app from this folder, because `.env` is read from the working directory:

   ```
   ./gradlew bootRun
   ```

   On Windows (PowerShell), use `.\gradlew.bat bootRun`.

The API starts on `http://localhost:8080`.
The H2 console is at `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/shopdb;MODE=MySQL`, user `sa`, empty password).

The database is saved in the `data` folder (git-ignored), so users, orders and favorites are kept between restarts. The sample data in `data.sql` loads only on the first start. To start over with a fresh database, stop the app and delete the `data` folder.

**Demo users** (from `data.sql`):

| Username | Password |
|----------|----------|
| `Idan`   | `1234`   |
| `Dana`   | `1234`   |

`Idan` (role `ADMIN`) starts with 2 favorites and one CLOSE order. `Dana` (role `USER`) starts with no data. Users who sign up get the `USER` role.

### Run with Docker (optional)

Requires Docker Desktop and the same `.env` file.

```
docker compose up --build
```

This starts two containers: the backend on port 8080 and Redis on port 6379. Compose turns on the `docker` Spring profile, which stores the item cache in Redis. The `data` folder is mounted into the container, so the database is shared with a normal `bootRun`.

Stop with Ctrl+C, or run `docker compose down`.

To see the cache: `docker compose exec redis redis-cli KEYS "*"` shows `items::SimpleKey []` after the item list has been loaded once.

## Project Logic

### Users
- A user signs up with username, password, first name, last name, email, phone, country and city.
- The email must have a real email format (for example `name@domain.com`). `EmailUtil` checks it with one regular expression, used by both sign-up and profile update, so a value like `email@` is rejected.
- Login details are stored in `users`. Personal details are stored in `profile`, linked by `user_id`.
- A user can delete their own account. `ON DELETE CASCADE` then removes everything linked to them: profile, favorites, orders and order items.

### Items and search
- Each item has a title, photo, price in USD and the number of items in stock (28 items are seeded).
- Search finds every item whose title contains the requested text, ignoring case. For example, `sun` finds *Audio Sunglasses*. An empty or missing `name` returns all items.
- Items with 0 in stock are still returned, so the frontend can show "0 items left in stock".
- The full item list is cached (see **Caching** below).

### Favorites
- Only logged-in users can see or change their favorites.
- Each item can appear in a user's favorites only once. The composite primary key `(user_id, item_id)` and a check in the service both enforce this.
- Favorites are saved in the database, so they are still there after logging out and back in.

### Orders: lifecycle

```
 no TEMP order ──(add first item)──▶ TEMP order ──(pay)──▶ CLOSE order (read only)
       ▲                               │
       └────(remove the last item)─────┘   (the TEMP order is deleted)
```

- **One TEMP order per user.** Adding the first item creates it automatically. Its shipping address is copied from the user's profile ("City, Country") and its date is the creation time.
- **Add / remove items.** Order lines have a quantity. Adding the same item again adds 1, and the quantity can never be more than the stock.
- **Empty order.** When the last item is removed, the TEMP order is deleted completely and the response body is empty.
- **Payment.** Stock goes down only when paying, in one transaction (`@Transactional`). Each line runs `UPDATE ... SET stock = stock - ? WHERE stock >= ?`. If any item doesn't have enough stock, the whole payment rolls back. Otherwise, the order becomes **CLOSE**, the item cache is cleared so the new stock shows, and the user can start a new TEMP order.
- **CLOSE orders can't be changed**, because every change goes through the user's TEMP order.
- **Order list.** The TEMP order always comes first, then the CLOSE orders from newest to oldest.
- Each order saves its id, user id, date, shipping address, total price and status (`OrderStatus` enum: `TEMP`, `CLOSE`).
- Order lines keep the item's price from when it was added, so a CLOSE order never changes.

### Security
- `POST /api/public/authenticate` creates a JWT, which is valid for 10 hours. The server saves it in a cookie named `jwt` (`Set-Cookie: jwt=...; HttpOnly; Path=/; Max-Age=36000`) and also returns it in the body as `{ jwt }`.
- The cookie is **HttpOnly**, so JavaScript in the browser can't read it and a script injected into the page (XSS) can't steal the token. The browser sends the cookie automatically with every request.
- `JwtRequestFilter` checks every request for a token. It first looks for an `Authorization: Bearer <jwt>` header (useful in Postman), and if there isn't one it reads the `jwt` cookie.
- `POST /api/public/logout` deletes the cookie by sending it again with `Max-Age=0`. JavaScript can't delete an HttpOnly cookie, so logout has to go through the server.
- Changing the username or password (`PUT /api/user/update`) creates a new token and replaces the cookie, because the token contains the username. Deleting the account also deletes the cookie.
- `CookieUtil` holds all the cookie code (add, delete and read the `jwt` cookie). The cookie's `Secure` flag is off because the project runs on `http://localhost`. It should be turned on when the site runs on HTTPS.
- `/api/public/**` is open to everyone. `/api/profile`, `/api/user/**`, `/api/favorite/**` and `/api/order/**` need a logged-in user.
- Controllers get the current user from `Principal`, so a user can only ever reach their own favorites and orders.
- Passwords are currently stored as plain text (`NoOpPasswordEncoder`).

## Caching

- `getAllItems()` in `ItemServiceImpl` is marked `@Cacheable("items")`. The first call reads the database and saves the list, and later calls return the saved list.
- `payOrder()` in `OrderServiceImpl` is marked `@CacheEvict(value = "items", allEntries = true)`. Paying is the only action that changes stock, so it clears the cache. If the payment fails, the cache is kept.
- Where the cache lives depends on the Spring profile:
   - default (`bootRun`): `spring.cache.type: simple`, an in-memory map inside the app. No Redis is needed.
   - `docker` profile (`application-docker.yaml`): `spring.cache.type: redis`, stored in the Redis container, with a 10-minute time-to-live as a safety net.
- `Item` implements `Serializable`, because Redis stores objects as bytes.
- Single items (`getItemById`) are not cached, so stock checks when adding to an order always read the database.

## API Endpoints

| Method | Path                              | Auth   | Description                                            |
|--------|-----------------------------------|--------|--------------------------------------------------------|
| POST   | `/api/public/authenticate`        | public | Log in with `{ username, password }`. Sets the `jwt` cookie and returns `{ jwt }` |
| POST   | `/api/public/logout`              | public | Log out (deletes the `jwt` cookie)                     |
| POST   | `/api/public/user/create`         | public | Sign up                                                |
| GET    | `/api/profile`                    | user   | Current user's profile                                 |
| PUT    | `/api/profile`                    | user   | Update my details (name, email, phone, country, city)  |
| PUT    | `/api/user/update`                | user   | Change my username and password. Replaces the cookie and returns a new `{ jwt }` |
| DELETE | `/api/user/delete`                | user   | Delete my account and all of my data (also deletes the cookie) |
| GET    | `/api/public/item/all`            | public | All items                                              |
| GET    | `/api/public/item/search?name=`   | public | Search items by name                                   |
| GET    | `/api/public/item/{itemId}`       | public | One item                                               |
| GET    | `/api/favorite/all`               | user   | My favorite items                                      |
| POST   | `/api/favorite/add/{itemId}`      | user   | Add an item to favorites                               |
| DELETE | `/api/favorite/remove/{itemId}`   | user   | Remove an item from favorites                          |
| GET    | `/api/order/all`                  | user   | My orders (TEMP first)                                 |
| GET    | `/api/order/temp`                 | user   | My TEMP order with its items (empty body if none)      |
| GET    | `/api/order/{orderId}`            | user   | One of my orders with its items                        |
| POST   | `/api/order/item/add/{itemId}`    | user   | Add 1 unit to my TEMP order (creates it if needed)     |
| DELETE | `/api/order/item/remove/{itemId}` | user   | Remove 1 unit (deletes the order if it ends up empty)  |
| DELETE | `/api/order/item/delete/{itemId}` | user   | Remove the whole item line (deletes the order if empty) |
| POST   | `/api/order/pay`                  | user   | Pay: stock goes down and the order becomes CLOSE       |

Sign-up body:

```json
{
  "username": "idan",
  "password": "Secret1!",
  "firstName": "Idan",
  "lastName": "M",
  "email": "idan@example.com",
  "phone": "050-1234567",
  "country": "Israel",
  "city": "Tel Aviv"
}
```

Order response:

```json
{
  "order": { "orderId": 2, "userId": 1, "orderDate": "2026-11-26T09:46:00",
             "shippingAddress": "Tel Aviv, Israel", "totalPrice": 207.0, "status": "TEMP" },
  "items": [ { "itemId": 11, "title": "HD Webcam", "photoUrl": "/items/webcam.svg",
               "price": 69.0, "quantity": 3, "stock": 3 } ],
  "itemsCount": 3
}
```

## Error Handling

All controllers follow the same pattern: they return their own types and don't catch exceptions. `GlobalExceptionHandler` (`@RestControllerAdvice`) turns every exception into a plain-text message:

- `NotFoundException` gives **404**. Examples: an item that doesn't exist, someone else's order, no open order.
- Any other exception gives **400**. Examples: username taken, item already in favorites, not enough stock.
- `LoginFailedException` gives **403** "Incorrect username or password" for a failed login.
- Calling a protected endpoint without a valid token (no cookie and no `Authorization` header, or an expired token) returns **403**.

## Database

Tables are created in `schema.sql` and seeded in `data.sql`. Table names are configured in `application.yaml` (`shop.tables`) and read through `TablesConfig` (`@ConfigurationProperties`).

| Table         | Columns                                                                                 |
|---------------|-----------------------------------------------------------------------------------------|
| `users`       | id, username (unique), password, active, roles, permissions                             |
| `profile`     | user_id (PK, FK → users), first_name, last_name, email, phone, country, city            |
| `items`       | item_id, title, photo_url, price, stock (≥ 0)                                           |
| `favorites`   | user_id, item_id (composite PK)                                                         |
| `orders`      | order_id, user_id, order_date, shipping_address, total_price, status (`TEMP` / `CLOSE`) |
| `order_items` | order_id, item_id (composite PK), quantity (> 0), price                                 |

All foreign keys to `users` and `orders` use `ON DELETE CASCADE`.

## Testing

Unit tests use **JUnit 5**, **Mockito** and **AssertJ**. Each service is tested on its own, with its repositories replaced by Mockito mocks, so no database is needed.

- `ItemServiceImplTest`: finding items, missing items (404) and search.
- `OrderServiceImplTest`: out-of-stock items, removing items, deleting an empty order, paying with and without enough stock, and blocking access to another user's order.
- `EcommerceApplicationTests`: checks that the whole app starts, using its own in-memory H2 database.

Run all tests with `./gradlew test` (on Windows, `.\gradlew.bat test`).
## Project Structure

```
src/main/java/Ecom/Ecommerce/
├── EcommerceApplication.java
├── config/          TablesConfig
├── controller/      auth, user, profile, item, favourite, order
├── service/         *Service interfaces + *ServiceImpl (business rules)
├── repository/      *Repo interfaces + *RepoImpl (JdbcTemplate) + *Mapper (RowMapper)
├── model/           user, profile, item, order (incl. OrderStatus enum)
├── security/        SecurityConfigure, CustomerUserDetailsService, filter/JwtRequestFilter, model/
├── utils/           JwtUtil, CookieUtil, EmailUtil
└── exceptions/      NotFoundException, LoginFailedException, GlobalExceptionHandler
src/main/resources/
├── application.yaml          default settings (simple cache)
├── application-docker.yaml   docker profile (Redis cache)
├── schema.sql
└── data.sql
Dockerfile                    multi-stage build: JDK builds the jar, JRE runs it
docker-compose.yml            backend + Redis
.dockerignore
```

The code follows a layered architecture: **Controller → Service → Repository → Mapper**. Services and repositories each have an interface and an implementation. Mappers implement Spring's `RowMapper`.
