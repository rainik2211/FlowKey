# FlowKey

An AI-powered productivity assistant for Android that embeds Claude directly into the keyboard and system layers. FlowKey continuously observes screen context, detects actionable tasks and reminders in real time, and delivers proactive nudges so you never miss a commitment.

## How it works

FlowKey runs as a foreground service and a custom keyboard (IME). It aggregates context from multiple sources — visible screen text, clipboard, notifications, calendar events, and app usage — then sends that context to Claude for intent extraction. Detected tasks and nudges surface in an agent strip above the keyboard and as scheduled notifications.

```
Screen / Notifications / Calendar
          ↓
    ContextAggregator
          ↓
    IntentDetector (Claude Haiku — debounced 10 s)
          ↓
    AgentEvent stored in Room database
          ↓
    Keyboard strip  ·  Notification  ·  Chat UI
```

## Features

- **Always-on context awareness** — reads screen text via Android Accessibility without any user action
- **AI intent extraction** — Claude Haiku classifies screen content into tasks, reminders, and events with urgency scores
- **Distraction monitoring** — nudges you after 20+ minutes on social media apps
- **Keyboard-level delivery** — detected tasks appear in an agent strip directly above the keyboard
- **Proactive notifications** — alarms fire at detected due times; a "Done" button marks tasks complete
- **Personalized replies** — learns communication style per contact and suggests context-aware responses for work apps (Slack, Gmail, Teams)
- **Multi-source context** — combines screen text, clipboard, notifications, and calendar for richer intent signals
- **Privacy safeguards** — skips password fields, system apps, and caps captured text at 2 000 characters

## Architecture

| Layer | Files |
|---|---|
| Agent / AI core | `agent/AgentCore.kt`, `IntentDetector.kt`, `DistractionMonitor.kt`, `StyleLearner.kt` |
| Context collection | `context/ContextAggregator.kt`, `CalendarReader.kt` |
| Android services | `services/FlowKeyAccessibility.kt`, `FlowKeyNotificationListener.kt`, `AgentForegroundService.kt` |
| Keyboard (IME) | `ime/FlowKeyIME.kt`, `KeyboardView.kt`, `AgentStrip.kt` |
| UI | `ui/settings/MainActivity.kt`, `ui/chat/ChatActivity.kt` |
| Data | `data/AppDatabase.kt` — Room entities: `AgentEvent`, `ContactProfile`, `AppSession` |
| Notifications | `notifications/ProactiveNotifier.kt`, `NotificationActionReceiver.kt` |
| DI | `di/NetworkModule.kt`, `DatabaseModule.kt` (Hilt) |

**Tech stack:** Kotlin · Jetpack Compose (Material 3) · Hilt · Room · Retrofit · Coroutines / Flow · WorkManager · Claude API (Haiku 4.5 for detection, Sonnet 4.6 for chat)

## Requirements

- Android 12+ (API 31 minimum, targets API 35)
- Java 17
- Anthropic API key
- Android Studio Hedgehog or later (Gradle 8.x)

## Setup

1. Clone the repository.

2. Copy the API key template and fill in your values:

   ```
   cp local.properties.template local.properties
   ```

   Edit `local.properties`:

   ```
   sdk.dir=/path/to/your/Android/sdk
   CLAUDE_API_KEY=your_anthropic_api_key_here
   ```

3. Build and install:

   ```
   ./gradlew installDebug
   ```

4. On first launch, the setup screen walks you through enabling the five required system permissions:

   | Permission | Purpose |
   |---|---|
   | Default keyboard | Deliver nudges in the keyboard strip |
   | Accessibility Service | Read visible screen text |
   | Notification Access | Monitor incoming notifications |
   | App Usage Access | Detect distraction patterns |
   | Calendar | Include upcoming events in context |

## Permissions

```
INTERNET                         Claude API calls
FOREGROUND_SERVICE               Background agent process
BIND_ACCESSIBILITY_SERVICE       Screen content reading
BIND_NOTIFICATION_LISTENER_SERVICE  Notification monitoring
READ_CALENDAR                    Calendar event context
PACKAGE_USAGE_STATS              Distraction monitoring
POST_NOTIFICATIONS               Proactive task notifications
SCHEDULE_EXACT_ALARM             Due-time notification scheduling
RECEIVE_BOOT_COMPLETED           Auto-restart agent after reboot
VIBRATE                          Keyboard haptic feedback
```

## Models

| Use case | Model |
|---|---|
| Real-time intent detection | `claude-haiku-4-5-20251001` |
| Chat / task discussion | `claude-sonnet-4-6` |

The intent detector uses a 10-second debounce and a confidence threshold of 0.7 before persisting an event.

## Project structure

```
FlowKey/
├── app/src/main/
│   ├── java/com/flowkey/app/
│   │   ├── agent/
│   │   ├── context/
│   │   ├── services/
│   │   ├── ime/
│   │   ├── ui/
│   │   ├── data/
│   │   ├── notifications/
│   │   ├── di/
│   │   └── FlowKeyApplication.kt
│   ├── AndroidManifest.xml
│   └── res/
├── app/build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── local.properties.template
```
