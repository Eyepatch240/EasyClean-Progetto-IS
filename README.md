# EasyClean 🧹

EasyClean is a web-based platform that enables users to book professional cleaning services for their homes and manage cleaning service subscriptions.
This project was developed as part of a Software Engineering course, at the University of Salerno.

## Features ✨

- On-demand cleaning service bookings
- Subscription-based cleaning plans
- Real payment processing via Stripe
- User dashboard for managing bookingss

## Tech Stack 🛠️

- **Backend**: Java with Spring Boot
- **Frontend**: Javascript with Vue.js
- **Payment Processing**: Stripe API
- **Architecture**: Client - Server, with REST API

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
- IntelliJ IDEA 
- Node.js and npm
- Java Development Kit (JDK)
- Maven

### Steps

1. Install IntelliJ IDEA on your system
2. Clone the repository:
   ```bash
   git clone https://github.com/Eyepatch240/EasyClean-Progetto-IS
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

6. Access the application at `https://localhost:5173`

## Development 💻

### Backend 
The backend is built with Spring Boot and follows a RESTful architecture. Key components include:
- User authentication and authorization
- Booking management
- Payment processing integration
- Service scheduling

### Frontend 
The Vue.js frontend provides an intuitive user interface for:
- Service browsing and booking
- Account management
- Booking history

## Coming Soon 🔮

- Adding the possibility to leave Feedbacks for Bookings.
- Adding a way for interested users to apply for the company directly from the site.
- Adding a way for the Admins to manage the Workforce from the site. 
- Integrating more payment providers, starting with PayPal and Apple Pay.

## Contributing 🤝

This is a mock project for educational purposes. However, if you'd like to suggest improvements or report issues, please feel free to:
1. Fork the repository
2. Create a feature branch
3. Submit a pull request
