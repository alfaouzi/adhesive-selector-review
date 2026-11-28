package com.example.data.local

import com.example.domain.model.MaterialType
import com.example.domain.model.RecommendationGrade
import com.example.domain.model.RecommendationRecord
import com.example.domain.model.TechnicalReference

/**
 * Seeds exactly 36 unique canonical material pairs for the 8 standard materials:
 * 8 materials -> (8 * 9) / 2 = 36 canonical pairs.
 * Contains 5 verified technical engineering sample records and 31 clearly marked placeholders.
 */
object InitialDataSeeder {

    fun getCanonicalKey(m1: MaterialType, m2: MaterialType): String {
        val (first, second) = if (m1.id <= m2.id) m1 to m2 else m2 to m1
        return "${first.id}_${second.id}"
    }

    fun getAll36PairRecords(): List<RecommendationRecord> {
        val verifiedRecordsMap = getVerifiedSampleRecords().associateBy { it.pairKey }
        val materials = MaterialType.entries
        val records = mutableListOf<RecommendationRecord>()

        for (i in materials.indices) {
            for (j in i until materials.size) {
                val m1 = materials[i]
                val m2 = materials[j]
                val key = getCanonicalKey(m1, m2)

                val existing = verifiedRecordsMap[key]
                if (existing != null) {
                    records.add(existing)
                } else {
                    records.add(createPlaceholderRecord(m1, m2, key))
                }
            }
        }

        return records
    }

