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

    # ADB அல்லது Root இருந்தால் Yes/No கேட்காமல் தானாக பழைய App நீங்கும்
    if command -v adb >/dev/null 2>&1 && adb devices | grep -q "device$"; then
        echo "Yes/No கேட்காமல் பழைய App நீக்கப்பட்டு புதிய App நிறுவப்படுகிறது..."
        adb uninstall com.panamthevai.panam >/dev/null 2>&1
        adb install -r /sdcard/Download/panam_24x7.apk
        adb shell monkey -p com.panamthevai.panam -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
    else
        echo "புதிய APK தானாகத் திறக்கப்படுகிறது (நேரடியாக Update அழுத்தவும்)..."
        termux-open /sdcard/Download/panam_24x7.apk
    fi
else
    echo "பிழை! கடைசி 35 வரிகள்:"
    gh run view $RUN_ID --log-failed | tail -n 35
fi
