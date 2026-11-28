package com.example

import com.example.data.local.InitialDataSeeder
import com.example.domain.model.MaterialType
import com.example.domain.model.PlasticSubtype
import com.example.domain.model.RecommendationGrade
import com.example.domain.model.RubberSubtype
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM domain tests for The Right Adhesive (الغراء المناسب).
 * Verifies business logic, 36-pair coverage, matrix symmetry, classification,
 * subtype uncertainty handling, and silicone safety rules without Android Context dependencies.
 */
class AdhesiveDomainMatrixTest {

    @Test
    fun testTotalUniquePairsCountIsExactly36() {
        val allRecords = InitialDataSeeder.getAll36PairRecords()
        assertEquals("The matrix must contain exactly 36 canonical pairs (8*9/2)", 36, allRecords.size)

        val uniqueKeys = allRecords.map { it.pairKey }.toSet()
        assertEquals("All 36 pairs must have unique canonical keys", 36, uniqueKeys.size)
    }

    @Test
    fun testAllEightSameMaterialPairsExist() {
        val allRecordsMap = InitialDataSeeder.getAll36PairRecords().associateBy { it.pairKey }
        val materials = MaterialType.entries
        assertEquals("Must be 8 unique material types", 8, materials.size)

        for (material in materials) {
            val key = InitialDataSeeder.getCanonicalKey(material, material)
            val record = allRecordsMap[key]
            assertNotNull("Same-material pair for ${material.nameAr} ($key) must exist in the matrix", record)
            assertEquals("Material A must equal Material B", record?.materialA, record?.materialB)
        }
    }

    @Test
    fun testAll64MaterialCombinationsExhibitStrictSymmetry() {
        val allRecordsMap = InitialDataSeeder.getAll36PairRecords().associateBy { it.pairKey }
        val materials = MaterialType.entries

        var combinationsTested = 0
        for (m1 in materials) {
            for (m2 in materials) {
                val keyForward = InitialDataSeeder.getCanonicalKey(m1, m2)
                val keyReversed = InitialDataSeeder.getCanonicalKey(m2, m1)

                assertEquals(
                    "Canonical key must be strictly symmetric for (${m1.id}, ${m2.id}) and (${m2.id}, ${m1.id})",
                    keyForward,
                    keyReversed
                )

                val record = allRecordsMap[keyForward]
                assertNotNull("Record for key $keyForward must exist", record)

                combinationsTested++
            }
        }
        assertEquals("All 8x8 = 64 material combinations must be tested for symmetry", 64, combinationsTested)
    }

    @Test
    fun testPlasticAndRubberRequireSubtypeChecks() {
        val allRecords = InitialDataSeeder.getAll36PairRecords()
        for (record in allRecords) {
            val involvesPlasticOrRubber = record.materialA == MaterialType.PLASTIC ||
                    record.materialA == MaterialType.RUBBER ||
                    record.materialB == MaterialType.PLASTIC ||
                    record.materialB == MaterialType.RUBBER

            assertEquals(
                "Record ${record.pairKey} requiresSubtypeCheck must match presence of plastic or rubber",
                involvesPlasticOrRubber,
                record.requiresSubtypeCheck
            )
        }
    }

    @Test
    fun testUnknownSubtypesGenerateUncertaintyNotice() {
        val plasticWoodRecord = InitialDataSeeder.getAll36PairRecords().first {
            (it.materialA == MaterialType.PLASTIC && it.materialB == MaterialType.WOOD) ||
                    (it.materialA == MaterialType.WOOD && it.materialB == MaterialType.PLASTIC)
        }

        // Test with unknown plastic subtype
        val evaluatedPlastic = plasticWoodRecord.evaluate(plasticSubtype = PlasticSubtype.UNKNOWN)
        assertTrue("Evaluating with UNKNOWN plastic must flag uncertainty", evaluatedPlastic.hasUncertaintyWarning)
        assertEquals("Evaluating with UNKNOWN plastic must downgrade to GRADE_C", RecommendationGrade.GRADE_C, evaluatedPlastic.effectiveGrade)
        assertTrue("Must include Arabic uncertainty notice for plastic", evaluatedPlastic.subtypeNoticesAr.any { it.contains("تنبيه عدم التيقن") })

        val rubberWoodRecord = InitialDataSeeder.getAll36PairRecords().first {
            (it.materialA == MaterialType.RUBBER && it.materialB == MaterialType.WOOD) ||
                    (it.materialA == MaterialType.WOOD && it.materialB == MaterialType.RUBBER)
        }

        // Test with unknown rubber subtype
        val evaluatedRubber = rubberWoodRecord.evaluate(rubberSubtype = RubberSubtype.UNKNOWN)
        assertTrue("Evaluating with UNKNOWN rubber must flag uncertainty", evaluatedRubber.hasUncertaintyWarning)
        assertEquals("Evaluating with UNKNOWN rubber must downgrade to GRADE_C", RecommendationGrade.GRADE_C, evaluatedRubber.effectiveGrade)
        assertTrue("Must include Arabic uncertainty notice for rubber", evaluatedRubber.subtypeNoticesAr.any { it.contains("تنبيه عدم التيقن") })
    }

