#!/bin/bash
source "$(dirname "$0")/common.sh"

echo -e "${GREEN}Starting Build Process for $APP_NAME...${NC}"

# Navigate to project root (assuming script is in /scripts)
PROJECT_ROOT="$(dirname "$0")/.."
cd "$PROJECT_ROOT" || exit

# Run Maven Build
echo "Runnning: mvn clean package -DskipTests"
mvn clean package -DskipTests

if [ $? -eq 0 ]; then
    echo -e "${GREEN}Build Successful!${NC}"
    # Copy jar to dist location if needed, or just use target
    cp target/$JAR_NAME "$APP_DIR/" 2>/dev/null || echo "Jar stays in target"
else
    echo -e "${RED}Build Failed!${NC}"
    exit 1
fi
