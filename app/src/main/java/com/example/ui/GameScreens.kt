package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InkFateApp(viewModel: GameViewModel) {
    val activeScreen by viewModel.activeScreen.collectAsState()
    val roomState by viewModel.roomState.collectAsState()
    val currentUsername by viewModel.currentUsername.collectAsState()

    MyApplicationTheme {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            containerColor = Color(0xFF050505)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .drawSumiSplatters(color = Color.White, count = 6)
            ) {
                // Background Calligraphy Watermark Elements (Static Decorations)
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = "影",
                        color = Color.White.copy(alpha = 0.04f),
                        fontSize = 220.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 30.dp, y = (-20).dp)
                    )
                    Text(
                        text = "軍",
                        color = Color.White.copy(alpha = 0.035f),
                        fontSize = 200.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = (-20).dp, y = 40.dp)
                    )
                }

                Crossfade(targetState = activeScreen, label = "ScreenTransition") { screen ->
                    when (screen) {
                        GameViewModel.GameScreen.LAUNCH -> LaunchScreen(viewModel)
                        GameViewModel.GameScreen.FACTIONS -> FactionsScreen(viewModel)
                        GameViewModel.GameScreen.FACTION_BUILDER -> FactionBuilderScreen(viewModel)
                        GameViewModel.GameScreen.CHAT_LOBBY -> ChatLobbyScreen(viewModel)
                        GameViewModel.GameScreen.ARENA -> ArenaScreen(viewModel)
                        GameViewModel.GameScreen.RANKINGS -> RankingsScreen(viewModel)
                        GameViewModel.GameScreen.RULES -> RulesScreen(viewModel)
                        else -> LaunchScreen(viewModel)
                    }
                }
            }
        }
    }
}

