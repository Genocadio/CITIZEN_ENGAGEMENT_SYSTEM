# API Documentation

This document provides comprehensive documentation for the CES (Citizen Engagement System) API endpoints.

## Base URL
```
/api
```

## Production Deployment

### Current Deployment
The CES backend is currently deployed in production using Docker Compose on Digital Ocean:

- **Domain**: `api.nexxserve.tech`
- **Admin Panel**: `api.nexxserve.tech/admin`
- **Portainer**: `api.nexxserve.tech:9000`
- **HTTPS**: Configured with Nginx reverse proxy

### Available Controllers
The system provides the following main API controllers:

1. **Auth Controller** (`/api/auth`) - User authentication and registration
2. **User Controller** (`/api/users`) - User management and profiles
3. **Issue Controller** (`/api/issues`) - Issue reporting and tracking
4. **Topic Controller** (`/api/topics`) - Community discussions
5. **TopicReply Controller** (`/api/topic-replies`) - Nested topic replies
6. **Poll Controller** (`/api/polls`) - Community polling system
7. **Survey Controller** (`/api/surveys`) - Comprehensive survey system
8. **Announcement Controller** (`/api/announcements`) - Official announcements
9. **Comment Controller** (`/api/comments`) - Universal commenting system
10. **Response Controller** (`/api/responses`) - Official responses to issues
11. **Dashboard Controller** (`/api/dashboard`) - Leader performance metrics
12. **IssueExport Controller** (`/api/issue-export`) - Data export functionality
13. **USSD Controller** (`/api/ussd`) - Mobile USSD integration
14. **EmailTest Controller** (`/api/email-test`) - Email system testing

## Authentication

All protected endpoints require a valid JWT access token in the Authorization header:
```
Authorization: Bearer <access_token>
```

## Enums

### Language
- `ENGLISH`
- `FRENCH`
- `KINYARWANDA`

### PostType
- `ISSUE`
- `RESPONSE`
- `TOPIC`
- `ANNOUNCEMENT`
- `COMMENT`
- `SURVEY`
- `POLL`

### Role
- `CITIZEN`
- `LEADER`
- `ADMIN`
- `SUPER_ADMIN`

### Status
- `PENDING`
- `IN_PROGRESS`
- `RESOLVED`
- `CLOSED`
- `REJECTED`

### QuestionType
- `TEXT`
- `SINGLE_CHOICE`
- `MULTIPLE_CHOICE`
- `RATING`
- `DATE`
- `NUMBER`

### AttachmentType
- `IMAGE`
- `DOCUMENT`
- `VIDEO`
- `AUDIO`
- `OTHER`

### FileType
- `IMAGE`
- `DOCUMENT`
- `VIDEO`
- `AUDIO`

## Poll Controller (`/api/polls`)

### 1. Create Poll

**Endpoint:** `POST /api/polls`

**Description:** Create a new poll for community voting.

**Authentication:** Required

**Request Body:**
```json
{
  "title": "Should we install new streetlights in the neighborhood?",
  "description": "Community poll to decide on streetlight installation",
  "options": [
    "Yes, install new LED streetlights",
    "No, current lighting is sufficient",
    "Install solar-powered lights instead"
  ],
  "expiresAt": "2025-08-20T23:59:59"
}
```

**Response:**
- **Status Code:** `201 Created` (Success)
- **Status Code:** `400 Bad Request` (Validation error)

**Success Response Body:**
```json
{
  "id": 1,
  "title": "Should we install new streetlights in the neighborhood?",
  "description": "Community poll to decide on streetlight installation",
  "creatorName": "John Doe",
  "isActive": true,
  "expiresAt": "2025-08-20T23:59:59",
  "createdAt": "2025-08-10T10:30:00",
  "options": [
    {
      "id": 1,
      "optionText": "Yes, install new LED streetlights",
      "voteCount": 0,
      "percentage": 0.0
    },
    {
      "id": 2,
      "optionText": "No, current lighting is sufficient",
      "voteCount": 0,
      "percentage": 0.0
    },
    {
      "id": 3,
      "optionText": "Install solar-powered lights instead",
      "voteCount": 0,
      "percentage": 0.0
    }
  ],
  "hasUserResponded": false,
  "userSelectedOptionId": null,
  "totalResponses": 0
}
```

## Survey Controller (`/api/surveys`)

### 1. Create Survey

**Endpoint:** `POST /api/surveys`

**Description:** Create a new survey with multiple questions.

**Authentication:** Required

**Request Body:**
```json
{
  "title": "Community Health Assessment Survey",
  "description": "Help us understand the health needs of our community",
  "questions": [
    {
      "questionText": "How would you rate the healthcare services in your area?",
      "questionType": "SINGLE_CHOICE",
      "isRequired": true,
      "questionOrder": 1,
      "options": [
        "Excellent",
        "Good",
        "Fair",
        "Poor"
      ],
      "attachments": []
    },
    {
      "questionText": "What specific health challenges do you face?",
      "questionType": "TEXT",
      "isRequired": false,
      "questionOrder": 2,
      "options": null,
      "attachments": []
    },
    {
      "questionText": "Which health services do you use most? (Select all that apply)",
      "questionType": "MULTIPLE_CHOICE",
      "isRequired": true,
      "questionOrder": 3,
      "options": [
        "Primary healthcare",
        "Specialist care",
        "Emergency services",
        "Pharmacy services",
        "Mental health services"
      ],
      "attachments": []
    }
  ],
  "expiresAt": "2025-08-30T23:59:59"
}
```

**Response:**
- **Status Code:** `201 Created` (Success)
- **Status Code:** `400 Bad Request` (Validation error)

**Success Response Body:**
```json
{
  "id": 1,
  "title": "Community Health Assessment Survey",
  "description": "Help us understand the health needs of our community",
  "creatorName": "John Doe",
  "isActive": true,
  "expiresAt": "2025-08-30T23:59:59",
  "createdAt": "2025-08-10T10:30:00",
  "questions": [
    {
      "id": 1,
      "questionText": "How would you rate the healthcare services in your area?",
      "questionType": "SINGLE_CHOICE",
      "isRequired": true,
      "questionOrder": 1,
      "options": [
        {
          "id": 1,
          "optionText": "Excellent",
          "optionOrder": 1
        },
        {
          "id": 2,
          "optionText": "Good",
          "optionOrder": 2
        }
      ],
      "attachments": []
    }
  ],
  "hasUserSubmitted": false,
  "totalSubmissions": 0
}
```

---

### 2. Submit Survey

**Endpoint:** `POST /api/surveys/submit`

**Description:** Submit completed survey responses.

**Authentication:** Required

**Request Body:**
```json
{
  "surveyId": 1,
  "answers": [
    {
      "questionId": 1,
      "selectedOptionId": 2,
      "selectedOptionIds": null,
      "textAnswer": null
    },
    {
      "questionId": 2,
      "selectedOptionId": null,
      "selectedOptionIds": null,
      "textAnswer": "Access to specialists is limited in rural areas"
    },
    {
      "questionId": 3,
      "selectedOptionId": null,
      "selectedOptionIds": [1, 4],
      "textAnswer": null
    }
  ]
}
```

**Response:**
- **Status Code:** `201 Created` (Success)
- **Status Code:** `400 Bad Request` (Invalid submission or already submitted)

