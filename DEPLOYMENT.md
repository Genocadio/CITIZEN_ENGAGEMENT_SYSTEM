# CES Backend Deployment Guide

This document provides comprehensive deployment instructions for the Citizen Engagement System (CES) backend using Docker and Docker Compose.

## 🚀 Current Production Deployment

### Deployment Details
- **Platform**: Digital Ocean
- **Domain**: `api.nexxserve.tech`
- **Admin Panel**: `api.nexxserve.tech/admin`
- **Portainer**: `api.nexxserve.tech:9000`
- **HTTPS**: Configured with Nginx reverse proxy
- **Container Management**: Docker Compose

## 📋 Prerequisites

### System Requirements
- **OS**: Ubuntu 20.04+ / CentOS 8+ / Debian 11+
- **RAM**: Minimum 2GB, Recommended 4GB+
- **Storage**: Minimum 20GB, Recommended 50GB+
- **Docker**: Version 20.10+
- **Docker Compose**: Version 2.0+

### Required Software
```bash
# Update system packages
sudo apt update && sudo apt upgrade -y

# Install Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Install Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose

# Add user to docker group
sudo usermod -aG docker $USER
```

## 🐳 Docker Configuration

### Dockerfile
The system uses a multi-stage Docker build for optimization:

```dockerfile
# Build stage
FROM openjdk:17-jdk-slim AS build
WORKDIR /app
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./
RUN ./gradlew dependencies
COPY src src
RUN ./gradlew build -x test

# Runtime stage
FROM openjdk:17-jre-slim
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Docker Compose Configuration

#### Development (docker-compose.yml)
```yaml
version: '3.8'

services:
  ces-backend:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SPRING_DATASOURCE_URL=jdbc:h2:mem:cesdb
      - SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.h2.Driver
      - SPRING_DATASOURCE_USERNAME=sa
      - SPRING_DATASOURCE_PASSWORD=password
      - SPRING_H2_CONSOLE_ENABLED=true
    volumes:
      - ./logs:/app/logs
    restart: unless-stopped

  portainer:
    image: portainer/portainer-ce:latest
    ports:
      - "9000:9000"
    volumes:
      - /var/run/docker.sock:/var/run/docker.sock
      - portainer_data:/data
    restart: unless-stopped

volumes:
  portainer_data:
```

#### Production (docker-compose-prod.yml)
```yaml
version: '3.8'

services:
  ces-backend:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=production
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/cesdb
      - SPRING_DATASOURCE_USERNAME=cesuser
      - SPRING_DATASOURCE_PASSWORD=cespassword
      - SPRING_JPA_HIBERNATE_DDL_AUTO=validate
      - SPRING_JPA_PROPERTIES_HIBERNATE_DIALECT=org.hibernate.dialect.PostgreSQLDialect
    volumes:
      - ./logs:/app/logs
      - ./uploads:/app/uploads
    depends_on:
      - postgres
    restart: unless-stopped

  postgres:
    image: postgres:15-alpine
    environment:
      - POSTGRES_DB=cesdb
      - POSTGRES_USER=cesuser
      - POSTGRES_PASSWORD=cespassword
    volumes:
      - postgres_data:/var/lib/postgresql/data
    restart: unless-stopped

  nginx:
    image: nginx:alpine
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
      - ./nginx/ssl:/etc/nginx/ssl
      - ./nginx/sites-enabled:/etc/nginx/sites-enabled
    depends_on:
      - ces-backend
    restart: unless-stopped

  portainer:
    image: portainer/portainer-ce:latest
    ports:
      - "9000:9000"
    volumes:
      - /var/run/docker.sock:/var/run/docker.sock
      - portainer_data:/data
    restart: unless-stopped

volumes:
  postgres_data:
  portainer_data:
```

## 🔧 Environment Configuration

### Application Properties

#### application.yml (Development)
```yaml
spring:
  profiles:
    active: docker
  datasource:
    url: jdbc:h2:mem:cesdb
    driver-class-name: org.h2.Driver
    username: sa
    password: password
  h2:
    console:
      enabled: true
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
  security:
    jwt:
      secret: your-secret-key-here
      expiration: 86400000

