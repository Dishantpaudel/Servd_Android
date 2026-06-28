package com.example.servd.data

/**
 * Fallback roster shown when the backend is unreachable (e.g. no FastAPI server running during a
 * demo). Mirrors the website's preview leaderboard so Rankings/Search always have content.
 */
internal object SampleData {

    val staff: List<RankEntry> = listOf(
        RankEntry(
            username = "marc.sola", full_name = "Marc Solà", role = "Head Waiter",
            city = "Barcelona", country = "Spain", servd_score = 94.2, avg_rating = 4.91,
            total_reviews = 213, movement = 2, venue = Venue(name = "El Celler", verified = true)
        ),
        RankEntry(
            username = "sofia.reyes", full_name = "Sofia Reyes", role = "Bartender",
            city = "Barcelona", country = "Spain", servd_score = 91.7, avg_rating = 4.88,
            total_reviews = 188, movement = 1, venue = Venue(name = "Dry Martini", verified = true)
        ),
        RankEntry(
            username = "luca.ferri", full_name = "Luca Ferri", role = "Sommelier",
            city = "Milan", country = "Italy", servd_score = 89.4, avg_rating = 4.82,
            total_reviews = 156, movement = 0, venue = Venue(name = "Cracco", verified = true)
        ),
        RankEntry(
            username = "andrei.p", full_name = "Andrei Popescu", role = "Sommelier",
            city = "Barcelona", country = "Spain", servd_score = 88.1, avg_rating = 4.79,
            total_reviews = 142, movement = 3, venue = Venue(name = "Disfrutar", verified = true)
        ),
        RankEntry(
            username = "james.k", full_name = "James Keller", role = "Bartender",
            city = "London", country = "UK", servd_score = 86.3, avg_rating = 4.74,
            total_reviews = 131, movement = -1, venue = Venue(name = "The Connaught", verified = true)
        ),
        RankEntry(
            username = "elena.m", full_name = "Elena Marino", role = "Head Waiter",
            city = "Madrid", country = "Spain", servd_score = 84.0, avg_rating = 4.70,
            total_reviews = 119, movement = 1, venue = Venue(name = "DiverXO", verified = false)
        )
    )
}
