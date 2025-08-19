# AutoXpress - Used Car Portal

A comprehensive web-based platform for buying and selling used cars, built with Spring Boot, Thymeleaf, and MySQL.

## 🚗 Overview

AutoXpress is a full-featured used car marketplace that connects buyers and sellers. The platform provides a secure, user-friendly interface for listing vehicles, browsing cars, making appointments, placing bids, and managing transactions.

## ✨ Features

### 🔐 Authentication & Authorization
- **User Registration & Login** with encrypted passwords (BCrypt)
- **Role-based Access Control** (Admin/User roles)
- **Spring Security** integration for secure authentication
- **Remember Me** functionality

### 🚙 Car Management
- **List Cars for Sale** with detailed information and image uploads
- **Advanced Search & Filtering** by make, model, year, and price range
- **Car Details Pages** with seller information and contact options
- **Image Upload Support** (local file storage or URL)
- **Active/Inactive Status** management

### 👤 User Features
- **User Profiles** with contact information management
- **My Cars Dashboard** - view, edit, activate/deactivate, delete listings
- **Appointment Booking** for car viewings
- **Bidding System** for making offers on vehicles
- **Email Integration** for direct seller contact

### 👨‍💼 Admin Panel
- **User Management** - promote users to admin status
- **Car Moderation** - activate/deactivate listings
- **Appointment Management** - approve/deny viewing requests
- **Dashboard** with system statistics

### 📱 User Interface
- **Responsive Design** with Bootstrap 5
- **Modern UI/UX** with gradient themes and animations
- **Interactive Forms** with validation and file upload previews
- **Dashboard Views** for managing listings, appointments, and bids

## 🛠️ Technology Stack

### Backend
- **Java 17+**
- **Spring Boot 3.x**
- **Spring Security** for authentication
- **Spring Data JPA** for database operations
- **Hibernate** as ORM
- **MySQL** database
- **Thymeleaf** templating engine

### Frontend
- **HTML5, CSS3, JavaScript**
- **Bootstrap 5** for responsive design
- **Font Awesome** icons
- **Custom CSS** with modern gradients and animations

### Build & Deployment
- **Maven** for dependency management
- **Spring Boot DevTools** for development

## 📋 Prerequisites

- **Java Development Kit (JDK) 17 or higher**
- **MySQL Server 8.0+**
- **Maven 3.6+**
- **IDE** (IntelliJ IDEA, Eclipse, or VS Code)

## 🚀 Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd used-car-portal
```

### 2. Database Setup

#### Import the provided SQL dump (Recommended)
```bash
# Import the complete database with sample data
mysql -u root -p < database/used_car_portal.sql
```

### 3. Configure Database Connection
Update `src/main/resources/application.properties`:
```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/used_car_portal?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# File Upload Configuration
upload.dir=/path/to/your/upload/directory/

# Thymeleaf Configuration
spring.thymeleaf.cache=false
```

### 4. Create Upload Directory
```bash
# Create directory for uploaded images
mkdir -p /uploads/used-car-portal-images/
# Ensure write permissions
chmod 755 /uploads/used-car-portal-images/
```

### 5. Build and Run
```bash
# Build the application
mvn clean compile

