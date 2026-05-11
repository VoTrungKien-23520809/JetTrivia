# JetTrivia 🚀

JetTrivia is a modern, enterprise-level Android application built to showcase the latest Android development practices and deliver a premium, high-end user experience. It is a trivia game app that demonstrates a complete transition to Clean Architecture, robust state management, and modern UI design.

## ✨ Features

- **Premium UI/UX:** High-end aesthetic with dark-mode, custom gradients, modern typography (Google Fonts), and smooth micro-animations using Lottie and Material Design 3.
- **Robust Game Loop:** Seamless gameplay with "Quit" and "Skip" navigation controls.
- **Clean Architecture:** Strict separation of concerns across Data, Domain, and Presentation layers.
- **Advanced State Management:** State hoisting and UI state management using `StateFlow` and Kotlin's `sealed interface Result`.
- **Dependency Injection:** Fully integrated with Dagger Hilt for scalable dependency management.
- **Offline Support & Caching:** Powered by Room Database for local data persistence.
- **Networking:** Built with Retrofit and OkHttp for reliable API communication.
- **Enterprise Testing:** Comprehensive unit tests utilizing MockK, Turbine, and Coroutines Test.
- **CI/CD Integration:** Automated build and testing pipelines set up via GitHub Actions.

## 🛠️ Tech Stack & Libraries

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI Toolkit:** [Jetpack Compose](https://developer.android.com/jetpack/compose)
- **Architecture:** Clean Architecture, MVVM (Model-View-ViewModel)
- **Dependency Injection:** [Hilt](https://dagger.dev/hilt/)
- **Asynchronous Programming:** [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & [Flow](https://kotlinlang.org/docs/flow.html)
- **Local Storage:** [Room Database](https://developer.android.com/training/data-storage/room)
- **Networking:** [Retrofit](https://square.github.io/retrofit/) & [OkHttp](https://square.github.io/okhttp/)
- **Navigation:** [Navigation Compose](https://developer.android.com/jetpack/compose/navigation)
- **Animations:** [Lottie](https://airbnb.design/lottie/)
- **Testing:** [JUnit](https://junit.org/), [MockK](https://mockk.io/), [Turbine](https://github.com/cashapp/turbine)

## 🏗️ Architecture

JetTrivia follows the principles of **Clean Architecture** combined with **MVVM**:

1. **Presentation Layer:** Contains Jetpack Compose UI elements and ViewModels. ViewModels manage UI state using `StateFlow` and handle user intents.
2. **Domain Layer:** The core of the application containing business logic, defined by UseCases, Domain Models, and Repository Interfaces. This layer is completely framework-independent.
3. **Data Layer:** Implements the repository interfaces. It coordinates data between the local database (Room) and remote API (Retrofit), providing a single source of truth.

## 🚀 Getting Started

### Prerequisites

- Android Studio Koala (or newer)
- JDK 17
- Android SDK 36

### Building the Project

1. Clone the repository:
   ```bash
   git clone <repository-url>
   ```
2. Open the project in Android Studio.
3. Sync the project with Gradle files.
4. Run the `app` configuration on an emulator or physical device.

## 🧪 Testing

The project includes robust unit testing tailored to enterprise standards. To run tests:

```bash
./gradlew test
```

## 🔄 CI/CD

Continuous Integration and Continuous Deployment are configured via GitHub Actions. The pipeline automatically triggers on pushes and pull requests to ensure code quality by running tests and building the application.

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.
