Salut!

Configurations steps:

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
