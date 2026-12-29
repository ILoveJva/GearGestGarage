#!/bin/bash
cd /c/Users/Flavia/Almeida/Desktop/GearGestGarage
jar cfm dist/GearGestGarage.jar build/MANIFEST.MF -C out .
echo "JAR updated: $?"