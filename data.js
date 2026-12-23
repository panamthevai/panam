window.PANAM_TICKER = [
  {
    icon: "⚠",
    title: "அவசரம் · Emergency",
    text: "அவசர உதவிக்கு 112 · மருத்துவ அவசரத்திற்கு 108",
    href: "tel:112"
  },
  {
    icon: "🛡",
    title: "சைபர் பாதுகாப்பு · Cyber safety",
    text: "நிதி மோசடியா? உடனே 1930-ஐ அழைத்து cybercrime.gov.in-ல் புகாரளிக்கவும்",
    href: "tel:1930"
  },
  {
    icon: "💳",
    title: "வங்கி பாதுகாப்பு · Bank safety",
    text: "OTP, PIN அல்லது CVV-ஐ யாரிடமும் பகிர வேண்டாம்",
    href: "https://www.rbi.org.in/"
  },
  {
    icon: "🏛",
    title: "அரசு சேவைகள் · TN services",
    text: "அதிகாரப்பூர்வ அறிவிப்புகளுக்கு தமிழ்நாடு அரசு தளத்தைப் பார்க்கவும்",
    href: "https://www.tn.gov.in/"
  }
];

window.PANAM_THEMES = [
  { id: "daylight", label: "☀ Daylight" },
  { id: "dim", label: "◐ Dim Eye-Care" },
  { id: "pure-dark", label: "● Pure Dark" },
  { id: "royal-gold", label: "♛ Royal Gold" },
  { id: "emerald", label: "◆ Emerald" }
];

window.PANAM_ADMIN_DEFAULTS = {
  email: "admin@panam.in",
  mobile: "9999999999",
  password: "Panam@1234"
};

