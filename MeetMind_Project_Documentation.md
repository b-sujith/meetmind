# MeetMind – AI-Powered Meeting Intelligence Platform

## 1. Project Overview

**MeetMind** is an AI-powered meeting management platform that converts meeting transcripts into structured, actionable information.

Users can upload meeting transcripts, and the application uses a Large Language Model (LLM) to analyze the content and generate:

- Meeting summaries
- Key discussion points
- Decisions made during the meeting
- Action items and tasks
- Task assignees and due dates, when mentioned in the transcript

Users can view their meetings, review AI-generated insights, manage tasks, and track task progress through a centralized dashboard.

### Problem Statement

Meeting discussions often contain important decisions and action items that are difficult to track manually. Participants may forget responsibilities, deadlines, or decisions made during discussions.

MeetMind addresses this problem by automatically extracting meaningful information from meeting transcripts and organizing it into manageable tasks.

### Project Objectives

1. Simplify meeting documentation.
2. Automate meeting summarization using LLMs.
3. Extract actionable tasks from unstructured transcripts.
4. Associate tasks with meeting participants.
5. Provide a centralized dashboard to manage meetings and tasks.
6. Ensure secure, user-specific access to meeting information.

---

## 2. Technology Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.5.x |
| Security | Spring Security, JWT |
| ORM | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| AI Integration | LLM API |
| Frontend | React, TypeScript |
| API Communication | REST APIs |
| Build Tool | Maven |
| Testing | JUnit, Mockito, Postman |
| Database Tool | DBeaver |
| Version Control | Git, GitHub |

---

## 3. High-Level Architecture

The application follows a layered architecture.

### Frontend Layer

- React dashboard
- Registration and login screens
- Meeting upload and listing
- Meeting details and AI insights
- Task management interface

### Backend Layer

- REST Controllers
- Service Layer
- Repository Layer
- Security and JWT
- LLM Integration Service

### Data Layer

- PostgreSQL database
- JPA/Hibernate for persistence

### AI Layer

- LLM API integration
- Prompt construction
- Transcript analysis
- Structured response generation
- AI output processing and persistence

### Request Flow

1. User registers or logs in.
2. Backend validates credentials and issues a JWT.
3. Frontend sends the JWT with subsequent API requests.
4. Spring Security validates the token and identifies the authenticated user.
5. User uploads a meeting transcript.
6. Backend stores the meeting and sends the transcript to the LLM.
7. LLM returns a structured response containing the summary, decisions, participants, and action items.
8. Backend validates and persists the generated information.
9. Frontend displays meeting insights and tasks.

---

## 4. Functional Modules

### 4.1 Authentication and Authorization

- User registration
- User login
- Password hashing using BCrypt
- JWT generation and validation
- Stateless authentication
- User-specific data access

### 4.2 Meeting Management

- Create a meeting by uploading a transcript.
- Generate a meeting summary using an LLM.
- View meeting details.
- List meetings created by the authenticated user.
- Search meetings.
- Delete meetings.

### 4.3 AI Meeting Analysis

The transcript is sent to an LLM with a structured prompt.

Expected AI output:

- Meeting title
- Summary
- Key discussion points
- Decisions
- Participants
- Action items
- Assignee information
- Due dates, when available

The backend processes the response and stores the relevant information in the database.

### 4.4 Participant Management

A meeting can contain registered application users as well as external participants who do not have MeetMind accounts.

Each participant is associated with a particular meeting.

### 4.5 Task Management

- View tasks generated from meetings.
- Associate tasks with participants.
- Update task status.
- Set or update due dates.
- Track pending and completed tasks.

---

## 5. Database Design

The initial database design contains four core entities:

1. User
2. Meeting
3. MeetingParticipant
4. Task

### 5.1 User Table

**Table name:** `users`

| Column | Data Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| name | VARCHAR | User's name |
| email | VARCHAR | Unique email address |
| password | VARCHAR | BCrypt hashed password |
| created_at | TIMESTAMP | Account creation time |

**Constraints:**

- `id` – Primary Key
- `email` – Unique and Not Null

### 5.2 Meeting Table

**Table name:** `meetings`

| Column | Data Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| title | VARCHAR | Meeting title |
| summary | TEXT | AI-generated summary |
| transcript | TEXT | Original meeting transcript |
| created_by | BIGINT | Foreign key referencing users.id |
| created_at | TIMESTAMP | Meeting creation time |

**Constraints:**

- `id` – Primary Key
- `created_by` – Foreign Key referencing `users.id`

### 5.3 MeetingParticipant Table

**Table name:** `meeting_participants`

| Column | Data Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| meeting_id | BIGINT | Foreign key referencing meetings.id |
| participant_name | VARCHAR | Participant's name |
| participant_type | VARCHAR / ENUM | REGISTERED or EXTERNAL |
| user_id | BIGINT | Nullable FK referencing users.id |
| role | VARCHAR | Optional meeting role |

