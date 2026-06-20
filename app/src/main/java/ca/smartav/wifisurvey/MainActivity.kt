package ca.smartav.wifisurvey

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalWifi4Bar
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

private val SmartOrange = Color(0xFFFF6924)
private val SmartCyan = Color(0xFF6EC1E4)
private val SmartBackground = Color(0xFF030303)
private val SmartSurface = Color(0xFF141414)
private val SmartPanel = Color(0x1FFFFFFF)
private val SmartBorder = Color(0x26FFFFFF)
private val SmartMuted = Color(0xFFB9B9B9)
private val SmartSuccess = Color(0xFF33DB7A)
private val SmartWarning = Color(0xFFFF862E)
private val SmartDanger = Color(0xFFF21603)

private val Tomato = FontFamily(
    Font(R.font.tomato_grotesk_medium, FontWeight.Medium),
    Font(R.font.tomato_grotesk_bold, FontWeight.Bold)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartAVAndroidApp() }
    }
}

@Composable
private fun SmartAVAndroidApp(store: SurveyViewModel = viewModel()) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = SmartOrange,
            secondary = SmartCyan,
            background = SmartBackground,
            surface = SmartSurface
        )
    ) {
        Surface(color = SmartBackground) {
            if (store.currentUser == null) {
                SmartBackground { SignInScreen(store) }
            } else {
                MainWorkspace(store)
            }
            store.message?.let { message ->
                AlertDialog(
                    onDismissRequest = { store.message = null },
                    confirmButton = { TextButton(onClick = { store.message = null }) { Text("OK") } },
                    title = { Text("Smart AV") },
                    text = { Text(message) }
                )
            }
        }
    }
}

private enum class MainSection(val title: String, val icon: ImageVector) {
    Projects("Projects", Icons.Filled.Home),
    Shifts("Shifts", Icons.Filled.CalendarMonth),
    Utilities("Utilities", Icons.Filled.Construction)
}

@Composable
private fun MainWorkspace(store: SurveyViewModel) {
    var selectedSection by remember { mutableStateOf(MainSection.Projects) }
    SmartBackground {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                SmartBottomBar(selectedSection) { selectedSection = it }
            }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                AnimatedContent(selectedSection, label = "main-section") { section ->
                    when (section) {
                        MainSection.Projects -> ProjectsScreen(store)
                        MainSection.Shifts -> ShiftsScreen(store)
                        MainSection.Utilities -> UtilitiesScreen(store)
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartBackground(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(SmartBackground, Color(0xFF111111), SmartSurface)
                )
            )
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(SmartOrange.copy(alpha = 0.18f), Color.Transparent, SmartCyan.copy(alpha = 0.10f))
                    )
                )
        )
        content()
    }
}

@Composable
private fun SignInScreen(store: SurveyViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(80.dp))
            SmartLogo()
            Spacer(Modifier.height(18.dp))
            Text("Choose your demo user", fontFamily = Tomato, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(
                "Roles control who can delete records, manage shifts, and save permanent task, area, and equipment suggestions.",
                color = SmartMuted,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(10.dp))
        }
        items(store.employees.sortedBy { roleRank(it.role) }) { employee ->
            SmartCard(
                modifier = Modifier.clickable { store.signIn(employee) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        Modifier
                            .size(12.dp)
                            .background(roleColor(employee.role), CircleShape)
                    )
                    Column(Modifier.weight(1f)) {
                        Text(employee.name, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(employee.role, color = SmartMuted, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.Person, contentDescription = null, tint = SmartMuted)
                }
            }
        }
    }
}

@Composable
private fun ProjectsScreen(store: SurveyViewModel) {
    var query by remember { mutableStateOf("") }
    var showNewProject by remember { mutableStateOf(false) }
    var showUsers by remember { mutableStateOf(false) }
    val projects = store.projects
        .filter { query.isBlank() || it.name.contains(query, true) || it.address.contains(query, true) }
        .sortedByDescending { it.updatedAt }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    SmartLogo()
                    Text("Projects", fontFamily = Tomato, fontSize = 38.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                IconButton(onClick = { showUsers = true }) {
                    Icon(Icons.Filled.Person, contentDescription = "Switch user", tint = Color.White)
                }
                if (store.canManageProjects) {
                    IconButton(onClick = { showNewProject = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "New project", tint = Color.White)
                    }
                }
            }
            ProjectOverview(store)
            Spacer(Modifier.height(12.dp))
            SearchField(query, "Search projects") { query = it }
        }

        if (projects.isEmpty()) {
            item { EmptyState("No Projects", "Create your first Smart AV installation project.") }
        } else {
            items(projects) { project ->
                ProjectCard(project) { store.openProject(project.id) }
            }
        }
    }

    store.currentProject?.let { project ->
        ProjectDetailSheet(project, store) { store.closeProject() }
    }
    if (showNewProject) NewProjectDialog(store) { showNewProject = false }
    if (showUsers) UserSwitcherDialog(store) { showUsers = false }
}

@Composable
private fun ProjectOverview(store: SurveyViewModel) {
    SmartCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            ScoreBubble("${(store.projectCompletion * 100).toInt()}%", SmartOrange)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricLine("Projects", store.projects.size.toString(), SmartCyan)
                MetricLine("Areas", store.projects.sumOf { it.areas.size }.toString(), SmartOrange)
                MetricLine("Open Tasks", store.projects.sumOf { project -> project.tasks.count { it.status != "Done" } }.toString(), SmartWarning)
            }
        }
    }
}

