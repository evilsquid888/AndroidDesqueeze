package com.desqueeze.domain.model

enum class SqueezeRatio(
    val value: Float,
    val displayName: String,
    val description: String
) {
    RATIO_1_33(1.33f, "1.33x", "4:3 → 16:9"),
    RATIO_1_5(1.5f, "1.5x", "3:2 → 2.35:1"),
    RATIO_1_8(1.8f, "1.8x", "16:9 → 2.8:1"),
    RATIO_2_0(2.0f, "2.0x", "1:1 → 2:1"),
    CUSTOM(1.0f, "Custom", "User defined");

    companion object {
        // Known anamorphic lens models and their squeeze ratios
        private val LENS_DATABASE = mapOf(
            // Sirui lenses
            "sirui 50mm" to RATIO_1_33,
            "sirui 35mm" to RATIO_1_33,
            "sirui 24mm" to RATIO_1_33,
            "sirui 75mm" to RATIO_1_33,

            // Moondog Labs
            "moondog 1.33x" to RATIO_1_33,
            "moondog 1.55x" to RATIO_1_5,

            // Moment
            "moment anamorphic" to RATIO_1_33,

            // SLR Magic
            "slr magic 2x" to RATIO_2_0,
            "slr magic 1.33x" to RATIO_1_33,

            // Generic patterns
            "anamorphic 2x" to RATIO_2_0,
            "anamorphic 1.8x" to RATIO_1_8,
            "anamorphic 1.5x" to RATIO_1_5,
            "anamorphic 1.33x" to RATIO_1_33
        )

        fun detectFromLensModel(lensModel: String?): SqueezeRatio? {
            if (lensModel == null) return null

            val normalizedModel = lensModel.lowercase()

            // Check for exact matches first
            LENS_DATABASE.entries.forEach { (pattern, ratio) ->
                if (normalizedModel.contains(pattern)) {
                    return ratio
                }
            }

            // Check for generic anamorphic keyword
            if (normalizedModel.contains("anamorphic") || normalizedModel.contains("anamorphot")) {
                // Default to 1.33x if no specific ratio found
                return RATIO_1_33
            }

            return null
        }

        fun fromValue(value: Float): SqueezeRatio {
            return values().find { it.value == value } ?: CUSTOM.apply {
                // For custom ratio, we'll need to handle this differently
                // in the UI layer
            }
        }
    }
}