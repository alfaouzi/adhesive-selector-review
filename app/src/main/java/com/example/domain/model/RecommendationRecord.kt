package com.example.domain.model

/**
 * Domain representation of an adhesive recommendation for a material pair.
 */
data class RecommendationRecord(
    val pairKey: String,
    val materialA: MaterialType,
    val materialB: MaterialType,
    val grade: RecommendationGrade,
    val suggestedAdhesiveAr: String,
    val suggestedAdhesiveEn: String,
    val alternativeAdhesiveAr: String?,
    val alternativeAdhesiveEn: String?,
    val explanationAr: String,
    val explanationEn: String,
    val conditionsAndLimitationsAr: String,
    val conditionsAndLimitationsEn: String,
    val safetyWarningsAr: String,
    val safetyWarningsEn: String,
    val structuralNotesAr: String,
    val references: List<TechnicalReference> = emptyList(),
    val isVerified: Boolean = false,
    val requiresSubtypeCheck: Boolean = materialA.isCriticalSubtype || materialB.isCriticalSubtype
) {
    /**
     * Evaluates effective recommendation taking into account specific subtypes chosen by user.
     * When Plastic or Rubber is UNKNOWN, clearly communicates uncertainty and adjusts grade to C if needed.
     */
    fun evaluate(
        plasticSubtype: PlasticSubtype? = null,
        rubberSubtype: RubberSubtype? = null
    ): EvaluatedRecommendation {
        val notices = mutableListOf<String>()
        var effectiveGrade = grade
        var effectiveSuggestedAr = suggestedAdhesiveAr
        var effectiveAlternativeAr = alternativeAdhesiveAr
        var hasUncertaintyWarning = false

        // Check if Plastic is involved and its subtype
        if (materialA == MaterialType.PLASTIC || materialB == MaterialType.PLASTIC) {
            when (plasticSubtype) {
                null, PlasticSubtype.UNKNOWN -> {
                    hasUncertaintyWarning = true
                    effectiveGrade = RecommendationGrade.GRADE_C
                    notices.add(
                        "تنبيه عدم التيقن (بلاستيك): نوع البوليمر غير محدد. البلاستيك ليس مادة موحدة، فمواد مثل البولي إيثيلين (PE) والبولي بروبيلين (PP) تفشل حتماً مع المواد اللاصقة العامة وتتطلب برايمر تنشيط أولي أو لحام حراري. يرجى تحديد نوع البلاستيك للحصول على توصية دقيقة."
                    )
                }
                PlasticSubtype.PE_PP -> {
                    effectiveGrade = RecommendationGrade.GRADE_B
                    effectiveSuggestedAr = "سيانوأكريلات مخصص مع برايمر تنشيط أولي للأوليفينات (Polyolefin Primer) أو لاصق أكريليكي هيكلي هجين (Hybrid Acrylic MMA)"
                    effectiveAlternativeAr = "لحام حراري للبلاستيك أو تثبيت ميكانيكي (براغي / مسامير)"
                    notices.add(
                        "ملاحظة فنية: أسطح PE و PP ذات طاقة سطحية منخفضة جداً (Low Surface Energy). الصمغ السريع العادي أو الإيبوكسي التقليدي سيفكك تحت أدنى حمل."
                    )
                }
                PlasticSubtype.PVC -> {
                    effectiveSuggestedAr = "لاصق لحام المذيبات الخاص بـ PVC (Solvent Cement) أو سيانوأكريلات عالي اللزوجة"
                    notices.add("ملاحظة: لـ PVC الصلب يُفضل لحام المذيبات، أما لـ PVC المرن (المحتوي على ملدنات) فيلزم لاصق بولي يوريثان مقاوم للملدنات.")
                }
                PlasticSubtype.ACRYLIC_PC -> {
                    effectiveSuggestedAr = "لاصق UV الشفاف عالي النقاوة أو إيبوكسي بصري شفاف أو لحام المذيبات (Methylene Chloride)"
                    notices.add("ملاحظة: تجنب السيانوأكريلات السائل إذا كان المظهر مهماً لأنه يسبب تغيماً ضبابياً أبيض (Blooming / Frosting).")
                }
                PlasticSubtype.ABS -> {
                    effectiveSuggestedAr = "لاصق ميثيل ميثاكريلات الإنشائي (MMA) أو إيبوكسي مقوى"
                }
                PlasticSubtype.PS -> {
                    effectiveSuggestedAr = "لاصق بولي يوريثان أو PVA خالي من المذيبات"
                    notices.add("تحذير حرج: تجنب تماماً غراء التماس المحتوي على مذيبات أو السوبر جلو المحتوي على أسيتون لأنه يذيب البوليسترين ويفسد سطحه.")
                }
            }
        }

        // Check if Rubber is involved and its subtype
        if (materialA == MaterialType.RUBBER || materialB == MaterialType.RUBBER) {
            when (rubberSubtype) {
                null, RubberSubtype.UNKNOWN -> {
                    hasUncertaintyWarning = true
                    effectiveGrade = RecommendationGrade.GRADE_C
                    notices.add(
                        "تنبيه عدم التيقن (مطاط): نوع المطاط غير محدد. المطاط يختلف جذرياً في كيميائه؛ فبينما يقبل المطاط الطبيعي لاصق التماس العادي، فإن مطاط السيليكون وEPDM يفشلان تماماً مع الإيبوكسي وغراء التماس المعتاد. يرجى تحديد النوع لتجنب تلف الرابطة."
                    )
                }
                RubberSubtype.SILICONE -> {
                    effectiveGrade = RecommendationGrade.GRADE_C
                    effectiveSuggestedAr = "لاصق سيليكوني RTV مخصص للمعادن/المطاط مع برايمر سيليكوني"
                    effectiveAlternativeAr = "تثبيت ميكانيكي أو تفصيل حواشي ميكانيكية"
                    notices.add(
                        "تحذير فني قطعي: مطاط السيليكون لا يلتصق به الإيبوكسي أو السيانوأكريلات أو لاصق النيوبرين مطلقاً. يتطلب فقط كيمياء سيليكونية مطابقة."
                    )
                }
                RubberSubtype.EPDM -> {
                    effectiveGrade = RecommendationGrade.GRADE_B
                    effectiveSuggestedAr = "سيانوأكريلات مقوى بالإيلاستومر مع برايمر تنشيط EPDM"
                    notices.add("ملاحظة: EPDM خامل ومقاوم جداً، لا يلتصق بالمواد اللاصقة العامة دون معالجة مسبقة.")
                }
                RubberSubtype.NATURAL_SBR, RubberSubtype.NEOPRENE_NITRILE -> {
                    effectiveSuggestedAr = "لاصق تماس نيوبرين متعدد الأغراض (Neoprene Contact Cement)"
                    notices.add("ملاحظة التجهيز: يجب صنفرة سطح المطاط خفيفاً ومسحه بمذيب مناسب لإزالة زيوت القولبة قبل وضع الغراء.")
                }
            }
        }

        return EvaluatedRecommendation(
            baseRecord = this,
            effectiveGrade = effectiveGrade,
            effectiveSuggestedAdhesiveAr = effectiveSuggestedAr,
            effectiveAlternativeAdhesiveAr = effectiveAlternativeAr,
            hasUncertaintyWarning = hasUncertaintyWarning,
            subtypeNoticesAr = notices
        )
    }
}

/**
 * Encapsulates the evaluated advice presented to the user.
 */
data class EvaluatedRecommendation(
    val baseRecord: RecommendationRecord,
    val effectiveGrade: RecommendationGrade,
    val effectiveSuggestedAdhesiveAr: String,
    val effectiveAlternativeAdhesiveAr: String?,
    val hasUncertaintyWarning: Boolean,
    val subtypeNoticesAr: List<String>
)
