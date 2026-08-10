#!/bin/bash

set -e

echo "Building ATM application..."

mvn clean package -DskipTests

echo "Starting ATM application..."

java -jar target/atm-1.0-SNAPSHOT.jar