**Success Response Body:**
```json
{
  "id": 1,
  "surveyId": 1,
  "surveyTitle": "Community Health Assessment Survey",
  "isCompleted": true,
  "createdAt": "2025-08-10T11:00:00",
  "updatedAt": "2025-08-10T11:00:00",
  "answers": [
    {
      "id": 1,
      "questionId": 1,
      "questionText": "How would you rate the healthcare services in your area?",
      "questionType": "SINGLE_CHOICE",
      "selectedOptionId": 2,
      "selectedOptionText": "Good",
      "selectedOptionsText": null,
      "textAnswer": null,
      "answeredAt": "2025-08-10T11:00:00"
    }
  ]
}
```

---

### 3. Save Draft Submission

**Endpoint:** `POST /api/surveys/draft`

**Description:** Save incomplete survey responses as draft.

**Authentication:** Required

**Request Body:** Same as Submit Survey

**Response:**
- **Status Code:** `200 OK` (Success)

**Success Response Body:** Same as Submit Survey response with `isCompleted: false`

---

### 4. Get All Surveys

**Endpoint:** `GET /api/surveys`

**Description:** Retrieve all active surveys with pagination.

**Authentication:** Required

**Query Parameters:**
- `page` (int, optional): Page number (default: 0)
- `size` (int, optional): Page size (default: 20)
- `sort` (string, optional): Sort criteria

**Response:**
- **Status Code:** `200 OK` (Success)

**Success Response Body:** Paginated list of surveys

---

### 5. Get My Surveys

**Endpoint:** `GET /api/surveys/my-surveys`

**Description:** Retrieve surveys created by the current user.

**Authentication:** Required

**Query Parameters:**
- `page` (int, optional): Page number (default: 0)
- `size` (int, optional): Page size (default: 20)
- `sort` (string, optional): Sort criteria

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 6. Get Survey by ID

**Endpoint:** `GET /api/surveys/{surveyId}`

**Description:** Retrieve a specific survey by ID.

**Authentication:** Required

**Path Parameters:**
- `surveyId` (Long): Survey ID

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (Survey not found)

---

### 7. Get Survey Statistics

**Endpoint:** `GET /api/surveys/{surveyId}/stats`

**Description:** Get detailed statistics for a survey.

**Authentication:** Required

**Path Parameters:**
- `surveyId` (Long): Survey ID

**Response:**
- **Status Code:** `200 OK` (Success)

**Success Response Body:**
```json
{
  "surveyId": 1,
  "title": "Community Health Assessment Survey",
  "totalSubmissions": 150,
  "completedSubmissions": 142,
  "questionStats": [
    {
      "questionId": 1,
      "questionText": "How would you rate the healthcare services in your area?",
      "questionType": "SINGLE_CHOICE",
      "totalAnswers": 142,
      "optionStats": [
        {
          "optionId": 1,
          "optionText": "Excellent",
          "count": 25,
          "percentage": 17.6
        },
        {
          "optionId": 2,
          "optionText": "Good",
          "count": 67,
          "percentage": 47.2
        }
      ],
      "textAnswers": null
    },
    {
      "questionId": 2,
      "questionText": "What specific health challenges do you face?",
      "questionType": "TEXT",
      "totalAnswers": 89,
      "optionStats": null,
      "textAnswers": [
        "Access to specialists is limited",
        "Long waiting times at clinics",
        "Expensive medication costs"
      ]
    }
  ],
  "createdAt": "2025-08-10T10:30:00"
}
```

---

### 8. Get Survey Submissions

**Endpoint:** `GET /api/surveys/{surveyId}/submissions`

**Description:** Get all submissions for a survey (creator/admin only).

**Authentication:** Required

**Path Parameters:**
- `surveyId` (Long): Survey ID

**Query Parameters:**
- `page` (int, optional): Page number (default: 0)
- `size` (int, optional): Page size (default: 20)

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `403 Forbidden` (Not authorized)

---

### 9. Get My Submission

**Endpoint:** `GET /api/surveys/{surveyId}/my-submission`

**Description:** Get current user's submission for a survey.

**Authentication:** Required

**Path Parameters:**
- `surveyId` (Long): Survey ID

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (No submission found)

---

### 10. Toggle Survey Status

**Endpoint:** `PATCH /api/surveys/{surveyId}/toggle-status`

**Description:** Activate or deactivate a survey (creator only).

**Authentication:** Required

**Path Parameters:**
- `surveyId` (Long): Survey ID

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `403 Forbidden` (Not authorized)

---

### 11. Delete Survey

**Endpoint:** `DELETE /api/surveys/{surveyId}`

**Description:** Delete a survey (creator only).

**Authentication:** Required

**Path Parameters:**
- `surveyId` (Long): Survey ID

**Response:**
- **Status Code:** `204 No Content` (Success)
- **Status Code:** `403 Forbidden` (Not authorized)

---

### 2. Respond to Poll

**Endpoint:** `POST /api/polls/respond`

**Description:** Submit a vote for a poll option.

**Authentication:** Required

**Request Body:**
```json
{
  "pollId": 1,
  "selectedOptionId": 1
}
```

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `400 Bad Request` (Invalid poll/option or already voted)

**Success Response:** No content

---

### 3. Get All Polls

**Endpoint:** `GET /api/polls`

**Description:** Retrieve all active polls with pagination.

**Authentication:** Required

**Query Parameters:**
- `page` (int, optional): Page number (default: 0)
- `size` (int, optional): Page size (default: 20)
- `sort` (string, optional): Sort criteria (e.g., "createdAt,desc")

**Response:**
- **Status Code:** `200 OK` (Success)

**Success Response Body:**
```json
{
  "content": [
    {
      "id": 1,
      "title": "Should we install new streetlights in the neighborhood?",
      "description": "Community poll to decide on streetlight installation",
      "creatorName": "John Doe",
      "isActive": true,
      "expiresAt": "2025-08-20T23:59:59",
      "createdAt": "2025-08-10T10:30:00",
      "options": [
        {
          "id": 1,
          "optionText": "Yes, install new LED streetlights",
          "voteCount": 15,
          "percentage": 60.0
        },
        {
          "id": 2,
          "optionText": "No, current lighting is sufficient",
          "voteCount": 5,
          "percentage": 20.0
        },
        {
          "id": 3,
          "optionText": "Install solar-powered lights instead",
          "voteCount": 5,
          "percentage": 20.0
        }
      ],
      "hasUserResponded": true,
      "userSelectedOptionId": 1,
      "totalResponses": 25
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 1,
  "totalPages": 1
}
```

---

### 4. Get My Polls

**Endpoint:** `GET /api/polls/my-polls`

**Description:** Retrieve polls created by the current user.

**Authentication:** Required

**Query Parameters:**
- `page` (int, optional): Page number (default: 0)
- `size` (int, optional): Page size (default: 20)
- `sort` (string, optional): Sort criteria

**Response:**
- **Status Code:** `200 OK` (Success)

**Success Response Body:** Paginated list of user's polls (same format as Get All Polls)

---

### 5. Get Poll by ID

**Endpoint:** `GET /api/polls/{pollId}`

**Description:** Retrieve a specific poll by ID with current user's voting status.

**Authentication:** Required

**Path Parameters:**
- `pollId` (Long): Poll ID

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (Poll not found)

**Success Response Body:** Same as Create Poll response

---

### 6. Get Poll Statistics

**Endpoint:** `GET /api/polls/{pollId}/stats`

**Description:** Get detailed statistics for a poll.

**Authentication:** Required

**Path Parameters:**
- `pollId` (Long): Poll ID

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (Poll not found)

