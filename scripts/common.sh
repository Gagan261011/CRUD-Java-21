#!/bin/bash

# Configuration
APP_NAME="oms-service"
APP_DIR="/opt/oms" # Or current dir
JAR_NAME="oms-0.0.1-SNAPSHOT.jar"
LOG_PATH="${APP_DIR}/logs"
PID_FILE="${APP_DIR}/app.pid"

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m'

mkdir -p "$LOG_PATH"
