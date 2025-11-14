# Complete Setup Guide - Officer Management System

## ✅ What Has Been Completed

### 1. Code Files Created
- ✅ `AddOfficerActivity.kt` - Admin interface to create officers
- ✅ `OfficerLoginActivity.kt` - Officer login with unique ID
- ✅ `activity_add_officer.xml` - Beautiful Material Design form
- ✅ `activity_officer_login.xml` - Clean login interface
- ✅ Navigation drawer integration in MainActivity
- ✅ "Add Officer" button in admin dashboard
- ✅ All icon drawables (ic_person, ic_email, ic_phone, ic_lock, ic_person_add)

### 2. Features Implemented
- ✅ Unique Officer ID generation (OFF-YYYYMMDD-XXXX format)
- ✅ Admin can create officers with credentials
- ✅ Officers login with unique ID + password
- ✅ Session management with SharedPreferences
- ✅ Officer dashboard integration
- ✅ Dual authentication system (Firebase Auth + Unique ID)

### 3. Documentation Created
- ✅ `FIRESTORE_RULES_WITH_OFFICERS.rules` - Updated security rules
- ✅ `FIRESTORE_OFFICER_SETUP_GUIDE.md` - Complete setup instructions

## ⚠️ Manual Steps Required

### Step 1: Fix Java Version (REQUIRED to build)

The Gradle daemon is using Java 11, but the project requires Java 17.

**Windows System Environment Variables:**

1. Press `Win + X` → Select "System"
2. Click "Advanced system settings"
3. Click "Environment Variables"
4. Under "System variables", find `JAVA_HOME`
5. Click "Edit"
6. Change value to: `C:\Program Files\Eclipse Adoptium\jdk-17.0.16.8-hotspot`
7. Click "OK"
8. Click "OK" again
9. **Close and reopen** Android Studio
10. **Close and reopen** PowerShell/Terminal

**Alternative: Set in Android Studio:**
1. Open Android Studio
2. Go to `File` → `Settings` → `Build, Execution, Deployment` → `Build Tools` → `Gradle`
3. Under "Gradle JDK", select: `jdk-17.0.16.8-hotspot`
4. Click "Apply" → "OK"
5. Click `Build` → `Clean Project`
6. Click `Build` → `Rebuild Project`

### Step 2: Update Firestore Security Rules (REQUIRED for app to work)

1. Go to: https://console.firebase.google.com
2. Select project: **citizen-connect-99ac7**
3. Navigate to: **Firestore Database** → **Rules** tab
4. Copy contents from: `FIRESTORE_RULES_WITH_OFFICERS.rules`
5. Paste into the rules editor
6. Click **Publish**

**Critical Changes:**
```javascript
// Officers collection - allows officer login validation
match /officers/{officerId} {
  allow create: if isAdmin();
  allow read: if isAdmin();
  allow update: if isAdmin();
  allow delete: if isAdmin();
  allow get: if true; // Public read for login validation
}
```

### Step 3: Build and Install the App

After fixing Java version:

```powershell
cd "c:\Users\aman2\AndroidStudioProjects\CitizenConnect"
./gradlew clean assembleDebug
./gradlew installDebug
```

Or in Android Studio:
1. `Build` → `Clean Project`
2. `Build` → `Rebuild Project`
3. `Run` → `Run 'app'`

### Step 4: Test the Officer Management System

#### 4.1 Create Test Officer (As Admin)
1. Login to app as **admin**
2. Click **"Add Officer"** in menu
3. Click **"Generate Unique ID"** button
4. Fill in details:
   - Name: Test Officer
   - Email: test.officer@example.com
   - Phone: 9999999999
   - Password: test123
   - Ward: Ward 1
5. Click **"Create Officer"**
6. Note the Officer ID shown (e.g., OFF-20251104-A1B2)

#### 4.2 Test Officer Login
1. Logout from admin
2. You should be at citizen home screen
3. Open **navigation drawer** (swipe from left or tap ☰ icon)
4. Click **"Officer Portal"**
5. Enter credentials:
   - Officer ID: `OFF-20251104-A1B2` (from step 4.1)
   - Password: `test123`
6. Click **"Login to Officer Portal"**
7. Should redirect to **Officer Dashboard**

#### 4.3 Verify Officer Can Work
1. View assigned complaints
2. Update complaint status
3. Add comments
4. Switch between "Assigned to Me" and "All Complaints" tabs

## 📋 System Architecture

### Authentication Flow

```
Citizen/Admin Flow:
User → Firebase Auth (email/password) → MainActivity → Role-based routing

Officer Flow:
User → OfficerLoginActivity → Firestore officers collection → Validate credentials
     → SharedPreferences session → OfficerDashboardActivity
```

### Data Structure