**Success Response Body:**
```json
{
  "pollId": 1,
  "title": "Should we install new streetlights in the neighborhood?",
  "totalResponses": 25,
  "optionStats": [
    {
      "optionId": 1,
      "optionText": "Yes, install new LED streetlights",
      "count": 15,
      "percentage": 60.0
    },
    {
      "optionId": 2,
      "optionText": "No, current lighting is sufficient",
      "count": 5,
      "percentage": 20.0
    },
    {
      "optionId": 3,
      "optionText": "Install solar-powered lights instead",
      "count": 5,
      "percentage": 20.0
    }
  ],
  "createdAt": "2025-08-10T10:30:00"
}
```

---

### 7. Update Poll

**Endpoint:** `PUT /api/polls/{pollId}`

**Description:** Update an existing poll (creator only).

**Authentication:** Required

**Path Parameters:**
- `pollId` (Long): Poll ID

**Request Body:** Same as Create Poll

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (Poll not found)
- **Status Code:** `403 Forbidden` (Not authorized to update)

---

### 8. Toggle Poll Status

**Endpoint:** `PATCH /api/polls/{pollId}/toggle-status`

**Description:** Activate or deactivate a poll (creator only).

**Authentication:** Required

**Path Parameters:**
- `pollId` (Long): Poll ID

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (Poll not found)
- **Status Code:** `403 Forbidden` (Not authorized)

---

### 9. Delete Poll

**Endpoint:** `DELETE /api/polls/{pollId}`

**Description:** Delete a poll (creator only).

**Authentication:** Required

**Path Parameters:**
- `pollId` (Long): Poll ID

**Query Parameters:**
- `userId` (Long): User ID (must be the creator or admin)

**Response:**
- **Status Code:** `204 No Content` (Success)
- **Status Code:** `404 Not Found` (Poll not found)
- **Status Code:** `403 Forbidden` (Not authorized to delete)

---

## Topic Controller (`/api/topics`)

### 1. Create Topic

**Endpoint:** `POST /api/topics`

**Description:** Create a new discussion topic.

**Authentication:** Required

**Query Parameters:**
- `userId` (Long): User ID of the creator

**Request Body:**
```json
{
  "title": "Community Development Initiative",
  "description": "Let's discuss ways to improve our community infrastructure and services",
  "tags": ["community", "development", "infrastructure"],
  "language": "ENGLISH",
  "fucusLocation": {
    "district": "Nyarugenge",
    "sector": "Nyamirambo",
    "cell": "Biryogo",
    "village": "Umudugudu wa Mbaye",
    "latitude": -1.9441,
    "longitude": 30.0619
  },
  "taggedUserIds": [2, 3, 5],
  "attachments": [
    {
      "url": "https://example.com/attachments/proposal.pdf",
      "type": "DOCUMENT",
      "description": "Initial proposal document"
    }
  ]
}
```

**Response:**
- **Status Code:** `201 Created` (Success)
- **Status Code:** `400 Bad Request` (Validation error)

**Success Response Body:**
```json
{
  "id": 1,
  "title": "Community Development Initiative",
  "description": "Let's discuss ways to improve our community infrastructure and services",
  "tags": ["community", "development", "infrastructure"],
  "createdBy": {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "role": "USER"
  },
  "language": "ENGLISH",
  "focusLocation": {
    "id": 1,
    "district": "Nyarugenge",
    "sector": "Nyamirambo",
    "cell": "Biryogo",
    "village": "Umudugudu wa Mbaye",
    "latitude": -1.9441,
    "longitude": 30.0619
  },
  "taggedUsers": [
    {
      "id": 2,
      "firstName": "Jane",
      "lastName": "Smith"
    }
  ],
  "createdAt": "2025-08-10T10:30:00",
  "updatedAt": "2025-08-10T10:30:00",
  "focusLevel": "VILLAGE",
  "location": null,
  "attachments": [],
  "upvoteCount": 0,
  "downvoteCount": 0,
  "followerCount": 1,
  "hasRegionalFocus": true,
  "replycount": 0
}
```

---

### 2. Get Topic by ID

**Endpoint:** `GET /api/topics/{id}`

**Description:** Retrieve a specific topic by ID.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Topic ID

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (Topic not found)

**Success Response Body:** Same as Create Topic response

---

### 3. Get All Topics

**Endpoint:** `GET /api/topics`

**Description:** Retrieve all topics with pagination.

**Authentication:** Required

**Query Parameters:**
- `page` (int, optional): Page number (default: 0)
- `size` (int, optional): Page size (default: 20)
- `sort` (string, optional): Sort criteria (e.g., "createdAt,desc")

**Response:**
- **Status Code:** `200 OK` (Success)

**Success Response Body:**
```json
{
  "content": [
    {
      "id": 1,
      "title": "Community Development Initiative",
      "description": "Let's discuss ways to improve our community...",
      "tags": ["community", "development"],
      "createdBy": {
        "id": 1,
        "firstName": "John",
        "lastName": "Doe"
      },
      "language": "ENGLISH",
      "upvoteCount": 5,
      "downvoteCount": 1,
      "followerCount": 12,
      "replycount": 8,
      "createdAt": "2025-08-10T10:30:00"
    }
  ],
  "pageable": {
    "sort": {
      "sorted": true,
      "unsorted": false
    },
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true,
  "numberOfElements": 1
}
```

---

### 4. Update Topic

**Endpoint:** `PUT /api/topics/{id}`

**Description:** Update an existing topic.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Topic ID

**Query Parameters:**
- `userId` (Long): User ID (must be the creator)

**Request Body:** Same as Create Topic

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (Topic not found)
- **Status Code:** `403 Forbidden` (Not authorized to update)

---

### 5. Delete Topic

**Endpoint:** `DELETE /api/topics/{id}`

**Description:** Delete a topic.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Topic ID

**Query Parameters:**
- `userId` (Long): User ID (must be the creator or admin)

**Response:**
- **Status Code:** `204 No Content` (Success)
- **Status Code:** `404 Not Found` (Topic not found)
- **Status Code:** `403 Forbidden` (Not authorized to delete)

---

### 6. Get Topics by User

**Endpoint:** `GET /api/topics/user/{userId}`

**Description:** Retrieve all topics created by a specific user.

**Authentication:** Required

**Path Parameters:**
- `userId` (Long): User ID

**Query Parameters:**
- `page` (int, optional): Page number (default: 0)
- `size` (int, optional): Page size (default: 20)
- `sort` (string, optional): Sort criteria

**Response:**
- **Status Code:** `200 OK` (Success)

**Success Response Body:** Paginated list of topics (same format as Get All Topics)

---

### 7. Search Topics

**Endpoint:** `GET /api/topics/search`

**Description:** Search topics by keyword.

**Authentication:** Required

**Query Parameters:**
- `keyword` (String): Search keyword
- `page` (int, optional): Page number (default: 0)
- `size` (int, optional): Page size (default: 20)
- `sort` (string, optional): Sort criteria

**Response:**
- **Status Code:** `200 OK` (Success)

**Success Response Body:** Paginated list of matching topics

---

## Auth Controller (`/api/auth`)

### 1. Register User

**Endpoint:** `POST /api/auth/register`

**Description:** Register a new user account.

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "securePassword123",
  "phoneNumber": "+1234567890",
  "firstName": "John"
}
```

**Response:**
- **Status Code:** `201 Created` (Success)
- **Status Code:** `400 Bad Request` (Validation error or user already exists)

**Success Response Body:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "firstName": "John",
    "lastName": null,
    "middleName": null,
    "phoneNumber": "+1234567890",
    "email": "user@example.com",
    "profileUrl": null,
    "role": "USER",
    "location": null
  }
}
```