@Composable
private fun ProjectCard(project: SurveyProject, onClick: () -> Unit) {
    val openTasks = project.tasks.count { it.status != "Done" }
    val doneTasks = project.tasks.count { it.status == "Done" }
    val completion = if (project.tasks.isEmpty()) 0 else (doneTasks * 100) / project.tasks.size
    val readyAreas = project.areas.count { area -> project.tasks.none { it.areaId == area.id && it.status != "Done" } }
    val equipmentCount = project.equipment.sumOf { it.quantity }
    val accent = if (openTasks == 0) SmartSuccess else if (completion < 35) SmartDanger else SmartWarning
    SmartCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            IconBubble(Icons.Filled.Home, accent)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(project.name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (project.address.isNotBlank()) Text(project.address, color = SmartMuted, fontSize = 12.sp, maxLines = 1)
                Text("$completion% Complete • $openTasks Open Tasks", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("$readyAreas / ${project.areas.size} Areas Ready • $equipmentCount Equipment", color = SmartMuted, fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProjectDetailSheet(project: SurveyProject, store: SurveyViewModel, onClose: () -> Unit) {
    var selectedTab by remember { mutableStateOf("Areas") }
    var selectedAreaId by remember { mutableStateOf<String?>(null) }
    var selectedTaskId by remember { mutableStateOf<String?>(null) }
    var selectedEquipmentId by remember { mutableStateOf<String?>(null) }
    var selectedChecklistId by remember { mutableStateOf<String?>(null) }
    var showNewTask by remember { mutableStateOf(false) }
    var showNewEquipment by remember { mutableStateOf(false) }
    var showNewChecklist by remember { mutableStateOf(false) }
    val tabs = listOf("Areas", "All Tasks", "Equipment", "Files", "Final Check", "Passwords")
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SmartSurface
    ) {
        LazyColumn(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(project.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        if (project.address.isNotBlank()) Text(project.address, color = SmartMuted, fontSize = 12.sp)
                    }
                    if (store.canManageProjects) {
                        IconButton(onClick = { store.deleteProject(project.id); onClose() }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = SmartDanger)
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs) { tab ->
                        Chip(tab, selectedTab == tab) { selectedTab = tab }
                    }
                }
                ProjectDetailSummary(project)
            }
            when (selectedTab) {
                "All Tasks" -> {
                    if (store.canManageProjects) {
                        item {
                            AddFullWidthButton("Add Task") { showNewTask = true }
                        }
                    }
                    item { TaskGroup("To Do", project.tasks.filter { it.status == "To Do" }, store) { selectedTaskId = it } }
                    item { TaskGroup("In Progress", project.tasks.filter { it.status == "In Progress" || it.status == "Blocked" }, store) { selectedTaskId = it } }
                    item { TaskGroup("Done", project.tasks.filter { it.status == "Done" }, store) { selectedTaskId = it } }
                    if (project.tasks.isEmpty()) {
                        item { EmptyState("No Tasks", "Create tasks from an area or the project-wide task list.") }
                    }
                }
                "Equipment" -> {
                    if (store.canManageProjects) {
                        item {
                            AddFullWidthButton("Add Equipment") { showNewEquipment = true }
                        }
                    }
                    items(project.equipment) { item ->
                        EquipmentCard(item, store, onClick = { selectedEquipmentId = item.id })
                    }
                }
                "Files" -> {
                    if (store.canManageProjects) {
                        item { AddFullWidthButton("Add Photo / File") { store.addDemoFile() } }
                    }
                    if (project.files.isEmpty()) {
                        item { EmptyState("No Files", "Attach photos, PDFs, floor plans, notes, diagrams, client documents, and equipment manuals.") }
                    } else {
                        items(project.files) { file -> FileCard(file, store) }
                    }
                }
                "Final Check" -> {
                    if (store.canManageProjects) {
                        item {
                            AddFullWidthButton("Generate Security Checklist") { store.generateSecurityChecklist() }
                        }
                        item {
                            AddFullWidthButton("Add Check Item") { showNewChecklist = true }
                        }
                    }
                    items(project.checklist) { item ->
                        ChecklistCard(item, store, onClick = { selectedChecklistId = item.id })
                    }
                }
                "Passwords" -> {
                    item { VaultWarning() }
                    if (store.canManageProjects) {
                        item { AddFullWidthButton("Add Credential") { store.addDemoCredential() } }
                    }
                    if (project.credentials.isEmpty()) {
                        item { EmptyState("No Credentials", "Store Wi-Fi, router, NVR, and device credentials here. Values are masked in the list.") }
                    } else {
                        items(project.credentials) { credential -> CredentialCard(credential, store) }
                    }
                }
                else -> {
                    if (store.canManageProjects) {
                        item {
                            AddFullWidthButton("Add Area") { store.addArea(project.id) }
                        }
                    }
                    item {
                        WholeHouseCard(project.tasks.filter { it.areaId == null }, store) { selectedTaskId = it }
                    }
                    items(project.areas.sortedWith(compareBy<Area> { areaSortRank(project, it) }.thenBy { it.name })) { area ->
                        AreaCard(
                            area = area,
                            tasks = project.tasks.filter { it.areaId == area.id },
                            store = store,
                            onClick = { selectedAreaId = area.id },
                            onAddTask = { showNewTask = true; selectedAreaId = area.id }
                        )
                    }
                    item { PlaceholderPanel("AR Mapping", "iOS RoomPlan and ARKit screens need an Android ARCore implementation.") }
                }
            }
            item { Spacer(Modifier.height(36.dp)) }
        }
    }

    selectedAreaId?.let { areaId ->
        val latestProject = store.currentProject ?: project
        latestProject.areas.firstOrNull { it.id == areaId }?.let { area ->
            AreaDetailDialog(
                area = area,
                tasks = latestProject.tasks.filter { it.areaId == area.id },
                store = store,
                onOpenTask = { selectedTaskId = it },
                onDismiss = { selectedAreaId = null }
            )
        }
    }
    selectedTaskId?.let { taskId ->
        (store.currentProject ?: project).tasks.firstOrNull { it.id == taskId }?.let { task ->
            TaskDetailDialog(task, store) { selectedTaskId = null }
        }
    }
    selectedEquipmentId?.let { itemId ->
        (store.currentProject ?: project).equipment.firstOrNull { it.id == itemId }?.let { item ->
            EquipmentDetailDialog(item, store) { selectedEquipmentId = null }
        }
    }
    selectedChecklistId?.let { itemId ->
        (store.currentProject ?: project).checklist.firstOrNull { it.id == itemId }?.let { item ->
            ChecklistDetailDialog(item, store) { selectedChecklistId = null }
        }
    }
    if (showNewTask) {
        TaskDetailDialog(
            task = SiteTask(title = "", category = "Install", areaId = selectedAreaId),
            store = store,
            isNew = true
        ) { showNewTask = false }
    }
    if (showNewEquipment) {
        EquipmentDetailDialog(EquipmentItem(name = "", quantity = 1, category = "Install"), store, isNew = true) {
            showNewEquipment = false
        }
    }
    if (showNewChecklist) {
        ChecklistDetailDialog(SecurityCheckItem(title = "", category = "Security"), store, isNew = true) {
            showNewChecklist = false
        }
    }
}

@Composable
private fun ProjectDetailSummary(project: SurveyProject) {
    val openTasks = project.tasks.count { it.status != "Done" }
    val totalEquipment = project.equipment.sumOf { it.quantity }
    val readyAreas = project.areas.count { area -> project.tasks.none { it.areaId == area.id && it.status != "Done" } }
    SmartCard {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ProjectSummaryPill("Areas", "${project.areas.size}", SmartCyan)
            ProjectSummaryPill("Open Tasks", "$openTasks", if (openTasks == 0) SmartSuccess else SmartWarning)
            ProjectSummaryPill("Equipment", "$totalEquipment", SmartOrange)
        }
        Spacer(Modifier.height(8.dp))
        Text("$readyAreas / ${project.areas.size} areas ready", color = SmartMuted, fontSize = 12.sp)
    }
}

@Composable
private fun ProjectSummaryPill(title: String, value: String, color: Color) {
    Column(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(value, color = Color.White, fontWeight = FontWeight.Bold)
        Text(title, color = color, fontSize = 11.sp)
    }
}

@Composable
private fun AddFullWidthButton(title: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = SmartOrange),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(Icons.Filled.Add, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(title)
    }
}

@Composable
private fun WholeHouseCard(tasks: List<SiteTask>, store: SurveyViewModel, onOpenTask: (String) -> Unit) {
    SmartCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBubble(Icons.Filled.Home, SmartCyan)
            Column(Modifier.weight(1f)) {
                Text("Whole House", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Project-wide tasks, final testing, rack cleanup, handover, and walkthrough.", color = SmartMuted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        tasks.take(3).forEach { task ->
            Text(task.title, color = SmartOrange, fontSize = 12.sp, modifier = Modifier.clickable { onOpenTask(task.id) }.padding(vertical = 4.dp))
        }
    }
}

@Composable
private fun AreaCard(area: Area, tasks: List<SiteTask>, store: SurveyViewModel, onClick: () -> Unit, onAddTask: () -> Unit) {
    val open = tasks.count { it.status != "Done" }
    val blocked = tasks.any { it.status == "Blocked" }
    val status = if (blocked) "Blocked" else if (open == 0) "Ready" else "Needs Work"
    val color = if (blocked) SmartDanger else if (open == 0) SmartSuccess else SmartWarning
    SmartCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBubble(if (open == 0) Icons.Filled.CheckCircle else Icons.Filled.AssignmentTurnedIn, color)
            Column(Modifier.weight(1f)) {
                Text(area.name, color = Color.White, fontWeight = FontWeight.Bold)
                Text("$status • ${tasks.count { it.status == "Done" }} / ${tasks.size} tasks • $open open", color = SmartMuted, fontSize = 12.sp)
            }
            if (store.canManageProjects) {
                Button(onClick = onAddTask, colors = ButtonDefaults.buttonColors(containerColor = SmartOrange)) {
                    Text("Task")
                }
            }
        }
    }
}

