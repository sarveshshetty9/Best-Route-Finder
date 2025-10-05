#!/bin/bash
# Helper script to run the Best Route Finder application

echo "Starting Best Route Finder..."
echo ""

# Check if JAR exists
JAR_FILE="target/best-route-finder-1.0.0.jar"
if [ ! -f "$JAR_FILE" ]; then
    echo "ERROR: JAR file not found: $JAR_FILE"
    echo "Please build the application first:"
    echo "  ./build.sh"
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "ERROR: Java 17 or higher is required (found Java $JAVA_VERSION)"
    exit 1
fi

echo "Java version: $(java -version 2>&1 | head -n 1)"
echo ""
echo "Server will start on: http://localhost:8080"
echo "Swagger UI: http://localhost:8080/swagger-ui.html"
echo "API endpoint: POST http://localhost:8080/api/best-route"
echo ""
echo "Press Ctrl+C to stop the server"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Run the application
java -jar "$JAR_FILE"
