# EventHub backend (Spring Boot 3, Java 17)

REST API + WebSocket (STOMP) for the React frontend. See `../START_HERE.md` for how to run it.

- REST base URL: `http://localhost:8080/api/v1`
- WebSocket: `ws://localhost:8080/ws`  (topics: `/topic/events`, `/user/queue/notifications`)
- Database: MySQL, or `-Dspring-boot.run.profiles=h2` for an in-memory database
