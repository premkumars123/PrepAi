# PrepAI – AI-Powered Mock Interview Coach

## Prerequisites
- Java 17+
- Maven 3.8+
- Node.js 18+
- A [Groq API key](https://console.groq.com/keys)
- A Firebase project with Firestore enabled + service account key JSON

---

## Running the Backend

### 1. Set Environment Variables
```bash
export GROQ_API_KEY=your_groq_api_key_here
export GROQ_MODEL=groq/compound-mini
export FIREBASE_CREDENTIALS_PATH=/path/to/serviceAccountKey.json
```

### 2. Start the Spring Boot server
```bash
cd backend
mvn spring-boot:run
```
Backend runs on **http://localhost:8080**

### 3. Smoke test
```bash
curl http://localhost:8080/api/health
# Expected: {"status":"UP","message":"PrepAI is running"}
```

---

## Running the Frontend

```bash
cd frontend
npm install        # (only needed once)
npm run dev
```
Frontend runs on **http://localhost:5173**

---

## API Endpoints

| Method | URL | Purpose |
|--------|-----|---------|
| GET | `/api/health` | Health check |
| POST | `/api/interview/setup` | Create interview session |
| POST | `/api/interview/question` | Generate next question via Groq |
| POST | `/api/interview/evaluate` | Evaluate candidate answer via Groq |
| GET | `/api/interview/{id}/summary` | Get interview summary |

---

## Firebase Setup

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Create a project → Enable Firestore (Native mode)
3. Go to Project Settings → Service Accounts → Generate new private key
4. Save the JSON file and set `FIREBASE_CREDENTIALS_PATH` to its path
