# EasyClean 🧹

EasyClean is a web-based platform that enables users to book professional cleaning services for their homes and manage cleaning service subscriptions.
This project was developed as part of a Software Engineering course, at the University of Salerno.

## Features ✨

- On-demand cleaning service bookings
- Subscription-based cleaning plans
- Secure payment processing via Stripe
- User dashboard for managing bookingss
- Real-time booking availability

## Tech Stack 🛠️

- **Backend**: Java with Spring Boot
- **Frontend**: Javascript with Vue.js
- **Payment Processing**: Stripe API
- **Architecture**: REST API

## Project Documentation 📚

All project documentation can be found in the `Docs` directory:

- Statement Of Work (SOW)
- Requirement Analysis Document (RAD)
- System Design Document (SDD)
- Object Design Document (ODD)
- Test Documentation (in `Docs/Testing`):
  - Test Plan (TP)
  - Test Case Scenarios (TCS)
  - Test Summary Report (TSR)
  - Test Incident Report (TIR)

## Installation & Setup 🚀

### Prerequisites
- IntelliJ IDEA Ultimate Edition
- Node.js and npm
- Java Development Kit (JDK)
- Maven

### Steps

1. Install IntelliJ Ultimate Edition on your system
2. Clone the repository:
   ```bash
   git clone [repository-url]
   ```
3. Open the cloned directory with IntelliJ IDEA

4. Start the backend server:
   ```bash
   mvn spring-boot:run
   ```

5. Install frontend dependencies and start the development server:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

6. Access the application at `http://localhost:5173`

## Development 💻

### Backend 🧱
The backend is built with Spring Boot and follows a RESTful architecture. Key components include:
- User authentication and authorization
- Booking management
- Payment processing integration
- Service scheduling

### Frontend 🪟
The Vue.js frontend provides a responsive and intuitive user interface for:
- Service browsing and booking
- Account management
- Payment processing
- Booking history

## Contributing 🤝

This is a mock project for educational purposes. However, if you'd like to suggest improvements or report issues, please feel free to:
1. Fork the repository
2. Create a feature branch
3. Submit a pull request
