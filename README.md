# Online Voting/Polling Application

A full-stack web application for creating and participating in polls/surveys built with React frontend and Spring Boot backend.

## Features

- User authentication (Admin/User roles)
- Create public and private polls
- Vote on polls with real-time results
- Poll management (create, view, close, delete)
- Search and filter polls
- Anonymous voting support
- Responsive web interface

## Technology Stack

### Backend
- Spring Boot 3.4.0
- Spring Data JPA
- Spring Security
- H2 Database (development)
- Maven

### Frontend
- React 18
- React Router
- Axios for API calls
- CSS for styling

## Prerequisites

- Java 17 or higher
- Node.js 16 or higher
- npm or yarn

## Quick Start

### Option 1: Use the Startup Script (Recommended)
1. Double-click `start-app.bat` to start both servers automatically
2. Wait for both servers to start up
3. Open your browser to http://localhost:8081

### Option 2: Manual Setup

#### Backend Setup
1. Navigate to the `springapp` directory
2. Run the Spring Boot application:
   ```bash
   cd springapp
   ./mvnw spring-boot:run
   ```
   Or on Windows:
   ```cmd
   cd springapp
   mvn spring-boot:run
   ```

#### Frontend Setup
1. Navigate to the `reactapp` directory
2. Install dependencies:
   ```bash
   cd reactapp
   npm install
   ```
3. Start the React development server:
   ```bash
   npm start
   ```

## Application URLs

- **Frontend**: http://localhost:8081
- **Backend API**: http://localhost:8080
- **H2 Database Console**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:testdb`
  - Username: `sa`
  - Password: (leave empty)

## Default Login Credentials

- **Admin User**:
  - Username: `admin`
  - Password: `admin123`

- **Regular User**:
  - Username: `user`
  - Password: `user123`

## API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/signup` - User registration
- `POST /api/auth/logout` - User logout
- `GET /api/auth/me` - Get current user info

### Polls
- `GET /api/polls/public` - Get public polls
- `POST /api/polls` - Create a new poll
- `GET /api/polls/{id}` - Get poll details
- `POST /api/polls/{id}/vote` - Vote on a poll
- `GET /api/polls/{id}/results` - Get poll results
- `GET /api/polls/dashboard` - Get user's accessible polls
- `DELETE /api/polls/{id}` - Delete a poll
- `PUT /api/polls/{id}/close` - Close a poll
- `GET /api/polls/search` - Search polls

## Usage

1. **Login/Register**: Start by logging in with the default credentials or register a new account
2. **View Polls**: Browse public polls on the main page
3. **Create Poll**: Use the "Create Poll" button to create new polls
4. **Vote**: Click on any poll to view details and cast your vote
5. **Dashboard**: View and manage your polls from the dashboard
6. **Search**: Use the search functionality to find specific polls

## Development

### Database
The application uses H2 in-memory database for development. Data will be reset when the application restarts. To use MySQL for production:

1. Update `application.properties` to use MySQL configuration
2. Create a MySQL database named `app_db`
3. Update the database credentials

### Frontend Development
The React app runs on port 8081 and proxies API requests to the Spring Boot backend on port 8080.

### Backend Development
The Spring Boot app runs on port 8080 and serves the REST API endpoints.

## Troubleshooting

### Common Issues

1. **Port Already in Use**: If ports 8080 or 8081 are in use, stop other applications or change the ports in the configuration files.

2. **Backend Not Starting**: Ensure Java 17+ is installed and JAVA_HOME is set correctly.

3. **Frontend Not Starting**: Ensure Node.js is installed and run `npm install` in the reactapp directory.

4. **API Connection Issues**: Verify the backend is running on port 8080 and the frontend is configured to connect to the correct URL.

### Logs
- Backend logs are displayed in the console where you started the Spring Boot application
- Frontend logs are displayed in the browser console and the terminal where you started the React app

## Project Structure

```
onlineVotingOrPollingApplication/
├── springapp/                 # Spring Boot backend
│   ├── src/main/java/        # Java source code
│   ├── src/main/resources/   # Configuration files
│   └── pom.xml              # Maven dependencies
├── reactapp/                 # React frontend
│   ├── src/                 # React source code
│   ├── public/              # Static files
│   └── package.json         # npm dependencies
├── start-app.bat            # Startup script
├── start-backend.bat        # Backend only startup
├── start-frontend.bat       # Frontend only startup
└── README.md               # This file
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is for educational purposes.