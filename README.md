# CongePlus

> A digital leave management platform designed to simplify, automate, and track employee leave requests.

##  Overview

**CongePlus** is a leave management application developed with **Spring Boot** that allows organizations to manage employee leave requests through a centralized platform.

The application aims to replace manual leave management processes with a structured and automated workflow.

Employees can submit leave requests, while managers can review, approve, or reject them. The approval process is orchestrated using **Camunda BPM**, allowing the business workflow to be modeled and automated.

---

##  Features

-  Secure authentication with JWT
-  User and role management
-  Leave request creation
-  Leave request tracking
-  Leave approval and rejection
-  Automated approval workflow with Camunda BPM
-  Leave status management
-  Email notifications
-  MySQL database persistence
-  RESTful API
-  Environment-based configuration for sensitive information

---

## Architecture

The application follows a layered architecture based on Spring Boot principles.

```text
┌──────────────────────────────┐
│          Client              │
│      Web  Application        |
└──────────────┬───────────────┘
               │
               ▼
┌──────────────────────────────┐
│        REST Controllers      │
└──────────────┬───────────────┘
               │
               ▼
┌──────────────────────────────┐
│         Services             │
│     Business Logic           │
└──────────────┬───────────────┘
               │
       ┌───────┴────────┐
       ▼                ▼
┌──────────────┐  ┌──────────────┐
│ Spring Data  │  │   Camunda    │
│     JPA      │  │     BPM      │
└──────┬───────┘  └──────────────┘
       │
       ▼
┌──────────────────────────────┐
│           MySQL              │
└──────────────────────────────┘

##  Configuration

Before running the application, you need to configure the database, JWT, Camunda, and email settings.

### 1. Replace `application.properties`

Navigate to:

```text
src/main/resources/application.properties