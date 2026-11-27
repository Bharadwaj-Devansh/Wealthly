#!/bin/sh
# Run Wealthly on Mac / Linux:   sh run.sh
cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
    echo "Java JDK not found. Install it from https://adoptium.net and try again."
    exit 1
fi

echo "Compiling Wealthly..."
rm -rf out
javac -d out -sourcepath src src/wealthly/Main.java || exit 1

echo "Starting Wealthly..."
java -cp out wealthly.Main
