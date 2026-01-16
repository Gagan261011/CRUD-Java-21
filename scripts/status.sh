#!/bin/bash
source "$(dirname "$0")/common.sh"

if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if ps -p "$PID" > /dev/null; then
        echo -e "${GREEN}Application is RUNNING (PID: $PID)${NC}"
        # Print Java version/info
        ps -p "$PID" -o pid,vsz,rss,comm,args
    else
        echo -e "${RED}Application ID $PID found in file but process is NOT running.${NC}"
    fi
else
    echo "Application is STOPPED (No PID file)."
fi