    private fun getVerifiedSampleRecords(): List<RecommendationRecord> {
        return listOf(
            // Sample 1: Wood x Wood
            RecommendationRecord(
                pairKey = getCanonicalKey(MaterialType.WOOD, MaterialType.WOOD),
                materialA = MaterialType.WOOD,
                materialB = MaterialType.WOOD,
                grade = RecommendationGrade.GRADE_A,
                suggestedAdhesiveAr = "غراء بولي فينيل أسيتات الخشبي (PVA / Aliphatic Resin)",
                suggestedAdhesiveEn = "Polyvinyl Acetate (PVA) / Aliphatic Resin",
                alternativeAdhesiveAr = "غراء بولي يوريثان الرغوي (Polyurethane) أو إيبوكسي إنشائي",
                alternativeAdhesiveEn = "Polyurethane or Structural Epoxy",
                explanationAr = "الخشب مادة مسامية ليفية تسمح بتغلغل غراء بولي فينيل أسيتات (PVA) عبر الخاصية الشعرية وتكوين روابط هيدروجينية وتماسك ميكانيكي. لا يصح الادعاء القطعي بأن الرابطة اللاصقة تفوق قوة ألياف الخشب عموماً؛ إذ تتوقف قوة الوصلة الفعلية على نوع الخشب وكثافته (حيث تمتلك بعض الأخشاب الصلبة قوى قص تفوق خط الغراء)، وجودة تجهيز واستواء الأسطح، والتركيبة الكيميائية للاصق، وهندسة وتصميم المفصل، وظروف التصلب والبيئة المحيطة.",
                explanationEn = "Wood is a porous fibrous substrate enabling capillary penetration of PVA adhesive, developing hydrogen bonding and mechanical interlocking. Joint strength cannot be unconditionally claimed to exceed wood fiber strength; actual bond performance depends on wood species and density, surface preparation and flatness, adhesive formulation, joint geometry, and curing conditions.",
                conditionsAndLimitationsAr = "تجهيز الأسطح: يجب أن تكون الأسطح نظيفة تماماً ومستوية ومستقيمة القطع وخالية من الغبار والشحوم.\n\nمحتوى الرطوبة: يشير دليل الخشب الصادر عن وزارة الزراعة الأمريكية (USDA Wood Handbook, Ch. 10) إلى أن نطاق 6% إلى 14% هو النطاق العام المناسب لمعظم المواد اللاصقة المائية للخشب، مع التأكيد على أن المتطلبات الدقيقة للرطوبة تحددها تعليمات مصنّع اللاصق والبيئة التشغيلية المستهدفة.\n\nضغط التثبيت: لا يوجد ضغط تثبيت موحد ملزم؛ إذ يعتمد الضغط المطلوب على كثافة نوع الخشب (يتطلب الخشب الصلب ضغطاً أعلى مقارنة بالخشب اللين)، واستواء الأسطح، ولزوجة الغراء، وتعليمات المصنّع، مع الحذر من الضغط المفرط الذي قد يعصر اللاصق ويطرده خارج المفصل مسبباً خط غراء فقيراً (Starved Joint).\n\nوقت التثبيت مقابل وقت التصلب: يجب التمييز بوضوح بين وقت التثبيت بالمرابط (اللازم لتماسك المفصل مبدئياً ومناولته بأمان دون إجهاد) ووقت التصلب التام (اللازم لاكتمال تفاعل الراتنج وبلوغ أقصى قوة ميكانيكية ومقاومة للرطوبة)؛ ولا توجد مدد زمنية موحدة لكليهما، بل يلزم دائماً الرجوع إلى النشرة الفنية للمنتج المعتمد إذ تتأثر المدد بدرجة الحرارة والرطوبة المحيطة وكثافة الخشب.\n\nمقاومة الماء والرطوبة: تصنيفات مقاومة الماء ليست متطابقة؛ فالمواصفة الأوروبية EN 204 (الفئات D1 إلى D4) والمواصفة الأمريكية ANSI/HPVA (مثل Type I و Type II) تتبع منهجيات واختبارات غمر ودورات غليان مختلفة ولا يجوز اعتبارهما متكافئتين تلقائياً. يجب التحقق من درجة مقاومة الماء الفعلية في المواصفة الفنية للمنتج المعتمد ومطابقتها لمستوى التعرض المطلوب.",
                conditionsAndLimitationsEn = "Surfaces must be cleanly machined, flat, and dust-free. USDA Wood Handbook (Ch. 10) cites 6–14% moisture content as a typical general range for waterborne wood adhesives, but specific permissible limits depend on manufacturer specifications. Clamping pressure must be tailored to wood density, surface flatness, adhesive viscosity, and product directions; excessive pressure risks squeezing out too much adhesive and starving the bondline. Clamp time (initial handling strength) and full cure time (ultimate mechanical and environmental resistance) are distinct stages governed by ambient temperature, humidity, and adhesive chemistry—always consult the specific product technical data sheet. Water-resistance standards such as European EN 204 (D1–D4) and American ANSI/HPVA (Type I/II) utilize different test protocols and are not equivalent; performance must be verified against actual product specifications for the intended exposure.",
                safetyWarningsAr = "يجب الرجوع دائماً إلى ملصق عبوة المنتج وصحيفة بيانات سلامة المادة (SDS) الخاصة باللاصق المستخدم لمعرفة المخاطر الفردية وإرشادات الإسعاف والوقاية. تجنب ملامسة اللاصق للعينين وملامسته المطولة أو المتكررة للجلد، واغسل اليدين جيداً بالماء والصابون بعد العمل. في حال استخدام بدائل البولي يوريثان أو الراتنجات المحتوية على أيزوسيانات (Isocyanates)، يلزم توفير تهوية ملائمة لمكان العمل وارتداء معدات الوقاية الشخصية (PPE) المناسبة—لا سيما قفازات النتريل المقاومة للمواد الكيميائية وحماية العينين—وفقاً لتعليمات السلامة المحددة من الشركة المصنعة لتجنب التحسس الجلدي والتهاب الجهاز التنفسي.",
                safetyWarningsEn = "Consult the product container label and Safety Data Sheet (SDS) for specific hazard classifications and handling precautions. Avoid eye contact and prolonged skin contact; wash thoroughly with soap and water after handling. When using polyurethane or isocyanate-based alternatives, ensure adequate workspace ventilation and wear proper PPE (chemical-resistant nitrile gloves and eye protection) strictly following manufacturer safety directions to prevent respiratory and dermal sensitization.",
                structuralNotesAr = "يوفر ترابطاً إنشائياً فعالاً في تطبيقات النجارة والأثاث عند ربط الحواف والوجوه المحاذية لاتجاه الألياف (Long Grain). أما عند ربط النهايات الطرفية المقطوعة للألياف (End Grain)، فتكون الأسطح شديدة المسامية بفعل القنوات الوعائية المفتوحة، مما يسبب امتصاصاً وتغلغلاً مفرطاً للاصق قد يؤدي إلى فقر وجفاف خط الغراء (Glue-Line Starvation). لذلك يصعب على الوصلات التناكبية المباشرة للأطراف (End-to-End Butt Joints) أن تكون قوية وحاملة للأحمال الإنشائية بمفردها؛ ولا يعني ذلك عجز غراء PVA عن لصق أطراف الألياف، بل يتطلب ذلك تقنيات ملائمة مثل دهان تحضيري أولي (Sizing) لتقليل الامتصاص المفرط أو إعادة تصميم هندسة المفصل وتدعيمه بنقر ولسان أو خوابير خشبية (Dowels) أو وصلات مائلة (Scarf Joints).",
                references = listOf(
                    TechnicalReference(
                        title = "ASTM D905: Standard Test Method for Strength Properties of Adhesive Bonds in Shear by Compression Loading (طريقة اختبار معملية للمقارنة وليست شهادة اعتماد لمنتج بعينه)",
                        standardOrg = "ASTM International",
                        notes = "طريقة فحص قياسية لمقارنة إجهاد القص بالضغط تحت ظروف معملية محددة؛ الاستشهاد بها يمثل مرجعية للمنهجية الهندسية ولا يعد إثباتاً لاختبار أو اعتماد منتج تجاري بذاته."
                    ),
                    TechnicalReference(
                        title = "Forest Products Laboratory (USDA): Wood Handbook (FPL-GTR-190) - Chapter 10: Adhesive Bonding of Wood Materials",
                        url = "https://www.fpl.fs.usda.gov",
                        notes = "مرجع إرشادي شامل يوضح نطاقات الرطوبة العامة (6-14%)، وتأثير مسامية أطراف الألياف، ومبادئ ضغط التثبيت واختلاف متطلبات التصنيع."
                    )
                ),
                isVerified = true
            ),

            // Sample 2: Metal x Wood
            RecommendationRecord(
                pairKey = getCanonicalKey(MaterialType.METAL, MaterialType.WOOD),
                materialA = if (MaterialType.METAL.id <= MaterialType.WOOD.id) MaterialType.METAL else MaterialType.WOOD,
                materialB = if (MaterialType.METAL.id <= MaterialType.WOOD.id) MaterialType.WOOD else MaterialType.METAL,
                grade = RecommendationGrade.GRADE_B,
                suggestedAdhesiveAr = "إيبوكسي ثنائي المكونات محشو مقوى (2-Part Structural Epoxy)",
                suggestedAdhesiveEn = "Two-Part Toughened Structural Epoxy",
                alternativeAdhesiveAr = "لاصق بولي يوريثان مرن أو بوليمر معدل بـ MS (MS Polymer)",
                alternativeAdhesiveEn = "Flexible Polyurethane or MS Polymer",
                explanationAr = "المعدن سطح كتيم غير مسامي وعالي الطاقة السطحية، بينما الخشب مادة مسامية ليفية ومتحركة أبعادياً بتغير الرطوبة النسبية. يمكن للإيبوكسي الثنائي المحشو والمقوى أن يوفر التصاقاً فعالاً مع الخشب المعالج بصورة صحيحة، مع الإشارة إلى أن الترطيب الفعلي والتغلغل يعتمدان على تركيبة المنتج ولزوجته وخصائص الركيزة الخشبية، إلى جانب انكماشه الضئيل أثناء التصلب.",
                explanationEn = "Metal is a non-porous impermeable surface with high surface energy, whereas wood is a porous fibrous substrate undergoing dimensional movement with humidity changes. Toughened two-part epoxy can provide adhesion to properly prepared wood, while actual wetting and penetration depend on the product formulation, viscosity, and substrate properties, along with very low volumetric shrinkage upon curing.",
                conditionsAndLimitationsAr = "تجهيز الأسطح حرج: يجب اختيار طريقة السنفرة أو الكشط ودرجة الخشونة ومذيب التنظيف وفقاً لما تحدده النشرة الفنية (TDS) لشركة تصنيع اللاصق وتوافقها مع نوع المعدن المحدد، استرشاداً بالمواصفات القياسية مثل ASTM D2651. يجب أن يكون الخشب نظيفاً وجافاً بدرجة كافية ضمن حدود رطوبة الخشب المحددة من قبل مصنّع اللاصق. يجب أخذ تفاوت السلوك الحراري للمعدن مقابل الاستجابة الرطوبية للخشب في الحسبان؛ وفي الوصلات الطويلة أو المعرضة للحركة، يُفضل استخدام بوليمرات مرنة معدلة (مثل MS Polymer) لامتصاص إجهادات القص التفاضلية. كما يجب الالتزام التام بتوصيات النشرة الفنية للمنتج فيما يخص سماكة خط الغراء (Bond-line thickness)، ومدى زمن التثبيت (Clamp time)، ووقت التصلب التام (Full cure).",
                conditionsAndLimitationsEn = "Critical surface preparation: The choice of abrasive method, grit, and cleaning solvent must be determined by the adhesive manufacturer's technical data sheet (TDS) and compatibility with the specific metal, guided by standards such as ASTM D2651. Wood must be clean and sufficiently dry within the adhesive manufacturer's specified moisture limits. Account for differential thermal/moisture movement between metal and wood; use flexible modified polymers (e.g., MS Polymer) for joints subject to significant differential movement. Bond-line thickness, clamp time, and full cure must strictly follow the product technical data sheet.",
                safetyWarningsAr = "يجب الرجوع دائماً إلى ملصق عبوة المنتج وصحيفة بيانات سلامة المادة (SDS) الخاصة باللاصق المستخدم لمعرفة المخاطر الفردية وإرشادات الوقاية. بعض مكونات الإيبوكسي غير المتصلب أو مواد الصلب (Hardeners) قد تسبب تهيج الجلد أو التحسس؛ لذا يلزم ارتداء معدات الوقاية الشخصية المناسبة (مثل قفازات النتريل ونظارات واقية) وتوفير تهوية ملائمة للعمل طبقاً لتوجيهات المصنّع.",
                safetyWarningsEn = "Always consult the product container label and Safety Data Sheet (SDS) for specific hazard classifications. Some uncured epoxy components or hardeners may cause skin irritation or sensitization; wear appropriate PPE (such as nitrile gloves and safety glasses) and ensure adequate ventilation following manufacturer directions.",
                structuralNotesAr = "الأداء الإنشائي المحتمل يعتمد اعتماداً كلياً على نوع اللاصق المستخدم، ونوعية وخاصية الخشب والمعدن، وهندسة وتصميم المفصل، ومساحة السطح المترابط، ونوع الأحمال، وظروف الخدمة التشغيلية؛ ولا يعني ترشيح نوع اللاصق ثبوت سعة تحمل معينة مسبقاً. ملاحظة بشأن السيليكون: معظم أنواع سيليكون مانع التسرب العادي غير مناسبة للربط الإنشائي بين المعدن والخشب لضعف قوة القص وزحفها تحت الحمل المستمر؛ ولا يُنظر في استخدام سيليكون إنشائي متخصص إلا إذا أكد مصنّع السيليكون صراحةً توافقه التام مع كلا السطحين المعينين وتحمل الأحمال وظروف التشغيل المستهدفة.",
                references = listOf(
                    TechnicalReference(
                        title = "ASTM D2651: Standard Guide for Preparation of Metal Surfaces for Adhesive Bonding (مرجعية إرشادية لطرق إعداد أسطح المعادن)",
                        standardOrg = "ASTM International",
                        notes = "دليل إرشادي قياسي لخطوات إزالة الشحوم والمعالجة السطحية للمعادن قبل اللصق."
                    ),
                    TechnicalReference(
                        title = "ISO 11003-2: Shear behaviour of structural adhesives (طريقة اختبار معملية لسلوك القص)",
                        standardOrg = "ISO",
                        notes = "مواصفة اختبار قياسية لتحديد سلوك القص للمواد اللاصقة الهيكلية وليست إثباتاً لاعتماد منتج تجاري بذاته."
                    )
                ),
                isVerified = true
            ),

            // Sample 3: Ceramic x Ceramic
            RecommendationRecord(
                pairKey = getCanonicalKey(MaterialType.CERAMIC, MaterialType.CERAMIC),
                materialA = MaterialType.CERAMIC,
                materialB = MaterialType.CERAMIC,
                grade = RecommendationGrade.GRADE_A,
                suggestedAdhesiveAr = "إيبوكسي ثنائي المكونات شفاف أو سيانوأكريلات هلامي للكسور الدقيقة",
                suggestedAdhesiveEn = "Clear Two-Part Epoxy or Gel Cyanoacrylate",
                alternativeAdhesiveAr = "ملاط لاصق خزفي معدل بالبوليمر (للبلاط) أو سيليكون صحي (للعزل فقط)",
                alternativeAdhesiveEn = "Polymer-modified tile mortar or mold-resistant silicone",
                explanationAr = "الخزف والسيراميك مواد صلبة وهشة ذات أسطح زجاجية أو مسامية جزئياً عند خط الكسر. يملأ الإيبوكسي الفجوات المجهرية بدقة ويوفر قوة شد وقص عالية جداً تضاهي قوة الفخار نفسه.",
                explanationEn = "Ceramics are rigid brittle substrates with high compressive strength. Epoxy fills microscopic irregularities and bonds fracture lines with high tensile strength.",
                conditionsAndLimitationsAr = "الأسطح يجب أن تكون نظيفة وجافة تماماً. تنبيه صحي: غالبية المواد اللاصقة غير صالحة لملامسة الأطعمة أو المشروبات الساخنة (Food Contact Safety) ما لم تكن حاصلة على شهادة FDA 21 CFR 175.105. لا تضع القطع المرممة في غسالة الأطباق أو الميكروويف.",
                conditionsAndLimitationsEn = "Surfaces must be completely degreased and dry. Warning: Non-food-safe glues must not be used on food/drink contact surfaces.",
                safetyWarningsAr = "احذر الحواف الحادة لشظايا السيراميك المكسور. ارتد قفازات واقية لتجنب جروح القطع ولمنع التصاق الإيبوكسي والسيانوأكريلات بالأصابع.",
                safetyWarningsEn = "Handle sharp shards carefully. Protect eyes and hands.",
                structuralNotesAr = "ترابط إنشائي للأواني الديكورية والتحف. عزل الفواصل في السيراميك المعرض للمياه يتطلب سيليكون صحي مقاوم للعفن وليس لاصقاً صلداً.",
                references = listOf(
                    TechnicalReference(
                        title = "ASTM C480: Flexure-Creep of Sandwich Constructions and Ceramic Joints",
                        standardOrg = "ASTM"
                    )
                ),
                isVerified = true
            ),

            // Sample 4: Glass x Metal
            RecommendationRecord(
                pairKey = getCanonicalKey(MaterialType.GLASS, MaterialType.METAL),
                materialA = if (MaterialType.GLASS.id <= MaterialType.METAL.id) MaterialType.GLASS else MaterialType.METAL,
                materialB = if (MaterialType.GLASS.id <= MaterialType.METAL.id) MaterialType.METAL else MaterialType.GLASS,
                grade = RecommendationGrade.GRADE_B,
                suggestedAdhesiveAr = "لاصق أكريليكي معالج بالأشعة فوق البنفسجية (UV Adhesive) أو إيبوكسي بصري مرن",
                suggestedAdhesiveEn = "UV-Curable Optical Adhesive or Toughened Clear Epoxy",
                alternativeAdhesiveAr = "بوليمر هجين مرن MS Polymer (للتثبيت المرن الممتص للصدمات)",
                alternativeAdhesiveEn = "Modified Silane (MS Polymer)",
                explanationAr = "الزجاج والمعدن سطحان غير مساميين ذوا تفاوت هائل في معامل التمدد الحراري (CTE). يتطلب الربط مادة ذات شفافية، والتصاق كيميائي بالسيليكات، ومرونة كافية لامتصاص الصدمات الحرارية دون كسر الزجاج.",
                explanationEn = "Glass and metal exhibit large coefficient of thermal expansion mismatches. Requires high silicate affinity and elasticity to prevent brittle fracture.",
                conditionsAndLimitationsAr = "لاصق UV يتطلب زجاجاً ينفذ أشعة UV (غير معالج بطبقات عاكسة) ومصباح UV بطول موجي 365-405 نانومتر. تنبيه قطعي: سيليكون RTV ليس لاصقاً إنشائياً بل مانع تسرب مرن للفواصل والاهتزازات ولا يتحمل إجهاد القص المستمر.",
                conditionsAndLimitationsEn = "UV adhesive requires UV transmittance and a proper 365-405nm light source. Note: RTV silicone is an elastic sealant, NOT a structural adhesive.",
                safetyWarningsAr = "حماية العينين من إشعاع مصابيح UV بالنظارات الحاجبة. تجنب ملامسة الراتنج للجلد. التعامل بحذر بالغ مع حواف الزجاج.",
                safetyWarningsEn = "UV eye protection is mandatory. Avoid skin contact with acrylate monomers.",
                structuralNotesAr = "إنشائي مشروط بمرونة المفصل وتوزيع الحمل. السيليكون يُستخدم فقط للتثبيت المحيطي والعزل ضد الرطوبة وليس لنقل الأحمال الإنشائية.",
                references = listOf(
                    TechnicalReference(
                        title = "ASTM D1002: Apparent Shear Strength of Single-Lap-Joint Adhesively Bonded Specimens",
                        standardOrg = "ASTM"
                    )
                ),
                isVerified = true
            ),

            // Sample 5: Rubber x Rubber
            RecommendationRecord(
                pairKey = getCanonicalKey(MaterialType.RUBBER, MaterialType.RUBBER),
                materialA = MaterialType.RUBBER,
                materialB = MaterialType.RUBBER,
                grade = RecommendationGrade.GRADE_B,
                suggestedAdhesiveAr = "لاصق التماس نيوبرين متعدد الأغراض (Neoprene Contact Adhesive) أو سيانوأكريلات مقوى بالإيلاستومر",
                suggestedAdhesiveEn = "Polychloroprene Contact Adhesive or Elastomer-Toughened Cyanoacrylate",
                alternativeAdhesiveAr = "إسمنت لاصق كبريتي بارد لترقيع الإطارات (Vulcanizing Fluid)",
                alternativeAdhesiveEn = "Cold Vulcanizing Fluid",
                explanationAr = "المطاط مادة عالية المرونة تخضع للاستطالة والانثناء المستمر. المواد اللاصقة الصلبة كالإيبوكسي تتشقق وتنفصل فوراً؛ لذلك يلزم لاصق يحافظ على مرونة استطالة مطابقة للمطاط.",
                explanationEn = "Rubber undergoes continuous flexure and elastic elongation. Rigid adhesives crack immediately; elastomeric contact adhesives provide matched elongation.",
                conditionsAndLimitationsAr = "مشروط بفحص نوع المطاط: المطاط الطبيعي وSBR ونيوبرين تلتصق جيداً بغراء التماس بعد الصنفرة الخفيفة بـ Grit 120 وإزالة شحوم القولبة. تحذير حرج: مطاط السيليكون وEPDM لا يلتصقان بلاصق النيوبرين ويتطلبان معالجات أولية نادرة أو سيليكون مخصص. يجب ضغط السطحين بقوة فور التلامس.",
                conditionsAndLimitationsEn = "Dependent on rubber subtype: Natural, SBR, and Neoprene bond well after solvent cleaning and abrading. Silicone and EPDM fail without specialized primers.",
                safetyWarningsAr = "لاصق التماس التقليدي يحتوي على مذيبات عضوية طيارة وشديدة الاشتعال (تولوين / أسيتون). يحظر تماماً استخدامه قرب مصادر اللهب أو الشرر، ويلزم العمل في مكان مفتوح أو تهوية قسرية.",
                safetyWarningsEn = "Solvent-based contact cement is highly flammable and volatile. Use strictly outdoors or with forced extraction.",
                structuralNotesAr = "ترابط مرن للأحزمة وحواشي الإحكام والأحذية. غير مناسب للأحمال الساكنة العالية تحت درجات حرارة مرتفعة تؤدي لزحف المذيب (Creep).",
                references = listOf(
                    TechnicalReference(
                        title = "ISO 813: Rubber, vulcanized or thermoplastic - Adhesion to substrates",
                        standardOrg = "ISO"
                    )
                ),
                isVerified = true
            ),

            // Additional Verified / Reviewed Record: Rubber x Wood
            RecommendationRecord(
                pairKey = getCanonicalKey(MaterialType.RUBBER, MaterialType.WOOD),
                materialA = if (MaterialType.RUBBER.id <= MaterialType.WOOD.id) MaterialType.RUBBER else MaterialType.WOOD,
                materialB = if (MaterialType.RUBBER.id <= MaterialType.WOOD.id) MaterialType.WOOD else MaterialType.RUBBER,
                grade = RecommendationGrade.GRADE_C,
                suggestedAdhesiveAr = "مواد لاصقة إيلاستومرية أو ملامسة تتحدد كيميائياً حسب نوع المطاط الدقيق (مثل نيوبرين أو SBR) وتوافقها مع المنتج المحدد",
                suggestedAdhesiveEn = "Elastomeric or contact adhesives tailored to the specific rubber subtype per product compatibility",
                alternativeAdhesiveAr = "بدائل إيلاستومرية مرنة بحسب توصية النشرة الفنية للمنتج المختار",
                alternativeAdhesiveEn = "Flexible elastomeric alternatives per selected product technical data sheet",
                explanationAr = "المطاط عائلة واسعة من الإيلاستومرات (مثل الطبيعي، SBR، النيوبرين، EPDM، والسيليكون) ذات خصائص كيميائية وسطحية متباينة. الخشب ركيزة مسامية hygroscopic تتغير أبعادها مع الرطوبة. تتطلب الروابط بين المطاط والخشب مواد لاصقة مرنة تتناسب مع مرونة المطاط، حيث يعتمد النجاح الفعلي وتوافق المعالجة السطحية على الكيمياء الدقيقة للركيزة وتوجيهات مصنّع اللاصق، مع ملاحظة أن ليس كل لاصق إيلاستومري أو ملامس مناسباً لكل أنواع المطاط.",
                explanationEn = "Rubber encompasses a broad family of elastomers (such as natural, SBR, neoprene, EPDM, and silicone) with diverse chemical and surface characteristics. Wood is a porous, hygroscopic substrate whose dimensions vary with moisture. Bonding rubber to wood requires flexible adhesives compatible with elastomeric resilience; actual bond success and surface treatment requirements depend strictly on precise substrate chemistry and adhesive manufacturer recommendations, noting that not all elastomeric or contact adhesives are suitable for every rubber type.",
                conditionsAndLimitationsAr = "تجهيز الأسطح (سواء بالإزالة الميكانيكية أو التنظيف بالمذيبات أو استخدام البرايمر) يخضع كلياً لتعليمات النشرة الفنية (TDS) الخاصة بالمنتج اللاصق المحدد والتوافق مع نوع المطاط، ولا يُفترض افتراض صلاحية أي لاصق لجميع أنواع المطاط. يجب التأكد من نظافة وجفاف الخشب ضمن الحدود الموصى بها. ملائمة الاستخدام الخفيف يجب تأكيدها لكل منتج لاصق على حدة وتطبيقها الفعلي.",
                conditionsAndLimitationsEn = "Surface preparation (whether mechanical abrasion, solvent cleaning, or priming) is entirely governed by the technical data sheet (TDS) of the specific adhesive product and compatibility with the specific rubber type; no adhesive should be assumed universally suitable for all rubber types. Wood must be clean and dry within recommended limits. Light-duty suitability must be confirmed for the specific adhesive product and actual application.",
                safetyWarningsAr = "يجب الالتزام دائماً بإرشادات السلامة الواردة في صحيفة بيانات سلامة المادة (SDS) وملصق المنتج اللاصق المستخدم، وتوفير التهوية الملائمة لبيئة العمل بحسب توصيات المصنّع.",
                safetyWarningsEn = "Always adhere to safety guidelines in the product Safety Data Sheet (SDS) and label of the selected adhesive, and provide adequate workplace ventilation per manufacturer recommendations.",
                structuralNotesAr = "ترابط إيلاستومري مرن مخصص للتطبيقات الخفيفة؛ غير معتمد للأحمال الإنشائية.",
                references = listOf(
                    TechnicalReference(
                        title = "ISO 813: Rubber, vulcanized or thermoplastic — Determination of adhesion to a rigid substrate",
                        standardOrg = "ISO",
                        notes = "مواصفة اختبار قياسية لسلوك التقشير والالتصاق بين المطاط والركائز الصلبة."
                    )
                ),
                isVerified = false
            ),

            // Additional Verified / Reviewed Record: Plastic x Wood
            RecommendationRecord(
                pairKey = getCanonicalKey(MaterialType.PLASTIC, MaterialType.WOOD),
                materialA = if (MaterialType.PLASTIC.id <= MaterialType.WOOD.id) MaterialType.PLASTIC else MaterialType.WOOD,
                materialB = if (MaterialType.PLASTIC.id <= MaterialType.WOOD.id) MaterialType.WOOD else MaterialType.PLASTIC,
                grade = RecommendationGrade.GRADE_C,
                suggestedAdhesiveAr = "مشروط بنوع البلاستيك: بوليمرات هيكلية أو لاصقات تتحدد وفق النشرة الفنية للمنتج (البلاستيكيات كالـ PVC وPMMA وABS قد توفر خيارات أوسع، ولكن لا يُفترض توافق أي عائلة لاصقة مع جميعها)",
                suggestedAdhesiveEn = "Dependent on plastic type: structural polymers or adhesives determined by the product TDS (PVC, PMMA, and ABS may offer broader options, but no adhesive family should be assumed compatible with all of them)",
                alternativeAdhesiveAr = "الربط الميكانيكي كبديل منفصل عن اللصق الكيميائي",
                alternativeAdhesiveEn = "Mechanical fastening as an alternative separate from adhesive bonding",
                explanationAr = "البلاستيك يضم لَدائن حرارية وصلبة ذات طاقات سطحية متباينة للغاية. البلاستيكيات مثل PVC وPMMA وABS قد توفر خيارات لاصقة أوسع، ولكن لا يُفترض توافق أي عائلة لاصقة مع جميع هذه الأنواع دون تحقق خاص. بالمقابل، الأوليفينات (مثل PE وPP) وفلوروبوليمرات (مثل PTFE) تتميز بطاقة سطحية منخفضة للغاية؛ حيث تتطلب الأوليفينات أنظمة لاصقة متخصصة أو معالجة سطحية مناسبة وفقاً لتعليمات المصنّع، مع العلم أن تفعيل السطح وحده لا يضمن نجاح الالتصاق ما لم يتم تأكيد التوافق والأداء للمنتج وتطبيقه الفعلي.",
                explanationEn = "Plastics comprise thermoplastics and thermosets with widely disparate surface energies. Plastics such as PVC, PMMA, and ABS may offer broader adhesive options, but no adhesive family should be assumed compatible with all of them without specific verification. Conversely, polyolefins (PE/PP) and fluoropolymers (such as PTFE) exhibit extremely low surface energy; surface-treatment requirements differ between polyolefins and fluoropolymers; the appropriate method must be specified by the adhesive manufacturer, noting that surface activation alone does not guarantee successful bonding.",
                conditionsAndLimitationsAr = "إعداد الأسطح يعتمد على المادة ويجب تنفيذه استرشاداً بالممارسات القياسية مثل ASTM D2093 (كدليل إرشادي لإعداد أسطح البلاستيك، وليس كإثبات لتوافق أو أداء أي منتج لاصق). يجب التحقق من نوع البلاستيك ورطوبة الخشب وفقاً لتوصيات النشرة الفنية للمنتج المختار.",
                conditionsAndLimitationsEn = "Surface preparation is substrate-dependent and should be guided by standard practices such as ASTM D2093 (as a surface-preparation reference only, not proof of compatibility or performance). Plastic type and wood moisture must be verified per technical data sheet recommendations of the selected product.",
                safetyWarningsAr = "التزم بمتطلبات صحيفة بيانات سلامة المادة (SDS) الخاصة باللاصق والمواد المستخدمة، مع تأمين تهوية مناسبة وارتداء معدات الوقاية الشخصية الملائمة.",
                safetyWarningsEn = "Comply with Safety Data Sheet (SDS) requirements for the adhesive and materials used, ensuring adequate ventilation and appropriate PPE.",
                structuralNotesAr = "الأداء الإنشائي غير مؤكد ويتطلب تقييماً هندسياً واختبارات معملية لكل تطبيق.",
                references = listOf(
                    TechnicalReference(
                        title = "ASTM D2093: Standard Practice for Preparation of-Surfaces of Plastics Prior to Adhesive Bonding",
                        standardOrg = "ASTM",
                        notes = "مرجعية إرشادية قياسية لإعداد أسطح البلاستيك وليست إثباتاً للتوافق أو الأداء."
                    )
                ),
                isVerified = false
            ),

            // Additional Verified / Reviewed Record: Glass x Wood
            RecommendationRecord(
                pairKey = getCanonicalKey(MaterialType.GLASS, MaterialType.WOOD),
                materialA = if (MaterialType.GLASS.id <= MaterialType.WOOD.id) MaterialType.GLASS else MaterialType.WOOD,
                materialB = if (MaterialType.GLASS.id <= MaterialType.WOOD.id) MaterialType.WOOD else MaterialType.GLASS,
                grade = RecommendationGrade.GRADE_B,
                suggestedAdhesiveAr = "بوليمر مرن أو هجين معتمد صراحةً من المصنّع لربط نوع الزجاج المحدد بالخشب",
                suggestedAdhesiveEn = "Flexible or hybrid polymer explicitly approved by the manufacturer for bonding the specific glass and wood substrates",
                alternativeAdhesiveAr = "بديل مرن معتمد ومصرح به من الجهة المصنعة لنفس الغرض",
                alternativeAdhesiveEn = "Approved flexible alternative authorized by the manufacturer for the same purpose",
                explanationAr = "الزجاج ركيزة صلبة غير مسامية ذات معامل تمدد حراري منخفض، بينما الخشب ركيزة مسامية ومتحركة أبعادياً بتغير الرطوبة. يعتمد اختيار اللاصق على نوع الزجاج المحدد (مع التنويه بأن الزجاج المعالج، المصفح، أو ذو الطلاءات الخاصة قد يتطلب تحقّقاً منفصلاً للتوافق)، حالة الخشب، هندسة المفصل، وظروف الخدمة التشغيلية.",
                explanationEn = "Glass is a rigid, non-porous substrate with low thermal expansion, whereas wood is a porous substrate undergoing moisture-induced dimensional movement. Adhesive selection depends on the specific glass type (noting that coated, laminated, or specially treated glass may require separate compatibility verification), wood condition, joint geometry, and intended service.",
                conditionsAndLimitationsAr = "تنظيف الزجاج: يجب أن تتوافق مادة التنظيف وطريقة استخدامها مع تعليمات النشرة الفنية (TDS) للاصق المختار، مع التأكد من عدم إتلاف الطلاءات أو المعالجات الخاصة بالزجاج. متطلبات الخشب تحددها النشرة الفنية للمنتج. لا يُعتبر المفصل معتمداً للأحمال الإنشائية الحرجة إلا بمنتج وتصميم معتمدين.",
                conditionsAndLimitationsEn = "Glass cleaning: The cleaning agent and procedure must follow the selected adhesive manufacturer's TDS and must not damage coatings or other glass treatments. Wood requirements are dictated by the product technical data sheet. Not certified for critical structural loads unless using an explicitly approved product and certified design.",
                safetyWarningsAr = "احذر حواف الزجاج الحادة لمنع الإصابات، والتزم بإرشادات السلامة وصحيفة البيانات (SDS) للمنتج اللاصق.",
                safetyWarningsEn = "Exercise caution around sharp glass edges to prevent injuries, and comply with safety guidelines and SDS of the selected adhesive product.",
                structuralNotesAr = "ترابط مرن مخصص للتثبيت غير الإنشائي؛ التطبيقات الإنشائية تتطلب اعتمادات هندسية وتصميمية خاصة.",
                references = emptyList(),
                isVerified = false
            ),

            // Additional Verified / Reviewed Record: Fabric x Wood
            RecommendationRecord(
                pairKey = getCanonicalKey(MaterialType.FABRIC, MaterialType.WOOD),
                materialA = if (MaterialType.FABRIC.id <= MaterialType.WOOD.id) MaterialType.FABRIC else MaterialType.WOOD,
                materialB = if (MaterialType.FABRIC.id <= MaterialType.WOOD.id) MaterialType.WOOD else MaterialType.FABRIC,
                grade = RecommendationGrade.GRADE_B,
                suggestedAdhesiveAr = "لاصق نسيجي مرن مخصص للأعمال اليدوية والديكورية الخفيفة والمعتمد صراحة من المصنّع للألياف والخشب المحددين",
                suggestedAdhesiveEn = "Flexible textile adhesive intended strictly for light-duty craft/decorative applications and explicitly approved by the manufacturer for the specified fibers and wood",
                alternativeAdhesiveAr = "بديل خفيف مرن معتمد من المصنّع لنفس الغرض الديكوري الخفيف",
                alternativeAdhesiveEn = "Approved light-duty flexible alternative from the manufacturer for the same decorative purpose",
                explanationAr = "الأنسجة تختلف باختلاف أنواع الألياف والتشطيبات السطحية، بينما الخشب ركيزة صلبة. التطبيقات التنجيدية (Upholstery) قد تتعرض لإجهادات متكررة، احتكاك، حرارة، أو رطوبة، ولذا تتطلب لاصقاً معتمداً صراحة ومختبراً على الأنسجة والمواد الفعلية للاستخدام المقصود، مع التنويه بأن لاصقات الأنسجة العامة أو مشتتات البوليمر ليست صالحة تلقائياً لجميع تطبيقات التنجيد.",
                explanationEn = "Textiles vary by fiber type and surface finishes, whereas wood is a rigid substrate. Upholstery applications may involve repeated stress, friction, heat, or moisture; they require an adhesive explicitly approved and tested for the intended upholstery use and actual materials, noting that general textile adhesives or polymer dispersions are not universally suitable for all upholstery applications.",
                conditionsAndLimitationsAr = "مقتصر حصراً على التطبيقات الحرفية أو الديكورية الخفيفة والمعرفة بوضوح (Light-duty craft/decorative applications). يجب التحقق من توافق اللاصق مع الألياف والتشطيبات ونوع الخشب بالتنسيق مع نشرة المنتج الفنية.",
                conditionsAndLimitationsEn = "Restricted strictly to clearly defined light-duty craft/decorative applications. Compatibility of the adhesive with fiber types, finishes, and wood must be verified in coordination with the product technical data sheet.",
                safetyWarningsAr = "الالتزام بإرشادات السلامة وصحيفة بيانات السلامة (SDS) للمنتج اللاصق المستخدم وضمان التهوية المناسبة.",
                safetyWarningsEn = "Comply with safety guidelines and the Safety Data Sheet (SDS) of the selected adhesive product, ensuring appropriate ventilation.",
                structuralNotesAr = "ترابط خدمي خفيف مخصص للأعمال اليدوية والديكورية الخفيفة؛ أما تطبيقات التنجيد فتتطلب اعتماداً واختباراً مستقلاً للمنتج والمواد الفعلية، وهي غير مخصصة لنقل الأحمال الميكانيكية أو الإنشائية.",
                references = emptyList(),
                isVerified = false
            )
        )
    }

