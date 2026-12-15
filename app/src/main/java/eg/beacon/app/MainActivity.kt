package eg.beacon.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role as SemanticsRole
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eg.beacon.app.data.DemoData
import eg.beacon.app.data.LocalPreferences
import eg.beacon.app.domain.FloodDemo
import eg.beacon.app.domain.HazardPriority
import eg.beacon.app.domain.WbgtEstimate
import eg.beacon.app.model.FloodInputs
import eg.beacon.app.model.Hazard
import eg.beacon.app.model.HeatInputs
import eg.beacon.app.model.Region
import eg.beacon.app.model.Role

enum class BeaconScreen {
    HOME, FLOOD, HEAT, SIMULATOR, ASSISTANT, READINESS, SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferences = LocalPreferences(this)
        setContent {
            BeaconTheme {
                BeaconApp(
                    initialRole = preferences.roleOrNull(),
                    initialRegion = preferences.regionOrNull(),
                    onSaveProfile = preferences::save
                )
            }
        }
    }
}

@Composable
fun BeaconTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val colorScheme = if (dark) {
        darkColorScheme(
            primary = Color(0xFF9BCFB0),
            onPrimary = Color(0xFF10251D),
            secondary = Color(0xFFE8B75C),
            onSecondary = Color(0xFF271B08),
            tertiary = Color(0xFFFFB59F),
            background = Color(0xFF141A17),
            surface = Color(0xFF1E2521),
            surfaceVariant = Color(0xFF323A35),
            onSurface = Color(0xFFE7EBE5),
            onSurfaceVariant = Color(0xFFBCC7BD),
            primaryContainer = Color(0xFF264B3B),
            onPrimaryContainer = Color(0xFFE5F4EA),
            error = Color(0xFFFFB4A4)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF2F6B5A),
            onPrimary = Color.White,
            secondary = Color(0xFFB9862F),
            onSecondary = Color(0xFF15201C),
            tertiary = Color(0xFFB8492F),
            background = Color(0xFFF7F3EA),
            surface = Color(0xFFFFFCF6),
            surfaceVariant = Color(0xFFEDEAE0),
            onSurface = Color(0xFF15201C),
            onSurfaceVariant = Color(0xFF4D5C54),
            primaryContainer = Color(0xFFDAEBE0),
            onPrimaryContainer = Color(0xFF15201C),
            error = Color(0xFFB8492F)
        )
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = androidx.compose.material3.Typography(
            headlineLarge = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
            headlineMedium = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
            titleLarge = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            bodyLarge = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp)
        ),
        content = content
    )
}

