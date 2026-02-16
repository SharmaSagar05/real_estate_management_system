# Real Estate Management System - Role-Based Enhancement

## 🎯 Overview

This document outlines the comprehensive enhancement of the Spring Boot Real Estate Management System with role-based access control, request management, and modern Bootstrap UI.

---

## ✅ Features Implemented

### 1. **Role-Based Access Control**
- Three user roles: `ADMIN`, `SELLER`, `BUYER`
- Role selection during user registration
- Role-based authentication and authorization
- Dynamic dashboard redirection based on role

### 2. **Database Schema Updates**
- Added `ROLE` column to `DEMO_USERS` table
- Added `SELLER_ID` foreign key to `REALTY` table
- Created new `REALTY_REQUEST` table for property requests

### 3. **Request Management System**
- Buyers can send visit/purchase requests for properties
- Sellers can approve/reject requests for their properties
- Admins can view and manage all requests
- Status tracking: `PENDING`, `APPROVED`, `REJECTED`

### 4. **Role-Specific Dashboards**
- **Admin Dashboard**: View all properties, users, and requests
- **Seller Dashboard**: Manage owned properties and requests
- **Buyer Dashboard**: Browse properties and track submitted requests

### 5. **Modern Bootstrap UI**
- Responsive design with Bootstrap 5
- Modern gradient themes for each role
- Bootstrap Icons integration
- Clean and intuitive user interface

---

## 📁 Project Structure

### **Backend Changes**

#### **Entities**
1. **User.java** (`com.example.reality_assignment.entity`)
   - Added `Role` enum (ADMIN, SELLER, BUYER)
   - Added `role` field with `@Enumerated(EnumType.STRING)`
   - Updated getters/setters

2. **Realty.java** (`com.example.realty_assignment.entity`)
   - Added `seller` field with `@ManyToOne` relationship
   - Foreign key: `SELLER_ID` → `DEMO_USERS(USER_ID)`

3. **RealtyRequest.java** (NEW)
   - Request management entity
   - Fields: `id`, `realty`, `buyer`, `status`, `requestDate`, `requestType`, `comments`
   - Status enum: `PENDING`, `APPROVED`, `REJECTED`

#### **Repositories**
1. **UserRepository.java** - Existing, no changes needed
2. **RealtyRequestRepository.java** (NEW)
   - Custom queries for buyer, seller, and admin views
   - Order by request date descending

#### **Services**
1. **RealtyRequestService.java** (NEW)
   - Create, approve, reject requests
   - Retrieve requests by buyer/seller
   - Get all requests for admin

#### **Controllers**
1. **UserController.java** - Updated for role selection
2. **AdminDashboardController.java** (NEW)
3. **SellerDashboardController.java** (NEW)
4. **BuyerDashboardController.java** (NEW)
5. **RealtyRequestController.java** (NEW)

#### **Security Configuration**
- **SecurityConfig.java** - Updated with role-based authorization:
  ```java
  /admin/**  → hasRole("ADMIN")
  /seller/** → hasRole("SELLER")
  /buyer/**  → hasRole("BUYER")
  ```
- Role-based redirect after login
- Access denied handling

---

### **Frontend Changes**

#### **Updated Templates**
1. **login.html**
   - Bootstrap 5 styling
   - Gradient background
   - Responsive card layout

2. **register.html**
   - Role selection dropdown
   - Role descriptions
   - Bootstrap form controls

3. **home.html**
   - Role-based navigation
   - Links to appropriate dashboard

#### **New Templates**
1. **admin-dashboard.html**
   - Statistics cards (users, properties, requests)
   - All requests table with approve/reject buttons
   - Bootstrap icons

2. **seller-dashboard.html**
   - My properties listing
   - Requests for my properties
   - Approve/reject functionality

3. **buyer-dashboard.html**
   - Browse available properties
   - Send requests (visit/purchase)
   - Track submitted requests
   - Bootstrap modals for request forms

---

## 🗄️ Database Migration

Run the SQL script: `database_migration.sql`

### Key Changes:
1. **ALTER TABLE DEMO_USERS**
   ```sql
   ALTER TABLE DEMO_USERS ADD ROLE VARCHAR2(20) DEFAULT 'BUYER' NOT NULL;
   ALTER TABLE DEMO_USERS ADD CONSTRAINT CHK_USER_ROLE 
       CHECK (ROLE IN ('ADMIN', 'SELLER', 'BUYER'));
   ```

2. **ALTER TABLE REALTY**
   ```sql
   ALTER TABLE REALTY ADD SELLER_ID NUMBER;
   ALTER TABLE REALTY ADD CONSTRAINT FK_REALTY_SELLER 
       FOREIGN KEY (SELLER_ID) REFERENCES DEMO_USERS(USER_ID);
   ```

3. **CREATE TABLE REALTY_REQUEST**
   ```sql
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

## 🚀 How to Run

### 1. **Database Setup**
```bash
# Connect to Oracle database
sqlplus username/password@database

# Run migration script
@database_migration.sql
```

### 2. **Build the Application**
```bash
mvn clean install
```

### 3. **Run the Application**
```bash
mvn spring-boot:run
```

### 4. **Access the Application**
- URL: `http://localhost:8080/custom-login`
- Register with different roles to test functionality

