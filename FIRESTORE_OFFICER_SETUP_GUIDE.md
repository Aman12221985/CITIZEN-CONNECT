# Firestore Manual Setup Guide for Officer Management

## Overview
This guide provides step-by-step instructions to manually configure Firestore for the officer management system.

## Step 1: Update Firestore Security Rules

1. Go to **Firebase Console**: https://console.firebase.google.com
2. Select your project: **citizen-connect-99ac7**
3. Navigate to **Firestore Database** → **Rules** tab
4. Copy the rules from `FIRESTORE_RULES_WITH_OFFICERS.rules` file
5. Paste into the rules editor
6. Click **Publish** button
7. Confirm the changes

### Key Changes in Rules:
- Added `officers` collection rules
- Officers can be created/managed by admins only
- Officer documents are publicly readable (for login validation)
- This allows officer login without Firebase Auth

## Step 2: Create Officers Collection Structure

### Option A: Using Firebase Console (Manual)

1. Go to **Firestore Database** → **Data** tab
2. Click **Start collection**
3. Collection ID: `officers`
4. Click **Next**
5. Add first document:
   - **Document ID**: Use auto-generated or format: `OFF-YYYYMMDD-XXXX`
   - Add fields:

| Field Name | Type | Example Value |
|------------|------|---------------|
| officerId | string | OFF-20251104-A1B2 |
| name | string | John Doe |
| email | string | john.doe@example.com |
| phone | string | 1234567890 |
| password | string | officer123 |
| wardName | string | Ward 1 |
| role | string | officer |
| isActive | boolean | true |
| createdAt | timestamp | (current time) |
| createdBy | string | (admin UID) |

6. Click **Save**

### Option B: Using the App (Recommended)

1. **Build and install the app**
2. **Login as Admin**
3. **Click "Add Officer"** button in admin dashboard
4. Fill in officer details:
   - Click "Generate Unique ID"
   - Enter name, email, phone, password, ward
5. **Click "Create Officer"**
6. Share the generated Officer ID with the officer

## Step 3: Test Officer Login Flow

### 3.1 Create Test Officer
1. Login to app as admin
2. Create officer with:
   - Name: Test Officer
   - Email: test.officer@example.com
   - Phone: 9999999999
   - Password: test123
   - Ward: Ward 1
3. Note the generated Officer ID (e.g., OFF-20251104-A1B2)

### 3.2 Test Officer Login
1. Logout from admin
2. Open navigation drawer in citizen view
3. Click "Officer Portal"
4. Enter:
   - Officer ID: OFF-20251104-A1B2
   - Password: test123
5. Click "Login to Officer Portal"
6. Should redirect to Officer Dashboard

## Step 4: Verify Firestore Indexes

The following indexes are required for officer queries:

### Index 1: Officers by isActive and createdAt
- Collection: `officers`
- Fields:
  - isActive: Ascending
  - createdAt: Descending

### Index 2: Officers by wardName
- Collection: `officers`
- Fields:
  - wardName: Ascending
  - createdAt: Descending

### How to Create Indexes:

#### Option A: Let Firebase auto-create them
1. Try using the app features that query officers
2. Firebase will show an error with a link
3. Click the link to auto-create the index
4. Wait for index to build (usually 1-2 minutes)

#### Option B: Manual creation
1. Go to **Firestore Database** → **Indexes** tab
2. Click **Create Index**
3. Select collection: `officers`
4. Add fields as specified above
5. Click **Create**

## Step 5: Firestore Data Model

### Officers Collection Structure
```
officers/
  {officerId}/
    - officerId: string (e.g., "OFF-20251104-A1B2")
    - name: string
    - email: string
    - phone: string
    - password: string (IMPORTANT: Hash in production!)
    - wardName: string
    - role: string ("officer")
    - isActive: boolean
    - createdAt: timestamp
    - createdBy: string (admin's Firebase UID)
    - updatedAt: timestamp (optional)
```