    @Test
    fun testSiliconeIsNeverPrimaryStructuralAdhesive() {
        val allRecords = InitialDataSeeder.getAll36PairRecords()
        for (record in allRecords) {
            val suggested = record.suggestedAdhesiveAr.lowercase()
            if (suggested.contains("سيليكون") && !suggested.contains("برايمر")) {
                val hasSafetyNotice = record.structuralNotesAr.contains("ليس") ||
                        record.structuralNotesAr.contains("غير مسموح") ||
                        record.structuralNotesAr.contains("عزل") ||
                        record.conditionsAndLimitationsAr.contains("ليس لاصقاً إنشائياً") ||
                        record.conditionsAndLimitationsAr.contains("عزل الفواصل")

                assertTrue(
                    "If silicone is suggested in ${record.pairKey}, it must explicitly state it is non-structural/sealing",
                    hasSafetyNotice
                )
            }
        }
    }

    @Test
    fun testAdhesiveGuideLinksAreSpecificAndSubtypeAware() {
        val records = InitialDataSeeder.getAll36PairRecords()
        val woodWood = records.first {
            it.materialA == MaterialType.WOOD && it.materialB == MaterialType.WOOD
        }
        assertEquals("PVA", woodWood.suggestedFamilyId)
        assertNull(woodWood.alternativeFamilyId)

        val ceramicPair = records.first {
            it.materialA == MaterialType.CERAMIC && it.materialB == MaterialType.CERAMIC
        }
        assertNull("Multiple adhesive families must not be collapsed into one link", ceramicPair.suggestedFamilyId)
        assertNull(ceramicPair.alternativeFamilyId)

        val rubberWood = records.first {
            (it.materialA == MaterialType.RUBBER && it.materialB == MaterialType.WOOD) ||
                (it.materialA == MaterialType.WOOD && it.materialB == MaterialType.RUBBER)
        }
        val silicone = rubberWood.evaluate(rubberSubtype = RubberSubtype.SILICONE)
        assertEquals("SILICONE_RTV", silicone.effectiveSuggestedFamilyId)
        assertNull("Mechanical fastening is not an adhesive family", silicone.effectiveAlternativeFamilyId)

        val unknownRubber = rubberWood.evaluate(rubberSubtype = RubberSubtype.UNKNOWN)
        assertNull("Unknown rubber must not expose a misleading family link", unknownRubber.effectiveSuggestedFamilyId)
    }


    @Test
    fun testMixedPlasticAndRubberPairDoesNotProduceAnOverriddenRecommendation() {
        val record = InitialDataSeeder.getAll36PairRecords().first {
            (it.materialA == MaterialType.PLASTIC && it.materialB == MaterialType.RUBBER) ||
                (it.materialA == MaterialType.RUBBER && it.materialB == MaterialType.PLASTIC)
        }
        val evaluated = record.evaluate(
            plasticSubtype = PlasticSubtype.PE_PP,
            rubberSubtype = RubberSubtype.SILICONE
        )
        assertEquals(RecommendationGrade.GRADE_C, evaluated.effectiveGrade)
        assertTrue(evaluated.effectiveSuggestedAdhesiveAr.isBlank())
        assertNull(evaluated.effectiveAlternativeAdhesiveAr)
        assertNull(evaluated.effectiveSuggestedFamilyId)
        assertTrue(evaluated.hasUncertaintyWarning)
        assertTrue(evaluated.subtypeNoticesAr.any { it.contains("البلاستيك والمطاط") })
    }

