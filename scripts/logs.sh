#!/bin/bash
source "$(dirname "$0")/common.sh"

LOG_FILE="${LOG_PATH}/application.log"

if [ ! -f "$LOG_FILE" ]; then
    echo -e "${RED}Log file not found at $LOG_FILE${NC}"
    exit 1
fi

echo "Tailing log file: $LOG_FILE"
tail -f "$LOG_FILE"
