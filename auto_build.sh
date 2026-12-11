#!/bin/bash
echo "GitHub-க்கு அனுப்பப்படுகிறது..."
git add .
git commit -m "Update $(date +'%H:%M:%S')"
git push origin main

sleep 5
RUN_ID=$(gh run list -w "Build Android APK" -L 1 --json databaseId -q '.[0].databaseId')
echo "Build ID: $RUN_ID கண்காணிக்கப்படுகிறது..."
gh run watch $RUN_ID

STATUS=$(gh run view $RUN_ID --json conclusion -q '.conclusion')
if [ "$STATUS" == "success" ]; then
    echo "வெற்றி! APK டவுன்லோட் ஆகிறது..."
    rm -f /sdcard/Download/app-debug.apk /sdcard/Download/panam_24x7.apk
    gh run download $RUN_ID -n panam-public-service-apk -D /sdcard/Download/
    mv /sdcard/Download/app-debug.apk /sdcard/Download/panam_24x7.apk
    echo "நேரடியாக Update செய்ய APK திறக்கப்படுகிறது..."
    termux-open /sdcard/Download/panam_24x7.apk
else
    echo "பிழை! கடைசி 35 வரிகள்:"
    gh run view $RUN_ID --log-failed | tail -n 35
fi
