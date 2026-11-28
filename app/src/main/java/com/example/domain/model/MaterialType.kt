package com.example.domain.model

/**
 * The 8 standard materials defined by the domain requirements.
 */
enum class MaterialType(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val descriptionAr: String,
    val isCriticalSubtype: Boolean = false
) {
    WOOD(
        id = "WOOD",
        nameAr = "خشب",
        nameEn = "Wood",
        descriptionAr = "أخشاب طبيعية ومصنعة، ألياف مسامية تمتص الرطوبة"
    ),
    PAPER(
        id = "PAPER",
        nameAr = "ورق وكرتون",
        nameEn = "Paper & Cardboard",
        descriptionAr = "ورق عادي ومقوى ومضلع عالي الامتصاص"
    ),
    CERAMIC(
        id = "CERAMIC",
        nameAr = "سيراميك وخزف",
        nameEn = "Ceramic & Porcelain",
        descriptionAr = "مواد خزفية وسيراميك مصقول أو غير مصقول"
    ),
    METAL(
        id = "METAL",
        nameAr = "معادن",
        nameEn = "Metal",
        descriptionAr = "حديد، ألمنيوم، نحاس، فولاذ (أسطح غير مسامية)"
    ),
    RUBBER(
        id = "RUBBER",
        nameAr = "مطاط",
        nameEn = "Rubber",
        descriptionAr = "إيلاستومرات طبيعية وصناعية متنوعة كيميائياً",
        isCriticalSubtype = true
    ),
    PLASTIC(
        id = "PLASTIC",
        nameAr = "بلاستيك",
        nameEn = "Plastic",
        descriptionAr = "بوليمرات حرارية وصلبة متفاوتة في الطاقة السطحية",
        isCriticalSubtype = true
    ),
    GLASS(
        id = "GLASS",
        nameAr = "زجاج",
        nameEn = "Glass",
        descriptionAr = "زجاج معدني شفاف أو معتم، سطح أملس ومحكم"
    ),
    FABRIC(
        id = "FABRIC",
        nameAr = "قماش وأنسجة",
        nameEn = "Fabric & Textiles",
        descriptionAr = "ألياف نسيجية قطنية وصناعية ومسامية ومرنة"
    );

    companion object {
        fun fromId(id: String): MaterialType {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: WOOD
        }
    }
}
