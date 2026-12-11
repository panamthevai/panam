#!/bin/bash
while true; do
echo "=========================================="
echo "   PANAM 24/7 APP - EASY CONTROL PANEL    "
echo "=========================================="
echo "1. புதிய பொத்தான் சேர்க்க (Add New Button)"
echo "2. Notification அலர்ட் அனுப்ப (Send Alert)"
echo "3. App பெயர் / நிறம் / Home URL மாற்ற"
echo "4. புதிய APK Upgrade செய்ய (Build & Update)"
echo "5. வெளியேறு (Exit)"
echo "------------------------------------------"
read -p "உங்கள் விருப்பத்தைத் தேர்ந்தெடுக்கவும் (1-5): " choice

case $choice in
  1)
    read -p "புதிய பொத்தானின் பெயர் (எ.கா: 📢 புதிய திட்டம்): " bname
    read -p "அதன் இணையதள URL (https://...): " burl
    python3 -c "import json; d=json.load(open('app_config.json')); d.setdefault('buttons',[]).append({'name':'$bname','url':'$burl'}); json.dump(d,open('app_config.json','w'),indent=2,ensure_ascii=False)"
    git add app_config.json && git commit -m "Add button" && git push origin main
    echo "புதிய பொத்தான் சேர்க்கப்பட்டது! (APK Build தேவையில்லை, App-ல் Sync அழுத்தினால் உடனே வரும்)"
    ;;
  2)
    read -p "அலர்ட் தலைப்பு (Title): " ntitle
    read -p "அலர்ட் செய்தி (Message): " nmsg
    nid=$(date +%s)
    python3 -c "import json; d=json.load(open('app_config.json')); d.update({'notice_id':'$nid','notice_title':'$ntitle','notice_msg':'$nmsg'}); json.dump(d,open('app_config.json','w'),indent=2,ensure_ascii=False)"
    git add app_config.json && git commit -m "Send alert" && git push origin main
    echo "Notification அலர்ட் அனுப்பப்பட்டது! (அனைத்து பயனர்களுக்கும் 24/7 சேவை மூலம் செல்லும்)"
    ;;
  3)
    read -p "புதிய App பெயர் (மாற்ற வேண்டாம் எனில் Enter): " aname
    read -p "புதிய நிறம் (எ.கா: #43A047 பச்சை, #E53935 சிவப்பு): " acolor
    read -p "புதிய Home URL (https://...): " aurl
    python3 -c "import json; d=json.load(open('app_config.json')); 
if '$aname': d['app_name']='$aname'
if '$acolor': d['theme_color']='$acolor'
if '$aurl': d['web_url']='$aurl'
json.dump(d,open('app_config.json','w'),indent=2,ensure_ascii=False)"
    git add app_config.json && git commit -m "Update settings" && git push origin main
    echo "மாற்றங்கள் உடனடியாக சேமிக்கப்பட்டன!"
    ;;
  4)
    python3 -c "import re; s=open('app/build.gradle').read(); v=int(re.search(r'versionCode (\d+)',s).group(1))+1; open('app/build.gradle','w').write(re.sub(r'versionCode \d+',f'versionCode {v}',s))"
    ./auto_build.sh
    ;;
  5)
    exit 0
    ;;
  *)
    echo "தவறான தேர்வு!"
    ;;
esac
done