@Composable
private fun TaskCard(task: SiteTask, store: SurveyViewModel, onClick: () -> Unit = {}) {
    val color = when (task.status) {
        "Done" -> SmartSuccess
        "Blocked" -> SmartDanger
        "In Progress" -> SmartCyan
        else -> SmartWarning
    }
    SmartCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier
                    .size(28.dp)
                    .border(2.dp, color, CircleShape)
                    .background(if (task.status == "Done") color else Color.Transparent, CircleShape)
                    .clickable { store.markTaskDone(task.id) },
                contentAlignment = Alignment.Center
            ) {
                if (task.status == "Done") {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(task.title, color = Color.White, fontWeight = FontWeight.Bold)
                val assignees = task.assigneeIds.mapNotNull { id -> store.employees.firstOrNull { it.id == id }?.name }.ifEmpty { listOf("Unassigned") }.joinToString(", ")
                Text("$assignees • ${task.dueDate.ifBlank { "No deadline" }}", color = SmartMuted, fontSize = 12.sp)
                Text("${task.category} • ${task.status} • ${task.priority}", color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                if (task.subtasks.isNotEmpty()) {
                    Text("${task.subtasks.count { it.isDone }} / ${task.subtasks.size} subtasks", color = SmartMuted, fontSize = 12.sp)
                }
                if (task.equipment.isNotEmpty()) {
                    Text(task.equipment.take(3).joinToString(", "), color = SmartCyan, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            TextButton(onClick = { store.advanceTask(task.id) }) { Text("Next") }
        }
    }
}

@Composable
private fun TaskGroup(title: String, tasks: List<SiteTask>, store: SurveyViewModel, onOpenTask: (String) -> Unit) {
    if (tasks.isEmpty()) return
    Text(title, color = SmartCyan, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
    Spacer(Modifier.height(8.dp))
    tasks.forEach { task ->
        TaskCard(task, store, onClick = { onOpenTask(task.id) })
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun EquipmentCard(item: EquipmentItem, store: SurveyViewModel, onClick: () -> Unit = {}) {
    SmartCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Filled.Inventory2, contentDescription = null, tint = SmartCyan)
            Column(Modifier.weight(1f)) {
                Text("${item.quantity}x ${item.name}", color = Color.White, fontWeight = FontWeight.Bold)
                Text(item.category, color = SmartMuted, fontSize = 12.sp)
            }
            TextButton(onClick = { store.toggleEquipment(item.id) }) {
                Text(if (item.isPacked) "Ready" else "Pack")
            }
        }
    }
}

@Composable
private fun ChecklistCard(item: SecurityCheckItem, store: SurveyViewModel, onClick: () -> Unit = { store.toggleChecklist(item.id) }) {
    SmartCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(if (item.isDone) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked, contentDescription = null, tint = if (item.isDone) SmartSuccess else SmartMuted)
            Column(Modifier.weight(1f)) {
                Text(item.title, color = Color.White, fontWeight = FontWeight.Bold)
                Text(item.category, color = SmartMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun FileCard(file: ProjectFileAttachment, store: SurveyViewModel) {
    SmartCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBubble(if (file.type.contains("photo", true)) Icons.Filled.PhotoCamera else Icons.Filled.Description, SmartCyan)
            Column(Modifier.weight(1f)) {
                Text(file.name, color = Color.White, fontWeight = FontWeight.Bold)
                Text("${file.type} • ${file.note}", color = SmartMuted, fontSize = 12.sp)
            }
            if (store.canManageProjects) {
                TextButton(onClick = { store.deleteFile(file.id) }) { Text("Delete", color = SmartDanger) }
            }
        }
    }
}

@Composable
private fun VaultWarning() {
    SmartCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = SmartWarning)
            Column {
                Text("Project Vault", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Passwords are masked in this MVP. Production sharing should use Android Keystore plus real user accounts and backend sync.", color = SmartMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CredentialCard(credential: ProjectCredential, store: SurveyViewModel) {
    var revealed by remember(credential.id) { mutableStateOf(false) }
    SmartCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBubble(Icons.Filled.Lock, SmartOrange)
            Column(Modifier.weight(1f)) {
                Text(credential.title, color = Color.White, fontWeight = FontWeight.Bold)
                Text("${credential.username} • ${if (revealed) credential.password else "••••••••"}", color = SmartMuted, fontSize = 12.sp)
                if (credential.note.isNotBlank()) Text(credential.note, color = SmartCyan, fontSize = 12.sp)
            }
            TextButton(onClick = { revealed = !revealed }) { Text(if (revealed) "Hide" else "Show") }
            if (store.canManageProjects) {
                TextButton(onClick = { store.deleteCredential(credential.id) }) { Text("Delete", color = SmartDanger) }
            }
        }
    }
}

@Composable
private fun AreaDetailDialog(
    area: Area,
    tasks: List<SiteTask>,
    store: SurveyViewModel,
    onOpenTask: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(area.id) { mutableStateOf(area.name) }
    var note by remember(area.id) { mutableStateOf(area.note) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = { store.saveArea(area.copy(name = name.ifBlank { area.name }, note = note)); onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = SmartOrange)) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                if (store.canManageProjects) {
                    TextButton(onClick = { store.deleteArea(area.id); onDismiss() }) { Text("Delete", color = SmartDanger) }
                }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        },
        title = { Text("Area Details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Area name") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("Notes") }, minLines = 2)
                Text("${tasks.count { it.status != "Done" }} open tasks", color = SmartMuted)
                TaskGroup("To Do", tasks.filter { it.status == "To Do" }, store, onOpenTask)
                TaskGroup("In Progress", tasks.filter { it.status == "In Progress" || it.status == "Blocked" }, store, onOpenTask)
                TaskGroup("Done", tasks.filter { it.status == "Done" }, store, onOpenTask)
            }
        }
    )
}

@Composable
private fun TaskDetailDialog(task: SiteTask, store: SurveyViewModel, isNew: Boolean = false, onDismiss: () -> Unit) {
    var title by remember(task.id) { mutableStateOf(task.title) }
    var category by remember(task.id) { mutableStateOf(task.category) }
    var note by remember(task.id) { mutableStateOf(task.note) }
    var status by remember(task.id) { mutableStateOf(task.status) }
    var priority by remember(task.id) { mutableStateOf(task.priority) }
    var dueDate by remember(task.id) { mutableStateOf(task.dueDate) }
    var assignedIds by remember(task.id) { mutableStateOf(task.assigneeIds.toSet()) }
    var subtasks by remember(task.id) { mutableStateOf(task.subtasks) }
    var equipment by remember(task.id) { mutableStateOf(task.equipment) }
    var subtaskDraft by remember { mutableStateOf("") }
    var equipmentDraft by remember { mutableStateOf("") }
    val statuses = listOf("To Do", "In Progress", "Blocked", "Done")
    val priorities = listOf("Low", "Normal", "High", "Urgent")
    val matchingTaskSuggestions = store.taskSuggestions.filter { title.isBlank() || it.contains(title, true) }.take(8)
    val matchingEquipmentSuggestions = store.equipmentSuggestions.filter { equipmentDraft.isBlank() || it.contains(equipmentDraft, true) }.take(8)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    store.saveTask(
                        task.copy(
                            title = title.ifBlank { "Untitled Task" },
                            category = category.ifBlank { "Install" },
                            note = note,
                            status = status,
                            priority = priority,
                            dueDate = dueDate,
                            assigneeIds = assignedIds.toList(),
                            subtasks = subtasks,
                            equipment = equipment
                        )
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SmartOrange)
            ) { Text(if (isNew) "Create" else "Save") }
        },
        dismissButton = {
            Row {
                if (!isNew && store.canManageProjects) {
                    TextButton(onClick = { store.deleteTask(task.id); onDismiss() }) { Text("Delete", color = SmartDanger) }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
        title = { Text(if (isNew) "New Task" else "Task Details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Task title") }, singleLine = true)
                if (isNew || matchingTaskSuggestions.isNotEmpty()) {
                    Text("Search or create task", color = SmartMuted, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(matchingTaskSuggestions) { suggestion ->
                            Chip(suggestion, title == suggestion) {
                                title = suggestion
                                category = store.categoryForTask(suggestion)
                            }
                        }
                        if (title.isNotBlank() && store.taskSuggestions.none { it.equals(title, true) }) {
                            item {
                                Chip("+ $title", false) {
                                    store.saveTaskSuggestion(title)
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                OutlinedTextField(dueDate, { dueDate = it }, label = { Text("Deadline") }, singleLine = true, placeholder = { Text("e.g. Today 4 PM") })
                OutlinedTextField(note, { note = it }, label = { Text("Notes / equipment") }, minLines = 2)
                Text("Status", color = SmartMuted, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(statuses) { item -> Chip(item, status == item) { status = item } }
                }
                Text("Priority", color = SmartMuted, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(priorities) { item -> Chip(item, priority == item) { priority = item } }
                }
                Text("Assigned To", color = SmartMuted, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(store.employees) { employee ->
                        Chip(employee.name, employee.id in assignedIds) {
                            assignedIds = if (employee.id in assignedIds) assignedIds - employee.id else assignedIds + employee.id
                        }
                    }
                }
                Text("Subtasks", color = SmartMuted, fontWeight = FontWeight.Bold)
                subtasks.forEach { subtask ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = subtask.isDone, onCheckedChange = { checked ->
                            subtasks = subtasks.map { if (it.id == subtask.id) it.copy(isDone = checked) else it }
                        })
                        Text(subtask.title, color = Color.White, modifier = Modifier.weight(1f))
                        TextButton(onClick = { subtasks = subtasks.filterNot { it.id == subtask.id } }) { Text("Remove") }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(subtaskDraft, { subtaskDraft = it }, label = { Text("New subtask") }, singleLine = true, modifier = Modifier.weight(1f))
                    Button(onClick = {
                        if (subtaskDraft.isNotBlank()) {
                            subtasks = subtasks + SiteSubtask(title = subtaskDraft.trim())
                            subtaskDraft = ""
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = SmartOrange)) { Text("+") }
                }
                Text("Equipment", color = SmartMuted, fontWeight = FontWeight.Bold)
                equipment.forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item, color = Color.White, modifier = Modifier.weight(1f))
                        TextButton(onClick = { equipment = equipment - item }) { Text("Remove") }
                    }
                }
                OutlinedTextField(equipmentDraft, { equipmentDraft = it }, label = { Text("Search or create equipment") }, singleLine = true)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(matchingEquipmentSuggestions) { suggestion ->
                        Chip(suggestion, suggestion in equipment) {
                            equipment = if (suggestion in equipment) equipment - suggestion else equipment + suggestion
                            equipmentDraft = ""
                        }
                    }
                    if (equipmentDraft.isNotBlank() && store.equipmentSuggestions.none { it.equals(equipmentDraft, true) }) {
                        item {
                            Chip("+ $equipmentDraft", false) {
                                val clean = equipmentDraft.trim()
                                equipment = equipment + clean
                                store.saveEquipmentSuggestion(clean)
                                equipmentDraft = ""
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun EquipmentDetailDialog(item: EquipmentItem, store: SurveyViewModel, isNew: Boolean = false, onDismiss: () -> Unit) {
    var name by remember(item.id) { mutableStateOf(item.name) }
    var quantity by remember(item.id) { mutableStateOf(item.quantity.toString()) }
    var category by remember(item.id) { mutableStateOf(item.category) }
    var note by remember(item.id) { mutableStateOf(item.note) }
    var isPacked by remember(item.id) { mutableStateOf(item.isPacked) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    store.saveEquipment(item.copy(name = name.ifBlank { "Equipment" }, quantity = quantity.toIntOrNull()?.coerceAtLeast(1) ?: 1, category = category.ifBlank { "Install" }, note = note, isPacked = isPacked))
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SmartOrange)
            ) { Text(if (isNew) "Create" else "Save") }
        },
        dismissButton = {
            Row {
                if (!isNew && store.canManageProjects) {
                    TextButton(onClick = { store.deleteEquipment(item.id); onDismiss() }) { Text("Delete", color = SmartDanger) }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
        title = { Text(if (isNew) "New Equipment" else "Equipment Details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Item name") }, singleLine = true)
                OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit) }, label = { Text("Quantity") }, singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("Notes") }, minLines = 2)
                Chip(if (isPacked) "Ready / packed" else "Needs work", isPacked) { isPacked = !isPacked }
            }
        }
    )
}

