# Mobile Recommendation System (Android + Spring Boot + Docker)

A mobile recommendation application where the user answers a quick 5-question quiz and, based on the answers plus the user’s current location, the system suggests places to visit right now.

The recommendation engine uses Item-Based Collaborative Filtering.

---

## Key Features
- **Android (Java)** client built with Android Studio
- **Spring Boot (Java)** backend built with IntelliJ IDEA
- **Backend + Database** run via **Docker** 
- **5-question quiz** captures user preferences
- **Location-aware** recommendations
- Tested with:
  - **Unit tests** for core components and the collaborative filtering logic
  - **Manual end-to-end testing** on a physical mobile device

---

## External APIs
- **Geoapify Places API** — place discovery (nearby places based on location & filters)
- **Ticketmaster Discovery API** — events discovery (nearby events based on location & time)


## Getting Started

### 1) Clone the repository
```bash
git clone https://github.com/chryss-m/Mobile-Recommendation-System-using-Collaborative-Filtering.git

```

### 2)Start-Stop the stack
```bash
docker compose up -d --build

docker compose ps       # check containers
docker compose logs -f  #view logs
    
docker compose down
```

---

## Run the Android App

### 1) Open the project
1. Open **Android Studio**
2. Select **Open**
3. Choose the folder:
   - `android/` (inside this repository)

### 2) Gradle sync
Wait for **Gradle Sync** to complete (Android Studio will prompt you if something is missing).

### 3) Configure API Base URL
If the backend runs on your PC (via Docker):

- **Android Emulator** → use:
  - `http://10.0.2.2:8080`

- **Physical device (same Wi-Fi as your PC)** → use:
  - `http://<YOUR_PC_LAN_IP>:8080`
  - Example: `http://192.168.1.10:8080`



### 4) Run
- Select an **emulator** or a **connected phone**
- Press **Run ▶** in Android Studio

### Common issues
- If requests fail on a physical phone, check:
  - PC firewall allows port `8080`
  - phone and PC are on the same network
- If using Android 9+ and HTTP (not HTTPS), ensure cleartext traffic is allowed (or use HTTPS).
