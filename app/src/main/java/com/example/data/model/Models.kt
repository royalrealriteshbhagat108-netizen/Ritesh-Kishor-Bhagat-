package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AccentAdminSlate
import com.example.ui.theme.AccentAnalyticsCyan
import com.example.ui.theme.AccentBinsTurquoise
import com.example.ui.theme.AccentCommunityGold
import com.example.ui.theme.AccentHomeEmerald
import com.example.ui.theme.AccentHotspotRed
import com.example.ui.theme.AccentReportOrange
import com.example.ui.theme.AccentScannerPurple
import com.example.ui.theme.AccentWeatherBlue
import com.example.ui.theme.BinBlackHazardous
import com.example.ui.theme.BinBlueDry
import com.example.ui.theme.BinGreenWet
import com.example.ui.theme.BinRedSanitary
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityHigh
import com.example.ui.theme.SeverityLow
import com.example.ui.theme.SeverityMedium

enum class AppLanguage(val code: String, val displayName: String, val speechLocale: String) {
    EN("en", "English", "en-IN"),
    HI("hi", "हिन्दी", "hi-IN"),
    MR("mr", "मराठी", "mr-IN"),
    HG("hg", "Hinglish", "en-IN");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.find { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

enum class UserRole(val label: String, val canVerify: Boolean, val canResolve: Boolean, val isAdmin: Boolean) {
    CITIZEN("Citizen", false, false, false),
    WORKER("Garbage Collection Worker", false, true, false),
    SUPERVISOR("Supervisor", true, true, false),
    ADMIN("Administrative Officer", true, true, true);

    companion object {
        fun fromName(name: String): UserRole =
            entries.find { it.name.equals(name, ignoreCase = true) } ?: CITIZEN
    }
}

enum class TransparencyTag(val badge: String, val explanation: String, val color: Color) {
    LIVE("LIVE", "Connected to external Open-Meteo APIs", Color(0xFF059669)),
    LOCAL("LOCAL", "Stored locally on device via Room & DataStore", Color(0xFF2563EB)),
    SIMULATED("SIMULATED", "Demonstration sensor, bin, or vehicle telemetry", Color(0xFF0D9488)),
    DEMO_AI("DEMO AI", "Heuristic/sample mode (Firebase AI Logic not enabled)", Color(0xFF7C3AED)),
    REQUIRES_HARDWARE("REQUIRES HARDWARE", "Needs physical ultrasonic/GPS IoT hardware", Color(0xFFD97706)),
    REQUIRES_BACKEND("REQUIRES BACKEND", "Needs multi-user cloud backend", Color(0xFF475569)),
    REQUIRES_OFFICIAL_INTEGRATION("REQUIRES OFFICIAL INTEGRATION", "Prototype only — not connected to NMMC", Color(0xFFDC2626))
}

enum class AppSection(val accentColor: Color, val group: NavGroup) {
    HOME(AccentHomeEmerald, NavGroup.CORE),
    REPORT(AccentReportOrange, NavGroup.CORE),
    TRACK(AccentReportOrange, NavGroup.CORE),
    SCANNER(AccentScannerPurple, NavGroup.INTELLIGENCE),
    ASSISTANT(AccentScannerPurple, NavGroup.INTELLIGENCE),
    MAP(AccentHotspotRed, NavGroup.INTELLIGENCE),
    HOTSPOTS(AccentHotspotRed, NavGroup.INTELLIGENCE),
    BINS(AccentBinsTurquoise, NavGroup.OPERATIONS),
    COLLECTION(AccentBinsTurquoise, NavGroup.OPERATIONS),
    ANALYTICS(AccentAnalyticsCyan, NavGroup.ANALYTICS),
    CITY(AccentAnalyticsCyan, NavGroup.ANALYTICS),
    WEATHER(AccentWeatherBlue, NavGroup.ANALYTICS),
    COMMUNITY(AccentCommunityGold, NavGroup.CIVIC),
    LEARN(AccentCommunityGold, NavGroup.CIVIC),
    WEALTH_CALCULATOR(AccentHomeEmerald, NavGroup.CIVIC),
    PLASTIC_CALCULATOR(AccentHomeEmerald, NavGroup.CIVIC),
    GALLERY(AccentHomeEmerald, NavGroup.CIVIC),
    RECYCLING_CENTRES(AccentBinsTurquoise, NavGroup.CIVIC),
    SUSTAINABILITY_REPORT(AccentAnalyticsCyan, NavGroup.ANALYTICS),
    COMMAND_CENTRE(AccentAdminSlate, NavGroup.OPERATIONS),
    ADMIN(AccentAdminSlate, NavGroup.OPERATIONS),
    NOTIFICATIONS(AccentHomeEmerald, NavGroup.ACCOUNT),
    PROFILE(AccentHomeEmerald, NavGroup.ACCOUNT),
    SETTINGS(AccentAdminSlate, NavGroup.ACCOUNT)
}

enum class NavGroup {
    CORE, INTELLIGENCE, OPERATIONS, ANALYTICS, CIVIC, ACCOUNT
}

enum class ComplaintSeverity(val label: String, val weight: Int, val color: Color) {
    LOW("Low", 1, SeverityLow),
    MEDIUM("Medium", 2, SeverityMedium),
    HIGH("High", 4, SeverityHigh),
    CRITICAL("Critical", 7, SeverityCritical);

    companion object {
        fun fromName(name: String): ComplaintSeverity =
            entries.find { it.name.equals(name, ignoreCase = true) } ?: MEDIUM
    }
}

enum class ComplaintStatus(val label: String, val stepIndex: Int) {
    SUBMITTED("Submitted", 0),
    UNDER_VERIFICATION("Under Verification", 1),
    VERIFIED("Verified", 2),
    ASSIGNED("Assigned", 3),
    IN_PROGRESS("In Progress", 4),
    RESOLVED("Resolved", 5),
    REJECTED("Rejected", -1);

    companion object {
        fun fromName(name: String): ComplaintStatus =
            entries.find { it.name.equals(name, ignoreCase = true) } ?: SUBMITTED
    }
}

enum class QuickIssueType(val label: String, val defaultCategory: String, val isWaterRelated: Boolean = false) {
    OVERFLOWING_BIN("Overflowing Bin", "Mixed"),
    ROADSIDE_DUMP("Roadside Garbage Pile", "Mixed"),
    UNSEGREGATED_WASTE("Unsegregated Waste", "Mixed"),
    PLASTIC_LITTER("Plastic Litter Dump", "Plastic"),
    CONSTRUCTION_DEBRIS("Construction Debris", "Construction & Demolition"),
    EWASTE_DUMP("E-Waste Dumping", "E-Waste"),
    LAKE_GARBAGE("Garbage in Lake / Pond", "Plastic", true),
    DRAINAGE_BLOCKAGE("Drainage / Nalla Blockage", "Mixed", true),
    SEWAGE_OVERFLOW("Visible Sewage / Water Polluting Spot", "Sanitary", true)
}

enum class SuggestedBin(val label: String, val subtitle: String, val color: Color) {
    GREEN("Green Bin", "Wet / Biodegradable (Ola Kachara)", BinGreenWet),
    BLUE("Blue Bin", "Dry / Recyclable (Suka Kachara)", BinBlueDry),
    RED("Red Bin", "Sanitary & Biomedical Household", BinRedSanitary),
    BLACK("Black Bin", "Hazardous & E-Waste", BinBlackHazardous)
}

data class WasteCategoryInfo(
    val name: String,
    val suggestedBin: SuggestedBin,
    val disposalMethod: String,
    val recyclingPossibility: String,
    val environmentalImpact: String,
    val rupeePerKg: Double,
    val co2SavedPerKg: Double,
    val recoverablePercent: Int,
    val reuseSuggestions: List<String>
)

object WasteCatalog {
    val categories: List<WasteCategoryInfo> = listOf(
        WasteCategoryInfo(
            name = "Wet",
            suggestedBin = SuggestedBin.GREEN,
            disposalMethod = "Separate into Green bin without plastic liners; send for daily wet-waste collection or home composting.",
            recyclingPossibility = "Composting, vermicomposting, or bio-methanation into organic manure & biogas.",
            environmentalImpact = "When mixed with plastic in landfills, wet waste generates potent methane gas and leachate.",
            rupeePerKg = 4.0,
            co2SavedPerKg = 0.85,
            recoverablePercent = 82,
            reuseSuggestions = listOf("Kitchen aerobic composter", "Garden mulch for society planters", "Bio-enzyme citrus cleaner")
        ),
        WasteCategoryInfo(
            name = "Dry",
            suggestedBin = SuggestedBin.BLUE,
            disposalMethod = "Keep clean and dry in the Blue bin or hand over to dry-waste collection / local raddi collector.",
            recyclingPossibility = "Sorted at Material Recovery Facilities (MRFs) into paper, cardboard, clean packaging, and polymers.",
            environmentalImpact = "Keeping dry waste moisture-free prevents contamination and preserves recyclability.",
            rupeePerKg = 10.0,
            co2SavedPerKg = 1.4,
            recoverablePercent = 76,
            reuseSuggestions = listOf("Reuse intact corrugated cartons", "Donate clean packaging boxes", "Bundle clean dry waste for MRF")
        ),
        WasteCategoryInfo(
            name = "Plastic",
            suggestedBin = SuggestedBin.BLUE,
            disposalMethod = "Rinse food residue, dry thoroughly, crush PET bottles, and place in the Blue dry-waste bin.",
            recyclingPossibility = "PET/HDPE pellets for textiles, paver blocks, road-tar additive, and recycled containers.",
            environmentalImpact = "Uncollected plastic clogs Navi Mumbai stormwater drains and harms mangrove creeks.",
            rupeePerKg = 18.0,
            co2SavedPerKg = 2.1,
            recoverablePercent = 78,
            reuseSuggestions = listOf("Carry cloth tote bags", "Switch to steel bottles", "Eco-bricks for non-recyclable wrappers")
        ),
        WasteCategoryInfo(
            name = "Paper",
            suggestedBin = SuggestedBin.BLUE,
            disposalMethod = "Keep flat, dry, and free of oil stains; bundle newspapers and cartons for Blue bin or raddi.",
            recyclingPossibility = "Pulped into recycled notebooks, packaging boards, and egg trays.",
            environmentalImpact = "Recycling 1 tonne of paper saves ~17 mature trees and ~26,000 litres of water.",
            rupeePerKg = 14.0,
            co2SavedPerKg = 1.6,
            recoverablePercent = 85,
            reuseSuggestions = listOf("Use one-side printed sheets as rough pads", "Donate old textbooks", "Raddi recycling bundle")
        ),
        WasteCategoryInfo(
            name = "Glass",
            suggestedBin = SuggestedBin.BLUE,
            disposalMethod = "Rinse bottles, wrap broken shards safely in thick newspaper labeled 'Broken Glass', and place in dry waste.",
            recyclingPossibility = "100% endlessly recyclable into new bottles, jars, and fiberglass insulation.",
            environmentalImpact = "Broken glass threatens sanitation workers' safety if placed loose in unlabelled bags.",
            rupeePerKg = 5.0,
            co2SavedPerKg = 0.65,
            recoverablePercent = 92,
            reuseSuggestions = listOf("Reuse glass jars for pantry storage", "Return intact deposit bottles", "Upcycle into planters")
        ),
        WasteCategoryInfo(
            name = "Metal",
            suggestedBin = SuggestedBin.BLUE,
            disposalMethod = "Empty and rinse cans, flatten safely without sharp edges, and place in Blue dry bin.",
            recyclingPossibility = "Smelted into recycled aluminum/steel sheets with up to 95% energy savings vs virgin ore.",
            environmentalImpact = "Mining bauxite and iron ore consumes massive electricity and degrades ecosystems.",
            rupeePerKg = 45.0,
            co2SavedPerKg = 4.2,
            recoverablePercent = 94,
            reuseSuggestions = listOf("Reuse tin canisters for tools", "Sell bulk scrap to verified kabadiwala", "Clean foil balling")
        ),
        WasteCategoryInfo(
            name = "E-Waste",
            suggestedBin = SuggestedBin.BLACK,
            disposalMethod = "Never dump in household bins. Store safely dry and drop at authorized e-waste collection centres.",
            recyclingPossibility = "Precious recovery of copper, gold, aluminum, and safe neutralization of lead/mercury.",
            environmentalImpact = "Leaches heavy metals like lead, cadmium, and mercury into soil and groundwater.",
            rupeePerKg = 85.0,
            co2SavedPerKg = 5.8,
            recoverablePercent = 70,
            reuseSuggestions = listOf("Repair or donate working electronics", "Brand take-back drop boxes", "Separate batteries safely")
        ),
        WasteCategoryInfo(
            name = "Construction & Demolition",
            suggestedBin = SuggestedBin.BLUE,
            disposalMethod = "Do not mix with household garbage; store in debris sacks for scheduled C&D debris pickup.",
            recyclingPossibility = "Crushed into recycled aggregates, hollow blocks, and road sub-base material.",
            environmentalImpact = "Illegal C&D dumping blocks footpaths, mangroves, and drains while generating PM10 dust.",
            rupeePerKg = 1.5,
            co2SavedPerKg = 0.3,
            recoverablePercent = 80,
            reuseSuggestions = listOf("Reuse broken bricks for landscaping fill", "Donate leftover tiles", "Book dedicated debris vehicle")
        ),
        WasteCategoryInfo(
            name = "Sanitary",
            suggestedBin = SuggestedBin.RED,
            disposalMethod = "Wrap securely in newspaper/paper bag marked with a red dot and place in Red sanitary bin.",
            recyclingPossibility = "Controlled high-temperature incineration or autoclaving; limited material recovery.",
            environmentalImpact = "Protects waste handlers from bio-hazards and prevents microplastic/pathogen spread.",
            rupeePerKg = 0.0,
            co2SavedPerKg = 0.15,
            recoverablePercent = 5,
            reuseSuggestions = listOf("Consider menstrual cups or cloth pads", "Always wrap securely in paper", "Never flush sanitary pads")
        ),
        WasteCategoryInfo(
            name = "Special Care",
            suggestedBin = SuggestedBin.RED,
            disposalMethod = "Keep expired medicines, syringes (capped in puncture-proof container), and bandages separate in Red bin.",
            recyclingPossibility = "Safe bio-medical treatment and pharmaceutical take-back neutralization.",
            environmentalImpact = "Improperly discarded medicines contaminate waterways and cause antimicrobial resistance.",
            rupeePerKg = 0.0,
            co2SavedPerKg = 0.25,
            recoverablePercent = 10,
            reuseSuggestions = listOf("Pharmacy medicine take-back", "Needle-safe sharps bottle", "Never pour syrups down drains")
        ),
        WasteCategoryInfo(
            name = "Garden",
            suggestedBin = SuggestedBin.GREEN,
            disposalMethod = "Bundle fallen leaves, trimmings, and flowers separately for Green composting / mulch pits.",
            recyclingPossibility = "Shredded into organic compost, society leaf-mould, and park mulch.",
            environmentalImpact = "Burning dry leaves spikes local PM2.5 and triggers toxic smog; composting enriches soil.",
            rupeePerKg = 3.0,
            co2SavedPerKg = 0.75,
            recoverablePercent = 90,
            reuseSuggestions = listOf("Leaf-mould compost cage", "Natural garden mulch", "Never burn dry leaves")
        ),
        WasteCategoryInfo(
            name = "Textile",
            suggestedBin = SuggestedBin.BLUE,
            disposalMethod = "Clean wearable clothes go to donation drives; torn rags go dry in Blue textile/dry bag.",
            recyclingPossibility = "Shredded into industrial wiping cloths, stuffing fiber, or recycled yarn.",
            environmentalImpact = "Synthetic fabrics shed microfibers and take decades to break down in landfills.",
            rupeePerKg = 16.0,
            co2SavedPerKg = 3.1,
            recoverablePercent = 72,
            reuseSuggestions = listOf("Donate wearable garments", "Upcycle old cotton tees into tote bags", "Textile collection kiosks")
        ),
        WasteCategoryInfo(
            name = "Hazardous Household",
            suggestedBin = SuggestedBin.BLACK,
            disposalMethod = "Seal paint cans, CFL bulbs, pesticides, and chemical bottles upright in Black hazardous bin.",
            recyclingPossibility = "Specialized solvent recovery and safe chemical stabilization at TSDF facilities.",
            environmentalImpact = "Flammable and toxic chemicals risk garbage truck fires and severe water toxicity.",
            rupeePerKg = 0.0,
            co2SavedPerKg = 1.2,
            recoverablePercent = 20,
            reuseSuggestions = listOf("Switch to non-toxic cleaners", "Finish paint cans or donate leftovers", "Keep CFLs unbroken")
        ),
        WasteCategoryInfo(
            name = "Mixed",
            suggestedBin = SuggestedBin.BLUE,
            disposalMethod = "Sort into Wet (Green) and Dry (Blue) before disposal wherever possible; report street dumps.",
            recyclingPossibility = "Manual/mechanical MRF sorting recovers ~25–35% if dry items are not soiled.",
            environmentalImpact = "Mixed waste has the highest landfill footprint and lowest recycling value.",
            rupeePerKg = 2.5,
            co2SavedPerKg = 0.45,
            recoverablePercent = 30,
            reuseSuggestions = listOf("Adopt a 2-bin kitchen system", "Keep a small dry-waste bag by the door", "Rinse food containers")
        )
    )

    val categoryNames: List<String> = categories.map { it.name }

    fun infoFor(name: String): WasteCategoryInfo =
        categories.find { it.name.equals(name, ignoreCase = true) } ?: categories.last()
}

data class LocalityInfo(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val wardNote: String,
    val zoneGroup: String
)

object NaviMumbaiLocalities {
    // 14 restricted Navi Mumbai localities with reference coordinates & transparent node notes
    // (Never claims official NMMC boundary polygons or exact municipal coordinates)
    val all: List<LocalityInfo> = listOf(
        LocalityInfo("vashi", "Vashi", 19.0771, 72.9986, "Central Vashi Node (Ref. Area)", "Central"),
        LocalityInfo("sanpada", "Sanpada", 19.0642, 73.0108, "Sanpada Node (Ref. Area)", "Central"),
        LocalityInfo("juinagar", "Juinagar", 19.0558, 73.0195, "Juinagar Node (Ref. Area)", "Central"),
        LocalityInfo("nerul", "Nerul", 19.0330, 73.0297, "Nerul Node (Ref. Area)", "South-Central"),
        LocalityInfo("seawoods", "Seawoods", 19.0222, 73.0185, "Seawoods Node (Ref. Area)", "South-Central"),
        LocalityInfo("cbd_belapur", "CBD Belapur", 19.0178, 73.0389, "CBD Belapur Node (Ref. Area)", "South"),
        LocalityInfo("kharghar", "Kharghar", 19.0473, 73.0699, "Kharghar Node (Ref. Area)", "Panvel Corridor"),
        LocalityInfo("koparkhairane", "Koparkhairane", 19.1035, 73.0044, "Koparkhairane Node (Ref. Area)", "North-Central"),
        LocalityInfo("ghansoli", "Ghansoli", 19.1235, 73.0012, "Ghansoli Node (Ref. Area)", "North"),
        LocalityInfo("airoli", "Airoli", 19.1579, 72.9935, "Airoli Node (Ref. Area)", "North"),
        LocalityInfo("turbhe", "Turbhe", 19.0748, 73.0192, "Turbhe MIDC & Node (Ref. Area)", "Industrial/Central"),
        LocalityInfo("digha", "Digha", 19.1775, 72.9968, "Digha Northern Node (Ref. Area)", "North"),
        LocalityInfo("ulwe", "Ulwe", 18.9722, 73.0279, "Ulwe Coastal Node (Ref. Area)", "South"),
        LocalityInfo("kamothe", "Kamothe", 19.0188, 73.0954, "Kamothe Node (Ref. Area)", "Panvel Corridor")
    )

    fun byName(name: String): LocalityInfo =
        all.find { it.name.equals(name, ignoreCase = true) } ?: all.first()
}

data class RecyclingCenter(
    val id: String,
    val name: String,
    val locality: String,
    val address: String,
    val acceptedMaterials: List<String>,
    val hours: String,
    val contactNote: String,
    val latitude: Double,
    val longitude: Double,
    val verificationNote: String
)

object RecyclingCentersCatalog {
    // Transparent demonstration & verified-type directory without inventing official NMMC phone numbers
    val centers: List<RecyclingCenter> = listOf(
        RecyclingCenter(
            id = "RC-VSH-01",
            name = "Vashi Sector 17 Dry-Waste & Plastic Drop Hub (Demo Directory)",
            locality = "Vashi",
            address = "Near Sector 17 Market Precinct, Vashi, Navi Mumbai",
            acceptedMaterials = listOf("Plastic", "Paper", "Metal", "Glass", "E-Waste"),
            hours = "09:00 AM – 06:30 PM (Mon–Sat)",
            contactNote = "Verify local drop-off timing at centre desk (No official NMMC helpline claimed)",
            latitude = 19.0752,
            longitude = 73.0014,
            verificationNote = "Prototype Reference Hub"
        ),
        RecyclingCenter(
            id = "RC-NRL-02",
            name = "Nerul Palm Beach Eco-Recovery Point (Demo Directory)",
            locality = "Nerul",
            address = "Sector 19A Civic Facility Zone, Nerul, Navi Mumbai",
            acceptedMaterials = listOf("Paper", "Plastic", "Textile", "Glass"),
            hours = "09:30 AM – 06:00 PM (Tue–Sun)",
            contactNote = "Community volunteer drop point — check signage on site",
            latitude = 19.0355,
            longitude = 73.0211,
            verificationNote = "Prototype Reference Hub"
        ),
        RecyclingCenter(
            id = "RC-TRB-03",
            name = "Turbhe Material Recovery & Composting Demonstration Unit",
            locality = "Turbhe",
            address = "Turbhe Industrial Precinct Road, Navi Mumbai",
            acceptedMaterials = listOf("Wet", "Garden", "Dry", "Construction & Demolition", "Metal"),
            hours = "08:30 AM – 05:30 PM (Mon–Sat)",
            contactNote = "Bulk dry/C&D intake — prototype demonstration entry",
            latitude = 19.0774,
            longitude = 73.0241,
            verificationNote = "Prototype Reference Hub"
        ),
        RecyclingCenter(
            id = "RC-ARL-04",
            name = "Airoli E-Waste & Hazardous Drop Counter (Demo Directory)",
            locality = "Airoli",
            address = "Sector 7 Civic Plaza, Airoli, Navi Mumbai",
            acceptedMaterials = listOf("E-Waste", "Hazardous Household", "Metal", "Plastic"),
            hours = "10:00 AM – 06:00 PM (Mon–Sat)",
            contactNote = "Accepts small consumer electronics, cables & batteries",
            latitude = 19.1544,
            longitude = 72.9961,
            verificationNote = "Prototype Reference Hub"
        ),
        RecyclingCenter(
            id = "RC-KHG-05",
            name = "Kharghar Green Node Citizen Recycling Kiosk (Demo Directory)",
            locality = "Kharghar",
            address = "Near Central Park Sector 23 Approach, Kharghar",
            acceptedMaterials = listOf("Plastic", "Paper", "Glass", "Textile", "E-Waste"),
            hours = "09:00 AM – 07:00 PM (Daily)",
            contactNote = "Citizen drop-off point for clean segregated recyclables",
            latitude = 19.0512,
            longitude = 73.0680,
            verificationNote = "Prototype Reference Hub"
        ),
        RecyclingCenter(
            id = "RC-BEL-06",
            name = "CBD Belapur Zero-Waste Segregation Station (Demo Directory)",
            locality = "CBD Belapur",
            address = "Sector 11 Commercial Zone, CBD Belapur, Navi Mumbai",
            acceptedMaterials = listOf("Paper", "Plastic", "Metal", "E-Waste", "Garden"),
            hours = "09:30 AM – 05:30 PM (Mon–Sat)",
            contactNote = "Demonstration listing — verify operator presence locally",
            latitude = 19.0199,
            longitude = 73.0398,
            verificationNote = "Prototype Reference Hub"
        )
    )
}

data class LearningModule(
    val id: Int,
    val title: String,
    val summary: String,
    val keyPoints: List<String>,
    val readTimeMin: Int
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object AwarenessCatalog {
    val modules: List<LearningModule> = listOf(
        LearningModule(1, "Waste Segregation", "Master the 4-bin system: Green (Wet), Blue (Dry), Red (Sanitary), Black (Hazardous & E-Waste).",
            listOf("Separate kitchen scraps (Ola Kachara) into Green bin without plastic liners.", "Keep paper, plastic, metal & glass clean and dry in the Blue bin.", "Wrap sanitary items in paper marked with a red dot for the Red bin."), 3),
        LearningModule(2, "Plastic Pollution", "Why single-use plastics choke creek mangroves and urban stormwater drains.",
            listOf("Carry reusable cloth bags for grocery & vegetable markets.", "Avoid microplastic leakage by never burning plastic wrappers.", "Rinse & flatten PET bottles before recycling."), 4),
        LearningModule(3, "Recycling Science", "How Material Recovery Facilities (MRFs) turn clean dry waste into circular value.",
            listOf("Clean dry paper retains 85% pulp recovery value.", "Contaminated food-soaked paper cannot be recycled.", "Aluminum recycling saves 95% energy vs virgin ore."), 4),
        LearningModule(4, "Home & Society Composting", "Convert kitchen peels and garden leaves into nutrient-rich manure.",
            listOf("Balance Greens (wet scraps) with Browns (dry leaves/cocopeat).", "Aerate compost weekly to avoid foul anaerobic odour.", "Harvest dark crumbly compost in 45–60 days."), 5),
        LearningModule(5, "E-Waste Management", "Safely handle dead phones, chargers, batteries, and circuit boards.",
            listOf("Never mix lithium batteries with regular household waste (fire risk).", "Use authorized e-waste drop points to recover copper and gold safely.", "Wipe personal data before handing over old devices."), 4),
        LearningModule(6, "Water Pollution Prevention", "Protecting Navi Mumbai lakes, creeks, and stormwater nallas from solid waste.",
            listOf("Never throw puja flowers or plastic into lakes or storm drains.", "Keep cooking oil & chemicals out of kitchen sinks.", "Report drainage blockages early before monsoon flooding."), 3),
        LearningModule(7, "Air Pollution & Open Burning", "Why burning dry leaves and garbage spikes hazardous PM2.5.",
            listOf("Open waste burning releases dioxins, furans, and PM2.5.", "Compost garden leaves instead of burning roadside piles.", "Cover construction debris to reduce PM10 dust."), 3),
        LearningModule(8, "Sustainable Living", "Practical zero-waste habits for students, offices, and housing societies.",
            listOf("Follow the 5 Rs: Refuse, Reduce, Reuse, Repurpose, Recycle.", "Prefer refill packs and stainless steel tiffins.", "Organize society swap-meets for books and toys."), 4),
        LearningModule(9, "Waste Reduction at Source", "Preventing garbage before it enters the municipal collection chain.",
            listOf("Plan weekly groceries to cut household food waste by 40%.", "Say no to disposable cutlery on food delivery apps.", "Buy durable repairable appliances."), 3),
        LearningModule(10, "Smart Cities & Civic Tech", "How IoT bins, GPS telemetry, route optimization, and citizen reporting modernize sanitation.",
            listOf("Ultrasonic fill sensors prevent bin overflow before complaints arise.", "GIS hotspot analytics direct collection teams where demand peaks.", "Citizen photo reports create transparent accountability."), 4)
    )

    val quizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            1,
            "Which bin is designated for wet kitchen scraps (Ola Kachara) and garden leaves?",
            listOf("Blue Bin", "Green Bin", "Red Bin", "Black Bin"),
            1,
            "Green bins collect biodegradable wet waste suitable for composting and biogas."
        ),
        QuizQuestion(
            2,
            "How should expired medicines and sanitary waste be disposed of?",
            listOf("Mixed with dry plastic", "Flushed down the drain", "Wrapped safely in paper for the Red bin", "Thrown in wet waste"),
            2,
            "Sanitary and special care household items belong in the Red bin, safely wrapped in paper."
        ),
        QuizQuestion(
            3,
            "Why should old lithium batteries and chargers NEVER go into general household garbage?",
            listOf("They dissolve in water", "They cause compaction fires and heavy-metal leaching", "They attract insects", "They are too light"),
            1,
            "E-waste contains toxic heavy metals and lithium cells that can ignite in collection compactors."
        ),
        QuizQuestion(
            4,
            "What happens when dry paper or cardboard gets soaked with wet food gravy?",
            listOf("It recycles faster", "It loses recyclability and contaminates dry waste", "It turns into metal", "It improves plastic quality"),
            1,
            "Food contamination ruins dry paper fibres so they can no longer be pulped."
        ),
        QuizQuestion(
            5,
            "Which action helps protect Navi Mumbai creeks and stormwater drains during monsoon?",
            listOf("Sweeping litter into roadside drains", "Keeping plastics out of drains and reporting blockages early", "Burning dry leaves near lakes", "Dumping construction debris on embankments"),
            1,
            "Preventing plastics and debris from entering storm drains stops urban waterlogging and creek pollution."
        )
    )
}

data class DashboardStats(
    val totalComplaints: Int,
    val pendingComplaints: Int,
    val verifiedComplaints: Int,
    val resolvedComplaints: Int,
    val rejectedComplaints: Int,
    val resolutionRatePercent: Int,
    val activeHotspots: Int,
    val weeklyComplaints: Int,
    val avgResolutionHours: Double,
    val overflowingBins: Int
)

data class LocalityStats(
    val locality: LocalityInfo,
    val totalReports: Int,
    val openComplaints: Int,
    val resolvedComplaints: Int,
    val topCategory: String,
    val complaintLoadLabel: String,
    val hotspotScore: Int,
    val riskLevel: String,
    val cleanlinessScore: Int,
    val isEstimatedPrediction: Boolean
)

data class WeatherAqiUiState(
    val isLoading: Boolean = false,
    val isOfflineOrError: Boolean = false,
    val isCached: Boolean = false,
    val errorMessage: String? = null,
    val localityName: String = "Vashi",
    val fetchedAtMillis: Long = 0L,
    val temperatureC: Double = 0.0,
    val feelsLikeC: Double = 0.0,
    val tempMaxC: Double = 0.0,
    val tempMinC: Double = 0.0,
    val weatherLabel: String = "Loading...",
    val weatherCode: Int = 0,
    val rainProbabilityPercent: Int = 0,
    val humidityPercent: Int = 0,
    val windSpeedKmh: Double = 0.0,
    val pressureHpa: Double = 0.0,
    val visibilityKm: Double = 0.0,
    val uvIndex: Double = 0.0,
    val sunriseTime: String = "--:--",
    val sunsetTime: String = "--:--",
    val pm25: Double = 0.0,
    val pm10: Double = 0.0,
    val no2: Double = 0.0,
    val ozone: Double = 0.0,
    val europeanAqi: Int = 0,
    val cpcbEstimatedAqi: Int = 0,
    val hourlyForecast: List<HourlyPoint> = emptyList(),
    val dailyForecast: List<DailyPoint> = emptyList()
)

data class HourlyPoint(val hourLabel: String, val tempC: Double, val rainProb: Int)
data class DailyPoint(val dayLabel: String, val maxC: Double, val minC: Double, val rainProb: Int, val code: Int)
