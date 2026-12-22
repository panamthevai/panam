#!/data/data/com.termux/files/usr/bin/bash
G='\033[1;32m'; C='\033[1;36m'; Y='\033[1;33m'; R='\033[1;31m'; P='\033[1;35m'; N='\033[0m'

clear
echo -e "${C}====================================================${N}"
echo -e "${P}   🚀 ALL-LANGUAGE SCRIPT TO APK CREATOR (GH) 🚀   ${N}"
echo -e "${C}====================================================${N}"
echo -e "${Y}[1]${G} 🏠 Termux Home Folder (~)${N}"
echo -e "${Y}[2]${G} 💾 SD Card Folder (/sdcard)${N}"
echo -e "${Y}[3]${G} 📂 Built-in App Templates${N}"
echo -e "${Y}[0]${R} ❌ Exit${N}"
echo -e "${C}====================================================${N}"
read -p "👉 எங்கிருந்து தொடங்க வேண்டும் [0-3]: " SRC_TYPE

[ "$SRC_TYPE" == "0" ] && exit 0
[ "$SRC_TYPE" == "3" ] && CUR_DIR="$HOME/panam/apps_templates" || { [ "$SRC_TYPE" == "2" ] && CUR_DIR="/sdcard" || CUR_DIR="$HOME"; }

SELECTED=""
while [ -z "$SELECTED" ]; do
  echo -e "\n${C}📍 Folder: ${Y}${CUR_DIR}${N}"
  mapfile -t ITEMS < <(ls -1 "$CUR_DIR" 2>/dev/null)
  echo -e "${Y}[0]${P} ⬆️ Back / Up Folder (..)${N}"
  for i in "${!ITEMS[@]}"; do
    FULL="${CUR_DIR%/}/${ITEMS[$i]}"
    if [ -d "$FULL" ]; then
      echo -e "${Y}[$((i+1))]${C} 📁 ${ITEMS[$i]}/${N}"
    else
      echo -e "${Y}[$((i+1))]${G} 📄 ${ITEMS[$i]}${N}"
    fi
  done
  read -p "👉 Sub-Folder திறக்க அல்லது Script தேர்ந்தெடுக்க எண் உள்ளிடவும்: " PICK
  if [ "$PICK" == "0" ]; then
    CUR_DIR=$(dirname "$CUR_DIR")
  elif [[ "$PICK" =~ ^[0-9]+$ ]] && [ "$PICK" -ge 1 ] && [ "$PICK" -le "${#ITEMS[@]}" ]; then
    CHOSEN="${CUR_DIR%/}/${ITEMS[$((PICK-1))]}"
    if [ -d "$CHOSEN" ]; then
      CUR_DIR="$CHOSEN"
    elif [ -f "$CHOSEN" ]; then
      SELECTED="$CHOSEN"
    fi
  elif [ -d "$PICK" ]; then
    CUR_DIR="$PICK"
  elif [ -f "$PICK" ]; then
    SELECTED="$PICK"
  else
    echo -e "${R}⚠️ தவறான தேர்வு! மீண்டும் முயற்சிக்கவும்.${N}"
  fi
done

EXT="${SELECTED##*.}"
FNAME=$(basename "$SELECTED")
echo -e "\n${G}✅ Selected: ${Y}${FNAME}${N}"

read -p "📱 புதிய App பெயரை உள்ளிடவும் (New App Name): " APP_NAME
[ -z "$APP_NAME" ] && APP_NAME="${FNAME%.*}"
PKG_ID="com.panam.app_$(date +%s)"