### Relationships:
- **officers.officerId** → Used as document ID and login credential
- **officers.wardName** → Links to wards collection
- **officers.createdBy** → Links to users/{adminUid}
- **complaints.assignedTo** → Can reference officers by Firebase UID (for Firebase Auth officers) or by officerId

## Step 6: Security Considerations

### IMPORTANT - Production Requirements:

1. **Hash Passwords**:
   ```kotlin
   // Before storing:
   val hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt())
   
   // When validating:
   val isValid = BCrypt.checkpw(enteredPassword, storedHashedPassword)
   ```

2. **Add Password Reset**:
   - Implement forgot password flow
   - Admin can reset officer passwords
   - Email verification for password reset

3. **Session Management**:
   - Current: SharedPreferences (insecure)
   - Better: Encrypted SharedPreferences
   - Best: Token-based authentication with expiry

4. **Rate Limiting**:
   - Add Firestore rate limits
   - Implement login attempt tracking
   - Lock accounts after failed attempts

5. **Audit Logging**:
   - Log all officer logins
   - Track officer activities
   - Store in admin_logs collection

## Step 7: Update Firestore Rules (Enhanced Security)

For production, consider these enhanced rules:

```javascript
// Officers collection with enhanced security
match /officers/{officerId} {
  // Only admins can create officers
  allow create: if isAdmin() && 
                   request.resource.data.role == 'officer' &&
                   request.resource.data.createdBy == request.auth.uid;
  
  // Only admins can read officer list
  allow list: if isAdmin();
  
  // Officers can read their own document (for login)
  // Admins can read any officer
  allow get: if true; // Public for login validation
  
  // Only admins can update officers
  allow update: if isAdmin() && 
                   request.resource.data.role == 'officer'; // Prevent role escalation
  
  // Only admins can delete (deactivate) officers
  allow delete: if isAdmin();
}
```

## Step 8: Troubleshooting

### Problem: Officer login fails
**Solutions:**
1. Check if officer exists in Firestore
2. Verify password is exact match (case-sensitive)
3. Check if `isActive` is `true`
4. Look at Logcat for error messages

### Problem: "Permission denied" error
**Solutions:**
1. Verify Firestore rules are published
2. Check if rules match the code structure
3. Ensure document structure matches rules

### Problem: Officer ID not generating
**Solutions:**
1. Check date format in device settings
2. Verify Random generator is working
3. Check Logcat for exceptions

### Problem: Can't create officer from admin
**Solutions:**
1. Verify admin is logged in with Firebase Auth
2. Check if admin role is set in users collection
3. Verify Firestore rules allow admin writes

## Step 9: Monitoring and Maintenance

### Regular Tasks:
1. **Review Active Officers**: Check `isActive` status
2. **Password Rotation**: Enforce password changes every 90 days
3. **Audit Logs**: Review admin_logs for suspicious activity
4. **Performance**: Monitor query performance in Firebase Console

### Firebase Console Monitoring:
1. Go to **Firestore Database** → **Usage** tab
2. Monitor:
   - Document reads/writes
   - Storage usage
   - Index usage
3. Set up budget alerts

## Step 10: Backup Strategy

### Automated Backups:
1. Go to **Firestore Database** → **Backups** tab
2. Enable automatic backups
3. Set schedule: Daily at 2:00 AM
4. Retention: 30 days

### Manual Export:
```bash
# Using gcloud CLI
gcloud firestore export gs://[BUCKET_NAME]/[EXPORT_NAME]
```

## Next Steps

After completing this setup:
1. ✅ Test admin creating officers
2. ✅ Test officer login
3. ✅ Test officer dashboard access
4. ✅ Test complaint assignment to officers
5. ✅ Implement password hashing for production
6. ✅ Add officer management UI for admins
7. ✅ Implement password reset functionality

## Support

For issues:
1. Check Firebase Console → **Firestore Database** → **Usage** for errors
2. Review Logcat in Android Studio
3. Check Firestore rules simulation in Firebase Console
4. Verify network connectivity

---

**Last Updated**: November 4, 2025
**Version**: 1.0.0
