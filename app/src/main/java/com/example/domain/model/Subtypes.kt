package com.example.domain.model

/**
 * Plastic subtypes to avoid treating chemically different polymers as interchangeable.
 * Legacy broad categories remain parseable for compatibility but are hidden from selection.
 */
enum class PlasticSubtype(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val isLowSurfaceEnergy: Boolean,
    val technicalNoteAr: String,
    val isSelectable: Boolean = true
) {
    UNKNOWN(
        id = "UNKNOWN",
        nameAr = "لا أعلم / غير محدد",
        nameEn = "I don't know / Unspecified",
        isLowSurfaceEnergy = true,
        technicalNoteAr = "النوع غير محدد. تختلف قابلية الالتصاق بين البوليمرات؛ لا يمكن اختيار لاصق موثوق قبل تحديد نوع البلاستيك أو مراجعة تعليمات منتج مخصص."
    ),
    PE_PP(
        id = "PE_PP",
        nameAr = "بولي إيثيلين أو بولي بروبيلين (PE / PP)",
        nameEn = "Polyethylene / Polypropylene (PE/PP)",
        isLowSurfaceEnergy = true,
        technicalNoteAr = "مواد ذات طاقة سطحية منخفضة جداً (LSE)، وقد يصعب لصقها بالمواد اللاصقة المعتادة. يلزم التحقق من منتج مخصص للأوليفينات أو معالجة سطحية معتمدة أو طريقة ربط بديلة."
    ),
    PVC_RIGID(
        id = "PVC_RIGID",
        nameAr = "بولي فينيل كلوريد صلب (PVC-U)",
        nameEn = "Rigid PVC (PVC-U)",
        isLowSurfaceEnergy = false,
        technicalNoteAr = "قد يناسب لحام المذيبات بعض وصلات PVC الصلب المتوافقة، خصوصاً الأنابيب والتجهيزات؛ لا يُعمم على ربطه بمواد أخرى."
    ),
    PVC_FLEXIBLE(
        id = "PVC_FLEXIBLE",
        nameAr = "بولي فينيل كلوريد مرن (PVC-P)",
        nameEn = "Flexible Plasticized PVC (PVC-P)",
        isLowSurfaceEnergy = false,
        technicalNoteAr = "قد تؤثر الملدنات في الالتصاق أو تنتقل إلى اللاصق؛ يلزم منتج مقاوم للملدنات ومصرح به لهذا الاستخدام."
    ),
    PMMA(
        id = "PMMA",
        nameAr = "أكريليك (PMMA / زجاج شبكي)",
        nameEn = "Acrylic (PMMA)",
        isLowSurfaceEnergy = false,
        technicalNoteAr = "يختلف عن البولي كربونات؛ تحقق من توافق اللاصق والمذيب مع PMMA ومن احتمال التشقق الإجهادي أو تغير المظهر."
    ),
    POLYCARBONATE(
        id = "POLYCARBONATE",
        nameAr = "بولي كربونات (PC)",
        nameEn = "Polycarbonate (PC)",
        isLowSurfaceEnergy = false,
        technicalNoteAr = "يختلف عن الأكريليك؛ بعض المذيبات والمواد الكيميائية قد تسبب تشقق الإجهاد، لذا يلزم تحقق خاص من توافق المنتج."
    ),
    ABS(
        id = "ABS",
        nameAr = "أكريلونيتريل بوتادين ستايرين (ABS)",
        nameEn = "ABS Plastic",
        isLowSurfaceEnergy = false,
        technicalNoteAr = "بوليمر متماسك؛ تختلف الأنظمة المناسبة حسب الركيزة المقابلة وتصميم الوصلة ونشرة المنتج."
    ),
    PS(
        id = "PS",
        nameAr = "بوليسترين أو فوم الفلين (PS)",
        nameEn = "Polystyrene (PS / Styrofoam)",
        isLowSurfaceEnergy = false,
        technicalNoteAr = "حساس لبعض المذيبات الكيميائية؛ تحقق من أن اللاصق آمن للبوليسترين ولا يذيبه."
    ),
    @Deprecated("Use PVC_RIGID or PVC_FLEXIBLE")
    PVC(
        id = "PVC",
        nameAr = "PVC (تصنيف قديم غير محدد)",
        nameEn = "PVC (legacy unspecified)",
        isLowSurfaceEnergy = false,
        technicalNoteAr = "تصنيف قديم لا يميز بين PVC الصلب والمرن؛ لا تستخدمه لتحديد لاصق.",
        isSelectable = false
    ),
    @Deprecated("Use PMMA or POLYCARBONATE")
    ACRYLIC_PC(
        id = "ACRYLIC_PC",
        nameAr = "أكريليك أو بولي كربونات (تصنيف قديم)",
        nameEn = "Acrylic / Polycarbonate (legacy combined)",
        isLowSurfaceEnergy = false,
        technicalNoteAr = "تصنيف قديم يجمع بوليمرين مختلفين؛ لا تستخدمه لتحديد لاصق.",
        isSelectable = false
    );

    companion object {
        fun fromId(id: String): PlasticSubtype {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: UNKNOWN
        }
    }
}