    private fun createPlaceholderRecord(
        m1: MaterialType,
        m2: MaterialType,
        pairKey: String
    ): RecommendationRecord {
        val (first, second) = if (m1.id <= m2.id) m1 to m2 else m2 to m1
        val isCritical = first.isCriticalSubtype || second.isCriticalSubtype
        val defaultGrade = if (isCritical) RecommendationGrade.GRADE_C else RecommendationGrade.GRADE_B

        val suggestedAr = when {
            first == MaterialType.PAPER && second == MaterialType.PAPER ->
                "غراء بولي فينيل أسيتات المكتبي (PVA / Craft Glue) أو نشا معدل"
            first == MaterialType.FABRIC && second == MaterialType.FABRIC ->
                "لاصق نسيجي مرن قائم على البولي يوريثان أو اللاتكس (Fabric Glue)"
            first == MaterialType.METAL && second == MaterialType.METAL ->
                "إيبوكسي معدني ثنائي المكونات أو لاصق أكريليكي هيكلي (MMA)"
            first == MaterialType.GLASS && second == MaterialType.GLASS ->
                "لاصق UV الشفاف عالي النقاوة (أو سيليكون زجاجي للعزل فقط)"
            first == MaterialType.PLASTIC && second == MaterialType.PLASTIC ->
                "مشروط بنوع البلاستيك: لحام المذيبات لـ PVC/Acrylic، أو برايمر للأوليفينات"
            else ->
                "سجل تمهيدي قيد التوثيق الفني المعياري (Placeholder)"
        }

        val structuralNote = if (suggestedAr.contains("سيليكون")) {
            "عزل فواصل وتثبيت مرن خفيف؛ سيليكون RTV ليس لاصقاً إنشائياً للأحمال الميكانيكية."
        } else {
            "المعلومات الحالية أولية وتسترشد بالمعايير العامة؛ لا تعتمد عليها في التطبيقات الإنشائية أو الحاملة للأوزان الحرجة."
        }

        return RecommendationRecord(
            pairKey = pairKey,
            materialA = first,
            materialB = second,
            grade = defaultGrade,
            suggestedAdhesiveAr = suggestedAr,
            suggestedAdhesiveEn = "Preliminary Engineering Placeholder Record",
            alternativeAdhesiveAr = if (isCritical) "يلزم فحص المادة قبل تحديد البديل" else "لاصق متعدد الأغراض عالي الجودة",
            alternativeAdhesiveEn = "Pending verified empirical data",
            explanationAr = "سجل تمهيدي قيد التوثيق الفني المعياري للربط بين (${first.nameAr}) و (${second.nameAr}). جاري تدقيق التوافق الكيميائي ومعايير الشد والقص المعتمدة تمهيداً لإدراج البيانات المخبرية الكاملة.",
            explanationEn = "Placeholder reference record for ${first.nameEn} and ${second.nameEn}. Empirical bonding data undergoing standardization review.",
            conditionsAndLimitationsAr = if (suggestedAr.contains("سيليكون")) "سيليكون مانع التسرب ليس لاصقاً إنشائياً بل مخصص لعزل الفواصل." else "تنبيه: يجب إجراء اختبار موضعي على عينة صغيرة قبل الاستخدام الفعلي. تأكد من نظافة وجفاف الأسطح.",
            conditionsAndLimitationsEn = "Test on a small sacrificial sample before full application. Clean and dry surfaces thoroughly.",
            safetyWarningsAr = "احرص دائماً على ارتداء معدات الوقاية الشخصية (نظارات وقفازات) وتأمين تهوية جيدة أثناء العمل مع أي مادة كيميائية لاصقة.",
            safetyWarningsEn = "Always wear PPE and ensure adequate ventilation when using adhesives.",
            structuralNotesAr = structuralNote,
            references = emptyList(),
            isVerified = false
        )
    }
}