@Composable
fun BeaconApp(
    initialRole: Role?,
    initialRegion: Region?,
    onSaveProfile: (Role, Region) -> Unit
) {
    var role by rememberSaveable { mutableStateOf(initialRole) }
    var region by rememberSaveable { mutableStateOf(initialRegion) }
    var screen by rememberSaveable { mutableStateOf(BeaconScreen.HOME) }
    var onboardingStep by rememberSaveable { mutableStateOf(0) }
    var heatInputs by remember { mutableStateOf(DemoData.defaultHeatInputs) }
    var floodInputs by remember { mutableStateOf(DemoData.defaultFloodInputs) }
    var floodMinutes by rememberSaveable { mutableStateOf(40) }
    var heatMinutes by rememberSaveable { mutableStateOf(60) }

    fun completeProfile(selectedRole: Role, selectedRegion: Region) {
        role = selectedRole
        region = selectedRegion
        onSaveProfile(selectedRole, selectedRegion)
    }

    if (role == null || region == null) {
        OnboardingScreen(
            step = onboardingStep,
            selectedRole = role,
            selectedRegion = region,
            onRoleSelected = { role = it; onboardingStep = 1 },
            onRegionSelected = { selected ->
                completeProfile(role ?: Role.RESIDENT, selected)
                screen = BeaconScreen.HOME
            },
            onBack = { onboardingStep = 0 }
        )
        return
    }

    BackHandler(enabled = screen != BeaconScreen.HOME) { screen = BeaconScreen.HOME }

    val selectedRole = role ?: Role.RESIDENT
    val selectedRegion = region ?: Region.QIFT
    val floodSnapshot = FloodDemo.from(floodInputs)
    val heatSnapshot = WbgtEstimate.from(heatInputs)
    val priority = HazardPriority.select(floodMinutes, heatMinutes)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BeaconNavigation(
                current = screen,
                onSelect = { destination -> screen = destination }
            )
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) {
            when (screen) {
                BeaconScreen.HOME -> HomeScreen(
                    role = selectedRole,
                    region = selectedRegion,
                    priority = priority,
                    floodSnapshot = floodSnapshot,
                    heatSnapshot = heatSnapshot,
                    floodMinutes = floodMinutes,
                    heatMinutes = heatMinutes,
                    onOpenFlood = { screen = BeaconScreen.FLOOD },
                    onOpenHeat = { screen = BeaconScreen.HEAT },
                    onOpenSimulator = { screen = BeaconScreen.SIMULATOR },
                    onOpenReadiness = { screen = BeaconScreen.READINESS }
                )
                BeaconScreen.FLOOD -> FloodScreen(
                    role = selectedRole,
                    region = selectedRegion,
                    snapshot = floodSnapshot,
                    inputs = floodInputs,
                    onInputsChange = { floodInputs = it },
                    onOpenAssistant = { screen = BeaconScreen.ASSISTANT }
                )
                BeaconScreen.HEAT -> HeatScreen(
                    role = selectedRole,
                    region = selectedRegion,
                    inputs = heatInputs,
                    snapshot = heatSnapshot,
                    onInputsChange = { heatInputs = it },
                    onOpenAssistant = { screen = BeaconScreen.ASSISTANT }
                )
                BeaconScreen.SIMULATOR -> SimulatorScreen(
                    floodInputs = floodInputs,
                    heatInputs = heatInputs,
                    floodMinutes = floodMinutes,
                    heatMinutes = heatMinutes,
                    onFloodChange = { floodInputs = it },
                    onHeatChange = { heatInputs = it },
                    onFloodMinutesChange = { floodMinutes = it },
                    onHeatMinutesChange = { heatMinutes = it }
                )
                BeaconScreen.ASSISTANT -> AssistantScreen(
                    role = selectedRole,
                    flood = floodSnapshot,
                    heat = heatSnapshot
                )
                BeaconScreen.READINESS -> ReadinessScreen(role = selectedRole)
                BeaconScreen.SETTINGS -> SettingsScreen(
                    role = selectedRole,
                    region = selectedRegion,
                    onRoleSelected = { completeProfile(it, selectedRegion) },
                    onRegionSelected = { completeProfile(selectedRole, it) }
                )
            }
        }
    }
}

@Composable
private fun BeaconNavigation(current: BeaconScreen, onSelect: (BeaconScreen) -> Unit) {
    NavigationBar {
        NavigationItem(BeaconScreen.HOME, current, "Home", Icons.Outlined.Dashboard, onSelect)
        NavigationItem(BeaconScreen.FLOOD, current, "Flood", Icons.Outlined.WaterDrop, onSelect)
        NavigationItem(BeaconScreen.HEAT, current, "Heat", Icons.Outlined.Thermostat, onSelect)
        NavigationItem(BeaconScreen.SETTINGS, current, "Settings", Icons.Outlined.Settings, onSelect)
    }
}

@Composable
private fun NavigationItem(
    destination: BeaconScreen,
    current: BeaconScreen,
    label: String,
    icon: ImageVector,
    onSelect: (BeaconScreen) -> Unit
) {
    NavigationBarItem(
        selected = current == destination ||
            (destination == BeaconScreen.HOME && current in setOf(BeaconScreen.SIMULATOR, BeaconScreen.ASSISTANT, BeaconScreen.READINESS)),
        onClick = { onSelect(destination) },
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScreenFrame(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (subtitle != null) {
                        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") }
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent),
            windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
        )
        content()
    }
}

