#!/bin/bash
source "$(dirname "$0")/common.sh"

if [ ! -f "$PID_FILE" ]; then
    echo -e "${RED}PID file not found. Is application running?${NC}"
    exit 1
fi

PID=$(cat "$PID_FILE")

if ps -p "$PID" > /dev/null; then
    echo "Stopping application (PID: $PID)..."
    kill "$PID"
    
    # Wait for shutdown
    COUNT=0
    while ps -p "$PID" > /dev/null; do
        sleep 1
        COUNT=$((COUNT+1))
        if [ $COUNT -gt 30 ]; then
            echo -e "${RED}Process did not stop. Force killing...${NC}"
            kill -9 "$PID"
            break
        fi
        echo -n "."
    done
    echo ""
    echo -e "${GREEN}Application stopped.${NC}"
    rm "$PID_FILE"
else
    echo -e "${RED}Process $PID not running. Cleaning up PID file.${NC}"
    rm "$PID_FILE"
fi
