package com.example.domain.model

/**
 * Recommendation grade as defined by the domain requirements:
 * A = Common preliminary recommendation for typical use.
 * B = Conditional recommendation requiring important material or application checks.
 * C = No reliable general recommendation without identifying the exact material, product, or application.
 *
 * NOTE: These grades do NOT represent adhesive strength or structural safety.
 */
enum class RecommendationGrade(
    val code: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val descriptionEn: String
) {
    GRADE_A(
        code = "A",
        titleAr = "توصية أولية شائعة",
        titleEn = "Common preliminary recommendation",
        descriptionAr = "توصية أولية شائعة للاستخدام النموذجي في الظروف العادية.",
        descriptionEn = "Common preliminary recommendation for typical use."
    ),
    GRADE_B(
        code = "B",
        titleAr = "توصية مشروطة",
        titleEn = "Conditional recommendation",
        descriptionAr = "توصية مشروطة تتطلب تدقيق نوع المادة بدقة أو مطابقة ظروف التطبيق والتجهيز.",
        descriptionEn = "Conditional recommendation requiring important material or application checks."
    ),
    GRADE_C(
        code = "C",
        titleAr = "لا توجد توصية عامة موثوقة",
        titleEn = "No reliable general recommendation",
        descriptionAr = "لا توجد توصية عامة موثوقة دون تحديد دقيق للمادة أو المنتج أو التطبيق، وتتطلب فحصاً مخبرياً أو تثبيتاً ميكانيكياً.",
        descriptionEn = "No reliable general recommendation without identifying the exact material, product, or application."
    );

    companion object {
        const val DISCLAIMER_AR = "تنبيه هام: درجات التوصية (A، B، C) تمثل ملائمة الحل للاستخدام النموذجي العام، ولا تعبر إطلاقاً عن القوة الميكانيكية القصوى أو الأمان الإنشائي المعتمد."

        fun fromCode(code: String): RecommendationGrade {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: GRADE_B
        }
    }
}
