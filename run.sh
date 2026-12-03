#!/usr/bin/env sh
# Builds the project if needed and starts the desktop application.
set -e
cd "$(dirname "$0")"
if [ ! -f target/hrms-gui.jar ]; then
    echo "Building the application..."
    mvn -q clean package
fi
java -jar target/hrms-gui.jar