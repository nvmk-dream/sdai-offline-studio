package com.shifthackz.aisdv1.presentation.app

data class StudioQuickChip(
    val label: String,
    val tag: String,
)

data class ExpandedStudioPrompts(
    val prompt: String,
    val negativePrompt: String,
)

object SimpleQuickChips {
    val categories: Map<String, List<StudioQuickChip>> = linkedMapOf(
        "உடை மடிப்பு" to listOf(
            StudioQuickChip(
                "புடவை முட்டி வரை சொருகி",
                "full-length cotton saree pulled upward from ankle hem to knee level and tucked tightly into waist in thick twisted horizontal bunched folds and gathered cloth rolls around hips, natural diagonal cloth tension above knees, bare lower legs below knees, not a cut short skirt",
            ),
            StudioQuickChip(
                "நைட்டி முட்டி வரை சொருகி",
                "full-length cotton house nighty hem lifted upward to knee height and tucked thickly into waist in dense bunched wrinkled fabric folds overhanging waist, bare calves below knees",
            ),
            StudioQuickChip(
                "பாவாடை முட்டி வரை சொருகி",
                "long traditional pavadai skirt hitched up to knee level and gathered tightly tucked into waist with crinkled bunched pleats, bare lower legs below knees",
            ),
            StudioQuickChip(
                "Casual / Unpleated சொருகி",
                "casual unpleated saree wrapped tightly and tucked firmly into waist in thick bunched gathered fabric creases around hips",
            ),
            StudioQuickChip(
                "புடவை நேர்த்தியான மடிப்பு",
                "traditional full floor-length saree draped modestly down to ankles, crisp vertical center pleats, neatly pinned pallu and smooth unbroken hemline",
            ),
            StudioQuickChip(
                "பட்டுப் புடவை",
                "rich Kanjeevaram silk saree with gold zari border, realistic heavy silk sheen and folded pleats",
            ),
            StudioQuickChip(
                "லூஸ் நைட்டி",
                "casual South Indian printed cotton house nighty flowing naturally in soft loose cotton folds",
            ),
        ),
        "உடல்வாகு" to listOf(
            StudioQuickChip("பூசினாற்போல", "plump"),
            StudioQuickChip("குள்ளமான / சிறிய உடல்வாகு", "petite"),
            StudioQuickChip("இறுக்கமான மெலிந்த உடல்வாகு", "lean"),
            StudioQuickChip("தசைப்பிடிப்பான உடல்வாகு", "muscular"),
            StudioQuickChip("சராசரி உடல்வாகு", "average body"),
            StudioQuickChip("வளைவு நெளிவான உடல்வாகு", "curvy"),
            StudioQuickChip("கொழுகொழுப்பான உடல்வாகு", "chubby"),
            StudioQuickChip("சதைப்பற்றான உடல்வாகு", "heavy-set"),
            StudioQuickChip("பெரிய / பருமனான உடல்வாகு", "plus-size"),
            StudioQuickChip("எடுப்பான உடல்வாகு", "full-figured"),
            StudioQuickChip("அகன்ற தோள்பட்டை", "broad shoulders"),
        ),
        "வயிறு & தொடை" to listOf(
            StudioQuickChip("தட்டையான வயிறு", "flat belly"),
            StudioQuickChip("இடுப்பு மடிப்பு", "muffin top"),
            StudioQuickChip("அடிவயிற்றுத் தொப்பை", "lower belly"),
            StudioQuickChip("பருமனான தொடை", "thick thighs"),
            StudioQuickChip("கனமான தொடை", "heavy thighs"),
            StudioQuickChip("அகன்ற இடுப்பு", "wide hips"),
            StudioQuickChip("பெரிய பின்பகுதி", "big butt"),
            StudioQuickChip("மெலிந்த இடுப்பு", "slimmer waist"),
            StudioQuickChip("மெலிந்த தொடை", "slender thighs"),
        ),
        "நிலை & முழு உடல்" to listOf(
            StudioQuickChip("தலை முதல் கால் வரை", "head to foot"),
            StudioQuickChip("முழு உடல்", "full body portrait"),
            StudioQuickChip("நிற்கும் நிலை", "standing pose"),
            StudioQuickChip("உட்கார்ந்த நிலை", "sitting pose"),
            StudioQuickChip("கால் விரித்து உட்கார்ந்து", "sitting legs apart"),
            StudioQuickChip("மடக்கிய முழங்கால்", "bent knees"),
            StudioQuickChip("படுக்கையில் படுத்து", "lying on bed"),
            StudioQuickChip("தூங்கும் நிலை", "sleeping pose"),
            StudioQuickChip("கால் விரித்த நிலை", "legs spread wide"),
            StudioQuickChip("திறந்த கால்கள்", "open legs"),
            StudioQuickChip("மண்டியிட்ட நிலை", "kneeling pose"),
            StudioQuickChip("வெறும் பாதம்", "bare feet"),
            StudioQuickChip("நடக்கும் நிலை", "walking pose, natural stride"),
        ),
        "மார்பகம்" to listOf(
            StudioQuickChip("பெரிய மார்பகம்", "large breasts"),
            StudioQuickChip("மிகப் பெரிய மார்பகம்", "huge breasts"),
            StudioQuickChip("நடுத்தர மார்பகம்", "medium breasts"),
            StudioQuickChip("சிறிய மார்பகம்", "small breasts"),
            StudioQuickChip("உறுதியான மார்பகம்", "perky breasts"),
            StudioQuickChip("இயற்கை தொங்கும் மார்பகம்", "natural sagging breasts"),
            StudioQuickChip("கனமான மார்பகம்", "heavy breasts"),
            StudioQuickChip("உப்பிய காம்பு", "puffy nipples"),
            StudioQuickChip("விறைத்த காம்பு", "erect nipples"),
            StudioQuickChip("சிறிய காம்பு", "small nipples"),
            StudioQuickChip("பெரிய கருவளையம்", "large areola"),
            StudioQuickChip("கருமையான கருவளையம்", "dark areola"),
            StudioQuickChip("இளஞ்சிவப்பு காம்பு", "pink nipples"),
            StudioQuickChip("உள்ளடங்கிய காம்பு", "inverted nipples"),
        ),
        "NSFW" to listOf(
            StudioQuickChip("உடை இல்லாமல்", "nude"),
            StudioQuickChip("நிர்வாணம்", "naked"),
            StudioQuickChip("தணிக்கை இல்லை", "uncensored"),
            StudioQuickChip("இயற்கை தோல்", "photorealistic skin, subtle skin pores"),
            StudioQuickChip("இயற்கை வெளிச்சம்", "natural lighting"),
            StudioQuickChip("துல்லிய உடல் அமைப்பு", "anatomically detailed"),
        ),
        "ஆண்" to listOf(
            StudioQuickChip("தசைப்பிடிப்பான ஆண்", "muscular man"),
            StudioQuickChip("பெரிய ஆணுறுப்பு", "big cock"),
            StudioQuickChip("தடித்த தண்டு", "thick shaft"),
            StudioQuickChip("விறைத்த நிலை", "erect penis"),
            StudioQuickChip("நரம்பு தெரியும்", "veiny"),
            StudioQuickChip("அகன்ற தோள்பட்டை", "broad shoulders"),
        ),
        "முடி" to listOf(
            StudioQuickChip("இயற்கை அந்தரங்க முடி", "natural pubic hair"),
            StudioQuickChip("அடர்த்தியான அந்தரங்க முடி", "thick pubic hair"),
            StudioQuickChip("சீரமைக்கப்பட்ட முடி", "trimmed pubic hair"),
            StudioQuickChip("முடி நிறைந்த பிறப்புறுப்பு", "hairy pussy"),
            StudioQuickChip("இயற்கை உடல் முடி", "natural body hair"),
            StudioQuickChip("அக்குள் முடி", "armpit hair"),
            StudioQuickChip("மார்பு முடி", "chest hair"),
        ),
        "Lighting & Style" to listOf(
            StudioQuickChip("DSLR Real Skin", "photorealistic skin, subtle pores, shot on 50mm DSLR, RAW photo"),
            StudioQuickChip("Natural Daylight", "soft natural daylight, candid Indian home environment"),
            StudioQuickChip("Golden Hour", "warm golden hour sunlight, soft natural rim light"),
            StudioQuickChip("South Indian Woman", "photorealistic South Indian woman, natural facial features"),
        ),
    )

