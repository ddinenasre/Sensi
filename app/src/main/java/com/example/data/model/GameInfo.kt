package com.example.data.model

data class GameInfo(
    val name: String,
    val identifier: String,
    val yawRate: Double,
    val scaleToSource: Double, // SensInThisGame = CS2Sens * scaleToSource
    val description: String,
    val defaultCrosshairCode: String,
    val iconName: String
) {
    companion object {
        val ALL_GAMES = listOf(
            GameInfo(
                name = "CS2 / CS:GO",
                identifier = "cs2",
                yawRate = 0.022,
                scaleToSource = 1.0,
                description = "Source 2 engine tactical shooter. Base of precision sensitivities.",
                defaultCrosshairCode = "CSGO-i3K4p-oZid3-eK7U7-bU9X9-4SZ8B",
                iconName = "target"
            ),
            GameInfo(
                name = "Valorant",
                identifier = "valorant",
                yawRate = 0.07,
                scaleToSource = 0.314, // Exact value 0.022 / 0.07
                description = "Riot Games tactical shooter. Low sensitivity optimized.",
                defaultCrosshairCode = "0;P;c;5;o;1;d;1;z;1;0t;1;0l;2;0o;2;0a;1;0f;0;1b;0",
                iconName = "security"
            ),
            GameInfo(
                name = "Apex Legends",
                identifier = "apex",
                yawRate = 0.022,
                scaleToSource = 1.0, // Same yaw rate as CS2
                description = "Respawn fast-paced battle royale. Focuses on tracing & tracking.",
                defaultCrosshairCode = "0;P;c;5;h;0;d;1;z;3;f;0;s;0;0t;3;0l;5;0o;1;0a;1;0f;0;1b;0",
                iconName = "bolt"
            ),
            GameInfo(
                name = "Overwatch 2",
                identifier = "overwatch2",
                yawRate = 0.0066,
                scaleToSource = 3.333, // 0.022 / 0.0066
                description = "Blizzard hero shooter. High fast-rotation sensitivity tracking.",
                defaultCrosshairCode = "OW2-SENSITIVITY-DOT-GREEN",
                iconName = "group"
            ),
            GameInfo(
                name = "Fortnite",
                identifier = "fortnite",
                yawRate = 0.0022,
                scaleToSource = 10.0, // Used as dynamic slider percentage
                description = "Epic Games building shooter. High DPI building, precise aiming.",
                defaultCrosshairCode = "FN-CROSSHAIR-CLASSIC",
                iconName = "build"
            ),
            GameInfo(
                name = "Call of Duty: Warzone",
                identifier = "warzone",
                yawRate = 0.0066,
                scaleToSource = 3.333,
                description = "Activision military shooter. Centering and target acquisition focus.",
                defaultCrosshairCode = "COD-DOT-T-STYLE",
                iconName = "sports_kabaddi"
            ),
            GameInfo(
                name = "Rainbow Six Siege",
                identifier = "siege",
                yawRate = 0.005,
                scaleToSource = 3.832,
                description = "Ubisoft destruction tactical shooter. Fast angle clearance.",
                defaultCrosshairCode = "R6S-CLASSIC-CROSS-GAP2",
                iconName = "house"
            )
        )

        fun findByIdentifier(id: String): GameInfo {
            return ALL_GAMES.firstOrNull { it.identifier == id } ?: ALL_GAMES[0]
        }
    }
}
