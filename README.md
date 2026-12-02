# Scribbler — Full-Stack Content Management Platform

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot)
![Spring Security](https://img.shields.io/badge/Spring%20Security-RBAC-6DB33F?logo=springsecurity)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Neon-4169E1?logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-Multi--Stage-2496ED?logo=docker)
![CI/CD](https://img.shields.io/badge/GitHub%20Actions-CI%2FCD-2088FF?logo=githubactions)

**Live Demo:** [https://your-scribbler-app.onrender.com](https://your-scribbler-app.onrender.com)

Scribbler is a production-deployed, full-stack Java Spring Boot Content Management System engineered with Role-Based Access Control (RBAC), persistent S3-compatible avatar storage, automated CI/CD, and containerized cloud deployment.

## Architecture

```text
[ Browser: Thymeleaf + CKEditor 5 + Light/Dark Mode ]
                         |
                    HTTPS Request
                         v
+--------------------------------------------------------+
|  Docker Container (Eclipse Temurin 17 JRE / Render)    |
|  +--------------------------------------------------+  |
|  | Spring Security Filter Chain (RBAC + BCrypt)     |  |
|  +--------------------------------------------------+  |
|                         |                              |
|  +--------------------------------------------------+  |
|  | MVC Controllers & Actuator (/actuator/health)    |  |
|  +--------------------------------------------------+  |
|                         |                              |
|  +--------------------------------------------------+  |
|  | Service Layer (SOLID + JUnit/Mockito Tested)     |  |
|  +--------------------------------------------------+  |
|          |                               |             |
|          v                               v             |
|  [ Spring Data JPA ]            [ AWS SDK v2 S3 ]      |
+----------|-------------------------------|-------------+
           v                               v
  [ Neon PostgreSQL ]            [ Supabase Storage ]