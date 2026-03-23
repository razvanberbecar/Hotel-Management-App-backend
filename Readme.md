## 🛡️ Reguli de Acces (Access Control)

*   **Acces Public (`permitAll`)**: Orice vizitator poate accesa rutele care încep cu `/api/auth/**` (pentru a se înregistra sau a se loga) și paginile de documentație.
*   **Acces Restricționat (`ADMIN`)**: Rutele care încep cu `/api/admin/**` sunt vizibile **doar** utilizatorilor care au rolul de Administrator.
*   **Acces Autentificat**: Toate celelalte rute ale aplicației necesită ca utilizatorul să fie logat.

---

## 📍 API Endpoints

### User Registration
Creează un cont nou cu rolul implicit de `USER`. Acest endpoint este **public**.

```http
POST /api/auth/register
```
**Request Body (JSON):**
```json
{
  "username": "razvan",
  "password": "secretPassword2025",
  "phoneNumber": "0749293596"
}
```

### Login
Autentificarea se face prin **form-data**. Endpoint-ul este **public**.

```http
POST /api/auth/login
```
**Form Parameters (x-www-form-urlencoded):**
* `username`: admin (sau user-ul creat)
* `password`: admin

### Logout
Închide sesiunea curentă. Endpoint-ul este **public**.

```http
POST /api/auth/logout
```

### Admin Dashboard Check
Endpoint protejat, accesibil **doar** pentru `ADMIN`.

```http
GET /api/admin
```
**Response:**
```text
Welcome to the admin dashboard!
```

---

## 📖 Documentație API (Swagger)

Toate endpoint-urile pot fi testate interactiv aici (trebuie sa fii logat):
🔗 [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

---

* Docker:
    * Install Docker Desktop: https://docs.docker.com/desktop/setup/install/windows-install/
    * Open Docker Desktop
    * Run BackendApplication

## API Endpoints

### Get All Rooms
```http
GET /api/rooms
```

Optional filters:
```http
GET /api/rooms?petFriendly=true&minCapacity=2&maxPrice=500
```

### Get Room By Id
```http
GET /api/rooms/1
```

### Create New Room
```http
POST /api/rooms
```
```json
{
  "price": 300.00,
  "capacity": 2,
  "roomNumber": "101",
  "petFriendly": true
}
```

### Update Room
```http
PUT /api/rooms/1
```
```json
{
  "price": 450.00,
  "capacity": 3,
  "roomNumber": "102",
  "petFriendly": false
}
```

### Delete Room
```http
DELETE /api/rooms/1
```

---

* Docker:
    * Install Docker Desktop: https://docs.docker.com/desktop/setup/install/windows-install/
    * Open Docker Desktop
    * Run BackendApplication

## API Endpoints

### Health Check
```http
GET /api/users/ping
```
Response
```plain text
OK
```

### Get All Users
```http
GET /api/users/all
```

### Create new user
```http
POST /api/users/create
```
```json
{
  "username": "Tuti",
  "password": "HAMSTER",
  "role": "ADMIN",
  "phoneNumber": "293829384"
}
```

### Update user
```http
PUT /api/pets/update/1
```
```json
{
  "password": "Tod"
}
```

### Delete user
```http
DELETE /api/users/delete/1
```

---

## 📅 Bookings
> Toate endpoint-urile de bookings necesită autentificare.

### Get All Bookings
```http
GET /api/bookings
```
**Response:**
```json
[
  {
    "bookingId": 1,
    "checkInDate": "2025-01-10",
    "checkOutDate": "2025-01-15",
    "totalPrice": 500.00,
    "roomIds": [1],
    "rooms": [
      {
        "id": 1,
        "price": 100.00,
        "capacity": 2,
        "roomNumber": "101",
        "petFriendly": false
      }
    ],
    "user": {
      "userId": 1,
      "username": "razvan",
      "role": "USER",
      "phoneNumber": "0749293596"
    }
  }
]
```

### Create Booking
```http
POST /api/bookings
```
**Request Body (JSON):**
```json
{
  "checkInDate": "2025-01-10",
  "checkOutDate": "2025-01-15",
  "roomIds": [1],
  "user": {
    "userId": 1
  }
}
```
> `totalPrice` is calculated automatically by the server based on the rooms and dates.

### Update Booking
```http
PUT /api/bookings/{bookingId}
```
**Request Body (JSON):**
```json
{
  "checkInDate": "2025-02-10",
  "checkOutDate": "2025-02-15",
  "roomIds": [2],
  "user": {
    "userId": 1
  }
}
```

### Delete Booking
```http
DELETE /api/bookings/{bookingId}
```
**Response:** Returns the deleted booking object.