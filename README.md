
## Project: Pomodoro Study Planner: AI-Powered Time Management Tool

### Project Resource: [[Plannning Board]](https://github.com/users/tom-kenney/projects/1)


![Latest Dashboard](docs/img/Screenshots/Latest-Version/TimerView-DiverseAgenda.png)
### Description:
A time management application based on the Pomodoro Technique, designed to help students manage their study sessions effectively. The AI will assist in creating personalized study plans, breaking tasks into manageable intervals, and providing reminders and motivational messages. This tool aims to enhance productivity and focus by encouraging regular breaks and structured study periods.  

### Key Features:
-  Pomodoro timer with customizable intervals
-  Personalized study plans and task management
-  Reminders and notifications for breaks
-  Progress tracking and performance analysis
-  Motivational messages and tips

### Key Project Documents

- [Project Brief](https://github.com/tom-kenney/Chat-QUT/blob/main/docs/Project%20Brief.docx)
- [Project Report](https://github.com/tom-kenney/Chat-QUT/blob/main/docs/CAB%20302%20Project%20Report.docx)
- [Project Requirements](https://github.com/tom-kenney/Chat-QUT/blob/main/docs/Project%20Requirements.docx)
- [Low Fidelity Prototypes](https://github.com/tom-kenney/Chat-QUT/blob/main/docs/ui/UI%20Sketches.pdf)
- [Medium Fidelity Protoypes](https://github.com/tom-kenney/Chat-QUT/blob/main/docs/ui/medium-fidelity_prototype.png)
- [High Fidelity Prototypes](https://github.com/tom-kenney/Chat-QUT/tree/main/docs/ui/High%20Fidelity%20Prototype)
- [Team Contract](https://github.com/tom-kenney/Chat-QUT/blob/main/docs/CAB%20302%20Team%20Contract.docx)
- [Technical Review of Project](docs/Project/Technical%20Review%20of%20Project.md)

### Use Case Screens:

<details>
<summary><b>Launch Screen</b></summary>

![Launch Screen](docs/img/Screenshots/Latest-Version/LaunchScreen.png)

</details>

<details>
<summary><b>Login</b></summary>

![Login](docs/img/Screenshots/Latest-Version/Login.png)

</details>

<details>
<summary><b>Sign Up</b></summary>

![Sign Up](docs/img/Screenshots/Latest-Version/SignUp[1].png)

![Sign Up2](docs/img/Screenshots/Latest-Version/SignUp[2].png)

![Sign Up](docs/img/Screenshots/Latest-Version/SignUp-ValidEntries[3].png)
</details>

<details>
<summary><b>Project Set Up</b></summary>

![Add Project Screen](docs/img/Screenshots/Latest-Version/ProjectSetUp.png)

![Create New Project](docs/img/Screenshots/Latest-Version/CreateProject.png)

![1 Project Created](docs/img/Screenshots/Latest-Version/ProjectSetUp-1ProjectCreated.png)

![Edit Project](docs/img/Screenshots/Latest-Version/EditProject.png)

</details>

<details>
<summary><b>Timer View</b></summary>

![Empty Agenda](docs/img/Screenshots/Latest-Version/TimerView-EmptyAgenda.png)

![Timer Settings](docs/img/Screenshots/Latest-Version/TimerView-Settings.png)

![Select Alarm Sound](docs/img/Screenshots/Latest-Version/SelectingAlarmSound.png)

![Agenda](docs/img/Screenshots/Latest-Version/TimerView-DiverseAgenda.png)

![Profile Button](docs/img/Screenshots/Latest-Version/ProfileButtonDropdown.png)

</details>

<details>
<summary><b>Tasks View</b></summary>

![Empty Tasks](docs/img/Screenshots/Latest-Version/Tasks-Empty.png)

![Create New Project](docs/img/Screenshots/Latest-Version/Tasks-CreateNewProject.png)

![Create Task - Project Sel.](docs/img/Screenshots/Latest-Version/Tasks-CreateNewTask(ProjectSelection).png)

![Create Task - Date Sel.](docs/img/Screenshots/Latest-Version/Tasks-CreateNewTask(DueDateSelection).png)

![AI Breakdown](docs/img/Screenshots/Latest-Version/Tasks-AfterTaskbreakdown(AI).png)

![Priority Dropdown](docs/img/Screenshots/Latest-Version/Tasks-PriorityDropdown.png)

</details>

<details>
<summary><b>Calendar View</b></summary>

![Day View](docs/img/Screenshots/Latest-Version/Calendar-DayView.png)

![Event Info Modal](docs/img/Screenshots/Latest-Version/Calendar-EventInfoModal.png)

![Calendar Types](docs/img/Screenshots/Latest-Version/Calendar-CalendarTypes.png)

![Week View](docs/img/Screenshots/Latest-Version/Calendar-WeekView.png)

![Month View](docs/img/Screenshots/Latest-Version/Calendar-MonthView.png)

</details>

<details>
<summary><b>Stats View</b></summary>

![Empty](docs/img/Screenshots/Latest-Version/StatsView-Empty.png)

![Today](docs/img/Screenshots/Latest-Version/StatsView-Today.png)

![Week](docs/img/Screenshots/Latest-Version/StatsView-Week.png)

![Month](docs/img/Screenshots/Latest-Version/StatsView-Month.png)

</details>

<details>
<summary><b>Profile View</b></summary>

![New User](docs/img/Screenshots/Latest-Version/ProfileView-NewUser.png)

![Daily User](docs/img/Screenshots/Latest-Version/ProfileView-DailyUser.png)

</details>



**Core Features Implemented**:

```
                    📊 Analytics Dashboard
                         │
        ┌────────────────┼────────────────┐
        │                │                │
  📈 Productivity    📋 Session Stats   🎯 Goal Tracking
   Metrics            & Reports        & Achievement
        │                │                │
        └────────────────┼────────────────┘
                         │
        ┌────────────────┼────────────────┐
        │                │                │
   🤖 AI Enhancement     │         📅 Calendar Integration
        │                │                │
  ┌─ Task Breakdown      │         ┌─ Event Scheduling
  ├─ Motivational       │         ├─ Deadline Visualization
  │   Quotes            │         ├─ CalendarFX Integration
  └─ Ollama Service     │         └─ Monthly/Weekly Views
                        │
                 🎯 ChatQUT Core
                        │
                        │
        ┌───────────────┼───────────────┐
        │               │               │
   ⏰ Pomodoro Timer    │        📋 Task Management
        │               │               │
  ┌─ 25min Focus       │         ┌─ CRUD Operations
  ├─ 5min Breaks       │         ├─ Priority Levels
  ├─ Visual Countdown  │         ├─ Complexity Ratings
  ├─ Sound Alerts      │         ├─ Due Date Tracking
  └─ Session Tracking  │         ├─ Subtask Hierarchy
                       │         └─ Status Management
                       │
                       │
                 📁 Project Organization
                       │
                 ┌─ Color-coded Projects
                 ├─ Task Grouping
                 ├─ Project Analytics
                 └─ Progress Tracking
```

### Feature Breakdown by Category:

#### 🎯 **Core Pomodoro Features**
```
⏰ Timer System
├── 25-minute focused work sessions
├── 5-minute short breaks
├── Visual countdown display
├── Audio notification system
├── Automatic session transitions
└── Session history tracking

🔔 Notification System
├── Multiple sound options (6 different alerts)
├── Visual notifications
├── Session switch alerts
└── Task completion notifications
```

#### 📋 **Task & Project Management**
```
📝 Task Operations
├── Create, Read, Update, Delete (CRUD)
├── Priority assignment (High/Medium/Low)
├── Complexity rating (Simple/Moderate/Complex)
├── Due date management
├── Status tracking (Active/Completed/Overdue)
├── Estimated hours tracking
└── Hierarchical subtask structure

📁 Project Organization
├── Color-coded project system
├── Task grouping by projects
├── Project-specific analytics
├── Progress visualization
└── Project lifecycle management
```

#### 📊 **Analytics & Insights**
```
📈 Productivity Metrics
├── Task completion rates
├── Focus session statistics
├── Time distribution analysis
├── Daily/Weekly/Monthly reports
├── Goal achievement tracking
└── Productivity scoring

📋 Session Analytics
├── Focus vs break time tracking
├── Session count monitoring
├── Productivity trend analysis
├── Time utilization reports
└── Performance insights
```

#### 🤖 **AI-Powered Enhancements**
```
🧠 Ollama Integration
├── Intelligent task breakdown suggestions
├── Context-aware subtask generation
├── Motivational quote generation
├── Asynchronous processing
├── Fallback mechanisms
└── Performance optimization

💡 Smart Suggestions
├── Task complexity analysis
├── Time estimation assistance
├── Productivity recommendations
└── Personalized motivational content
```

#### 📅 **Calendar & Scheduling**
```
🗓️ Calendar System
├── CalendarFX integration
├── Event creation and management
├── Task deadline visualization
├── Monthly and weekly views
├── Drag-and-drop scheduling
└── Event-task linking

⏰ Time Management
├── Deadline tracking
├── Schedule optimization
├── Conflict detection
└── Reminder system
```


## Complete ASCII File Tree

```
📁 ChatQUT (Pomodoro Study Planner)
├── 📄 pom.xml                          # Maven build configuration
├── 🗄️ pomodoro.db                      # SQLite database
├── 📝 README.md                        # Project documentation
├── 📖 docs/                            # Documentation folder
│   ├── 📚 JavaDocs/                    # Generated API documentation
│   │   ├── 📄 index.html
│   │   ├── 📁 com.example.pomodoro/
│   │   └── 📁 resources/
│   ├── 📋 Project/                     # Project management files
│   │   ├── 📄 CAB 302 Project Report.docx
│   │   ├── 📄 Project Brief.docx
│   │   ├── 📁 meeting notes/
│   │   └── 📁 ui/                      # UI design files
│   │       ├── 📁 High Fidelity Prototype/
│   │       └── 📄 UI Sketches.pdf
│   └── 🖼️ img/                         # Documentation images
│       └── 📄 Dashboard.png
├── 💻 src/                             # Source code
│   ├── 📂 main/                        # Main application code
│   │   ├── ☕ java/                    # Java source files
│   │   │   ├── 📄 module-info.java    # Java module definition
│   │   │   └── 📁 com/example/pomodoro/
│   │   │       ├── 🏠 Pomodoro.java   # Main application class
│   │   │       ├── 🤖 ai/             # AI integration package
│   │   │       │   ├── 📄 AITaskBreakdownService.java
│   │   │       │   ├── 📄 OllamaQuery.java
│   │   │       │   ├── 📄 OllamaResponse.java
│   │   │       │   ├── 📄 OllamaResponseFetcher.java
│   │   │       │   ├── 📄 ResponseListener.java
│   │   │       │   └── 📁 impl/
│   │   │       │       └── 📄 OllamaAIService.java
│   │   │       ├── ⚙️ config/         # Configuration & DI
│   │   │       │   ├── 📄 ControllerFactory.java
│   │   │       │   └── 📄 ServiceContainer.java
│   │   │       ├── 🎮 controller/     # UI Controllers (15 files)
│   │   │       │   ├── 📄 NavigationController.java
│   │   │       │   ├── 📄 TimerController.java
│   │   │       │   ├── 📄 TaskController.java
│   │   │       │   ├── 📄 AuthenticationController.java
│   │   │       │   ├── 📄 HomeController.java
│   │   │       │   ├── 📄 ProfileController.java
│   │   │       │   ├── 📄 StatController.java
│   │   │       │   ├── 📄 CalendarController.java
│   │   │       │   ├── 📄 ProjectCreationController.java
│   │   │       │   ├── 📄 TaskCreationController.java
│   │   │       │   ├── 📄 LogInController.java
│   │   │       │   ├── 📄 SignUpController.java
│   │   │       │   ├── 📄 UIStateManager.java
│   │   │       │   ├── 📄 RightPaneManager.java
│   │   │       │   └── 📄 NavigationHelper.java
│   │   │       ├── 📦 dto/            # Data Transfer Objects
│   │   │       │   ├── 📄 TaskCreationRequest.java
│   │   │       │   ├── 📄 EventCreationRequest.java
│   │   │       │   ├── 📄 LoginRequest.java
│   │   │       │   ├── 📄 SignupRequest.java
│   │   │       │   ├── 📄 ProjectCreationRequest.java
│   │   │       │   ├── 📄 ProjectUpdateRequest.java
│   │   │       │   ├── 📄 TaskUpdateRequest.java
│   │   │       │   └── 📄 EventUpdateRequest.java
│   │   │       ├── ⚠️ exception/      # Custom Exceptions
│   │   │       │   ├── 📄 ServiceException.java
│   │   │       │   ├── 📄 RepositoryException.java
│   │   │       │   └── 📄 ValidationException.java
│   │   │       ├── 🏗️ model/          # Domain Models
│   │   │       │   ├── 📄 User.java
│   │   │       │   ├── 📄 Task.java
│   │   │       │   ├── 📄 Project.java
│   │   │       │   ├── 📄 Event.java
│   │   │       │   ├── 📄 SessionRecord.java
│   │   │       │   ├── 📄 TaskStatistics.java
│   │   │       │   ├── 📄 TimerManager.java
│   │   │       │   └── 📄 UserPreferences.java
│   │   │       ├── 🗄️ repository/     # Data Access Layer
│   │   │       │   ├── 📄 UserRepository.java
│   │   │       │   ├── 📄 TaskRepository.java
│   │   │       │   ├── 📄 ProjectRepository.java
│   │   │       │   ├── 📄 EventRepository.java
│   │   │       │   ├── 📄 SessionRepository.java
│   │   │       │   ├── 📁 entity/
│   │   │       │   │   └── 📄 SessionEntity.java
│   │   │       │   └── 📁 impl/       # Repository Implementations
│   │   │       │       ├── 📄 UserRepositoryImpl.java
│   │   │       │       ├── 📄 TaskRepositoryImpl.java
│   │   │       │       ├── 📄 ProjectRepositoryImpl.java
│   │   │       │       ├── 📄 EventRepositoryImpl.java
│   │   │       │       └── 📄 SessionRepositoryImpl.java
│   │   │       ├── ⚡ service/         # Business Logic Layer
│   │   │       │   ├── 📄 UserService.java
│   │   │       │   ├── 📄 TaskService.java
│   │   │       │   ├── 📄 ProjectService.java
│   │   │       │   ├── 📄 EventService.java
│   │   │       │   ├── 📄 AuthenticationService.java
│   │   │       │   ├── 📄 TimerService.java
│   │   │       │   ├── 📄 QuoteService.java
│   │   │       │   ├── 📄 UserSessionService.java
│   │   │       │   ├── 📄 UserSettingsService.java
│   │   │       │   ├── 📄 SessionStatisticsService.java
│   │   │       │   ├── 📄 AIService.java
│   │   │       │   └── 📁 impl/       # Service Implementations
│   │   │       │       ├── 📄 UserServiceImpl.java
│   │   │       │       ├── 📄 TaskServiceImpl.java
│   │   │       │       ├── 📄 ProjectServiceImpl.java
│   │   │       │       ├── 📄 EventServiceImpl.java
│   │   │       │       ├── 📄 AuthenticationServiceImpl.java
│   │   │       │       ├── 📄 TimerServiceImpl.java
│   │   │       │       ├── 📄 QuoteServiceImpl.java
│   │   │       │       ├── 📄 UserSessionServiceImpl.java
│   │   │       │       ├── 📄 UserSettingsServiceImpl.java
│   │   │       │       └── 📄 SessionStatisticsServiceImpl.java
│   │   │       ├── 🛠️ util/           # Utility Classes
│   │   │       │   ├── 📄 DatabaseConnection.java
│   │   │       │   ├── 📄 DatabaseMigration.java
│   │   │       │   ├── 📄 ValidationUtils.java
│   │   │       │   ├── 📄 PasswordHasher.java
│   │   │       │   ├── 📄 Settings.java
│   │   │       │   ├── 📄 Session.java
│   │   │       │   ├── 📄 SessionTracker.java
│   │   │       │   ├── 📄 ErrorHandler.java
│   │   │       │   ├── 📄 InputValidator.java
│   │   │       │   ├── 📄 QuoteManager.java
│   │   │       │   └── 📄 CalendarEventManager.java
│   │   │       └── 👁️ view/           # Custom UI Components
│   │   │           ├── 📄 CustomAgendaView.java
│   │   │           └── 📄 TaskCompletionHandler.java
│   │   └── 📦 resources/              # Application Resources
│   │       ├── 📁 com/example/pomodoro/
│   │       │   ├── 🎨 home-view.fxml
│   │       │   ├── 🎨 login-view.fxml
│   │       │   ├── 🎨 signup-view.fxml
│   │       │   ├── 🎨 timer-view.fxml
│   │       │   ├── 🎨 task-view.fxml
│   │       │   ├── 🎨 calendar-view.fxml
│   │       │   ├── 🎨 profile-view.fxml
│   │       │   ├── 🎨 stat-view.fxml
│   │       │   ├── 🎨 project-creation-view.fxml
│   │       │   ├── 🎨 project-setup-view.fxml
│   │       │   ├── 🎨 task-creation-view.fxml
│   │       │   ├── 🎨 task-edit-dialog.fxml
│   │       │   └── 🎨 event-edit-dialog.fxml
│   │       ├── 🖼️ img/                # Image Assets
│   │       │   ├── 🏠 Login-IMG.png
│   │       │   ├── ⚛️ atom-icon.png
│   │       │   ├── 📅 calendar-active.png
│   │       │   ├── 📅 calendar-default.png
│   │       │   ├── ⏸️ pause-duotone.png
│   │       │   ├── ▶️ play-duotone.png
│   │       │   ├── 🔄 reset-duotone.png
│   │       │   ├── 🔊 volume-duotone.png
│   │       │   ├── 🔇 volume-muted-duotone.png
│   │       │   ├── 📊 stat-active.png
│   │       │   ├── 📊 stat-default.png
│   │       │   ├── 📋 task-active.png
│   │       │   ├── 📋 task-default.png
│   │       │   ├── ⏱️ timer-active.png
│   │       │   ├── ⏱️ timer-default.png
│   │       │   ├── 👤 profile-active.png
│   │       │   ├── 👤 profile-default.png
│   │       │   └── 📁 folder-duotone.png
│   │       ├── 🔊 sounds/             # Audio Assets
│   │       │   ├── 🔔 bell-notification.wav
│   │       │   ├── ⏰ classic-alarm.wav
│   │       │   ├── 📱 default-alarm.wav
│   │       │   ├── 🤖 digital-beep.wav
│   │       │   ├── 🚀 sci-fi-alarm.wav
│   │       │   └── 🚨 urgent-alarm.wav
│   │       └── 💄 styles/             # CSS Stylesheets
│   │           └── 🎨 style.css
│   └── 🧪 test/                       # Test Code
│       └── ☕ java/
│           └── 📁 com/example/pomodoro/
│               ├── 🧪 model/          # Model Tests
│               │   ├── 📄 ProjectTest.java
│               │   ├── 📄 TaskTest.java
│               │   └── 📄 UserTest.java
│               ├── 🧪 repository/     # Repository Tests
│               │   └── 📁 impl/
│               │       ├── 📄 EventRepositoryImplTest.java
│               │       ├── 📄 ProjectRepositoryImplTest.java
│               │       ├── 📄 SessionRepositoryImplTest.java
│               │       ├── 📄 TaskRepositoryImplTest.java
│               │       └── 📄 UserRepositoryImplTest.java
│               └── 🧪 util/           # Utility Tests
│                   ├── 📄 CalendarEventManagerTest.java
│                   ├── 📄 DatabaseConnectionTest.java
│                   ├── 📄 DatabaseMigrationTest.java
│                   ├── 📄 ErrorHandlerTest.java
│                   ├── 📄 InputValidatorTest.java
│                   ├── 📄 PasswordHasherTest.java
│                   ├── 📄 QuoteManagerTest.java
│                   ├── 📄 SessionTest.java
│                   ├── 📄 SessionTrackerTest.java
│                   ├── 📄 SettingsTest.java
│                   └── 📄 ValidationUtilsTest.java
```