**Firestore Collections:**
```
users/                    # Citizens and Admins
  {uid}/
    - email
    - name
    - role: "admin" | "citizen"
    - (uses Firebase Auth UID)

officers/                 # Officers (NEW)
  {officerId}/
    - officerId: "OFF-20251104-A1B2"
    - name
    - email
    - phone
    - password (plain text - needs hashing!)
    - wardName
    - role: "officer"
    - isActive: boolean
    - createdAt
    - createdBy

complaints/
  {complaintId}/
    - userId (citizen's Firebase UID)
    - assignedTo (officer's Firebase UID or officerId)
    - status, category, description, etc.
```

## 🔒 Security Notes

### CRITICAL - For Production:

1. **Hash Passwords:**
   - Currently storing plain text passwords
   - **MUST** implement BCrypt or similar before production
   - See `FIRESTORE_OFFICER_SETUP_GUIDE.md` for implementation

2. **Secure Session Storage:**
   - Currently using plain SharedPreferences
   - Upgrade to EncryptedSharedPreferences

3. **Add Rate Limiting:**
   - Prevent brute force attacks on officer login
   - Implement account lockout after failed attempts

4. **Password Reset:**
   - Add forgot password functionality
   - Email verification for password reset

## 📁 File Locations

### Kotlin Files
- `app/src/main/java/com/example/citizenconnect/officer/AddOfficerActivity.kt`
- `app/src/main/java/com/example/citizenconnect/officer/OfficerLoginActivity.kt`
- `app/src/main/java/com/example/citizenconnect/officer/OfficerDashboardActivity.kt`
- `app/src/main/java/com/example/citizenconnect/admin/AdminDashboardActivity.kt`
- `app/src/main/java/com/example/smartcitizenconnect/MainActivity.kt`

### Layout Files
- `app/src/main/res/layout/activity_add_officer.xml`
- `app/src/main/res/layout/activity_officer_login.xml`
- `app/src/main/res/layout/activity_main.xml`

### Drawable Resources
- `app/src/main/res/drawable/ic_person.xml`
- `app/src/main/res/drawable/ic_person_add.xml`
- `app/src/main/res/drawable/ic_email.xml`
- `app/src/main/res/drawable/ic_phone.xml`
- `app/src/main/res/drawable/ic_lock.xml`

### Configuration
- `app/src/main/AndroidManifest.xml` (updated)
- `app/src/main/res/menu/admin_dashboard_menu.xml` (updated)
- `gradle.properties` (Java 17 path)

## 🐛 Troubleshooting

### Build fails with "Java 11" error
**Solution:** Follow Step 1 above to set system JAVA_HOME

### Officer login fails
**Solutions:**
1. Check Firestore rules are published (Step 2)
2. Verify officer exists in Firestore database
3. Check password matches exactly (case-sensitive)
4. Verify `isActive` is `true`
5. Check Logcat for error messages

### "Permission denied" error
**Solutions:**
1. Verify Firestore rules are published correctly
2. Check network connectivity
3. Verify Firebase project configuration

### Navigation drawer doesn't show
**Solution:** Check MainActivity.xml has DrawerLayout implemented

## 📊 Testing Checklist

- [ ] Java 17 environment set correctly
- [ ] Project builds successfully
- [ ] App installs on device/emulator
- [ ] Admin can login
- [ ] Admin can access "Add Officer" feature
- [ ] Admin can generate unique Officer ID
- [ ] Admin can create officer successfully
- [ ] Officer ID is displayed after creation
- [ ] Navigation drawer opens in citizen view
- [ ] "Officer Portal" option visible in drawer
- [ ] Officer can login with unique ID + password
- [ ] Officer dashboard loads correctly
- [ ] Officer can view assigned complaints
- [ ] Officer can update complaint status
- [ ] Officer can add comments
- [ ] Officer can logout
- [ ] Firestore rules prevent unauthorized access

## 🚀 Next Features to Implement

1. **Officer Management UI:**
   - Admin view to list all officers
   - Edit officer details
   - Deactivate/reactivate officers
   - Reset officer passwords

2. **Advanced Features:**
   - Password hashing (BCrypt)
   - Password reset flow
   - Email notifications to officers
   - Officer activity logs
   - Ward-based complaint assignment
   - Officer performance dashboard

3. **Security Enhancements:**
   - Encrypted SharedPreferences
   - Token-based authentication
   - Session timeout
   - Login attempt tracking
   - Account lockout mechanism

## 📞 Support

For detailed Firestore setup instructions, see:
- `FIRESTORE_OFFICER_SETUP_GUIDE.md`

For Firestore rules, see:
- `FIRESTORE_RULES_WITH_OFFICERS.rules`

---

**Created:** November 4, 2025
**Status:** Ready for testing after manual steps completion