# Run the application
mvn spring-boot:run
```

The application will be available at: `http://localhost:8080`

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/autoxpress/usedcarportal/
│   │   ├── config/
│   │   │   ├── SecurityConfig.java          # Spring Security configuration
│   │   │   └── WebConfig.java               # Web MVC configuration
│   │   ├── controller/
│   │   │   ├── AdminController.java         # Admin panel endpoints
│   │   │   ├── AuthController.java          # Login/Registration
│   │   │   ├── CarController.java           # Car CRUD operations
│   │   │   ├── HomeController.java          # Homepage and static pages
│   │   │   ├── UserController.java          # User profile management
│   │   │   └── LogoutController.java        # Logout handling
│   │   ├── model/
│   │   │   ├── User.java                    # User entity
│   │   │   ├── Car.java                     # Car entity
│   │   │   ├── Appointment.java             # Appointment entity
│   │   │   └── Bid.java                     # Bid entity
│   │   ├── repository/
│   │   │   ├── UserRepository.java          # User data access
│   │   │   ├── CarRepository.java           # Car data access
│   │   │   ├── AppointmentRepository.java   # Appointment data access
│   │   │   └── BidRepository.java           # Bid data access
│   │   ├── service/
│   │   │   ├── UserService.java             # User business logic
│   │   │   ├── CarService.java              # Car business logic
│   │   │   ├── AppointmentService.java      # Appointment business logic
│   │   │   ├── BidService.java              # Bid business logic
│   │   │   └── FileUploadService.java       # File handling
│   │   ├── util/
│   │   │   ├── ManualPasswordCreate.java    # Password encoding utility
│   │   │   └── PasswordTest.java            # Password testing utility
│   │   └── UsedCarPortalApplication.java    # Main application class
│   └── resources/
│       ├── static/
│       │   └── css/                         # Custom stylesheets
│       │       ├── index.css
│       │       ├── login.css
│       │       ├── register.css
│       │       ├── car-list.css
│       │       ├── car-details.css
│       │       ├── car-post.css
│       │       ├── car-edit.css
│       │       ├── user-profile.css
│       │       ├── admin-users.css
│       │       ├── about.css
│       │       └── contact.css
│       ├── templates/
│       │   ├── fragments/
│       │   │   └── navbar.html              # Reusable navigation
│       │   ├── index.html                   # Homepage
│       │   ├── login.html                   # Login page
│       │   ├── register.html                # Registration page
│       │   ├── car-list.html                # Car listings
│       │   ├── car-details.html             # Car detail view
│       │   ├── car-post.html                # Create car listing
│       │   ├── car-edit.html                # Edit car listing
│       │   ├── user-profile.html            # User dashboard
│       │   ├── admin-users.html             # Admin panel
│       │   ├── about.html                   # About page
│       │   └── contact.html                 # Contact page
│       ├── application.properties           # Application configuration
│       └── logback-spring.xml              # Logging configuration
├── database/
│   └── used_car_portal.sql                 # Database dump with sample data
├── docs/
│   ├── screenshots/                        # Application screenshots
│   └── api-documentation.md               # API documentation
├── .gitignore                              # Git ignore file
├── README.md                               # Project documentation
└── pom.xml                                 # Maven configuration
```

## 🗄️ Database Schema

### Users Table
- `id` (Primary Key)
- `username` (Unique)
- `password` (Encrypted)
- `email` (Unique)
- `phone`
- `role` (ROLE_USER/ROLE_ADMIN)
- `created_at`, `updated_at`

### Cars Table
- `id` (Primary Key)
- `make`, `model`, `registration_year`
- `price`
- `image_path`
- `active` (boolean)
- `user_id` (Foreign Key)
- `created_at`, `updated_at`

### Appointments Table
- `id` (Primary Key)
- `appointment_date`, `appointment_time`
- `status` (PENDING/APPROVED/DENIED)
- `car_id`, `user_id` (Foreign Keys)
- `created_at`, `updated_at`

### Bids Table
- `id` (Primary Key)
- `amount`
- `status` (PENDING/ACCEPTED/REJECTED)
- `car_id`, `bidder_id` (Foreign Keys)
- `created_at`, `updated_at`

## 🔑 Default Admin Setup

The provided SQL dump includes pre-configured admin accounts:

### Admin Account
- **Username**: `admin`
- **Password**: `admin123`
- **Email**: `admin@autoxpress.com`
- **Role**: `ROLE_ADMIN`

### Test User Accounts
- **Username**: `Silyphin` | **Password**: `password123` | **Role**: `ROLE_USER`
- **Username**: `abc` | **Password**: `password123` | **Role**: `ROLE_USER`

**Security Note**: Change these default passwords in production!

### Create Additional Admin Users
To promote an existing user to admin:
```sql
UPDATE users SET role = 'ROLE_ADMIN' WHERE username = 'your_username';
```

Or use the admin panel to promote users after logging in as admin.

## 🌐 API Endpoints

### Public Routes
- `GET /` - Homepage
- `GET /about` - About page
- `GET /contact` - Contact page
- `GET /cars` - Car listings
- `GET /cars/{id}` - Car details
- `GET /cars/filter` - Filtered car search
- `GET /login` - Login page
- `GET /register` - Registration page
- `POST /register` - User registration

### Authenticated User Routes
- `GET /user/profile` - User dashboard
- `POST /user/profile/update` - Update profile
- `GET /cars/post` - Create car listing form
- `POST /cars/post` - Submit car listing
- `GET /cars/{id}/edit` - Edit car form
- `POST /cars/{id}/edit` - Update car
- `POST /cars/{id}/delete` - Delete car
- `POST /cars/{id}/activate` - Activate car
- `POST /cars/{id}/deactivate` - Deactivate car
- `POST /cars/{id}/appointment/book` - Book appointment
- `POST /cars/{id}/bid/place` - Place bid

### Admin Routes
- `GET /admin` - Admin dashboard
- `POST /admin/user/set-admin/{id}` - Promote user to admin
- `POST /admin/car/activate/{id}` - Activate car listing
- `POST /admin/car/deactivate/{id}` - Deactivate car listing
- `POST /admin/appointment/approve/{id}` - Approve appointment
- `POST /admin/appointment/deny/{id}` - Deny appointment

## 🎨 Features in Detail

### Car Listing Management
- **Create Listings**: Users can post cars with make, model, year, price, and images
- **Edit Listings**: Modify car details and update images
- **Status Management**: Activate/deactivate listings
- **Image Upload**: Support for file uploads and external URLs

### Search & Discovery
- **Advanced Filtering**: Search by make, model, year, and price range
- **Featured Cars**: Homepage showcases selected vehicles
- **Responsive Cards**: Modern card-based layout for car listings

### Appointment System
- **Book Viewings**: Potential buyers can schedule appointments
- **Admin Approval**: Appointments require admin approval
- **Status Tracking**: Track appointment status (Pending/Approved/Denied)

### Bidding System
- **Make Offers**: Users can place bids on vehicles
- **Bid Management**: Sellers can accept/reject bids
- **Status Updates**: Real-time bid status tracking

### User Management
- **Profile System**: Users can update contact information
- **Dashboard**: Comprehensive view of cars, appointments, and bids
- **Activity Tracking**: Monitor all user interactions

## 🔧 Configuration Options

### File Upload Settings
```properties
# Maximum file size
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

