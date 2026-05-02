OzBound 🦘
OzBound is a proof-of-concept Android application designed to act as an AI-powered co-pilot for job hunting and networking. Built as an exploration into modern Android architecture, offline-first syncing, and LLM integration.

🛠 Tech Stack
UI: Kotlin + Jetpack Compose (Material 3)

Architecture: Clean Architecture (Domain, Data, UI layers) with MVVM

Dependency Injection: Dagger Hilt

Local Database: Room (SQLite)

Remote Database & Sync: Supabase (PostgreSQL) via REST API

AI Integration: Gemini Flash API (Task extraction & chat)

Background Processing: Kotlin Coroutines & Dispatchers.IO

🏗 System Architecture
The app uses an offline-first approach, prioritizing local writes to Room, followed by a background sync queue to Supabase.

Code snippet
graph TD
    A[User/Share Intent] --> B(OzBound UI)
    B --> C{Sync Manager}
    C -->|Local First| D[(Room DB)]
    C -->|Background ACK| E[Supabase]
    F[LinkedIn CSV] -->|Parser| D
    G[Gemini Flash] -->|JSON Task Extractor| B
    B --> H[Analytics Dashboard]
🚀 Key Features
Share-to-App: Captures job URLs via Android's native share sheet to minimize data-entry friction.

Network Mapping: Parses LinkedIn Connections.csv locally to identify 1st-degree connections at target companies.

Passive EA (AI): Uses Gemini to extract structured JSON data (due dates, tasks, priorities) from natural language inputs without interrupting the user workflow.

Robust Sync: Implements a per-row ACK (acknowledgment) queue to ensure data integrity during spotty network connections.

🧠 Product Thinking & Learnings
This project served as a foundational practice in bridging product strategy with technical execution:

Friction vs. Value: Prioritized native OS integrations (Share intents) over complex in-app web scrapers.

AI as a Utility, Not a Gimmick: Framed the LLM to return strict JSON for background tasks rather than just open-ended chat, turning it into a functional utility.

State Management: Explored the complexities of keeping a local Room database in sync with a remote PostgreSQL instance, leading to the implementation of the dirty flag retry mechanism.

⚙️ Setup & Installation
To run this project locally, you must provide your own API keys.
Create a local.properties file in the root directory:

Properties
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_ANON_KEY=your_anon_key
GEMINI_API_KEY=your_gemini_key
(Note: Ensure local.properties is included in your .gitignore)