# MERN to Java migration notes

- The Express/Node backend is removed. Socket.IO is replaced by Spring WebSocket (STOMP), see `config/WebSocketConfig.java` and `realtime/`.
- React uses `@stomp/stompjs` (`frontend/src/utils/socket.js`) instead of `socket.io-client`.
- Still not implemented: password reset e-mails, Stripe/PayPal, image upload (events take an image link instead).
- MongoDB data is not migrated automatically; Hibernate creates fresh MySQL tables.