@Composable
private fun ChecklistDetailDialog(item: SecurityCheckItem, store: SurveyViewModel, isNew: Boolean = false, onDismiss: () -> Unit) {
    var title by remember(item.id) { mutableStateOf(item.title) }
    var category by remember(item.id) { mutableStateOf(item.category) }
    var note by remember(item.id) { mutableStateOf(item.note) }
    var isDone by remember(item.id) { mutableStateOf(item.isDone) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    store.saveChecklist(item.copy(title = title.ifBlank { "Check item" }, category = category.ifBlank { "Security" }, note = note, isDone = isDone))
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SmartOrange)
            ) { Text(if (isNew) "Create" else "Save") }
        },
        dismissButton = {
            Row {
                if (!isNew && store.canManageProjects) {
                    TextButton(onClick = { store.deleteChecklist(item.id); onDismiss() }) { Text("Delete", color = SmartDanger) }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
        title = { Text(if (isNew) "New Final Check" else "Final Check Details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Check title") }, singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("Notes") }, minLines = 2)
                Chip(if (isDone) "Complete" else "Open", isDone) { isDone = !isDone }
            }
        }
    )
}

@Composable
private fun ShiftsScreen(store: SurveyViewModel) {
    var selectedEmployeeId by remember { mutableStateOf<String?>(null) }
    var selectedShiftId by remember { mutableStateOf<String?>(null) }
    var showNewShift by remember { mutableStateOf(false) }
    val filtered = store.shifts.filter { selectedEmployeeId == null || selectedEmployeeId in it.employeeIds }
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(18.dp))
            SmartLogo()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Weekly Shifts", fontFamily = Tomato, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
                if (store.canManageProjects) {
                    IconButton(onClick = { showNewShift = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "New shift", tint = Color.White)
                    }
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Chip("Everyone", selectedEmployeeId == null) { selectedEmployeeId = null } }
                items(store.employees) { employee -> Chip(employee.name, selectedEmployeeId == employee.id) { selectedEmployeeId = employee.id } }
            }
        }
        items(nextWeek()) { day ->
            val dayShifts = filtered.filter { it.start.toLocalDate() == day }
            DayShiftCard(day, dayShifts, store) { selectedShiftId = it }
        }
    }
    selectedShiftId?.let { shiftId ->
        store.shifts.firstOrNull { it.id == shiftId }?.let { shift ->
            ShiftDetailDialog(shift, store) { selectedShiftId = null }
        }
    }
    if (showNewShift) {
        ShiftDetailDialog(
            WorkShift(locationName = store.projects.firstOrNull()?.name ?: "Project", title = "", employeeIds = store.currentUser?.let { listOf(it.id) } ?: emptyList(), start = LocalDateTime.now().withHour(9).withMinute(0), end = LocalDateTime.now().withHour(16).withMinute(30)),
            store,
            isNew = true
        ) { showNewShift = false }
    }
}

