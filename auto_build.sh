#!/bin/bash
echo "GitHub-க்கு அனுப்பப்படுகிறது..."
git add .
git commit -m "Auto update $(date +'%H:%M:%S')"
git push origin main

echo "Build தொடங்கும் வரை 5 வினாடிகள் காத்திருக்கிறது..."
sleep 5

RUN_ID=$(gh run list -w "Build Android APK" -L 1 --json databaseId -q '.[0].databaseId')
echo "Build ID: $RUN_ID கண்காணிக்கப்படுகிறது..."

gh run watch $RUN_ID

STATUS=$(gh run view $RUN_ID --json conclusion -q '.conclusion')

if [ "$STATUS" == "success" ]; then
    echo "வெற்றி! புதிய APK டவுன்லோட் செய்யப்படுகிறது..."
    rm -f /sdcard/Download/app-debug.apk /sdcard/Download/panam_24x7.apk
    gh run download $RUN_ID -n panam-public-service-apk -D /sdcard/Download/
    mv /sdcard/Download/app-debug.apk /sdcard/Download/panam_24x7.apk

    echo "பழைய App இருந்தால் நீக்கும் (Auto Uninstall) திரை திறக்கப்படுகிறது..."
    am start -a android.intent.action.DELETE -d package:com.panamthevai.panam >/dev/null 2>&1
    sleep 3

    echo "புதிய APK தானாகத் திறக்கப்படுகிறது (Auto Install & Upgrade)..."
    termux-open /sdcard/Download/panam_24x7.apk
else
    echo "பிழை (Error) ஏற்பட்டுள்ளது! கடைசி 35 வரிகள்:"
    gh run view $RUN_ID --log-failed | tail -n 35
fi
