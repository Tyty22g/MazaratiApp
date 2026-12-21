package com.mazarati.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.mazarati.app.notifications.NotificationWorker
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit
import com.mazarati.app.data.db.DatabaseHelper
import com.mazarati.app.data.model.GitHubSyncManager
import com.mazarati.app.data.model.Shrine
import com.mazarati.app.notifications.NotificationHelper
import com.mazarati.app.prayer.PrayerTimeCalculator
import com.mazarati.app.ui.screens.*
import com.mazarati.app.ui.theme.EmeraldPrimary
import com.mazarati.app.ui.theme.GoldAccent
import com.mazarati.app.ui.theme.MazaratiTheme

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificationHelper.createChannels(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val dbHelper = DatabaseHelper(this)
        val todayEvent = dbHelper.getTodayEvent()
        val prefs = getSharedPreferences("mazarati_prefs", Context.MODE_PRIVATE)
        val initialCityIndex = prefs.getInt("selected_city_index", 0)
        val initialCity = PrayerTimeCalculator.defaultCities.getOrElse(initialCityIndex) {
            PrayerTimeCalculator.defaultCities.first()
        }
        val initialDark = prefs.getBoolean("dark_theme", true)

        if (prefs.getBoolean("prayer_notifications", true)) {
            NotificationHelper.scheduleDailyPrayerAlarms(this, initialCity)
        }

        val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "mazarati_notif_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )

        setContent {
            var showSplash by remember { mutableStateOf(true) }
            var isDarkTheme by remember { mutableStateOf(initialDark) }
            var currentRoute by remember { mutableStateOf("home") }
            var duasCategory by remember { mutableStateOf("الأدعية") }
            var openPrayerDetail by remember { mutableStateOf(false) }
            var selectedCity by remember { mutableStateOf(initialCity) }
            var remoteShrines by remember { mutableStateOf<List<Shrine>>(emptyList()) }

            LaunchedEffect(Unit) {
                delay(1800)
                showSplash = false
            }

            LaunchedEffect(Unit) {
                GitHubSyncManager.reportFirstLaunchLocation(this@MainActivity)
                GitHubSyncManager.fetchRemoteContent()?.let { (shrines, _, _) ->
                    remoteShrines = shrines
                }
            }

            if (currentRoute != "home") {
                BackHandler { currentRoute = "home" }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MazaratiTheme(darkTheme = isDarkTheme) {
                    if (showSplash) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(EmeraldPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_app_logo),
                                    contentDescription = "الكفين",
                                    modifier = Modifier
                                        .size(140.dp)
                                        .clip(RoundedCornerShape(28.dp))
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "الكفين - مزاراتنا",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "القرآن الكريم • مواقيت الصلاة • المزارات والبثوث",
                                    color = GoldAccent,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    } else {
                    Scaffold(
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = {
                                    Text(
                                        text = "الكفين - مزاراتنا",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                },
                                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                    containerColor = EmeraldPrimary
                                )
                            )
                        },
                        bottomBar = {
                            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                                val items = listOf(
                                    NavItem("home", "الرئيسية", Icons.Rounded.Home),
                                    NavItem("sections", "الأقسام", Icons.Rounded.GridView),
                                    NavItem("shrines", "مزاراتنا", Icons.Rounded.Mosque),
                                    NavItem("notifications", "الإعدادات", Icons.Rounded.Settings)
                                )
                                items.forEach { item ->
                                    NavigationBarItem(
                                        selected = currentRoute == item.route,
                                        onClick = {
                                            openPrayerDetail = false
                                            currentRoute = item.route
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = EmeraldPrimary,
                                            selectedTextColor = EmeraldPrimary,
                                            indicatorColor = GoldAccent.copy(alpha = 0.25f)
                                        )
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            when (currentRoute) {
                                "home" -> HomeScreen(
                                    selectedCity = selectedCity,
                                    todayEvent = todayEvent,
                                    showPrayerDetailInitially = openPrayerDetail,
                                    onCitySelected = { city ->
                                        selectedCity = city
                                        val idx = PrayerTimeCalculator.defaultCities.indexOf(city)
                                        prefs.edit().putInt("selected_city_index", idx).apply()
                                        NotificationHelper.scheduleDailyPrayerAlarms(this@MainActivity, city)
                                    },
                                    onNavigate = { route ->
                                        openPrayerDetail = false
                                        currentRoute = route
                                    }
                                )
                                "sections" -> SectionsScreen(
                                    onOpenQuran = { currentRoute = "quran" },
                                    onOpenDuasCategory = { cat ->
                                        duasCategory = cat
                                        currentRoute = "duas"
                                    },
                                    onOpenShrines = { currentRoute = "shrines" },
                                    onOpenMedia = { currentRoute = "media" },
                                    onOpenPrayerTimes = {
                                        openPrayerDetail = true
                                        currentRoute = "home"
                                    },
                                    onOpenQibla = { currentRoute = "qibla" },
                                    onOpenTasbih = { currentRoute = "tasbih" }
                                )
                                "qibla" -> QiblaScreen(selectedCity = selectedCity)
                                "tasbih" -> TasbihScreen()
                                "quran" -> QuranScreen(dbHelper = dbHelper)
                                "duas" -> DuasScreen(dbHelper = dbHelper, initialCategory = duasCategory)
                                "shrines" -> ShrinesScreen(
                                    remoteShrines = remoteShrines,
                                    onOpenDuas = {
                                        duasCategory = "الزيارات"
                                        currentRoute = "duas"
                                    }
                                )
                                "media" -> MediaScreen()
                                "notifications" -> NotificationsScreen(
                                    selectedCity = selectedCity,
                                    isDarkTheme = isDarkTheme,
                                    onToggleDarkTheme = { dark ->
                                        isDarkTheme = dark
                                        prefs.edit().putBoolean("dark_theme", dark).apply()
                                    }
                                )
                            }
                        }
                    }
                    }
                }
            }
        }
    }
}

private data class NavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)
