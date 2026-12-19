package com.seanlvv.renalorbit

import com.seanlvv.renalorbit.data.RenalAction
import com.seanlvv.renalorbit.data.RenalBand
import com.seanlvv.renalorbit.data.RenalFormulary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RenalFormularyTest {
    @Test
    fun formularyHasEightCompleteUniqueEntries() {
        assertEquals(8, RenalFormulary.drugs.size)
        val generics = RenalFormulary.drugs.map { it.generic.lowercase() }
        assertEquals(generics.size, generics.toSet().size)
        RenalFormulary.drugs.forEach { drug ->
            assertTrue(drug.name.isNotBlank())
            assertTrue(drug.generic.isNotBlank())
            assertTrue(drug.category.isNotBlank())
            assertTrue(drug.usualAdultDose.isNotBlank())
            assertTrue(drug.dialyzable.isNotBlank())
            assertTrue(drug.rules.isNotEmpty())
            assertEquals(drug.rules.map { it.belowEgfr }.sorted(), drug.rules.map { it.belowEgfr })
        }
    }

    @Test
    fun egfrBoundariesProduceExpectedActions() {
        val metformin = assertNotNullAndGet(RenalFormulary.findByGeneric("metformin"))
        assertEquals(RenalAction.AVOID, RenalFormulary.assess(metformin, 29.9).action)
        assertEquals(RenalAction.REVIEW, RenalFormulary.assess(metformin, 30.0).action)
        assertEquals(RenalAction.ROUTINE, RenalFormulary.assess(metformin, 45.0).action)

        val rivaroxaban = assertNotNullAndGet(RenalFormulary.findByGeneric("rivaroxaban"))
        assertEquals(RenalAction.AVOID, RenalFormulary.assess(rivaroxaban, 14.9).action)
        assertEquals(RenalAction.REDUCE, RenalFormulary.assess(rivaroxaban, 15.0).action)
        assertEquals(RenalAction.ROUTINE, RenalFormulary.assess(rivaroxaban, 50.0).action)
    }

    @Test
    fun gabapentinUsesThreeRenalTiersAndDialysisNote() {
        val gabapentin = assertNotNullAndGet(RenalFormulary.findByGeneric("gabapentin"))
        assertEquals(RenalAction.REDUCE, RenalFormulary.assess(gabapentin, 14.0).action)
        assertEquals(RenalAction.REDUCE, RenalFormulary.assess(gabapentin, 22.0).action)
        assertEquals(RenalAction.REVIEW, RenalFormulary.assess(gabapentin, 44.0).action)
        assertEquals(RenalAction.ROUTINE, RenalFormulary.assess(gabapentin, 60.0).action)
        assertTrue(RenalFormulary.assess(gabapentin, 10.0).caution.contains("透析"))
    }

    @Test
    fun ceftriaxoneRemainsRoutineEvenAtLowEgfr() {
        val ceftriaxone = assertNotNullAndGet(RenalFormulary.findByGeneric("ceftriaxone"))
        assertEquals(RenalAction.ROUTINE, RenalFormulary.assess(ceftriaxone, 8.0).action)
        assertTrue(RenalFormulary.assess(ceftriaxone, 8.0).caution.contains("肝胆"))
    }

    @Test
    fun levofloxacinAdjustmentAndSevereReview() {
        val levo = assertNotNullAndGet(RenalFormulary.findByGeneric("levofloxacin"))
        assertEquals(RenalAction.REDUCE, RenalFormulary.assess(levo, 35.0).action)
        assertEquals(RenalAction.REVIEW, RenalFormulary.assess(levo, 12.0).action)
        assertEquals(RenalAction.ROUTINE, RenalFormulary.assess(levo, 50.0).action)
    }

    @Test
    fun egfrIsClampedToSafeDisplayRange() {
        assertEquals(5.0, RenalFormulary.clampEgfr(-20.0), 0.001)
        assertEquals(120.0, RenalFormulary.clampEgfr(300.0), 0.001)
        val enoxaparin = assertNotNullAndGet(RenalFormulary.findByGeneric("enoxaparin"))
        assertEquals(5.0, RenalFormulary.assess(enoxaparin, -1.0).egfr, 0.001)
    }

    @Test
    fun ckdBandsFollowBoundaries() {
        assertEquals(RenalBand.G5, RenalFormulary.bandFor(14.99))
        assertEquals(RenalBand.G4, RenalFormulary.bandFor(15.0))
        assertEquals(RenalBand.G3B, RenalFormulary.bandFor(30.0))
        assertEquals(RenalBand.G3A, RenalFormulary.bandFor(60.0))
        assertEquals(RenalBand.G1_G2, RenalFormulary.bandFor(90.0))
    }

    @Test
    fun searchAndLookupHandleNamesAndWhitespace() {
        assertEquals(listOf("Ceftriaxone"), RenalFormulary.search("ceftriax").map { it.generic })
        assertTrue(RenalFormulary.search("抗菌").any { it.generic == "Levofloxacin" })
        assertNotNull(RenalFormulary.findByGeneric("  Apixaban "))
        assertNull(RenalFormulary.findByGeneric("not-a-drug"))
        assertEquals(RenalFormulary.drugs.size, RenalFormulary.search("   ").size)
    }

    private fun assertNotNullAndGet(value: Any?): com.seanlvv.renalorbit.data.RenalDrug {
        assertNotNull(value)
        return value as com.seanlvv.renalorbit.data.RenalDrug
    }
}

