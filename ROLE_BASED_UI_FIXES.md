# Role-Based UI and Security Fixes - Complete Guide

## ✅ Changes Applied

### 1. **SecurityConfig.java** - Fixed URL Access Rules

**Changes:**
```java
// CSRF enabled (except H2 console)
.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))

// URL Access Rules:
- Public: /, /home, /custom-login, /register, /css/**, /js/**, /images/**
- ADMIN: /admin/**, /realty/** (can access all realty operations)
- SELLER: /seller/**, /realty/** (can access realty but with ownership checks)
- BUYER: /buyer/**, /request/**
```

**Role Access Summary:**
- ✅ **ADMIN**: Full access to all properties (add, edit, delete anything)
- ✅ **SELLER**: Can add properties, edit/delete ONLY their own properties
- ✅ **BUYER**: View-only, can send requests

---

### 2. **RealtyRequest.java** - Fixed Column Name

**Change:**
```java
@Column(name = "REQUEST_ID")  // Changed from "ID"
private Long id;
```

This matches your database table structure where the primary key column is named `REQUEST_ID`.

---

### 3. **RealtyController.java** - Added Seller Ownership Tracking

**Changes:**
- Injected `UserRepository` to get current user
- Modified `listRealty()` to pass `currentUser` to template for UI role checks
- Modified `saveRealty()` to set seller when SELLER creates property
- Modified `showEditForm()` to check seller ownership
- Modified `deleteRealty()` to check seller ownership

**Code Example:**
```java
// When SELLER creates property, set seller
if (currentUser.getRoleEnum() == User.Role.SELLER) {
    realty.setSeller(currentUser);
}

// When editing/deleting, check ownership
if (currentUser.getRoleEnum() == User.Role.SELLER) {
    if (realty.getSeller() == null || !realty.getSeller().getId().equals(currentUser.getId())) {
        throw new RuntimeException("Access denied: You can only edit/delete your own properties");
    }
}
```

---

### 4. **realty-list.html** - Bootstrap UI with Role-Based Controls

**Changes:**
- Added Bootstrap 5 CSS and Bootstrap Icons
- Changed table to Bootstrap cards
- Added role-based button visibility using `sec:authorize`
- Added proper navbar with user info and logout

**Role-Based UI Controls:**
```html
<!-- Add button - only ADMIN and SELLER can see -->
<div sec:authorize="hasAnyRole('ADMIN', 'SELLER')">
    <a th:href="@{/realty/add}" class="btn btn-primary">
        <i class="bi bi-plus-circle"></i> Add New Property
    </a>
</div>

<!-- ADMIN - can edit/delete everything -->
<div sec:authorize="hasRole('ADMIN')">
    <a th:href="@{/realty/edit/{id}(id=${r.id})}" class="btn btn-sm btn-warning">
        <i class="bi bi-pencil"></i> Edit
    </a>
    <a th:href="@{/realty/delete/{id}(id=${r.id})}" class="btn btn-sm btn-danger">
        <i class="bi bi-trash"></i> Delete
    </a>
</div>

<!-- SELLER - can only edit/delete THEIR OWN properties -->
<div sec:authorize="hasRole('SELLER')" th:if="${currentUser != null && r.seller != null && r.seller.id == currentUser.id}">
    <a th:href="@{/realty/edit/{id}(id=${r.id})}" class="btn btn-sm btn-warning">
        <i class="bi bi-pencil"></i> Edit
    </a>
    <a th:href="@{/realty/delete/{id}(id=${r.id})}" class="btn btn-sm btn-danger">
        <i class="bi bi-trash"></i> Delete
    </a>
</div>
```

---

### 5. **Buyer Dashboard Form Fix**

The buyer dashboard form already has proper configuration:

**Form Setup:**
```html
<form th:action="@{/request/submit}" method="post">
    <input type="hidden" name="realtyId" th:value="${property.id}">
    <div class="mb-3">
        <label class="form-label">Request Type</label>
        <select class="form-select" name="requestType" required>
            <option value="VISIT">Schedule a Visit</option>
            <option value="PURCHASE">Purchase Inquiry</option>
        </select>
    </div>
    <div class="mb-3">
        <label class="form-label">Comments (Optional)</label>
        <textarea class="form-control" name="comments" rows="3"></textarea>
    </div>
    <button type="submit" class="btn btn-primary">Submit Request</button>
</form>
```

**Controller:**
```java
@PostMapping("/request/submit")
public String submitRequest(@RequestParam Long realtyId,
                           @RequestParam String requestType,
                           @RequestParam(required = false) String comments,
                           @AuthenticationPrincipal UserDetails userDetails) {
    // Create request with PENDING status
    requestService.createRequest(realty, buyer, requestType, comments);
    
    // Redirect to avoid form resubmission
    return "redirect:/buyer/dashboard?success=true";
}
```

**Why it works:**
- ✅ Uses `th:action` which automatically adds CSRF token
- ✅ Uses POST method
- ✅ Redirects after POST (PRG pattern - Post-Redirect-Get)
- ✅ Status is set to PENDING in entity constructor
- ✅ Success message shown via URL parameter

---

## 📋 Required Maven Dependency

**IMPORTANT:** Add this to your `pom.xml` if not already present:

```xml
<dependency>
    <groupId>org.thymeleaf.extras</groupId>
    <artifactId>thymeleaf-extras-springsecurity6</artifactId>
</dependency>
```

This dependency enables `sec:authorize` in Thymeleaf templates.

---

## 🎨 UI Summary

### **Property List Page (realty-list.html)**

**ADMIN sees:**
- ✅ "Add New Property" button
- ✅ Edit button on ALL properties
- ✅ Delete button on ALL properties

