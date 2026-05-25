# GameHub

GameHub is a professional desktop application designed as a cinematic game library and social hub. Built in Java utilizing Swing, MigLayout, and the FlatLaf modern dark theme, the application delivers a premium, dashboard-like user experience where users can manage their local games catalog, automatically enrich game metadata from external APIs, track accomplishments, and interact through a localized social activity feed.

---

## Features

### 1. Cinematic Game Library
*   **Media-Rich Detail Panel**: Displays game details including dynamic banner header scaling, platform metadata, launch statistics, and descriptions.
*   **API Data Enrichment**: Automatically queries Steam Store and IGDB APIs to fetch game banners, summaries, release dates, and screenshot URLs based on folder name extraction.
*   **Shell Execution Integration**: Launches local game executables and Windows shortcuts (`.lnk` files) natively by executing them inside their parent directories to prevent asset-loading crashes.
*   **Contextual Actions**: Supports managing the catalog via right-click contextual menus enabling game modification and deletion directly from the game listing.

### 2. Social Hub & Profile Customization
*   **Profile Customization**: Users can configure summaries, custom nicknames, and circular avatar images processed via dynamic 2D graphics masking.
*   **Interactive Activity Feed**: Allows users to post announcements and updates to a local community feed.
*   **Network List**: Maintain and manage a system of friends.

### 3. Accomplishment Tracking (Achievements)
*   **Event-Driven Badges**: Unlocks achievement milestones automatically based on game launches, posting frequency, catalog size, and first-time registration.
*   **Spotlight Badge**: Highlights the latest achievement on the profile, backed by a list displaying all unlocked badges.

### 4. Serialization & Local Persistence
*   **JSON Storage**: Saves all user data, library contents, friends lists, and unlocked achievements locally in a structured JSON file (`manager.json`).
*   **State Reconstruction**: Automatically restores user configurations, custom profile images, and external header URLs on application startup.

---

## Technical Architecture & Dependencies

The project is structured under a clean modular package architecture to separate the domain logic and persistence layers from the UI representation.

*   **Runtime Environment**: Java Development Kit (JDK) 21.
*   **Build Automation**: Apache Maven.
*   **Look and Feel**: FlatLaf IntelliJ One Dark Theme.
*   **Layout Engine**: MigLayout Swing.
*   **Data Parsing**: JSON-Java (`org.json`).
*   **Web Scraping & Connectivity**: Jsoup for API HTTP calls and metadata extraction.
*   **Utility & Boilerplate Reduction**: Project Lombok.

---

## Package Directory Structure

```text
src/main/java/com/gamehub/
│
├── catalog/                  # Game library management module
│   ├── application/          # Services managing game additions, launches, and sorting
│   ├── domain/               # Game models, genres, and metadata definitions
│   └── infrastructure/api/   # Steam and IGDB API connectors
│
├── identity/                 # User credentials and authentication module
│   ├── application/          # Registration and login control
│   └── domain/               # User objects and sorting tools
│
├── social/                   # Social interaction and achievements module
│   ├── application/          # Achievement validation triggers
│   └── domain/               # Achievements, posts, feeds, and badges
│
├── core/                     # Common core functionality
│   ├── config/               # Environment variable and properties loader
│   ├── storage/              # JSON file read/write operations and StorageService
│   └── utils/                # Image formatting, resource loaders, and helper utilities
│
└── ui/                       # Swing desktop user interface
    ├── auth/                 # Login and registration frames
    ├── library/              # Games list, GameGUI settings dialog, and details viewer
    ├── profile/              # Feed dialogs, edit panels, and social components
    └── CellRenderers         # Custom cell rendering components (GameCellRender, FriendsCellRender)
```

---

## Configuration & Environment Variables

To enable full API data enrichment through Steam and IGDB, you can configure external API keys. The application utilizes `EnvConfig` to load variables from either the system environment or a `.env` file located in the root of the project.

Create a `.env` file in the root directory with the following structure:

```properties
# Steam Store API configuration (optional, for developer key)
STEAM_API_KEY=your_steam_api_key_here

# IGDB API configuration (via Twitch Developer console)
IGDB_CLIENT_ID=your_twitch_client_id_here
<ctrl94>IGDB_CLIENT_SECRET=your_twitch_client_secret_here
```

### Metadata Integration Details
*   **Steam Connector**: Searches store listings via Jsoup parsing and fetches details using the `appdetails` endpoint.
*   **IGDB Connector**: Generates OAuth2 access tokens via Twitch client credentials and executes queries against `/v4/games` for name, genres, summaries, and cover designs.

---

## Persistence and Directories

GameHub saves configuration settings, accounts, and application assets to disk:

1.  **JSON Data Database**: Placed at the root directory inside `manager.json`. It saves users, game details, genres, friends lists, and achievement mappings.
2.  **User Profile Pictures**: Stored as PNG files under `src/com/gamehub/images/profilePictures/` with the file format `<username>_pf.png`.
3.  **Local Game Assets**: Custom cover arts and banner images are stored in their respective local storage folders.

---

## Key Technical Solutions & Bug Fixes

*   **Shortcut execution (.lnk files)**: Standard Java `ProcessBuilder` execution fails with Error 193 when run directly on Windows shortcuts. The launch system wraps executions in `cmd.exe /c start ""` using the target's parent folder as the active working directory, resolving dependency search crashes.
*   **MigLayout constraint exception**: Replaced the invalid MigLayout keyword `min 0` inside `LibraryGUI` with programmatic Swing dimension limits (`setMinimumSize`) to enforce sidebar layouts without runtime exceptions.
*   **Achievement persistence reconciliation**: Restored achievements during account state loading by matching loaded achievements against the memory catalog. This prevents the loss of icons and badge data after application restarts.
*   **Circular Avatars**: Leveraged Java2D `Graphics2D` clip masking with `Ellipse2D` shape constraints to render anti-aliased circular avatars dynamically across headers, profiles, and friends listings.
*   **Profile-Main synchronization**: Implemented a callbacks/references framework that refreshes the main dashboard top bar and avatar instantly whenever the user modifies their details in the settings panel.

---

## Installation and Execution

### Prerequisites
*   Java Development Kit (JDK) 21 or higher.
*   Apache Maven installed and configured in your path (or use the provided wrapper).

### Step 1: Clean and Compile
Build the project to resolve dependencies and compile sources:
```powershell
./mvnw.cmd clean compile
```

### Step 2: Run the Application
Start the desktop application:
```powershell
./mvnw.cmd exec:java
```

### Step 3: Run the Test Suite
Verify that all unit and integration tests (including the MasterIntegrationTest layout verifications) pass successfully:
```powershell
./mvnw.cmd test
```

---

## Licensing
This project is proprietary and intended for personal catalog management. All referenced game titles, images, and headers are trademarked by their respective publishers.
