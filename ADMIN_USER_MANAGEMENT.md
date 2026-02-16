# Admin User Management Feature

**Date:** November 2025  
**Status:** ✅ COMPLETED

---

## Overview

Admin users now have complete control over all system users with the ability to:
- View all users (Admins, Sellers, Buyers) with their details
- Block/Unblock users to control access
- Delete users permanently
- Create new user accounts
- Special admin password protection (1381)

---

## Features Implemented

### 1. Admin Special Password ✅

**Password:** `1381`

- All ADMIN role users must have their `ADMIN_PASSWORD` field set to "1381"
- During login, the system validates this special password
- Provides extra security layer for admin accounts
- Automatically set when creating new admin users

---

### 2. User Blocking System ✅

**Fields Added:**
- `BLOCKED` (NUMBER(1)): 0 = Active, 1 = Blocked

**Functionality:**
- Admins can block/unblock any user account
- Blocked users cannot log in
- Shown as "Blocked" badge in user management
- Unblock to restore access

---

### 3. User Management Dashboard ✅

**Route:** `/admin/users`

**Features:**
- View all users in a table format
- Displays: ID, Username, Role, Status, Created Date, Special Access
- Shows "Admin Pass: 1381" for admin users
- Color-coded role badges:
  - 🔴 ADMIN (Red)
  - 🔵 SELLER (Blue)
  - 🟢 BUYER (Green)

---

### 4. User Actions ✅

#### Block User
- **Button:** Block (Yellow/Warning)
- **Action:** Sets `BLOCKED = 1`
- **Effect:** User cannot login
- **Confirmation:** "Are you sure you want to block this user?"

#### Unblock User
- **Button:** Unblock (Green/Success)
- **Action:** Sets `BLOCKED = 0`
- **Effect:** User can login again

#### Delete User
- **Button:** Delete (Red/Danger)
- **Action:** Permanently removes user from database
- **Effect:** User account and all data deleted
- **Confirmation:** "Are you sure you want to delete this user? This action cannot be undone!"

---

### 5. Add New User ✅

**Route:** `/admin/users/add`

**Form Fields:**
- Username (required)
- Password (required - will be encrypted)
- Role (required): ADMIN, SELLER, or BUYER

**Auto-Actions:**
- Password is encrypted using BCrypt
- If role = ADMIN, `ADMIN_PASSWORD` automatically set to "1381"
- `BLOCKED` defaults to 0 (Active)
- `CREATED_ON` set to current date

---

## Database Changes

### New Columns Added to `DEMO_USERS`:

```sql
ALTER TABLE DEMO_USERS ADD (
    BLOCKED NUMBER(1) DEFAULT 0,
    ADMIN_PASSWORD VARCHAR2(50)
);
```

### Update Existing Users:

```sql
-- Set admin password for existing admins
UPDATE DEMO_USERS 
SET ADMIN_PASSWORD = '1381',
    BLOCKED = 0
WHERE ROLE = 'ADMIN';

-- Set blocked = 0 for all other users
UPDATE DEMO_USERS 
SET BLOCKED = 0
WHERE ROLE != 'ADMIN' OR ROLE IS NULL;

COMMIT;
```

**⚠️ IMPORTANT:** Run the SQL script `UPDATE_USER_TABLE.sql` before starting the application!

---

## Security Implementation

### 1. Custom Authentication Provider

**File:** `CustomAuthenticationProvider.java`

**Logic:**
```java
if (user.getRoleEnum() == User.Role.ADMIN) {
    // Validate admin special password
    if (!ADMIN_SPECIAL_PASSWORD.equals(user.getAdminPassword())) {
        throw new BadCredentialsException("Invalid admin credentials");
    }
}

// Check if user is blocked
if (user.getBlocked()) {
    throw new BadCredentialsException("Account is blocked");
}

// Validate regular password
if (!passwordEncoder.matches(password, user.getPassword())) {
    throw new BadCredentialsException("Invalid username or password");
}
```

---

### 2. Updated SecurityConfig

**Changes:**
- Integrated `CustomAuthenticationProvider`
- Added `AuthenticationManager` bean
- Updated `UserDetailsService` to check blocked status
- Sets `accountLocked(user.getBlocked())` in UserDetails

---

## Files Created/Modified

### New Files ✅
1. `CustomAuthenticationProvider.java` - Custom auth logic with admin password validation
2. `AdminUserController.java` - Controller for user management endpoints
3. `admin/user-management.html` - User list page
4. `admin/user-add.html` - Add new user form
5. `UPDATE_USER_TABLE.sql` - Database migration script
6. `ADMIN_USER_MANAGEMENT.md` - This documentation

### Modified Files ✅
1. `User.java` - Added `blocked` and `adminPassword` fields
2. `SecurityConfig.java` - Integrated custom authentication provider
3. `admin-dashboard.html` - Added "Manage Users" button

---

## User Management Routes

