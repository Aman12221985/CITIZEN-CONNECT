# Firestore Security Rules - Complete Documentation# Firestore Security Rules Explanation



## Overview## Overview

These comprehensive security rules protect your CitizenConnect app data and ensure proper access control based on user roles.This document explains the Firestore security rules implemented for the Smart Citizen Connect app. The rules ensure data security, proper access control, and maintain data integrity across different user roles.



## User Roles## User Roles

- **Citizen**: Regular users who can create reports, comment, and manage their own data

### 1. **Admin** (`role: 'admin'`)- **Moderator**: Users who can moderate content, update reports, and manage comments

- Full access to all data- **Admin**: Users with full access to all data and administrative functions

- Can read, create, update, delete everything

- Manages users, complaints, wards, categories## Collection Rules

- Access to logs and statistics

### 1. Users Collection (`/users/{userId}`)

### 2. **Officer** (`role: 'officer'`)

- Can view all complaints (for assignment)**Purpose**: Store user profile information and authentication data

- Can update complaints assigned to them

- Can add comments to assigned complaints**Rules**:

- Can view statistics- Users can read and update their own profile data

- Limited access compared to admin- Users can create their own profile during registration

- Admins can read all user data and update user roles

### 3. **Citizen** (`role: 'citizen'`)- Data validation ensures required fields are present and properly formatted

- Can create and view their own complaints

- Can update their own pending complaints**Security Features**:

- Can add comments to their complaints- Email validation

- Can view wards and categories- Required field validation

- Cannot access other users' complaints- Role-based access control

- User ownership verification

## Collection Rules

### 2. Reports Collection (`/reports/{reportId}`)

### 📁 **users** Collection

**Purpose**: Store citizen reports and issues

**Structure:**

```**Rules**:

users/{userId}- Anyone can read reports (for transparency)

  - id: string (matches document ID)- Citizens can create reports

  - email: string- Users can update their own reports (only if pending)

  - name: string- Moderators and admins can update any report

  - role: string ('admin' | 'officer' | 'citizen')- Only admins can delete reports

  - phone: string (optional)- Users can delete their own reports (only if pending)

  - createdAt: timestamp

```**Security Features**:

- Status-based update restrictions

**Permissions:**- User ownership verification

- Data validation for required fields

| Action | Who Can Do It | Notes |- Role-based moderation capabilities

|--------|---------------|-------|

| **Read** | Own profile, Admin | Users see only their data |### 3. Comments Collection (`/reports/{reportId}/comments/{commentId}`)

| **Create** | Any authenticated user | During signup, must match auth UID |

| **Update** | Own profile, Admin | Citizens cannot change their role |**Purpose**: Store comments on reports

| **Delete** | Admin only | Permanent deletion |

**Rules**:

**Key Security Features:**- Anyone can read comments

- Users cannot change their own role (prevents privilege escalation)- Citizens can create comments

- Admin can modify any user data including roles- Users can update/delete their own comments

- Profile ID must match authentication UID- Moderators can delete any comment



---**Security Features**:

- Comment text validation

### 📁 **complaints** Collection- User ownership verification

- Moderation capabilities

**Structure:**

```### 4. Notifications Collection (`/notifications/{notificationId}`)

complaints/{complaintId}

  - id: string**Purpose**: Store user notifications

  - userId: string (complaint creator)

  - title: string**Rules**:

  - description: string- Users can read their own notifications

  - category: string- System can create notifications

  - status: string ('Pending' | 'In Progress' | 'Resolved' | 'Rejected')- Users can update/delete their own notifications

  - priority: string ('Low' | 'Medium' | 'High' | 'Urgent')

  - assignedTo: string (officer ID, optional)**Security Features**:

  - photoUrl: string (optional)- User ownership verification

  - location: map {address, city, latitude, longitude}- Notification content validation

  - createdAt: timestamp- Privacy protection

  - updatedAt: timestamp (optional)

```### 5. Categories Collection (`/categories/{categoryId}`)



**Permissions:****Purpose**: Store report categories



| Action | Who Can Do It | Conditions |**Rules**:

|--------|---------------|------------|- Anyone can read categories

| **Read** | Owner, Assigned Officer, Admin | Officers see assigned complaints |- Only admins can create, update, or delete categories

| **List/Query** | Admin, Officers | For dashboard views |

| **Create** | Citizens (authenticated) | Must set userId to own ID, required fields |**Security Features**:

| **Update** | Admin (all fields), Officer (assigned only), Owner (pending only) | Citizens can only update pending complaints |- Admin-only management

| **Delete** | Admin only | Permanent deletion |- Public read access for app functionality



**Key Security Features:**### 6. Locations Collection (`/locations/{locationId}`)

- Citizens can only see their own complaints

- Officers only see complaints assigned to them (plus admin sees all)**Purpose**: Store location data

- Citizens can only edit complaints that are still "Pending"

- Officers and admin can update any status**Rules**:

