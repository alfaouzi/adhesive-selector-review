package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningBg
import com.example.ui.theme.CautionBorder
import com.example.ui.theme.EngineeringBlue

data class AdhesiveFamilyInfo(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val bondingType: String, // إنشائي / شبه إنشائي / عزل ومرن
    val cureMechanism: String,
    val bestFor: String,
    val criticalPitfalls: String,
    val isSiliconeNotice: Boolean = false
)

val ADHESIVE_FAMILIES = listOf(
    AdhesiveFamilyInfo(
        id = "EPOXY",
        nameAr = "إيبوكسي ثنائي المكونات (2-Part Epoxy)",
        nameEn = "Epoxy Resin & Hardener",
        bondingType = "إنشائي صلد عالي التحمل",
        cureMechanism = "تفاعل كيميائي بلمري بين الراتنج والمصلب (Polymerization) دون الحاجة لهواء.",
        bestFor = "ملء الفجوات، ربط المعادن، السيراميك، الزجاج، الخشب الصلب حيث يتطلب قوة قص وإجهاد عالية.",
        criticalPitfalls = "هش تحت إجهاد التقشير الحاد (Peel Stress). يتطلب نسب خلط دقيقة 1:1 أو حسب تعليمات العبوة. يسبب حساسية جلدية حادة عند عدم استخدام القفازات."
    ),
    AdhesiveFamilyInfo(
        id = "POLYURETHANE",
        nameAr = "غراء بولي يوريثان (Polyurethane - PU)",
        nameEn = "Moisture-Curing Polyurethane",
        bondingType = "إنشائي وشبه إنشائي مقاوم للرطوبة",
        cureMechanism = "يتفاعل ويتصلب بالتفاعل مع رطوبة الجو والأسطح المسامية، ويتمدد رغوياً بشكل طفيف.",
        bestFor = "الأخشاب الخارجية، ربط المواد المسامية بالمعادن، مقاومة ممتازة للماء والعوامل الجوية.",
        criticalPitfalls = "تصلبه الرغوي ليس له قوة إنشائية في ملء الفراغات الواسعة (يحتاج ضغط مرابط قوي). يصبغ الجلد لأيام (يحتوي على أيزوسيانات)."
    ),
    AdhesiveFamilyInfo(
        id = "CYANOACRYLATE",
        nameAr = "سيانوأكريلات (Super Glue / الصمغ السريع)",
        nameEn = "Cyanoacrylate",
        bondingType = "تثبيت سريع غير إنشائي للأحمال الديناميكية",
        cureMechanism = "بلمرة فائقة السرعة تتفعل بجزيئات الرطوبة المجهرية الممتصة على الأسطح.",
        bestFor = "القطع الصغيرة المحكمة الإغلاق، المطاط، الخزف، الإصلاحات السريعة خفيفة الحمل.",
        criticalPitfalls = "ضعيف جداً في مقاومة إجهاد الصدمات والتقشير والحرارة والماء المستمر. غير قادر على ملء الفراغات إلا في الصيغ الهلامية (Gel)."
    ),
    AdhesiveFamilyInfo(
        id = "PVA",
        nameAr = "بولي فينيل أسيتات (PVA / غراء الخشب الأبيض والأصفر)",
        nameEn = "Polyvinyl Acetate",
        bondingType = "إنشائي للأخشاب المسامية فقط",
        cureMechanism = "تبخر الماء وامتصاص الألياف للرطوبة لتشابك ميكانيكي وروابط هيدروجينية.",
        bestFor = "الخشب، الورق، الكرتون، القماش المسامي.",
        criticalPitfalls = "عديم الفعالية تماماً على الأسطح غير المسامية (المعادن، الزجاج، اللدائن). يتطلب ضغط مرابط مستمر حتى الجفاف."
    ),
    AdhesiveFamilyInfo(
        id = "CONTACT_CEMENT",
        nameAr = "لاصق التماس النيوبرين (Contact Cement)",
        nameEn = "Polychloroprene Contact Adhesive",
        bondingType = "ربط مساحي مرن سريع التماسك",
        cureMechanism = "تبخر المذيب العضوي قبل التلامس، يليه التصاق فوري عند ضغط الطبقتين الجافتين ظاهرياً.",
        bestFor = "صفائح الفورميكا، الجلود، المطاط الطبيعي، الأحذية، المساحات الكبيرة دون مرابط.",
        criticalPitfalls = "لا يسمح بإعادة الضبط (One-chance bond). مذيباته شديدة الاشتعال وتتطلب تهوية ممتازة."
    ),
    AdhesiveFamilyInfo(
        id = "MMA",
        nameAr = "ميثيل ميثاكريلات الإنشائي (MMA)",
        nameEn = "Structural Acrylic / Methyl Methacrylate",
        bondingType = "إنشائي عالي الأداء للمركبات والمعادن",
        cureMechanism = "بلمرة جذرية سريعة تتحمل عدم التناسب الدقيق في نسب الخلط وتتحمل الأسطح الزيتية طفيفاً.",
        bestFor = "اللدائن الصعبة (ABS، الأكريليك)، الألياف المركبة (Carbon Fiber)، المعادن.",
        criticalPitfalls = "رائحة نفاذة جداً، سرعة تصلب تتطلب مهارة، تكلفة أعلى من المواد اللاصقة المعتادة."
    ),
    AdhesiveFamilyInfo(
        id = "SILICONE_RTV",
        nameAr = "سيليكون مانع التسرب (RTV Silicone)",
        nameEn = "Room-Temperature Vulcanizing Silicone",
        bondingType = "عزل ومانع تسرب مرن - ليس لاصقاً إنشائياً",
        cureMechanism = "تصلب رطوبي يطلق حمض الخليك (حمضي) أو كحول (محايد)، مرن للغاية.",
        bestFor = "عزل فواصل المياه، امتصاص الاهتزازات، حواشي المحركات، إحكام زجاج النوافذ وحوض الأسماك.",
        criticalPitfalls = "تحذير قطعي: سيليكون RTV ليس مادة لاصقة إنشائية. قوة القص فيه منخفضة جداً ويزحف تحت الحمل. لا تلتصق به الدهانات ولا يلتصق به أي غراء آخر.",
        isSiliconeNotice = true
    )
)