---

### 2. Login User

**Endpoint:** `POST /api/auth/login`

**Description:** Authenticate user and get access tokens.

**Request Body:**
```json
{
  "emailOrPhone": "user@example.com",
  "password": "securePassword123"
}
```

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `401 Unauthorized` (Invalid credentials)

**Success Response Body:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "middleName": null,
    "phoneNumber": "+1234567890",
    "email": "user@example.com",
    "profileUrl": "https://example.com/profile.jpg",
    "role": "USER",
    "location": {
      "id": 1,
      "address": "123 Main St",
      "city": "New York",
      "country": "USA"
    }
  }
}
```

---

### 3. Refresh Token

**Endpoint:** `POST /api/auth/refresh`

**Description:** Refresh access token using refresh token.

**Request Body:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `401 Unauthorized` (Invalid or expired refresh token)

**Success Response Body:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

---

## User Controller (`/api/users`)

### 1. Complete User Profile

**Endpoint:** `PUT /api/users/{id}/complete-profile`

**Description:** Complete user profile with additional information.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): User ID

**Request Body:**
```json
{
  "lastName": "Doe",
  "middleName": "Michael",
  "profileUrl": "https://example.com/profile.jpg",
  "location": {
    "address": "123 Main St",
    "city": "New York",
    "state": "NY",
    "country": "USA",
    "zipCode": "10001"
  }
}
```

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (User not found)

**Success Response Body:**
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "middleName": "Michael",
  "phoneNumber": "+1234567890",
  "email": "user@example.com",
  "profileUrl": "https://example.com/profile.jpg",
  "role": "USER",
  "location": {
    "id": 1,
    "address": "123 Main St",
    "city": "New York",
    "country": "USA"
  }
}
```

---

### 2. Update User

**Endpoint:** `PUT /api/users/{id}`

**Description:** Update user information.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): User ID

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Smith",
  "middleName": "Michael",
  "phoneNumber": "+1234567890",
  "profileUrl": "https://example.com/new-profile.jpg"
}
```

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (User not found)

**Success Response Body:**
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Smith",
  "middleName": "Michael",
  "phoneNumber": "+1234567890",
  "email": "user@example.com",
  "profileUrl": "https://example.com/new-profile.jpg",
  "role": "USER",
  "location": {
    "id": 1,
    "address": "123 Main St",
    "city": "New York",
    "country": "USA"
  }
}
```

---

### 3. Get All Users

**Endpoint:** `GET /api/users`

**Description:** Retrieve all users.

**Authentication:** Required

**Response:**
- **Status Code:** `200 OK` (Success)

**Success Response Body:**
```json
[
  {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "middleName": null,
    "phoneNumber": "+1234567890",
    "email": "user@example.com",
    "profileUrl": "https://example.com/profile.jpg",
    "role": "USER",
    "location": {
      "id": 1,
      "address": "123 Main St",
      "city": "New York",
      "country": "USA"
    }
  },
  {
    "id": 2,
    "firstName": "Jane",
    "lastName": "Smith",
    "middleName": null,
    "phoneNumber": "+0987654321",
    "email": "jane@example.com",
    "profileUrl": null,
    "role": "ADMIN",
    "location": null
  }
]
```

---

### 4. Get User by ID

**Endpoint:** `GET /api/users/{id}`

**Description:** Retrieve a specific user by ID.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): User ID

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (User not found)