- Required fields enforced on creation: title, description, category, status, priority, userId, createdAt- Anyone can read locations

- Only admins can create, update, or delete locations

---

**Security Features**:

### 📁 **wards** Collection- Admin-only management

- Public read access for app functionality

**Permissions:**

### 7. Admin Logs Collection (`/admin_logs/{logId}`)

| Action | Who Can Do It |

|--------|---------------|**Purpose**: Store administrative action logs

| **Read** | All authenticated users |

| **Create/Update/Delete** | Admin only |**Rules**:

- Only admins can read and create admin logs

---

**Security Features**:

### 📁 **notifications** Collection- Admin-only access

- Audit trail maintenance

**Permissions:**

### 8. User Reports Collection (`/user_reports/{reportId}`)

| Action | Who Can Do It | Conditions |

|--------|---------------|------------|**Purpose**: Store reports about other users

| **Read** | Owner, Admin | Users see only their notifications |

| **Create** | Admin, Self | System generates most notifications |**Rules**:

| **Update** | Owner | For marking as read |- Citizens can create user reports

| **Delete** | Owner, Admin | Users can clear their notifications |- Only moderators and admins can read user reports

- Only admins can update or delete user reports

---

**Security Features**:

### 📁 **comments** Subcollection- Privacy protection for reported users

- Moderation capabilities

**Path:** `complaints/{complaintId}/comments/{commentId}`- Content validation



**Permissions:**## Helper Functions



| Action | Who Can Do It | Conditions |### `isAuthenticated()`

|--------|---------------|------------|- Checks if the user is logged in

| **Read** | Anyone who can read the parent complaint | |- Returns true if `request.auth` is not null

| **Create** | Complaint owner, Assigned officer, Admin | |

| **Update/Delete** | Comment author, Admin | Own comments only |### `isOwner(userId)`

- Checks if the current user owns the resource

---- Compares `request.auth.uid` with the provided userId



### 📁 **admin_logs** Collection### `isAdmin()`

- Checks if the current user has admin role

**Permissions:**- Reads user document and checks role field



| Action | Who Can Do It | Notes |### `isModerator()`

|--------|---------------|-------|- Checks if the current user has moderator or admin role

| **Read** | Admin only | Audit trail |- Reads user document and checks role field

| **Create** | Admin only | Automatic logging |

| **Update/Delete** | No one | Immutable audit log |### `isValidUserData(data)`

- Validates user data structure

---- Ensures required fields are present and properly formatted

- Validates email format

## Common Issues and Solutions

### `isValidReportData(data)`

### Issue: "Permission Denied" when admin tries to read complaints- Validates report data structure

- Ensures required fields are present and properly formatted

**Cause:** Admin user doesn't have `role: 'admin'` in Firestore- Validates status field values



**Solution:**## Security Best Practices

```

1. Go to Firebase Console → Firestore → users collection1. **Least Privilege**: Users only have access to data they need

2. Find admin user document (use auth UID as document ID)2. **Data Validation**: All data is validated before storage

3. Set field: role = "admin"3. **Role-Based Access**: Different access levels based on user roles

```4. **Audit Trail**: Admin actions are logged for accountability

5. **Privacy Protection**: Sensitive data is protected from unauthorized access

### Issue: Citizens can't create complaints6. **Content Moderation**: Moderators can manage inappropriate content



**Cause:** Missing required fields or userId mismatch## Deployment



**Solution:**To deploy these rules to your Firestore database:

- Ensure `userId` matches authenticated user ID

- Include all required fields: title, description, category, status, priority, createdAt1. Copy the contents of `firestore.rules` to your Firebase Console

2. Go to Firestore Database → Rules

### Issue: Officers can't see complaints3. Paste the rules and click "Publish"

4. Test the rules using the Firebase Console simulator

**Cause:** Officer trying to read specific complaint not assigned to them

## Testing

**Solution:**

- Officers should use `list` query to see all complaintsUse the Firebase Console Rules Simulator to test your rules:

- Individual complaint reads only work for assigned complaints1. Go to Firestore Database → Rules → Simulator

- Admin dashboard should use `.get()` on collection, not individual documents2. Test different scenarios with different user roles

3. Verify that access is properly restricted

---

## Monitoring

## Deployment

Monitor your Firestore usage and security:

Rules deployed automatically with:1. Check Firebase Console for rule violations

2. Monitor admin logs for suspicious activity

```powershell3. Review user reports for content moderation needs

firebase deploy --only firestore:rules4. Regularly audit user roles and permissions

```



Check deployment status and verify rules are active in Firebase Console.


---

## Summary

These comprehensive rules provide:
- ✅ Role-based access control (Admin, Officer, Citizen)
- ✅ Data privacy and security
- ✅ Audit trail with immutable logs
- ✅ Protection against common attacks
- ✅ Flexible permissions for different use cases
- ✅ Production-ready security

**IMPORTANT:** Make sure to create an admin user in Firestore `users` collection with `role: "admin"` to access admin features!
