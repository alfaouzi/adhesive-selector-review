package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.EvaluatedRecommendation
import com.example.domain.model.RecommendationGrade
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningBg
import com.example.ui.theme.CautionBorder
import com.example.ui.theme.EngineeringBlue
import com.example.ui.theme.GradeAGreen
import com.example.ui.theme.GradeAGreenLight
import com.example.ui.theme.GradeBYellow
import com.example.ui.theme.GradeBYellowLight
import com.example.ui.theme.GradeCRed
import com.example.ui.theme.GradeCRedLight
import com.example.ui.theme.WorkshopSlate100
import com.example.ui.theme.WorkshopSlate700
import com.example.ui.theme.WorkshopSlate800
import com.example.ui.theme.WorkshopSlate900

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendationDetailSheet(
    evaluated: EvaluatedRecommendation,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenGuide: (String) -> Unit = {},
    onDismiss: () -> Unit,
    sheetState: SheetState
) {
    val record = evaluated.baseRecord
    val grade = evaluated.effectiveGrade

    val gradeColor = when (grade) {
        RecommendationGrade.GRADE_A -> GradeAGreen
        RecommendationGrade.GRADE_B -> GradeBYellow
        RecommendationGrade.GRADE_C -> GradeCRed
    }

    val gradeBgColor = when (grade) {
        RecommendationGrade.GRADE_A -> GradeAGreenLight
        RecommendationGrade.GRADE_B -> GradeBYellowLight
        RecommendationGrade.GRADE_C -> GradeCRedLight
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("recommendation_detail_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 36.dp)
        ) {
            // Header Row: Pair Title & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${record.materialA.nameAr} + ${record.materialB.nameAr}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${record.materialA.nameEn} + ${record.materialB.nameEn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row {
                    if (!record.isPlaceholder) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("detail_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (isFavorite) "إزالة من المحفوظات" else "إضافة للمحفوظات",
                                tint = if (isFavorite) EngineeringBlue else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "إغلاق"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Evidence and review status
            val statusText = when {
                record.isPlaceholder -> "لا توجد توصية موثوقة حالياً — هذا الزوج قيد المراجعة"
                record.references.isNotEmpty() -> "توجد مراجع فنية مرفقة؛ لا يعني ذلك اختباراً مخبرياً"
                else -> "بيانات أولية؛ يلزم التحقق من المنتج وظروف الاستخدام"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(GradeBYellowLight)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = GradeBYellow,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!record.isPlaceholder) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = gradeBgColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(gradeColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = grade.code,
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = grade.titleAr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = gradeColor
                            )
                            Text(
                                text = grade.descriptionAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Text(
                    text = RecommendationGrade.DISCLAIMER_AR,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                DetailSection(
                    title = "قبل اختيار اللاصق",
                    icon = Icons.Default.Info,
                    content = "حدّد نوع المادتين بدقة، والغرض من الوصلة، وهل ستتعرض للماء أو الحرارة أو الحركة أو حمل مستمر. لا تعتمد على اسم عام مثل «متعدد الأغراض». تحقق من النشرة الفنية (TDS) وصحيفة بيانات السلامة (SDS)، واطلب تأكيد الشركة المصنعة لتوافق المنتج مع السطحين."
                )
            }

            // Critical Subtype Uncertainty Warning Banner
            if (evaluated.hasUncertaintyWarning || evaluated.subtypeNoticesAr.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CautionBorder, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = AmberWarningBg),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = AmberWarning,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "تدقيق كيميائي إلزامي (اللدائن / المطاط)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AmberWarning
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        evaluated.subtypeNoticesAr.forEach { notice ->
                            Text(
                                text = notice,
                                style = MaterialTheme.typography.bodySmall,
                                color = WorkshopSlate900,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!record.isPlaceholder) {
                Text(
                    text = "المادة اللاصقة المقترحة",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = evaluated.effectiveSuggestedAdhesiveAr,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = EngineeringBlue
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = record.suggestedAdhesiveEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        evaluated.effectiveSuggestedFamilyId?.let { familyId ->
                            Spacer(modifier = Modifier.height(8.dp))
                            androidx.compose.material3.TextButton(
                                onClick = { onOpenGuide(familyId) },
                                modifier = Modifier.testTag("open_suggested_adhesive_guide")
                            ) { Text("معلومات هذا اللاصق في الدليل") }
                        }
                    }
                }

                if (!evaluated.effectiveAlternativeAdhesiveAr.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "بديل يحتاج إلى تحقق من توافق المنتج",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = evaluated.effectiveAlternativeAdhesiveAr,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            record.alternativeAdhesiveEn?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            evaluated.effectiveAlternativeFamilyId?.let { familyId ->
                                androidx.compose.material3.TextButton(
                                    onClick = { onOpenGuide(familyId) },
                                    modifier = Modifier.testTag("open_alternative_adhesive_guide")
                                ) { Text("معلومات البديل في الدليل") }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Explanation & Bonding Chemistry
            DetailSection(
                title = "شرح كيمياء الترابط وطبيعة المسامية",
                icon = Icons.Default.Science,
                content = record.explanationAr
            )

            // Structural Notes & Sealing Distinction (Silicone restriction)
            DetailSection(
                title = "طبيعة الترابط (إنشائي / تثبيت خفيف / عزل فواصل)",
                icon = Icons.Default.Security,
                content = record.structuralNotesAr,
                highlightBorder = record.structuralNotesAr.contains("سيليكون")
            )

            // Conditions, Preparation & Limitations
            DetailSection(
                title = "شروط التطبيق، التجهيز والقيود",
                icon = Icons.Default.Info,
                content = record.conditionsAndLimitationsAr
            )

            // Warn whenever cyanoacrylate appears in the primary or alternative recommendation.
            val adhesiveNames = listOf(
                record.suggestedAdhesiveAr,
                record.suggestedAdhesiveEn,
                record.alternativeAdhesiveAr.orEmpty(),
                record.alternativeAdhesiveEn.orEmpty(),
                evaluated.effectiveSuggestedAdhesiveAr,
                evaluated.effectiveAlternativeAdhesiveAr.orEmpty()
            ).joinToString(" ").lowercase()
            val mentionsCyanoacrylate = adhesiveNames.contains("سيانوأكريلات") ||
                adhesiveNames.contains("cyanoacrylate") ||
                adhesiveNames.contains("super glue") ||
                adhesiveNames.contains("السوبر جلو")

            if (mentionsCyanoacrylate) {
                DetailSection(
                    title = "تحذير خاص بالصمغ السريع (السيانوأكريلات)",
                    icon = Icons.Default.Warning,
                    content = "لا تُشبع القطن أو الصوف أو الأقمشة السليلوزية بالسيانوأكريلات؛ فقد ينتج عن التفاعل ارتفاع شديد في الحرارة وحروق. أبعده عن الملابس والجلد، واتبع ملصق المنتج وصحيفة بيانات السلامة (SDS).",
                    isWarning = true
                )
            }

            // Safety Warnings
            DetailSection(
                title = "تحذيرات السلامة والوقاية (PPE)",
                icon = Icons.Default.Warning,
                content = record.safetyWarningsAr,
                isWarning = true
            )

            // Technical References & Sources
            if (record.references.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "المراجع والمصادر التقنية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                record.references.forEach { ref ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = null,
                            tint = EngineeringBlue,
                            modifier = Modifier
                                .size(18.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = ref.title,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            ref.standardOrg?.let {
                                Text(
                                    text = "المعيار: $it",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ref.url?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EngineeringBlue
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("detail_close_button")
            ) {
                Text("إغلاق والعودة للاختيار")
            }
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: String,
    isWarning: Boolean = false,
    highlightBorder: Boolean = false
) {
    Spacer(modifier = Modifier.height(14.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isWarning) AmberWarning else EngineeringBlue,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (highlightBorder) Modifier.border(1.dp, CautionBorder, RoundedCornerShape(12.dp))
                else Modifier
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isWarning) AmberWarningBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isWarning) WorkshopSlate900 else MaterialTheme.colorScheme.onSurface,
            lineHeight = 22.sp,
            modifier = Modifier.padding(14.dp)
        )
    }
}