**Success Response Body:**
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "middleName": null,
  "phoneNumber": "+1234567890",
  "email": "user@example.com",
  "profileUrl": "https://example.com/profile.jpg",
  "role": "USER",
  "location": {
    "id": 1,
    "address": "123 Main St",
    "city": "New York",
    "country": "USA"
  }
}
```

---

### 5. Delete User

**Endpoint:** `DELETE /api/users/{id}`

**Description:** Delete a user account.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): User ID

**Response:**
- **Status Code:** `204 No Content` (Success)
- **Status Code:** `404 Not Found` (User not found)

**Success Response:** No content

---

## Issue Controller (`/api/issues`)

### 1. Create Issue

**Endpoint:** `POST /api/issues`

**Description:** Create a new issue.

**Authentication:** Required

**Request Body:**
```json
{
  "title": "Water shortage in downtown area",
  "description": "Residents have been without water for 3 days",
  "language": "ENGLISH",
  "category": "INFRASTRUCTURE",
  "isPrivate": false,
  "createdById": 1,
  "assignedToId": 5,
  "location": {
    "district": "Nyarugenge",
    "sector": "Nyamirambo",
    "cell": "Biryogo",
    "village": "Umudugudu wa Mbaye",
    "latitude": -1.9441,
    "longitude": 30.0619
  },
  "attachments": [
    {
      "url": "https://example.com/attachments/water_issue.jpg",
      "type": "IMAGE",
      "description": "Photo of the affected area"
    }
  ]
}
```

**Response:**
- **Status Code:** `201 Created` (Success)
- **Status Code:** `400 Bad Request` (Validation error)

**Success Response Body:**
```json
{
  "id": 1,
  "title": "Water shortage in downtown area",
  "description": "Residents have been without water for 3 days",
  "language": "ENGLISH",
  "category": "INFRASTRUCTURE",
  "createdBy": {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "role": "USER"
  },
  "assignedTo": {
    "id": 5,
    "firstName": "Admin",
    "lastName": "User",
    "email": "admin@example.com",
    "role": "DISTRICT_LEADER"
  },
  "location": {
    "id": 1,
    "district": "Nyarugenge",
    "sector": "Nyamirambo",
    "cell": "Biryogo",
    "village": "Umudugudu wa Mbaye"
  },
  "attachments": [],
  "responses": [],
  "comments": [],
  "parent": null,
  "links": [],
  "likes": 0,
  "followers": 0,
  "isLikedByUser": false,
  "isFollowedByUser": false,
  "isPrivate": false,
  "createdAt": "2025-08-10T10:30:00Z",
  "updatedAt": "2025-08-10T10:30:00Z"
}
```

---

### 2. Update Issue

**Endpoint:** `PUT /api/issues/{id}`

**Description:** Update an existing issue.

**Authentication:** Required (Only creator can update)

**Path Parameters:**
- `id` (Long): Issue ID

**Request Body:** Same as Create Issue

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (Issue not found)
- **Status Code:** `403 Forbidden` (Not authorized to update)

---

### 3. Get Issue by ID

**Endpoint:** `GET /api/issues/{id}`

**Description:** Retrieve a specific issue by ID.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Issue ID

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (Issue not found)

**Success Response Body:** Same as Create Issue response

---

### 4. Get All Issues

**Endpoint:** `GET /api/issues`

**Description:** Retrieve all issues visible to the current user.

**Authentication:** Required

**Response:**
- **Status Code:** `200 OK` (Success)

**Success Response Body:**
```json
[
  {
    "id": 1,
    "title": "Water shortage in downtown area",
    "description": "Residents have been without water for 3 days",
    "language": "ENGLISH",
    "category": "INFRASTRUCTURE",
    "createdBy": {
      "id": 1,
      "firstName": "John",
      "lastName": "Doe"
    },
    "likes": 5,
    "followers": 3,
    "isLikedByUser": true,
    "isFollowedByUser": false,
    "createdAt": "2025-08-10T10:30:00Z"
  }
]
```

---

### 5. Delete Issue

**Endpoint:** `DELETE /api/issues/{id}`

**Description:** Delete an issue.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Issue ID

**Response:**
- **Status Code:** `204 No Content` (Success)
- **Status Code:** `404 Not Found` (Issue not found)

---

### 6. Link Issue

**Endpoint:** `POST /api/issues/{id}/link`

**Description:** Link an issue to another issue.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Issue ID

**Request Body:**
```json
{
  "linkedIssueId": 2,
  "linkType": "RELATED"
}
```

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 7. Unlink Issue

**Endpoint:** `DELETE /api/issues/{id}/link/{linkedIssueId}`

**Description:** Remove a link between issues.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Issue ID
- `linkedIssueId` (Long): Linked issue ID

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 8. Add Comment to Issue

**Endpoint:** `POST /api/issues/{id}/comments`

**Description:** Add a comment to an issue.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Issue ID

**Request Body:**
```json
{
  "text": "This is a serious issue that needs immediate attention",
  "isPrivate": false
}
```

**Response:**
- **Status Code:** `201 Created` (Success)

**Success Response Body:**
```json
{
  "id": 1,
  "content": "This is a serious issue that needs immediate attention",
  "createdAt": "2025-08-10T10:35:00Z",
  "updatedAt": "2025-08-10T10:35:00Z",
  "postId": 1,
  "postType": "ISSUE",
  "user": {
    "id": 2,
    "firstName": "Jane",
    "lastName": "Smith"
  },
  "children": [],
  "hasvoted": false,
  "upvotes": 0,
  "downvotes": 0
}
```

---

### 9. Delete Comment from Issue

**Endpoint:** `DELETE /api/issues/{issueId}/comments/{commentId}`

**Description:** Delete a comment from an issue.

**Authentication:** Required

**Path Parameters:**
- `issueId` (Long): Issue ID
- `commentId` (Long): Comment ID

**Response:**
- **Status Code:** `204 No Content` (Success)

---

## Comment Controller (`/api/comments`)

### 1. Create Comment

**Endpoint:** `POST /api/comments`

**Description:** Create a new comment.

**Authentication:** Required

**Request Body:**
```json
{
  "text": "This is my comment",
  "isPrivate": false,
  "userId": 1,
  "postId": 1,
  "postType": "ISSUE"
}
```

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 2. Get Comment by ID

**Endpoint:** `GET /api/comments/{id}`

**Description:** Retrieve a specific comment by ID.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Comment ID

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 3. Get Comments by Post

**Endpoint:** `GET /api/comments`

**Description:** Retrieve all comments for a specific post.

**Authentication:** Required

**Query Parameters:**
- `postId` (Long): Post ID
- `postType` (PostType): Post type (ISSUE, RESPONSE, etc.)
- `currentUserId` (Long, optional): Current user ID

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 4. Update Comment

**Endpoint:** `PUT /api/comments/{id}`

**Description:** Update a comment.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Comment ID

**Query Parameters:**
- `currentUserId` (Long): Current user ID

**Request Body:** Same as Create Comment

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 5. Delete Comment

**Endpoint:** `DELETE /api/comments/{id}`

**Description:** Delete a comment.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Comment ID

**Query Parameters:**
- `currentUserId` (Long): Current user ID

**Response:**
- **Status Code:** `204 No Content` (Success)

---

## Dashboard Controller (`/api/dashboard`)

### 1. Get Leader Dashboard

**Endpoint:** `GET /api/dashboard/leader`

**Description:** Retrieve comprehensive performance metrics for the current leader user.

**Authentication:** Required (Leader role)

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (Leader not found)

**Success Response Body:**
```json
{
  "leaderInfo": {
    "id": 1,
    "name": "John Doe"
  },
  "issueMetrics": {
    "totalAssigned": 25,
    "resolved": 18,
    "inProgress": 5,
    "pending": 2,
    "escalated": 0,
    "resolutionRate": 72.0
  },
  "topicMetrics": {
    "created": 12,
    "participating": 8,
    "following": 15,
    "totalUpvotesReceived": 45
  },
  "announcementMetrics": {
    "created": 8,
    "totalViews": 156,
    "averageViews": 19.5,
    "active": 6
  },
  "responseMetrics": {
    "totalGiven": 32,
    "recentResponses": 8,
    "averageResponseTimeHours": 4.2
  },
  "performanceScores": {
    "overallScore": 85.5,
    "responseTimeScore": 90.0,
    "resolutionScore": 88.0,
    "engagementScore": 82.0
  }
}
```

---

## Response Controller (`/api/responses`)

### 1. Create Response

**Endpoint:** `POST /api/responses`

**Description:** Create a new response to an issue.

**Authentication:** Required

**Request Body:**
```json
{
  "postType": "ISSUE",
  "postId": 1,
  "message": "We are working on resolving this issue",
  "language": "ENGLISH",
  "isPublic": true,
  "status": "IN_PROGRESS",
  "attachments": [
    {
      "fileName": "action_plan.pdf",
      "fileUrl": "https://example.com/attachments/action_plan.pdf",
      "fileType": "DOCUMENT"
    }
  ]
}
```

**Response:**
- **Status Code:** `200 OK` (Success)

**Success Response Body:**
```json
{
  "id": 1,
  "postType": "ISSUE",
  "postId": 1,
  "responder": {
    "id": 5,
    "firstName": "Admin",
    "lastName": "User",
    "role": "DISTRICT_LEADER"
  },
  "message": "We are working on resolving this issue",
  "language": "ENGLISH",
  "isPublic": true,
  "createdAt": "2025-08-10T11:00:00Z",
  "status": "IN_PROGRESS",
  "attachments": [],
  "comments": [],
  "upvoteCount": 0,
  "downvoteCount": 0,
  "hasUpvoted": false,
  "hasDownvoted": false
}
```

---

### 2. Get Response by ID

**Endpoint:** `GET /api/responses/{id}`

**Description:** Retrieve a specific response by ID.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Response ID

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 3. Get Responses by Post

**Endpoint:** `GET /api/responses`

**Description:** Retrieve all responses for a specific post.

**Authentication:** Required

**Query Parameters:**
- `postId` (Long): Post ID
- `postType` (PostType): Post type

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 4. Update Response

**Endpoint:** `PUT /api/responses/{id}`

**Description:** Update a response.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Response ID

**Request Body:** Same as Create Response

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 5. Delete Response

**Endpoint:** `DELETE /api/responses/{id}`

**Description:** Delete a response (District Leader role required).

**Authentication:** Required (DISTRICT_LEADER role)

**Path Parameters:**
- `id` (Long): Response ID

**Response:**
- **Status Code:** `204 No Content` (Success)
- **Status Code:** `403 Forbidden` (Insufficient permissions)

---

### 6. Toggle Upvote

**Endpoint:** `POST /api/responses/{id}/upvote`

**Description:** Toggle upvote for a response.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Response ID

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 7. Toggle Downvote

**Endpoint:** `POST /api/responses/{id}/downvote`

**Description:** Toggle downvote for a response.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Response ID

**Response:**
- **Status Code:** `200 OK` (Success)

---

## Announcement Controller (`/api/announcements`)

### 1. Create Announcement

**Endpoint:** `POST /api/announcements`

**Description:** Create a new official announcement.

**Authentication:** Required (Admin/Leader role)

**Request Body:**
```json
{
  "title": "Important Community Update",
  "description": "New community guidelines will be implemented next week",
  "language": "ENGLISH",
  "endTime": "2025-08-30T23:59:59"
}
```

**Response:**
- **Status Code:** `201 Created` (Success)
- **Status Code:** `400 Bad Request` (Validation error)

**Success Response Body:**
```json
{
  "id": 1,
  "title": "Important Community Update",
  "description": "New community guidelines will be implemented next week",
  "language": "ENGLISH",
  "endTime": "2025-08-30T23:59:59",
  "createdAt": "2025-08-10T10:30:00",
  "updatedAt": "2025-08-10T10:30:00"
}
```

---

### 2. Get Announcement by ID

**Endpoint:** `GET /api/announcements/{id}`

**Description:** Retrieve a specific announcement by ID.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Announcement ID

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (Announcement not found)

---

### 3. Get All Announcements

**Endpoint:** `GET /api/announcements`

**Description:** Retrieve all announcements with pagination.

**Authentication:** Required

**Query Parameters:**
- `page` (int, optional): Page number (default: 0)
- `size` (int, optional): Page size (default: 10)
- `sort` (string, optional): Sort criteria

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 4. Get Active Announcements

**Endpoint:** `GET /api/announcements/active`

**Description:** Retrieve all currently active announcements.

**Authentication:** Required

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 5. Get Announcements by Language

**Endpoint:** `GET /api/announcements/language/{language}`

**Description:** Retrieve announcements filtered by language.

**Authentication:** Required

**Path Parameters:**
- `language` (Language): Language enum value

**Query Parameters:**
- `page` (int, optional): Page number (default: 0)
- `size` (int, optional): Page size (default: 10)

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 6. Search Announcements

**Endpoint:** `GET /api/announcements/search`

**Description:** Search announcements by keyword.

**Authentication:** Required

**Query Parameters:**
- `keyword` (String): Search keyword
- `page` (int, optional): Page number (default: 0)
- `size` (int, optional): Page size (default: 10)

**Response:**
- **Status Code:** `200 OK` (Success)

---

### 7. Update Announcement

**Endpoint:** `PUT /api/announcements/{id}`

**Description:** Update an existing announcement.

**Authentication:** Required (Creator or Admin role)

**Path Parameters:**
- `id` (Long): Announcement ID

**Request Body:** Same as Create Announcement

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `404 Not Found` (Announcement not found)
- **Status Code:** `403 Forbidden` (Not authorized to update)

---

### 8. Delete Announcement

**Endpoint:** `DELETE /api/announcements/{id}`

**Description:** Delete an announcement.

**Authentication:** Required (Creator or Admin role)

**Path Parameters:**
- `id` (Long): Announcement ID

**Response:**
- **Status Code:** `204 No Content` (Success)
- **Status Code:** `404 Not Found` (Announcement not found)
- **Status Code:** `403 Forbidden` (Not authorized to delete)

---

### 9. Mark Announcement as Viewed

**Endpoint:** `POST /api/announcements/{id}/view`

**Description:** Mark an announcement as viewed by the current user.

**Authentication:** Required

**Path Parameters:**
- `id` (Long): Announcement ID

**Response:**
- **Status Code:** `200 OK` (Success)

---

## Data Transfer Objects (DTOs)

### UserRegistrationRequestDto
```json
{
  "email": "string (required)",
  "password": "string (required)",
  "phoneNumber": "string (required)",
  "firstName": "string (required)"
}
```

### LoginRequestDto
```json
{
  "emailOrPhone": "string (required) - Can be email or phone number",
  "password": "string (required)"
}
```

### TokenRefreshRequestDto
```json
{
  "refreshToken": "string (required)"
}
```

### UserProfileCompletionRequestDto
```json
{
  "lastName": "string (optional)",
  "middleName": "string (optional)",
  "profileUrl": "string (optional)",
  "location": "LocationDto (optional)"
}
```

### UserUpdateRequestDto
```json
{
  "firstName": "string (optional)",
  "lastName": "string (optional)",
  "middleName": "string (optional)",
  "phoneNumber": "string (optional)",
  "profileUrl": "string (optional)"
}
```

### IssueRequestDto
```json
{
  "title": "string (required, max 255 characters)",
  "description": "string (optional, max 2000 characters)",
  "language": "enum (required) - ENGLISH, FRENCH, KINYARWANDA, etc.",
  "category": "string (optional)",
  "isPrivate": "boolean (optional, default: false)",
  "createdById": "Long (required)",
  "assignedToId": "Long (optional)",
  "location": "LocationRequestDto (optional)",
  "attachments": "List<AttachmentRequestDto> (optional)"
}
```

### CommentRequestDto
```json
{
  "text": "string (required, max 2000 characters)",
  "isPrivate": "boolean (optional, default: false)",
  "userId": "Long (required)",
  "postId": "Long (required)",
  "postType": "enum (required) - ISSUE, RESPONSE, etc."
}
```

### ResponseRequestDto
```json
{
  "postType": "enum (required) - ISSUE, etc.",
  "postId": "Long (required)",
  "message": "string (optional)",
  "language": "enum (optional) - ENGLISH, FRENCH, KINYARWANDA, etc.",
  "isPublic": "boolean (optional, default: true)",
  "status": "enum (optional) - PENDING, IN_PROGRESS, RESOLVED, etc.",
  "attachments": "List<AttachmentRequestDto> (optional)"
}
```

### TopicRequestDto
```json
{
  "title": "string (required, max 255 characters)",
  "description": "string (required, max 5000 characters)",
  "tags": "List<string> (optional)",
  "language": "enum (required) - ENGLISH, FRENCH, KINYARWANDA, etc.",
  "fucusLocation": "LocationRequestDto (optional)",
  "taggedUserIds": "List<Long> (optional)",
  "attachments": "List<AttachmentRequestDto> (optional)"
}
```

### TopicReplyRequestDto
```json
{
  "description": "string (required, max 5000 characters)",
  "tags": "List<string> (optional)",
  "language": "enum (required) - ENGLISH, FRENCH, KINYARWANDA, etc.",
  "topicId": "Long (required)",
  "parentReplyId": "Long (optional)",
  "attachments": "List<AttachmentRequestDto> (optional)"
}
```

### CreatePollRequestDto
```json
{
  "title": "string (required)",
  "description": "string (optional)",
  "options": "List<string> (required, at least one option)",
  "expiresAt": "LocalDateTime (optional) - ISO format: 2025-08-20T23:59:59"
}
```

### PollResponseRequestDto
```json
{
  "pollId": "Long (required)",
  "selectedOptionId": "Long (required)"
}
```

### CreateSurveyRequestDto
```json
{
  "title": "string (required)",
  "description": "string (optional)",
  "questions": "List<SurveyQuestionRequestDto> (required, at least one)",
  "expiresAt": "LocalDateTime (optional) - ISO format: 2025-08-30T23:59:59"
}
```

### SurveyQuestionRequestDto
```json
{
  "questionText": "string (required)",
  "questionType": "enum (required) - QuestionType",
  "isRequired": "boolean (optional, default: false)",
  "questionOrder": "int (optional)",
  "options": "List<string> (optional, for choice questions)",
  "attachments": "List<AttachmentRequestDto> (optional)"
}
```

### SurveySubmissionRequestDto
```json
{
  "surveyId": "Long (required)",
  "answers": "List<SurveyAnswerRequestDto> (required, at least one)"
}
```

### SurveyAnswerRequestDto
```json
{
  "questionId": "Long (required)",
  "selectedOptionId": "Long (optional, for single choice)",
  "selectedOptionIds": "List<Long> (optional, for multiple choice)",
  "textAnswer": "string (optional, for text questions)"
}
```

### LinkIssueRequestDto
```json
{
  "linkedIssueId": "Long (required)",
  "linkType": "string (optional) - RELATED, DUPLICATE, etc."
}
```

### LocationRequestDto
```json
{
  "district": "string (optional)",
  "sector": "string (optional)",
  "cell": "string (optional)",
  "village": "string (optional)",
  "latitude": "double (optional)",
  "longitude": "double (optional)"
}
```

### AttachmentRequestDto
```json
{
  "url": "string (required)",
  "type": "enum (required) - AttachmentType",
  "description": "string (optional)"
}
```

### AuthResponseDto
```json
{
  "accessToken": "string",
  "refreshToken": "string",
  "user": "UserResponseDto"
}
```

### TokenRefreshResponseDto
```json
{
  "accessToken": "string",
  "refreshToken": "string"
}
```

### UserResponseDto
```json
{
  "id": "Long",
  "firstName": "string",
  "lastName": "string",
  "middleName": "string",
  "phoneNumber": "string",
  "email": "string",
  "profileUrl": "string",
  "role": "enum (USER, ADMIN, DISTRICT_LEADER, etc.)",
  "location": "LocationResponseDto"
}
```

### IssueResponseDto
```json
{
  "id": "Long",
  "title": "string",
  "description": "string",
  "language": "enum",
  "category": "string",
  "createdBy": "UserResponseDto",
  "assignedTo": "UserResponseDto",
  "location": "LocationResponseDto",
  "attachments": "List<AttachmentResponseDto>",
  "responses": "List<ResponseResponseDto>",
  "comments": "List<CommentResponseDto>",
  "parent": "IssueResponseDto",
  "links": "List<IssueResponseDto>",
  "likes": "int",
  "followers": "int",
  "isLikedByUser": "boolean",
  "isFollowedByUser": "boolean",
  "isPrivate": "boolean",
  "createdAt": "string (ISO date)",
  "updatedAt": "string (ISO date)"
}
```

### CommentResponseDto
```json
{
  "id": "Long",
  "content": "string",
  "createdAt": "string (ISO date)",
  "updatedAt": "string (ISO date)",
  "postId": "Long",
  "postType": "enum",
  "user": "UserResponseDto",
  "children": "List<CommentResponseDto>",
  "hasvoted": "boolean",
  "upvotes": "int",
  "downvotes": "int"
}
```

### ResponseResponseDto
```json
{
  "id": "Long",
  "postType": "enum",
  "postId": "Long",
  "responder": "UserResponseDto",
  "message": "string",
  "language": "enum",
  "isPublic": "boolean",
  "createdAt": "string (ISO date)",
  "status": "enum",
  "attachments": "List<AttachmentResponseDto>",
  "comments": "List<CommentResponseDto>",
  "upvoteCount": "int",
  "downvoteCount": "int",
  "hasUpvoted": "boolean",
  "hasDownvoted": "boolean"
}
```

### TopicResponseDto
```json
{
  "id": "Long",
  "title": "string",
  "description": "string",
  "tags": "List<string>",
  "createdBy": "UserResponseDto",
  "language": "enum",
  "focusLocation": "LocationResponseDto",
  "taggedUsers": "List<UserResponseDto>",
  "createdAt": "LocalDateTime",
  "updatedAt": "LocalDateTime",
  "focusLevel": "string",
  "location": "LocationResponseDto",
  "attachments": "List<AttachmentResponseDto>",
  "upvoteCount": "int",
  "downvoteCount": "int",
  "followerCount": "int",
  "hasRegionalFocus": "boolean",
  "replycount": "int"
}
```

### TopicReplyResponseDto
```json
{
  "id": "Long",
  "description": "string",
  "tags": "List<string>",
  "createdBy": "UserResponseDto",
  "language": "enum",
  "topicId": "Long",
  "parentReplyId": "Long",
  "childReplies": "List<TopicReplyResponseDto>",
  "createdAt": "LocalDateTime",
  "updatedAt": "LocalDateTime",
  "attachments": "List<AttachmentResponseDto>",
  "upvoteCount": "int",
  "downvoteCount": "int",
  "replyDepth": "int"
}
```

### PollResponseDto
```json
{
  "id": "Long",
  "title": "string",
  "description": "string",
  "creatorName": "string",
  "isActive": "boolean",
  "expiresAt": "LocalDateTime",
  "createdAt": "LocalDateTime",
  "options": "List<PollOptionResponseDto>",
  "hasUserResponded": "boolean",
  "userSelectedOptionId": "Long",
  "totalResponses": "int"
}
```

### PollOptionResponseDto
```json
{
  "id": "Long",
  "optionText": "string",
  "voteCount": "int",
  "percentage": "double"
}
```

### PollStatsResponseDto
```json
{
  "pollId": "Long",
  "title": "string",
  "totalResponses": "int",
  "optionStats": "List<OptionStatsDto>",
  "createdAt": "LocalDateTime"
}
```

### OptionStatsDto
```json
{
  "optionId": "Long",
  "optionText": "string",
  "count": "int",
  "percentage": "double"
}
```

### SurveyResponseDto
```json
{
  "id": "Long",
  "title": "string",
  "description": "string",
  "creatorName": "string",
  "isActive": "boolean",
  "expiresAt": "LocalDateTime",
  "createdAt": "LocalDateTime",
  "questions": "List<SurveyQuestionResponseDto>",
  "hasUserSubmitted": "boolean",
  "totalSubmissions": "int"
}
```

### SurveyQuestionResponseDto
```json
{
  "id": "Long",
  "questionText": "string",
  "questionType": "enum - QuestionType",
  "isRequired": "boolean",
  "questionOrder": "int",
  "options": "List<QuestionOptionResponseDto>",
  "attachments": "List<AttachmentResponseDto>"
}
```

### QuestionOptionResponseDto
```json
{
  "id": "Long",
  "optionText": "string",
  "optionOrder": "int"
}
```

### SurveySubmissionResponseDto
```json
{
  "id": "Long",
  "surveyId": "Long",
  "surveyTitle": "string",
  "isCompleted": "boolean",
  "createdAt": "LocalDateTime",
  "updatedAt": "LocalDateTime",
  "answers": "List<SurveyAnswerResponseDto>"
}
```

### SurveyAnswerResponseDto
```json
{
  "id": "Long",
  "questionId": "Long",
  "questionText": "string",
  "questionType": "enum - QuestionType",
  "selectedOptionId": "Long",
  "selectedOptionText": "string",
  "selectedOptionsText": "List<string>",
  "textAnswer": "string",
  "answeredAt": "LocalDateTime"
}
```

### SurveyStatsResponseDto
```json
{
  "surveyId": "Long",
  "title": "string",
  "totalSubmissions": "int",
  "completedSubmissions": "int",
  "questionStats": "List<QuestionStatsDto>",
  "createdAt": "LocalDateTime"
}
```

### QuestionStatsDto
```json
{
  "questionId": "Long",
  "questionText": "string",
  "questionType": "enum - QuestionType",
  "totalAnswers": "int",
  "optionStats": "List<OptionStatsDto>",
  "textAnswers": "List<string>"
}
```

### LocationResponseDto
```json
{
  "id": "Long",
  "district": "string",
  "sector": "string",
  "cell": "string",
  "village": "string",
  "latitude": "double",
  "longitude": "double"
}
```

### AttachmentResponseDto
```json
{
  "id": "Long",
  "url": "string",
  "type": "enum - AttachmentType",
  "description": "string"
}
```

---

## Error Handling

All endpoints follow consistent error handling patterns:

- **400 Bad Request**: Invalid request data or validation errors
- **401 Unauthorized**: Authentication required or invalid credentials
- **404 Not Found**: Resource not found
- **500 Internal Server Error**: Server-side errors

---

## USSD Controller (`/api/ussd`)

### 1. Process USSD Request

**Endpoint:** `POST /api/ussd`

**Description:** Process USSD requests from mobile users for basic system access.

**Authentication:** Not required (USSD gateway access)

**Request Body:**
```json
{
  "sessionId": "12345",
  "phoneNumber": "+250788123456",
  "text": "1*2*3",
  "serviceCode": "*123#"
}
```

**Response:**
- **Status Code:** `200 OK` (Success)

**Success Response Body:**
```json
{
  "sessionId": "12345",
  "message": "Welcome to CES\n1. Report Issue\n2. View Issues\n3. Community Topics\n4. Exit",
  "status": "CON"
}
```

---

### 2. USSD Menu Navigation

**Endpoint:** `POST /api/ussd/menu`

**Description:** Handle USSD menu navigation and user input processing.

**Authentication:** Not required

**Request Body:**
```json
{
  "sessionId": "12345",
  "phoneNumber": "+250788123456",
  "text": "1",
  "serviceCode": "*123#"
}
```

**Response:**
- **Status Code:** `200 OK` (Success)

---

## IssueExport Controller (`/api/issue-export`)

### 1. Export Issues to CSV

**Endpoint:** `GET /api/issue-export/csv`

**Description:** Export issues data to CSV format for analysis.

**Authentication:** Required (Admin role)

**Query Parameters:**
- `startDate` (String, optional): Start date filter (ISO format)
- `endDate` (String, optional): End date filter (ISO format)
- `status` (String, optional): Issue status filter
- `location` (String, optional): Location filter

**Response:**
- **Status Code:** `200 OK` (Success)
- **Content-Type:** `text/csv`

---

### 2. Export Issues to Excel

**Endpoint:** `GET /api/issue-export/excel`

**Description:** Export issues data to Excel format for analysis.

**Authentication:** Required (Admin role)

**Query Parameters:**
- `startDate` (String, optional): Start date filter (ISO format)
- `endDate` (String, optional): End date filter (ISO format)
- `status` (String, optional): Issue status filter
- `location` (String, optional): Location filter

**Response:**
- **Status Code:** `200 OK` (Success)
- **Content-Type:** `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`

---

## EmailTest Controller (`/api/email-test`)

### 1. Test Email Configuration

**Endpoint:** `POST /api/email-test/send`

**Description:** Send a test email to verify email system configuration.

**Authentication:** Required (Admin role)

**Request Body:**
```json
{
  "to": "test@example.com",
  "subject": "Test Email",
  "body": "This is a test email from CES system"
}
```

**Response:**
- **Status Code:** `200 OK` (Success)
- **Status Code:** `500 Internal Server Error` (Email configuration error)

**Success Response Body:**
```json
{
  "message": "Test email sent successfully",
  "timestamp": "2025-08-10T10:30:00"
}
```

---

## Usage Examples

### cURL Examples

#### Register a new user:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "securePassword123",
    "phoneNumber": "+1234567890",
    "firstName": "John"
  }'
```

