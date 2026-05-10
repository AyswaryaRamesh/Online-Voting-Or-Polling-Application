# Troubleshooting Guide

## Common Issues and Solutions

### 1. Backend Won't Start

**Error: "Port 8080 is already in use"**
- Solution: Stop any other applications using port 8080, or change the port in `application.properties`

**Error: "Java version not supported"**
- Solution: Ensure Java 17 or higher is installed and JAVA_HOME is set correctly

**Error: "Maven command not found"**
- Solution: Use the included Maven wrapper: `mvnw.cmd` (Windows) or `./mvnw` (Linux/Mac)

### 2. Frontend Won't Start

**Error: "npm command not found"**
- Solution: Install Node.js from https://nodejs.org/

**Error: "Port 8081 is already in use"**
- Solution: Stop other applications using port 8081, or change the port in package.json

**Error: "Dependencies not installed"**
- Solution: Run `npm install` in the reactapp directory

### 3. API Connection Issues

**Error: "Network Error" or "Failed to fetch"**
- Check that the backend is running on http://localhost:8080
- Verify CORS configuration allows requests from http://localhost:8081
- Check browser console for detailed error messages

**Error: "401 Unauthorized"**
- Make sure you're logged in
- Check that session cookies are being sent with requests

### 4. Database Issues

**Error: "Database connection failed"**
- The app uses H2 in-memory database by default, no setup required
- If using MySQL, ensure the database server is running and credentials are correct

**Error: "Table doesn't exist"**
- The app should auto-create tables on startup
- Check the console logs for any schema creation errors

### 5. Login Issues

**Error: "Invalid credentials"**
- Use the default credentials:
  - Admin: username=`admin`, password=`admin123`
  - User: username=`user`, password=`user123`
- Or register a new account

### 6. Poll Creation Issues

**Error: "At least 2 options are required"**
- Ensure all option fields have text
- Remove any empty option fields

**Error: "Expiration date must be in the future"**
- Set the expiration date to a future date and time

### 7. Voting Issues

**Error: "Already voted"**
- Each user can only vote once per poll
- Use a different username or enable anonymous voting

**Error: "Authentication required"**
- Log in before voting on non-anonymous polls
- Or enable anonymous voting when creating the poll

## Getting Help

1. Check the browser console (F12) for JavaScript errors
2. Check the backend console for server errors
3. Verify all services are running on the correct ports
4. Ensure all dependencies are installed

## Reset Instructions

To completely reset the application:

1. Stop both frontend and backend servers
2. Delete the `reactapp/node_modules` folder
3. Run `npm install` in the reactapp directory
4. Restart both servers

The H2 database will automatically reset when the backend restarts.