**Constraints:**

- `id` – Primary Key
- `meeting_id` – Foreign Key referencing `meetings.id`
- `user_id` – Nullable Foreign Key referencing `users.id`

**Design consideration:**

A participant is represented in the context of a particular meeting.

For example:

- John can participate in Meeting A.
- John can also participate in Meeting B.
- Each meeting has its own participant record.

For registered participants, `user_id` references the corresponding application user.

For external participants, `user_id` is NULL and the participant's name is stored directly.

### 5.4 Task Table

**Table name:** `tasks`

| Column | Data Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| meeting_id | BIGINT | Foreign key referencing meetings.id |
| participant_id | BIGINT | Foreign key referencing meeting_participants.id |
| title | VARCHAR | Task title |
| description | TEXT | Task details |
| status | VARCHAR / ENUM | Task status |
| priority | VARCHAR / ENUM | Task priority |
| due_date | DATE | Task deadline |
| created_at | TIMESTAMP | Task creation time |

**Constraints:**

- `id` – Primary Key
- `meeting_id` – Foreign Key referencing `meetings.id`
- `participant_id` – Foreign Key referencing `meeting_participants.id`

Possible task statuses:

- PENDING
- IN_PROGRESS
- COMPLETED

Possible priorities:

- LOW
- MEDIUM
- HIGH

---

## 6. Entity Relationships

### Relationship Overview

| Parent Entity | Child Entity | Relationship |
|---|---|---|
| User | Meeting | One-to-Many |
| Meeting | MeetingParticipant | One-to-Many |
| Meeting | Task | One-to-Many |
| MeetingParticipant | Task | One-to-Many |
| User | MeetingParticipant | One-to-Many (optional association) |

### Relationship Explanation

#### 1. User → Meeting (1:N)

One user can create multiple meetings.

Each meeting belongs to one creator.

`meetings.created_by` references `users.id`.

#### 2. Meeting → MeetingParticipant (1:N)

One meeting can have multiple participants.

Each participant record belongs to one meeting.

`meeting_participants.meeting_id` references `meetings.id`.

#### 3. Meeting → Task (1:N)

One meeting can generate multiple tasks.

Each task belongs to one meeting.

`tasks.meeting_id` references `meetings.id`.

#### 4. MeetingParticipant → Task (1:N)

One participant can be assigned multiple tasks within a meeting.

Each task references its assigned participant.

`tasks.participant_id` references `meeting_participants.id`.

#### 5. User → MeetingParticipant (1:N, optional)

A registered user can participate in multiple meetings.

External participants do not need a corresponding user record.

`meeting_participants.user_id` references `users.id` and is nullable.

### ER Diagram

```mermaid
erDiagram
    USER ||--o{ MEETING : creates
    MEETING ||--o{ MEETING_PARTICIPANT : contains
    MEETING ||--o{ TASK : generates
    MEETING_PARTICIPANT ||--o{ TASK : assigned
    USER o|--o{ MEETING_PARTICIPANT : participates

    USER {
        bigint id PK
        string name
        string email UK
        string password
        datetime created_at
    }

    MEETING {
        bigint id PK
        string title
        text summary
        text transcript
        bigint created_by FK
        datetime created_at
    }

    MEETING_PARTICIPANT {
        bigint id PK
        bigint meeting_id FK
        string participant_name
        string participant_type
        bigint user_id FK
        string role
    }

    TASK {
        bigint id PK
        bigint meeting_id FK
        bigint participant_id FK
        string title
        text description
        string status
        string priority
        date due_date
        datetime created_at
    }
```

---

## 7. REST API Design

Base URL:

`/api/v1`

### 7.1 Authentication APIs

| Method | Endpoint | Description | Status |
|---|---|---|---|
| POST | `/auth/register` | Register a new user | Implemented |
| POST | `/auth/login` | Authenticate user and generate JWT | Implemented |

#### Register Request

```json
{
  "name": "John",
  "email": "john@example.com",
  "password": "Password@123"
}
```

#### Login Request

```json
{
  "email": "john@example.com",
  "password": "Password@123"
}
```

#### Login Response

```json
{
  "name": "John",
  "token": "<JWT_TOKEN>"
}
```

JWT validation and protected-route authentication are the next implementation steps.

### 7.2 Meeting APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/meetings` | Upload transcript and create meeting |
| GET | `/meetings` | Get meetings belonging to logged-in user |
| GET | `/meetings/{meetingId}` | Get meeting details |
| GET | `/meetings/search?query={query}` | Search user's meetings |
| DELETE | `/meetings/{meetingId}` | Delete a meeting |

#### Create Meeting Request – Proposed

```json
{
  "title": "Sprint Planning",
  "transcript": "Meeting transcript content..."
}
```

The backend will initiate AI analysis after receiving the transcript.

