import { Client } from '@stomp/stompjs';
import { toast } from 'react-toastify';
import { store } from '../app/store';
import { addNotification } from '../features/notifications/notificationSlice';
import { eventReceived } from '../features/events/eventSlice';

// Spring Boot WebSocket (STOMP) endpoint. Replaces the old Node.js Socket.IO server.
const WS_URL = process.env.REACT_APP_WS_URL || 'ws://localhost:8080/ws';

class SocketService {
  constructor() {
    this.client = null;
  }

  connect() {
    if (this.client) return;
    const token = localStorage.getItem('token');
    if (!token) return;

    this.client = new Client({
      brokerURL: WS_URL,
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        // Private notifications for this user
        this.client.subscribe('/user/queue/notifications', (frame) => {
          try {
            const notification = JSON.parse(frame.body);
            store.dispatch(addNotification(notification));
            if (notification.title) toast.info(notification.title);
          } catch (err) {
            console.error('Bad notification message:', err);
          }
        });

        // Live event create / update / delete for everyone
        this.client.subscribe('/topic/events', (frame) => {
          try {
            store.dispatch(eventReceived(JSON.parse(frame.body)));
          } catch (err) {
            console.error('Bad event message:', err);
          }
        });
      },
      onStompError: (frame) => {
        console.warn('WebSocket error:', frame.headers?.message);
      },
      onWebSocketError: () => {
        // Real-time is optional: the app keeps working over REST if the socket is down.
      },
    });

    this.client.activate();
  }

  disconnect() {
    if (this.client) {
      this.client.deactivate();
      this.client = null;
    }
  }
}

const socketService = new SocketService();

export default socketService;