    @Test
    fun testPlasticSubtypeChoicesSeparateChemicallyDifferentMaterials() {
        val selectable = PlasticSubtype.entries.filter { it.isSelectable }
        assertTrue(selectable.contains(PlasticSubtype.PVC_RIGID))
        assertTrue(selectable.contains(PlasticSubtype.PVC_FLEXIBLE))
        assertTrue(selectable.contains(PlasticSubtype.PMMA))
        assertTrue(selectable.contains(PlasticSubtype.POLYCARBONATE))
        assertFalse(selectable.contains(PlasticSubtype.PVC))
        assertFalse(selectable.contains(PlasticSubtype.ACRYLIC_PC))
    }

    @Test
    fun testVerifiedSampleRecordsIntegrity() {
        val allRecords = InitialDataSeeder.getAll36PairRecords()
        val verified = allRecords.filter { it.isVerified }
        val unverified = allRecords.filter { !it.isVerified }
        val reviewedUnverifiedKeys = setOf("RUBBER_WOOD", "PLASTIC_WOOD", "GLASS_WOOD", "FABRIC_WOOD")
        val placeholders = unverified.filter { it.pairKey !in reviewedUnverifiedKeys }
        val reviewedUnverified = unverified.filter { it.pairKey in reviewedUnverifiedKeys }

        assertEquals("Must have exactly 5 verified sample records", 5, verified.size)
        assertEquals("Must have exactly 4 reviewed unverified records", 4, reviewedUnverified.size)
        assertEquals("Must have exactly 27 raw placeholder records", 27, placeholders.size)
        assertEquals("Total records must be 36", 36, allRecords.size)
        assertEquals("Must identify exactly 27 explicit placeholders", 27, allRecords.count { it.isPlaceholder })

        for (placeholder in allRecords.filter { it.isPlaceholder }) {
            val evaluated = placeholder.evaluate()
            assertEquals("Placeholder ${placeholder.pairKey} must not have a recommendation grade", RecommendationGrade.GRADE_C, evaluated.effectiveGrade)
            assertTrue("Placeholder ${placeholder.pairKey} must not expose a suggested adhesive", evaluated.effectiveSuggestedAdhesiveAr.isBlank())
            assertEquals("Placeholder ${placeholder.pairKey} must not expose an alternative", null, evaluated.effectiveAlternativeAdhesiveAr)
        }

        for (v in verified) {
            assertTrue("Verified record ${v.pairKey} must have non-empty Arabic explanation", v.explanationAr.isNotBlank())
            assertTrue("Verified record ${v.pairKey} must have conditions and limitations", v.conditionsAndLimitationsAr.isNotBlank())
            assertTrue("Verified record ${v.pairKey} must have safety warnings", v.safetyWarningsAr.isNotBlank())
            assertTrue("Verified record ${v.pairKey} must have technical references", v.references.isNotEmpty())
        }

        for (ru in reviewedUnverified) {
            assertFalse("Reviewed unverified record ${ru.pairKey} must have isVerified = false", ru.isVerified)
            assertTrue("Reviewed unverified record ${ru.pairKey} must have non-empty Arabic explanation", ru.explanationAr.isNotBlank())
            assertTrue("Reviewed unverified record ${ru.pairKey} must have conditions and limitations", ru.conditionsAndLimitationsAr.isNotBlank())
            assertTrue("Reviewed unverified record ${ru.pairKey} must have safety warnings", ru.safetyWarningsAr.isNotBlank())
        }

        for (p in placeholders) {
            assertFalse("Placeholder ${p.pairKey} must have isVerified = false", p.isVerified)
            assertTrue("Placeholder ${p.pairKey} must state that no reliable recommendation is available", p.suggestedAdhesiveAr.contains("لا توجد توصية موثوقة"))
            assertEquals("Placeholder ${p.pairKey} must not provide a generic alternative", null, p.alternativeAdhesiveAr)
        }
    }
}
