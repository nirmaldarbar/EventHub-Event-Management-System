# EventHub: how to run (Spring Boot backend + React frontend)

There is **no Node.js backend any more**. Everything (REST API, login, real-time WebSocket) runs in Spring Boot.
You need JDK 17+, Maven 3.9+ and Node 18+ (Node is only for the React app).

## 1. Backend (http://localhost:8080)

Without MySQL (quickest, data is lost when you stop the server):
```bash
cd backend-java
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

With MySQL 8 (data is kept): create nothing by hand, the database is created automatically.
```bash
cd backend-java
export DB_USERNAME=root DB_PASSWORD=your_password     # Windows: set DB_USERNAME=root
mvn spring-boot:run
```
`JWT_SECRET` has a development default. Set your own (32+ characters) before deploying.

Demo logins are created on first start:

| Role      | Email                  | Password       |
|-----------|------------------------|----------------|
| Admin     | admin@eventhub.com     | Admin@123      |
| Organizer | organizer@eventhub.com | Organizer@123  |
| Attendee  | user@eventhub.com      | User@123       |

## 2. Frontend (http://localhost:3000)
```bash
cd frontend
npm install
cp .env.example .env
npm start
```
`.env` points to `REACT_APP_API_URL=http://localhost:8080/api/v1` and `REACT_APP_WS_URL=ws://localhost:8080/ws`.
Restart `npm start` after changing `.env`.

## Real-time (replaces Socket.IO)
- WebSocket endpoint: `ws://localhost:8080/ws` (STOMP). The login token is sent in the CONNECT frame.
- `/topic/events`: when an event is created, updated or deleted, every open browser updates its lists.
- `/user/queue/notifications`: private notifications (booking created, payment confirmed, event published/approved).
- If the socket is down the app still works over normal REST calls.

## Good to know
- Publishing an event makes it live immediately. "Save as draft" hides it until an admin approves it.
- Free tickets are confirmed instantly. Paid tickets: press **Pay now** on My bookings (demo payment).
- Only organizers and admins can create/edit events; this is checked on the server.
