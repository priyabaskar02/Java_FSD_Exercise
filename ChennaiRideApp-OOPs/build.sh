#!/usr/bin/env bash
# Compile with Java 17 rules, then run the simulated day and the self-check.
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out
find src -name '*.java' > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
rm -f sources.txt
echo "=== Compiled OK. Running ChennaiRideApp ==="
java -cp out com.ridehailing.app.ChennaiRideApp
echo
echo "=== Running SelfCheck ==="
java -cp out com.ridehailing.check.SelfCheck
