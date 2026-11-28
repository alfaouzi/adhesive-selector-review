package com.example.domain.model

/**
 * Plastic subtypes to prevent generalized bonding failure.
 * Polymers differ radically in surface energy and solvent resistance.
 */
enum class PlasticSubtype(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val isLowSurfaceEnergy: Boolean,
    val technicalNoteAr: String
) {
    UNKNOWN(
        id = "UNKNOWN",
        nameAr = "لا أعلم / غير محدد",
        nameEn = "I don't know / Unspecified",
        isLowSurfaceEnergy = true,
        technicalNoteAr = "النوع غير محدد. البوليمرات تتفاوت بشكل حاد (من PP غير القابل للالتصاق بالصمغ العادي إلى PVC السهل). لا يمكن إعطاء توصية حاسمة دون فحص المادة."
    ),
    PE_PP(
        id = "PE_PP",
        nameAr = "بولي إيثيلين أو بولي بروبيلين (PE / PP)",
        nameEn = "Polyethylene / Polypropylene (PE/PP)",
        isLowSurfaceEnergy = true,
        technicalNoteAr = "مواد ذات طاقة سطحية منخفضة جداً (LSE). تفشل معها غالبية المواد اللاصقة المعتادة دون برايمر مخصص للأوليفينات أو لحام حراري."
    ),
    PVC(
        id = "PVC",
        nameAr = "بولي فينيل كلوريد صلب أو مرن (PVC)",
        nameEn = "Polyvinyl Chloride (PVC)",
        isLowSurfaceEnergy = false,
        technicalNoteAr = "يقبل اللحام بالمذيبات (Solvent Cement) أو السيانوأكريلات والبولي يوريثان."
    ),
    ACRYLIC_PC(
        id = "ACRYLIC_PC",
        nameAr = "أكريليك أو بولي كربونات (Plexiglass / PC)",
        nameEn = "Acrylic / Polycarbonate (PMMA / PC)",
        isLowSurfaceEnergy = false,
        technicalNoteAr = "يقبل اللحام بالمذيبات أو الإيبوكسي الصافي أو لاصق UV الشفاف."
    ),
    ABS(
        id = "ABS",
        nameAr = "أكريلونيتريل بوتادين ستايرين (ABS)",
        nameEn = "ABS Plastic",
        isLowSurfaceEnergy = false,
        technicalNoteAr = "بوليمر متماسك يقبل اللحام الميثيل ميثاكريلات (MMA) والإيبوكسي والسيانوأكريلات."
    ),
    PS(
        id = "PS",
        nameAr = "بوليسترين أو فوم الفلين (PS)",
        nameEn = "Polystyrene (PS / Styrofoam)",
        isLowSurfaceEnergy = false,
        technicalNoteAr = "حساس جداً للمذيبات الكيميائية، ويجب تجنب المواد اللاصقة المحتوية على مذيبات عضوية تذيبه."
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
        technicalNoteAr = "نوع المطاط غير محدد. مطاط السيليكون وEPDM يتطلبان معالجات كيميائية نادرة، بينما المطاط الطبيعي يقبل لاصق التماس العادي."
    ),
    NATURAL_SBR(
        id = "NATURAL_SBR",
        nameAr = "مطاط طبيعي أو صناعي عام (NR / SBR)",
        nameEn = "Natural Rubber / SBR",
        isDifficultBond = false,
        technicalNoteAr = "يقبل لاصق التماس النيوبرين (Contact Cement) أو السيانوأكريلات المرن بعد صنفرة خفيفة وإزالة الشحوم."
    ),
    NEOPRENE_NITRILE(
        id = "NEOPRENE_NITRILE",
        nameAr = "نيوبرين أو نتريل (CR / NBR)",
        nameEn = "Neoprene / Nitrile",
        isDifficultBond = false,
        technicalNoteAr = "مقاوم للزيوت والحرارة، يقبل لاصق النيوبرين أو لاصق النتريل المتخصص أو السيانوأكريلات المقوى."
    ),
    EPDM(
        id = "EPDM",
        nameAr = "إي بي دي إم (EPDM مقاوم للعوامل الجوية)",
        nameEn = "EPDM Rubber",
        isDifficultBond = true,
        technicalNoteAr = "خامل كيميائياً، يتطلب سيانوأكريلات مخصص عالي الأداء مع برايمر تنشيط سطحي."
    ),
    SILICONE(
        id = "SILICONE",
        nameAr = "مطاط السيليكون (Silicone Rubber)",
        nameEn = "Silicone Rubber",
        isDifficultBond = true,
        technicalNoteAr = "لا تلتصق به المواد اللاصقة التقليدية (الإيبوكسي والسيانوأكريلات تفشل حتماً). يتطلب فقط مادة لاصقة سيليكونية أو برايمر سيليكوني متخصص جداً."
    );

    companion object {
        fun fromId(id: String): RubberSubtype {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: UNKNOWN
        }
    }
}
