# Real-Time Notification System

A simple **Spring Boot** demo that broadcasts messages to multiple browser clients in real time using **WebSocket**, **STOMP**, and **SockJS**.

One browser tab acts as the **sender**. Other tabs (Client 1, Client 2) subscribe to a shared topic and receive every message instantly.

---

## Features

- Real-time push notifications over WebSocket
- STOMP messaging protocol with a simple in-memory broker
- SockJS fallback for environments where raw WebSockets are blocked
- Multi-client demo: one sender + multiple receivers
- Thymeleaf HTML pages served by Spring MVC

---

## Tech Stack

| Layer | Technology |
|--------|------------|
| Language | Java 21 |
| Framework | Spring Boot 4.1.0 |
| Web | Spring Web MVC |
| Real-time | Spring WebSocket + STOMP + SockJS |
| Templates | Thymeleaf |
| Build | Maven |
| Frontend libs | sockjs-client, stompjs (CDN) |

---

## Architecture

```
Browser (index)  ──send──►  /app/sendMessage
                                 │
                    NotificationController
                                 │
                                 ▼
                         /topic/notifications
                           │            │
                           ▼            ▼
                    Client 1         Client 2
                  (subscribe)      (subscribe)
```

| Destination | Direction | Purpose |
|-------------|-----------|---------|
| `/ws` | Client → Server | SockJS / WebSocket handshake endpoint |
| `/app/sendMessage` | Client → Server | Application destination for outgoing messages |
| `/topic/notifications` | Server → Clients | Broadcast topic all receivers subscribe to |

---

## Project Structure

```
notification-system/
├── src/main/java/com/practice/
│   ├── NotificationSystemApplication.java   # App entry point
│   ├── config/
│   │   └── WebSocketConfig.java              # STOMP broker + /ws endpoint
│   └── controller/
│       ├── NotificationController.java       # Message mapping & broadcast
│       └── PageController.java               # HTML page routes
├── src/main/resources/
│   ├── application.properties
│   └── templates/
│       ├── index.html                        # Sender UI
│       ├── client1.html                      # Receiver 1
│       └── client2.html                      # Receiver 2
├── pom.xml
└── README.md
```

---

## Prerequisites

- **JDK 21+**
- **Maven 3.9+** (or use the included Maven Wrapper: `mvnw` / `mvnw.cmd`)
- A modern browser (Chrome, Edge, Firefox, etc.)

---

## Getting Started

### 1. Clone the repository

```bash
git clone <your-repo-url>
cd notification-system
```

### 2. Run the application

**Windows**

```bash
.\mvnw.cmd spring-boot:run
```

**Linux / macOS**

```bash
./mvnw spring-boot:run
```

Or run `NotificationSystemApplication` from your IDE.

The server starts at: **http://localhost:8080**

### 3. Open the demo pages

Open these URLs in separate browser tabs (or windows):

| Role | URL |
|------|-----|
| **Sender** | http://localhost:8080/ |
| **Receiver — Client 1** | http://localhost:8080/client1 |
| **Receiver — Client 2** | http://localhost:8080/client2 |

### 4. Try it

1. Wait until each tab’s console shows a successful STOMP connection (`Connected: ...`).
2. On the **Sender** page, type a message and click **Send**.
3. The same message should appear on **Client 1** and **Client 2** immediately.

---

## API / Messaging Reference

### HTTP pages

| Method | Path | View |
|--------|------|------|
| `GET` | `/` | `index.html` (sender) |
| `GET` | `/client1` | `client1.html` |
| `GET` | `/client2` | `client2.html` |

### WebSocket / STOMP

| Item | Value |
|------|--------|
| SockJS endpoint | `http://localhost:8080/ws` |
| App destination prefix | `/app` |
| Send destination | `/app/sendMessage` |
| Subscribe topic | `/topic/notifications` |

**Server handler**

```java
@MessageMapping("/sendMessage")
@SendTo("/topic/notifications")
public String sendMessage(String message) {
    return message;
}
```

---

## How It Works

1. Each page opens a **SockJS** connection to `/ws`.
2. The **STOMP** client sends a `CONNECT` frame, then **subscribes** to `/topic/notifications`.
3. The sender publishes a message to `/app/sendMessage`.
4. Spring routes it to `NotificationController`, which returns the payload.
5. `@SendTo` broadcasts the result to every subscriber of `/topic/notifications`.

---

## Configuration Notes

### CORS / origins

`WebSocketConfig` uses:

```java
.setAllowedOriginPatterns("*")
```

This is convenient for local demos (including IDE previews). For production, replace `*` with explicit origins, for example:

```java
.setAllowedOriginPatterns("https://your-frontend.example.com")
```

### IntelliJ / IDE live preview

If you open HTML from IntelliJ’s built-in server (`http://localhost:63342/...`), a relative `/ws` path will hit port **63342** and return **404**.

This project always connects to:

```js
new SockJS('http://localhost:8080/ws')
```

Prefer opening pages from Spring Boot (`http://localhost:8080/...`) for the simplest setup.

---

## Build & Test

```bash
# Compile / package
./mvnw clean package

# Run tests
./mvnw test
```

Runnable JAR (after package):

```bash
java -jar target/notification-system-0.0.1-SNAPSHOT.jar
```

---

## Troubleshooting

| Problem | Likely cause | Fix |
|---------|----------------|-----|
| `404` on `/ws/info` | Page not talking to Spring Boot | Use `http://localhost:8080/ws` and ensure the app is running |
| `allowedOrigins cannot contain "*"` with credentials | Invalid CORS combo | Use `setAllowedOriginPatterns("*")` (already configured) |
| `WebSocket connection is not established` | STOMP not connected yet | Wait for `Connected` in the browser console, then send |
| Message sent but receivers show nothing | Wrong topic or missing `showNotification` | Confirm all clients subscribe to `/topic/notifications` |
| Port already in use | Another process on 8080 | Stop the other process or change `server.port` in `application.properties` |

---

## Possible Next Steps

- Add usernames / private user destinations (`/user/queue/...`)
- Persist messages (database)
- Add Spring Security + authenticated WebSocket sessions
- Deploy behind HTTPS and lock down CORS origins
- Replace the simple broker with an external broker (RabbitMQ / ActiveMQ)

---

## License

This project is provided for learning and practice purposes. Add a license file if you plan to distribute it publicly.