    val defaultNegativeChips: List<StudioQuickChip> = listOf(
        StudioQuickChip("Anti-Cut Skirt", "cropped mini saree, tailored short hem, cut-off skirt seam, stiff straight hem"),
        StudioQuickChip("No Blur", "blurry, out of focus"),
        StudioQuickChip("Fix Hands", "deformed hands, extra fingers"),
        StudioQuickChip("Natural Skin", "plastic skin, airbrushed, waxy"),
        StudioQuickChip("Clean Anatomy", "bad anatomy, distorted body"),
        StudioQuickChip("No Watermark", "watermark, text, logo"),
    )


    val defaultNegativeChips: List<StudioQuickChip> = listOf(
        StudioQuickChip("Bad Anatomy", "bad anatomy, deformed limbs, distorted proportions"),
        StudioQuickChip("Extra Fingers", "extra fingers, mutated hands, fused fingers"),
        StudioQuickChip("Cartoon / 3D", "cartoon, anime, 3d render, cgi, illustration, painting"),
        StudioQuickChip("Cut Saree Fix", "cropped mini saree, tailored short hem, cut-off skirt seam, stiff straight hem"),
        StudioQuickChip("Low Quality", "blurry, lowres, watermark, text, overexposed, plastic skin"),
    )

    val defaultNegativePreset: String =
        "ugly, deformed, blurry, lowres, bad anatomy, extra fingers, cartoon, 3d render, cropped mini saree, cut-off skirt seam"