#### Login:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "emailOrPhone": "user@example.com",
    "password": "securePassword123"
  }'
```

#### Get user profile:
```bash
curl -X GET http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

#### Create an issue:
```bash
curl -X POST http://localhost:8080/api/issues \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "title": "Water shortage in downtown area",
    "description": "Residents have been without water for 3 days",
    "language": "ENGLISH",
    "category": "INFRASTRUCTURE",
    "isPrivate": false,
    "createdById": 1,
    "location": {
      "district": "Nyarugenge",
      "sector": "Nyamirambo",
      "cell": "Biryogo",
      "village": "Umudugudu wa Mbaye"
    }
  }'
```

#### Get all issues:
```bash
curl -X GET http://localhost:8080/api/issues \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

#### Add comment to issue:
```bash
curl -X POST http://localhost:8080/api/issues/1/comments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "text": "This is a serious issue that needs immediate attention",
    "isPrivate": false
  }'
```

#### Create response to issue:
```bash
curl -X POST http://localhost:8080/api/responses \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "postType": "ISSUE",
    "postId": 1,
    "message": "We are working on resolving this issue",
    "language": "ENGLISH",
    "isPublic": true,
    "status": "IN_PROGRESS"
  }'
```

#### Upvote a response:
```bash
curl -X POST http://localhost:8080/api/responses/1/upvote \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

