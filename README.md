# AI Recruitment System

A Java-based Recruitment Management System designed to simplify and manage the recruitment process through dedicated HR and Candidate dashboards. The application provides features for job management, candidate applications, interview scheduling, notifications, offer management, recruitment reports, and AI-based resume screening.

## Project Overview

The AI Recruitment System is a web application developed using Java Servlets, JDBC, MySQL, HTML, CSS, and JavaScript.

It provides separate dashboards for HR and candidates, allowing HR users to manage recruitment activities and candidates to explore job opportunities and track their applications.

## Technologies Used

### Backend
- Java
- Java Servlets
- JDBC

### Frontend
- HTML5
- CSS3
- JavaScript

### Database
- MySQL

### Tools and Technologies
- Eclipse IDE
- Apache Tomcat 9
- MySQL Workbench
- Git and GitHub
- Gson
- Apache PDFBox

## Main Features

### 1. Authentication
- User registration
- User login and logout
- Separate HR and Candidate access

### 2. HR Dashboard
- View recruitment statistics
- Manage job postings
- View candidate applications
- Manage interviews
- Update interview results
- Manage notifications
- Manage job offers
- Generate recruitment reports

### 3. Candidate Dashboard
- View available jobs
- Apply for jobs
- Track application status
- View interview information
- Receive notifications
- View job offers
- Manage candidate profile

### 4. Job Management
- Add new job postings
- View available jobs
- Update job details
- Delete job postings

### 5. Application Management
- Submit job applications
- View candidate applications
- Track application progress
- Manage application status

### 6. Interview Management
- Schedule interviews
- View interview details
- Update interview results

### 7. Resume Screening
- Resume screening module
- AI-assisted resume screening functionality

### 8. Offer Management
- Manage candidate offers
- View offer details
- Track offer status

### 9. Notifications and Reports
- HR and candidate notifications
- Recruitment statistics
- Application and selection reports

## Project Structure

```text
AIRecruitmentSystem/
│
├── src/
│   └── main/
│       ├── java/
│       │   ├── applications/
│       │   ├── authentication/
│       │   ├── candidate/
│       │   ├── hr/
│       │   ├── interview/
│       │   ├── jobs/
│       │   ├── notifications/
│       │   ├── offers/
│       │   ├── reports/
│       │   ├── resume/
│       │   └── test/
│       │
│       └── webapp/
│           ├── css/
│           │   └── style.css
│           ├── META-INF/
│           ├── WEB-INF/
│           │   ├── lib/
│           │   └── web.xml
│           ├── CandidateDashboard.html
│           ├── HRDashboard.html
│           ├── index.html
│           ├── login.html
│           └── register.html
│
├── .classpath
├── .project
├── .gitignore
└── README.md
```

## Database Details

- Database Management System: MySQL
- Database Name: `ai_recruitment`
- Database Tables: 13

The database manages information related to users, candidates, HR activities, job postings, applications, interviews, notifications, and offers.

## Installation and Setup

### Prerequisites

Make sure the following software is installed:

- JDK 17 or later
- Eclipse IDE
- Apache Tomcat 9
- MySQL Server
- MySQL Workbench

### Step 1: Clone the Repository

```bash
git clone https://github.com/MohammedAdhil2005/AIRecruitmentSystem.git
```

### Step 2: Import into Eclipse

1. Open Eclipse IDE.
2. Select File → Import.
3. Choose Existing Projects into Workspace.
4. Select the cloned project folder.
5. Click Finish.

### Step 3: Configure MySQL

1. Open MySQL Workbench.
2. Create the database:

```sql
CREATE DATABASE ai_recruitment;
```

3. Create the required 13 tables using your project database schema.
4. Configure the database connection details in the Java source code.

### Step 4: Configure Apache Tomcat

1. Add Apache Tomcat 9 to Eclipse.
2. Configure the project with the Tomcat server.
3. Add the required libraries.
4. Update the database connection settings.

### Step 5: Run the Application

1. Right-click the project.
2. Select Run As → Run on Server.
3. Choose Apache Tomcat 9.
4. Start the application.

Open the application in your browser using the local Tomcat URL.

## Learning Outcomes

- Practical experience with Java Servlets and JDBC.
- Database connectivity using MySQL.
- Web application development.
- Implementation of authentication and role-based dashboards.
- Working with recruitment and application management workflows.
- Understanding backend and frontend integration.

## Future Enhancements

- Improve AI-based resume screening.
- Add advanced candidate-job matching.
- Implement email notifications.
- Improve reporting and analytics.
- Enhance application security.

## Developer

**Mohammed Adhil A**

BCA Graduate | Aspiring Software Developer

- GitHub: https://github.com/MohammedAdhil2005
- LinkedIn: https://www.linkedin.com/in/mohammedadhil30/

---

If you find this project useful, feel free to explore the repository.
