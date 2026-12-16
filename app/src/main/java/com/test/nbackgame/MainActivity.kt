package com.test.nbackgame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nbackgame.BuildConfig
import com.test.nbackgame.ui.theme.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PocketDatabase.init(applicationContext)
        setContent {
            NBackGameTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainNavigation()
                }
            }
        }
    }
}

@Composable
fun MainNavigation() {
    var currentUser by remember { mutableStateOf<User?>(null) }
    var currentScreen by remember { mutableStateOf("AUTH") }
    var nbackEngine by remember { mutableStateOf<NBackEngine?>(null) }
    var lastNBackResult by remember { mutableStateOf<NBackTestResult?>(null) }
    var lastCorsiResult by remember { mutableStateOf<CorsiTestResult?>(null) }
    var lastVsmbtResult by remember { mutableStateOf<VsmbtResult?>(null) }

    when (currentScreen) {
        "AUTH" -> AuthScreen { loggedUser ->
            currentUser = loggedUser
            currentScreen = "MENU"
        }
        "MENU" -> MenuScreen(
            user = currentUser!!,
            onSpatialSelect = {
                nbackEngine = NBackEngine(currentUser!!.name)
                currentScreen = "SPATIAL_GAME"
            },
            onCorsiSelect = { currentScreen = "CORSI_GAME" },
            onVsmbtSelect = { currentScreen = "VSMBT_GAME" },
            onLogout = {
                currentUser = null
                currentScreen = "AUTH"
            }
        )
        "SPATIAL_GAME" -> SpatialNBackScreen(
            username = currentUser!!.name,
            engine = nbackEngine!!,
            onNavigateToReport = { result ->
                lastNBackResult = result
                currentScreen = "NBACK_REPORT"
            },
            onBackToMenu = { currentScreen = "MENU" }
        )
        "NBACK_REPORT" -> NBackReportScreen(
            result = lastNBackResult!!,
            onContinueNextLevel = { nextNParam ->
                nbackEngine?.advanceToNextLevel(nextNParam)
                currentScreen = "SPATIAL_GAME"
            },
            onBackToMenu = { currentScreen = "MENU" }
        )
        "CORSI_GAME" -> CorsiTestScreen(
            username = currentUser!!.name,
            onNavigateToReport = { result ->
                lastCorsiResult = result
                currentScreen = "CORSI_REPORT"
            },
            onBackToMenu = { currentScreen = "MENU" }
        )
        "CORSI_REPORT" -> CorsiReportScreen(result = lastCorsiResult!!) {
            currentScreen = "MENU"
        }
        "VSMBT_GAME" -> VsmbtTestScreen(
            username = currentUser!!.name,
            onNavigateToReport = { result ->
                lastVsmbtResult = result
                currentScreen = "VSMBT_REPORT"
            },
            onBackToMenu = { currentScreen = "MENU" }
        )
        "VSMBT_REPORT" -> VsmbtReportScreen(result = lastVsmbtResult!!) {
            currentScreen = "MENU"
        }
    }
}
@Composable
fun MenuScreen(
    user: User,
    onSpatialSelect: () -> Unit,
    onCorsiSelect: () -> Unit,
    onVsmbtSelect: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    val userStats = PocketDatabase.getStats(user.name)
    val metaText = if (user.age.isNotEmpty()) " (${user.gender}, ${user.age} лет)" else " (${user.gender})"

    val currentVersion = remember { AppUpdater.getCurrentVersionName(context) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableIntStateOf(0) }
    var updateDialogTitle by remember { mutableStateOf<String?>(null) }
    var updateDialogMessage by remember { mutableStateOf("") }
    var pendingRelease by remember { mutableStateOf<GithubReleaseInfo?>(null) }

    var isInfoMenuExpanded by remember { mutableStateOf(false) }
    var activeDocSection by remember { mutableStateOf<ClientODocSection?>(null) }

    val triggerUpdateCheck: () -> Unit = {
        if (!isCheckingUpdate && !isDownloadingUpdate) {
            isCheckingUpdate = true
            coroutineScope.launch {
                val res = AppUpdater.checkForUpdates(context)
                isCheckingUpdate = false
                when (res) {
                    is UpdateCheckResult.NoWifi -> {
                        pendingRelease = null
                        updateDialogTitle = "Нет подключения по Wi-Fi"
                        updateDialogMessage = "Подключите планшет к сети Wi-Fi для проверки и загрузки обновлений."
                    }
                    is UpdateCheckResult.UpToDate -> {
                        pendingRelease = null
                        updateDialogTitle = "Обновления не требуются"
                        updateDialogMessage = "Установлена актуальная версия программы (v${res.currentVersion})."
                    }
                    is UpdateCheckResult.UpdateAvailable -> {
                        pendingRelease = res.release
                        updateDialogTitle = "Доступна новая версия ${res.release.versionTag}"
                        updateDialogMessage = "Текущая версия: v${res.currentVersion}\n\nИзменения:\n${res.release.releaseNotes}"
                    }
                    is UpdateCheckResult.Error -> {
                        pendingRelease = null
                        updateDialogTitle = "Проверка обновлений"
                        updateDialogMessage = res.message
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CelticTriquetraLogo(size = 26.dp, color = CogLightBlue)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "3D-COG • КОГНИТИВНОЕ ТЕСТИРОВАНИЕ",
                    style = MaterialTheme.typography.titleMedium,
                    color = CogLightBlue
                )
                Spacer(modifier = Modifier.width(12.dp))

                Box {
                    OutlinedButton(
                        onClick = { isInfoMenuExpanded = true },
                        modifier = Modifier.height(34.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isCheckingUpdate) "ПРОВЕРКА..." else "☰ ИНФО ▾",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CogWarningAmber
                        )
                    }

                    DropdownMenu(
                        expanded = isInfoMenuExpanded,
                        onDismissRequest = { isInfoMenuExpanded = false },
                        containerColor = CogSurface
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "О программе",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CogTextPrimary
                                )
                            },
                            onClick = {
                                isInfoMenuExpanded = false
                                activeDocSection = ClientODocSection.ABOUT
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Описание тестов",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CogTextPrimary
                                )
                            },
                            onClick = {
                                isInfoMenuExpanded = false
                                activeDocSection = ClientODocSection.TESTS_DESCRIPTION
                            }
                        )
                        if (BuildConfig.IS_CLIENT_O) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Пояснительная записка",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CogTextPrimary
                                    )
                                },
                                onClick = {
                                    isInfoMenuExpanded = false
                                    activeDocSection = ClientODocSection.EXPLANATORY_NOTE
                                }
                            )
                        }
                        HorizontalDivider(color = CogBorder)
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Обновление (↻ v$currentVersion)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CogWarningAmber
                                )
                            },
                            onClick = {
                                isInfoMenuExpanded = false
                                triggerUpdateCheck()
                            }
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Испытуемый: ${user.name}$metaText",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = CogPrimaryBlue,
                    modifier = Modifier.padding(end = 14.dp)
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFF2C1616), shape = CircleShape)
                        .border(2.dp, CogDangerRed, CircleShape)
                        .clickable { onLogout() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ø",
                        color = CogDangerRed,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.offset(y = (-1).dp)
                    )
                }
            }
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = CogSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("ТЕСТЫ", style = MaterialTheme.typography.labelLarge, color = CogTextPrimary)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("СТАТИСТИКА", style = MaterialTheme.typography.labelLarge, color = CogTextPrimary)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 12.dp)
        ) {
            if (selectedTab == 0) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .border(1.dp, CogBorder, RoundedCornerShape(12.dp))
                            .clickable { onSpatialSelect() },
                        colors = CardDefaults.cardColors(containerColor = CogSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("ТЕСТ 1: СЕТКА N-BACK (NB)", style = MaterialTheme.typography.titleMedium, color = CogTextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Пространственный тест рабочей памяти и обновления информации", style = MaterialTheme.typography.labelMedium, color = CogTextMuted)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .border(1.dp, CogBorder, RoundedCornerShape(12.dp))
                            .clickable { onCorsiSelect() },
                        colors = CardDefaults.cardColors(containerColor = CogSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("ТЕСТ 2: КОРСИ (CR+ / CR-)", style = MaterialTheme.typography.titleMedium, color = CogTextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Тест CANTAB на объем пространственного охвата в прямом и обратном порядке", style = MaterialTheme.typography.labelMedium, color = CogTextMuted)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .border(1.dp, CogBorder, RoundedCornerShape(12.dp))
                            .clickable { onVsmbtSelect() },
                        colors = CardDefaults.cardColors(containerColor = CogSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("ТЕСТ 3: ТЕСТ ПАРРА (PR / VSMBT)", style = MaterialTheme.typography.titleMedium, color = CogTextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Зрительная кратковременная память: форма, цвет и связывание признаков", style = MaterialTheme.typography.labelMedium, color = CogTextMuted)
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "История результатов (${userStats.size}):",
                            style = MaterialTheme.typography.titleMedium,
                            color = CogTextPrimary
                        )
                        if (userStats.isNotEmpty()) {
                            Button(
                                onClick = { PocketDatabase.exportStatsToCsv(context, user.name) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                modifier = Modifier.height(42.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "ВЫГРУЗИТЬ В EXCEL (CSV)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CogTextPrimary
                                )
                            }
                        }
                    }
                    if (userStats.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Результатов пока нет. Пройдите любой тест!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CogTextMuted
                            )
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                            items(userStats.size) { index ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CogSurfaceVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = userStats[index],
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.padding(12.dp),
                                        color = CogTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val selectedDoc = activeDocSection
    if (selectedDoc != null) {
        ClientODocDialog(
            section = selectedDoc,
            onDismiss = { activeDocSection = null }
        )
    }

    val dialogTitle = updateDialogTitle
    if (dialogTitle != null) {
        AlertDialog(
            onDismissRequest = {
                if (!isDownloadingUpdate) {
                    updateDialogTitle = null
                }
            },
            containerColor = CogSurface,
            title = {
                Text(
                    text = dialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = CogTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = updateDialogMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CogTextSecondary
                    )
                    if (isDownloadingUpdate) {
                        LinearProgressIndicator(
                            progress = { downloadProgress / 100f },
                            modifier = Modifier.fillMaxWidth(),
                            color = CogSuccessGreen
                        )
                        Text(
                            text = "Загрузка файла обновления: $downloadProgress%",
                            style = MaterialTheme.typography.labelMedium,
                            color = CogWarningAmber
                        )
                    }
                }
            },
            confirmButton = {
                val releaseToInstall = pendingRelease
                if (releaseToInstall != null && !isDownloadingUpdate) {
                    Button(
                        onClick = {
                            isDownloadingUpdate = true
                            downloadProgress = 0
                            coroutineScope.launch {
                                val errorMsg = AppUpdater.downloadAndInstallApk(
                                    context = context,
                                    apkUrl = releaseToInstall.apkDownloadUrl,
                                    onProgress = { pct -> downloadProgress = pct }
                                )
                                isDownloadingUpdate = false
                                if (errorMsg != null) {
                                    pendingRelease = null
                                    updateDialogTitle = "Ошибка установки"
                                    updateDialogMessage = errorMsg
                                } else {
                                    updateDialogTitle = null
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CogSuccessGreen)
                    ) {
                        Text(
                            text = "СКАЧАТЬ И УСТАНОВИТЬ",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            },
            dismissButton = {
                if (!isDownloadingUpdate) {
                    TextButton(onClick = { updateDialogTitle = null }) {
                        Text(
                            text = "ЗАКРЫТЬ",
                            style = MaterialTheme.typography.labelLarge,
                            color = CogTextMuted
                        )
                    }
                }
            }
        )
    }
}
