#!/bin/bash
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -cp "dist/libs/mysql-connector-j-9.7.0.jar" -d out @sources.txt > compile.log 2>&1
echo "EXIT: $?" >> compile.log
