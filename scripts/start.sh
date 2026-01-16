#!/bin/bash
source "$(dirname "$0")/common.sh"

# Check if already running
if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if ps -p "$PID" > /dev/null; then
        echo -e "${RED}Application is already running (PID: $PID). Stop it first.${NC}"
        exit 1
    else
        echo "Found stale PID file. Removing..."
        rm "$PID_FILE"
    fi
fi

# Set Java Opts
JAVA_OPTS="-Xms256m -Xmx512m"

# Environment Variables (Modify these or export them before running)
# export DB_HOST=...
# export DB_PASSWORD=...

echo -e "${GREEN}Starting $APP_NAME...${NC}"

# Start Application
# Assuming JAR is in APP_DIR or we find it in target
JAR_PATH="$APP_DIR/$JAR_NAME"
if [ ! -f "$JAR_PATH" ]; then
    # Fallback to local target for dev
    JAR_PATH="$(dirname "$0")/../target/$JAR_NAME"
fi

if [ ! -f "$JAR_PATH" ]; then
    echo -e "${RED}Error: JAR file not found at $JAR_PATH. Run build.sh first.${NC}"
    exit 1
fi

# Ensure log directory exists
mkdir -p "$LOG_PATH"

# Export LOG_PATH for logback to pick up
export LOG_PATH="$LOG_PATH"

echo "Starting application with LOG_PATH=$LOG_PATH"

nohup java $JAVA_OPTS -DLOG_PATH="$LOG_PATH" -jar "$JAR_PATH" >> "$LOG_PATH/startup.log" 2>&1 &

PID=$!
echo $PID > "$PID_FILE"

# Wait a moment and check if process started
sleep 2
if ps -p $PID > /dev/null; then
    echo -e "${GREEN}Application started successfully with PID $PID${NC}"
    echo "Logs are being written to $LOG_PATH"
    echo "  - Application logs: $LOG_PATH/application.log"
    echo "  - Error logs: $LOG_PATH/error.log"
    echo "  - Startup logs: $LOG_PATH/startup.log"
else
    echo -e "${RED}Application failed to start. Check $LOG_PATH/startup.log for details.${NC}"
    rm -f "$PID_FILE"
    exit 1
fi
