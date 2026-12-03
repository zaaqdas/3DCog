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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.test.nbackgame.ui.theme.NBackGameTheme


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
            onSpatialSelect = { currentScreen = "SPATIAL_GAME" },
            onCorsiSelect = { currentScreen = "CORSI_GAME" },
            onVsmbtSelect = { currentScreen = "VSMBT_GAME" },
            onLogout = {
                currentUser = null
                currentScreen = "AUTH"
            }
        )
        "SPATIAL_GAME" -> SpatialNBackScreen(
            username = currentUser!!.name,
            onNavigateToReport = { result ->
                lastNBackResult = result
                currentScreen = "NBACK_REPORT"
            },
            onBackToMenu = { currentScreen = "MENU" }
        )
        "NBACK_REPORT" -> NBackReportScreen(result = lastNBackResult!!) {
            currentScreen = "MENU"
        }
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
    var selectedTab by remember { mutableIntStateOf(0) }
    val userStats = PocketDatabase.getStats(user.name)
    val metaText = if (user.age.isNotEmpty()) " (${user.gender}, ${user.age} лет)" else " (${user.gender})"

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
            Text(
                text = "3D-COG • КОГНИТИВНОЕ ТЕСТИРОВАНИЕ",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Испытуемый: ${user.name}$metaText",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 14.dp)
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFF2C1616), shape = CircleShape)
                        .border(2.dp, Color(0xFFF44336), CircleShape)
                        .clickable { onLogout() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ø",
                        color = Color(0xFFF44336),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.offset(y = (-1).dp)
                    )
                }
            }
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {

        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("ТЕСТЫ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("СТАТИСТИКА", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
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
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .clickable { onSpatialSelect() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("ТЕСТ 1: СЕТКА N-BACK (NB)", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Пространственный тест рабочей памяти и обновления информации", fontSize = 14.sp, color = Color(0xFFB0B0B0))
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .clickable { onCorsiSelect() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("ТЕСТ 2: КОРСИ (CR+ / CR-)", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Тест CANTAB на объем пространственного охвата в прямом и обратном порядке", fontSize = 14.sp, color = Color(0xFFB0B0B0))
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .clickable { onVsmbtSelect() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("ТЕСТ 3: ТЕСТ ПАРРА (PR / VSMBT)", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Зрительная кратковременная память: форма, цвет и связывание признаков", fontSize = 14.sp, color = Color(0xFFB0B0B0))
                        }
                    }
                }
            } else {
                val context = androidx.compose.ui.platform.LocalContext.current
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
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color.White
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
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    if (userStats.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Результатов пока нет. Пройдите любой тест!", color = Color(0xFFB0B0B0), fontSize = 16.sp)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                            items(userStats.size) { index ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = userStats[index],
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.padding(12.dp),
                                        color = Color.White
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