---

## 👥 User Roles & Permissions

### **ADMIN**
✅ View all properties  
✅ View all users  
✅ Approve/reject all requests  
✅ Full system access  
🔗 Dashboard: `/admin/dashboard`

### **SELLER**
✅ Add/edit own properties  
✅ View requests for own properties  
✅ Approve/reject property requests  
❌ Cannot view other sellers' properties  
🔗 Dashboard: `/seller/dashboard`

### **BUYER**
✅ Browse all available properties  
✅ Send visit/purchase requests  
✅ Track request status  
❌ Cannot add properties  
🔗 Dashboard: `/buyer/dashboard`

---

## 🎨 UI Theme

### **Color Schemes**
- **Login/Register**: Purple gradient (`#667eea` → `#764ba2`)
- **Admin Dashboard**: Blue theme
- **Seller Dashboard**: Green theme (`#28a745` → `#20c997`)
- **Buyer Dashboard**: Cyan theme (`#17a2b8` → `#138496`)

### **Bootstrap Components Used**
- Cards
- Tables
- Modals
- Badges
- Buttons
- Forms
- Alerts
- Bootstrap Icons

---

## 📝 API Endpoints

### **Authentication**
- `GET  /custom-login` - Login page
- `POST /process-login` - Login processing
- `GET  /register` - Registration page
- `POST /register` - User registration
- `GET  /custom-logout` - Logout

### **Dashboards**
- `GET /admin/dashboard` - Admin dashboard (ADMIN only)
- `GET /seller/dashboard` - Seller dashboard (SELLER only)
- `GET /buyer/dashboard` - Buyer dashboard (BUYER only)

### **Request Management**
- `POST /request/submit` - Submit new request (BUYER)
- `POST /request/approve/{id}` - Approve request (ADMIN/SELLER)
- `POST /request/reject/{id}` - Reject request (ADMIN/SELLER)

---

## 🔒 Security Features

1. **Password Encryption**: BCrypt hashing
2. **Role-Based Access**: Spring Security configuration
3. **CSRF Protection**: Disabled for development (enable in production)
4. **Session Management**: Invalidate on logout
5. **Access Denied Handling**: Custom error page

---

## 🧪 Testing Checklist

### **Registration & Login**
- [ ] Register as ADMIN, SELLER, BUYER
- [ ] Verify role selection saves correctly
- [ ] Test login with each role
- [ ] Verify redirect to correct dashboard

### **Admin Functionality**
- [ ] View all requests
- [ ] Approve/reject requests
- [ ] View statistics

### **Seller Functionality**
- [ ] View own properties only
- [ ] View requests for own properties
- [ ] Approve/reject requests

### **Buyer Functionality**
- [ ] Browse all properties
- [ ] Submit visit requests
- [ ] Submit purchase requests
- [ ] Track request status

### **Security**
- [ ] Test unauthorized access (e.g., BUYER accessing `/admin/dashboard`)
- [ ] Verify access denied page shows
- [ ] Test logout functionality

---

## 📦 Dependencies

All required dependencies are already included in your project:
- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- Spring Boot Starter Security
- Spring Boot Starter Thymeleaf
- Thymeleaf Spring Security Extras
- Oracle JDBC Driver
- BCrypt Password Encoder

---

## 🐛 Troubleshooting

### Issue: Role not saving during registration
**Solution**: Ensure the form field name matches the entity field name (`role`)

### Issue: Access denied after login
**Solution**: Check that the user's role is correctly set in the database

### Issue: Thymeleaf template not found
**Solution**: Verify template files are in `src/main/resources/templates/`

### Issue: Foreign key constraint violation
**Solution**: Ensure migration script runs completely before starting the application

---

## 📚 Additional Notes

### **Backward Compatibility**
- The `ADMIN_USER` column is kept for backward compatibility
- It's automatically set based on the `ROLE` field during registration

### **Future Enhancements**
- Email notifications for request approvals
- Property image uploads
- Advanced search and filtering
- Payment integration
- Review and rating system
- Chat functionality between buyers and sellers

---

## 👨‍💻 Developer Notes

### **Important Files Modified**
1. `User.java` - Added role enum and field
2. `Realty.java` - Added seller relationship
3. `SecurityConfig.java` - Updated authorization rules
4. `UserController.java` - Added role handling
5. All HTML templates - Bootstrap 5 integration

### **New Files Created**
1. `RealtyRequest.java`
2. `RealtyRequestRepository.java`
3. `RealtyRequestService.java`
4. `RealtyRequestController.java`
5. `AdminDashboardController.java`
6. `SellerDashboardController.java`
7. `BuyerDashboardController.java`
8. `admin-dashboard.html`
9. `seller-dashboard.html`
10. `buyer-dashboard.html`
11. `database_migration.sql`

---

## ✉️ Support

For issues or questions:
1. Check the troubleshooting section
2. Review the migration script execution
3. Verify all dependencies are correctly configured
4. Check application logs for detailed error messages

---

**Version**: 2.0  
**Last Updated**: 2025  
**Framework**: Spring Boot 3.x  
**Database**: Oracle  
**UI Framework**: Bootstrap 5.3.0  

---

**🎉 Enhancement Complete!**