    fun parseCustomChips(raw: String): Map<String, List<StudioQuickChip>> {
        if (raw.isBlank()) return emptyMap()
        val result = linkedMapOf<String, MutableList<StudioQuickChip>>()
        raw.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { line ->
                val parts = line.split("\t")
                if (parts.size >= 3) {
                    val cat = parts[0].ifBlank { "Custom" }
                    val label = parts[1].trim()
                    val tag = parts[2].trim()
                    if (label.isNotEmpty() && tag.isNotEmpty()) {
                        result.getOrPut(cat) { mutableListOf() }
                            .add(StudioQuickChip(label = label, tag = tag))
                    }
                }
            }
        return result
    }

    fun encodeCustomChips(map: Map<String, List<StudioQuickChip>>): String =
        buildString {
            map.forEach { (cat, chips) ->
                val safeCat = cat.replace("\t", " ").replace("\n", " ").trim().ifBlank { "Custom" }
                chips.forEach { chip ->
                    val safeLabel = chip.label.replace("\t", " ").replace("\n", " ").trim()
                    val safeTag = chip.tag.replace("\t", " ").replace("\n", " ").trim()
                    if (safeLabel.isNotEmpty() && safeTag.isNotEmpty()) {
                        append(safeCat).append("\t").append(safeLabel).append("\t").append(safeTag).append("\n")
                    }
                }
            }
        }

    fun splitTags(text: String): List<String> =
        text.split(',').map { it.trim() }.filter { it.isNotEmpty() }

    fun isChipActive(text: String, tag: String): Boolean {
        val targets = splitTags(tag)
        if (targets.isEmpty()) return false
        val active = splitTags(text).map { it.lowercase() }.toSet()
        return targets.all { it.lowercase() in active }
    }

