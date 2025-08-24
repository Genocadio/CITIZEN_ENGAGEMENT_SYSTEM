# Database Schema Documentation

This document provides a comprehensive overview of the CES (Citizen Engagement System) database schema, including entity relationships, table structures, and design patterns.

## 📊 Database Overview

The CES database is designed to support a comprehensive citizen engagement platform with the following core functionalities:
- User management with role-based access control
- Issue tracking and reporting
- Community discussions (Topics & Replies)
- Polls and surveys
- Announcements system
- Location-based services
- File attachments
- Comment and response system
- USSD integration for mobile access
- Email notification system

## 🏗️ Entity Relationship Overview

### Core Entities
- **User**: Central user management with role-based access
- **Location**: Hierarchical location system (District → Sector → Cell → Village)
- **Issue**: Problem reporting and tracking with escalation support
- **Topic**: Community discussion threads with regional focus
- **Poll**: Simple polling system for quick community feedback
- **Survey**: Comprehensive survey system with multiple question types
- **Announcement**: Official announcements with multi-language support

### Supporting Entities
- **Comment**: Universal commenting system with nested replies
- **Response**: Official responses from authorities to issues/comments
- **Attachment**: File attachment system supporting multiple file types
- **TopicReply**: Nested replies to topics with threading support
- **Coordinate**: GPS coordinates for location-based services

## 📋 Detailed Entity Descriptions

### User Entity
```sql
Table: users
```
**Purpose**: Manages all system users with role-based access control.

**Key Fields**:
- `id` (Primary Key)
- `first_name`, `last_name`, `middle_name`
- `email` (Unique identifier)
- `phone_number`
- `password` (Encrypted)
- `profile_url`
- `language` (ENUM: Language preferences)
- `role` (ENUM: User roles - CITIZEN, LEADER, ADMIN, SUPER_ADMIN)
- `location_id` (Foreign Key to Location)

**Relationships**:
- Many-to-One with Location
- One-to-Many with Issues (as creator/assignee)
- One-to-Many with Topics, Polls, Surveys, Announcements
- Many-to-Many with various voting/following relationships

### Location Entity
```sql
Table: locations
```
**Purpose**: Hierarchical location system supporting Rwanda's administrative structure.

**Key Fields**:
- `id` (Primary Key)
- `district` (Required)
- `sector` (Required)
- `cell` (Optional)
- `village` (Optional)

**Constraints**:
- Unique constraints ensure proper hierarchy
- Village requires Cell to be present
- District and Sector are always required

**Relationships**:
- One-to-Many with Coordinates (GPS data)
- One-to-Many with Users
- One-to-Many with Issues (location-based reporting)

### Issue Entity
```sql
Table: issues
```
**Purpose**: Central issue tracking system for citizen-reported problems.

**Key Fields**:
- `id` (Primary Key)
- `title`, `description`
- `language` (ENUM)
- `issue_type` (ENUM: IssueType)
- `issue_status` (ENUM: IssueStatus, defaults to RECEIVED)
- `last_status_update_time` (Timestamp of last status change)
- `escalation_time` (Timestamp when issue was escalated)
- `ticket_id` (Unique ticket identifier)
- `category`
- `is_private` (Boolean)
- `created_by` (Foreign Key to User)
- `assigned_to` (Foreign Key to User)
- `location_id` (Foreign Key to Location)
- `parent_issue_id` (Self-referencing for sub-issues)

**Relationships**:
- Many-to-One with User (creator and assignee)
- Many-to-One with Location
- Self-referencing (parent-child issues)
- One-to-Many with Responses, Comments, Attachments
- Many-to-Many with Users (likes, followers)
- Many-to-Many with other Issues (linked issues)

### Topic Entity
```sql
Table: topics
```
**Purpose**: Community discussion system with threaded conversations and regional focus.

**Key Fields**:
- `id` (Primary Key)
- `title`, `description`
- `tags` (ElementCollection)
- `created_by_id` (Foreign Key to User)
- `language` (ENUM)
- `focus_location_id` (Foreign Key to Location)
- `created_at`, `updated_at`

**Relationships**:
- Many-to-One with User (creator)
- Many-to-One with Location (regional focus)
- One-to-Many with TopicReply
- Many-to-Many with Users (upvotes, downvotes, followers, tagged users)

### TopicReply Entity
```sql
Table: topic_replies
```
**Purpose**: Nested reply system for topic discussions with threading support.

**Key Fields**:
- `id` (Primary Key)
- `description`
- `tags` (ElementCollection)
- `created_by_id` (Foreign Key to User)
- `language` (ENUM)
- `topic_id` (Foreign Key to Topic)
- `parent_reply_id` (Self-referencing)
- `created_at`, `updated_at`

**Relationships**:
- Many-to-One with User (creator)
- Many-to-One with Topic
- Self-referencing (nested replies)
- Many-to-Many with Users (upvotes, downvotes)

### Poll System

#### Poll Entity
```sql
Table: polls
```
**Purpose**: Simple polling system for quick community feedback.

**Key Fields**:
- `id` (Primary Key)
- `title`, `description`
- `creator_id` (Foreign Key to User)
- `is_active` (Boolean)
- `expires_at`
- `created_at`, `updated_at`

#### PollOption Entity
```sql
Table: poll_options
```
**Purpose**: Available options for each poll.

#### PollResponse Entity
```sql
Table: poll_responses
```
**Purpose**: User responses to polls.
**Constraints**: Unique constraint on (poll_id, user_id) - one response per user per poll.

### Survey System