#### Create a topic:
```bash
curl -X POST http://localhost:8080/api/topics?userId=1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "title": "Community Development Initiative",
    "description": "Let us discuss ways to improve our community infrastructure",
    "tags": ["community", "development", "infrastructure"],
    "language": "ENGLISH",
    "fucusLocation": {
      "district": "Nyarugenge",
      "sector": "Nyamirambo",
      "cell": "Biryogo",
      "village": "Umudugudu wa Mbaye"
    },
    "taggedUserIds": [2, 3, 5]
  }'
```

#### Search topics:
```bash
curl -X GET "http://localhost:8080/api/topics/search?keyword=water&page=0&size=10" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

#### Get topics by user:
```bash
curl -X GET "http://localhost:8080/api/topics/user/1?page=0&size=10" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

#### Get all topics with pagination:
```bash
curl -X GET "http://localhost:8080/api/topics?page=0&size=20&sort=createdAt,desc" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

#### Create a poll:
```bash
curl -X POST http://localhost:8080/api/polls \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "title": "Should we install new streetlights in the neighborhood?",
    "description": "Community poll to decide on streetlight installation",
    "options": [
      "Yes, install new LED streetlights",
      "No, current lighting is sufficient",
      "Install solar-powered lights instead"
    ],
    "expiresAt": "2025-08-20T23:59:59"
  }'
