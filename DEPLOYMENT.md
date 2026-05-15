# TaskFlow Deployment Guide

This guide provides step-by-step instructions for deploying TaskFlow to production environments.

## 🏗️ Architecture Overview

TaskFlow follows a modern microservices architecture:
- **Backend**: Spring Boot REST API
- **Frontend**: React SPA
- **Database**: MongoDB Atlas (Cloud)
- **Authentication**: JWT tokens
- **Hosting**: Any cloud provider (Heroku, AWS, Azure, etc.)

## 🚀 Production Deployment Options

### Option 1: Heroku (Recommended for Beginners)

#### Backend Deployment
1. **Create Heroku App**
   ```bash
   heroku create taskflow-backend
   ```

2. **Set Environment Variables**
   ```bash
   heroku config:set MONGODB_URI="mongodb+srv://username:password@cluster.mongodb.net/taskflow"
   heroku config:set JWT_SECRET="your-production-secret-key"
   heroku config:set SPRING_PROFILES_ACTIVE=production
   ```

3. **Create Procfile**
   Create `backend/Procfile`:
   ```
   web: java -jar target/taskflow-backend-1.0.0.jar
   ```

4. **Deploy**
   ```bash
   cd backend
   mvn clean package -DskipTests
   heroku deploy:jar target/taskflow-backend-1.0.0.jar
   ```

#### Frontend Deployment
1. **Create Netlify Site**
   - Sign up at netlify.com
   - Connect your GitHub repository

2. **Configure Build Settings**
   - Build command: `cd frontend && npm run build`
   - Publish directory: `frontend/build`

3. **Environment Variables**
   - Add `REACT_APP_API_URL=https://taskflow-backend.herokuapp.com`

### Option 2: AWS (Enterprise Grade)

#### Backend on AWS EC2
1. **Launch EC2 Instance**
   - Ubuntu 20.04 LTS
   - t3.medium or larger
   - Security Group: Open ports 80, 443, 22

2. **Install Dependencies**
   ```bash
   sudo apt update
   sudo apt install openjdk-17-jdk maven nginx
   ```

3. **Deploy Application**
   ```bash
   git clone <your-repo>
   cd TaskFlow/backend
   mvn clean package -DskipTests
   java -jar target/taskflow-backend-1.0.0.jar
   ```

4. **Configure Nginx Reverse Proxy**
   ```nginx
   server {
       listen 80;
       server_name your-domain.com;
       
       location /api/ {
           proxy_pass http://localhost:8080;
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
       }
       
       location / {
           proxy_pass http://localhost:3000;
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
       }
   }
   ```

#### Frontend on AWS S3 + CloudFront
1. **Build and Deploy to S3**
   ```bash
   cd frontend
   npm run build
   aws s3 sync build/ s3://your-bucket-name --delete
   ```

2. **Configure CloudFront**
   - Create distribution pointing to S3 bucket
   - Configure custom domain and SSL

### Option 3: Docker Deployment

#### Create Dockerfile for Backend
```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app
COPY target/taskflow-backend-1.0.0.jar app.jar
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### Create Dockerfile for Frontend
```dockerfile
FROM node:16-alpine as build

WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/build /usr/share/nginx/html
COPY nginx.conf /etc/nginx/nginx.conf
EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
```

#### Docker Compose
```yaml
version: '3.8'
services:
  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      - MONGODB_URI=${MONGODB_URI}
      - JWT_SECRET=${JWT_SECRET}
  
  frontend:
    build: ./frontend
    ports:
      - "80:80"
    depends_on:
      - backend
```

## 🔧 Environment Configuration

### Production Environment Variables

#### Backend (.env)
```properties
# Database
MONGODB_URI=mongodb+srv://username:password@cluster.mongodb.net/taskflow

# Security
JWT_SECRET=your-super-secure-production-secret-key
JWT_EXPIRATION=86400000

# Server
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=production

# CORS
ALLOWED_ORIGINS=https://yourdomain.com,https://www.yourdomain.com
```

#### Frontend (.env)
```properties
REACT_APP_API_URL=https://api.yourdomain.com
REACT_APP_ENVIRONMENT=production
```

## 🔒 Security Considerations

### 1. Database Security
- Use MongoDB Atlas with IP whitelisting
- Enable SSL/TLS connections
- Use strong authentication

### 2. API Security
- Enable HTTPS only
- Implement rate limiting
- Use environment variables for secrets
- Enable CORS only for trusted domains

### 3. Frontend Security
- Set proper CSP headers
- Enable HTTPS redirects
- Use secure cookies if needed

## 📊 Monitoring and Logging

### Application Monitoring
1. **Spring Boot Actuator**
   ```properties
   management.endpoints.web.exposure.include=health,info,metrics
   management.endpoint.health.show-details=when-authorized
   ```

2. **Log Management**
   ```xml
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-logging</artifactId>
   </dependency>
   ```

### Error Tracking
- Consider Sentry for error monitoring
- Set up log aggregation with ELK stack
- Monitor application performance with APM tools

## 🔄 CI/CD Pipeline

### GitHub Actions Example
```yaml
name: Deploy TaskFlow

on:
  push:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 17
        uses: actions/setup-java@v2
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Run tests
        run: |
          cd backend
          mvn test

  deploy:
    needs: test
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Deploy to Heroku
        uses: akhileshns/heroku-deploy@v3.12.12
        with:
          heroku_api_key: ${{secrets.HEROKU_API_KEY}}
          heroku_app_name: "taskflow-backend"
          heroku_email: "your-email@example.com"
```

## 🎯 Performance Optimization

### Backend Optimization
1. **Database Indexing**
   ```java
   @Indexed
   private String organizationId;
   
   @Indexed
   private String email;
   ```

2. **Caching**
   ```java
   @EnableCaching
   @Cacheable("users")
   public User findById(String id) {
       return userRepository.findById(id);
   }
   ```

### Frontend Optimization
1. **Code Splitting**
   ```javascript
   const Dashboard = lazy(() => import('./pages/Dashboard'));
   ```

2. **Bundle Analysis**
   ```bash
   npm run build
   npm install -g webpack-bundle-analyzer
   npx webpack-bundle-analyzer build/static/js/*.js
   ```

## 🚨 Troubleshooting

### Common Issues

1. **CORS Errors**
   - Check allowed origins in backend
   - Verify API URL in frontend

2. **Database Connection**
   - Check MongoDB Atlas IP whitelist
   - Verify connection string format

3. **JWT Token Issues**
   - Check token expiration
   - Verify secret key consistency

4. **Build Failures**
   - Clear npm cache: `npm cache clean --force`
   - Delete node_modules and reinstall

### Health Checks
```bash
# Backend health
curl https://api.yourdomain.com/actuator/health

# Frontend accessibility
curl -I https://yourdomain.com
```

## 📈 Scaling Considerations

### Horizontal Scaling
- Use load balancers for multiple backend instances
- Implement session clustering if needed
- Consider CDN for static assets

### Database Scaling
- Monitor MongoDB Atlas performance
- Implement read replicas for read-heavy workloads
- Consider sharding for large datasets

## 🔄 Backup Strategy

### Database Backups
- Enable MongoDB Atlas automated backups
- Set retention period (30-90 days)
- Test backup restoration regularly

### Application Backups
- Version control for code
- Backup environment configurations
- Document deployment procedures

## 📞 Support

For deployment issues:
1. Check logs: `heroku logs --tail` or application logs
2. Verify environment variables
3. Test API endpoints individually
4. Check network connectivity and firewall rules

Remember to test thoroughly in staging before production deployment!
