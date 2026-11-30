# TrackEase – Courier Tracking System

A full-stack courier tracking application developed using **Java 23, Spring Boot, Spring Security, MySQL, HTML, CSS, and JavaScript**.

## Technology Stack

- Java 23 (development environment)
- Spring Boot
- Spring Security
- Maven
- MySQL 8+
- HTML5, CSS3, JavaScript

## Features

- Shipment creation and tracking
- Unique tracking numbers
- Shipment status management
- GPS location updates
- Shipment location history
- Map-based tracking interface
- Admin account initialization
- Delivery personnel account initialization
- Authentication and password hashing

## Requirements

- JDK 23
- Maven 3.9+
- MySQL 8+

## Run Locally

### 1. Clone the repository

```bash
git clone https://github.com/keerthimb06/TrackEase.git
cd TrackEase
```

### 2. Configure database environment variables

```text
DB_URL=jdbc:mysql://localhost:3306/trackease?createDatabaseIfNotExist=true
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
```

### 3. Configure initial admin and delivery accounts

Set these environment variables in your run configuration:

```text
TRACKEASE_ADMIN_USERNAME=your_admin_username
TRACKEASE_ADMIN_EMAIL=your_admin_email
TRACKEASE_ADMIN_PASSWORD=your_strong_password

TRACKEASE_DELIVERY_USERNAME=your