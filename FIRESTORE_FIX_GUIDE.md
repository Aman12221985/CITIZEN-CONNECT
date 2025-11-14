# Firestore Fix Guide for "My Complaints" Issue

## Problem Identified
The Firestore indexes were configured for a collection named "reports" but your app uses "complaints". This mismatch prevents composite queries (like filtering by userId AND ordering by createdAt) from working.

## What Was Fixed

### 1. Updated firestore.indexes.json
- Changed all references from `"reports"` to `"complaints"`
- Updated field overrides for title and description fields
- All indexes now correctly target the "complaints" collection

### 2. Added Debug Logging to ComplaintsRepository
- Added detailed logging to track complaint fetching
- Will help identify if data exists but isn't being displayed
- Logs show: query execution, document count, parsing errors

## Steps to Deploy the Fix

### Option 1: Using Firebase Console (Recommended - No CLI needed)

1. **Go to Firebase Console**: https://console.firebase.google.com/
2. **Select your project**: CitizenConnect
3. **Navigate to Firestore Database** → **Indexes** tab
4. **Create the following composite indexes manually**:

   **Index 1: User complaints with timestamp**
   - Collection: `complaints`
   - Fields:
     - `userId` (Ascending)
     - `createdAt` (Descending)
   - Query scope: Collection

   **Index 2: Status filter with timestamp**
   - Collection: `complaints`
   - Fields:
     - `status` (Ascending)
     - `createdAt` (Descending)
   - Query scope: Collection

   **Index 3: Category filter with timestamp**
   - Collection: `complaints`
   - Fields:
     - `category` (Ascending)
     - `createdAt` (Descending)
   - Query scope: Collection

   **Index 4: City filter with timestamp**
   - Collection: `complaints`
   - Fields:
     - `location.city` (Ascending)
     - `createdAt` (Descending)
   - Query scope: Collection

   **Index 5: Priority and status filter**
   - Collection: `complaints`
   - Fields:
     - `status` (Ascending)
     - `priority` (Ascending)
     - `createdAt` (Descending)
   - Query scope: Collection

5. **Wait for index creation** (can take 5-10 minutes)
6. **Test the app** - "My Complaints" should now load data

### Option 2: Using Firebase CLI

If you have Firebase CLI installed:

```powershell
# Navigate to project directory
cd c:\Users\aman2\AndroidStudioProjects\CitizenConnect

# Login to Firebase (if not already logged in)
firebase login

# Deploy indexes
firebase deploy --only firestore:indexes
```

If Firebase CLI is not installed:
```powershell
# Install Firebase CLI
npm install -g firebase-tools

# Then follow the commands above
```

## Verify the Fix

### 1. Check Firestore Data
1. Open Firebase Console → Firestore Database → Data tab
2. Look for a collection named `complaints`
3. Verify documents exist with these fields:
   - `userId` (should match authenticated user ID)
   - `createdAt` (timestamp)
   - `status` (string: "Pending", "In Progress", etc.)
   - `title` (string)
   - `description` (string)
   - `category` (string)

### 2. Check App Logs (After Rebuilding)
After deploying indexes and running the app:

```
# In Android Studio Logcat, filter by "ComplaintsRepository"
# You should see:
- "Fetching complaints for user: <userId>"
- "Found X complaints for user <userId>"
- "Processing complaint document: <docId>"
- "Successfully parsed X complaints"
```

### 3. Test in App
1. Login as a citizen who has submitted complaints
2. Navigate to "My Complaints" section
3. Complaints should now load and display

## If Issues Persist

### Check 1: Verify Collection Name in Firestore
Your app queries the "complaints" collection. If your Firestore actually uses a different name:

1. Check Firebase Console → Firestore Database
2. Find the actual collection name for complaints
3. If it's named differently (e.g., "reports"), you need to update the code:

**File**: `app/src/main/java/com/example/citizenconnect/data/repository/ComplaintsRepository.kt`

Change line 17:
```kotlin
private val complaintsCollection = firestore.collection("complaints")
```
to match your actual collection name.

### Check 2: Verify Authentication
The query filters by `userId`. Make sure:
1. User is logged in: Check Firebase Auth in console
2. User ID matches documents: In Firestore, verify `userId` field matches the authenticated user's UID

### Check 3: Review Security Rules
Your `firestore.rules` file allows reading complaints if the user owns them:
```
allow read: if request.auth.uid != null && 
  (isOwner(resource.data.userId) || isAdmin() || isOfficer());
```

Make sure:
- User is authenticated (request.auth.uid exists)
- The `userId` field in complaints matches the user's auth UID

## Rebuild and Test

After deploying indexes:

1. **Clean and rebuild the app**:
   ```powershell
   cd c:\Users\aman2\AndroidStudioProjects\CitizenConnect
   .\gradlew.bat clean
   .\gradlew.bat assembleDebug
   ```

2. **Install on device**:
   ```powershell
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```

3. **Check Logcat** for the debug messages from ComplaintsRepository

## Summary of Changes Made

1. ✅ Fixed `firestore.indexes.json` - Changed "reports" to "complaints" (12 indexes updated)
2. ✅ Added debug logging to `ComplaintsRepository.kt` 
3. 📝 Created this guide with deployment steps

**Next Action**: Deploy the indexes using Firebase Console or CLI, then rebuild and test the app.