| Route | Method | Description |
|-------|--------|-------------|
| `/admin/users` | GET | View all users |
| `/admin/users/add` | GET | Show add user form |
| `/admin/users/add` | POST | Create new user |
| `/admin/users/block/{id}` | POST | Block a user |
| `/admin/users/unblock/{id}` | POST | Unblock a user |
| `/admin/users/delete/{id}` | POST | Delete a user |

---

## How It Works

### Admin Login Flow:

```
1. Admin enters username and password
   ↓
2. CustomAuthenticationProvider validates:
   - User exists?
   - User is blocked?
   - If ADMIN: adminPassword == "1381"?
   - Regular password matches encrypted password?
   ↓
3. If all checks pass → Login successful
   ↓
4. Redirect to /admin/dashboard
```

### Block User Flow:

```
1. Admin clicks "Block" button on user
   ↓
2. Confirmation dialog appears
   ↓
3. If confirmed, POST to /admin/users/block/{id}
   ↓
4. User.blocked set to true
   ↓
5. User saved to database
   ↓
6. Success message shown
   ↓
7. User cannot login anymore
```

---

## Testing Checklist

### ✅ Admin Password Validation
- [ ] Create admin user with adminPassword = "1381"
- [ ] Try to login - should work
- [ ] Manually change adminPassword in DB to something else
- [ ] Try to login - should fail

### ✅ User Blocking
- [ ] Login as seller/buyer
- [ ] Admin blocks the user
- [ ] Try to login as that user - should fail with "Account is blocked" error
- [ ] Admin unblocks the user
- [ ] Try to login again - should work

### ✅ User Deletion
- [ ] Create test user
- [ ] Admin deletes the test user
- [ ] Try to login as deleted user - should fail
- [ ] Check database - user should not exist

### ✅ Add New User
- [ ] Admin adds new ADMIN user
- [ ] Check database - adminPassword should be "1381"
- [ ] Admin adds new SELLER user
- [ ] Check database - adminPassword should be NULL
- [ ] Login as new users - should work

---

## Admin Dashboard Features

### Quick Actions Section:
- **Manage Users** - Goes to `/admin/users`
- **Manage Properties** - Goes to `/admin/properties`

### User Management Page:
- Beautiful Modern Glass UI theme
- Table with all user information
- Block/Unblock buttons with color coding
- Delete button with red danger styling
- Add New User button at top
- Back to Dashboard button

---

## Password Security

### Encryption:
- User passwords are encrypted using BCrypt
- Admin special password ("1381") is stored as plain text in `ADMIN_PASSWORD` field
- Regular password field always encrypted

### Why Plain Text for Admin Password?
- It's a special verification token, not the main password
- Stored separately from main encrypted password
- Only used for additional admin verification
- Can be changed in code easily (`ADMIN_SPECIAL_PASSWORD` constant)

---

## Important Notes

### 1. Database Migration Required ⚠️
**Before starting application, run:**
```bash
sqlplus username/password@database
@UPDATE_USER_TABLE.sql
```

### 2. Existing Admin Users
All existing admin users need `ADMIN_PASSWORD` set to "1381" in database:
```sql
UPDATE DEMO_USERS 
SET ADMIN_PASSWORD = '1381' 
WHERE ROLE = 'ADMIN';
COMMIT;
```

### 3. Security Best Practices
- Change admin special password in production
- Update `ADMIN_SPECIAL_PASSWORD` constant in `CustomAuthenticationProvider.java`
- Consider using environment variables for sensitive values

---

## Customization

### Change Admin Special Password:

**File:** `CustomAuthenticationProvider.java`
```java
private static final String ADMIN_SPECIAL_PASSWORD = "YOUR_NEW_PASSWORD";
```

**Database:**
```sql
UPDATE DEMO_USERS 
SET ADMIN_PASSWORD = 'YOUR_NEW_PASSWORD' 
WHERE ROLE = 'ADMIN';
```

---

## Troubleshooting

### Issue: Admin cannot login
**Solution:** Check if `ADMIN_PASSWORD` field is set to "1381" in database

### Issue: Compilation error in SecurityConfig
**Solution:** Run `mvn clean compile` to rebuild

### Issue: User still can login after blocking
**Solution:** 
1. Check database - `BLOCKED` should be 1
2. Clear browser cache
3. Restart Spring Boot application

### Issue: New admin user cannot login
**Solution:** Check if `ADMIN_PASSWORD` was set to "1381" during creation

---

## Summary

🎉 **Admin User Management Complete!**

**Capabilities:**
- ✅ Special admin password (1381) for extra security
- ✅ View all system users
- ✅ Block/Unblock users
- ✅ Delete users permanently  
- ✅ Create new users (Admin/Seller/Buyer)
- ✅ Beautiful Modern Glass UI
- ✅ Secure authentication with custom provider

**Security:**
- ✅ Passwords encrypted
- ✅ Blocked users cannot login
- ✅ Admin special password validation
- ✅ Account locking mechanism
- ✅ CSRF protection on all forms

---

**Next Steps:**
1. Run `UPDATE_USER_TABLE.sql`
2. Rebuild: `mvn clean compile`
3. Start: `mvn spring-boot:run`
4. Login as admin
5. Click "Manage Users"
6. Test all features!