@Composable
fun AdhesiveGuideScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("adhesive_guide_screen")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "دليل عائلات المواد اللاصقة",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "فهم الكيمياء وآليات التصلب وحدود كل مادة لاصقة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(ADHESIVE_FAMILIES) { family ->
                AdhesiveFamilyCard(family)
            }
        }
    }
}

@Composable
private fun AdhesiveFamilyCard(family: AdhesiveFamilyInfo) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .then(
                if (family.isSiliconeNotice) Modifier.border(1.dp, CautionBorder, RoundedCornerShape(12.dp))
                else Modifier
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (family.isSiliconeNotice) AmberWarningBg else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = family.nameAr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (family.isSiliconeNotice) AmberWarning else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = family.nameEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                    contentDescription = if (expanded) "طي" else "توسيع",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (family.isSiliconeNotice) AmberWarning.copy(alpha = 0.15f)
                        else EngineeringBlue.copy(alpha = 0.12f)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "التصنيف: ${family.bondingType}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (family.isSiliconeNotice) AmberWarning else EngineeringBlue,
                    fontWeight = FontWeight.Bold
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    // Cure mechanism
                    Text(
                        text = "آلية التصلب والكيمياء:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = family.cureMechanism,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                    )

                    // Best for
                    Text(
                        text = "أفضل الاستخدامات:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = family.bestFor,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                    )

                    // Critical Pitfalls
                    Text(
                        text = "المحاذير والأخطاء الشائعة:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = AmberWarning
                    )
                    Text(
                        text = family.criticalPitfalls,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}
