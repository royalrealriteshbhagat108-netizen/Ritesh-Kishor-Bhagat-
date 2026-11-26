package com.example.data.ai

import com.example.data.model.AppLanguage
import com.example.data.model.WasteCatalog
import kotlinx.coroutines.delay

data class WasteScanResult(
    val wasteName: String,
    val category: String,
    val material: String,
    val confidencePercent: Int,
    val confidenceTier: String, // High (85-100%), Medium (60-84%), Low (<60%)
    val explanation: String,
    val disposalMethod: String,
    val recyclingPossibility: String,
    val environmentalImpact: String,
    val suggestedBinLabel: String,
    val isLowConfidenceWarning: Boolean,
    val isDemoMode: Boolean = true,
    val notice: String = "DEMO AI: Heuristic sample mode. Live Gemini vision requires enabling Firebase AI Logic."
)

data class GarbageDetectionResult(
    val detectedIssues: List<String>,
    val suggestedCategory: String,
    val suggestedSeverity: String,
    val explanation: String,
    val isDemoMode: Boolean = true,
    val notice: String = "DEMO AI: Sample detection only. Enable Firebase AI Logic for live Gemini image analysis."
)

data class AssistantReply(
    val text: String,
    val isDemoMode: Boolean = true,
    val notice: String = "DEMO AI: Placeholder guidance. Connect Firebase AI Logic for live Gemini responses."
)

/**
 * Single AI abstraction interface so all AI capabilities route cleanly through one contract.
 * Currently backed by DemoAiRepository because Firebase AI Logic setup was declined.
 */
interface AiRepository {
    val isLiveGeminiEnabled: Boolean
    suspend fun analyzeWasteItem(description: String, hasImageAttached: Boolean): WasteScanResult
    suspend fun detectGarbageFromReport(description: String, hasPhoto: Boolean): GarbageDetectionResult
    suspend fun askSwachhMitra(
        question: String,
        language: AppLanguage,
        oneLineOnly: Boolean,
        hasPhoto: Boolean
    ): AssistantReply
}

class DemoAiRepository : AiRepository {
    override val isLiveGeminiEnabled: Boolean = false

    override suspend fun analyzeWasteItem(description: String, hasImageAttached: Boolean): WasteScanResult {
        delay(350)
        val q = description.lowercase().trim()
        val matched = when {
            q.isBlank() && hasImageAttached -> Triple("Unverified Photo Item (Demo Sample)", "Plastic", 52)
            q.contains("peel") || q.contains("food") || q.contains("vegetable") || q.contains("ola") || q.contains("fruit") ->
                Triple("Organic Kitchen Scraps", "Wet", 88)
            q.contains("leaf") || q.contains("garden") || q.contains("branch") || q.contains("flower") ->
                Triple("Garden Leaves & Trimmings", "Garden", 86)
            q.contains("bottle") || q.contains("wrapper") || q.contains("polythene") || q.contains("plastic") ->
                Triple("PET / Rigid Plastic Packaging", "Plastic", 84)
            q.contains("paper") || q.contains("cardboard") || q.contains("box") || q.contains("raddi") || q.contains("newspaper") ->
                Triple("Dry Paper / Corrugated Cardboard", "Paper", 89)
            q.contains("glass") || q.contains("jar") || q.contains("mirror") ->
                Triple("Glass Container / Shard", "Glass", 81)
            q.contains("can") || q.contains("metal") || q.contains("tin") || q.contains("steel") || q.contains("aluminum") ->
                Triple("Scrap Metal / Beverage Can", "Metal", 85)
            q.contains("phone") || q.contains("battery") || q.contains("charger") || q.contains("wire") || q.contains("laptop") || q.contains("ewaste") || q.contains("e-waste") ->
                Triple("Consumer Electronics / E-Waste", "E-Waste", 90)
            q.contains("brick") || q.contains("cement") || q.contains("rubble") || q.contains("debris") || q.contains("concrete") ->
                Triple("Construction & Demolition Rubble", "Construction & Demolition", 82)
            q.contains("diaper") || q.contains("pad") || q.contains("sanitary") ->
                Triple("Sanitary Hygiene Waste", "Sanitary", 87)
            q.contains("medicine") || q.contains("syringe") || q.contains("bandage") || q.contains("tablet") ->
                Triple("Special Care Medical Household Item", "Special Care", 79)
            q.contains("cloth") || q.contains("shirt") || q.contains("jeans") || q.contains("fabric") ->
                Triple("Discarded Textile Garment", "Textile", 80)
            q.contains("paint") || q.contains("chemical") || q.contains("cfl") || q.contains("bulb") || q.contains("pesticide") ->
                Triple("Hazardous Household Chemical / Lamp", "Hazardous Household", 83)
            q.contains("suka") || q.contains("dry") ->
                Triple("Clean Dry Household Material", "Dry", 76)
            else -> Triple("Mixed / Ambiguous Waste Item", "Mixed", 48)
        }

        val (name, category, baseConfidence) = matched
        val finalConfidence = if (hasImageAttached && q.isNotBlank()) minOf(94, baseConfidence + 4) else baseConfidence
        val tier = when {
            finalConfidence >= 85 -> "High (85–100%)"
            finalConfidence >= 60 -> "Medium (60–84%)"
            else -> "Low (<60%)"
        }
        val info = WasteCatalog.infoFor(category)
        return WasteScanResult(
            wasteName = "$name [DEMO]",
            category = info.name,
            material = "${info.name} Material Stream",
            confidencePercent = finalConfidence,
            confidenceTier = tier,
            explanation = "DEMO AI keyword/sample match (not live computer vision). ${if (finalConfidence < 60) "Low confidence — please verify and correct the category manually below." else "Matched based on item description keywords."}",
            disposalMethod = info.disposalMethod,
            recyclingPossibility = info.recyclingPossibility,
            environmentalImpact = info.environmentalImpact,
            suggestedBinLabel = "${info.suggestedBin.label} (${info.suggestedBin.subtitle})",
            isLowConfidenceWarning = finalConfidence < 60
        )
    }

