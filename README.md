# TrackEase — Courier Tracking System

A Java 17 + Spring Boot + MySQL courier tracking portfolio project.

## Requirements
- JDK 17+
- Maven 3.9+
- MySQL 8+

## Run locally
1. Create a MySQL database named `trackease` (or let MySQL create it if your user has permission).
2. Set environment variables if needed:
   - `DB_URL=jdbc:mysql://localhost:3306/trackease`
   - `DB_USERNAME=root`
   - `DB_PASSWORD=your_password`
3. Run: `mvn spring-boot:run`
4. Open: http://localhost:8080

## API endpoints
- `POST /api/shipments` — create shipment
- `GET /api/shipments/{trackingNumber}` — track shipment
- `POST /api/shipments/{trackingNumber}/location` — submit GPS coordinates
- `GET /api/shipments/{trackingNumber}/locations` — location history
- `PATCH /api/shipments/{trackingNumber}/status?status=IN_TRANSIT` — update status

### Create a test shipment
```bash
curl -X POST http://localhost:8080/api/shipments \
  -H "Content-Type: application/json" \
  -d '{"senderName":"Asha","receiverName":"Ravi","destination":"Bengaluru"}'
```
Copy the `trackingNumber` returned by the API.

### Submit a test location
```bash
curl -X POST http://localhost:8080/api/shipments/PASTE_TRACKING_NUMBER/location \
  -H "Content-Type: application/json" \
  -d '{"latitude":12.9716,"longitude":77.5946}'
```

## Current milestone
Day 1 foundation: shipment creation, tracking lookup, location history endpoint, and map UI with 5-second polling.

## Important before public launch
This is a learning MVP, not yet production-secure. Before public deployment, add authentication/authorization for admin and courier endpoints, HTTPS, rate limiting, audit logging, privacy/consent for location sharing, and a managed database with backups. Browser GPS requires HTTPS (localhost is allowed for development). A customer should never be able to submit a courier's location.