# Upload directory
upload.dir=/uploads/used-car-portal-images/
```

### Security Settings
```properties
# Session timeout
server.servlet.session.timeout=30m

# Security headers
security.headers.frame-options=DENY
security.headers.content-type-options=nosniff
```

### Logging Configuration
```properties
# Application logging
logging.level.com.autoxpress.usedcarportal=DEBUG
logging.level.org.springframework.security=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

## 🚀 Deployment

### Production Configuration
1. **Update application.properties for production**:
```properties
# Production database
spring.datasource.url=jdbc:mysql://prod-server:3306/used_car_portal
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

# Disable Thymeleaf cache
spring.thymeleaf.cache=true

# Production upload directory
upload.dir=/var/uploads/used-car-portal/
```

2. **Build for production**:
```bash
mvn clean package -DskipTests
```

3. **Run with production profile**:
```bash
java -jar target/used-car-portal-1.0.0.jar --spring.profiles.active=prod
```

### Docker Deployment (Optional)
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/used-car-portal-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
```

## 🧪 Testing

### Running Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=CarServiceTest

# Generate test reports
mvn surefire-report:report
```

### Manual Testing Checklist
- [ ] User registration and login with default accounts
- [ ] Car listing creation and editing (test with provided users)
- [ ] Search and filtering functionality (test with sample cars)
- [ ] Appointment booking and management (test with sample data)
- [ ] Bidding system functionality (test with existing bids)
- [ ] Admin panel operations (login as admin user)
- [ ] File upload and image handling
- [ ] Responsive design on mobile devices

### Sample Data for Testing
The database includes:
- **5 sample users** with different roles
- **5 sample car listings** with various makes and models
- **10 sample appointments** with different statuses
- **14 sample bids** demonstrating the bidding workflow

## 🐛 Troubleshooting

### Common Issues

**Database Connection Issues**
```
Error: Could not connect to MySQL
Solution: Verify MySQL is running and credentials are correct
```

**File Upload Issues**
```
Error: Could not save uploaded file
Solution: Check upload directory permissions and disk space
```

**Image Display Issues**
```
Error: Images not displaying
Solution: Verify image paths and web resource mapping
```

**Login Issues**
```
Error: Authentication failed
Solution: Check password encoding and user roles
```

### Debug Mode
Enable debug logging in `application.properties`:
```properties
logging.level.com.autoxpress.usedcarportal=DEBUG
logging.level.org.springframework.security=DEBUG
```


## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