    fun toggleTag(existing: String, tag: String): String {
        val targets = splitTags(tag)
        if (targets.isEmpty()) return existing
        val parts = splitTags(existing).toMutableList()
        val activeLower = parts.map { it.lowercase() }.toSet()
        if (targets.all { it.lowercase() in activeLower }) {
            val removeSet = targets.map { it.lowercase() }.toSet()
            parts.removeAll { it.lowercase() in removeSet }
        } else {
            for (t in targets) {
                if (parts.none { it.equals(t, ignoreCase = true) }) {
                    parts.add(t)
                }
            }
        }
        return parts.joinToString(", ")
    }

    fun hasDressTuckCue(prompt: String): Boolean {
        val lower = prompt.lowercase()
        return prompt.contains("முட்டி") ||
            prompt.contains("சொருகி") ||
            prompt.contains("சொருக") ||
            prompt.contains("ஏற்றி") ||
            lower.contains("tucked") ||
            lower.contains("pulled up") ||
            lower.contains("hitched up") ||
            lower.contains("unpleated")
    }

    fun expandDressStylePhysics(
        rawPrompt: String,
        rawNegative: String,
    ): ExpandedStudioPrompts {
        var prompt = rawPrompt.trim()
        var negative = rawNegative.trim()
        val lower = prompt.lowercase()

        val hasNighty = lower.contains("nighty") ||
            lower.contains("nightgown") ||
            prompt.contains("நைட்டி")
        val hasPavadai = lower.contains("pavadai") ||
            lower.contains("skirt") ||
            prompt.contains("பாவாடை")
        val hasSaree = lower.contains("saree") ||
            lower.contains("sari") ||
            prompt.contains("புடவை") ||
            prompt.contains("சேலை")

        val hasTuckOrLift = hasDressTuckCue(prompt) ||
            lower.contains("tuck") ||
            lower.contains("knee")

        val hasFormalPleat = prompt.contains("நாகரிகமான") ||
            prompt.contains("முறையாக") ||
            prompt.contains("நேர்த்தியான மடிப்பு") ||
            (lower.contains("pleated") && !lower.contains("unpleated"))

        if (hasTuckOrLift) {
            val alreadyExpanded = lower.contains("twisted horizontal bunched") ||
                lower.contains("thick bunched wrinkled fabric folds") ||
                lower.contains("crinkled bunched pleats")
            if (!alreadyExpanded) {
                val physics = when {
                    hasNighty -> "full-length nighty fabric lifted upward to knee level and tucked thickly into waist in dense gathered horizontal cloth creases and overhanging fabric fold, bare calves below knees"
                    hasPavadai -> "long pavadai skirt hem hitched upward to knee level and gathered tightly tucked into waist with crinkled bunched pleats, bare lower legs below knees"
                    else -> "full-length saree cloth pulled upward from ankle hem to knee level and tightly gathered and tucked into waistband in thick twisted horizontal bunched fabric rolls around waist and hip, diagonal folded fabric creases above knees, realistic bare calves below knees, heavy authentic cloth tension, never a cut short skirt"
                }
                prompt = if (prompt.isEmpty()) physics else "$prompt, $physics"
            }
            val antiCutTerms = listOf(
                "cropped mini saree",
                "tailored short hem",
                "cut-off skirt seam",
                "stiff straight hem",
                "short mini skirt",
            )
            val negLower = negative.lowercase()
            val missing = antiCutTerms.filter { it.lowercase() !in negLower }
            if (missing.isNotEmpty()) {
                negative = if (negative.isEmpty()) {
                    missing.joinToString(", ")
                } else {
                    "$negative, ${missing.joinToString(", ")}"
                }
            }
        } else if (hasFormalPleat && hasSaree && !lower.contains("crisp vertical center pleats")) {
            val formal = "traditional full floor-length saree draped modestly to ankles, crisp vertical center pleats, neatly pinned pallu and smooth unbroken hemline"
            prompt = if (prompt.isEmpty()) formal else "$prompt, $formal"
        }

        return ExpandedStudioPrompts(prompt = prompt, negativePrompt = negative)
    }
}