@Composable
private fun OnboardingScreen(
    step: Int,
    selectedRole: Role?,
    selectedRegion: Region?,
    onRoleSelected: (Role) -> Unit,
    onRegionSelected: (Region) -> Unit,
    onBack: () -> Unit
) {
    var localRole by remember(selectedRole) { mutableStateOf(selectedRole) }
    var localRegion by remember(selectedRegion) { mutableStateOf(selectedRegion) }
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("BEACON", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text("Know what matters next.", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Offline decision support for flash-flood scenarios and heat exposure. Choose a role and a demo region to begin.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ProgressDots(step)
        if (step == 0) {
            Text("What is your role?", style = MaterialTheme.typography.titleLarge)
            Role.entries.forEach { item ->
                ChoiceCard(
                    selected = localRole == item,
                    title = item.label,
                    description = item.description,
                    onClick = { localRole = item; onRoleSelected(item) }
                )
            }
        } else {
            Text("Choose your demo region", style = MaterialTheme.typography.titleLarge)
            Text("This stays on this device. Beacon does not use GPS.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Region.entries.forEach { item ->
                ChoiceCard(
                    selected = localRegion == item,
                    title = item.label,
                    description = if (item == Region.QIFT) "Featured flood and heat scenario" else "Demo region",
                    onClick = { localRegion = item; onRegionSelected(item) }
                )
            }
            TextButton(onClick = onBack) { Text("Change role") }
        }
        Spacer(Modifier.height(8.dp))
        SimulationNote("Demo data · no account · no internet")
    }
}

@Composable
private fun ProgressDots(step: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(2) { index ->
            Surface(
                modifier = Modifier.width(if (step == index) 34.dp else 10.dp).height(6.dp),
                shape = RoundedCornerShape(3.dp),
                color = if (step == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            ) {}
        }
    }
}

@Composable
private fun HomeScreen(
    role: Role,
    region: Region,
    priority: Set<Hazard>,
    floodSnapshot: eg.beacon.app.model.FloodSnapshot,
    heatSnapshot: eg.beacon.app.model.HeatSnapshot,
    floodMinutes: Int,
    heatMinutes: Int,
    onOpenFlood: () -> Unit,
    onOpenHeat: () -> Unit,
    onOpenSimulator: () -> Unit,
    onOpenReadiness: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 18.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Good afternoon", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Your next decision", style = MaterialTheme.typography.headlineMedium)
                }
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(50)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Shield, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(region.label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        item {
            SimulationNote(
                if (region == Region.QIFT) "SIMULATION · Qift sample data · shared demo clock 14:10"
                else "SIMULATION · Qift sample only · not data for ${region.label} · demo clock 14:10"
            )
        }
        item {
            if (priority.size > 1) {
                DualPriorityCard(floodSnapshot, heatSnapshot, onOpenFlood, onOpenHeat)
            } else if (priority.contains(Hazard.FLOOD)) {
                DecisionCard(
                    label = "FLOOD / NEXT",
                    title = "Review your route before the water arrives",
                    detail = if (floodMinutes == 0) "Scenario is active now · simulated" else "Starts in $floodMinutes min · simulated arrival window 40–60 min",
                    action = "Open Flood",
                    color = floodAccentColor(),
                    icon = Icons.Outlined.WaterDrop,
                    onClick = onOpenFlood
                )
            } else {
                DecisionCard(
                    label = "HEAT / NEXT",
                    title = "Plan shade and breaks before peak heat",
                    detail = if (heatMinutes == 0) "Scenario is active now · WBGT estimate" else "Peak scenario starts in $heatMinutes min · simulated",
                    action = "Open Heat",
                    color = heatAccentColor(),
                    icon = Icons.Outlined.Thermostat,
                    onClick = onOpenHeat
                )
            }
        }
        item {
            Text("At a glance", style = MaterialTheme.typography.titleLarge)
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard("Flood", "${floodSnapshot.peakRisk}/100", "peak · simulated", floodAccentColor(), Modifier.weight(1f), onOpenFlood)
                MetricCard("Heat", "${heatSnapshot.wbgtC.oneDecimal()}°", "WBGT estimate", heatAccentColor(), Modifier.weight(1f), onOpenHeat)
            }
        }
        item {
            Text("Continue preparing", style = MaterialTheme.typography.titleLarge)
        }
        item { ActionRow(Icons.Outlined.AutoAwesome, "Run a scenario", "Change inputs and see the plan move", onOpenSimulator) }
        item { ActionRow(Icons.Outlined.CheckCircle, "Readiness", "Three minutes to check your plan", onOpenReadiness) }
        item {
            Text("For ${role.label}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DualPriorityCard(
    flood: eg.beacon.app.model.FloodSnapshot,
    heat: eg.beacon.app.model.HeatSnapshot,
    onFlood: () -> Unit,
    onHeat: () -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("TWO PRIORITIES", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text("Both scenarios start together", style = MaterialTheme.typography.headlineSmall)
            Text("Beacon keeps unlike indexes separate. Review the action for each one.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            ActionRow(Icons.Outlined.WaterDrop, "Flood · ${flood.peakRisk}/100 simulated", "Review arrival and sample route", onFlood)
            ActionRow(Icons.Outlined.Thermostat, "Heat · ${heat.wbgtC.oneDecimal()}° WBGT estimate", "Review shade, water, and breaks", onHeat)
        }
    }
}

@Composable
private fun DecisionCard(label: String, title: String, detail: String, action: String, color: Color, icon: ImageVector, onClick: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.13f))) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
                Text(label, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.Bold)
            }
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(action) }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, detail: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier = modifier, onClick = onClick, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, color = color, fontWeight = FontWeight.Bold)
            Text(value, style = MaterialTheme.typography.headlineMedium)
            Text(detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun FloodScreen(
    role: Role,
    region: Region,
    snapshot: eg.beacon.app.model.FloodSnapshot,
    inputs: FloodInputs,
    onInputsChange: (FloodInputs) -> Unit,
    onOpenAssistant: () -> Unit
) {
    ScreenFrame("Beacon Flood", "${region.label} · scenario mode") {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SimulationNote(
                    if (region == Region.QIFT) "SIMULATED Qift scenario · not a live warning or forecast"
                    else "SIMULATED Qift data · not a warning or forecast for ${region.label}"
                )
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = floodAccentColor().copy(alpha = 0.12f))) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("CURRENT RISK", style = MaterialTheme.typography.labelLarge, color = floodAccentColor(), fontWeight = FontWeight.Bold)
                        Text("${snapshot.currentRisk}/100", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                        Text("Caution · rain upstream is not the same as rain in town")
                        LinearProgressIndicator(progress = { snapshot.currentRisk / 100f }, modifier = Modifier.fillMaxWidth(), color = floodAccentColor())
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBlock("PEAK", "${snapshot.peakRisk}/100", "simulation", Modifier.weight(1f))
                    StatBlock("DEPTH", "${snapshot.depthMeters} m", "simulation", Modifier.weight(1f))
                    StatBlock("ARRIVAL", "${snapshot.arrivalRangeMin.first}–${snapshot.arrivalRangeMin.last}", "minutes", Modifier.weight(1f))
                }
            }
            item {
                Text("Your next step", style = MaterialTheme.typography.titleLarge)
                ActionPanel(
                    icon = Icons.Outlined.Shield,
                    title = when (role) {
                        Role.RESIDENT -> "Review the sample route to higher ground"
                        Role.FARMER -> "Move livestock and equipment away from channels"
                        Role.WORKER -> "Pause work near low crossings"
                        Role.OPERATOR -> "Review simulated zone priorities"
                    },
                    body = DemoData.actionFor(role),
                    accent = floodAccentColor()
                )
            }
            item {
                ActionPanel(
                    icon = Icons.Outlined.Cloud,
                    title = if (region == Region.QIFT) "Sample route · ${snapshot.routeKm} km · ${snapshot.walkMin} min" else "No route loaded for ${region.label}",
                    body = if (region == Region.QIFT) "Demo shelter: ${DemoData.floodShelter}. Route and facility details are simulated; verify official local routes." else "The only sample shelter route is for Qift. No route is available for the selected region.",
                    accent = floodAccentColor()
                )
            }
            item { Text(DemoData.floodResourceLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            item {
                Text("Scenario controls", style = MaterialTheme.typography.titleLarge)
                SliderField("Upstream rain", inputs.rainMm, 0f..60f) { onInputsChange(inputs.copy(rainMm = it.toDouble())) }
                SliderField("Peak rain rate", inputs.peakMmPerHour, 0f..20f) { onInputsChange(inputs.copy(peakMmPerHour = it.toDouble())) }
                SliderField("Drain blockage", inputs.blockagePercent, 0f..100f) { onInputsChange(inputs.copy(blockagePercent = it.toDouble())) }
            }
            item { OutlinedButton(onClick = onOpenAssistant, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Info, null); Spacer(Modifier.width(8.dp)); Text("Ask the local assistant") } }
        }
    }
}

