package de.seuhd.worldcup

import kotlinx.serialization.Serializable

@Serializable
data class WorldCupData(
    val tournament: String,
    val groups: List<Group>,
    val knockouts: List<Knockout>
)

@Serializable
data class Group(
    val name: String,
    val teams: List<Team>,
    val matches: List<Match>
)

@Serializable
data class Team(
    val id: String,
    val name: String
)

@Serializable
data class Match(
    val matchId: Int,
    val date: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeScore: Int? = null, 
    val awayScore: Int? = null
)

@Serializable
data class Knockout(
    val matchId: Int,
    val date: String,
    val round: String,
    val homeScore: Int? = null,
    val awayScore: Int? = null
)


data class Bet(
    val matchId: Int,
    val homeTeam: String,
    val awayTeam: String,
    val tip: Int 
)