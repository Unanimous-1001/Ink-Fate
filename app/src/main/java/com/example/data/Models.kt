package com.example.data

import com.squareup.moshi.JsonClass
import java.util.UUID

enum class OrgRole(
    val title: String,
    val icon: String,
    val desc: String,
    val isBeyondGalaxyAllowed: Boolean
) {
    SUPREME_LEADER("Supreme Leader", "👑", "The absolute ruler of the organization. Controls the vision, alliances, and final decisions.", true),
    SECOND_IN_COMMAND("Second-in-Command", "🩸", "The leader’s right hand. Keeps things functioning and takes command if leader is absent.", false),
    COMMANDER_ARMY("Commander of the Army", "⚔️", "Leads the armies in wars, invasions, and tactical large-scale battlefield command.", false),
    ENFORCER("Enforcer", "🔥", "The organization’s strongest force. Crushes rebellions and spreads fear through power.", false),
    INTELLIGENCE_CHIEF("Intelligence Chief", "👁️", "Handles espionage, surveillance, information networks, and battle strategies.", false),
    SCIENTIST("Scientist / Experimenter", "🧪", "Researches forbidden powers, weapons, monsters, and dangerous experiments.", false),
    EXECUTIONER("Executioner", "☠️", "Carries out punishments to maintain absolute fear, loyalty, and discipline.", false),
    HEAD_ASSASSINATION("Head of Assassination", "🥷", "Leads stealth missions, infiltration, and silent target elimination.", false),
    RECRUITER("Recruiter", "🕊️", "Recruits talented or dangerous outcasts using manipulation, fear, or ideology.", false),
    WILD_CARD("Wild Card", "🎲", "The unpredictable member. Difficult to control, but extremely dangerous and valuable.", false),
    WANDERING_DUO_1("Wandering Duo (Alpha)", "🌘", "First elite operative traveling independently handling secret operations.", false),
    WANDERING_DUO_2("Wandering Duo (Beta)", "🌘", "Second elite operative traveling independently handling secret operations.", false)
}

@JsonClass(generateAdapter = true)
data class FactionCharacter(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val anime: String = "",
    val powerLevel: String = "Below Galaxy Level", // "Below Galaxy Level" or "Beyond Galaxy Level"
    val ability: String = "",
    val tier: String = "B", // Default initial placement: S, A, B, C, D
    val votes: Int = 0
) {
    val isEmpty: Boolean get() = name.trim().isEmpty()
}

@JsonClass(generateAdapter = true)
data class Organization(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val characters: Map<String, FactionCharacter> = emptyMap(), // Keys are OrgRole.name
    val creatorName: String = "",
    val isVerified: Boolean = false,
    val motto: String = ""
) {
    // Validation helper
    fun validate(): List<String> {
        val errors = mutableListOf<String>()
        if (name.trim().isEmpty()) {
            errors.add("Organization name cannot be empty.")
        }
        val nonEmptyChars = characters.values.filter { !it.isEmpty }
        
        // Rule 1: One character from each anime
        val animes = nonEmptyChars.map { it.anime.trim().lowercase() }.filter { it.isNotEmpty() }
        val duplicateAnimes = animes.groupBy { it }.filter { it.value.size > 1 }.keys
        if (duplicateAnimes.isNotEmpty()) {
            errors.add("Forbidden duplicate anime lineage! Only 1 character per anime is allowed. Duplicates: ${duplicateAnimes.joinToString { it.capitalize() }}")
        }

        // Rule 2 & 3: Only Supreme Leader is allowed to be beyond galaxy level
        characters.forEach { (roleName, character) ->
            if (!character.isEmpty) {
                if (character.powerLevel == "Beyond Galaxy Level" && roleName != OrgRole.SUPREME_LEADER.name) {
                    val roleTitle = OrgRole.valueOf(roleName).title
                    errors.add("Overpower seal broken: $roleTitle (${character.name}) cannot be Beyond Galaxy level. Only the Supreme Leader is permitted.")
                }
            }
        }
        
        return errors
    }
}

@JsonClass(generateAdapter = true)
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isSage: Boolean = false,
    val isSystem: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ClashCandidate(
    val character: FactionCharacter = FactionCharacter(),
    val orgName: String = "",
    val creatorName: String = ""
)

@JsonClass(generateAdapter = true)
data class DebatePair(
    val char1: FactionCharacter,
    val char1Org: String,
    val char2: FactionCharacter,
    val char2Org: String,
    val votesChar1: Int = 0,
    val votesChar2: Int = 0,
    val voters: Set<String> = emptySet(), // User names who voted
    val sageVerdict: String = "",
    val winningCharId: String? = null
)

@JsonClass(generateAdapter = true)
data class GameRoom(
    val roomCode: String = "SUMI-88",
    val players: List<String> = listOf("Ink Master"),
    val organizations: List<Organization> = emptyList(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val activeDebate: DebatePair? = null,
    val activeChallenger: ClashCandidate? = null,
    val globalRankings: List<FactionCharacter> = emptyList()
)
