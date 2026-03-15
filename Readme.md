
# 🔐 Security & Authentication Module

Acest modul gestionează infrastructura de securitate, identitate și autorizare a platformei. Implementează un sistem de **Simple Authentication** bazat pe sesiuni și protecție prin hashing BCrypt.

## 🐳 Configurare și rulare cu Docker

### 1️⃣ Build & Start
```bash
docker-compose up -d
```

### 2️⃣ Verifică containerele
```bash
docker ps
```
**Ar trebui să vezi:**
* `ntthotel-database` (PostgreSQL)
* `backend` (Spring Boot App)

---

## 🛠️ Modificări tehnice (Core Updates)

Pentru a suporta sistemul de securitate, am actualizat următoarele componente partajate:

* **User Entity:** Am schimbat tipul ID-ului în `Long` și am mărit limita parolei la `100` caractere pentru hash-ul BCrypt.
* **Role System:** Am implementat enum-ul `Role` (USER, ADMIN).
* **Data Initializer:** La pornire, aplicația creează automat un cont de Admin dacă nu există unul deja.
    * **User:** `admin`
    * **Password:** `admin`

---

## 📍 API Endpoints

### User Registration
Creează un cont nou cu rolul implicit de `USER`.

```http
POST /api/auth/register
```
**Request Body:**
```json
{
  "username": "razvan",
  "password": "secretPassword2025",
  "phoneNumber": "0749293596"
}
```

### Login
Autentificarea se face prin **form-data** (Session-based). Postman va salva automat un `JSESSIONID`.

```http
POST /api/auth/login
```
**Form Parameters (x-www-form-urlencoded):**
* `username`: admin
* `password`: admin

### Logout
Închide sesiunea curentă și șterge cookie-ul de autentificare.

```http
POST /api/auth/logout
```

### Admin Dashboard Check
Endpoint protejat, accesibil **doar** utilizatorilor cu rol de `ADMIN`.

```http
GET /api/admin
```
**Response:**
```text
Welcome to the admin dashboard!
```

---

## ⚠️ Troubleshooting Database

Dacă baza de date din Docker dă erori de tipul `FATAL: pg_notify`, rulează următoarele comenzi pentru a reseta volumele:

```bash
docker-compose down -v
```
*Notă: Șterge manual folderul `pgdata` din rădăcina proiectului înainte de a reporni cu `docker-compose up -d`.*

---

## 📖 Documentație API (Swagger)

Poți vizualiza și testa toate aceste endpoint-uri direct în browser:
🔗 [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)