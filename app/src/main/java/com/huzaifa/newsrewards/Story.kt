package com.huzaifa.newsrewards

data class Story(
    val category: String,
    val title: String,
    val summary: String,
    val author: String,
    val city: String,
    val readTime: String
)

object StoryData {
    val list = listOf(
        Story(
            "Football",
            "Cristiano Ronaldo Delivers Late Winner Under Night Floodlights",
            "Ronaldo cut inside late in the second half to score the winner and seal a dramatic night victory.",
            "Hamza Qureshi",
            "Riyadh",
            "3 min"
        ),
        Story(
            "Tech",
            "Student Robotics Team Builds Low-Cost Smart Irrigation Kit",
            "Bilal Ahmed and Ayesha Siddiqui built a solar soil sensor controller that cuts farm water waste.",
            "Ayesha Siddiqui",
            "Lahore",
            "3 min"
        ),
        Story(
            "Education",
            "Open Digital Library Expands Evening Coding Fellowships",
            "Fatima Zahra announced 400 new Android and cloud development seats across twelve campuses.",
            "Fatima Zahra",
            "Islamabad",
            "4 min"
        ),
        Story(
            "Science",
            "Solar Microgrid Powers Desert Research Station Overnight",
            "Omar Farooq reports stable dusk-to-dawn power output after adding modular battery storage.",
            "Omar Farooq",
            "Karachi",
            "5 min"
        ),
        Story(
            "Tech",
            "Campus Lab Shares Clean Light & Dark Theme Patterns",
            "Usman Tariq and Zainab Malik published practical UI contrast guidelines for mobile apps.",
            "Zainab Malik",
            "Peshawar",
            "3 min"
        )
    )
}
