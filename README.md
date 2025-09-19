# 🚨 Nirbhaya - Women's Safety Android App

Nirbhaya is a women's safety application designed to provide **quick help in emergency situations**.  
It integrates **SOS alerts, live location tracking, emergency calling, and video recording** to ensure user safety.  

---

## ✨ Features

- 📍 **Live Location Tracking**  
  - Continuously updates the user’s location every 5 seconds to Firebase.  
  - Location is shared with guardians and can be tracked on a map in real-time.  

- 🆘 **SOS Button**  
  - Sends an emergency SMS with **live location link** to multiple saved contacts.  
  - Triggers live location updates to Firebase under `SOSLocations/<uid>`.  

- 📞 **Emergency Calling**  
  - One-tap call to registered emergency contacts or police helpline.  
  - Call logs (time, number, location) are stored in Firebase.  

- 🎥 **Video Recording**  
  - Starts audio/video recording in emergencies.  
  - Can directly share recorded video on **WhatsApp**.  

- 🗺️ **Nearby Police Stations**  
  - Opens Google Maps with the nearest police stations.  

- 📲 **Home Screen Widgets**  
  - SOS, Emergency Call, and Live Location features accessible directly from the home screen widget.  

---

## 🛠️ Tech Stack

- **Language**: Java  
- **Framework**: Android SDK  
- **Database**: Firebase Realtime Database  
- **APIs**: Google Maps API, Location Services  
- **Other**: Foreground Service for background location tracking  

---

## 📸 Screenshots

| Home Screen | Live Location | SOS Alert |
|-------------|---------------|-----------|
| ![Home](<img width="282" height="495" alt="Screenshot 2025-08-17 214820" src="https://github.com/user-attachments/assets/879c6206-dae5-4342-89e4-d4cf6ba86112" />
) | ![Location](<img width="373" height="656" alt="Track Live Location" src="https://github.com/user-attachments/assets/8cb3854a-6e96-484b-b1a8-8f0b29131e77" />
) | ![SOS](screenshots/sos.png) |

*(Add actual screenshots from your app under a `screenshots/` folder)*  

---

## 🚀 Setup Instructions

1. Clone the repository:
   ```bash
   git clone https://github.com/<your-username>/NirbhayaApp.git
   cd NirbhayaApp