server:
  port: 8080

logging:
  level:
    com.genoyves.ces: DEBUG
```

#### application-production.yml
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cesdb
    username: cesuser
    password: cespassword
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
  security:
    jwt:
      secret: ${JWT_SECRET:your-production-secret-key}
      expiration: 86400000

server:
  port: 8080

logging:
  level:
    com.genoyves.ces: INFO
  file:
    name: logs/ces-application.log

email:
  host: smtp.gmail.com
  port: 587
  username: ${EMAIL_USERNAME}
  password: ${EMAIL_PASSWORD}
  properties:
    mail:
      smtp:
        auth: true
        starttls:
          enable: true
```

## 🌐 Nginx Configuration

### Main Nginx Configuration
```nginx
# /etc/nginx/nginx.conf
user nginx;
worker_processes auto;
error_log /var/log/nginx/error.log warn;
pid /var/run/nginx.pid;

events {
    worker_connections 1024;
}

http {
    include /etc/nginx/mime.types;
    default_type application/octet-stream;
    
    log_format main '$remote_addr - $remote_user [$time_local] "$request" '
                    '$status $body_bytes_sent "$http_referer" '
                    '"$http_user_agent" "$http_x_forwarded_for"';
    
    access_log /var/log/nginx/access.log main;
    
    sendfile on;
    tcp_nopush on;
    tcp_nodelay on;
    keepalive_timeout 65;
    types_hash_max_size 2048;
    
    include /etc/nginx/conf.d/*.conf;
}
```

### Site Configuration
```nginx
# /etc/nginx/sites-enabled/api.nexxserve.tech
server {
    listen 80;
    server_name api.nexxserve.tech;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name api.nexxserve.tech;
    
    ssl_certificate /etc/nginx/ssl/api.nexxserve.tech.crt;
    ssl_certificate_key /etc/nginx/ssl/api.nexxserve.tech.key;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers ECDHE-RSA-AES128-GCM-SHA256:ECDHE-RSA-AES256-GCM-SHA384;
    ssl_prefer_server_ciphers off;
    
    # Security headers
    add_header X-Frame-Options DENY;
    add_header X-Content-Type-Options nosniff;
    add_header X-XSS-Protection "1; mode=block";
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains";
    
    # API endpoints
    location /api {
        proxy_pass http://ces-backend:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # CORS headers
        add_header Access-Control-Allow-Origin *;
        add_header Access-Control-Allow-Methods "GET, POST, PUT, DELETE, OPTIONS";
        add_header Access-Control-Allow-Headers "DNT,User-Agent,X-Requested-With,If-Modified-Since,Cache-Control,Content-Type,Range,Authorization";
    }
    
    # Admin panel
    location /admin {
        proxy_pass http://ces-backend:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
    
    # Health check
    location /health {
        proxy_pass http://ces-backend:8080/actuator/health;
        access_log off;
    }
}
```

## 🚀 Deployment Steps

### 1. Initial Setup
```bash
# Clone the repository
git clone https://github.com/genoyves/ces_backend.git
cd ces_backend

# Set up environment variables
cp .env.example .env
# Edit .env file with your production values
```

### 2. SSL Certificate Setup
```bash
# Create SSL directory
sudo mkdir -p /etc/nginx/ssl

# Generate self-signed certificate (for testing)
sudo openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
    -keyout /etc/nginx/ssl/api.nexxserve.tech.key \
    -out /etc/nginx/ssl/api.nexxserve.tech.crt

# For production, use Let's Encrypt or your CA
```

### 3. Database Setup (Production)
```bash
# If using PostgreSQL
sudo docker run --name postgres-ces \
    -e POSTGRES_DB=cesdb \
    -e POSTGRES_USER=cesuser \
    -e POSTGRES_PASSWORD=cespassword \
    -v postgres_data:/var/lib/postgresql/data \
    -d postgres:15-alpine
```