**SELLER sees:**
- ✅ "Add New Property" button
- ✅ Edit button ONLY on their own properties
- ✅ Delete button ONLY on their own properties

**BUYER sees:**
- ❌ No "Add New Property" button
- ❌ No Edit buttons
- ❌ No Delete buttons
- ✅ Can only view properties

### **Buyer Dashboard (buyer-dashboard.html)**

**BUYER sees:**
- ✅ All available properties in cards
- ✅ "Send Request" button on each property
- ✅ Modal form to submit visit/purchase request
- ✅ Table showing their submitted requests with status
- ✅ Success message after submitting request

---

## 🔐 Security Flow

### **Property Creation Flow:**
1. SELLER clicks "Add New Property"
2. Fills form and submits
3. System automatically sets `seller_id` to current user's ID
4. Property saved with seller ownership

### **Property Edit Flow:**
1. User clicks "Edit" on a property
2. System checks:
   - If ADMIN → allow edit
   - If SELLER → check if `property.seller.id == currentUser.id`
     - If yes → allow edit
     - If no → throw "Access denied" error
3. Edit form shown only if authorized

### **Property Delete Flow:**
1. User clicks "Delete" on a property
2. System checks same as Edit flow
3. Delete only if authorized

### **Request Flow:**
1. BUYER clicks "Send Request" on property
2. Modal opens with form
3. BUYER fills request type (VISIT/PURCHASE) and comments
4. Form submits with CSRF token
5. System creates request with:
   - `status = PENDING`
   - `buyer_id = current user ID`
   - `realty_id = selected property ID`
6. Redirects to `/buyer/dashboard?success=true`
7. Dashboard shows success message
8. Request appears in "My Requests" table

---

## ✅ Testing Checklist

### **As ADMIN:**
- [ ] Login as ADMIN
- [ ] Navigate to `/realty`
- [ ] Verify "Add New Property" button visible
- [ ] Verify Edit/Delete buttons visible on ALL properties
- [ ] Click Edit on any property → should work
- [ ] Click Delete on any property → should work

### **As SELLER:**
- [ ] Login as SELLER
- [ ] Navigate to `/realty`
- [ ] Verify "Add New Property" button visible
- [ ] Add a new property
- [ ] Verify Edit/Delete buttons ONLY visible on YOUR properties
- [ ] Click Edit on your property → should work
- [ ] Try to manually navigate to `/realty/edit/{id}` for someone else's property → should get "Access denied"

### **As BUYER:**
- [ ] Login as BUYER
- [ ] Navigate to `/buyer/dashboard`
- [ ] Verify all properties shown
- [ ] Verify "Send Request" button visible on each property
- [ ] Click "Send Request"
- [ ] Fill form and submit
- [ ] Verify redirect to dashboard with success message
- [ ] Verify request appears in "My Requests" with PENDING status
- [ ] Try to navigate to `/realty` → should get access denied

---

## 🐛 Troubleshooting

### **Issue: sec:authorize not working**
**Solution:** Make sure you have this dependency in pom.xml:
```xml
<dependency>
    <groupId>org.thymeleaf.extras</groupId>
    <artifactId>thymeleaf-extras-springsecurity6</artifactId>
</dependency>
```
And namespace in HTML:
```html
<html xmlns:th="http://www.thymeleaf.org" 
      xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
```

### **Issue: SELLER can't see edit/delete buttons on their own properties**
**Solution:** Check that:
1. Property has `seller_id` set in database
2. `currentUser` is passed in model from controller
3. Condition checks: `${r.seller != null && r.seller.id == currentUser.id}`

### **Issue: Form submission reloads page**
**Solution:** 
- Use `th:action` instead of `action` (adds CSRF token automatically)
- Controller should redirect with `return "redirect:/buyer/dashboard?success=true"`
- Never return template name directly after POST

### **Issue: REQUEST_ID column not found**
**Solution:** Entity should have:
```java
@Column(name = "REQUEST_ID")
private Long id;
```

---

## 📊 Database Requirements

Your database should have:

```sql
-- DEMO_USERS table with ROLE column
ALTER TABLE DEMO_USERS ADD ROLE VARCHAR2(20);

-- REALTY table with SELLER_ID foreign key
ALTER TABLE REALTY ADD SELLER_ID NUMBER;
ALTER TABLE REALTY ADD CONSTRAINT FK_REALTY_SELLER 
    FOREIGN KEY (SELLER_ID) REFERENCES DEMO_USERS(USER_ID);

-- REALTY_REQUEST table with REQUEST_ID as primary key
CREATE TABLE REALTY_REQUEST (
    REQUEST_ID NUMBER PRIMARY KEY,
    REALTY_ID NUMBER NOT NULL,
    BUYER_ID NUMBER NOT NULL,
    STATUS VARCHAR2(20) DEFAULT 'PENDING' NOT NULL,
    REQUEST_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    REQUEST_TYPE VARCHAR2(20),
    COMMENTS VARCHAR2(500)
);
```

---

## 🎉 Summary of Fixes

✅ **Security Rules** - Proper role-based URL access in SecurityConfig  
✅ **CSRF Enabled** - Forms work with CSRF protection  
✅ **Seller Ownership** - Properties tracked by seller, edit/delete restricted  
✅ **Role-Based UI** - Buttons show/hide based on user role and ownership  
✅ **Bootstrap Cards** - Modern UI for property listings  
✅ **Request System** - Buyer can send requests without page reload  
✅ **REQUEST_ID** - Correct column name in RealtyRequest entity  

---

**All fixes applied successfully!** 🚀
