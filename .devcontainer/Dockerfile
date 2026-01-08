FROM mcr.microsoft.com/devcontainers/java:8

# Install Maven
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

# Install any additional dependencies if needed (e.g., for Vosk)
# Vosk requires some system libraries, but since it's JNI, ensure compatibility
RUN apt-get update && apt-get install -y \
    build-essential \
    libgomp1 \
    && rm -rf /var/lib/apt/lists/*