window.PANAM_MENU = [
  {
    id: "emergency",
    title: "அவசர உதவி",
    subtitle: "Emergency",
    description: "அவசர எண்கள் மற்றும் பாதுகாப்பு உதவி",
    icon: "🚨",
    theme: "crimson",
    children: [
      {
        title: "உடனடி உதவி · Immediate help",
        description: "அவசரநிலைகளில் அதிகாரப்பூர்வ உதவி எண்கள்.",
        groups: [
          {
            title: "அவசர எண்கள் · Emergency numbers",
            items: [
              { title: "112 · தேசிய அவசரம்", subtitle: "National emergency response", description: "காவல், தீயணைப்பு மற்றும் மருத்துவ அவசர உதவி.", href: "tel:112", kind: "tel" },
              { title: "108 · ஆம்புலன்ஸ்", subtitle: "Ambulance", description: "மருத்துவ அவசர உதவி.", href: "tel:108", kind: "tel" },
              { title: "100 · காவல்", subtitle: "Police", description: "காவல் உதவி.", href: "tel:100", kind: "tel" },
              { title: "101 · தீயணைப்பு", subtitle: "Fire & rescue", description: "தீயணைப்பு மற்றும் மீட்பு உதவி.", href: "tel:101", kind: "tel" },
              { title: "1070 · மாநில பேரிடர் உதவி", subtitle: "State disaster helpline", description: "தமிழ்நாடு பேரிடர் மேலாண்மை உதவி.", href: "tel:1070", kind: "tel" },
              { title: "1077 · மாவட்ட பேரிடர் உதவி", subtitle: "District disaster helpline", description: "மாவட்ட கட்டுப்பாட்டு அறையைத் தொடர்புகொள்ளவும்.", href: "tel:1077", kind: "tel" }
            ]
          },
          {
            title: "பாதுகாப்பு & நலன் · Safety & welfare",
            items: [
              { title: "1091 · பெண்கள் உதவி", subtitle: "Women helpline", description: "பெண்களுக்கான காவல் உதவி.", href: "tel:1091", kind: "tel" },
              { title: "181 · பெண்கள் ஆதரவு", subtitle: "Women support", description: "பெண்கள் பாதுகாப்பு மற்றும் ஆதரவு.", href: "tel:181", kind: "tel" },
              { title: "1098 · குழந்தைகள் உதவி", subtitle: "Childline", description: "குழந்தைகள் பாதுகாப்பு உதவி.", href: "tel:1098", kind: "tel" },
              { title: "1930 · சைபர் நிதி மோசடி", subtitle: "Cyber financial fraud", description: "நிதி மோசடியை உடனே தெரிவிக்கவும்; cybercrime.gov.in-லும் புகாரளிக்கவும்.", href: "tel:1930", kind: "tel" },
              { title: "Cyber Crime Portal", subtitle: "சைபர் குற்றப் புகார்", description: "அதிகாரப்பூர்வ தேசிய சைபர் குற்றப் புகார் தளம்.", href: "https://cybercrime.gov.in/", kind: "web" }
            ]
          }
        ]
      }
    ]
  },
  {
    id: "government",
    title: "தமிழ்நாடு அரசு",
    subtitle: "TN Government",
    description: "அரசு உதவி, குறைதீர் மற்றும் மின் சேவைகள்",
    icon: "🏛️",
    theme: "blue",
    children: [
      {
        title: "உதவி & குறைதீர் · Help & grievances",
        description: "மாநில அரசு மற்றும் குடிமக்கள் சேவைகள்.",
        groups: [
          {
            title: "தொடர்பு எண்கள் · Contact numbers",
            items: [
              { title: "1100 · முதல்வர் உதவி மையம்", subtitle: "CM Helpline", description: "அரசுத் துறை புகார்கள் மற்றும் சேவை உதவி.", href: "tel:1100", kind: "tel" },
              { title: "1912 · மின்சார புகார்", subtitle: "Electricity complaints", description: "மின்தடை மற்றும் மின்சார சேவை உதவி.", href: "tel:1912", kind: "tel" },
              { title: "1070 · மாநில பேரிடர் உதவி", subtitle: "State disaster helpline", description: "மாநில பேரிடர் மேலாண்மை உதவி.", href: "tel:1070", kind: "tel" },
              { title: "1077 · மாவட்ட பேரிடர் உதவி", subtitle: "District disaster helpline", description: "உங்கள் மாவட்ட கட்டுப்பாட்டு அறை.", href: "tel:1077", kind: "tel" }
            ]
          },
          {
            title: "அதிகாரப்பூர்வ இணையதளங்கள் · Official websites",
            items: [
              { title: "Tamil Nadu Government", subtitle: "தமிழ்நாடு அரசு", description: "அரசுத் துறை தகவல்கள் மற்றும் அறிவிப்புகள்.", href: "https://www.tn.gov.in/", kind: "web" },
              { title: "CM Helpline · முதல்வர் உதவி மையம்", subtitle: "குறைதீர் & கோரிக்கைகள்", description: "அரசிடம் புகார் அல்லது கோரிக்கையைப் பதிவு செய்யுங்கள்.", href: "https://cmhelpline.tnega.org/", kind: "web" },
              { title: "e-Sevai", subtitle: "மின் ஆளுமை சேவைகள்", description: "சான்றிதழ்கள் உள்ளிட்ட தமிழ்நாடு மின் சேவைகள்.", href: "https://esevai.tn.gov.in/", kind: "web" },
              { title: "TNPDS · குடும்ப அட்டை", subtitle: "Public Distribution System", description: "குடும்ப அட்டை மற்றும் பொது விநியோக சேவைகள்.", href: "https://tnpds.gov.in/", kind: "web" },
              { title: "Patta / Chitta · நிலப் பதிவுகள்", subtitle: "Land records", description: "தமிழ்நாடு நிலப் பதிவுகள் மற்றும் பட்டா சேவைகள்.", href: "https://eservices.tn.gov.in/eservicesnew/index.html", kind: "web" },
              { title: "TN Disaster Management", subtitle: "பேரிடர் மேலாண்மை", description: "தமிழ்நாடு பேரிடர் மேலாண்மைத் துறை.", href: "https://tnsdma.tn.gov.in/", kind: "web" }
            ]
          },
          {
            title: "மின்னஞ்சல் · Email",
            items: [
              { title: "CM Cell · cmcell@tn.gov.in", subtitle: "முதல்வர் உதவி மையம்", description: "அரசு சேவை தொடர்பான மின்னஞ்சல் தொடர்பு.", href: "mailto:cmcell@tn.gov.in", kind: "email" },
              { title: "CPGRAMS · cpgrams-darpg@nic.in", subtitle: "மத்திய அரசு குறைதீர்", description: "மத்திய அரசு துறை தொடர்பான குறைகளுக்கு மின்னஞ்சல்.", href: "mailto:cpgrams-darpg@nic.in", kind: "email" }
            ]
          }
        ]
      }
    ]
  },
  {
    id: "banks",
    title: "வங்கிகள்",
    subtitle: "Banks",
    description: "வாடிக்கையாளர் உதவி மற்றும் பாதுகாப்பான வங்கி இணைப்புகள்",
    icon: "🏦",
    theme: "emerald",
    children: [
      {
        title: "வாடிக்கையாளர் உதவி · Customer care",
        description: "வங்கியின் அதிகாரப்பூர்வ தளத்தில் எண்களை உறுதிப்படுத்தவும்.",
        groups: [
          {
            title: "வங்கி உதவி எண்கள் · Bank helplines",
            items: [
              { title: "State Bank of India · SBI", subtitle: "Customer care · 1800 1234", description: "வங்கி அட்டையின் பின்புறம் அல்லது அதிகாரப்பூர்வ தளத்தில் எண்ணை உறுதிப்படுத்தவும்.", href: "tel:18001234", kind: "tel" },
              { title: "Indian Bank", subtitle: "Customer care · 1800 425 00000", description: "வங்கி அட்டையின் பின்புறம் அல்லது அதிகாரப்பூர்வ தளத்தில் எண்ணை உறுதிப்படுத்தவும்.", href: "tel:180042500000", kind: "tel" },
              { title: "Canara Bank", subtitle: "Customer care · 1800 1030", description: "வங்கி அட்டையின் பின்புறம் அல்லது அதிகாரப்பூர்வ தளத்தில் எண்ணை உறுதிப்படுத்தவும்.", href: "tel:18001030", kind: "tel" },
              { title: "HDFC Bank", subtitle: "Customer care · 1800 1600", description: "வங்கி அட்டையின் பின்புறம் அல்லது அதிகாரப்பூர்வ தளத்தில் எண்ணை உறுதிப்படுத்தவும்.", href: "tel:18001600", kind: "tel" },
              { title: "ICICI Bank", subtitle: "Customer care · 1800 1080", description: "வங்கி அட்டையின் பின்புறம் அல்லது அதிகாரப்பூர்வ தளத்தில் எண்ணை உறுதிப்படுத்தவும்.", href: "tel:18001080", kind: "tel" },
              { title: "Axis Bank", subtitle: "Customer care · 1800 209 5577", description: "வங்கி அட்டையின் பின்புறம் அல்லது அதிகாரப்பூர்வ தளத்தில் எண்ணை உறுதிப்படுத்தவும்.", href: "tel:18002095577", kind: "tel" },
              { title: "Indian Overseas Bank · IOB", subtitle: "Customer care · 1800 425 4445", description: "வங்கி அட்டையின் பின்புறம் அல்லது அதிகாரப்பூர்வ தளத்தில் எண்ணை உறுதிப்படுத்தவும்.", href: "tel:18004254445", kind: "tel" }
            ]
          },
          {
            title: "பாதுகாப்பு & அதிகாரப்பூர்வ தளங்கள் · Safety & websites",
            items: [
              { title: "RBI Sachet", subtitle: "புகார் / மோசடி தகவல்", description: "நிதி மோசடி அல்லது சட்டவிரோத வைப்பு தொடர்பான RBI தகவல் தளம்.", href: "https://sachet.rbi.org.in/", kind: "web" },
              { title: "RBI · பாதுகாப்பு விழிப்புணர்வு", subtitle: "Reserve Bank of India", description: "நிதி மற்றும் வங்கி தொடர்பான அதிகாரப்பூர்வ தகவல்கள்.", href: "https://www.rbi.org.in/", kind: "web" },
              { title: "1930 · மோசடி புகார்", subtitle: "Cyber fraud helpline", description: "ஆன்லைன் நிதி மோசடியில் உடனே அழைக்கவும்.", href: "tel:1930", kind: "tel" },
              { title: "State Bank of India · SBI", subtitle: "Official website", description: "SBI அதிகாரப்பூர்வ இணையதளம்.", href: "https://www.sbi.co.in/", kind: "web" },
              { title: "Indian Bank", subtitle: "Official website", description: "Indian Bank அதிகாரப்பூர்வ இணையதளம்.", href: "https://www.indianbank.in/", kind: "web" },
              { title: "Canara Bank", subtitle: "Official website", description: "Canara Bank அதிகாரப்பூர்வ இணையதளம்.", href: "https://canarabank.com/", kind: "web" },
              { title: "HDFC Bank", subtitle: "Official website", description: "HDFC Bank அதிகாரப்பூர்வ இணையதளம்.", href: "https://www.hdfcbank.com/", kind: "web" },
              { title: "ICICI Bank", subtitle: "Official website", description: "ICICI Bank அதிகாரப்பூர்வ இணையதளம்.", href: "https://www.icicibank.com/", kind: "web" },
              { title: "Axis Bank", subtitle: "Official website", description: "Axis Bank அதிகாரப்பூர்வ இணையதளம்.", href: "https://www.axisbank.com/", kind: "web" },
              { title: "Indian Overseas Bank · IOB", subtitle: "Official website", description: "IOB அதிகாரப்பூர்வ இணையதளம்.", href: "https://www.iob.in/", kind: "web" }
            ]
          },
          {
            title: "SMS சேவை · SMS service",
            items: [
              { title: "வங்கி SMS · Bank SMS", subtitle: "பெறுநரை வங்கியில் உறுதிப்படுத்தவும்", description: "பொதுவான வங்கி SMS எண் இல்லை. அதிகாரப்பூர்வ வழிமுறையைப் பார்த்து மட்டுமே அனுப்புங்கள்.", href: "sms:?body=BAL", kind: "sms" }
            ]
          }
        ]
      }
    ]
  },
  {
    id: "railways",
    title: "ரயில்வே",
    subtitle: "Railways",
    description: "ரயில் விசாரணை, டிக்கெட் மற்றும் பாதுகாப்பு",
    icon: "🚆",
    theme: "orange",
    children: [
      {
        title: "பயண உதவி · Travel support",
        description: "ரயில்வே தகவல்கள் மற்றும் பயணிகளுக்கான சேவைகள்.",
        groups: [
          {
            title: "தொடர்பு எண்கள் · Contact numbers",
            items: [
              { title: "139 · ரயில்வே உதவி", subtitle: "Railway enquiry & assistance", description: "ரயில் பயணம் மற்றும் பயணிகள் உதவிக்காக 139-ஐ அழைக்கவும்.", href: "tel:139", kind: "tel" },
              { title: "RailMadad · உதவி / புகார்", subtitle: "Railway assistance", description: "பயணத்தின் போது உதவி அல்லது குறைதீரைப் பதிவு செய்யுங்கள்.", href: "https://railmadad.indianrailways.gov.in/", kind: "web" }
            ]
          },
          {
            title: "இணையதளங்கள் · Websites",
            items: [
              { title: "IRCTC", subtitle: "டிக்கெட் முன்பதிவு", description: "இந்திய ரயில்வே கேட்டரிங் மற்றும் சுற்றுலா கழகத்தின் அதிகாரப்பூர்வ தளம்.", href: "https://www.irctc.co.in/", kind: "web" },
              { title: "NTES · ரயில் நிலை", subtitle: "National Train Enquiry System", description: "ரயில் நேரம் மற்றும் இயக்க நிலையைப் பார்க்கவும்.", href: "https://enquiry.indianrail.gov.in/mntes/", kind: "web" },
              { title: "RailMadad", subtitle: "பயணிகள் குறைதீர்", description: "ரயில்வே உதவி, புகார் மற்றும் கோரிக்கைகள்.", href: "https://railmadad.indianrailways.gov.in/", kind: "web" },
              { title: "Indian Railways", subtitle: "இந்திய ரயில்வே", description: "அதிகாரப்பூர்வ ரயில்வே தகவல்கள்.", href: "https://indianrailways.gov.in/", kind: "web" }
            ]
          },
          {
            title: "SMS & மின்னஞ்சல் · SMS & email",
            items: [
              { title: "Railway SMS", subtitle: "உங்கள் சேவையில் உறுதிப்படுத்தவும்", description: "SMS குறியீடுகள் மற்றும் எண்கள் மாறக்கூடும்; IRCTC அல்லது 139 வழிமுறையைச் சரிபார்க்கவும்.", href: "sms:?body=Train%20enquiry", kind: "sms" }
            ]
          }
        ]
      }
    ]
  },
  {
    id: "utilities",
    title: "அத்தியாவசிய சேவைகள்",
    subtitle: "Utilities",
    description: "மின்சாரம், எரிவாயு மற்றும் பொதுப் பயன்பாடு",
    icon: "⚡",
    theme: "purple",
    children: [
      {
        title: "மின்சாரம் & எரிவாயு · Power & gas",
        description: "கட்டணம், புகார் மற்றும் வழங்குநர் சேவைகள்.",
        groups: [
          {
            title: "உதவி எண்கள் · Helplines",
            items: [
              { title: "1912 · மின்சார புகார்", subtitle: "Power outage & complaints", description: "TANGEDCO மின்தடை மற்றும் சேவை உதவி.", href: "tel:1912", kind: "tel" },
              { title: "1906 · LPG கசிவு அவசரம்", subtitle: "LPG leakage emergency", description: "எரிவாயு கசிவு ஏற்பட்டால் பாதுகாப்பான இடத்திலிருந்து அழைக்கவும்.", href: "tel:1906", kind: "tel" }
            ]
          },
          {
            title: "அதிகாரப்பூர்வ இணையதளங்கள் · Official websites",
            items: [
              { title: "TANGEDCO", subtitle: "மின்சார சேவைகள்", description: "மின்சார இணைப்பு மற்றும் நுகர்வோர் சேவைகள்.", href: "https://nsc.tnebltd.gov.in/", kind: "web" },
              { title: "TANGEDCO · Online payment", subtitle: "கட்டணம் செலுத்துதல்", description: "அதிகாரப்பூர்வ மின்கட்டண இணையதளம்.", href: "https://www.tnebnet.org/awp/login", kind: "web" },
              { title: "Indane · LPG", subtitle: "எரிவாயு முன்பதிவு", description: "Indane அதிகாரப்பூர்வ இணையதளம்.", href: "https://cx.indianoil.in/", kind: "web" },
              { title: "Bharatgas", subtitle: "எரிவாயு சேவைகள்", description: "Bharatgas அதிகாரப்பூர்வ இணையதளம்.", href: "https://my.ebharatgas.com/", kind: "web" },
              { title: "HP Gas", subtitle: "எரிவாயு சேவைகள்", description: "HP Gas அதிகாரப்பூர்வ இணையதளம்.", href: "https://myhpgas.in/", kind: "web" }
            ]
          },
          {
            title: "SMS & மின்னஞ்சல் · SMS & email",
            items: [
              { title: "எரிவாயு SMS", subtitle: "LPG provider SMS", description: "உங்கள் இணைக்கப்பட்ட வழங்குநரின் தற்போதைய குறியீடு மற்றும் எண்ணை அதிகாரப்பூர்வ தளத்தில் உறுதிப்படுத்தவும்.", href: "sms:?body=REFILL", kind: "sms" }
            ]
          }
        ]
      }
    ]
  },
  {
    id: "digital",
    title: "இணையம் & SMS",
    subtitle: "Web & SMS",
    description: "தேசிய சேவைகள், மின்னஞ்சல் மற்றும் குறுஞ்செய்தி",
    icon: "🌐",
    theme: "teal",
    children: [
      {
        title: "மக்கள் சேவைகள் · Citizen services",
        description: "அதிகாரப்பூர்வ இணைய சேவைகள் மற்றும் தொடர்பு வழிகள்.",
        groups: [
          {
            title: "அரசு & தேசிய இணையதளங்கள் · Government & national websites",
            items: [
              { title: "DigiLocker", subtitle: "டிஜிட்டல் ஆவணங்கள்", description: "அரசு ஆவணங்களை பாதுகாப்பாகப் பெறுங்கள்.", href: "https://www.digilocker.gov.in/", kind: "web" },
              { title: "UIDAI · ஆதார்", subtitle: "Aadhaar services", description: "ஆதார் தொடர்பான சேவைகள் மற்றும் அதிகாரப்பூர்வ வழிகாட்டுதல்.", href: "https://uidai.gov.in/", kind: "web" },
              { title: "EPFO", subtitle: "ஊழியர் வருங்கால வைப்பு நிதி", description: "உறுப்பினர் சேவைகள் மற்றும் கணக்கு விவரங்கள்.", href: "https://www.epfindia.gov.in/", kind: "web" },
              { title: "CPGRAMS", subtitle: "மத்திய அரசு குறைதீர்", description: "மத்திய அரசு துறைகளுக்கான குறைகளைப் பதிவு செய்யுங்கள்.", href: "https://pgportal.gov.in/", kind: "web" }
            ]
          },
          {
            title: "மின்னஞ்சல் · Email",
            items: [
              { title: "EPFO Helpdesk", subtitle: "helpdesk@epfindia.gov.in", description: "EPFO உதவி மின்னஞ்சல்.", href: "mailto:helpdesk@epfindia.gov.in", kind: "email" },
              { title: "UIDAI · இணையதள தொடர்பு", subtitle: "ஆதார் உதவி", description: "தற்போதைய தொடர்பு வழிகளுக்கு UIDAI அதிகாரப்பூர்வ தளத்தைப் பார்க்கவும்.", href: "https://uidai.gov.in/en/contact-support.html", kind: "web" }
            ]
          },
          {
            title: "SMS உதவி · SMS assistance",
            items: [
              { title: "ஆதார் சேவை SMS", subtitle: "UIDAI வழிமுறையைப் பார்க்கவும்", description: "SMS குறியீடும் பெறுநரும் சேவையைப் பொறுத்து மாறும். OTP-ஐ யாருடனும் பகிர வேண்டாம்.", href: "sms:?body=Aadhaar%20support", kind: "sms" },
              { title: "மற்ற SMS சேவைகள்", subtitle: "Provider-specific codes", description: "பொதுவான SMS குறியீடுகள் இல்லை; வழங்குநரின் அதிகாரப்பூர்வ வழிமுறையைச் சரிபார்க்கவும்.", href: "sms:?body=Help", kind: "sms" }
            ]
          }
        ]
      }
    ]
  }
];
