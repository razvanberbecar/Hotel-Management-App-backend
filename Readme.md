Salut!

Configurations steps:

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
