# OzBound Project Architecture

## Core Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **DI:** Hilt
- **Local Storage:** Room (SQLite)
- **Remote Sync:** Supabase (PostgreSQL via REST)
- **AI Assistant:** Gemini Flash API

## Layering Strategy

OzBound follows a lightweight Clean Architecture split:

- **UI Layer**
  - Compose screens and ViewModels
  - Handles user interactions, renders state, triggers use cases/repository actions
- **Domain Layer**
  - Core models and repository contracts
  - Business intent definitions independent of framework concerns
- **Data Layer**
  - Room entities/DAOs
  - Repository implementations
  - Sync orchestration (`SyncManager`) and connectivity checks
  - Supabase/Gemini service integrations

## Data Reliability Model

- Writes are **local-first** into Room.
- Rows marked `dirty=true` are queued into `sync_queue`.
- `SyncManager` retries queued rows when network is available.
- **Per-row ACK**: each queue item maps to one Room row (`entityType`, `entityId`); row is marked `dirty=false` only after successful 2xx response.
- Pull sync updates local tables from Supabase on refresh/app start.

## Feature Modules

- **Job Tracker**
  - Application pipeline stages and dashboard metrics
- **Referral Finder**
  - LinkedIn CSV ingestion and searchable network
- **Clippy (Passive EA)**
  - Gemini chat, reminder extraction JSON contract, reminders persistence
- **Interview Prep**
  - STAR stories with tags and optional company linkage
- **Company Research Vault**
  - Markdown-style company notes linked to jobs
  - Cheat sheet export (notes + STAR stories)
- **Settling In**
  - Australian essentials checklist persisted locally

## Navigation

- Compose NavHost with bottom navigation for primary modules.
- Share-sheet intent (`ACTION_SEND`) deep-links into New Job flow.
