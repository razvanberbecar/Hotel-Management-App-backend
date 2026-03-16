Salut!

Configurations steps:

* Docker:
  * Install Docker Desktop: https://docs.docker.com/desktop/setup/install/windows-install/
  * Open Docker Desktop
  * Run `docker compose up -d`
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
