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
    val suggestedFamilyId: String? = null,
    val alternativeFamilyId: String? = null,
    val requiresSubtypeCheck: Boolean = materialA.isCriticalSubtype || materialB.isCriticalSubtype
) {
    /** Identifies the explicit seeder placeholder without changing the Room schema. */
    val isPlaceholder: Boolean
        get() = suggestedAdhesiveEn == "Preliminary Engineering Placeholder Record"

    /**
     * Evaluates effective recommendation taking into account specific subtypes chosen by user.
     * When Plastic or Rubber is UNKNOWN, clearly communicates uncertainty and adjusts grade to C if needed.
     */
    fun evaluate(
        plasticSubtype: PlasticSubtype? = null,
        rubberSubtype: RubberSubtype? = null
    ): EvaluatedRecommendation {
        // A plastic-to-rubber pair spans two chemically broad substrate families.
        // The current matrix has no product-specific evidence for both surfaces.
        val hasPlastic = materialA == MaterialType.PLASTIC || materialB == MaterialType.PLASTIC
        val hasRubber = materialA == MaterialType.RUBBER || materialB == MaterialType.RUBBER
        if (hasPlastic && hasRubber) {
            return EvaluatedRecommendation(
                baseRecord = this,
                effectiveGrade = RecommendationGrade.GRADE_C,
                effectiveSuggestedAdhesiveAr = "",
                effectiveAlternativeAdhesiveAr = null,
                hasUncertaintyWarning = true,
                subtypeNoticesAr = listOf(
                    "لا توجد توصية عامة موثوقة لهذا الزوج من البلاستيك والمطاط. يجب تحديد التركيب الدقيق لكل سطح، ثم اختيار منتج تنص نشرته الفنية صراحةً على توافقه مع المادتين وظروف الاستخدام؛ لا تكفي توصية مخصصة لأحد السطحين."
                ),
                effectiveSuggestedFamilyId = null,
                effectiveAlternativeFamilyId = null
            )
        }

        if (isPlaceholder) {
            return EvaluatedRecommendation(
                baseRecord = this,
                effectiveGrade = RecommendationGrade.GRADE_C,
                effectiveSuggestedAdhesiveAr = "",
                effectiveAlternativeAdhesiveAr = null,
                hasUncertaintyWarning = false,
                subtypeNoticesAr = emptyList(),
                effectiveSuggestedFamilyId = null,
                effectiveAlternativeFamilyId = null
            )
        }

        val notices = mutableListOf<String>()
        var effectiveGrade = grade
        var effectiveSuggestedAr = suggestedAdhesiveAr
        var effectiveAlternativeAr = alternativeAdhesiveAr
        var hasUncertaintyWarning = false
        var effectiveFamilyId = suggestedFamilyId
        var effectiveAlternativeId = alternativeFamilyId

        // Check if Plastic is involved and its subtype
        if (materialA == MaterialType.PLASTIC || materialB == MaterialType.PLASTIC) {
            when (plasticSubtype) {
                null, PlasticSubtype.UNKNOWN -> {
                    effectiveFamilyId = null
                    effectiveAlternativeId = null
                    hasUncertaintyWarning = true
                    effectiveGrade = RecommendationGrade.GRADE_C
                    notices.add(
                        "تنبيه عدم التيقن (بلاستيك): نوع البوليمر غير محدد. البلاستيك ليس مادة موحدة، فمواد مثل البولي إيثيلين (PE) والبولي بروبيلين (PP) قد يصعب لصقها بالمواد اللاصقة العامة؛ وقد يتطلب الأمر منتجاً مخصصاً أو معالجة سطحية أو لحاماً مناسباً حسب نوع البوليمر. يرجى تحديد نوع البلاستيك للحصول على توصية دقيقة."
                    )
                }
                PlasticSubtype.PE_PP -> {
                    effectiveFamilyId = null
                    effectiveAlternativeId = null
                    effectiveGrade = RecommendationGrade.GRADE_B
                    effectiveSuggestedAr = "سيانوأكريلات مخصص مع برايمر تنشيط أولي للأوليفينات (Polyolefin Primer) أو لاصق أكريليكي هيكلي هجين (Hybrid Acrylic MMA)"
                    effectiveAlternativeAr = "لحام حراري للبلاستيك أو تثبيت ميكانيكي (براغي / مسامير)"
                    notices.add(
                        "ملاحظة فنية: أسطح PE و PP ذات طاقة سطحية منخفضة جداً (Low Surface Energy). قد لا يحقق الصمغ السريع العادي أو الإيبوكسي التقليدي التصاقاً موثوقاً؛ يلزم منتج مصمم لأسطح الطاقة المنخفضة وتحضير مطابق لنشرته الفنية."
                    )
                }
                PlasticSubtype.PVC_RIGID -> {
                    effectiveAlternativeId = null
                    if (materialA == MaterialType.PLASTIC && materialB == MaterialType.PLASTIC) {
                        effectiveFamilyId = "SOLVENT_CEMENT"
                        effectiveGrade = RecommendationGrade.GRADE_B
                        effectiveSuggestedAr = "لحام مذيبات مخصص لوصلات PVC الصلب المتوافقة (PVC Solvent Cement)"
                        notices.add("يُستخدم لحام المذيبات لوصلات PVC الصلب المتوافقة فقط، مثل بعض وصلات الأنابيب والتجهيزات؛ لا تفترض صلاحيته لربط PVC بالخشب أو المعدن أو مواد أخرى.")
                    } else {
                        effectiveFamilyId = null
                        effectiveGrade = RecommendationGrade.GRADE_C
                        effectiveSuggestedAr = ""
                        notices.add("تم تحديد PVC الصلب، لكن لا توجد توصية عامة لهذا الزوج المختلف من المواد. تحقق من منتج يذكر صراحةً توافقه مع PVC الصلب والسطح الآخر.")
                    }
                }
                PlasticSubtype.PVC_FLEXIBLE -> {
                    effectiveAlternativeId = null
                    effectiveFamilyId = null
                    effectiveGrade = RecommendationGrade.GRADE_C
                    effectiveSuggestedAr = ""
                    notices.add("PVC المرن قد يحتوي على ملدنات تؤثر في الالتصاق؛ لا توجد توصية عامة موثوقة. يلزم منتج مقاوم للملدنات ومذكور صراحةً في نشرته أنه مناسب للمادة المقابلة.")
                }
                PlasticSubtype.PMMA -> {
                    effectiveAlternativeId = null
                    effectiveFamilyId = null
                    effectiveGrade = RecommendationGrade.GRADE_C
                    effectiveSuggestedAr = ""
                    notices.add("الأكريليك (PMMA) يختلف عن البولي كربونات؛ اختر نظاماً مخصصاً يحدد توافقه مع PMMA والسطح المقابل، وتحقق من احتمال التشقق الإجهادي أو التأثير البصري.")
                }
                PlasticSubtype.POLYCARBONATE -> {
                    effectiveAlternativeId = null
                    effectiveFamilyId = null
                    effectiveGrade = RecommendationGrade.GRADE_C
                    effectiveSuggestedAr = ""
                    notices.add("البولي كربونات (PC) ليس هو الأكريليك (PMMA). قد تتسبب بعض المذيبات أو التركيبات في تشقق الإجهاد؛ لا تستخدم لاصقاً عاماً دون تأكيد توافقه مع PC والسطح المقابل.")
                }
                PlasticSubtype.PVC, PlasticSubtype.ACRYLIC_PC -> {
                    effectiveAlternativeId = null
                    effectiveFamilyId = null
                    effectiveGrade = RecommendationGrade.GRADE_C
                    effectiveSuggestedAr = ""
                    notices.add("هذا تصنيف قديم واسع لا يحدد نوع البلاستيك بما يكفي؛ اختر النوع الدقيق قبل اعتماد أي لاصق.")
                }
                PlasticSubtype.ABS -> {
                    effectiveAlternativeId = null
                    effectiveFamilyId = "MMA"
                    effectiveSuggestedAr = "لاصق ميثيل ميثاكريلات الإنشائي (MMA) أو إيبوكسي مقوى"
                }
                PlasticSubtype.PS -> {
                    effectiveAlternativeId = null
                    effectiveFamilyId = null
                    effectiveSuggestedAr = "لاصق بولي يوريثان أو PVA خالي من المذيبات"
                    notices.add("تحذير: تجنب المذيبات التي تهاجم البوليسترين؛ تحقق من توافق المنتج مع PS في نشرته الفنية قبل الاستخدام.")
                }
            }
        }

        // Check if Rubber is involved and its subtype
        if (materialA == MaterialType.RUBBER || materialB == MaterialType.RUBBER) {
            when (rubberSubtype) {
                null, RubberSubtype.UNKNOWN -> {
                    effectiveFamilyId = null
                    effectiveAlternativeId = null
                    hasUncertaintyWarning = true
                    effectiveGrade = RecommendationGrade.GRADE_C
                    notices.add(
                        "تنبيه عدم التيقن (مطاط): نوع المطاط غير محدد. المطاط يختلف جذرياً في كيميائه؛ فبينما يقبل المطاط الطبيعي لاصق التماس العادي، فإن مطاط السيليكون وEPDM قد يحتاجان إلى أنظمة لاصقة ومعالجة سطحية مخصصة، ولا يمكن افتراض نجاح الإيبوكسي أو لاصق التماس المعتاد. يرجى تحديد النوع لتجنب تلف الرابطة."
                    )
                }
                RubberSubtype.SILICONE -> {
                    effectiveAlternativeId = null
                    effectiveFamilyId = "SILICONE_RTV"
                    effectiveGrade = RecommendationGrade.GRADE_C
                    effectiveSuggestedAr = "لاصق سيليكوني RTV مخصص للمعادن/المطاط مع برايمر سيليكوني"
                    effectiveAlternativeAr = "تثبيت ميكانيكي أو تفصيل حواشي ميكانيكية"
                    notices.add(
                        "تحذير فني: مطاط السيليكون صعب الالتصاق. لا تفترض نجاح الإيبوكسي أو السيانوأكريلات أو لاصق النيوبرين العام؛ قد تنجح أنظمة محددة مع برايمر متوافق وفق نشرة المنتج واختبار العينة."
                    )
                }
                RubberSubtype.EPDM -> {
                    effectiveAlternativeId = null
                    effectiveFamilyId = "CYANOACRYLATE"
                    effectiveGrade = RecommendationGrade.GRADE_B
                    effectiveSuggestedAr = "سيانوأكريلات مقوى بالإيلاستومر مع برايمر تنشيط EPDM"
                    notices.add("ملاحظة: EPDM مقاوم لكثير من العوامل، وقد يصعب لصقه بالمواد اللاصقة العامة دون تحضير مناسب؛ تحقق من توافق المنتج المحدد وإرشادات المعالجة في نشرته الفنية.")
                }
                RubberSubtype.NATURAL_SBR, RubberSubtype.NEOPRENE_NITRILE -> {
                    effectiveAlternativeId = null
                    effectiveFamilyId = "CONTACT_CEMENT"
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
            subtypeNoticesAr = notices,
            effectiveSuggestedFamilyId = effectiveFamilyId,
            effectiveAlternativeFamilyId = effectiveAlternativeId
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
    val subtypeNoticesAr: List<String>,
    val effectiveSuggestedFamilyId: String? = baseRecord.suggestedFamilyId,
    val effectiveAlternativeFamilyId: String? = baseRecord.alternativeFamilyId
)