/**
 * Rubber subtypes to address specific elastomer bonding chemistry.
 */
enum class RubberSubtype(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val isDifficultBond: Boolean,
    val technicalNoteAr: String
) {
    UNKNOWN(
        id = "UNKNOWN",
        nameAr = "لا أعلم / غير محدد",
        nameEn = "I don't know / Unspecified",
        isDifficultBond = true,
        technicalNoteAr = "نوع المطاط غير محدد. مطاط السيليكون وEPDM يتطلبان معالجات كيميائية مخصصة، بينما تختلف قابلية لصق المطاط الطبيعي والصناعي حسب التركيبة."
    ),
    NATURAL_SBR(
        id = "NATURAL_SBR",
        nameAr = "مطاط طبيعي أو صناعي عام (NR / SBR)",
        nameEn = "Natural Rubber / SBR",
        isDifficultBond = false,
        technicalNoteAr = "قد يناسبه لاصق تماس متوافق أو سيانوأكريلات مرن وفق نوع المطاط والسطح المقابل ونشرة المنتج."
    ),
    NEOPRENE_NITRILE(
        id = "NEOPRENE_NITRILE",
        nameAr = "نيوبرين أو نتريل (CR / NBR)",
        nameEn = "Neoprene / Nitrile",
        isDifficultBond = false,
        technicalNoteAr = "تختلف الأنظمة المناسبة بين النيوبرين والنتريل؛ تحقق من توافق المنتج المحدد مع نوع المطاط."
    ),
    EPDM(
        id = "EPDM",
        nameAr = "إي بي دي إم (EPDM مقاوم للعوامل الجوية)",
        nameEn = "EPDM Rubber",
        isDifficultBond = true,
        technicalNoteAr = "سطحه منخفض الطاقة وصعب الالتصاق؛ قد تتطلب بعض التطبيقات نظاماً مخصصاً وبرايمر متوافقاً، ويجب التحقق من نشرة المنتج."
    ),
    SILICONE(
        id = "SILICONE",
        nameAr = "مطاط السيليكون (Silicone Rubber)",
        nameEn = "Silicone Rubber",
        isDifficultBond = true,
        technicalNoteAr = "مطاط السيليكون صعب الالتصاق بالمواد اللاصقة العامة. قد تنجح أنظمة محددة، بما فيها بعض أنظمة السيانوأكريلات مع برايمر متوافق، وفق نشرة المنتج واختبار العينة؛ لا توجد قاعدة واحدة لكل المنتجات."
    );

    companion object {
        fun fromId(id: String): RubberSubtype {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: UNKNOWN
        }
    }
}
