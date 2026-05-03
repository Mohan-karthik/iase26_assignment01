package de.seuhd.worldcup

import kotlinx.serialization.json.Json
import java.io.File

var myBets: MutableList<Bet> = mutableListOf<Bet>()

fun main() {
    //TODO: Load JSON data
    //TODO: Implement interactive menu                                                                                                       
    val jsonString = File("src/main/resources/world_cup_2026_full_data.json").readText()                    // Used Ai-gemini to load the JSON data and to decode it
    
    val decoder = Json { ignoreUnknownKeys = true }
    val data = decoder.decodeFromString<WorldCupData>(jsonString)
    val allGroups = data.groups
    var exit = false
    while (!exit) {
        println("\n===== FIFA World Cup 2026 Betting Console =====")
        println("1) Show Standings")
        println("2) Show Matches")
        println("3) Place Bets")
        println("4) Show Betting Score")
        println("5) Exit")
        println("=================================================")
        print("Choose an option: ")

        val choice = readln() 

        when (choice) {
            "1" -> showStandings(allGroups)
            "2" -> showMatches(allGroups)
            "3" -> placeBets(allGroups)
            "4" -> showBettingScore(allGroups)
            "5" -> exit = true
            else -> println("Please pick a number between 1 and 5.")
        }
    }
}


data class TeamResult(
    val name: String,
    val points: Int,
    val goalDiff: Int
)
/* -------------------------------------------------------------
   1) Show Standings
   ------------------------------------------------------------- */
fun calculateGroupStandings(group: Group): List<TeamResult> {
    val resultsList = mutableListOf<TeamResult>()

    for (team in group.teams) {
        var points = 0
        var goalsScored = 0
        var goalsAgainst = 0

        for (match in group.matches) {
            if (match.homeScore != null && match.awayScore != null) {                                           // separated this function so that i can use this in Standingtest.kt for testing purpose.
                if (match.homeTeam == team.id) {
                    goalsScored += match.homeScore
                    goalsAgainst += match.awayScore
                    if (match.homeScore > match.awayScore) points += 3
                    else if (match.homeScore == match.awayScore) points += 1
                } else if (match.awayTeam == team.id) {
                    goalsScored += match.awayScore
                    goalsAgainst += match.homeScore
                    if (match.awayScore > match.homeScore) points += 3
                    else if (match.awayScore == match.homeScore) points += 1
                }
            }
        }
        val goalDiff = goalsScored - goalsAgainst
        resultsList.add(TeamResult(team.name, points, goalDiff))
    }
    return resultsList.sortedWith(
        compareByDescending<TeamResult> { it.points }                                    // used  AI-gemini to sort by points and then by goal difference
            .thenByDescending { it.goalDiff }
    )
}

fun showStandings(allGroups: List<Group>) {
    print("Which group (E.g: Group A, Group B, or type 'All' for everything)? ")
    val input = readln().trim()
    
    val showAll = input.equals("All", ignoreCase = true)
    var foundAny = false

    for (group in allGroups) {
        if (showAll || group.name.equals(input, ignoreCase = true)) {
            foundAny = true
            println("\n------ ${group.name} Standings ------")
            
            // Padding the header for consistent table view
            println("${"Team".padEnd(20)} | Pts | GD")                                                          //used AI-gemini to format (.padEnd())
            println("------------------------------------")
            
            val sortedResults = calculateGroupStandings(group)
            for (res in sortedResults) {
                // Formatting results so columns stay straight
                val namePart = res.name.padEnd(20)
                val pointsPart = res.points.toString().padEnd(3)
                val gdPart = res.goalDiff.toString()
                
                println("$namePart | $pointsPart | $gdPart")
            }
        }
    }

    if (!foundAny) {
        println("Group '$input' not found. Please check your spelling and try again.")
    }
}
/* -------------------------------------------------------------
   2) Show Matches
   ------------------------------------------------------------- */
fun showMatches(allGroups: List<Group>) {
    //TODO
    print("Enter group name (E.g: Group A or Group B till Group L) : ")
    val input = readln()
    for (group in allGroups) {
        if (group.name.equals(input, ignoreCase = true)) {
            for (match in group.matches) {
                if(match.homeScore== null) {
                    println("(Match not played yet)")
                }
                else {
                    println("${match.date}: ${match.homeTeam} vs ${match.awayTeam} ---> ${match.homeScore}:${match.awayScore}")
                }
            }
        }
    }
}

/* -------------------------------------------------------------
   3) Place Bets
   ------------------------------------------------------------- */
fun placeBets(allGroups: List<Group>) {
    //TODO
    print("Which group do you want to bet on(E.g: Group A or Group B till Group L)? ")
    val input = readln()
    for (group in allGroups) {
        if (group.name.equals(input, ignoreCase = true)) {
            for (match in group.matches) {
                println("Match: ${match.homeTeam} vs ${match.awayTeam}")
                print(" Choose your tip (1=Home Win, 2=Away Win, 0=Draw): ")
                val userTip = readln().toIntOrNull() ?: 0
                myBets.add(Bet(match.matchId, match.homeTeam, match.awayTeam, userTip))
            }
        }
    }
}

/* -------------------------------------------------------------
   4) Show Betting Score
   ------------------------------------------------------------- */
fun showBettingScore(allGroups: List<Group>) {
    //TODO
    val incorrectBetDetails = mutableListOf<String>()
    val correctBetDetails = mutableListOf<String>()

    for (bet in myBets) {
        for (group in allGroups) {
            for (match in group.matches) {
                if (match.matchId == bet.matchId && match.homeScore != null) {
                    var realResult = 0
                    if (match.homeScore > match.awayScore!!){
                        realResult = 1
                    }
                    else if (match.homeScore < match.awayScore){
                        realResult = 2
                    }
                    
                    if (bet.tip == realResult) {
                        correctBetDetails.add("ID: ${bet.matchId} | ${bet.homeTeam} vs ${bet.awayTeam}")
                    } else {
                        incorrectBetDetails.add("ID: ${bet.matchId} | ${bet.homeTeam} vs ${bet.awayTeam}")
                    }
                }
            }
        }
    }
    println("\n========== Betting Summary ==========")
    println("Total Points: ${correctBetDetails.size + incorrectBetDetails.size}")
    println("Correct Bets: ${correctBetDetails.size}")
    if(correctBetDetails.isNotEmpty()) {
        println("\nList of Correct Bets: (Match IDs  | Home Team vs Away Team):")
        for (detail in correctBetDetails) {
            println(detail)
        }
    }
    println("Incorrect Bets: ${incorrectBetDetails.size}")
    if (incorrectBetDetails.isNotEmpty()) {
        println("\nList of Incorrect Bets: (Match IDs  | Home Team vs Away Team):")
        for (detail in incorrectBetDetails) {
            println(detail)
        }
    }
}