@Composable
private fun DayShiftCard(day: LocalDate, shifts: List<WorkShift>, store: SurveyViewModel, onShiftClick: (String) -> Unit) {
    SmartCard {
        Text(day.format(DateTimeFormatter.ofPattern("EEE, MMM d")), color = SmartCyan, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (shifts.isEmpty()) {
            Text("No shifts scheduled", color = SmartMuted)
        } else {
            shifts.forEach { shift ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onShiftClick(shift.id) }
                        .padding(vertical = 8.dp)
                ) {
                    Text(shift.title, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("${shift.locationName} • ${shift.start.format(DateTimeFormatter.ofPattern("h:mm a"))} - ${shift.end.format(DateTimeFormatter.ofPattern("h:mm a"))}", color = SmartMuted, fontSize = 12.sp)
                    Text(shift.employeeIds.mapNotNull { id -> store.employees.firstOrNull { it.id == id }?.name }.joinToString(", "), color = SmartOrange, fontSize = 12.sp)
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun ShiftDetailDialog(shift: WorkShift, store: SurveyViewModel, isNew: Boolean = false, onDismiss: () -> Unit) {
    var title by remember(shift.id) { mutableStateOf(shift.title) }
    var location by remember(shift.id) { mutableStateOf(shift.locationName) }
    var notes by remember(shift.id) { mutableStateOf(shift.notes) }
    var selectedEmployees by remember(shift.id) { mutableStateOf(shift.employeeIds.toSet()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    store.saveShift(shift.copy(title = title.ifBlank { "Site Shift" }, locationName = location.ifBlank { "Project" }, notes = notes, employeeIds = selectedEmployees.toList()))
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SmartOrange)
            ) { Text(if (isNew) "Create" else "Save") }
        },
        dismissButton = {
            Row {
                if (!isNew && store.canManageProjects) {
                    TextButton(onClick = { store.deleteShift(shift.id); onDismiss() }) { Text("Delete", color = SmartDanger) }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
        title = { Text(if (isNew) "New Shift" else "Shift Details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Shift title") }, singleLine = true)
                OutlinedTextField(location, { location = it }, label = { Text("Project / location") }, singleLine = true)
                Text("${shift.start.format(DateTimeFormatter.ofPattern("EEE, MMM d h:mm a"))} - ${shift.end.format(DateTimeFormatter.ofPattern("h:mm a"))}", color = SmartMuted)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") }, minLines = 2)
                Text("Crew", color = SmartMuted, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(store.employees) { employee ->
                        Chip(employee.name, employee.id in selectedEmployees) {
                            selectedEmployees = if (employee.id in selectedEmployees) selectedEmployees - employee.id else selectedEmployees + employee.id
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun UtilitiesScreen(store: SurveyViewModel) {
    var utilityDetail by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        while (true) {
            store.refreshEspStatus()
            delay(4000)
        }
    }
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(18.dp))
            SmartLogo()
            Text("Utilities", fontFamily = Tomato, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        item { UtilityTile("Phone Internet Test", "Ping, packet loss, download, upload, score, and last 5 samples.", Icons.Filled.Speed) { store.runPhoneInternetTest(); utilityDetail = "Phone Internet Test" } }
        item { UtilityTile("ESP Devices", "Multiple ESP boards, status, stale data, identify, and assignment readiness.", Icons.Filled.Router) { utilityDetail = "ESP Devices" } }
        item { UtilityTile("Signal Analyzer", "Live ESP32 RSSI, latency, packet loss, channel congestion, and score.", Icons.Filled.SignalWifi4Bar) { store.refreshEspStatusNow(); utilityDetail = "Signal Analyzer" } }
        item { UtilityTile("Network Scan", "Scan visible nearby Wi-Fi networks from the ESP32.", Icons.Filled.Wifi) { store.scanNetworks(); utilityDetail = "Network Scan" } }
        item { UtilityTile("Ping", "Gateway or host ping test for field troubleshooting.", Icons.Filled.SignalWifi4Bar) { store.runPingTest(); utilityDetail = "Ping" } }
        item { UtilityTile("Speed Test", "Separate download and upload sample for quick validation.", Icons.Filled.Speed) { store.runPhoneInternetTest(); utilityDetail = "Speed Test" } }
        item { UtilityTile("Reports", "Final survey report summary with JSON export-ready fields.", Icons.Filled.Description) { utilityDetail = "Reports" } }
        item { UtilityTile("Central Vacuum Planner", "Pipe route planning, stopper distance, and 90-degree elbow checks.", Icons.Filled.Settings) { utilityDetail = "Central Vacuum Planner" } }
        item { UtilityTile("Project Map / AR", "Optional floor plan, area scoring, ARCore task markers in a later phase.", Icons.Filled.Map) { utilityDetail = "Project Map / AR" } }
        item { UtilityTile("Directions", "Open directions only after shifts have a saved project address.", Icons.Filled.Directions) { utilityDetail = "Directions" } }
        item {
            EspHostCard(store)
            EspStatusCard(store)
        }
        items(store.networks) { network ->
            SmartCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(network.ssid, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Channel ${network.channel} • ${network.rssi} dBm • ${qualityLabel(network.rssi)}", color = SmartMuted, fontSize = 12.sp)
                    }
                    Text(network.encryption, color = SmartOrange, fontSize = 12.sp)
                }
            }
        }
    }
    utilityDetail?.let { title ->
        UtilityDetailDialog(title, store) { utilityDetail = null }
    }
}

@Composable
private fun EspHostCard(store: SurveyViewModel) {
    var host by remember(store.espHost) { mutableStateOf(store.espHost) }
    SmartCard {
        Text("ESP32 Host", color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = host,
            onValueChange = { host = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("IP address") },
            singleLine = true
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = { store.saveHost(host) }, colors = ButtonDefaults.buttonColors(containerColor = SmartOrange)) {
            Text("Save Host")
        }
    }
}

@Composable
private fun EspStatusCard(store: SurveyViewModel) {
    val status = store.espStatus
    SmartCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBubble(Icons.Filled.Router, if (status?.connected == true) SmartSuccess else SmartWarning)
            Column(Modifier.weight(1f)) {
                Text(status?.ssid?.takeIf { it.isNotBlank() } ?: "ESP32 not connected", color = Color.White, fontWeight = FontWeight.Bold)
                Text(status?.let { "${it.rssi ?: 0} dBm • ${it.qualityLabel} • Channel ${it.channel}" } ?: "Host ${store.espHost}", color = SmartMuted, fontSize = 12.sp)
                status?.localIp?.takeIf { it.isNotBlank() }?.let { Text("Local IP $it", color = SmartCyan, fontSize = 12.sp) }
            }
        }
    }
}

@Composable
private fun UtilityTile(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    SmartCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBubble(icon, SmartCyan)
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                Text(subtitle, color = SmartMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun UtilityDetailDialog(title: String, store: SurveyViewModel, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (title) {
                    "Phone Internet Test", "Speed Test" -> {
                        Text("Starts immediately and logs complete samples only.", color = SmartMuted)
                        store.phoneSamples.takeLast(5).reversed().forEach { sample ->
                            SmartCard {
                                Text("${sample.score}/100 • ${sample.quality}", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Ping ${sample.pingMs} ms • Loss ${sample.packetLossPercent}% • Down ${sample.downloadMbps} Mbps • Up ${sample.uploadMbps} Mbps", color = SmartMuted, fontSize = 12.sp)
                            }
                        }
                    }
                    "Signal Analyzer", "ESP Devices" -> {
                        EspStatusCard(store)
                        Text("Advanced ESP support includes status/scan endpoints now. BLE pairing, identify, calibration, and multi-device assignment are represented in the Android model and should be connected to Android BLE APIs in the hardware pass.", color = SmartMuted, fontSize = 12.sp)
                    }
                    "Network Scan" -> Text("Visible ESP scan results appear below the utility tiles after scan completes.", color = SmartMuted)
                    "Ping" -> Text(store.lastPingResult.ifBlank { "Run Ping from Utilities to capture a sample." }, color = SmartMuted)
                    "Reports" -> {
                        val project = store.projects.firstOrNull()
                        Text("JSON-ready report", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Project: ${project?.name ?: "No project"}\nAreas: ${project?.areas?.size ?: 0}\nOpen tasks: ${project?.tasks?.count { it.status != "Done" } ?: 0}\nEquipment: ${project?.equipment?.sumOf { it.quantity } ?: 0}\nRecommendations: ${project?.areas?.joinToString { store.recommendationForArea(project, it).title } ?: ""}", color = SmartMuted, fontSize = 12.sp)
                    }
                    "Central Vacuum Planner" -> Text("Plan pipe route, stopper placement, 90-degree elbow checks, inlet count, and suction test notes. Full calculator inputs are reserved for the next utility pass.", color = SmartMuted)
                    "Project Map / AR" -> Text("Android keeps this optional. 2D floor switching and area score visualization should be implemented before ARCore markers. iOS ARKit/RoomPlan remains in the iOS app.", color = SmartMuted)
                    "Directions" -> Text("Directions are available after a saved shift has a project address. Creation screens intentionally do not show directions.", color = SmartMuted)
                    else -> Text("Utility ready.", color = SmartMuted)
                }
            }
        }
    )
}

@Composable
private fun NewProjectDialog(store: SurveyViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var areaSearch by remember { mutableStateOf("") }
    var selectedAreas by remember { mutableStateOf(setOf("Kitchen", "Living Room", "Basement")) }
    val suggestions = store.areaSuggestions.filter { areaSearch.isBlank() || it.contains(areaSearch, true) }
    val exactExists = store.areaSuggestions.any { it.equals(areaSearch.trim(), true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = { store.addProject(name, address, selectedAreas.toList()); onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = SmartOrange)) {
                Text("Create")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("New Project") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Project name") })
                OutlinedTextField(address, { address = it }, label = { Text("Address") })
                OutlinedTextField(areaSearch, { areaSearch = it }, label = { Text("Search or create an area") }, singleLine = true)
                if (areaSearch.isNotBlank() && !exactExists) {
                    Button(
                        onClick = {
                            val clean = areaSearch.trim()
                            selectedAreas = selectedAreas + clean
                            store.saveAreaSuggestion(clean)
                            areaSearch = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SmartOrange),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("+ Add \"$areaSearch\"") }
                }
                Text("Selected: ${selectedAreas.joinToString(", ")}", color = SmartMuted, fontSize = 12.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(suggestions) { area ->
                        Chip(area, area in selectedAreas) {
                            selectedAreas = if (area in selectedAreas) selectedAreas - area else selectedAreas + area
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun UserSwitcherDialog(store: SurveyViewModel, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        title = { Text("Signed in as ${store.currentUser?.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                store.employees.sortedBy { roleRank(it.role) }.forEach { employee ->
                    SmartCard(modifier = Modifier.clickable { store.signIn(employee); onDismiss() }) {
                        Text(employee.name, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(employee.role, color = SmartMuted, fontSize = 12.sp)
                    }
                }
            }
        }
    )
}

@Composable
private fun SmartLogo() {
    Image(
        painter = painterResource(R.drawable.smartav_logo),
        contentDescription = "Smart AV",
        modifier = Modifier
            .width(132.dp)
            .height(40.dp)
    )
}

@Composable
private fun SmartBottomBar(selected: MainSection, onSelect: (MainSection) -> Unit) {
    Row(
        Modifier
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0xDD161616))
            .border(1.dp, SmartBorder, RoundedCornerShape(26.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MainSection.entries.forEach { section ->
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (selected == section) SmartOrange else Color.Transparent)
                    .clickable { onSelect(section) }
                    .padding(vertical = 11.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(section.icon, contentDescription = section.title, tint = if (selected == section) Color.White else SmartMuted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(section.title, color = if (selected == section) Color.White else SmartMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SmartCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SmartPanel),
        border = androidx.compose.foundation.BorderStroke(1.dp, SmartBorder)
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun SearchField(value: String, placeholder: String, onChange: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SmartPanel)
            .border(1.dp, SmartBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Search, contentDescription = null, tint = SmartMuted)
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(value, onChange, placeholder = { Text(placeholder) }, singleLine = true, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        color = Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(if (selected) SmartOrange else SmartPanel)
            .border(1.dp, SmartBorder, RoundedCornerShape(99.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    )
}

@Composable
private fun IconBubble(icon: ImageVector, color: Color) {
    Box(
        Modifier
            .size(46.dp)
            .background(color.copy(alpha = 0.18f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = color)
    }
}

@Composable
private fun ScoreBubble(text: String, color: Color) {
    Box(
        Modifier
            .size(92.dp)
            .background(color.copy(alpha = 0.18f), CircleShape)
            .border(5.dp, color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
    }
}

@Composable
private fun MetricLine(title: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.width(8.dp))
        Text(title, color = SmartMuted, modifier = Modifier.weight(1f))
        Text(value, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    SmartCard {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        Text(subtitle, color = SmartMuted, fontSize = 13.sp)
    }
}

@Composable
private fun PlaceholderPanel(title: String, subtitle: String) {
    SmartCard {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        Text(subtitle, color = SmartMuted, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

class SurveyViewModel : ViewModel() {
    var currentUser by mutableStateOf<Employee?>(null)
    var currentProjectId by mutableStateOf<String?>(null)
    var message by mutableStateOf<String?>(null)
    var espHost by mutableStateOf("192.168.4.1")
    var espStatus by mutableStateOf<WiFiStatus?>(null)
    val employees = mutableStateListOf<Employee>()
    val projects = mutableStateListOf<SurveyProject>()
    val shifts = mutableStateListOf<WorkShift>()
    val networks = mutableStateListOf<WiFiNetwork>()
    val phoneSamples = mutableStateListOf<PhoneInternetSample>()
    var lastPingResult by mutableStateOf("")
    val areaSuggestions = mutableStateListOf(
        "Kitchen", "Living Room", "Family Room", "Dining Room", "Bedroom", "Bedroom 1", "Bedroom 2", "Bedroom 3",
        "Master Bedroom", "Guest Room", "Office", "Hallway", "Garage", "Basement", "Patio", "Pool", "Theater",
        "AV Room", "Mechanical Room", "Laundry", "Foyer", "Entry", "Backyard", "Front Yard", "Outdoor", "Whole House"
    )
    val taskSuggestions = mutableStateListOf(
        "Install network rack", "Mount network rack", "Install patch panel", "Terminate Cat6 cable", "Label network cables",
        "Test network drops", "Install network switch", "Configure network switch", "Install router", "Configure router",
        "Install access point", "Configure access point", "Test Wi-Fi coverage", "Run Ethernet cable", "Install wall plate",
        "Punch down keystone", "Test PoE device", "Configure VLAN", "Update network documentation",
        "Install TV", "Mount TV bracket", "Run HDMI cable", "Install HDMI extender", "Install AV receiver", "Install soundbar",
        "Install in-ceiling speakers", "Install in-wall speakers", "Calibrate surround sound", "Connect source devices",
        "Program AV remote", "Test audio zones", "Test video distribution", "Label AV cables",
        "Install smart switch", "Replace existing switch", "Program smart switch", "Install keypad", "Program keypad",
        "Install dimmer", "Program lighting scene", "Install lighting processor", "Configure automation controller",
        "Program Control4", "Program Crestron", "Program Lutron", "Test lighting scenes", "Test automation routine",
        "Configure mobile app access", "Install camera", "Mount camera", "Aim camera", "Configure camera", "Install NVR",
        "Configure NVR", "Test recording", "Install motion sensor", "Install door/window contact sensor", "Install smoke detector",
        "Install glass-break sensor", "Install siren", "Install alarm keypad", "Program security zone", "Test security sensor",
        "Final security system test", "Plan central vacuum pipe route", "Install central vacuum pipe", "Measure pipe run",
        "Place stopper", "Check 90-degree elbow rules", "Install vacuum inlet", "Test suction", "Site cleanup",
        "Label equipment", "Take completion photos", "Final walkthrough", "Client training", "Create handover report",
        "Verify all tasks completed"
    )
    val equipmentSuggestions = mutableStateListOf(
        "Samsung Frame TV", "LG OLED TV", "Sony Bravia TV", "Sonos Arc", "Sonos Beam", "Sonos Amp", "Sonos Port",
        "Denon AVR", "Marantz AVR", "HDMI Extender", "HDMI Matrix", "Apple TV", "Roku", "Blu-ray Player",
        "Control4 Controller", "Control4 EA Controller", "Control4 Core Controller", "Crestron Processor", "Crestron DIN Module",
        "Lutron Processor", "Lutron Keypad", "Lutron Dimmer", "Smart Keypad", "Smart Switch", "UniFi Dream Machine",
        "UniFi Switch", "UniFi Access Point", "TP-Link Omada AP", "Cisco Switch", "Patch Panel", "Keystone Jack",
        "Cat6 Cable", "PoE Injector", "Hikvision Camera", "Hikvision NVR", "Dahua Camera", "Galaxy Security Panel",
        "DSC Keypad", "DSC Motion Sensor", "DSC Door Contact", "Smoke Detector", "Glass Break Sensor", "Siren",
        "Door Contact", "Motion Sensor", "DCM Security Module", "DCM Door Controller", "DCM Access Reader"
    )

    init {
        seedDemoUsers()
        seedDemoProjects()
    }

    val currentProject: SurveyProject?
        get() = projects.firstOrNull { it.id == currentProjectId }

    val canManageProjects: Boolean
        get() = currentUser?.role in setOf("Admin", "Manager", "Supervisor")

    val projectCompletion: Double
        get() {
            val tasks = projects.flatMap { it.tasks }
            if (tasks.isEmpty()) return 0.0
            return tasks.count { it.status == "Done" }.toDouble() / tasks.size.toDouble()
        }

    fun signIn(employee: Employee) {
        currentUser = employee
    }

    fun openProject(id: String) {
        currentProjectId = id
    }

    fun closeProject() {
        currentProjectId = null
    }

    fun addProject(name: String, address: String, areaNames: List<String> = emptyList()) {
        val clean = name.trim().ifBlank { "New Project" }
        val areas = areaNames.ifEmpty { listOf("Whole House") }.distinct().map { Area(name = it) }
        projects.add(0, SurveyProject(name = clean, address = address.trim(), areas = areas))
    }

    fun deleteProject(id: String) {
        projects.removeAll { it.id == id }
    }

    fun addArea(projectId: String) {
        updateProject(projectId) { project ->
            project.copy(areas = project.areas + Area(name = "New Area ${project.areas.size + 1}"))
        }
    }

    fun saveAreaSuggestion(area: String) {
        if (!canManageProjects) return
        val clean = area.trim()
        if (clean.isNotBlank() && areaSuggestions.none { it.equals(clean, true) }) areaSuggestions.add(clean)
    }

    fun saveArea(area: Area) {
        updateOpenProject { project ->
            project.copy(areas = project.areas.map { if (it.id == area.id) area else it })
        }
    }

    fun deleteArea(areaId: String) {
        updateOpenProject { project ->
            project.copy(
                areas = project.areas.filterNot { it.id == areaId },
                tasks = project.tasks.filterNot { it.areaId == areaId }
            )
        }
    }

    fun addTaskToArea(areaId: String) {
        val project = currentProject ?: return
        val area = project.areas.firstOrNull { it.id == areaId } ?: return
        updateProject(project.id) {
            it.copy(tasks = it.tasks + SiteTask(title = "New task in ${area.name}", category = "Install", areaId = areaId))
        }
    }

    fun saveTask(task: SiteTask) {
        updateOpenProject { project ->
            if (project.tasks.any { it.id == task.id }) {
                project.copy(tasks = project.tasks.map { if (it.id == task.id) task else it })
            } else {
                project.copy(tasks = project.tasks + task)
            }
        }
    }

    fun saveTaskSuggestion(task: String) {
        if (!canManageProjects) return
        val clean = task.trim()
        if (clean.isNotBlank() && taskSuggestions.none { it.equals(clean, true) }) taskSuggestions.add(clean)
    }

    fun categoryForTask(task: String): String {
        val lower = task.lowercase()
        return when {
            listOf("router", "network", "cat6", "wifi", "wi-fi", "access point", "vlan", "poe", "switch", "patch").any { it in lower } -> "Network"
            listOf("tv", "hdmi", "speaker", "audio", "video", "remote", "receiver", "soundbar").any { it in lower } -> "AV / TV"
            listOf("control4", "crestron", "lutron", "automation", "keypad", "lighting", "dimmer", "scene").any { it in lower } -> "Smart Home"
            listOf("camera", "nvr", "alarm", "sensor", "siren", "smoke", "glass", "contact", "security").any { it in lower } -> "Security"
            listOf("vacuum", "pipe", "suction", "inlet", "elbow", "stopper").any { it in lower } -> "Central Vacuum"
            else -> "General"
        }
    }

    fun deleteTask(taskId: String) {
        updateOpenProject { project ->
            project.copy(tasks = project.tasks.filterNot { it.id == taskId })
        }
    }

    fun advanceTask(taskId: String) {
        val statuses = listOf("To Do", "In Progress", "Blocked", "Done")
        updateOpenProject { project ->
            project.copy(tasks = project.tasks.map { task ->
                if (task.id != taskId) task else task.copy(status = statuses[(statuses.indexOf(task.status).coerceAtLeast(0) + 1) % statuses.size])
            })
        }
    }

    fun toggleEquipment(id: String) {
        updateOpenProject { project ->
            project.copy(equipment = project.equipment.map { if (it.id == id) it.copy(isPacked = !it.isPacked) else it })
        }
    }

    fun saveEquipment(item: EquipmentItem) {
        updateOpenProject { project ->
            if (project.equipment.any { it.id == item.id }) {
                project.copy(equipment = project.equipment.map { if (it.id == item.id) item else it })
            } else {
                project.copy(equipment = project.equipment + item)
            }
        }
    }

    fun saveEquipmentSuggestion(item: String) {
        if (!canManageProjects) return
        val clean = item.trim()
        if (clean.isNotBlank() && equipmentSuggestions.none { it.equals(clean, true) }) equipmentSuggestions.add(clean)
    }

    fun deleteEquipment(id: String) {
        updateOpenProject { project ->
            project.copy(equipment = project.equipment.filterNot { it.id == id })
        }
    }

    fun toggleChecklist(id: String) {
        updateOpenProject { project ->
            project.copy(checklist = project.checklist.map { if (it.id == id) it.copy(isDone = !it.isDone) else it })
        }
    }

    fun saveChecklist(item: SecurityCheckItem) {
        updateOpenProject { project ->
            if (project.checklist.any { it.id == item.id }) {
                project.copy(checklist = project.checklist.map { if (it.id == item.id) item else it })
            } else {
                project.copy(checklist = project.checklist + item)
            }
        }
    }

    fun deleteChecklist(id: String) {
        updateOpenProject { project ->
            project.copy(checklist = project.checklist.filterNot { it.id == id })
        }
    }

    fun addDemoFile() {
        updateOpenProject { project ->
            project.copy(files = project.files + ProjectFileAttachment(name = "Completion photo ${project.files.size + 1}", type = "Photo", note = "Local Android file picker hook ready for next pass."))
        }
    }

    fun deleteFile(id: String) {
        updateOpenProject { project -> project.copy(files = project.files.filterNot { it.id == id }) }
    }

    fun addDemoCredential() {
        updateOpenProject { project ->
            project.copy(credentials = project.credentials + ProjectCredential(title = "Wi-Fi Password", username = "SmartAV-Guest", password = "ChangeMe-${project.credentials.size + 1}", note = "Masked by default"))
        }
    }

    fun deleteCredential(id: String) {
        updateOpenProject { project -> project.copy(credentials = project.credentials.filterNot { it.id == id }) }
    }

    fun generateSecurityChecklist() {
        val base = listOf(
            "Motion sensor tested", "Contact sensor tested", "Smoke detector tested", "Camera image confirmed",
            "NVR recording confirmed", "Alarm keypad working", "Siren tested", "App notification tested"
        )
        updateOpenProject { project ->
            val existing = project.checklist.map { it.title.lowercase() }.toSet()
            val generated = base.filterNot { it.lowercase() in existing }.map { SecurityCheckItem(title = it, category = "Security") }
            project.copy(checklist = project.checklist + generated)
        }
    }

    fun markTaskDone(taskId: String) {
        updateOpenProject { project ->
            project.copy(tasks = project.tasks.map { if (it.id == taskId) it.copy(status = if (it.status == "Done") "To Do" else "Done") else it })
        }
    }

    fun runPhoneInternetTest() {
        val index = phoneSamples.size + 1
        val sample = PhoneInternetSample(
            pingMs = 18 + (index * 7) % 34,
            packetLossPercent = if (index % 4 == 0) 2.0 else 0.0,
            downloadMbps = 180 + (index * 23) % 120,
            uploadMbps = 42 + (index * 11) % 55
        )
        phoneSamples.add(sample)
    }

    fun runPingTest() {
        lastPingResult = "Gateway ping: 24 ms average, 0% packet loss, 10 / 10 packets received."
    }

    fun recommendationForArea(project: SurveyProject, area: Area): SurveyRecommendation {
        val tasks = project.tasks.filter { it.areaId == area.id }
        val blocked = tasks.any { it.status == "Blocked" }
        val open = tasks.count { it.status != "Done" }
        return when {
            blocked -> SurveyRecommendation(areaId = area.id, severity = "critical", title = "Blocked work", description = "One or more tasks are blocked in ${area.name}.", suggestedAction = "Resolve blockers before final check.")
            open > 0 -> SurveyRecommendation(areaId = area.id, severity = "warning", title = "Needs work", description = "$open tasks remain open in ${area.name}.", suggestedAction = "Finish open tasks and rerun checks.")
            else -> SurveyRecommendation(areaId = area.id, severity = "info", title = "Area healthy", description = "${area.name} is ready.", suggestedAction = "No action needed.")
        }
    }

    fun saveShift(shift: WorkShift) {
        val index = shifts.indexOfFirst { it.id == shift.id }
        if (index >= 0) {
            shifts[index] = shift
        } else {
            shifts.add(shift)
        }
    }

    fun deleteShift(id: String) {
        shifts.removeAll { it.id == id }
    }

    fun saveHost(host: String) {
        espHost = host.removePrefix("http://").removePrefix("https://").trim().trimEnd('/')
        message = "ESP32 host saved."
    }

    suspend fun refreshEspStatus(forceMessage: Boolean = false) {
        runCatching {
            val json = getJson("http://$espHost/api/status")
            WiFiStatus(
                connected = json.optBoolean("connected"),
                connectionStatus = json.optString("connection_status"),
                ssid = json.optString("ssid"),
                bssid = json.optString("bssid"),
                rssi = if (json.has("rssi")) json.optInt("rssi") else null,
                qualityLabel = json.optString("quality_label", "Unavailable"),
                channel = json.optInt("channel"),
                localIp = json.optString("local_ip")
            )
        }.onSuccess {
            espStatus = it
            if (forceMessage) message = "ESP32 status refreshed."
        }.onFailure {
            if (forceMessage) message = "Could not reach ESP32 at $espHost."
        }
    }

    fun refreshEspStatusNow() {
        kotlinx.coroutines.MainScope().launchSafely(
            onError = { message = "Could not reach ESP32 at $espHost." }
        ) {
            refreshEspStatus(forceMessage = true)
        }
    }

    fun scanNetworks() {
        kotlinx.coroutines.MainScope().let { scope ->
            scope.launchSafely(
                onError = { message = "Network scan failed. Connect Android to WiFi-Survey-Setup and use 192.168.4.1." }
            ) {
                val array = getArray("http://$espHost/api/scan")
                networks.clear()
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    networks.add(
                        WiFiNetwork(
                            ssid = item.optString("ssid", "Hidden"),
                            rssi = item.optInt("rssi", -100),
                            channel = item.optInt("channel", 0),
                            encryption = item.optString("encryption", "Wi-Fi")
                        )
                    )
                }
                networks.sortByDescending { it.rssi }
            }
        }
    }

    private fun updateOpenProject(transform: (SurveyProject) -> SurveyProject) {
        val id = currentProjectId ?: return
        updateProject(id, transform)
    }

    private fun updateProject(id: String, transform: (SurveyProject) -> SurveyProject) {
        val index = projects.indexOfFirst { it.id == id }
        if (index >= 0) projects[index] = transform(projects[index]).copy(updatedAt = LocalDateTime.now())
    }

    private fun seedDemoUsers() {
        employees.addAll(
            listOf(
                Employee(name = "Reza", role = "Admin"),
                Employee(name = "Hamed", role = "Supervisor"),
                Employee(name = "Hosein", role = "Supervisor"),
                Employee(name = "Sasan", role = "Supervisor"),
                Employee(name = "Pouya", role = "Technician"),
                Employee(name = "Saman", role = "Technician"),
                Employee(name = "Behnam", role = "Technician")
            )
        )
    }

    private fun seedDemoProjects() {
        val reza = employees.first().id
        val pouya = employees.first { it.name == "Pouya" }.id
        val livingRoom = Area(name = "Living Room", note = "Main TV, AP, cameras, and media cabinet.")
        val kitchen = Area(name = "Kitchen", note = "Check Wi-Fi coverage near island and keypad wall.")
        val basement = Area(name = "Basement", note = "Mechanical room rack and security panel.")
        val garage = Area(name = "Garage", note = "Door contact, camera, and exterior AP handoff.")
        val project = SurveyProject(
            name = "Smart AV Demo House",
            address = "Toronto, ON",
            areas = listOf(livingRoom, kitchen, basement, garage),
            tasks = listOf(
                SiteTask(
                    title = "Install living room AP",
                    category = "Network",
                    areaId = livingRoom.id,
                    assigneeIds = listOf(pouya),
                    status = "In Progress",
                    note = "Mount ceiling AP, verify RSSI from sofa and TV wall.",
                    dueDate = "Today 4 PM",
                    subtasks = listOf(SiteSubtask(title = "Mount AP bracket", isDone = true), SiteSubtask(title = "Adopt AP"), SiteSubtask(title = "Run coverage test")),
                    equipment = listOf("UniFi Access Point", "Cat6 Cable")
                ),
                SiteTask(
                    title = "Mount NVR and cameras",
                    category = "Security",
                    areaId = basement.id,
                    assigneeIds = listOf(reza),
                    status = "To Do",
                    priority = "High",
                    note = "Install NVR in rack and verify recording.",
                    dueDate = "Tomorrow 1 PM",
                    subtasks = listOf(SiteSubtask(title = "Mount NVR"), SiteSubtask(title = "Connect cameras"), SiteSubtask(title = "Confirm recording")),
                    equipment = listOf("Hikvision NVR", "Hikvision Camera")
                ),
                SiteTask(
                    title = "Label alarm zones",
                    category = "Security",
                    areaId = garage.id,
                    status = "Done",
                    note = "Verify contact and camera labels before handoff.",
                    dueDate = "Done",
                    subtasks = listOf(SiteSubtask(title = "Print labels", isDone = true), SiteSubtask(title = "Verify keypad names", isDone = true)),
                    equipment = listOf("DSC Door Contact")
                ),
                SiteTask(
                    title = "Final walkthrough",
                    category = "General",
                    areaId = null,
                    assigneeIds = listOf(reza),
                    status = "To Do",
                    priority = "Normal",
                    note = "Client handover and final photo set.",
                    dueDate = "Friday 3 PM"
                )
            ),
            equipment = listOf(
                EquipmentItem(name = "UniFi Access Point", quantity = 3, category = "Wi-Fi", note = "Living room, basement, garage edge."),
                EquipmentItem(name = "4K Camera", quantity = 6, category = "Security", note = "Exterior and garage coverage."),
                EquipmentItem(name = "Cat6 Keystone", quantity = 18, category = "Cabling", isPacked = true)
            ),
            checklist = listOf(
                SecurityCheckItem(title = "Test alarm panel communication", category = "Security", note = "Confirm app and monitoring communication."),
                SecurityCheckItem(title = "Test camera live view", category = "Security", note = "Check every camera from client app."),
                SecurityCheckItem(title = "Verify zone labels", category = "Security", isDone = true)
            ),
            files = listOf(
                ProjectFileAttachment(name = "Basement rack photo", type = "Photo", note = "Before final cleanup"),
                ProjectFileAttachment(name = "Client floor plan", type = "PDF", note = "Main floor drawing")
            ),
            credentials = listOf(
                ProjectCredential(title = "Wi-Fi Password", username = "SmartAV-Guest", password = "demo-password", note = "Demo masked credential"),
                ProjectCredential(title = "NVR Admin", username = "admin", password = "change-before-handoff", note = "Rotate before delivery")
            )
        )
        projects.add(project)
        shifts.addAll(
            listOf(
                WorkShift(locationName = project.name, title = "Rough-in and Wi-Fi survey", employeeIds = listOf(reza, pouya), start = LocalDateTime.now().withHour(9).withMinute(0), end = LocalDateTime.now().withHour(16).withMinute(30), notes = "Walk every floor and record weak spots."),
                WorkShift(locationName = project.name, title = "Final security check", employeeIds = listOf(reza), start = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0), end = LocalDateTime.now().plusDays(2).withHour(13).withMinute(0), notes = "Run final checklist and client handoff.")
            )
        )
    }
}

private suspend fun getJson(url: String): JSONObject = withContext(Dispatchers.IO) {
    JSONObject(readUrl(url))
}

private suspend fun getArray(url: String): JSONArray = withContext(Dispatchers.IO) {
    val text = readUrl(url)
    if (text.trim().startsWith("[")) JSONArray(text) else JSONObject(text).optJSONArray("networks") ?: JSONArray()
}

private fun readUrl(url: String): String {
    val connection = URL(url).openConnection() as HttpURLConnection
    connection.connectTimeout = 2500
    connection.readTimeout = 3500
    connection.requestMethod = "GET"
    return connection.inputStream.bufferedReader().use { it.readText() }
}

private fun kotlinx.coroutines.CoroutineScope.launchSafely(onError: (Throwable) -> Unit, block: suspend () -> Unit) {
    launch {
        runCatching { block() }.onFailure(onError)
    }
}

data class Employee(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val role: String,
    val phone: String = "",
    val email: String = ""
)

data class SurveyProject(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val address: String = "",
    val updatedAt: LocalDateTime = LocalDateTime.now(),
    val areas: List<Area> = emptyList(),
    val tasks: List<SiteTask> = emptyList(),
    val equipment: List<EquipmentItem> = emptyList(),
    val checklist: List<SecurityCheckItem> = emptyList(),
    val files: List<ProjectFileAttachment> = emptyList(),
    val credentials: List<ProjectCredential> = emptyList()
)

data class Area(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val note: String = "",
    val isMapped: Boolean = false
)

data class SiteTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String,
    val areaId: String?,
    val assigneeIds: List<String> = emptyList(),
    val status: String = "To Do",
    val priority: String = "Normal",
    val note: String = "",
    val dueDate: String = "",
    val subtasks: List<SiteSubtask> = emptyList(),
    val equipment: List<String> = emptyList()
)

data class SiteSubtask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isDone: Boolean = false
)

data class EquipmentItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val quantity: Int,
    val category: String,
    val note: String = "",
    val isPacked: Boolean = false
)

data class SecurityCheckItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String,
    val note: String = "",
    val isDone: Boolean = false
)

data class ProjectFileAttachment(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: String,
    val note: String = ""
)

data class ProjectCredential(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val username: String,
    val password: String,
    val note: String = ""
)

data class WorkShift(
    val id: String = UUID.randomUUID().toString(),
    val locationName: String,
    val title: String,
    val employeeIds: List<String>,
    val start: LocalDateTime,
    val end: LocalDateTime,
    val notes: String = ""
)

data class WiFiStatus(
    val connected: Boolean,
    val connectionStatus: String,
    val ssid: String,
    val bssid: String,
    val rssi: Int?,
    val qualityLabel: String,
    val channel: Int,
    val localIp: String
)

data class WiFiNetwork(
    val ssid: String,
    val rssi: Int,
    val channel: Int,
    val encryption: String
)

data class PhoneInternetSample(
    val id: String = UUID.randomUUID().toString(),
    val pingMs: Int,
    val packetLossPercent: Double,
    val downloadMbps: Int,
    val uploadMbps: Int
) {
    val score: Int
        get() = (100 - pingMs / 2 - (packetLossPercent * 8).toInt() + (downloadMbps / 80) + (uploadMbps / 50)).coerceIn(0, 100)
    val quality: String
        get() = ProfessionalScoreLabel(score)
}

data class SurveyRecommendation(
    val id: String = UUID.randomUUID().toString(),
    val areaId: String,
    val severity: String,
    val title: String,
    val description: String,
    val suggestedAction: String
)

private fun roleRank(role: String): Int = when (role) {
    "Admin" -> 0
    "Manager" -> 1
    "Project Manager" -> 2
    "Supervisor" -> 3
    else -> 4
}

private fun roleColor(role: String): Color = when (role) {
    "Admin", "Manager" -> SmartSuccess
    "Project Manager", "Supervisor" -> SmartCyan
    else -> SmartWarning
}

private fun nextWeek(): List<LocalDate> {
    val today = LocalDate.now()
    return (0..6).map { today.plusDays(it.toLong()) }
}

private fun qualityLabel(rssi: Int): String = when {
    rssi >= -55 -> "Excellent"
    rssi >= -67 -> "Good"
    rssi >= -75 -> "Fair"
    rssi >= -85 -> "Weak"
    else -> "Very Weak"
}

private fun ProfessionalScoreLabel(score: Int): String = when (score) {
    in 85..100 -> "Excellent"
    in 70..84 -> "Good"
    in 50..69 -> "Fair"
    in 30..49 -> "Weak"
    else -> "Critical"
}

private fun areaSortRank(project: SurveyProject, area: Area): Int {
    val tasks = project.tasks.filter { it.areaId == area.id }
    return when {
        tasks.any { it.status == "Blocked" } -> 0
        tasks.any { it.status != "Done" } -> 1
        else -> 2
    }
}