// ==========================================
// 1. LAUNCH SCREEN
// ==========================================
@Composable
fun LaunchScreen(viewModel: GameViewModel) {
    var nameInput by remember { mutableStateOf("") }
    var roomInput by remember { mutableStateOf("SUMI-88") }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        // Oriental style header circle (yin yang motif or calligraphy stamp glow)
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(CinnabarRed.copy(alpha = 0.15f), CircleShape)
                .border(2.dp, CinnabarRed, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "墨",
                color = CinnabarRed,
                fontSize = 54.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "INK & FATE",
            color = ImperialGold,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 4.sp,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center
        )

        Text(
            text = "FACTION DUELS",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 6.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))
        SumoBrushDivider(modifier = Modifier.padding(horizontal = 40.dp))

        Spacer(modifier = Modifier.height(30.dp))

        var errorMessage by remember { mutableStateOf("") }
        val isConnecting by viewModel.isLobbyConnecting.collectAsState()
        val serverUrl by viewModel.serverUrl.collectAsState()

        SumiScrollCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = CinnabarRed.copy(alpha = 0.6f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SUMI CO-OP PORTAL",
                        color = CinnabarRed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = "ENTER MULTIPLAYER ARENA",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Serif
                    )
                }

                Text(
                    text = "Sync across devices over the cloud! Prepare your 12-man roster and challenge other summoners in synchronized lobby duels.",
                    color = TextSecondaryDark,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )

                if (errorMessage.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CinnabarRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .border(1.dp, CinnabarRed, RoundedCornerShape(4.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = errorMessage,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { 
                        nameInput = it
                        errorMessage = ""
                    },
                    label = { Text("Your Calligraphic Moniker") },
                    placeholder = { Text("e.g. RoninSheng", color = Color.Gray) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = CinnabarRed,
                        unfocusedLabelColor = TextSecondaryDark,
                        focusedIndicatorColor = CinnabarRed,
                        unfocusedIndicatorColor = BrushGrey
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input")
                )

                OutlinedTextField(
                    value = roomInput,
                    onValueChange = { 
                        roomInput = it
                        errorMessage = ""
                    },
                    label = { Text("Sumi Room Code") },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = CinnabarRed,
                        unfocusedLabelColor = TextSecondaryDark,
                        focusedIndicatorColor = CinnabarRed,
                        unfocusedIndicatorColor = BrushGrey
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_code_input")
                )

                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = { 
                        viewModel.updateServerUrl(it)
                        errorMessage = ""
                    },
                    label = { Text("Celestial Server URL (Host/Domain)") },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = CinnabarRed,
                        unfocusedLabelColor = TextSecondaryDark,
                        focusedIndicatorColor = CinnabarRed,
                        unfocusedIndicatorColor = BrushGrey
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("server_url_input")
                )

                Text(
                    text = "💡 Uses dynamic cloud syncing. For 100% free offline multiplayer, host the provided server.js on Render or locally (e.g., http://192.168.1.15:3000) and enter its URL here!",
                    color = ImperialGold.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    fontStyle = FontStyle.Italic,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )

                if (isConnecting) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(color = CinnabarRed, modifier = Modifier.size(32.dp))
                        Text(
                            text = "Unrolling Cloud Celestial Scroll...",
                            color = ImperialGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            fontFamily = FontFamily.Serif
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.hostCloudRoom(nameInput, roomInput)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("host_room_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = InkCharcoal),
                            border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.8f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Host Room",
                                color = ImperialGold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                        }

                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.joinCloudRoom(nameInput, roomInput) { err ->
                                    errorMessage = err
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("join_room_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CinnabarRed),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Join Room",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = "Ancient Ink Sage: \"The brush is sharper than the galaxy-slaying sword. Weigh your fighters wisely.\"",
            color = CinnabarRed.copy(alpha = 0.8f),
            fontSize = 12.sp,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Serif,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
    }
}

// ==========================================
// 2. FACTIONS GENERAL DASHBOARD
// ==========================================
@Composable
fun FactionsScreen(viewModel: GameViewModel) {
    val roomState by viewModel.roomState.collectAsState()
    val selectedIndex by viewModel.selectedOrgIndex.collectAsState()
    val username by viewModel.currentUsername.collectAsState()
    var factionDraftName by remember { mutableStateOf("") }
    var showDraftDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Grand pavilion bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ROOM: ${roomState.roomCode.uppercase()} | SCALLERS: ${roomState.players.size}",
                    color = CinnabarRed,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
                Text(
                    text = "GRAND PAVILION",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontFamily = FontFamily.Serif,
                    letterSpacing = (-0.5).sp
                )
            }
            
            // Lobby Chat mini button with counter stamp
            IconButton(
                onClick = { viewModel.navigateTo(GameViewModel.GameScreen.CHAT_LOBBY) },
                modifier = Modifier
                    .background(CinnabarRed.copy(alpha = 0.15f), CircleShape)
                    .border(1.dp, CinnabarRed, CircleShape)
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Default.Forum,
                        contentDescription = "Chat Lobby",
                        tint = CinnabarRed
                    )
                    // Unused badge marker
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(ImperialGold, CircleShape)
                            .align(Alignment.TopEnd)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        SumoBrushDivider()
        Spacer(modifier = Modifier.height(14.dp))

        // Actions hub scroll
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ActionButton(
                title = "12-Slot Draft",
                icon = Icons.Default.AddModerator,
                onClick = { showDraftDialog = true }
            )
            ActionButton(
                title = "Arena",
                icon = Icons.Default.Gavel,
                onClick = { viewModel.navigateTo(GameViewModel.GameScreen.ARENA) }
            )
            ActionButton(
                title = "Rankings",
                icon = Icons.Default.FormatListNumbered,
                onClick = { viewModel.navigateTo(GameViewModel.GameScreen.RANKINGS) }
            )
            ActionButton(
                title = "Sumi Rules",
                icon = Icons.Default.Rule,
                onClick = { viewModel.navigateTo(GameViewModel.GameScreen.RULES) }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "REGISTERED FACTIONS",
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        if (roomState.organizations.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, BrushGrey.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "No faction",
                        tint = BrushGrey,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Factions Formed Yet",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Draft your fictional legion with anime legends to clash on the scoreboard.",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(roomState.organizations) { index, org ->
                    FactionCard(
                        org = org,
                        isSelected = index == selectedIndex,
                        onClick = {
                            viewModel.selectOrg(index)
                            viewModel.navigateTo(GameViewModel.GameScreen.FACTION_BUILDER)
                        }
                    )
                }
            }
        }
    }

    if (showDraftDialog) {
        AlertDialog(
            onDismissRequest = { showDraftDialog = false },
            containerColor = CardBackground,
            title = {
                Text(
                    "CONSTRUCT NEW FACTION",
                    color = CinnabarRed,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Set an influential name for your organization. You will then summon 12 fictional beings from different lineages under the Golden Rule restrictions.",
                        fontSize = 12.sp,
                        color = TextSecondaryDark
                    )
                    OutlinedTextField(
                        value = factionDraftName,
                        onValueChange = { factionDraftName = it },
                        label = { Text("Name of the Organization") },
                        placeholder = { Text("e.g. Gotei 13", color = Color.Gray) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = CinnabarRed,
                            unfocusedLabelColor = TextSecondaryDark,
                            focusedIndicatorColor = CinnabarRed
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDraftDialog = false
                        viewModel.draftMyOrganization(factionDraftName)
                        factionDraftName = ""
                    }
                ) {
                    Text("Summon Board", color = CinnabarRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDraftDialog = false }) {
                    Text("Discard", color = TextSecondaryDark)
                }
            }
        )
    }
}

@Composable
fun ActionButton(title: String, icon: ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(InkCharcoal, RoundedCornerShape(6.dp))
            .border(1.dp, ImperialGold.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = ImperialGold, modifier = Modifier.size(16.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
        }
    }
}

@Composable
fun FactionCard(org: Organization, isSelected: Boolean, onClick: () -> Unit) {
    val filledCount = org.characters.values.count { !it.isEmpty }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) InkCharcoal else InkCharcoal.copy(alpha = 0.5f))
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) CinnabarRed else BrushGrey.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Emblem seal stamp on left
            CinnabarSeal(
                text = if (org.name.isNotEmpty()) org.name.take(1) else "墨",
                size = 40.dp
            )

            // Content in middle
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = org.name.ifEmpty { "Unnamed Faction" },
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    if (org.isVerified) {
                        Box(
                            modifier = Modifier
                                .background(CinnabarRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .border(1.dp, CinnabarRed, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("合 Verified", color = CinnabarRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text(
                    text = "Woven by: ${org.creatorName}",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )

                if (org.motto.isNotEmpty()) {
                    Text(
                        text = "\"${org.motto}\"",
                        color = ImperialGold,
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        modifier = Modifier.padding(top = 6.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 2-row grid of character summaries to look highly complete and informative
                Text(
                    text = "Lineup: $filledCount / 12 summon spots sealed.",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Arrow on right
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Edit",
                tint = ImperialGold,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .size(24.dp)
            )
        }
    }
}

// ==========================================
// 3. FACTION BUILDER (12 SLOT SCROLL)
// ==========================================
@Composable
fun FactionBuilderScreen(viewModel: GameViewModel) {
    val roomState by viewModel.roomState.collectAsState()
    val selectedIndex by viewModel.selectedOrgIndex.collectAsState()
    val username by viewModel.currentUsername.collectAsState()
    val isQuerying by viewModel.isQueryingSage.collectAsState()
    val scope = rememberCoroutineScope()

    if (selectedIndex < 0 || selectedIndex >= roomState.organizations.size) {
        viewModel.navigateTo(GameViewModel.GameScreen.FACTIONS)
        return
    }

    val org = roomState.organizations[selectedIndex]

    var activeEditingRole by remember { mutableStateOf<OrgRole?>(null) }
    var currentEditingCharName by remember { mutableStateOf("") }
    var currentEditingAnime by remember { mutableStateOf("") }
    var currentEditingBeyondGalaxy by remember { mutableStateOf(false) }
    var currentEditingAbility by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.navigateTo(GameViewModel.GameScreen.FACTIONS) }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = ImperialGold)
                }
                Column {
                    Text(
                        text = "DRAFT SCROLL FOR ${org.creatorName.uppercase()}",
                        color = CinnabarRed,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = org.name,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = (-0.5).sp
                    )
                }
            }

            // Verification stamping control
            if (isQuerying) {
                CircularProgressIndicator(color = CinnabarRed, modifier = Modifier.size(24.dp))
            } else {
                Button(
                    onClick = { viewModel.verifyOrganization() },
                    colors = ButtonDefaults.buttonColors(containerColor = CinnabarRed),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Apply Stamp", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        SumoBrushDivider()
        Spacer(modifier = Modifier.height(12.dp))

        if (org.motto.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CinnabarRed.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                    .border(0.5.dp, CinnabarRed.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = "📜 Divine Motto: \"${org.motto}\"",
                    color = ImperialGold,
                    fontSize = 11.sp,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Real-time Cloud Challenge Banner
        val activeChallenger = roomState.activeChallenger
        if (activeChallenger != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp, horizontal = 2.dp)
                    .background(ImperialGold.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                    .border(1.dp, ImperialGold.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🏮 LOBBY CHALLENGE STANDING 🏮",
                            color = ImperialGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (activeChallenger.creatorName == username) {
                                "Your '${activeChallenger.character.name}' (${activeChallenger.character.anime}) has challenged the lobby! Waiting for a rival selection..."
                            } else {
                                "'${activeChallenger.creatorName}' has challenged with '${activeChallenger.character.name}' (${activeChallenger.character.anime}) in [${activeChallenger.orgName}]. Select one of your fighters below to clash!"
                            },
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Serif,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    if (activeChallenger.creatorName == username) {
                        IconButton(
                            onClick = { viewModel.cancelClashChallenger() },
                            modifier = Modifier
                                .size(28.dp)
                                .background(CinnabarRed.copy(alpha = 0.15f), CircleShape)
                                .border(1.dp, CinnabarRed, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancel Challenge",
                                tint = CinnabarRed,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Scrollable positions lists
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(OrgRole.values()) { role ->
                val character = org.characters[role.name] ?: FactionCharacter()
                RoleDraftCard(
                    role = role,
                    character = character,
                    onEdit = {
                        activeEditingRole = role
                        currentEditingCharName = character.name
                        currentEditingAnime = character.anime
                        currentEditingBeyondGalaxy = character.powerLevel == "Beyond Galaxy Level"
                        currentEditingAbility = character.ability
                    },
                    onClashSelector = {
                        if (!character.isEmpty) {
                            val currentChallenger = roomState.activeChallenger
                            if (currentChallenger == null) {
                                // Post new challenge
                                viewModel.postClashChallenger(character, org.name, org.creatorName)
                            } else if (currentChallenger.character.id == character.id) {
                                // Cancel if clicked on the same character we posted
                                viewModel.cancelClashChallenger()
                            } else if (currentChallenger.creatorName == username) {
                                // Switch our own active challenger to this character
                                viewModel.postClashChallenger(character, org.name, org.creatorName)
                            } else {
                                // Duel against other player's challenger!
                                viewModel.resolveChallengeWithFighter(character, org.name)
                            }
                        }
                    },
                    isClashQueued = activeChallenger?.character?.id == character.id
                )
            }
        }
    }

    // Compose Character Dialog
    if (activeEditingRole != null) {
        val role = activeEditingRole!!
        AlertDialog(
            onDismissRequest = { activeEditingRole = null },
            containerColor = CardBackground,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(role.icon, fontSize = 24.sp)
                    Text(
                        role.title,
                        color = Color.White,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 20.sp
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(role.desc, color = TextSecondaryDark, fontSize = 11.sp, lineHeight = 14.sp)
                    HorizontalDivider(color = BrushGrey.copy(alpha = 0.2f))

                    OutlinedTextField(
                        value = currentEditingCharName,
                        onValueChange = { currentEditingCharName = it },
                        label = { Text("Character Name") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = CinnabarRed, unfocusedLabelColor = TextSecondaryDark,
                            focusedIndicatorColor = CinnabarRed
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("char_name_input")
                    )

                    OutlinedTextField(
                        value = currentEditingAnime,
                        onValueChange = { currentEditingAnime = it },
                        label = { Text("Source Anime / Manhwa") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = CinnabarRed, unfocusedLabelColor = TextSecondaryDark,
                            focusedIndicatorColor = CinnabarRed
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("char_anime_input")
                    )

                    // Rule check switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Beyond Galaxy Power Range", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Allowed ONLY for Supreme Leader. Breaks stamp verification if toggled for secondary roles.",
                                color = TextSecondaryDark,
                                fontSize = 9.sp,
                                lineHeight = 11.sp
                            )
                        }
                        Switch(
                            checked = currentEditingBeyondGalaxy,
                            onCheckedChange = { currentEditingBeyondGalaxy = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = CinnabarRed,
                                uncheckedThumbColor = BrushGrey,
                                uncheckedTrackColor = RicePaperDarkItem
                            )
                        )
                    }

                    OutlinedTextField(
                        value = currentEditingAbility,
                        onValueChange = { currentEditingAbility = it },
                        label = { Text("Primary Ability / Technique") },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = CinnabarRed, unfocusedLabelColor = TextSecondaryDark,
                            focusedIndicatorColor = CinnabarRed
                        ),
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("char_ability_input")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.saveCharacterInSlot(
                            roleName = role.name,
                            charName = currentEditingCharName,
                            animeName = currentEditingAnime,
                            isBeyondGalaxy = currentEditingBeyondGalaxy,
                            abilityDesc = currentEditingAbility
                        )
                        activeEditingRole = null
                    }
                ) {
                    Text("Secure Spot", color = CinnabarRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeEditingRole = null }) {
                    Text("Cancel", color = TextSecondaryDark)
                }
            }
        )
    }
}

@Composable
fun RoleDraftCard(
    role: OrgRole,
    character: FactionCharacter,
    onEdit: () -> Unit,
    onClashSelector: () -> Unit,
    isClashQueued: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(InkCharcoal.copy(alpha = 0.4f))
            .border(
                width = 0.7.dp,
                color = if (character.isEmpty) BrushGrey.copy(alpha = 0.3f) else ImperialGold.copy(alpha = 0.4f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left icon status
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(if (character.isEmpty) BrushGrey.copy(alpha = 0.15f) else CinnabarRed.copy(alpha = 0.15f), CircleShape)
                    .border(
                        width = 1.dp,
                        color = if (character.isEmpty) BrushGrey.copy(alpha = 0.4f) else CinnabarRed,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = role.icon, fontSize = 18.sp)
            }

            // Central info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = role.title,
                        color = ImperialGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                    
                    if (character.powerLevel == "Beyond Galaxy Level") {
                        Box(
                            modifier = Modifier
                                .background(CinnabarRed, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("COSMIC", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                if (character.isEmpty) {
                    Text(
                        text = "Unsummoned position • Tap to call forth",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                } else {
                    Text(
                        text = "${character.name} [from ${character.anime}]",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    if (character.ability.isNotEmpty()) {
                        Text(
                            text = "Acuity: ${character.ability}",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 1.dp)
                        )
                    }
                }
            }

            // Action triggers on right
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!character.isEmpty) {
                    IconButton(
                        onClick = onClashSelector,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = if (isClashQueued) Icons.Default.Gavel else Icons.Outlined.Gavel,
                            contentDescription = "Select for Clash Duel",
                            tint = if (isClashQueued) CinnabarRed else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Spot",
                        tint = ImperialGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// 4. ARENA OF CONFRONTATIONS
// ==========================================
@Composable
fun ArenaScreen(viewModel: GameViewModel) {
    val roomState by viewModel.roomState.collectAsState()
    val isQuerying by viewModel.isQueryingSage.collectAsState()
    val debate = roomState.activeDebate

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.clearMatchup() }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Exit to Pavilion", tint = ImperialGold)
                }
                Column {
                    Text(
                        text = "LIVE CLASH CONFRONTATION",
                        color = CinnabarRed,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = "ARENA OF DEBATES",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = (-0.5).sp
                    )
                }
            }

            // Restart match
            IconButton(onClick = { viewModel.clearMatchup() }) {
                Icon(imageVector = Icons.Default.RestartAlt, contentDescription = "Reset Match", tint = CinnabarRed)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        SumoBrushDivider()
        Spacer(modifier = Modifier.height(16.dp))

        if (debate == null) {
            // Null state select fighters
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, BrushGrey.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Gavel,
                        contentDescription = "Empty Arena",
                        tint = BrushGrey,
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "The Arena is Silent",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "To schedule a debate, go to your 'Factions' list, open a lineup, and tap the gavel icon next to two distinct characters to pit them head-to-head!",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        } else {
            val totalVotes = debate.votesChar1 + debate.votesChar2
            val percentChar1 = if (totalVotes == 0) 0.5f else debate.votesChar1.toFloat() / totalVotes
            val animatedPercent by animateFloatAsState(targetValue = percentChar1, label = "VoteBalance")

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Split Screen confrontational layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Fighter 1 Card
                    Box(modifier = Modifier.weight(1f)) {
                        FighterCard(
                            char = debate.char1,
                            orgName = debate.char1Org,
                            votes = debate.votesChar1,
                            isWinner = debate.winningCharId == debate.char1.id,
                            onVote = { viewModel.voteForFighter(1) }
                        )
                    }

                    // VS Emblem
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .size(36.dp)
                            .background(CinnabarRed, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("VS", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    }

                    // Fighter 2 Card
                    Box(modifier = Modifier.weight(1f)) {
                        FighterCard(
                            char = debate.char2,
                            orgName = debate.char2Org,
                            votes = debate.votesChar2,
                            isWinner = debate.winningCharId == debate.char2.id,
                            onVote = { viewModel.voteForFighter(2) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Real-time vote volume meter
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${(percentChar1 * 100).toInt()}% Votes", color = ImperialGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("${((1f - percentChar1) * 100).toInt()}% Votes", color = CinnabarRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Double colored bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(BrushGrey.copy(alpha = 0.3f))
                    ) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(animatedPercent.coerceIn(0.01f, 0.99f))
                                    .background(ImperialGold)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight((1f - animatedPercent).coerceIn(0.01f, 0.99f))
                                    .background(CinnabarRed)
                            )
                        }
                    }
                }

                // AI assistance verdict generator
                if (debate.winningCharId == null) {
                    if (isQuerying) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = CinnabarRed)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Sage is consulting historical combat scrolls...", color = ImperialGold, fontSize = 12.sp)
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                viewModel.askSageVerdict()
                                viewModel.triggerAiArenaVotes()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = InkCharcoal),
                            border = BorderStroke(1.dp, CinnabarRed),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Verdict", tint = CinnabarRed)
                                Text("Declare Ink Sage Verdict", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                            }
                        }
                    }
                } else {
                    // Display Verdict scroll
                    SumiScrollCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = CinnabarRed
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CinnabarSeal(text = "勝", size = 26.dp)
                                Text(
                                    text = "SAGE ASCENSIONAL DECREE",
                                    color = CinnabarRed,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif
                                )
                            }
                            Text(
                                text = debate.sageVerdict.ifEmpty { "Supreme victory was declared. Both lines shook the celestial brackets." },
                                color = Color.White,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontFamily = FontFamily.Serif
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FighterCard(char: FactionCharacter, orgName: String, votes: Int, isWinner: Boolean, onVote: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(InkCharcoal)
            .border(
                width = if (isWinner) 2.dp else 1.dp,
                color = if (isWinner) CinnabarRed else BrushGrey.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(if (isWinner) CinnabarRed else ImperialGold, CircleShape)
                )
                Text(
                    text = orgName.uppercase(),
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = char.name,
                color = if (isWinner) CinnabarRed else Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Serif,
                maxLines = 2,
                minLines = 2
            )

            Text(
                text = char.anime,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InkBlack, RoundedCornerShape(4.dp))
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = char.powerLevel.replace(" Level", ""),
                    color = ImperialGold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Large drum like button to cast real-time scaling votes
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
                    .border(1.5.dp, if (isWinner) CinnabarRed else ImperialGold, CircleShape)
                    .clickable(onClick = onVote),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🥁", fontSize = 16.sp)
                    Text("$votes", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text("TAP DRUM VOTE", color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

// ==========================================
// 5. CHAT LOBBY / DISCUSS PAVILION
// ==========================================
@Composable
fun ChatLobbyScreen(viewModel: GameViewModel) {
    val roomState by viewModel.roomState.collectAsState()
    val isQuerying by viewModel.isQueryingSage.collectAsState()
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Slide up automatically on new message
    LaunchedEffect(roomState.chatMessages.size) {
        if (roomState.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(roomState.chatMessages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.navigateTo(GameViewModel.GameScreen.FACTIONS) }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Pavilion", tint = ImperialGold)
                }
                Column {
                    Text(
                        text = "LIVE SCALLERS & AI PEERS",
                        color = CinnabarRed,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = "CHAT PAVILION",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = (-0.5).sp
                    )
                }
            }

            // Quick Ask Ink Sage button
            if (isQuerying) {
                CircularProgressIndicator(color = CinnabarRed, modifier = Modifier.size(24.dp))
            } else {
                IconButton(
                    onClick = { viewModel.sendChatMessage("Ancient Ink Sage, please evaluate our current debate balance!") },
                    modifier = Modifier.background(CinnabarRed.copy(alpha = 0.15f), CircleShape).border(1.dp, CinnabarRed, CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Call Sage", tint = CinnabarRed)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        SumoBrushDivider()
        Spacer(modifier = Modifier.height(12.dp))

        // Chat feed
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(roomState.chatMessages) { msg ->
                ChatBubble(msg = msg)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                placeholder = { Text("Debate opponent: 'Gojo is planetary...'") },
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedContainerColor = InkCharcoal, unfocusedContainerColor = InkCharcoal,
                    focusedIndicatorColor = CinnabarRed, unfocusedIndicatorColor = BrushGrey
                ),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field")
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(CinnabarRed, RoundedCornerShape(4.dp))
                    .clickable {
                        if (messageText.trim().isNotEmpty()) {
                            viewModel.sendChatMessage(messageText)
                            messageText = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}

@Composable
fun ChatBubble(msg: ChatMessage) {
    if (msg.isSystem) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(4.dp))
                .border(0.5.dp, BrushGrey.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                .padding(10.dp)
        ) {
            Text(
                text = msg.message,
                color = ImperialGold,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        return
    }

    if (msg.isSage) {
        // Grand elder scroll themed message bubble
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 12.dp)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomEnd = 8.dp))
                .background(CardBackground)
                .border(1.dp, CinnabarRed, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomEnd = 8.dp))
                .padding(12.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CinnabarSeal(text = "墨", size = 20.dp)
                    Text("Ancient Ink Sage", color = CinnabarRed, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Serif)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = msg.message, color = Color.White, fontSize = 12.sp, lineHeight = 16.sp, fontFamily = FontFamily.Serif)
            }
        }
        return
    }

    // User/Bot standard bubbles
    val isMe = msg.sender != "GokuStan" && msg.sender != "ShinobiSheng" && msg.sender != "LoreSlayer" && msg.sender != "System"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isMe) CinnabarRed.copy(alpha = 0.2f) else InkCharcoal)
                .border(0.5.dp, if (isMe) CinnabarRed else BrushGrey, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Column {
                Text(
                    text = msg.sender,
                    color = if (isMe) CinnabarRed else ImperialGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Serif
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = msg.message, color = Color.White, fontSize = 12.sp)
            }
        }
    }
}

// ==========================================
// 6. HALL OF IMMORTALS (TIERED RANKINGS)
// ==========================================
@Composable
fun RankingsScreen(viewModel: GameViewModel) {
    val roomState by viewModel.roomState.collectAsState()
    
    var showAddDialog by remember { mutableStateOf(false) }
    var newCharName by remember { mutableStateOf("") }
    var newCharAnime by remember { mutableStateOf("") }
    var newCharBeyondGalaxy by remember { mutableStateOf(false) }
    var newCharAbility by remember { mutableStateOf("") }
    var newCharTier by remember { mutableStateOf("B") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.navigateTo(GameViewModel.GameScreen.FACTIONS) }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Factions", tint = ImperialGold)
                }
                Text(
                    text = "HALL OF IMMORTALS",
                    color = ImperialGold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
            }

            // Add custom character to rankings
            IconButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .background(CinnabarRed.copy(alpha = 0.15f), CircleShape)
                    .border(1.dp, CinnabarRed, CircleShape)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Profile", tint = CinnabarRed)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        SumoBrushDivider()
        Spacer(modifier = Modifier.height(14.dp))

        // Custom groupings for S, A, B, C, D Tiers
        val chars = roomState.globalRankings
        val tiers = listOf("S", "A", "B", "C", "D")

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(items = tiers) { tier: String ->
                val tierChars = chars.filter { it.tier == tier }.sortedByDescending { it.votes }
                TierHeaderSection(tier = tier, characters = tierChars)
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = CardBackground,
            title = {
                Text(
                    "CONSECRATE CHARACTER",
                    color = CinnabarRed,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 20.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = newCharName,
                        onValueChange = { newCharName = it },
                        label = { Text("Character Name") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = CinnabarRed, unfocusedLabelColor = TextSecondaryDark,
                            focusedIndicatorColor = CinnabarRed
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("ranking_char_name")
                    )

                    OutlinedTextField(
                        value = newCharAnime,
                        onValueChange = { newCharAnime = it },
                        label = { Text("Anime Origin") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = CinnabarRed, unfocusedLabelColor = TextSecondaryDark,
                            focusedIndicatorColor = CinnabarRed
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("ranking_char_anime")
                    )

                    // Tier Select Scroll
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Suggested Tier Bracket", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("S", "A", "B", "C", "D").forEach { t ->
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(if (newCharTier == t) CinnabarRed else RicePaperDarkItem, CircleShape)
                                        .clickable { newCharTier = t },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = t,
                                        color = if (newCharTier == t) Color.White else TextSecondaryDark,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Beyond Galaxy Range", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Switch(
                            checked = newCharBeyondGalaxy,
                            onCheckedChange = { newCharBeyondGalaxy = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = CinnabarRed)
                        )
                    }

                    OutlinedTextField(
                        value = newCharAbility,
                        onValueChange = { newCharAbility = it },
                        label = { Text("Key Powers Description") },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = CinnabarRed, unfocusedLabelColor = TextSecondaryDark,
                            focusedIndicatorColor = CinnabarRed
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.addCharacterToRankings(
                            name = newCharName,
                            anime = newCharAnime,
                            powerLevel = if (newCharBeyondGalaxy) "Beyond Galaxy Level" else "Below Galaxy Level",
                            ability = newCharAbility,
                            tier = newCharTier
                        )
                        showAddDialog = false
                        newCharName = ""
                        newCharAnime = ""
                        newCharAbility = ""
                    }
                ) {
                    Text("Consecrate Profile", color = CinnabarRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = TextSecondaryDark)
                }
            }
        )
    }
}

@Composable
fun TierHeaderSection(tier: String, characters: List<FactionCharacter>) {
    val tierColor = when (tier) {
        "S" -> CinnabarRed
        "A" -> ImperialGold
        "B" -> Goldenrod
        "C" -> Color(0xFF6E8B3D) // Sage Olive Green
        else -> BrushGrey
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            CinnabarSeal(text = tier, size = 22.dp, modifier = Modifier.background(Color.Transparent))
            Text(
                text = "${tier}-TIER MASTER CLASS",
                color = tierColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
        }

        if (characters.isEmpty()) {
            Text(
                text = "No champions currently validated in $tier bracket.",
                color = Color.White.copy(alpha = 0.3f),
                fontSize = 10.sp,
                fontStyle = FontStyle.Italic,
                modifier = Modifier.padding(start = 28.dp, bottom = 4.dp)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                characters.forEachIndexed { idx, char ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(InkCharcoal.copy(alpha = 0.3f))
                            .border(0.5.dp, BrushGrey.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${idx + 1}. ${char.name}",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = char.anime,
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 9.sp
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .background(tierColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${char.votes} Taps",
                                    color = tierColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. PRECEPTS RULES SCROLL
// ==========================================
@Composable
fun RulesScreen(viewModel: GameViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Headers
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.navigateTo(GameViewModel.GameScreen.FACTIONS) }) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Factions", tint = ImperialGold)
            }
            Text(
                text = "SCROLL OF PRECEPTS",
                color = ImperialGold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        SumoBrushDivider()
        Spacer(modifier = Modifier.height(16.dp))

        // Document scrolls rules body
        SumiScrollCard(
            modifier = Modifier.weight(1f),
            borderColor = CinnabarRed
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "THE GRAND DEBATE RULES",
                    color = CinnabarRed,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                RuleTextItem(
                    index = "壱 (One)",
                    title = "Single Lineage Enactment",
                    desc = "You are strictly forbidden from summoning more than one character from the same anime universe lineage into an organization. Diversity brings cosmic stability."
                )

                RuleTextItem(
                    index = "弐 (Two)",
                    title = "The Celestial Limit Cap",
                    desc = "Only the absolute absolute ruler—the Supreme Leader—is allowed to walk carrying beyond-galaxy power limits. All other 11 positions must operate strictly below galaxy level."
                )

                RuleTextItem(
                    index = "参 (Three)",
                    title = "Cinnabar Wax Verification",
                    desc = "Once you draft your roster, you must hit the 'Apply Stamp' button. The system automatically inspects your lineup. If valid, the Crimson Cinnabar Seal will verify your legion and grant an original tactical motto."
                )

                RuleTextItem(
                    index = "四 (Four)",
                    title = "Tap Drum Arena Clash",
                    desc = "To settle debates, queue two champions into the head-to-head live arena. Players can rapidly tap the respective war-drums to cast scale votes. Tapping increments the vote balances dynamically."
                )

                RuleTextItem(
                    index = "五 (Five)",
                    title = "Summon the Ancient Ink Sage",
                    desc = "Type 'sage' or 'referee' in the Chat pavilion to summon the Grand Elder, or hit the 'Ask Ink Sage' button in the Arena. The Sage automatically delivers a 150-word combat review, declaring the absolute winner."
                )
            }
        }
    }
}

@Composable
fun RuleTextItem(index: String, title: String, desc: String) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(index, color = CinnabarRed, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Serif)
        }
        Text(
            text = desc,
            color = TextPrimaryDark,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            modifier = Modifier.padding(top = 2.dp, start = 14.dp)
        )
    }
}
