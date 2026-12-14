# MentalSupportApplication
Mental Health Support Application to allow users to access support regarding their mental health issues and receive the needed help and communication.

## Running Automated Tests (Docker)

This project includes a JUnit 5 test suite (`test/ForumStoreTest.java` and `test/MainCsvTest.java`) configured to compile and run inside a self-contained Docker environment.

### Prerequisites
- [Docker Desktop](https://docker.com) (or Docker Engine) installed and running.

### 1. Clone the Repository
```bash
git clone https://github.com
cd MentalSupportApplication
```

### 2. Build the Docker Image
Build the Ubuntu 24.04 container image, which installs OpenJDK 21, OpenJFX, and JUnit 5, and compiles both `src/` and `test/`:
```bash
docker build -t javafx-app .
```

### 3. Execute the Automated Test Suite
Run the JUnit 5 Console Launcher inside the container with the JavaFX modules loaded:
```bash
docker run --rm javafx-app java --module-path /usr/share/openjfx/lib --add-modules javafx.controls -jar /usr/share/java/junit-platform-console-standalone.jar execute --class-path out --scan-class-path
```

### Expected Output
The JUnit runner will execute all 6 unit and CSV persistence tests and output:
```text
[         6 tests found           ]
[         6 tests successful      ]
[         0 tests failed          ]
```
