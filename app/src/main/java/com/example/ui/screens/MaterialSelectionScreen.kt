package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.EvaluatedRecommendation
import com.example.domain.model.MaterialType
import com.example.domain.model.PlasticSubtype
import com.example.domain.model.RecommendationGrade
import com.example.domain.model.RubberSubtype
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
import com.example.ui.theme.WorkshopSlate800
import com.example.ui.theme.WorkshopSlate900

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialSelectionScreen(
    materialA: MaterialType,
    materialB: MaterialType,
    plasticSubtype: PlasticSubtype,
    rubberSubtype: RubberSubtype,
    currentRecommendation: EvaluatedRecommendation?,
    isFavorite: Boolean,
    onSelectMaterialA: (MaterialType) -> Unit,
    onSelectMaterialB: (MaterialType) -> Unit,
    onSwapMaterials: () -> Unit,
    onSelectPlasticSubtype: (PlasticSubtype) -> Unit,
    onSelectRubberSubtype: (RubberSubtype) -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenGuide: (String) -> Unit = {}
) {
    var pickerTarget by remember { mutableStateOf<Int?>(null) } // 1 for Material A, 2 for Material B
    var showPlasticSubtypeSheet by remember { mutableStateOf(false) }
    var showRubberSubtypeSheet by remember { mutableStateOf(false) }
    var showDetailSheet by remember { mutableStateOf(false) }

    val detailSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var swapRotationAngle by remember { mutableStateOf(0f) }
    val animatedRotation by animateFloatAsState(targetValue = swapRotationAngle, label = "swap_rotation")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("material_selection_screen")
    ) {
        // App Header Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Category,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "محرك التوافق والمطابقة",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "حدد المادتين المطلوب ربطهما لفحص الخيارات الموصى بها فنياً",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dual Material Selector Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Material A Card
                MaterialPickerRow(
                    label = "المادة الأولى",
                    selectedMaterial = materialA,
                    onClick = { pickerTarget = 1 },
                    tag = "material_a_button"
                )

                // Swap Button Row with Animation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            swapRotationAngle += 180f
                            onSwapMaterials()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("swap_materials_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "تبديل المادتين",
                            modifier = Modifier
                                .rotate(animatedRotation)
                                .size(24.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تبديل (مصفوفة متناظرة A × B = B × A)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Material B Card
                MaterialPickerRow(
                    label = "المادة الثانية",
                    selectedMaterial = materialB,
                    onClick = { pickerTarget = 2 },
                    tag = "material_b_button"
                )
            }
        }

        // Subtype Selection Section (Plastic & Rubber)
        val hasPlastic = materialA == MaterialType.PLASTIC || materialB == MaterialType.PLASTIC
        val hasRubber = materialA == MaterialType.RUBBER || materialB == MaterialType.RUBBER

        if (hasPlastic || hasRubber) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "التحديد الدقيق للمادة (إلزامي للنتائج الدقيقة)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            if (hasPlastic) {
                SubtypeSelectorCard(
                    title = "نوع البلاستيك",
                    currentSubtypeName = plasticSubtype.nameAr,
                    isUnknown = plasticSubtype == PlasticSubtype.UNKNOWN,
                    onClick = { showPlasticSubtypeSheet = true },
                    tag = "plastic_subtype_selector"
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (hasRubber) {
                SubtypeSelectorCard(
                    title = "نوع المطاط",
                    currentSubtypeName = rubberSubtype.nameAr,
                    isUnknown = rubberSubtype == RubberSubtype.UNKNOWN,
                    onClick = { showRubberSubtypeSheet = true },
                    tag = "rubber_subtype_selector"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Recommendation Result Box
        currentRecommendation?.let { evaluated ->
            RecommendationSummaryCard(
                evaluated = evaluated,
                isFavorite = isFavorite,
                onToggleFavorite = onToggleFavorite,
                onViewDetails = { showDetailSheet = true }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Material Selection Modal Sheet
    if (pickerTarget != null) {
        val target = pickerTarget!!
        MaterialPickerSheet(
            title = if (target == 1) "اختر المادة الأولى" else "اختر المادة الثانية",
            onDismiss = { pickerTarget = null },
            onSelect = { selected ->
                if (target == 1) onSelectMaterialA(selected) else onSelectMaterialB(selected)
                pickerTarget = null
            }
        )
    }

    // Plastic Subtype Sheet
    if (showPlasticSubtypeSheet) {
        PlasticSubtypeSheet(
            current = plasticSubtype,
            onDismiss = { showPlasticSubtypeSheet = false },
            onSelect = { selected ->
                onSelectPlasticSubtype(selected)
                showPlasticSubtypeSheet = false
            }
        )
    }

    // Rubber Subtype Sheet
    if (showRubberSubtypeSheet) {
        RubberSubtypeSheet(
            current = rubberSubtype,
            onDismiss = { showRubberSubtypeSheet = false },
            onSelect = { selected ->
                onSelectRubberSubtype(selected)
                showRubberSubtypeSheet = false
            }
        )
    }

    // Detailed Recommendation Full Sheet
    if (showDetailSheet && currentRecommendation != null) {
        RecommendationDetailSheet(
            evaluated = currentRecommendation,
            isFavorite = isFavorite,
            onToggleFavorite = onToggleFavorite,
            onOpenGuide = onOpenGuide,
            onDismiss = { showDetailSheet = false },
            sheetState = detailSheetState
        )
    }
}

@Composable
private fun MaterialPickerRow(
    label: String,
    selectedMaterial: MaterialType,
    onClick: () -> Unit,
    tag: String
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = selectedMaterial.nameAr,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = selectedMaterial.nameEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            FilledTonalButton(
                onClick = onClick,
                modifier = Modifier.testTag("${tag}_change")
            ) {
                Text("تغيير")
            }
        }
    }
}

@Composable
private fun SubtypeSelectorCard(
    title: String,
    currentSubtypeName: String,
    isUnknown: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnknown) AmberWarningBg else MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isUnknown) androidx.compose.foundation.BorderStroke(1.dp, CautionBorder) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isUnknown) Icons.Default.Warning else Icons.Default.Tune,
                    contentDescription = null,
                    tint = if (isUnknown) AmberWarning else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = currentSubtypeName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isUnknown) AmberWarning else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            OutlinedButton(onClick = onClick) {
                Text(if (isUnknown) "تحديد النوع" else "تعديل")
            }
        }
    }
}

