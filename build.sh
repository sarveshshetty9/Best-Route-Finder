#!/bin/bash
# Helper script to build the Best Route Finder application

echo "Building Best Route Finder..."
echo ""

# Check if Maven is available
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed or not in PATH"
    echo "Please install Maven: https://maven.apache.org/install.html"
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "ERROR: Java 17 or higher is required (found Java $JAVA_VERSION)"
    exit 1
fi

echo "Java version: $(java -version 2>&1 | head -n 1)"
echo "Maven version: $(mvn -v | head -n 1)"
echo ""

# Clean and build
mvn clean package -DskipTests

if [ $? -eq 0 ]; then
    echo ""
    echo "Build successful!"
    echo "JAR file: target/best-route-finder-1.0.0.jar"
    echo ""
    echo "To run the application:"
    echo "  ./run.sh"
    echo "  OR"
    echo "  java -jar target/best-route-finder-1.0.0.jar"
else
    echo ""
    echo "Build failed!"
    exit 1
fi
