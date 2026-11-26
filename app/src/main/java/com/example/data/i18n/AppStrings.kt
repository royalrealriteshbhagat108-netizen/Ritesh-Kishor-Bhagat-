package com.example.data.i18n

import com.example.data.model.AppLanguage
import com.example.data.model.AppSection

object AppStrings {
    fun sectionTitle(section: AppSection, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> when (section) {
            AppSection.HOME -> "Home"
            AppSection.REPORT -> "Report Waste"
            AppSection.TRACK -> "Track Reports"
            AppSection.SCANNER -> "AI Scanner"
            AppSection.ASSISTANT -> "Swachh Mitra"
            AppSection.MAP -> "Garbage Map"
            AppSection.HOTSPOTS -> "Hotspots"
            AppSection.BINS -> "Smart Bins"
            AppSection.COLLECTION -> "Fleet & Routes"
            AppSection.ANALYTICS -> "Analytics"
            AppSection.CITY -> "City Wards"
            AppSection.WEATHER -> "Weather & AQI"
            AppSection.COMMUNITY -> "Community"
            AppSection.LEARN -> "Learn & Quiz"
            AppSection.WEALTH_CALCULATOR -> "Waste-to-Wealth"
            AppSection.PLASTIC_CALCULATOR -> "Plastic Footprint"
            AppSection.GALLERY -> "Before & After"
            AppSection.RECYCLING_CENTRES -> "Recycling Hubs"
            AppSection.SUSTAINABILITY_REPORT -> "Sustainability PDF"
            AppSection.COMMAND_CENTRE -> "Command Centre"
            AppSection.ADMIN -> "Admin Console"
            AppSection.NOTIFICATIONS -> "Notifications"
            AppSection.PROFILE -> "Profile"
            AppSection.SETTINGS -> "Settings"
        }
        AppLanguage.HI -> when (section) {
            AppSection.HOME -> "होम"
            AppSection.REPORT -> "कचरा रिपोर्ट"
            AppSection.TRACK -> "शिकायत ट्रैक"
            AppSection.SCANNER -> "AI स्कैनर"
            AppSection.ASSISTANT -> "स्वच्छ मित्र"
            AppSection.MAP -> "कचरा मानचित्र"
            AppSection.HOTSPOTS -> "हॉटस्पॉट्स"
            AppSection.BINS -> "स्मार्ट डस्टबिन"
            AppSection.COLLECTION -> "कलेक्शन वाहन"
            AppSection.ANALYTICS -> "एनालिटिक्स"
            AppSection.CITY -> "शहर डैशबोर्ड"
            AppSection.WEATHER -> "मौसम और AQI"
            AppSection.COMMUNITY -> "समुदाय"
            AppSection.LEARN -> "सीखें और क्विज़"
            AppSection.WEALTH_CALCULATOR -> "कचरे से संपत्ति"
            AppSection.PLASTIC_CALCULATOR -> "प्लास्टिक फुटप्रिंट"
            AppSection.GALLERY -> "सफाई गैलरी"
            AppSection.RECYCLING_CENTRES -> "रीसाइक्लिंग केंद्र"
            AppSection.SUSTAINABILITY_REPORT -> "मासिक रिपोर्ट"
            AppSection.COMMAND_CENTRE -> "कमांड सेंटर"
            AppSection.ADMIN -> "एडमिन पैनल"
            AppSection.NOTIFICATIONS -> "सूचनाएं"
            AppSection.PROFILE -> "प्रोफ़ाइल"
            AppSection.SETTINGS -> "सेटिंग्स"
        }
        AppLanguage.MR -> when (section) {
            AppSection.HOME -> "मुख्यपृष्ठ"
            AppSection.REPORT -> "तक्रार नोंदवा"
            AppSection.TRACK -> "तक्रार स्थिती"
            AppSection.SCANNER -> "AI स्कॅनर"
            AppSection.ASSISTANT -> "स्वच्छ मित्र"
            AppSection.MAP -> "कचरा नकाशा"
            AppSection.HOTSPOTS -> "हॉटस्पॉट्स"
            AppSection.BINS -> "स्मार्ट कचराकुंडी"
            AppSection.COLLECTION -> "संकलन वाहने"
            AppSection.ANALYTICS -> "विश्लेषण"
            AppSection.CITY -> "शहर डॅशबोर्ड"
            AppSection.WEATHER -> "हवामान व AQI"
            AppSection.COMMUNITY -> "समुदाय"
            AppSection.LEARN -> "शिक्षण व प्रश्नमंजुषा"
            AppSection.WEALTH_CALCULATOR -> "कचऱ्यातून संपत्ती"
            AppSection.PLASTIC_CALCULATOR -> "प्लास्टिक वापर"
            AppSection.GALLERY -> "स्वच्छता गॅलरी"
            AppSection.RECYCLING_CENTRES -> "पुनर्चक्रण केंद्रे"
            AppSection.SUSTAINABILITY_REPORT -> "मासिक अहवाल"
            AppSection.COMMAND_CENTRE -> "कमांड सेंटर"
            AppSection.ADMIN -> "प्रशासन पॅनेल"
            AppSection.NOTIFICATIONS -> "सूचना"
            AppSection.PROFILE -> "प्रोफाइल"
            AppSection.SETTINGS -> "सेटिंग्ज"
        }
        AppLanguage.HG -> when (section) {
            AppSection.HOME -> "Home"
            AppSection.REPORT -> "Report Karein"
            AppSection.TRACK -> "Track Status"
            AppSection.SCANNER -> "AI Scanner"
            AppSection.ASSISTANT -> "Swachh Mitra"
            AppSection.MAP -> "Kachra Map"
            AppSection.HOTSPOTS -> "Hotspots"
            AppSection.BINS -> "Smart Bins"
            AppSection.COLLECTION -> "Ghanta Gadi"
            AppSection.ANALYTICS -> "Analytics"
            AppSection.CITY -> "City Wards"
            AppSection.WEATHER -> "Mausam & AQI"
            AppSection.COMMUNITY -> "Community"
            AppSection.LEARN -> "Seekhein & Quiz"
            AppSection.WEALTH_CALCULATOR -> "Waste-to-Wealth"
            AppSection.PLASTIC_CALCULATOR -> "Plastic Calc"
            AppSection.GALLERY -> "Before & After"
            AppSection.RECYCLING_CENTRES -> "Recycling Hubs"
            AppSection.SUSTAINABILITY_REPORT -> "Monthly PDF"
            AppSection.COMMAND_CENTRE -> "Command Centre"
            AppSection.ADMIN -> "Admin Console"
            AppSection.NOTIFICATIONS -> "Alerts"
            AppSection.PROFILE -> "Profile"
            AppSection.SETTINGS -> "Settings"
        }
    }