    override suspend fun detectGarbageFromReport(description: String, hasPhoto: Boolean): GarbageDetectionResult {
        delay(250)
        val q = description.lowercase()
        val issues = buildList {
            if (hasPhoto) add("Photo attached (awaiting live vision model)")
            if (q.contains("bin") || q.contains("overflow")) add("Overflowing Dustbin")
            if (q.contains("lake") || q.contains("drain") || q.contains("nalla") || q.contains("water")) add("Water / Drainage Contamination")
            if (q.contains("pile") || q.contains("dump") || q.contains("road")) add("Roadside Garbage Accumulation")
            if (isEmpty()) add("Visible Public Waste Accumulation (Demo Estimate)")
        }
        val scan = analyzeWasteItem(description, hasPhoto)
        val sev = when {
            q.contains("lake") || q.contains("drain") || q.contains("sewage") || q.contains("overflow") -> "CRITICAL"
            q.contains("plastic") || q.contains("debris") || q.contains("glass") -> "HIGH"
            else -> "MEDIUM"
        }
        return GarbageDetectionResult(
            detectedIssues = issues,
            suggestedCategory = scan.category,
            suggestedSeverity = sev,
            explanation = "DEMO AI suggestion based on your report text${if (hasPhoto) " & attached photo metadata" else ""}. You can adjust category and severity freely before submitting."
        )
    }

    override suspend fun askSwachhMitra(
        question: String,
        language: AppLanguage,
        oneLineOnly: Boolean,
        hasPhoto: Boolean
    ): AssistantReply {
        delay(300)
        val q = question.lowercase()
        val coreEnglish = when {
            q.contains("ola") || q.contains("wet") || q.contains("kitchen") || q.contains("peel") ->
                "Put Ola Kachara (wet kitchen waste, fruit peels, leftover food) in the Green Bin without plastic bags so it can be composted."
            q.contains("suka") || q.contains("dry") || q.contains("raddi") || q.contains("plastic") || q.contains("paper") ->
                "Rinse & dry Suka Kachara (plastic, paper, cardboard, raddi, metal) and place it in the Blue Bin for recycling."
            q.contains("kacharakundi") || q.contains("bin") || q.contains("overflow") ->
                "If a roadside kacharakundi / dustbin is overflowing, open Report Waste, pin GPS within Navi Mumbai, and submit a photo alert."
            q.contains("ghanta gadi") || q.contains("truck") || q.contains("vehicle") || q.contains("timing") ->
                "Keep Green (Wet) and Blue (Dry) streams separate before the Ghanta Gadi arrives. Note: this prototype does not claim live municipal vehicle timings."
            q.contains("e-waste") || q.contains("battery") || q.contains("bulb") || q.contains("paint") || q.contains("black") ->
                "E-waste, batteries, CFL bulbs, and paints go strictly in the Black Hazardous Bin or an authorized drop-off point—never regular garbage."
            q.contains("sanitary") || q.contains("medicine") || q.contains("red") ->
                "Wrap sanitary waste and expired medicines securely in newspaper marked with a red dot and place them in the Red Bin."
            q.contains("four") || q.contains("4") || q.contains("bin") || q.contains("segregat") ->
                "4-Bin Guide: Green = Wet Waste, Blue = Dry Recyclables, Red = Sanitary Waste, Black = Hazardous & E-Waste."
            else ->
                "Sort waste into 4 streams: Green (Wet/Ola Kachara), Blue (Dry/Suka Kachara & Raddi), Red (Sanitary), Black (Hazardous & E-Waste). Attach a photo or ask about any item!"
        }

        val localized = when (language) {
            AppLanguage.EN -> coreEnglish
            AppLanguage.HI -> "[DEMO AI • हिन्दी] $coreEnglish — गीला कचरा हरे डिब्बे में, सूखा कचरा नीले में, सैनिटरी लाल में और ई-वेस्ट/खतरनाक कचरा काले डिब्बे में डालें।"
            AppLanguage.MR -> "[DEMO AI • मराठी] $coreEnglish — ओला कचरा हिरव्या डब्यात, सुका कचरा निळ्या डब्यात, सॅनिटरी लाल डब्यात आणि ई-कचरा काळ्या डब्यात टाका."
            AppLanguage.HG -> "[DEMO AI • Hinglish] $coreEnglish — Simple rule: Ola Kachara Green bin mein, Suka/Raddi Blue mein, Sanitary Red mein, aur Battery/E-Waste Black bin mein daalein."
        }

        val finalMsg = if (oneLineOnly) {
            val single = localized.substringBefore(" — ")
            if (single.length > 140) single.take(137) + "..." else single
        } else {
            val photoNote = if (hasPhoto) "\n\n[Photo attached — Demo AI cannot inspect pixels directly without Firebase AI Logic.]" else ""
            "$localized$photoNote"
        }

        return AssistantReply(text = finalMsg)
    }
}