@Composable
private fun HeatScreen(
    role: Role,
    region: Region,
    inputs: HeatInputs,
    snapshot: eg.beacon.app.model.HeatSnapshot,
    onInputsChange: (HeatInputs) -> Unit,
    onOpenAssistant: () -> Unit
) {
    ScreenFrame("Beacon Heat", "${region.label} · estimate mode") {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SimulationNote(
                    if (region == Region.QIFT) "ESTIMATE · Ono et al. (2014) regression · not locally validated in Qena"
                    else "Qift demo estimate · not locally validated for ${region.label}"
                )
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = heatAccentColor().copy(alpha = 0.14f))) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("WBGT ESTIMATE · °C", style = MaterialTheme.typography.labelLarge, color = heatAccentColor(), fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${snapshot.wbgtC.oneDecimal()}°", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                            Text("Demo band · ${snapshot.band.label}", color = heatAccentColor(), modifier = Modifier.padding(bottom = 8.dp))
                        }
                        Text("Uses air temperature, humidity, solar radiation, and wind. Not a station measurement.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBlock("AIR", "${inputs.airC.oneDecimal()}°", "Celsius", Modifier.weight(1f))
                    StatBlock("RH", "${inputs.relativeHumidity.oneDecimal()}%", "humidity", Modifier.weight(1f))
                    StatBlock("WATER", "${snapshot.illustrativeWaterMlPerHour} ml", "illustrative", Modifier.weight(1f))
                }
                Text(
                    "${snapshot.illustrativeCasesPer10k.oneDecimal()} demo cases per 10,000 · illustrative only, not a population forecast.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Text("Your plan", style = MaterialTheme.typography.titleLarge)
                ActionPanel(
                    icon = Icons.Outlined.Thermostat,
                    title = when (snapshot.band) {
                        eg.beacon.app.model.HeatBand.MONITOR -> "Keep monitoring the conditions"
                        eg.beacon.app.model.HeatBand.ELEVATED -> "Add shade and regular breaks"
                        eg.beacon.app.model.HeatBand.HIGH -> "Move strenuous work away from peak heat"
                        eg.beacon.app.model.HeatBand.VERY_HIGH -> "Pause strenuous work and use a cool place"
                    },
                    body = DemoData.heatActionFor(role),
                    accent = heatAccentColor()
                )
            }
            item {
                Text("Editable demo inputs", style = MaterialTheme.typography.titleLarge)
                SliderField("Air temperature · °C", inputs.airC, 15f..55f) { onInputsChange(inputs.copy(airC = it.toDouble())) }
                SliderField("Relative humidity · %", inputs.relativeHumidity, 5f..100f) { onInputsChange(inputs.copy(relativeHumidity = it.toDouble())) }
                SliderField("Solar radiation · kW/m²", inputs.solarKwM2, 0f..1.2f) { onInputsChange(inputs.copy(solarKwM2 = it.toDouble())) }
                SliderField("Wind speed · m/s", inputs.windMps, 0f..15f) { onInputsChange(inputs.copy(windMps = it.toDouble())) }
            }
            item { Text("This estimate is educational, not medical advice or a certified workplace rule. Follow local official guidance.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            item { OutlinedButton(onClick = onOpenAssistant, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Info, null); Spacer(Modifier.width(8.dp)); Text("Ask the local assistant") } }
        }
    }
}