```

#### Vote on a poll:
```bash
curl -X POST http://localhost:8080/api/polls/respond \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "pollId": 1,
    "selectedOptionId": 1
  }'
```

#### Get poll statistics:
```bash
curl -X GET http://localhost:8080/api/polls/1/stats \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

#### Get my created polls:
```bash
curl -X GET "http://localhost:8080/api/polls/my-polls?page=0&size=10" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

#### Toggle poll status:
```bash
curl -X PATCH http://localhost:8080/api/polls/1/toggle-status \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

#### Create a survey:
```bash
curl -X POST http://localhost:8080/api/surveys \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "title": "Community Health Assessment Survey",
    "description": "Help us understand the health needs of our community",
    "questions": [
      {
        "questionText": "How would you rate the healthcare services?",
        "questionType": "SINGLE_CHOICE",
        "isRequired": true,
        "questionOrder": 1,
        "options": ["Excellent", "Good", "Fair", "Poor"]
      }
    ],
    "expiresAt": "2025-08-30T23:59:59"
  }'
```

#### Submit survey response:
```bash
curl -X POST http://localhost:8080/api/surveys/submit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "surveyId": 1,
    "answers": [
      {
        "questionId": 1,
        "selectedOptionId": 2,
        "textAnswer": null
      }
    ]
  }'
```

#### Get survey statistics:
```bash
curl -X GET http://localhost:8080/api/surveys/1/stats \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

#### Save survey draft:
```bash
curl -X POST http://localhost:8080/api/surveys/draft \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "surveyId": 1,
    "answers": [
      {
        "questionId": 1,
        "selectedOptionId": 2
      }
    ]
  }'
```

#### Get my survey submissions:
```bash
curl -X GET http://localhost:8080/api/surveys/1/my-submission \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```