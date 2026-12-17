FROM ubuntu:24.04

# Java + JavaFX + JUnit 5 + the GUI libraries JavaFX needs
RUN apt-get update && apt-get install -y --no-install-recommends \
    openjdk-21-jdk \
    openjfx \
    junit5 \
    libgtk-3-0 libgl1 libxtst6 libxrender1 libxi6 libxxf86vm1 \
    fonts-dejavu \
&& rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy source, CSV files, and test files
COPY src ./src
COPY test ./test

# Compile all Java source and test files
RUN mkdir out && javac \
    --module-path /usr/share/openjfx/lib \
    --add-modules javafx.controls \
    -cp /usr/share/java/junit-platform-console-standalone.jar \
    -d out src/*.java test/*.java

# Run the app by default
CMD ["java", \
     "--module-path", "/usr/share/openjfx/lib", \
     "--add-modules", "javafx.controls", \
     "-cp", "out", \
     "Main"]