    fun greeting(name: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Namaste, $name"
        AppLanguage.HI -> "नमस्ते, $name"
        AppLanguage.MR -> "नमस्कार, $name"
        AppLanguage.HG -> "Namaste $name ji"
    }

    fun tagline(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "One City. One Platform. Smarter Waste Management."
        AppLanguage.HI -> "एक शहर। एक मंच। स्मार्ट कचरा प्रबंधन।"
        AppLanguage.MR -> "एक शहर. एक व्यासपीठ. स्मार्ट कचरा व्यवस्थापन."
        AppLanguage.HG -> "Ek Shehar. Ek Platform. Smart Waste Management."
    }

    fun label(key: String, lang: AppLanguage): String = when (key) {
        "total_complaints" -> when (lang) {
            AppLanguage.EN -> "Total Complaints"
            AppLanguage.HI -> "कुल शिकायतें"
            AppLanguage.MR -> "एकूण तक्रारी"
            AppLanguage.HG -> "Total Complaints"
        }
        "pending" -> when (lang) {
            AppLanguage.EN -> "Pending"
            AppLanguage.HI -> "लंबित"
            AppLanguage.MR -> "प्रलंबित"
            AppLanguage.HG -> "Pending"
        }
        "resolved" -> when (lang) {
            AppLanguage.EN -> "Resolved"
            AppLanguage.HI -> "समाधान"
            AppLanguage.MR -> "सोडवलेल्या"
            AppLanguage.HG -> "Resolved"
        }
        "quick_actions" -> when (lang) {
            AppLanguage.EN -> "Quick Actions"
            AppLanguage.HI -> "त्वरित कार्य"
            AppLanguage.MR -> "त्वरित कृती"
            AppLanguage.HG -> "Quick Actions"
        }
        "all_sections" -> when (lang) {
            AppLanguage.EN -> "All Modules"
            AppLanguage.HI -> "सभी अनुभाग"
            AppLanguage.MR -> "सर्व विभाग"
            AppLanguage.HG -> "All Sections"
        }
        "submit_report" -> when (lang) {
            AppLanguage.EN -> "Submit Complaint"
            AppLanguage.HI -> "शिकायत दर्ज करें"
            AppLanguage.MR -> "तक्रार सबमिट करा"
            AppLanguage.HG -> "Report Submit Karein"
        }
        "mark_all_read" -> when (lang) {
            AppLanguage.EN -> "Mark All Read"
            AppLanguage.HI -> "सभी पढ़ा हुआ मानें"
            AppLanguage.MR -> "सर्व वाचलेले चिन्हांकित करा"
            AppLanguage.HG -> "Sab Read Mark Karein"
        }
        else -> key
    }
}
