package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class GameViewModel : ViewModel() {

    private val _roomState = MutableStateFlow(GameRoom())
    val roomState: StateFlow<GameRoom> = _roomState.asStateFlow()

    private val _currentUsername = MutableStateFlow("")
    val currentUsername: StateFlow<String> = _currentUsername.asStateFlow()

    private val _selectedOrgIndex = MutableStateFlow(0)
    val selectedOrgIndex: StateFlow<Int> = _selectedOrgIndex.asStateFlow()

    private val _activeScreen = MutableStateFlow(GameScreen.LAUNCH)
    val activeScreen: StateFlow<GameScreen> = _activeScreen.asStateFlow()

    private val _isQueryingSage = MutableStateFlow(false)
    val isQueryingSage: StateFlow<Boolean> = _isQueryingSage.asStateFlow()

    private val _isCloudSyncActive = MutableStateFlow(false)
    val isCloudSyncActive: StateFlow<Boolean> = _isCloudSyncActive.asStateFlow()

    private val _isLobbyConnecting = MutableStateFlow(false)
    val isLobbyConnecting: StateFlow<Boolean> = _isLobbyConnecting.asStateFlow()

    private val _serverUrl = MutableStateFlow("https://kvdb.io/mkvdb_ink_fate_public_bkt_99/")
    val serverUrl: StateFlow<String> = _serverUrl.asStateFlow()

    fun updateServerUrl(url: String) {
        _serverUrl.value = url.trim()
    }

    private var pollingJob: kotlinx.coroutines.Job? = null

    private val _screenBackstack = java.util.Stack<GameScreen>()

    enum class GameScreen {
        LAUNCH, LOBBY_SETUP, FACTIONS, FACTION_BUILDER, CHAT_LOBBY, ARENA, RANKINGS, RULES
    }

    init {
        // Initialize with default anime database profiles for the Leaderboard
        val defaultRankings = listOf(
            FactionCharacter(name = "Goku (MUI)", anime = "Dragon Ball Super", powerLevel = "Beyond Galaxy Level", ability = "Mastered Ultra Instinct, Kamehameha", tier = "S"),
            FactionCharacter(name = "Sung Jin-Woo", anime = "Solo Leveling", powerLevel = "Beyond Galaxy Level", ability = "Shadow Extraction, Ruler's Domain", tier = "S"),
            FactionCharacter(name = "Ryomen Sukuna", anime = "Jujutsu Kaisen", powerLevel = "Below Galaxy Level", ability = "Malevolent Shrine, Cleave and Dismantle", tier = "A"),
            FactionCharacter(name = "Satoru Gojo", anime = "Jujutsu Kaisen", powerLevel = "Below Galaxy Level", ability = "Limitless, Remote Hollow Purple", tier = "A"),
            FactionCharacter(name = "Sosuke Aizen", anime = "Bleach", powerLevel = "Below Galaxy Level", ability = "Kyoka Suigetsu (Complete Hypnosis)", tier = "A"),
            FactionCharacter(name = "Lelouch vi Britannia", anime = "Code Geass", powerLevel = "Below Galaxy Level", ability = "Geass: Absolute Obedience", tier = "B"),
            FactionCharacter(name = "Uchiha Madara", anime = "Naruto Shippuden", powerLevel = "Below Galaxy Level", ability = "Infinite Tsukuyomi, Susanoo", tier = "B"),
            FactionCharacter(name = "Rimuru Tempest", anime = "That Time I Got Reincarnated as a Slime", powerLevel = "Beyond Galaxy Level", ability = "Beelzebuth, Void God Azathoth", tier = "S"),
            FactionCharacter(name = "Roronoa Zoro", anime = "One Piece", powerLevel = "Below Galaxy Level", ability = "King of Hell Three-Sword Style", tier = "C"),
            FactionCharacter(name = "Kageyama Shigeo (Mob)", anime = "Mob Psycho 100", powerLevel = "Below Galaxy Level", ability = "100% Core Psychokinesis", tier = "B"),
            FactionCharacter(name = "Light Yagami", anime = "Death Note", powerLevel = "Below Galaxy Level", ability = "Death Note Notebook Execution", tier = "D")
        )

        _roomState.value = GameRoom(
            roomCode = "SUMI-88",
            players = listOf("Host-Kun"),
            globalRankings = defaultRankings,
            organizations = createPrepopulatedFactions()
        )
    }

    fun navigateTo(screen: GameScreen, clearStack: Boolean = false) {
        if (clearStack) {
            _screenBackstack.clear()
        } else {
            _screenBackstack.push(_activeScreen.value)
        }
        _activeScreen.value = screen
    }

    fun navigateBack() {
        if (_screenBackstack.isNotEmpty()) {
            _activeScreen.value = _screenBackstack.pop()
        }
    }

    /**
     * Create default prepopulated factions for testing and immediate gameplay!
     */
    private fun createPrepopulatedFactions(): List<Organization> {
        val f1Characters = mutableMapOf<String, FactionCharacter>()
        f1Characters[OrgRole.SUPREME_LEADER.name] = FactionCharacter(name = "Sung Jin-Woo", anime = "Solo Leveling", powerLevel = "Beyond Galaxy Level", ability = "Arise!", tier = "S")
        f1Characters[OrgRole.SECOND_IN_COMMAND.name] = FactionCharacter(name = "Satoru Gojo", anime = "Jujutsu Kaisen", powerLevel = "Below Galaxy Level", ability = "Limitless Space Control", tier = "A")
        f1Characters[OrgRole.COMMANDER_ARMY.name] = FactionCharacter(name = "Erwin Smith", anime = "Attack on Titan", powerLevel = "Below Galaxy Level", ability = "Unbreakable Tactical Resolve", tier = "B")
        f1Characters[OrgRole.ENFORCER.name] = FactionCharacter(name = "Escanor", anime = "Seven Deadly Sins", powerLevel = "Below Galaxy Level", ability = "The One: Cruel Sun", tier = "A")
        f1Characters[OrgRole.INTELLIGENCE_CHIEF.name] = FactionCharacter(name = "Lelouch vi Britannia", anime = "Code Geass", powerLevel = "Below Galaxy Level", ability = "Geass Influence", tier = "B")
        f1Characters[OrgRole.SCIENTIST.name] = FactionCharacter(name = "Kisuke Urahara", anime = "Bleach", powerLevel = "Below Galaxy Level", ability = "Benihime & Forbidden Kido", tier = "B")
        f1Characters[OrgRole.EXECUTIONER.name] = FactionCharacter(name = "Ryuk", anime = "Death Note", powerLevel = "Below Galaxy Level", ability = "Reaper Eye Contract", tier = "C")
        f1Characters[OrgRole.HEAD_ASSASSINATION.name] = FactionCharacter(name = "Killua Zoldyck", anime = "Hunter x Hunter", powerLevel = "Below Galaxy Level", ability = "Godspeed Lightning Transmutation", tier = "A")
        f1Characters[OrgRole.RECRUITER.name] = FactionCharacter(name = "Makima", anime = "Chainsaw Man", powerLevel = "Below Galaxy Level", ability = "Absolute Control Contract", tier = "B")
        f1Characters[OrgRole.WILD_CARD.name] = FactionCharacter(name = "Hisoka Morow", anime = "Hunter x Hunter 2", powerLevel = "Below Galaxy Level", ability = "Bungee Gum Elastic Aura", tier = "C")
        f1Characters[OrgRole.WANDERING_DUO_1.name] = FactionCharacter(name = "Roronoa Zoro", anime = "One Piece", powerLevel = "Below Galaxy Level", ability = "Nine Sword Style Ashura", tier = "B")
        f1Characters[OrgRole.WANDERING_DUO_2.name] = FactionCharacter(name = "Uchiha Itachi", anime = "Naruto", powerLevel = "Below Galaxy Level", ability = "Amaterasu & Tsukuyomi", tier = "A")

        val org1 = Organization(
            name = "Shadow Pavilion",
            characters = f1Characters,
            creatorName = "Host-Kun",
            isVerified = true,
            motto = "The Shadows speak: Arise and conquer!"
        )

        val f2Characters = mutableMapOf<String, FactionCharacter>()
        f2Characters[OrgRole.SUPREME_LEADER.name] = FactionCharacter(name = "Rimuru Tempest", anime = "Slime Isekai", powerLevel = "Beyond Galaxy Level", ability = "Predator Absorption, Ultimate Skill", tier = "S")
        f2Characters[OrgRole.SECOND_IN_COMMAND.name] = FactionCharacter(name = "Sosuke Aizen", anime = "Bleach", powerLevel = "Below Galaxy Level", ability = "Hypnotic Illusion", tier = "A")
        f2Characters[OrgRole.COMMANDER_ARMY.name] = FactionCharacter(name = "Madara Uchiha", anime = "Naruto Shippuden", powerLevel = "Below Galaxy Level", ability = "Perfect Susanoo Invasions", tier = "A")
        f2Characters[OrgRole.ENFORCER.name] = FactionCharacter(name = "Ryomen Sukuna", anime = "Jujutsu Kaisen", powerLevel = "Below Galaxy Level", ability = "Malevolent Shrine Slash", tier = "A")
        f2Characters[OrgRole.INTELLIGENCE_CHIEF.name] = FactionCharacter(name = "Shikamaru Nara", anime = "Naruto", powerLevel = "Below Galaxy Level", ability = "Shadow Bind Tactical IQ", tier = "B")
        f2Characters[OrgRole.SCIENTIST.name] = FactionCharacter(name = "Orochimaru", anime = "Boruto", powerLevel = "Below Galaxy Level", ability = "Forbidden Snake Reincarnations", tier = "B")
        f2Characters[OrgRole.EXECUTIONER.name] = FactionCharacter(name = "Yhwach", anime = "Bleach Blood War", powerLevel = "Below Galaxy Level", ability = "The Almighty Auswählen", tier = "A")
        f2Characters[OrgRole.HEAD_ASSASSINATION.name] = FactionCharacter(name = "Kakashi Hatake", anime = "Naruto Classic", powerLevel = "Below Galaxy Level", ability = "Kamui Distortion & Chidori", tier = "B")
        f2Characters[OrgRole.RECRUITER.name] = FactionCharacter(name = "Reigen Arataka", anime = "Mob Psycho", powerLevel = "Below Galaxy Level", ability = "Salt Splash Manipulation", tier = "D")
        f2Characters[OrgRole.WILD_CARD.name] = FactionCharacter(name = "Alucard", anime = "Hellsing Ultimate", powerLevel = "Below Galaxy Level", ability = "Omnipresence Releasing Seals", tier = "A")
        f2Characters[OrgRole.WANDERING_DUO_1.name] = FactionCharacter(name = "Garou", anime = "One Punch Man", powerLevel = "Below Galaxy Level", ability = "Monster Calamity God Fist", tier = "A")
        f2Characters[OrgRole.WANDERING_DUO_2.name] = FactionCharacter(name = "Saitama", anime = "One Punch Man 2", powerLevel = "Below Galaxy Level", ability = "Serious Punch", tier = "S") // Oops, Saitama OPM 2

        val org2 = Organization(
            name = "Ink Dynasty",
            characters = f2Characters,
            creatorName = "SoloLeveler",
            isVerified = true,
            motto = "Fate is woven by our hand, sealed in blood."
        )

        return listOf(org1, org2)
    }

    /**
     * Start a new cloud session as host.
     */
    fun hostCloudRoom(username: String, customRoomCode: String) {
        val cleanName = username.trim().ifEmpty { "Host-Kun" }
        val rawCode = customRoomCode.trim().uppercase().ifEmpty { 
            (1..5).map { ('A'..'Z').random() }.joinToString("")
        }
        val cleanCode = if (rawCode.startsWith("SUMI-")) rawCode else "SUMI-$rawCode"
        _currentUsername.value = cleanName
        _isLobbyConnecting.value = true

        viewModelScope.launch {
            val existing = RoomSyncClient.fetchRoomState(_serverUrl.value, cleanCode)
            val initialRoom = if (existing != null) {
                val updatedPlayers = existing.players.toMutableList()
                if (!updatedPlayers.contains(cleanName)) updatedPlayers.add(cleanName)
                existing.copy(players = updatedPlayers)
            } else {
                GameRoom(
                    roomCode = cleanCode,
                    players = listOf(cleanName, "GokuStan", "ShinobiSheng", "LoreSlayer"),
                    organizations = createPrepopulatedFactions(),
                    chatMessages = listOf(
                        ChatMessage(sender = "System", message = "⚔️ Faction Chamber Hosted under Cloud Scroll $cleanCode by $cleanName ⚔️", isSystem = true),
                        ChatMessage(sender = "Ancient Ink Sage", message = "Greetings, $cleanName. Your parlor lobby is open. Let other summoners bind to code '$cleanCode'.", isSage = true)
                    )
                )
            }

            _roomState.value = initialRoom
            _isCloudSyncActive.value = true
            
            RoomSyncClient.uploadRoomState(_serverUrl.value, cleanCode, initialRoom)
            _isLobbyConnecting.value = false
            
            startCloudPollingLoop()
            navigateTo(GameScreen.FACTIONS, clearStack = true)
        }
    }

    /**
     * Join an existing cloud room.
     */
    fun joinCloudRoom(username: String, roomCode: String, onFail: (String) -> Unit) {
        val cleanName = username.trim().ifEmpty { "Wanderer" }
        val cleanCode = roomCode.trim().uppercase()
        if (cleanCode.isEmpty()) {
            onFail("Please enter a valid room code!")
            return
        }
        _currentUsername.value = cleanName
        _isLobbyConnecting.value = true

        viewModelScope.launch {
            val remoteRoom = RoomSyncClient.fetchRoomState(_serverUrl.value, cleanCode)
            if (remoteRoom == null) {
                _isLobbyConnecting.value = false
                onFail("Celestial Scroll '$cleanCode' could not be found with this server. Start a host lobby instead!")
                return@launch
            }

            val updatedPlayers = remoteRoom.players.toMutableList()
            if (!updatedPlayers.contains(cleanName)) {
                updatedPlayers.add(cleanName)
            }

            val chatMsgs = remoteRoom.chatMessages.toMutableList()
            chatMsgs.add(ChatMessage(sender = "System", message = "⚔️ Player '$cleanName' stepped into the chamber ⚔️", isSystem = true))

            val updatedRoom = remoteRoom.copy(
                players = updatedPlayers,
                chatMessages = chatMsgs
            )

            _roomState.value = updatedRoom
            _isCloudSyncActive.value = true

            RoomSyncClient.uploadRoomState(_serverUrl.value, cleanCode, updatedRoom)
            _isLobbyConnecting.value = false

            startCloudPollingLoop()
            navigateTo(GameScreen.FACTIONS, clearStack = true)
        }
    }

    /**
     * Set the player's profile and join room (backwards-compatible local fallback wrapper)
     */
    fun setupPlayer(username: String, roomCode: String) {
        val cleanCode = roomCode.trim().uppercase().ifEmpty { "SUMI-88" }
        hostCloudRoom(username, cleanCode)
    }

    /**
     * Background Polling Loop for shared Cloud Rooms
     */
    private fun startCloudPollingLoop() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (_isCloudSyncActive.value) {
                delay(3000)
                val currentRoom = _roomState.value
                val fetched = RoomSyncClient.fetchRoomState(_serverUrl.value, currentRoom.roomCode)
                if (fetched != null) {
                    mergePolledRoom(fetched)
                }
            }
        }
    }

    private fun mergePolledRoom(cloudRoom: GameRoom) {
        val myName = _currentUsername.value
        val localRoom = _roomState.value

        // Keep local edits to our own roster safe, merge in everyone else's
        val localMyOrg = localRoom.organizations.firstOrNull { it.creatorName == myName }
        val mergedOrgs = cloudRoom.organizations.map { cloudOrg ->
            if (cloudOrg.creatorName == myName && localMyOrg != null) {
                localMyOrg
            } else {
                cloudOrg
            }
        }.toMutableList()

        if (localMyOrg != null && mergedOrgs.none { it.creatorName == myName }) {
            mergedOrgs.add(localMyOrg)
        }

        // Keep local message creation from disappearing by sorting or appending, but simple sync is fine since we push instantly.
        _roomState.value = localRoom.copy(
            players = cloudRoom.players,
            organizations = mergedOrgs,
            chatMessages = cloudRoom.chatMessages,
            activeDebate = cloudRoom.activeDebate,
            activeChallenger = cloudRoom.activeChallenger,
            globalRankings = cloudRoom.globalRankings
        )
    }

    private fun pushRoomStateToCloud() {
        if (!_isCloudSyncActive.value) return
        val current = _roomState.value
        viewModelScope.launch {
            RoomSyncClient.uploadRoomState(_serverUrl.value, current.roomCode, current)
        }
    }

    /**
     * Set a character from our crew as the active challenger in the lobby.
     */
    fun postClashChallenger(character: FactionCharacter, orgName: String, creatorName: String) {
        val candidate = ClashCandidate(
            character = character,
            orgName = orgName,
            creatorName = creatorName
        )
        _roomState.value = _roomState.value.copy(activeChallenger = candidate)
        pushRoomStateToCloud()
    }

    /**
     * Remove the active challenger from the lobby.
     */
    fun cancelClashChallenger() {
        _roomState.value = _roomState.value.copy(activeChallenger = null)
        pushRoomStateToCloud()
    }

    /**
     * Duel against the active challenger using one of our characters.
     */
    fun resolveChallengeWithFighter(rivalChar: FactionCharacter, rivalOrgName: String) {
        val challenger = _roomState.value.activeChallenger ?: return
        
        // Setup direct head-to-head match between challenger and rival
        queueMatchup(
            char1 = challenger.character,
            org1Name = challenger.orgName,
            char2 = rivalChar,
            org2Name = rivalOrgName
        )
        
        // Clear active challenger slot so someone else can post later
        _roomState.value = _roomState.value.copy(activeChallenger = null)
        pushRoomStateToCloud()
    }

    /**
     * Create a completely blank organization for a player
     */
    fun draftMyOrganization(factionName: String) {
        val cleanFaction = factionName.trim().ifEmpty { "${_currentUsername.value}'s Citadel" }
        val emptyCharacters = mutableMapOf<String, FactionCharacter>()
        OrgRole.values().forEach { role ->
            emptyCharacters[role.name] = FactionCharacter()
        }

        val myOrg = Organization(
            name = cleanFaction,
            characters = emptyCharacters,
            creatorName = _currentUsername.value,
            isVerified = false,
            motto = "Seeking universal dominion..."
        )

        val updatedOrgs = _roomState.value.organizations.toMutableList()
        // Remove old org of same user if any
        updatedOrgs.removeAll { it.creatorName == _currentUsername.value }
        updatedOrgs.add(myOrg)

        _roomState.value = _roomState.value.copy(organizations = updatedOrgs)
        _selectedOrgIndex.value = updatedOrgs.indexOf(myOrg)
        pushRoomStateToCloud()

        navigateTo(GameScreen.FACTION_BUILDER)
    }

    fun selectOrg(index: Int) {
        _selectedOrgIndex.value = index
    }

    /**
     * Edit a character card inside an organization
     */
    fun saveCharacterInSlot(roleName: String, charName: String, animeName: String, isBeyondGalaxy: Boolean, abilityDesc: String) {
        val currentOrgs = _roomState.value.organizations.toMutableList()
        val currentOrgIndex = _selectedOrgIndex.value
        if (currentOrgIndex < 0 || currentOrgIndex >= currentOrgs.size) return

        val org = currentOrgs[currentOrgIndex]
        val updatedCharacters = org.characters.toMutableMap()

        val pLimit = if (isBeyondGalaxy) "Beyond Galaxy Level" else "Below Galaxy Level"
        val updatedChar = FactionCharacter(
            name = charName.trim(),
            anime = animeName.trim(),
            powerLevel = pLimit,
            ability = abilityDesc.trim()
        )

        updatedCharacters[roleName] = updatedChar

        val updatedOrg = org.copy(
            characters = updatedCharacters,
            isVerified = false // Needs verification seal again!
        )

        currentOrgs[currentOrgIndex] = updatedOrg
        _roomState.value = _roomState.value.copy(organizations = currentOrgs)
        pushRoomStateToCloud()
    }

    /**
     * Stamping standard calligraphy Verification on draft
     */
    fun verifyOrganization() {
        val currentOrgs = _roomState.value.organizations.toMutableList()
        val currentOrgIndex = _selectedOrgIndex.value
        if (currentOrgIndex < 0 || currentOrgIndex >= currentOrgs.size) return

        val org = currentOrgs[currentOrgIndex]
        val errors = org.validate()

        val systemMessages = _roomState.value.chatMessages.toMutableList()

        if (errors.isNotEmpty()) {
            systemMessages.add(ChatMessage(
                sender = "System Seal",
                message = "🔴 Refusal of Stamp for '${org.name}':\n" + errors.joinToString("\n• "),
                isSystem = true
            ))
            _roomState.value = _roomState.value.copy(chatMessages = systemMessages)
            pushRoomStateToCloud()
            return
        }

        // Generate a beautiful Sumi-e motto for them using Gemini!
        viewModelScope.launch {
            _isQueryingSage.value = true
            val prompt = "Create a spectacular, legendary 1-sentence motto in English for an anime faction called '${org.name}' led by supreme leader '${org.characters[OrgRole.SUPREME_LEADER.name]?.name}'. Keep it highly poetic, corresponding to ink wash and chinese/korean calligraphy aesthetics."
            val motto = GeminiClient.querySage(prompt, systemPrompt = "You are the Calligraphy Master of the Fictional Multiverse.")
            
            val finalizedOrg = org.copy(
                isVerified = true,
                motto = motto
            )
            
            val finalOrgs = _roomState.value.organizations.toMutableList()
            finalOrgs[currentOrgIndex] = finalizedOrg

            val updatedRankings = _roomState.value.globalRankings.toMutableList()
            // Add any newly drafted characters to global rankings if not there
            finalizedOrg.characters.values.forEach { char ->
                if (!char.isEmpty && updatedRankings.none { it.name.lowercase() == char.name.lowercase() }) {
                    updatedRankings.add(char)
                }
            }

            systemMessages.add(ChatMessage(
                sender = "Ancient Ink Sage",
                message = "🏯 Faction verified: '${finalizedOrg.name}' has been stamped with the Cinnabar Seal!\n📜 Motto: \"$motto\"",
                isSage = true
            ))

            _roomState.value = _roomState.value.copy(
                organizations = finalOrgs,
                chatMessages = systemMessages,
                globalRankings = updatedRankings
            )
            pushRoomStateToCloud()
            _isQueryingSage.value = false
        }
    }

    /**
     * Chat System message posting
     */
    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return

        val updatedMessages = _roomState.value.chatMessages.toMutableList()
        val userMsg = ChatMessage(sender = _currentUsername.value, message = text.trim())
        updatedMessages.add(userMsg)

        _roomState.value = _roomState.value.copy(chatMessages = updatedMessages)
        pushRoomStateToCloud()

        // Logic 1: Mentioned "sage" or "referee" or clicked "Wisdom"
        if (text.lowercase().contains("sage") || text.lowercase().contains("referee") || text.lowercase().contains("judge")) {
            triggerSageResponse(text)
        } else {
            // Randomly trigger an AI player to talk back to create a full live multiplayer feel!
            triggerAiDiscussion(text)
        }
    }

    private fun triggerSageResponse(triggerMsg: String) {
        viewModelScope.launch {
            _isQueryingSage.value = true
            val chatHistoryText = _roomState.value.chatMessages.takeLast(5)
                .joinToString("\n") { "${it.sender}: ${it.message}" }

            val prompt = """
                The players are chatting and discussing power-scaling in 'Ink & Fate: Faction Duels'.
                Here is the latest chatter:
                $chatHistoryText
                
                Respond in character as the legendary 'Ancient Ink Sage', a wise, strict, but poetic Chinese/Korean calligraphy sumi-e grandmaster who resolves anime/manhwa debates with sharp lore arguments and philosophical insights. Speak in English, keep it under 100 words, and give clear tactical judgments.
            """.trimIndent()

            val responseText = GeminiClient.querySage(prompt, systemPrompt = "You are the wise Ancient Ink Sage, a calligraphy-style anime debate referee.")
            
            val updatedMessages = _roomState.value.chatMessages.toMutableList()
            updatedMessages.add(ChatMessage(sender = "Ancient Ink Sage", message = responseText, isSage = true))
            
            _roomState.value = _roomState.value.copy(chatMessages = updatedMessages)
            pushRoomStateToCloud()
            _isQueryingSage.value = false
        }
    }

    private fun triggerAiDiscussion(triggerMsg: String) {
        viewModelScope.launch {
            delay(1500) // Slight delay to feel like typing
            val aiDebaters = listOf("GokuStan", "ShinobiSheng", "LoreSlayer")
            val selectedAi = aiDebaters.random()
            
            val prompt = """
                You are a passionate anime fan and power-scaler playing 'Ink & Fate' under the username '$selectedAi'.
                The host said: "$triggerMsg"
                Give a brief, witty, passionate 1-sentence response, maybe arguing about who's stronger or expressing hype about their layout! Keep it fun and direct, like a friend text chat.
            """.trimIndent()

            val aiMessage = GeminiClient.querySage(prompt, systemPrompt = "You are a witty, friendly anime power-scaling debate friend in a lobby chat room.")
            
            val updatedMessages = _roomState.value.chatMessages.toMutableList()
            updatedMessages.add(ChatMessage(sender = selectedAi, message = aiMessage))
            _roomState.value = _roomState.value.copy(chatMessages = updatedMessages)
            pushRoomStateToCloud()
        }
    }

    /**
     * Set up a head-to-head match inside the Debate Arena
     */
    fun queueMatchup(char1: FactionCharacter, org1Name: String, char2: FactionCharacter, org2Name: String) {
        val debate = DebatePair(
            char1 = char1,
            char1Org = org1Name,
            char2 = char2,
            char2Org = org2Name
        )
        _roomState.value = _roomState.value.copy(activeDebate = debate)
        pushRoomStateToCloud()
        navigateTo(GameScreen.ARENA)

        // Post notice in chat
        val msgs = _roomState.value.chatMessages.toMutableList()
        msgs.add(ChatMessage(
            sender = "System Gate",
            message = "🏮 ARENA CLASH STARTED! 🏮\n⚔️ [${org1Name}] ${char1.name} vs [${org2Name}] ${char2.name}\nTap the meters in the scroll to cast power-scaling votes!",
            isSystem = true
        ))
        _roomState.value = _roomState.value.copy(chatMessages = msgs)
        pushRoomStateToCloud()

        // Trigger AI peer comments about this battle!
        viewModelScope.launch {
            delay(2000)
            val aiParticipants = listOf("GokuStan", "ShinobiSheng", "LoreSlayer")
            val speaker = aiParticipants.random()
            val aiPrompt = "Provide a very brief 1-sentence passionate argument highlighting who would win between '${char1.name}' (${char1.anime}) and '${char2.name}' (${char2.anime}) from a power-scaling perspective. Write it as '$speaker' chatting in a game."
            val comment = GeminiClient.querySage(aiPrompt, systemPrompt = "You are an enthusiastic anime debater.")
            
            val msgsUpdated = _roomState.value.chatMessages.toMutableList()
            msgsUpdated.add(ChatMessage(sender = speaker, message = comment))
            _roomState.value = _roomState.value.copy(chatMessages = msgsUpdated)
            pushRoomStateToCloud()
        }
    }

    /**
     * Tap duel voting
     */
    fun voteForFighter(fighterIndex: Int) {
        val debate = _roomState.value.activeDebate ?: return
        val currentVoters = debate.voters.toMutableSet()
        
        // Allow multiple taps from the same user to represent the chaotic tapping excitement of party games!
        val updatedDebate = if (fighterIndex == 1) {
            debate.copy(
                votesChar1 = debate.votesChar1 + 1,
                voters = currentVoters.apply { add(_currentUsername.value) }
            )
        } else {
            debate.copy(
                votesChar2 = debate.votesChar2 + 1,
                voters = currentVoters.apply { add(_currentUsername.value) }
            )
        }

        _roomState.value = _roomState.value.copy(activeDebate = updatedDebate)
        pushRoomStateToCloud()
    }

    /**
     * AI Votes periodically to make the arena feel alive to a solo player!
     */
    fun triggerAiArenaVotes() {
        viewModelScope.launch {
            repeat(5) {
                delay(3000)
                val debate = _roomState.value.activeDebate ?: return@launch
                // Randomly add vote
                val target = if (Math.random() > 0.5) 1 else 2
                val currentVoters = debate.voters.toMutableSet()
                val aiName = listOf("GokuStan", "ShinobiSheng", "LoreSlayer").random()
                currentVoters.add(aiName)
                
                val updatedDebate = if (target == 1) {
                    debate.copy(votesChar1 = debate.votesChar1 + 1, voters = currentVoters)
                } else {
                    debate.copy(votesChar2 = debate.votesChar2 + 1, voters = currentVoters)
                }
                _roomState.value = _roomState.value.copy(activeDebate = updatedDebate)
                pushRoomStateToCloud()
            }
        }
    }

    /**
     * Settle Matchup using Gemini Wisdom
     */
    fun askSageVerdict() {
        val debate = _roomState.value.activeDebate ?: return
        if (_isQueryingSage.value) return

        viewModelScope.launch {
            _isQueryingSage.value = true
            
            val prompt = """
                Evaluate a fictional matchup duel between:
                Fighter 1: ${debate.char1.name} from anime/manga '${debate.char1.anime}'. Power Limit Class: ${debate.char1.powerLevel}. Main Power: ${debate.char1.ability}. Assigned to Organization Strategy Role: '${debate.char1Org}'.
                Fighter 2: ${debate.char2.name} from anime/manga '${debate.char2.anime}'. Power Limit Class: ${debate.char2.powerLevel}. Main Power: ${debate.char2.ability}. Assigned to Organization Strategy Role: '${debate.char2Org}'.
                
                The live player votes are: ${debate.char1.name} got ${debate.votesChar1} votes. ${debate.char2.name} got ${debate.votesChar2} votes.
                
                Write a legendary, engaging 150-word calligraphic scroll commentary as the 'Ancient Ink Sage'. Analyze their abilities, state specific anime lore interactions, declare a solid winner, and explain the judgment. Speak in English with magnificent calligraphy metaphors. 
            """.trimIndent()

            val verdictText = GeminiClient.querySage(prompt, systemPrompt = "You are the wise Ancient Ink Sage, master of combat lore and fine brush calligraphy.")
            
            // Determine winner based on votes or AI text
            val winnerNameText = if (debate.votesChar1 >= debate.votesChar2) debate.char1.name else debate.char2.name
            val winnerId = if (debate.votesChar1 >= debate.votesChar2) debate.char1.id else debate.char2.id

            val updatedDebate = debate.copy(
                sageVerdict = verdictText,
                winningCharId = winnerId
            )

            val systemMessages = _roomState.value.chatMessages.toMutableList()
            systemMessages.add(ChatMessage(
                sender = "Ancient Ink Sage",
                message = "📜 [DIVINE ASCENSION VERDICT]\n$verdictText",
                isSage = true
            ))

            // Update user ranking placements based on this fight!
            val updatedRankings = _roomState.value.globalRankings.map { char ->
                if (char.id == winnerId) {
                    // Ascend character tier if they win!
                    val nextTier = when (char.tier) {
                        "D" -> "C"
                        "C" -> "B"
                        "B" -> "A"
                        "A" -> "S"
                        else -> "S"
                    }
                    char.copy(tier = nextTier, votes = char.votes + 25)
                } else if (char.id == (if (winnerId == debate.char1.id) debate.char2.id else debate.char1.id)) {
                    char.copy(votes = char.votes + 5) // Consolation points
                } else {
                    char
                }
            }

            _roomState.value = _roomState.value.copy(
                activeDebate = updatedDebate,
                chatMessages = systemMessages,
                globalRankings = updatedRankings
            )
            pushRoomStateToCloud()
            _isQueryingSage.value = false
        }
    }

    /**
     * Add any custom character to the rankings directly!
     */
    fun addCharacterToRankings(name: String, anime: String, powerLevel: String, ability: String, tier: String) {
        if (name.trim().isEmpty()) return
        val newChar = FactionCharacter(
            name = name.trim(),
            anime = anime.trim(),
            powerLevel = powerLevel,
            ability = ability,
            tier = tier,
            votes = 10
        )
        val updatedRankings = _roomState.value.globalRankings.toMutableList()
        updatedRankings.add(newChar)
        _roomState.value = _roomState.value.copy(globalRankings = updatedRankings)
        pushRoomStateToCloud()
    }

    /**
     * Reset the active arena duel
     */
    fun clearMatchup() {
        _roomState.value = _roomState.value.copy(activeDebate = null)
        pushRoomStateToCloud()
        navigateTo(GameScreen.FACTIONS)
    }
}