#### Survey Entity
```sql
Table: surveys
```
**Purpose**: Comprehensive survey system with multiple question types and draft support.

#### SurveyQuestion Entity
```sql
Table: survey_questions
```
**Purpose**: Individual questions within surveys.

**Key Fields**:
- `question_text`
- `question_type` (ENUM: QuestionType)
- `is_required` (Boolean)
- `question_order` (Integer)

#### QuestionOption Entity
```sql
Table: question_options
```
**Purpose**: Available options for choice-based questions.

#### SurveySubmission Entity
```sql
Table: survey_submissions
```
**Purpose**: User survey submissions with draft support.
**Constraints**: Unique constraint on (survey_id, user_id).

#### SurveyAnswer Entity
```sql
Table: survey_answers
```
**Purpose**: Individual answers within survey submissions.

**Key Fields**:
- `selected_option_id` (For single choice)
- `selected_options` (JSON for multiple choice)
- `text_answer` (For text input)

### Announcement Entity
```sql
Table: announcements
```
**Purpose**: Official announcements from authorities with multi-language support.

**Key Fields**:
- `id` (Primary Key)
- `title`, `description`
- `language` (ENUM)
- `end_time` (Expiration)
- `created_at`, `updated_at`

**Relationships**:
- Many-to-Many with Users (viewers tracking)
- One-to-Many with Attachments

### Universal Support Systems

#### Comment Entity
```sql
Table: comments
```
**Purpose**: Universal commenting system for any post type with nested replies.

**Key Fields**:
- `text`
- `is_private` (Boolean)
- `user_id` (Foreign Key to User)
- `post_id` (Generic foreign key)
- `post_type` (ENUM: PostType)
- `parent_comment_id` (Self-referencing for nested comments)

**Relationships**:
- Self-referencing (nested comments)
- Many-to-Many with Users (upvotes, downvotes)

#### Response Entity
```sql
Table: responses
```
**Purpose**: Official responses from authorities to issues/comments.

**Key Fields**:
- `post_type`, `post_id` (Generic reference)
- `responder_id` (Foreign Key to User)
- `message`
- `language` (ENUM)
- `is_public` (Boolean)
- `status` (ENUM: Status)

#### Attachment Entity
```sql
Table: attachments
```
**Purpose**: Universal file attachment system supporting multiple file types.

**Key Fields**:
- `url`
- `type` (ENUM: AttachmentType)
- `description`
- `parent_id` (Generic foreign key)
- `parent_type` (ENUM: PostType)

### Coordinate Entity
```sql
Table: coordinates
```
**Purpose**: GPS coordinates for locations.

## 🔄 Key Relationships & Patterns

### Polymorphic Relationships
The system uses polymorphic relationships for:
- **Comments**: Can be attached to any post type (Issues, Topics, Responses)
- **Attachments**: Can be attached to any entity type
- **Responses**: Can respond to various post types

### Self-Referencing Relationships
Several entities support hierarchical structures:
- **Issues**: Parent-child issue relationships
- **Topics/TopicReplies**: Nested discussion threads
- **Comments**: Nested comment threads
- **Locations**: Hierarchical location structure

### Many-to-Many Relationships
Used extensively for:
- User interactions (upvotes, downvotes, follows, likes)
- Issue linking
- Announcement view tracking

### Audit Trail
Most entities include:
- `created_at` (with @CreationTimestamp)
- `updated_at` (with @UpdateTimestamp)

## 🏛️ Database Design Principles

### 1. Normalization
- Proper normalization to reduce redundancy
- Separate entities for related but distinct concepts

### 2. Flexibility
- Generic attachment system
- Polymorphic comment/response system
- Extensible enum-based categorization

### 3. Performance Considerations
- Strategic use of fetch types (LAZY vs EAGER)
- Proper indexing on foreign keys
- Unique constraints for business rules

### 4. Data Integrity
- Foreign key constraints
- Validation at entity level
- Business rule enforcement through constraints

### 5. Internationalization
- Language enum support across entities
- Multi-language content support

## 📚 Enum Definitions

### Language
- ENGLISH
- FRENCH
- KINYARWANDA

### Role
- CITIZEN
- LEADER
- ADMIN
- SUPER_ADMIN

### PostType
- ISSUE
- TOPIC
- ANNOUNCEMENT
- COMMENT
- RESPONSE
- SURVEY
- POLL

### AttachmentType
- IMAGE
- DOCUMENT
- VIDEO
- AUDIO

### QuestionType
- SINGLE_CHOICE
- MULTIPLE_CHOICE
- TEXT_INPUT
- RATING

### Status
- PENDING
- IN_PROGRESS
- RESOLVED
- CLOSED

### IssueStatus
- RECEIVED
- UNDER_REVIEW
- IN_PROGRESS
- RESOLVED
- ESCALATED
- CLOSED

### IssueType
- BUG
- FEATURE_REQUEST
- COMPLAINT
- INQUIRY
- OTHER

## 🚀 Production Deployment

### Current Deployment
The CES backend is currently deployed in production using Docker Compose on Digital Ocean:

- **Domain**: `api.nexxserve.tech`
- **Admin Panel**: `api.nexxserve.tech/admin`
- **Portainer**: `api.nexxserve.tech:9000`
- **HTTPS**: Configured with Nginx reverse proxy

### Database Status
- **Current**: H2 in-memory database (development/testing)
- **Planned**: Migration to production database (PostgreSQL/MySQL)

---

*This documentation reflects the current state of the database schema and will be updated as the system evolves.*