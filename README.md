# CitizenConnect 🏙️# Smart Citizen Connect



[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)A modern Android application built with Kotlin and Jetpack Compose for citizen engagement and reporting.

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)

[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)](https://kotlinlang.org)## Project Structure

[![Firebase](https://img.shields.io/badge/Backend-Firebase-orange.svg)](https://firebase.google.com)

[![Min SDK](https://img.shields.io/badge/Min%20SDK-28-blue.svg)](https://developer.android.com/studio/releases/platforms)```

app/src/main/java/com/example/smartcitizenconnect/

**CitizenConnect** is a production-ready Android application that streamlines civic issue reporting and resolution. Citizens can submit photo-backed complaints with automatic GPS location, track status in real time, and communicate with officers. Administrators get a tabbed analytics dashboard for assignments and insights, while officers receive assigned work and update statuses. The app uses Firebase for backend, Google Play services for location, and integrates **Gemini AI** for an in-app FAQ chatbot.├── ui/

│   ├── auth/           # Authentication screens (Login, Register, Forgot Password)

---│   ├── report/         # Report submission and management screens

│   ├── dashboard/      # Main dashboard and overview screens

## ✨ Key Features│   ├── profile/        # User profile and settings screens

│   └── common/         # Shared UI components and composables

### 👥 Citizen Portal├── data/

- 📝 **Easy Complaint Submission** — Add title, description, category, and priority│   ├── repository/     # Repository pattern implementations

- 📸 **Photo Evidence** — Capture or upload images with automatic compression│   ├── local/          # Local data sources (Room database, SharedPreferences)

- 📍 **Auto GPS Location** — Automatic location detection with reverse geocoding│   ├── remote/         # Remote data sources (Firebase, API calls)

- ⚡ **Real-Time Tracking** — Track complaint status with live updates│   └── model/          # Data models and DTOs

- 💬 **Communication** — Chat with assigned officers via comments├── network/

- 🤖 **AI Chatbot** — Get instant answers with Gemini 2.5 Flash│   ├── api/            # API interfaces and endpoints

- 📱 **My Complaints** — View all your submitted complaints in one place│   ├── interceptor/    # Network interceptors for logging/auth

│   └── client/         # Retrofit client configuration

### 👮 Officer Portal├── utils/              # Utility classes and extensions

- 📊 **Dashboard** — View pending, in-progress, and resolved complaints└── admin/              # Admin-specific functionality

- 📋 **Assignment Management** — See all complaints assigned to you```

- 🔄 **Status Updates** — Update complaint status (Pending → In Progress → Resolved)

- 💬 **Official Comments** — Communicate with citizens## Dependencies Included

- 📍 **Location View** — See complaint locations on map

- 📈 **Performance Metrics** — Track your resolution statistics- **Firebase**: Authentication, Firestore, Storage, Cloud Messaging

- **Google Play Services**: Location services, Maps

### 🛡️ Admin Portal- **Network**: Retrofit, Gson, OkHttp

- 📊 **Advanced Dashboard** — Real-time statistics with tabbed navigation- **Coroutines**: For asynchronous programming

- 👤 **Officer Assignment** — Assign complaints to appropriate officers- **Jetpack Compose**: Modern UI toolkit

- 🔍 **Advanced Filtering** — Filter by status, category, ward, and search

- 📈 **Live Analytics** — Total, pending, assigned, in-progress, resolved counts## Setup Instructions

- 🔄 **Refresh Functionality** — Manual refresh for latest updates

- ⚙️ **Priority Management** — Set complaint priority levels### 1. Firebase Setup

- 👥 **Officer Management** — Add and manage officers

- 📑 **Tabbed Interface** — Organized view (All | Assigned | Resolved)1. **Create Firebase Project**:

   - Go to [Firebase Console](https://console.firebase.google.com/)

### 🎨 UI/UX Excellence   - Click "Create a project"

- 🌓 **Full Dark Mode** — Complete adaptive theming across all 15+ screens   - Enter project name: "Smart Citizen Connect"

- 🎨 **Material Design 3** — Modern, beautiful, and consistent UI   - Enable Google Analytics (recommended)

- ⚡ **Smooth Animations** — Polished transitions and interactions

- 📱 **Responsive Layouts** — Optimized for all screen sizes2. **Add Android App**:

- ♿ **Accessibility** — High contrast, readable fonts, screen reader support   - Click "Add app" → Android

   - Package name: `com.example.smartcitizenconnect`

---   - App nickname: "Smart Citizen Connect"

   - Download the `google-services.json` file

## 🛠️ Technology Stack

3. **Add google-services.json**:

### Frontend   - Place the downloaded `google-services.json` file in the `app/` directory

| Component | Technology | Version |   - Make sure it's at the same level as `build.gradle.kts`

|-----------|------------|---------|

| **Language** | Kotlin | Latest |4. **Enable Firebase Services**:

| **UI Framework** | Material Design 3 | 1.11.0 |   - **Authentication**: Go to Authentication → Sign-in method → Enable Email/Password

| **Architecture** | MVVM | - |   - **Firestore**: Go to Firestore Database → Create database → Start in test mode

| **View Binding** | AndroidX View Binding | - |   - **Storage**: Go to Storage → Get started → Start in test mode

| **Min SDK** | Android 9.0 (API 28) | 28 |   - **Cloud Messaging**: Go to Cloud Messaging → No additional setup needed

| **Target SDK** | Android 14+ (API 36) | 36 |

### 2. Cloudinary Setup

### Backend & Services

| Service | Technology | Purpose |1. **Cloudinary Configuration** (Already configured):

|---------|------------|---------|   - **Cloud Name**: `dua0gcg4z`

| **Database** | Firebase Firestore | NoSQL, real-time database |   - **Upload Preset**: `Citizen_Connect`

| **Authentication** | Firebase Auth | User management |   - **Asset Folder**: `Citizen_Connect_Images`

| **Storage** | Firebase Storage | Image/file storage |   - **Base URL**: `https://api.cloudinary.com/v1_1/dua0gcg4z/`

| **Location** | Google Play Services | GPS & geocoding |

| **AI Chatbot** | Google Gemini 2.5 Flash | Natural language FAQ |2. **Cloudinary Services Available**:

| **Image Loading** | Glide | Efficient image caching |   - Image upload with automatic optimization

   - Multiple image size generation (thumbnail, medium, large)

### Key Dependencies   - Automatic image transformation and compression

```gradle   - Organized storage in `Citizen_Connect_Images` folder

// Firebase Suite

firebase-auth-ktx3. **Usage Example**:

firebase-firestore-ktx   ```kotlin

firebase-storage-ktx   val imageRepository = ImageRepository(CloudinaryService())

firebase-analytics-ktx   val result = imageRepository.uploadImage(imageFile.toImageUpload())

   ```

// Google Play Services

play-services-location:21.1.0### 3. Google Play Services Setup

play-services-maps:18.2.0

1. **Enable APIs**:

// Networking   - Go to [Google Cloud Console](https://console.cloud.google.com/)

retrofit:2.9.0   - Select your project

gson:2.10.1   - Enable the following APIs:

okhttp-logging-interceptor     - Maps SDK for Android

     - Places API

// Image Processing     - Geocoding API

glide:4.16.0

2. **Generate API Key**:

// Material Design   - Go to Credentials → Create Credentials → API Key

material:1.11.0   - Restrict the key to your app's package name

   - Add the key to your app configuration

// AndroidX

lifecycle-viewmodel-ktx### 4. Build Configuration

lifecycle-livedata-ktx

recyclerviewThe project is already configured with all necessary dependencies in:

constraintlayout- `gradle/libs.versions.toml` - Version catalog

```- `build.gradle.kts` - Project-level build file

- `app/build.gradle.kts` - App-level build file

---

## Gradle Sync Commands

## 🚀 Getting Started

After setting up the configuration files, run these commands:

### Prerequisites

- **Android Studio** (Hedgehog or later)```bash

- **JDK 11** or higher# Sync project with Gradle files

- **Android device/emulator** (API 28+)./gradlew --refresh-dependencies

- **Firebase account** (free tier works)

- **Git** for version control# Clean and build the project

./gradlew clean build

### Installation

# Run the app (if you have a device/emulator connected)

#### 1. Clone the Repository./gradlew installDebug

```bash```

git clone https://github.com/yourusername/CitizenConnect.git

cd CitizenConnectOr in Android Studio:

```1. Click "Sync Now" when prompted

2. Or go to File → Sync Project with Gradle Files

#### 2. Open in Android Studio

- Launch Android Studio## Authentication Implementation

- Select **"Open an Existing Project"**

- Navigate to the cloned `CitizenConnect` folder### ✅ **Authentication Features Implemented:**

- Wait for Gradle sync to complete

1. **Firebase Authentication** with email/password

#### 3. Firebase Setup2. **Profile Image Upload** to Cloudinary

3. **User Registration** with Firestore integration

##### a. Create Firebase Project4. **Login/Logout** functionality

1. Go to [Firebase Console](https://console.firebase.google.com/)5. **Runtime Permissions** for image selection

2. Click **"Add project"**6. **Modern Image Picker** with gallery access

3. Enter project name: **"CitizenConnect"**

4. Follow setup wizard### 🔧 **Authentication Flow:**



##### b. Add Android App1. **Registration**:

1. In Firebase Console, click **"Add app"** → **Android**   - User enters name, email, password

2. Enter package name: `com.example.smartcitizenconnect`   - Selects profile image from gallery

3. Enter app nickname: **"CitizenConnect"**   - Image uploaded to Cloudinary

4. Download `google-services.json`   - Firebase user created

   - User data stored in Firestore

##### c. Add Configuration File

```bash2. **Login**:

# Place google-services.json in the app directory   - User enters email and password

CitizenConnect/   - Firebase authentication

└── app/   - Navigation to MainActivity

    └── google-services.json  # <-- Place here

```3. **Profile Management**:

   - Profile image stored in Cloudinary

##### d. Enable Firebase Services   - User data in Firestore collection `users/{uid}`

1. **Authentication**:   - Automatic image optimization and multiple sizes

   - Go to **Authentication** → **Sign-in method**

   - Enable **Email/Password**## Firestore Database Rules



2. **Firestore Database**:### ✅ **Security Rules Implemented:**

   - Go to **Firestore Database** → **Create database**

   - Start in **test mode** (update rules later)1. **User Collection Rules**:

   - Choose a location   - Users can read/update their own data

   - Admins can read all user data and update roles

3. **Firebase Storage**:   - Data validation for required fields

   - Go to **Storage** → **Get started**

   - Start in **test mode**2. **Reports Collection Rules**:

   - Citizens can create reports

4. **Deploy Security Rules** (Optional but recommended):   - Users can update their own reports (pending only)

   ```bash   - Moderators can update any report

   # Install Firebase CLI   - Admins can delete reports

   npm install -g firebase-tools

   3. **Comments Collection Rules**:

   # Login   - Users can create/update/delete their own comments

   firebase login   - Moderators can delete any comment

   

   # Deploy rules4. **Notifications Collection Rules**:

   firebase deploy --only firestore:rules   - Users can read their own notifications

   firebase deploy --only firestore:indexes   - System can create notifications

   ```

5. **Admin Collections Rules**:

#### 4. (Optional) Add API Keys   - Categories and locations: Admin-only management

   - Admin logs: Admin-only access

##### Google Maps API Key   - User reports: Moderation capabilities

1. Get API key from [Google Cloud Console](https://console.cloud.google.com/)

2. Add to `AndroidManifest.xml`:### 🔒 **Security Features:**

   ```xml

   <meta-data- **Role-based access control** (Citizen, Moderator, Admin)

       android:name="com.google.android.geo.API_KEY"- **Data validation** for all collections

       android:value="YOUR_MAPS_API_KEY" />- **User ownership verification**

   ```- **Content moderation capabilities**

- **Privacy protection** for sensitive data

##### Gemini AI Key- **Audit trail** for admin actions

- Pre-configured in `GeminiFAQHelper.kt`

- Replace with your own key if needed:### 📋 **Deployment Instructions:**

  ```kotlin

  private val apiKey = "YOUR_GEMINI_API_KEY"1. Copy `firestore.rules` content to Firebase Console

  ```2. Go to Firestore Database → Rules

3. Paste rules and click "Publish"

#### 5. Build and Run4. Deploy indexes using `firestore.indexes.json`

```bash

# Sync Gradle files### 📱 **Usage Examples:**

./gradlew build

```kotlin

# Install on connected device/emulator// Upload image to Cloudinary

./gradlew installDebugval imageUrl = AuthUtils.uploadImageToCloudinary(imageUri)



# Or use Android Studio Run button (Shift+F10)// Create Firebase user

```val user = AuthUtils.createFirebaseUser(email, password, name, imageUrl)



---// Sign in user

val user = AuthUtils.signInUser(email, password)

## 📁 Project Structure

// Get current user

```val currentUser = AuthUtils.getCurrentUser(uid)

CitizenConnect/```

├── app/

│   ├── src/## Next Steps

│   │   ├── main/

│   │   │   ├── java/com/example/1. Add your `google-services.json` file to the `app/` directory

│   │   │   │   ├── ui/2. Configure your API keys in the appropriate configuration files

│   │   │   │   │   ├── auth/          # Login, Register3. Sync the project with Gradle

│   │   │   │   │   ├── report/        # Complaint submission4. Test the authentication flow

│   │   │   │   │   ├── complaints/    # My complaints, details5. Start developing your app features

│   │   │   │   │   └── chatbot/       # AI FAQ chatbot

│   │   │   │   ├── admin/             # Admin dashboard, management## Troubleshooting

│   │   │   │   ├── officer/           # Officer portal

│   │   │   │   ├── data/- **Build errors**: Make sure all configuration files are in the correct locations

│   │   │   │   │   └── model/         # Data classes (Complaint, User, etc.)- **Firebase connection issues**: Verify your `google-services.json` is properly placed

│   │   │   │   └── utils/             # Helpers, location, validation- **API key issues**: Check that your API keys are correctly configured and restricted

│   │   │   └── res/

│   │   │       ├── layout/            # XML layouts (25+ files)## Development Guidelines

│   │   │       ├── values/            # Colors, strings, themes (light)

│   │   │       ├── values-night/      # Dark mode colors- Follow Kotlin coding conventions

│   │   │       └── drawable/          # Icons and graphics- Use Jetpack Compose for UI

│   │   └── androidTest/               # Instrumented tests- Implement MVVM architecture pattern

│   ├── build.gradle.kts               # App-level Gradle config- Use Repository pattern for data access

│   └── google-services.json           # Firebase config (add manually)- Follow Android best practices for security and performance

├── gradle/
│   └── libs.versions.toml             # Version catalog
├── firestore.rules                     # Firestore security rules
├── firestore.indexes.json              # Database indexes
├── build.gradle.kts                    # Project-level Gradle
├── PRESENTATION_SUMMARY.md             # Detailed project documentation
└── README.md                           # This file
```

---

## 🗄️ Database Schema

### Firestore Collections

#### 1. **users**
```javascript
{
  userId: string,
  name: string,
  email: string,
  phone: string,
  address: string,
  role: "citizen" | "officer" | "admin",
  createdAt: timestamp,
  profileImageUrl: string
}
```

#### 2. **complaints**
```javascript
{
  complaintId: string,
  userId: string,
  userName: string,
  title: string,
  description: string,
  category: string,
  priority: "low" | "medium" | "high" | "critical",
  status: "pending" | "assigned" | "in_progress" | "resolved" | "rejected",
  location: {
    latitude: double,
    longitude: double
  },
  address: string,
  imageUrl: string,
  assignedTo: string,              // officerId
  assignedOfficerName: string,
  createdAt: timestamp,
  updatedAt: timestamp,
  resolvedAt: timestamp
}
```

#### 3. **officers**
```javascript
{
  officerId: string,
  name: string,
  email: string,
  phone: string,
  department: string,
  wardId: string,
  wardName: string,
  assignedComplaints: number,
  resolvedComplaints: number,
  isActive: boolean
}
```

#### 4. **wards**
```javascript
{
  wardId: string,
  name: string,
  area: string,
  officerCount: number,
  complaintCount: number
}
```

#### 5. **comments** (subcollection of complaints)
```javascript
complaints/{complaintId}/comments/{commentId}
{
  commentId: string,
  complaintId: string,
  userId: string,
  userName: string,
  text: string,
  isOfficial: boolean,
  timestamp: timestamp
}
```

---

## 🔐 Security & Privacy

### Authentication
- **Firebase Authentication** with email/password
- Secure token management
- Session persistence
- Password reset functionality

### Data Protection
- **Firestore Security Rules** implemented
- Role-based access control (RBAC)
- User-specific data access
- Input validation and sanitization

### Privacy Features
- User consent for location access
- Secure image URLs
- GDPR-compliant data handling
- No tracking without permission

---

## 🎯 Key Workflows

### Citizen Journey
```
1. Register/Login → 2. Submit Complaint → 3. Upload Photo → 
4. Auto GPS Location → 5. Track Status → 6. Communicate with Officer → 
7. Receive Updates → 8. Mark Resolved
```

### Admin Workflow
```
1. View Dashboard → 2. Check New Complaints → 3. Review Details → 
4. Assign to Officer → 5. Set Priority → 6. Monitor Progress → 
7. Verify Resolution
```

### Officer Workflow
```
1. Login → 2. View Assigned Complaints → 3. Update to In Progress → 
4. Visit Location → 5. Work on Issue → 6. Add Comments → 
7. Mark as Resolved
```

---

## 🧪 Testing

### Run Unit Tests
```bash
./gradlew test
```

### Run Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

### Manual Testing Checklist
- [ ] User registration and login
- [ ] Complaint submission with photo
- [ ] Location detection
- [ ] Real-time updates
- [ ] Comment system
- [ ] Status updates
- [ ] Dark mode switching
- [ ] AI chatbot responses

---

## 📸 Screenshots

### Light Mode
| Home Screen | Submit Complaint | Admin Dashboard |
|-------------|------------------|-----------------|
| *Citizen dashboard with quick actions* | *Photo capture & GPS location* | *Live statistics & filtering* |

### Dark Mode
| Chatbot | My Complaints | Officer Dashboard |
|---------|---------------|-------------------|
| *AI FAQ assistant* | *Track complaint status* | *Assigned work & stats* |

> **Note**: Add actual screenshots to a `screenshots/` folder and update image paths.

---

## 🚀 Deployment

### Build Release APK
```bash
# Generate signed APK
./gradlew assembleRelease

# APK location
app/build/outputs/apk/release/app-release.apk
```

### Build App Bundle (for Play Store)
```bash
./gradlew bundleRelease

# Bundle location
app/build/outputs/bundle/release/app-release.aab
```

---

## 🔮 Future Enhancements

### Planned Features
- [ ] **Push Notifications** — Firebase Cloud Messaging for real-time alerts
- [ ] **Offline Mode** — Queue complaints when offline, sync later
- [ ] **Multilingual Support** — Hindi, regional languages
- [ ] **Advanced Analytics** — Response time, officer performance metrics
- [ ] **Map Integration** — Visual complaint mapping with clusters
- [ ] **Rating System** — Citizen feedback on resolution quality
- [ ] **Export Reports** — PDF/Excel exports for admin
- [ ] **Video Upload** — Support video evidence
- [ ] **Social Sharing** — Share complaints on social media
- [ ] **Automated Routing** — AI-based officer assignment

---

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. **Fork the repository**
2. **Create a feature branch**
   ```bash
   git checkout -b feature/AmazingFeature
   ```
3. **Commit your changes**
   ```bash
   git commit -m 'Add some AmazingFeature'
   ```
4. **Push to the branch**
   ```bash
   git push origin feature/AmazingFeature
   ```
5. **Open a Pull Request**

### Development Guidelines
- Follow Kotlin coding conventions
- Use MVVM architecture pattern
- Add comments for complex logic
- Write unit tests for new features
- Update documentation

---

## 📄 License

This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for details.

```
MIT License

Copyright (c) 2025 CitizenConnect

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## 👨‍💻 Authors

**Your Name**
- GitHub: [@yourusername](https://github.com/yourusername)
- Email: your.email@example.com

---

## 🙏 Acknowledgments

- **Firebase Team** — For excellent backend infrastructure
- **Google** — For Gemini AI, Play Services, and Material Design
- **Android Community** — For tutorials and resources
- **Stack Overflow** — For problem-solving support
- **Contributors** — Everyone who helps improve this project

---

## 📞 Support

If you have questions or issues:

1. Check the [Issues](https://github.com/yourusername/CitizenConnect/issues) page
2. Read the [PRESENTATION_SUMMARY.md](PRESENTATION_SUMMARY.md) for detailed documentation
3. Contact via email or create a new issue

---

## 📊 Project Stats

![GitHub stars](https://img.shields.io/github/stars/yourusername/CitizenConnect?style=social)
![GitHub forks](https://img.shields.io/github/forks/yourusername/CitizenConnect?style=social)
![GitHub issues](https://img.shields.io/github/issues/yourusername/CitizenConnect)
![GitHub pull requests](https://img.shields.io/github/issues-pr/yourusername/CitizenConnect)

---

## 🌟 Star History

If you find this project useful, please consider giving it a ⭐!

---

<p align="center">
  Made with ❤️ for better civic engagement
</p>

<p align="center">
  <strong>CitizenConnect</strong> — Bridging the gap between citizens and governance
</p>

---

**Repository Topics**: `android` `kotlin` `firebase` `firestore` `material-design` `mvvm-architecture` `real-time` `geolocation` `chatbot` `gemini-ai` `dark-mode` `civic-tech` `smart-cities` `complaint-management` `mobile-app`
#   C I T I Z E N - C O N N E C T 
 
 