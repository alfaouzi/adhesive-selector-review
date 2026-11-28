package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.MaterialType
import com.example.domain.model.RecommendationGrade
import com.example.domain.model.RecommendationRecord
import com.example.domain.model.TechnicalReference
import org.json.JSONArray
import org.json.JSONObject

@Entity(
    tableName = "pair_recommendations",
    indices = [
        Index(value = ["material_a_id", "material_b_id"], unique = true)
    ]
)
data class PairRecommendationEntity(
    @PrimaryKey
    @ColumnInfo(name = "pair_key")
    val pairKey: String,

    @ColumnInfo(name = "material_a_id")
    val materialAId: String,

    @ColumnInfo(name = "material_b_id")
    val materialBId: String,

    @ColumnInfo(name = "grade")
    val grade: String,

    @ColumnInfo(name = "suggested_adhesive_ar")
    val suggestedAdhesiveAr: String,

    @ColumnInfo(name = "suggested_adhesive_en")
    val suggestedAdhesiveEn: String,

    @ColumnInfo(name = "alternative_adhesive_ar")
    val alternativeAdhesiveAr: String?,

    @ColumnInfo(name = "alternative_adhesive_en")
    val alternativeAdhesiveEn: String?,

    @ColumnInfo(name = "explanation_ar")
    val explanationAr: String,

    @ColumnInfo(name = "explanation_en")
    val explanationEn: String,

    @ColumnInfo(name = "conditions_limitations_ar")
    val conditionsAndLimitationsAr: String,

    @ColumnInfo(name = "conditions_limitations_en")
    val conditionsAndLimitationsEn: String,

    @ColumnInfo(name = "safety_warnings_ar")
    val safetyWarningsAr: String,

    @ColumnInfo(name = "safety_warnings_en")
    val safetyWarningsEn: String,

    @ColumnInfo(name = "structural_notes_ar")
    val structuralNotesAr: String,

    @ColumnInfo(name = "technical_references_json")
    val technicalReferencesJson: String,

    @ColumnInfo(name = "is_verified")
    val isVerified: Boolean = false,

    @ColumnInfo(name = "suggested_family_id")
    val suggestedFamilyId: String? = null,

    @ColumnInfo(name = "alternative_family_id")
    val alternativeFamilyId: String? = null
) {
    fun toDomain(): RecommendationRecord {
        val referencesList = mutableListOf<TechnicalReference>()
        if (technicalReferencesJson.isNotBlank()) {
            try {
                val array = JSONArray(technicalReferencesJson)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    referencesList.add(
                        TechnicalReference(
                            title = obj.optString("title", ""),
                            url = obj.optString("url").takeIf { it.isNotBlank() },
                            notes = obj.optString("notes").takeIf { it.isNotBlank() },
                            standardOrg = obj.optString("standardOrg").takeIf { it.isNotBlank() }
                        )
                    )
                }
            } catch (_: Exception) {
                // Ignore parse errors on malformed JSON
            }
        }

        return RecommendationRecord(
            pairKey = pairKey,
            materialA = MaterialType.fromId(materialAId),
            materialB = MaterialType.fromId(materialBId),
            grade = RecommendationGrade.fromCode(grade),
            suggestedAdhesiveAr = suggestedAdhesiveAr,
            suggestedAdhesiveEn = suggestedAdhesiveEn,
            alternativeAdhesiveAr = alternativeAdhesiveAr,
            alternativeAdhesiveEn = alternativeAdhesiveEn,
            explanationAr = explanationAr,
            explanationEn = explanationEn,
            conditionsAndLimitationsAr = conditionsAndLimitationsAr,
            conditionsAndLimitationsEn = conditionsAndLimitationsEn,
            safetyWarningsAr = safetyWarningsAr,
            safetyWarningsEn = safetyWarningsEn,
            structuralNotesAr = structuralNotesAr,
            references = referencesList,
            isVerified = isVerified,
            suggestedFamilyId = suggestedFamilyId,
            alternativeFamilyId = alternativeFamilyId
        )
    }

    companion object {
        fun fromDomain(record: RecommendationRecord): PairRecommendationEntity {
            val array = JSONArray()
            record.references.forEach { ref ->
                val obj = JSONObject()
                obj.put("title", ref.title)
                ref.url?.let { obj.put("url", it) }
                ref.notes?.let { obj.put("notes", it) }
                ref.standardOrg?.let { obj.put("standardOrg", it) }
                array.put(obj)
            }

            return PairRecommendationEntity(
                pairKey = record.pairKey,
                materialAId = record.materialA.id,
                materialBId = record.materialB.id,
                grade = record.grade.code,
                suggestedAdhesiveAr = record.suggestedAdhesiveAr,
                suggestedAdhesiveEn = record.suggestedAdhesiveEn,
                alternativeAdhesiveAr = record.alternativeAdhesiveAr,
                alternativeAdhesiveEn = record.alternativeAdhesiveEn,
                explanationAr = record.explanationAr,
                explanationEn = record.explanationEn,
                conditionsAndLimitationsAr = record.conditionsAndLimitationsAr,
                conditionsAndLimitationsEn = record.conditionsAndLimitationsEn,
                safetyWarningsAr = record.safetyWarningsAr,
                safetyWarningsEn = record.safetyWarningsEn,
                structuralNotesAr = record.structuralNotesAr,
                technicalReferencesJson = array.toString(),
                isVerified = record.isVerified,
                suggestedFamilyId = record.suggestedFamilyId,
                alternativeFamilyId = record.alternativeFamilyId
            )
        }
    }
}
