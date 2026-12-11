#!/bin/bash
git add . && git commit -m "Update $(date +'%H:%M:%S')" && git push origin main
sleep 5
RUN_ID=$(gh run list -L 1 --json databaseId -q '.[0].databaseId')
echo "Build ID: $RUN_ID கண்காணிக்கப்படுகிறது..."
gh run watch $RUN_ID
if [ "$(gh run view $RUN_ID --json conclusion -q '.conclusion')" == "success" ]; then
    rm -f /sdcard/Download/app-debug.apk /sdcard/Download/pettikadai.apk
    gh run download $RUN_ID -n pettikadai-apk -D /sdcard/Download/
    mv /sdcard/Download/app-debug.apk /sdcard/Download/pettikadai.apk
    am start -a android.intent.action.DELETE -d package:com.pettikadai.shop >/dev/null 2>&1
    sleep 2
    termux-open /sdcard/Download/pettikadai.apk
else
    echo "பிழை (Error)! கடைசி 35 வரிகள்:"
    gh run view $RUN_ID --log-failed | tail -n 35
fi
