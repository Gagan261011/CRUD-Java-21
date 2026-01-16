#!/bin/bash

# Configuration
APP_NAME="oms-service"
APP_DIR="${OMS_APP_DIR:-/opt/oms}" # Can be overridden via environment
JAR_NAME="oms-0.0.1-SNAPSHOT.jar"
LOG_PATH="${LOG_PATH:-${APP_DIR}/logs}"
PID_FILE="${APP_DIR}/app.pid"

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

# Ensure directories exist
mkdir -p "$APP_DIR"
mkdir -p "$LOG_PATH"