### 4. Build and Deploy
```bash
# Build the application
./gradlew build -x test

# Deploy with Docker Compose
docker-compose -f docker-compose-prod.yml up -d

# Check status
docker-compose -f docker-compose-prod.yml ps
```

### 5. Verify Deployment
```bash
# Check application health
curl -k https://api.nexxserve.tech/health

# Check logs
docker-compose -f docker-compose-prod.yml logs -f ces-backend
```

## 🔒 Security Configuration

### JWT Configuration
```bash
# Generate secure JWT secret
openssl rand -base64 64

# Set in environment
export JWT_SECRET="your-generated-secret"
```

### Firewall Setup
```bash
# Allow only necessary ports
sudo ufw allow 22/tcp    # SSH
sudo ufw allow 80/tcp    # HTTP
sudo ufw allow 443/tcp   # HTTPS
sudo ufw allow 9000/tcp  # Portainer
sudo ufw enable
```

### Database Security
```bash
# Change default passwords
# Use strong, unique passwords for production
# Enable SSL connections
# Restrict network access
```

## 📊 Monitoring and Maintenance

### Health Checks
```bash
# Application health
curl https://api.nexxserve.tech/actuator/health

# Database health
docker exec postgres-ces pg_isready

# Nginx status
sudo systemctl status nginx
```

### Log Management
```bash
# View application logs
docker-compose -f docker-compose-prod.yml logs -f ces-backend

# View Nginx logs
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log

# Log rotation
sudo logrotate /etc/logrotate.d/nginx
```

### Backup Strategy
```bash
# Database backup
docker exec postgres-ces pg_dump -U cesuser cesdb > backup_$(date +%Y%m%d_%H%M%S).sql

# Application backup
tar -czf ces_backup_$(date +%Y%m%d_%H%M%S).tar.gz \
    --exclude=logs --exclude=uploads .
```

## 🔄 Update and Maintenance

### Application Updates
```bash
# Pull latest changes
git pull origin main

# Rebuild and redeploy
docker-compose -f docker-compose-prod.yml down
docker-compose -f docker-compose-prod.yml build --no-cache
docker-compose -f docker-compose-prod.yml up -d
```

### Database Migrations
```bash
# For schema changes
# Update application properties
# Restart application
docker-compose -f docker-compose-prod.yml restart ces-backend
```

### SSL Certificate Renewal
```bash
# If using Let's Encrypt
sudo certbot renew --nginx

# Restart Nginx
sudo systemctl restart nginx
```

## 🆘 Troubleshooting

### Common Issues

#### Application Won't Start
```bash
# Check logs
docker-compose -f docker-compose-prod.yml logs ces-backend

# Check port conflicts
sudo netstat -tlnp | grep :8080

# Verify environment variables
docker-compose -f docker-compose-prod.yml config
```

#### Database Connection Issues
```bash
# Check database status
docker exec postgres-ces pg_isready

# Check connection details
docker exec postgres-ces psql -U cesuser -d cesdb -c "\l"
```

#### Nginx Issues
```bash
# Check configuration
sudo nginx -t

# Check status
sudo systemctl status nginx

# Check error logs
sudo tail -f /var/log/nginx/error.log
```

### Performance Optimization
```bash
# Monitor resource usage
docker stats

# Optimize JVM settings
# Add to application.yml
spring:
  jpa:
    properties:
      hibernate:
        jdbc:
          batch_size: 20
        order_inserts: true
        order_updates: true
```

## 📚 Additional Resources

### Useful Commands
```bash
# View all containers
docker ps -a

# View container resources
docker stats

# Access container shell
docker exec -it ces-backend /bin/bash

# View container logs
docker logs -f ces-backend

# Restart specific service
docker-compose -f docker-compose-prod.yml restart ces-backend
```

### Documentation
- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Nginx Documentation](https://nginx.org/en/docs/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)

---

*This deployment guide covers the current production setup. For custom deployments or specific requirements, please refer to the development team.*