@Composable
private fun SimulatorScreen(
    floodInputs: FloodInputs,
    heatInputs: HeatInputs,
    floodMinutes: Int,
    heatMinutes: Int,
    onFloodChange: (FloodInputs) -> Unit,
    onHeatChange: (HeatInputs) -> Unit,
    onFloodMinutesChange: (Int) -> Unit,
    onHeatMinutesChange: (Int) -> Unit
) {
    ScreenFrame("Simulator", "change one input at a time") {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Text("See the decision move", style = MaterialTheme.typography.headlineMedium) }
            item { Text("Every number here is a local calculation or a labeled demo scenario. Nothing is sent anywhere.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            item {
                Card {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Next-onset comparison", style = MaterialTheme.typography.titleLarge)
                        Text("Move either time to change the home decision. Tied times show both hazards.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        SliderField("Flood onset · min", floodMinutes.toDouble(), 0f..180f) { onFloodMinutesChange(it.toInt()) }
                        SliderField("Heat onset · min", heatMinutes.toDouble(), 0f..180f) { onHeatMinutesChange(it.toInt()) }
                    }
                }
            }
            item {
                Card {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.WaterDrop, null, tint = floodAccentColor()); Spacer(Modifier.width(8.dp)); Text("Flood scenario", style = MaterialTheme.typography.titleLarge) }
                        SliderField("Rain · mm", floodInputs.rainMm, 0f..60f) { onFloodChange(floodInputs.copy(rainMm = it.toDouble())) }
                        SliderField("Peak rate · mm/h", floodInputs.peakMmPerHour, 0f..20f) { onFloodChange(floodInputs.copy(peakMmPerHour = it.toDouble())) }
                        SliderField("Blockage · %", floodInputs.blockagePercent, 0f..100f) { onFloodChange(floodInputs.copy(blockagePercent = it.toDouble())) }
                        Text("Peak: ${FloodDemo.from(floodInputs).peakRisk}/100 simulated", color = floodAccentColor(), fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                Card {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Thermostat, null, tint = heatAccentColor()); Spacer(Modifier.width(8.dp)); Text("Heat estimate", style = MaterialTheme.typography.titleLarge) }
                        SliderField("Air · °C", heatInputs.airC, 15f..55f) { onHeatChange(heatInputs.copy(airC = it.toDouble())) }
                        SliderField("Humidity · %", heatInputs.relativeHumidity, 5f..100f) { onHeatChange(heatInputs.copy(relativeHumidity = it.toDouble())) }
                        SliderField("Solar · kW/m²", heatInputs.solarKwM2, 0f..1.2f) { onHeatChange(heatInputs.copy(solarKwM2 = it.toDouble())) }
                        SliderField("Wind · m/s", heatInputs.windMps, 0f..15f) { onHeatChange(heatInputs.copy(windMps = it.toDouble())) }
                        Text("WBGT: ${WbgtEstimate.from(heatInputs).wbgtC.oneDecimal()}° estimate", color = heatAccentColor(), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistantScreen(role: Role, flood: eg.beacon.app.model.FloodSnapshot, heat: eg.beacon.app.model.HeatSnapshot) {
    var selectedQuestion by rememberSaveable { mutableStateOf("What is my next action?") }
    val questions = listOf(
        "When will the water arrive?",
        "How hot is it?",
        "What is my next action?",
        "What is the flood peak?"
    )
    val answer = when (selectedQuestion) {
        questions[0] -> "The scenario window is 40–60 minutes. This is simulated timing, not a live warning."
        questions[1] -> "The current heat estimate is ${heat.wbgtC.oneDecimal()}° WBGT, ${heat.band.label.lowercase()}. The estimate is not a measurement."
        questions[2] -> if (role == Role.WORKER) "Use shade and pause strenuous work during peak heat; a qualified supervisor sets actual rules." else "Review the relevant Flood or Heat screen and follow local official instructions."
        else -> "${flood.peakRisk}/100 in this labeled scenario simulation."
    }
    ScreenFrame("Local assistant", "fixed answers · no network") {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Ask about this demo", style = MaterialTheme.typography.titleLarge)
                        Text("Choose a question to hear an answer from the current demo values. Beacon does not generate free-form advice.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            items(questions) { question ->
                FilterChip(
                    selected = selectedQuestion == question,
                    onClick = { selectedQuestion = question },
                    label = { Text(question) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                )
            }
            item { AssistantAnswer(selectedQuestion, answer) }
        }
    }
}

@Composable
private fun AssistantAnswer(question: String, answer: String) {
    Card {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(question, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            Text(answer)
        }
    }
}

@Composable
private fun ReadinessScreen(role: Role) {
    val prompts = listOf(
        "I know the nearest safe place",
        "I know who I will check on",
        "I can name the first action for flood and heat",
        "I will follow official instructions when they arrive"
    )
    var completed by rememberSaveable { mutableStateOf(listOf(false, false, false, false)) }
    val done = completed.count { it }
    ScreenFrame("Readiness", "a short practice check") {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Text("Make the next step familiar", style = MaterialTheme.typography.headlineMedium) }
            item { Text("For ${role.label}. These are training prompts, not an official emergency plan.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            item { Text("$done of ${prompts.size} checked", style = MaterialTheme.typography.labelLarge) }
            items(prompts.size) { index ->
                ChecklistRow(prompts[index], completed[index]) {
                    completed = completed.toMutableList().also { it[index] = !it[index] }
                }
            }
            item { SimulationNote("Store local emergency numbers and official guidance separately.") }
        }
    }
}

@Composable
private fun SettingsScreen(role: Role, region: Region, onRoleSelected: (Role) -> Unit, onRegionSelected: (Region) -> Unit) {
    ScreenFrame("Settings", "saved on this device") {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Text("Your profile", style = MaterialTheme.typography.headlineMedium) }
            item { Text("Role", style = MaterialTheme.typography.titleMedium) }
            item {
                Role.entries.forEach { item ->
                    FilterChip(
                        selected = role == item,
                        onClick = { onRoleSelected(item) },
                        label = { Text(item.label) },
                        modifier = Modifier.padding(end = 8.dp, bottom = 8.dp)
                    )
                }
            }
            item { Text("Region", style = MaterialTheme.typography.titleMedium) }
            item {
                Region.entries.forEach { item ->
                    FilterChip(
                        selected = region == item,
                        onClick = { onRegionSelected(item) },
                        label = { Text(item.label) },
                        modifier = Modifier.padding(end = 8.dp, bottom = 8.dp)
                    )
                }
            }
            item { SimulationNote("Beacon stores only this profile locally. No account or server.") }
        }
    }
}

@Composable
private fun ChoiceCard(selected: Boolean, title: String, description: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        colors = CardDefaults.cardColors(containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
        modifier = Modifier.semantics { role = SemanticsRole.RadioButton; contentDescription = "$title. $description" }
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (selected) Icon(Icons.Outlined.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun ActionRow(icon: ImageVector, title: String, detail: String, onClick: () -> Unit) {
    Card(onClick = onClick) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = "Open")
        }
    }
}

@Composable
private fun ActionPanel(icon: ImageVector, title: String, body: String, accent: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun StatBlock(label: String, value: String, detail: String, modifier: Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SliderField(label: String, value: Double, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(value.formatForSlider(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value.toFloat(), onValueChange = onChange, valueRange = range, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun SimulationNote(text: String) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ChecklistRow(text: String, checked: Boolean, onCheckedChange: () -> Unit) {
    Card(onClick = onCheckedChange) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Checkbox(checked = checked, onCheckedChange = { onCheckedChange() })
            Spacer(Modifier.width(8.dp))
            Text(text, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun floodAccentColor(): Color = if (isSystemInDarkTheme()) Color(0xFF9BCFB0) else Color(0xFF2F6B5A)

@Composable
private fun heatAccentColor(): Color = if (isSystemInDarkTheme()) Color(0xFFFFB59F) else Color(0xFFB8492F)

private fun Double.oneDecimal(): String = "%.1f".format(this)
private fun Double.formatForSlider(): String = if (this % 1.0 == 0.0) "%.0f".format(this) else "%.2f".format(this)
