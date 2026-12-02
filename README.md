# Scribbler — Full-Stack Content Management Platform

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-RBAC-6DB33F?style=for-the-badge&logo=spring-security&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Neon-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Multi--Stage-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![CI/CD](https://img.shields.io/badge/GitHub_Actions-CI%2FCD-2088FF?style=for-the-badge&logo=github-actions&logoColor=white)

**Live Demo:** [https://your-scribbler-app.onrender.com](https://your-scribbler-app.onrender.com) *(Free-tier cold start may take ~30s on first visit)*

Scribbler is a production-ready, full-stack Java Spring Boot Content Management System engineered with Role-Based Access Control (RBAC), cloud-native persistence, rich-text publishing, and automated CI/CD.

## Cloud Architecture

```text
+-------------------+        HTTPS        +------------------------------------------+
|   Client Browser  | <-----------------> |     Render Container (Docker / JRE 17)   |
|  Thymeleaf + CSS  |                     |                                          |
|  CKEditor 5 + JS  |                     |  [Spring Security Filter Chain (RBAC)]   |
+-------------------+                     |                   |                      |
                                          |          [MVC Controllers]               |
                                          |                   |                      |
                                          |       [Service Layer + BCrypt]           |
                                          |          /                \              |
                                          |  [Spring Data JPA]   [AWS S3 SDK v2]     |
                                          +----------|-----------------|-------------+
                                                     |                 |
                                            SSL/JDBC |                 | S3 API
                                                     v                 v
                                          +------------------+  +--------------------+
                                          | Neon PostgreSQL  |  |  Supabase Storage  |
                                          | (Managed Cloud)  |  | (Persistent Media) |
                                          +------------------+  +--------------------+