@Composable
private fun RecommendationSummaryCard(
    evaluated: EvaluatedRecommendation,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onViewDetails: () -> Unit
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

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recommendation_summary_card"),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header with Grade Badge & Favorite
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (record.isPlaceholder) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "لا توجد توصية موثوقة حالياً",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AmberWarning
                        )
                        Text(
                            text = "هذا الزوج قيد المراجعة",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(gradeColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = grade.code,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = grade.titleAr,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = gradeColor
                            )
                            Text(
                                text = if (record.references.isNotEmpty()) "مراجع فنية مرفقة — ليست شهادة اختبار" else "معلومات أولية غير معتمدة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("summary_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "حفظ في المفضلة",
                            tint = if (isFavorite) EngineeringBlue else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Uncertainty Warning Box
            if (evaluated.hasUncertaintyWarning) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(AmberWarningBg)
                        .border(1.dp, CautionBorder, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "تحذير عدم التيقن: لم يتم تحديد نوع البوليمر أو المطاط. تجنب الاعتماد على توصية عامة لتفادي انفصال الرابطة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkshopSlate900,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (record.isPlaceholder) {
                Text(
                    text = "لا تعرض هذه النسخة لاصقاً مقترحاً لهذا الزوج. راجع نوع المادتين وظروف الاستخدام والنشرة الفنية لأي منتج تفكر فيه.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "المادة اللاصقة المقترحة:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = evaluated.effectiveSuggestedAdhesiveAr,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EngineeringBlue
                )

                evaluated.effectiveAlternativeAdhesiveAr?.let { alt ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "البديل: $alt",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Details Action Button
            Button(
                onClick = onViewDetails,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("view_details_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = Icons.Default.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("عرض التفاصيل الفنية وإرشادات السلامة")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaterialPickerSheet(
    title: String,
    onDismiss: () -> Unit,
    onSelect: (MaterialType) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.height(340.dp)
            ) {
                items(MaterialType.entries) { material ->
                    OutlinedCard(
                        onClick = { onSelect(material) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pick_material_${material.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Text(
                                text = material.nameAr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = material.nameEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (material.isCriticalSubtype) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "يتطلب تحديد النوع",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberWarning,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlasticSubtypeSheet(
    current: PlasticSubtype,
    onDismiss: () -> Unit,
    onSelect: (PlasticSubtype) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "حدد نوع البلاستيك بدقة",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "اللدائن تختلف جذرياً في كيميائها وطاقتها السطحية، والنوع غير المحدد يقلل دقة التوصية",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            PlasticSubtype.entries.filter { it.isSelectable }.forEach { subtype ->
                Card(
                    onClick = { onSelect(subtype) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("subtype_plastic_${subtype.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (subtype == current) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = subtype == current,
                            onClick = { onSelect(subtype) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subtype.nameAr,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = subtype.technicalNoteAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RubberSubtypeSheet(
    current: RubberSubtype,
    onDismiss: () -> Unit,
    onSelect: (RubberSubtype) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "حدد نوع المطاط بدقة",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "مطاط السيليكون وEPDM لا يقبلان غراء التماس العادي، وفحصهما يمنع الفشل الحتمي",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            RubberSubtype.entries.forEach { subtype ->
                Card(
                    onClick = { onSelect(subtype) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("subtype_rubber_${subtype.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (subtype == current) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = subtype == current,
                            onClick = { onSelect(subtype) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subtype.nameAr,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = subtype.technicalNoteAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
