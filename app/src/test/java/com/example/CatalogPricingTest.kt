package com.example

import com.example.data.CatalogData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogPricingTest {

    @Test
    fun fourPremiumTravelCardsAreConfigured() {
        val names = CatalogData.travelCards.map { it.name }
        assertEquals(4, names.size)
        assertTrue(names.contains("R INDIA BLACK CARD"))
        assertTrue(names.contains("R INDIA GOLD CARD"))
        assertTrue(names.contains("R INDIA TRAVEL CARD"))
        assertTrue(names.contains("R INDIA GLOBAL CARD"))
    }

    @Test
    fun jetRoundTripPricingAppliesDiscountOverDoubleOneWay() {
        val bom = CatalogData.airports.first { it.code == "BOM" }
        val dxb = CatalogData.airports.first { it.code == "DXB" }
        val jet = CatalogData.privateJets.first { it.id == "jet_challenger" }

        val (distOneWay, oneWayPrice) = CatalogData.calculateJetCharterPrice(jet, bom, dxb, roundTrip = false)
        val (distRound, roundPrice) = CatalogData.calculateJetCharterPrice(jet, bom, dxb, roundTrip = true)

        assertEquals(distOneWay, distRound)
        assertTrue(distOneWay > 1500)
        assertTrue(roundPrice > oneWayPrice)
        assertTrue(roundPrice < oneWayPrice * 2)
    }

    @Test
    fun trainRefundCalculatesEightyPercent() {
        assertEquals(8_000L, CatalogData.calculateTrainRefund(10_000L))
        assertEquals(4_148L, CatalogData.calculateTrainRefund(5_185L))
    }
}