### 7.3 Participant APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/meetings/{meetingId}/participants` | Get meeting participants |
| POST | `/meetings/{meetingId}/participants` | Add a participant |
| PUT | `/meetings/{meetingId}/participants/{participantId}` | Update participant details |
| DELETE | `/meetings/{meetingId}/participants/{participantId}` | Remove a participant |

### 7.4 Task APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/tasks` | Get tasks accessible to the logged-in user |
| GET | `/meetings/{meetingId}/tasks` | Get tasks for a meeting |
| GET | `/tasks/{taskId}` | Get task details |
| PUT | `/tasks/{taskId}` | Update task information |
| PATCH | `/tasks/{taskId}/status` | Update task status |
| DELETE | `/tasks/{taskId}` | Delete a task |

All meeting and task operations must enforce ownership and access checks on the backend.

---

## 8. AI Integration Approach

MeetMind will use an external LLM API rather than building or training its own language model.

### AI Processing Workflow

#### Step 1: Transcript Input

User uploads or submits a meeting transcript.

#### Step 2: Prompt Construction

Backend prepares a prompt instructing the LLM to:

- Summarize the meeting.
- Identify important discussion points.
- Extract decisions.
- Identify participants.
- Extract actionable tasks.
- Identify assignees and due dates when explicitly available.

#### Step 3: LLM API Call

Backend sends the prompt and transcript to the selected LLM provider.

#### Step 4: Structured Response

The LLM is instructed to return structured JSON.

Example expected response:

```json
{
  "title": "Sprint Planning",
  "summary": "The team discussed sprint priorities...",
  "decisions": [
    "Prioritize the payment module"
  ],
  "participants": [
    {
      "name": "John",
      "type": "EXTERNAL"
    },
    {
      "name": "Sarah",
      "type": "EXTERNAL"
    }
  ],
  "tasks": [
    {
      "title": "Complete payment API",
      "description": "Implement and test payment endpoints",
      "assignee": "John",
      "priority": "HIGH",
      "dueDate": "2026-12-28"
    }
  ]
}
```

#### Step 5: Response Processing

Backend parses and validates the LLM response.

It then:

- Saves the meeting summary.
- Creates participant records.
- Creates task records.
- Maps tasks to the relevant meeting participants.

#### Step 6: Display Results

Frontend displays the summary, decisions, participants, and tasks.

### Important Design Considerations

- LLM output must be treated as untrusted input.
- Validate JSON and field values before database persistence.
- Do not invent assignees or deadlines when the transcript does not provide enough information.
- Handle LLM API failures and malformed responses.
- Keep the LLM provider integration behind a service abstraction so the provider can be changed later.

---

## 9. Security and Data Access

MeetMind uses JWT-based stateless authentication.

### Authentication Flow

1. User submits login credentials.
2. Backend verifies the email and password.
3. Password is checked using BCrypt.
4. JWT is generated with the user's email as the subject.
5. Frontend stores and sends the token with subsequent requests.
6. JWT filter validates the token.
7. Spring Security establishes the authenticated user in the SecurityContext.

### Authorization Rules

- Authentication APIs are public.
- Meeting APIs require authentication.
- A user can only access meetings they created, unless explicit sharing is introduced later.
- Task access must be checked through the task's associated meeting.
- External participants do not automatically receive application access.

---

## 10. Implementation Roadmap

| Phase | Module | Current Status |
|---|---|---|
| 1 | Spring Boot project setup | Completed |
| 2 | PostgreSQL configuration | Completed |
| 3 | User entity and repository | Completed |
| 4 | Registration API | Completed |
| 5 | Login API | Completed |
| 6 | BCrypt password hashing | Completed |
| 7 | JWT generation | Completed |
| 8 | JWT validation and authentication filter | Pending |
| 9 | Meeting entity and APIs | Pending |
| 10 | Participant entity and APIs | Pending |
| 11 | Task entity and APIs | Pending |
| 12 | LLM integration and prompt engineering | Pending |
| 13 | Persist AI-generated information | Pending |
| 14 | React frontend | Pending |
| 15 | Integration testing and deployment | Pending |

---

## 11. Future Enhancements

These are outside the initial MVP scope:

- Meeting audio transcription.
- PDF and document transcript uploads.
- Meeting sharing with other registered users.
- Email and in-app task notifications.
- Calendar integration.
- Advanced meeting search.
- Meeting analytics and productivity insights.
- Cloud deployment and scalable file storage.

---

## 12. Project Summary

MeetMind demonstrates the integration of a modern full-stack application with LLM-powered capabilities.

The project combines:

- REST API development using Spring Boot.
- Authentication and authorization using Spring Security and JWT.
- Relational database design using PostgreSQL.
- Entity relationships and persistence using Spring Data JPA.
- LLM integration and prompt engineering.
- Structured extraction of actionable information from unstructured meeting transcripts.
- Frontend development using React and TypeScript.

**Core value:** Transform unstructured meeting conversations into organized summaries, decisions, and trackable tasks.
