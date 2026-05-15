# TaskFlow - Project Management & Team Collaboration Platform

A comprehensive full-stack SaaS-based project management and team collaboration platform built with Java Spring Boot, React.js, Tailwind CSS, and MongoDB Atlas. TaskFlow functions like a simplified version of Jira or Trello with strict role-based access control and multi-organization support.

## 🚀 Features

### Core Features
- **Multi-Organization SaaS Architecture** - Different companies can use the system independently
- **Strict Role-Based Access Control (RBAC)** - Hierarchical user permissions
- **JWT Authentication & Security** - Secure API endpoints with Spring Security
- **Real-time Task Management** - Create, assign, and track tasks
- **Kanban Board** - Drag-and-drop task management interface
- **Project Management** - Organize tasks into projects with deadlines
- **Team Collaboration** - Comments, mentions, and activity tracking
- **Job Posting System** - Internal recruitment and job management
- **Responsive Dashboard** - Role-specific dashboards with analytics

### User Roles & Permissions
1. **SUPER_ADMIN**
   - Complete platform control
   - Create organizations
   - Create ORGANIZATION_ADMIN accounts
   - Activate/deactivate organizations
   - View all organizations
   - Manage subscriptions and analytics

2. **ORGANIZATION_ADMIN**
   - Manage own organization
   - Create EMPLOYEE and MANAGER accounts
   - Create departments
   - Add/remove employees
   - View organization reports

3. **MANAGER / TEAM_LEAD**
   - Create projects
   - Assign tasks
   - Manage team workflow
   - Post jobs
   - View employee performance

4. **EMPLOYEE**
   - View and update assigned tasks
   - Comment on tasks
   - Upload files
   - View personal dashboard

## 🛠 Technology Stack

### Backend
- **Java 17** - Programming language
- **Spring Boot 3.2.0** - Application framework
- **Spring Security** - Authentication and authorization
- **JWT** - Token-based authentication
- **Spring Data MongoDB** - Database integration
- **MongoDB Atlas** - Cloud database
- **Maven** - Build tool

### Frontend
- **React 18** - UI framework
- **React Router DOM** - Client-side routing
- **Tailwind CSS** - Utility-first CSS framework
- **Axios** - HTTP client
- **React Hook Form** - Form handling
- **React Beautiful DND** - Drag and drop
- **Recharts** - Data visualization
- **Heroicons** - Icon library

## 📋 Project Structure

```
TaskFlow/
├── backend/
│   ├── src/main/java/com/taskflow/
│   │   ├── controller/     # REST API controllers
│   │   ├── service/        # Business logic
│   │   ├── repository/     # Data access layer
│   │   ├── entity/        # MongoDB entities
│   │   ├── dto/           # Data transfer objects
│   │   ├── model/         # Enums and models
│   │   ├── security/      # JWT and security
│   │   └── config/        # Configuration
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/    # Reusable UI components
│   │   ├── contexts/      # React contexts
│   │   ├── pages/         # Page components
│   │   ├── hooks/         # Custom hooks
│   │   └── utils/         # Utility functions
│   ├── package.json
│   └── tailwind.config.js
└── README.md
```

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Node.js 16 or higher
- MongoDB Atlas account
- Maven 3.6 or higher

### 1. Clone the Repository
```bash
git clone <repository-url>
cd TaskFlow
```

### 2. Backend Setup

#### Configure MongoDB Atlas
1. Create a MongoDB Atlas cluster
2. Get your connection string
3. Update `application.properties`:

```properties
# MongoDB Atlas Configuration
spring.data.mongodb.uri=mongodb+srv://username:password@your-cluster.mongodb.net/taskflow?retryWrites=true&w=majority

# JWT Configuration
jwt.secret=your-secret-key-here
jwt.expiration=86400000
```

#### Run Backend
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 3. Frontend Setup

#### Install Dependencies
```bash
cd frontend
npm install
```

#### Run Frontend
```bash
npm start
```

The frontend will start on `http://localhost:3000`

## 🔐 Authentication

### Default Demo Accounts
Use these accounts to explore the system:

- **Super Admin**: `admin / admin123`
- **Organization Admin**: `orgadmin / orgadmin123`
- **Manager**: `manager / manager123`
- **Employee**: `employee / employee123`

### JWT Authentication
- Login endpoint: `POST /api/auth/login`
- Token format: `Bearer <jwt-token>`
- Token expiration: 24 hours

## 📊 Database Schema

### Collections