mkdir -p app/src/main/assets
rm -f app/src/main/assets/*
cp "$SELECTED" "app/src/main/assets/${FNAME}"

if [ "$EXT" == "kt" ]; then
  cp "$SELECTED" app/src/main/java/com/panamthevai/panam/MainActivity.kt
elif [ "$EXT" == "html" ] || [ "$EXT" == "htm" ]; then
  cat << 'KTEOF' > app/src/main/java/com/panamthevai/panam/MainActivity.kt
package com.panamthevai.panam
import android.os.Bundle; import android.webkit.*; import androidx.appcompat.app.AppCompatActivity
class MainActivity : AppCompatActivity() {
    override fun onCreate(b: Bundle?) { super.onCreate(b)
        val w = WebView(this).apply { settings.javaScriptEnabled = true; settings.allowFileAccess = true; webViewClient = WebViewClient() }
        val f = assets.list("")?.firstOrNull { it.endsWith(".html") || it.endsWith(".htm") } ?: ""
        w.loadUrl("file:///android_asset/$f")
        setContentView(w)
    }
}
KTEOF
else
  cat << 'KTEOF' > app/src/main/java/com/panamthevai/panam/MainActivity.kt
package com.panamthevai.panam
import android.graphics.Color; import android.os.Bundle; import android.widget.*; import androidx.appcompat.app.AppCompatActivity; import java.io.File
class MainActivity : AppCompatActivity() {
    override fun onCreate(b: Bundle?) { super.onCreate(b)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.parseColor("#0F172A")); setPadding(24,24,24,24) }
        val assetName = assets.list("")?.firstOrNull() ?: "script.txt"
        val localFile = File(filesDir, assetName)
        if (!localFile.exists()) localFile.writeText(assets.open(assetName).bufferedReader().readText())

        val title = TextView(this).apply { text = "⚡ SCRIPT STUDIO: $assetName"; setTextColor(Color.CYAN); textSize = 16f }
        val editor = EditText(this).apply { setText(localFile.readText()); setTextColor(Color.WHITE); setBackgroundColor(Color.parseColor("#1E293B")); minLines = 8 }
        val outTv = TextView(this).apply { text = "▶ Output இங்கே தெரியும்..."; setTextColor(Color.GREEN); setBackgroundColor(Color.BLACK); setPadding(16,16,16,16); minLines = 5 }

        val btns = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val btnSave = Button(this).apply { text = "💾 SAVE"; setOnClickListener { localFile.writeText(editor.text.toString()); Toast.makeText(this@MainActivity, "Saved!", Toast.LENGTH_SHORT).show() } }
        val btnRun = Button(this).apply { text = "▶ RUN"; setOnClickListener {
            localFile.writeText(editor.text.toString())
            outTv.text = try {
                val p = ProcessBuilder("sh", localFile.absolutePath).redirectErrorStream(true).start()
                p.inputStream.bufferedReader().readText().ifEmpty { "✅ Executed (No stdout)" }
            } catch (e: Exception) { "ℹ️ Code Saved (${localFile.length()} bytes)\nNote: ${e.message}" }
        } }
        btns.addView(btnSave, LinearLayout.LayoutParams(0, -2, 1f))
        btns.addView(btnRun, LinearLayout.LayoutParams(0, -2, 1f))

        root.addView(title); root.addView(editor); root.addView(btns); root.addView(outTv)
        setContentView(root)
    }
}
KTEOF
fi

sed -i 's/setContentView(\([^)]*\))/val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }; wrap.addView(\1, LinearLayout.LayoutParams(-1, 0, 1f)); val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(android.graphics.Color.parseColor("#1E293B")); setPadding(10,10,10,10) }; val bM = Button(this).apply { text = "☰ MENU"; setOnClickListener { recreate() } }; val bB = Button(this).apply { text = "⬅ BACK"; setOnClickListener { onBackPressedDispatcher.onBackPressed() } }; val bE = Button(this).apply { text = "✖ EXIT"; setOnClickListener { finishAffinity() } }; bar.addView(bM, LinearLayout.LayoutParams(0,-2,1f)); bar.addView(bB, LinearLayout.LayoutParams(0,-2,1f)); bar.addView(bE, LinearLayout.LayoutParams(0,-2,1f)); wrap.addView(bar); setContentView(wrap)/g' app/src/main/java/com/panamthevai/panam/MainActivity.kt

cat << XML > app/src/main/res/values/strings.xml
<resources>
    <string name="app_name">${APP_NAME}</string>
</resources>
XML

git add app/
git commit -m "Build $APP_NAME from $FNAME" >/dev/null 2>&1 && git push origin main >/dev/null 2>&1

echo -e "${C}🚀 '$APP_NAME' ($PKG_ID) Cloud Build தொடங்குகிறது...${N}"
gh workflow run build_apk.yml -f app_name="$APP_NAME" -f pkg_id="$PKG_ID"
sleep 5
RUN_ID=$(gh run list --workflow=build_apk.yml -L 1 --json databaseId -q '.[0].databaseId')
gh run watch "$RUN_ID"

if [ "$(gh run view "$RUN_ID" --json conclusion -q '.conclusion')" == "success" ]; then
  gh release download -p "panam-advanced.tar.xz" -D /sdcard/Download --clobber
  tar -xJf /sdcard/Download/panam-advanced.tar.xz -C /sdcard/Download/
  echo -e "${G}📲 Auto-Install: $APP_NAME${N}"
  termux-open /sdcard/Download/app-debug.apk
else
  echo -e "${R}❌ Error Log (Last 35 lines):${N}"
  gh run view "$RUN_ID" --log-failed | tail -n 35
fi
