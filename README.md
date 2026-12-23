# SafeKitchen

Government hotel and kitchen hygiene record system (Spring Boot 3, Thymeleaf, MySQL, Spring Security + JWT).

## Kya chahiye
- JDK 17 ya 21
- Maven 3.9+
- MySQL 8 (service chal rahi ho)

## Run karne ke steps (koi SQL query nahi chalani)

1. `src/main/resources/application.properties` mein apna MySQL username aur password check karein.
2. Project folder mein ye chalayein:
   ```
   mvn spring-boot:run
   ```
3. Browser mein `http://localhost:8080` kholein.

App khud:
- `safekitchen_db` database banata hai (agar nahi hai)
- tables aur naye columns banata/jodta hai (data delete nahi hota)
- sample data bharta hai, sirf wahi jo missing hai (dobara chalne par duplicate nahi banta)

## Login accounts (sample)

| Role | Email | Password |
|---|---|---|
| Officer | officer@safekitchen.gov.in | Officer@123 |
| Manager | manager@sagar.com | Manager@123 |
| Staff | staff@sagar.com | Staff@123 |
| Staff | pooja@sagar.com | Staff@123 |

## Roles aur kaam

- **Public (login nahi):** home par approved hotels, star rating, reviews aur review form.
- **Officer:** pending hotels approve / not approve karta hai, hotel profile dekhta hai (daily tracking, reviews, staff, stock), inspection karke status GOOD / WARNING / CLOSED set karta hai, hotel delete karta hai.
- **Manager:** dashboard (counts, 7 din ki tracking), stock par task aur staff assign karta hai, staff duty set karta hai, hotel profile (photo, description) update karta hai.
- **Staff:** aaj ke tasks dekh kar "Mark done" karta hai, stock add/edit/delete karta hai, cleaning entry karta hai.

## Sign up

- **Manager:** naya hotel register karta hai (hotel name, owner, address, license). Hotel officer approve karne tak PENDING rehta hai, aur tab tak manager login nahi kar sakta.
- **Staff:** approved hotel ka license number daal kar join karta hai.

## Hotel delete

Officer delete karne par hotel ke saath uske staff/manager accounts, stock, cleaning logs aur reviews bhi delete ho jaate hain. Ye wapas nahi aata.

## Folders

```
src/main/java/com/safekitchen/
  config/        SecurityConfig, WebConfig, DataSeeder
  controller/    Public, Auth, Officer, Manager, Staff, Dashboard, REST, error handler
  dto/           forms with validation
  model/         entities and enums
  repository/    Spring Data JPA repositories
  security/      JWT util, JWT filter, user details
  service/       business rules
src/main/resources/
  templates/     Thymeleaf pages
  static/        CSS, images, favicon
uploads/         hotel photos (app khud banata hai)
sql/database.sql reference only (zaroori nahi, run mat karein jab tak poora reset na karna ho)
```

## REST API (Postman)

1. `POST http://localhost:8080/api/auth/login` with JSON `{"email": "...", "password": "..."}` -> `token` milega.
2. Har stock request mein header: `Authorization: Bearer <token>`.
3. `GET /api/stocks`, `GET /api/stocks/{id}`, `POST /api/stocks`, `PUT /api/stocks/{id}`, `DELETE /api/stocks/{id}` (write sirf STAFF).

## Viva ke liye short points
- Login: BCrypt se password check, JWT cookie (HttpOnly) mein token, role ke hisaab se redirect.
- Har request par JwtAuthFilter token check karta hai, SecurityConfig URL par role lagata hai.
- Three layers: Controller -> Service -> Repository -> MySQL.
- Business rules service layer mein hain: expired item add nahi, CLOSED hotel mein record nahi, ek area ki ek cleaning entry per din.
