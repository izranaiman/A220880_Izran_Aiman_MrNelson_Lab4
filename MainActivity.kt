package com.example.a220880_mrnelson_lab4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a220880_mrnelson_lab4.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

// Brand Colors (kept for dramatic header and nav bar)
val DeepAbyss = Color(0xFF0F172A)
val AquaBright = Color(0xFF06B6D4)

// Navigation Routes
object Routes {
    const val HOME = "home"
    const val SITES = "sites"
    const val ADD_SITE = "add_site"
    const val PROFILE = "profile"
}

// Data Class (Task 2)
data class Site(
    val name: String,
    val dateAdded: String = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
)

// ViewModel (Task 2)
class HydroViewModel : androidx.lifecycle.ViewModel() {
    private val _sites = mutableStateListOf<Site>()
    val sites: List<Site> = _sites

    fun addSite(name: String) {
        _sites.add(Site(name = name))
    }

    fun removeSite(site: Site) {
        _sites.remove(site)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HydroPulseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: HydroViewModel = viewModel()

    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(navController, viewModel)
            }
            composable(Routes.SITES) {
                SitesScreen(navController, viewModel)
            }
            composable(Routes.ADD_SITE) {
                AddSiteScreen(navController, viewModel)
            }
            composable(Routes.PROFILE) {
                ProfileScreen(navController)
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        Routes.HOME to Icons.Default.Home,
        Routes.SITES to Icons.Default.LocationOn,
        Routes.ADD_SITE to Icons.Default.Add,
        Routes.PROFILE to Icons.Default.Person
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = DeepAbyss,
        contentColor = Color.White,
        tonalElevation = 8.dp
    ) {
        items.forEach { (route, icon) ->
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = route,
                        tint = if (currentRoute == route) AquaBright else Color.White.copy(alpha = 0.6f)
                    )
                },
                selected = currentRoute == route,
                onClick = {
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AquaBright,
                    unselectedIconColor = Color.White.copy(alpha = 0.6f),
                    indicatorColor = Color.White.copy(alpha = 0.1f)
                )
            )
        }
    }
}

// ------------------------------------------------------------
// Screen 1: Home (based on original HydroPulseScreen)
// ------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: HydroViewModel) {
    var isSyncing by remember { mutableStateOf(false) }
    var isSitesCardExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(isSyncing) {
        if (isSyncing) {
            kotlinx.coroutines.delay(3000)
            isSyncing = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp))
                    .background(DeepAbyss)
                    .padding(24.dp)
            ) {
                Column {
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Hydro Pulse",
                                color = MaterialTheme.colorScheme.primaryContainer,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Rust Aiman",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E293B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 90.dp, start = 24.dp, end = 24.dp)
            ) {
                // Action Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    ElevatedCard(
                        modifier = Modifier
                            .weight(1f)
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                )
                            )
                            .clickable { isSitesCardExpanded = !isSitesCardExpanded },
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Sites",
                                    colorFilter = ColorFilter.tint(Color.White),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Column {
                                Text(
                                    "Water\nSites",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "${viewModel.sites.size} Active (Tap)",
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                                    fontSize = 12.sp
                                )
                            }

                            if (isSitesCardExpanded) {
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f))
                                Spacer(modifier = Modifier.height(8.dp))
                                viewModel.sites.take(3).forEach { site ->
                                    Text(
                                        "• ${site.name}",
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontSize = 14.sp
                                    )
                                }
                                if (viewModel.sites.size > 3) {
                                    Text(
                                        "• ...",
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SmallActionCard("Surveys", "Pending: 3", Icons.Default.List)
                        SmallActionCard("Assets", "Check Pumps", Icons.Default.Build)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Quick Add Section
                Text(
                    text = "Quick Add Site",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(Routes.ADD_SITE) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.AddCircle,
                                contentDescription = "Add",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Add a new water site", fontSize = 16.sp)
                        }
                        Icon(
                            Icons.Default.KeyboardArrowRight,
                            contentDescription = "Go",
                            tint = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(120.dp))
            }
        }

        // Sync Hub
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 190.dp)
                .size(140.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.background)
                .padding(8.dp)
                .clickable { isSyncing = !isSyncing }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(if (isSyncing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        imageVector = if (isSyncing) Icons.Default.Refresh else Icons.Default.CheckCircle,
                        contentDescription = "Sync",
                        colorFilter = ColorFilter.tint(if (isSyncing) Color.White else MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isSyncing) "Syncing..." else "100%",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = if (isSyncing) Color.White else DeepAbyss
                    )
                    if (!isSyncing) {
                        Text("Up to date", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------
// Screen 2: Sites List
// ------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SitesScreen(navController: NavController, viewModel: HydroViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "All Water Sites",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DeepAbyss,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Inside SitesScreen, replace the empty-state icon block
        if (viewModel.sites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No sites added yet", color = Color.Gray, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { navController.navigate(Routes.ADD_SITE) },
                        colors = ButtonDefaults.buttonColors(containerColor = AquaBright)
                    ) {
                        Text("Add First Site")
                    }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(viewModel.sites, key = { it.name + it.dateAdded }) { site ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(site.name, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                                Text("Added: ${site.dateAdded}", fontSize = 12.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { viewModel.removeSite(site) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------
// Screen 3: Add Site
// ------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSiteScreen(navController: NavController, viewModel: HydroViewModel) {
    var siteName by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Log New Site",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DeepAbyss,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedTextField(
            value = siteName,
            onValueChange = { siteName = it },
            label = { Text("Site Name") },
            placeholder = { Text("e.g., Sungai Langat") },
            leadingIcon = {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (siteName.isNotBlank()) {
                    viewModel.addSite(siteName)
                    siteName = ""
                    showSuccess = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DeepAbyss),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Add Site", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        if (showSuccess) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE0F2F1))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓ Site added successfully!",
                    color = Color(0xFF00695C),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            LaunchedEffect(showSuccess) {
                kotlinx.coroutines.delay(2000)
                showSuccess = false
                navController.navigate(Routes.SITES) {
                    popUpTo(Routes.ADD_SITE) { inclusive = true }
                }
            }
        }
    }
}

// ------------------------------------------------------------
// Screen 4: Profile
// ------------------------------------------------------------
@Composable
fun ProfileScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(DeepAbyss),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Person,
                contentDescription = "Profile",
                tint = Color.White,
                modifier = Modifier.size(64.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Rust Aiman", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Hydrologist", fontSize = 16.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ProfileRow("Email", "rust.aiman@hydropulse.my")
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                ProfileRow("Phone", "+60 12-345 6789")
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                ProfileRow("Department", "Water Quality")
            }
        }
    }
}

@Composable
fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontWeight = FontWeight.Medium, color = Color.Gray)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

// Reusable Component
@Composable
fun SmallActionCard(title: String, subtitle: String, icon: ImageVector) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = "Go",
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
        }
    }
}