#### Users
```javascript
{
  "_id": "string",
  "username": "string",
  "email": "string",
  "password": "hashed",
  "firstName": "string",
  "lastName": "string",
  "organizationId": "string",
  "departmentId": "string",
  "role": "SUPER_ADMIN|ORGANIZATION_ADMIN|MANAGER|TEAM_LEAD|EMPLOYEE",
  "active": "boolean",
  "createdAt": "date",
  "updatedAt": "date"
}
```

#### Organizations
```javascript
{
  "_id": "string",
  "name": "string",
  "description": "string",
  "industry": "string",
  "size": "string",
  "active": "boolean",
  "subscriptionPlan": "string",
  "createdAt": "date",
  "updatedAt": "date"
}
```

#### Projects
```javascript
{
  "_id": "string",
  "name": "string",
  "description": "string",
  "organizationId": "string",
  "departmentId": "string",
  "managerId": "string",
  "status": "string",
  "priority": "LOW|MEDIUM|HIGH|URGENT",
  "startDate": "date",
  "endDate": "date",
  "progress": "number",
  "active": "boolean",
  "createdAt": "date",
  "updatedAt": "date"
}
```

#### Tasks
```javascript
{
  "_id": "string",
  "title": "string",
  "description": "string",
  "projectId": "string",
  "organizationId": "string",
  "assigneeId": "string",
  "reporterId": "string",
  "status": "TODO|IN_PROGRESS|COMPLETED",
  "priority": "LOW|MEDIUM|HIGH|URGENT",
  "dueDate": "date",
  "estimatedHours": "number",
  "actualHours": "number",
  "progress": "number",
  "createdAt": "date",
  "updatedAt": "date"
}
```

## 🔌 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `GET /api/auth/me` - Get current user
- `GET /api/auth/check-username` - Check username availability
- `GET /api/auth/check-email` - Check email availability

### Organizations
- `GET /api/organizations` - Get all organizations (Super Admin)
- `POST /api/organizations` - Create organization (Super Admin)
- `GET /api/organizations/{id}` - Get organization by ID
- `PUT /api/organizations/{id}` - Update organization
- `DELETE /api/organizations/{id}` - Delete organization (Super Admin)

### Users
- `GET /api/users/organization/{orgId}` - Get users by organization
- `POST /api/users` - Create user
- `GET /api/users/{id}` - Get user by ID
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### Projects
- `GET /api/projects/organization/{orgId}` - Get projects by organization
- `POST /api/projects` - Create project
- `GET /api/projects/{id}` - Get project by ID
- `PUT /api/projects/{id}` - Update project
- `DELETE /api/projects/{id}` - Delete project

### Tasks
- `GET /api/tasks/organization/{orgId}` - Get tasks by organization
- `GET /api/tasks/project/{projectId}` - Get tasks by project
- `POST /api/tasks` - Create task
- `GET /api/tasks/{id}` - Get task by ID
- `PUT /api/tasks/{id}` - Update task
- `DELETE /api/tasks/{id}` - Delete task

### Jobs
- `GET /api/jobs/active` - Get active jobs
- `POST /api/jobs` - Create job
- `GET /api/jobs/{id}` - Get job by ID
- `PUT /api/jobs/{id}` - Update job
- `DELETE /api/jobs/{id}` - Delete job

## 🎯 Key Features Implementation

### Role-Based Access Control
- Implemented using Spring Security with `@PreAuthorize` annotations
- Frontend route protection with `ProtectedRoute` and `RoleBasedRoute` components
- Organization-level data isolation

### JWT Security
- Stateless authentication with JWT tokens
- Token validation and refresh
- Secure password hashing with BCrypt

### Multi-Tenant Architecture
- Organization-based data segregation
- Tenant-specific user management
- Cross-organization access prevention

### Kanban Board
- Drag-and-drop task management
- Real-time status updates
- Visual task organization

## 🧪 Testing

### Backend Tests
```bash
cd backend
mvn test
```

### Frontend Tests
```bash
cd frontend
npm test
```

## 🚀 Deployment

### Backend Deployment (Heroku)
1. Create a Heroku app
2. Set environment variables:
   - `MONGODB_URI`
   - `JWT_SECRET`
3. Deploy:
```bash
mvn clean package
heroku deploy:jar
```

### Frontend Deployment (Netlify/Vercel)
1. Build the application:
```bash
npm run build
```
2. Deploy the `build` folder to your hosting provider

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🙋‍♂️ Support

For support and questions, please open an issue in the repository.

## 🎉 Acknowledgments

- Spring Boot team for the excellent framework
- React team for the powerful UI library
- Tailwind CSS for the utility-first CSS framework
- MongoDB Atlas for the cloud database solution
