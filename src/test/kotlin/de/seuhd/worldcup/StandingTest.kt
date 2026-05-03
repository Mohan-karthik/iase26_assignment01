package de.seuhd.worldcup

import kotlin.test.*

class StandingsServiceTest {

    @Test
    fun `calculate standings for a simple group`() {
        //TODO
        val testGroup = Group(
        name = "Group A",
        teams = listOf(Team("MEX", "Mexico"), Team("RSA", "South Africa")),
        matches = listOf(Match(1, "2026-06-11", "MEX", "RSA", 3, 0))
        )
        val results = calculateGroupStandings(testGroup)
        assertEquals("Mexico", results[0].name)
        assertEquals(3, results[0].points)
        assertEquals(3, results[0].goalDiff)
        assertEquals(0, results[1].points)
    }
}