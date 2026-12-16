package com.test.nbackgame

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AuthScreen(onAuthSuccess: (User) -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Вход, 1 = Регистрация
    var registeredUsers by remember { mutableStateOf(PocketDatabase.getAllUsers()) }

    var nameInput by remember { mutableStateOf(PocketDatabase.getLastUser() ?: "") }
    var passInput by remember { mutableStateOf("") }
    var ageInput by remember { mutableStateOf("") }
    var genderInput by remember { mutableStateOf("М") }
    var errorMessage by remember { mutableStateOf("") }
    var userToDelete by remember { mutableStateOf<String?>(null) }

    val passwordFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    fun completeLogin(cleanName: String, password: String) {
        keyboardController?.hide()
        PocketDatabase.setLastUser(cleanName)
        onAuthSuccess(
            User(
                name = cleanName,
                password = password,
                age = PocketDatabase.getUserAge(cleanName),
                gender = PocketDatabase.getUserGender(cleanName)
            )
        )
    }

    fun performLogin() {
        val cleanName = nameInput.trim()
        if (cleanName.isEmpty() || passInput.isEmpty()) {
            errorMessage = "Введите имя и пароль"
            return
        }
        if (!PocketDatabase.isUserExists(cleanName)) {
            errorMessage = "Профиль не найден. Перейдите на вкладку «РЕГИСТРАЦИЯ»"
            return
        }
        if (!PocketDatabase.checkPassword(cleanName, passInput)) {
            errorMessage = "Неверный пароль"
            return
        }
        completeLogin(cleanName, passInput)
    }

    fun performRegister() {
        val cleanName = nameInput.trim()
        if (cleanName.isEmpty() || passInput.isEmpty()) {
            errorMessage = "Заполните имя/код и пароль"
            return
        }
        if (PocketDatabase.isUserExists(cleanName)) {
            errorMessage = "Такое имя уже занято. Выберите другое или войдите"
            return
        }
        if (PocketDatabase.saveUser(cleanName, passInput)) {
            keyboardController?.hide()
            PocketDatabase.saveUserMeta(cleanName, ageInput, genderInput)
            PocketDatabase.setLastUser(cleanName)
            registeredUsers = PocketDatabase.getAllUsers()
            onAuthSuccess(
                User(
                    name = cleanName,
                    password = passInput,
                    age = ageInput.trim(),
                    gender = genderInput
                )
            )
        } else {
            errorMessage = "Ошибка создания профиля"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ЛЕВАЯ КОЛОНКА: Список созданных профилей с крупным шрифтом
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight()
                .border(1.5.dp, Color(0xFF3A3A3A), RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CelticTriquetraLogo(size = 28.dp, color = Color(0xFF64B5F6))
                    Text(
                        text = "3D-COG • ПРОФИЛИ",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64B5F6)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Нажмите на профиль для быстрого входа или создайте новый справа:",
                    fontSize = 15.sp,
                    color = Color(0xFFE0E0E0),
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                if (registeredUsers.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Пока нет сохраненных профилей.\nЗарегистрируйте первого справа ➔",
                            fontSize = 16.sp,
                            color = Color(0xFFB0B0B0),
                            lineHeight = 22.sp
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(registeredUsers) { userName ->
                            val isSelected = nameInput.equals(userName, ignoreCase = true)
                            val age = PocketDatabase.getUserAge(userName)
                            val gender = PocketDatabase.getUserGender(userName)
                            val meta = if (age.isNotEmpty()) " ($gender, $age лет)" else " ($gender)"

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFF1E4976) else Color(0xFF2B2E33)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (isSelected) Color(0xFF64B5F6) else Color(0xFF444444),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        nameInput = userName
                                        passInput = ""
                                        errorMessage = ""
                                        selectedTab = 0
                                        runCatching { passwordFocusRequester.requestFocus() }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$userName$meta",
                                        color = Color.White,
                                        fontSize = 17.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = { userToDelete = userName },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "✕",
                                            color = Color(0xFFFF6B6B),
                                            fontSize = 18.sp,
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
        // ПРАВАЯ КОЛОНКА: Форма Входа / Регистрации с авто-входом по паролю
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            modifier = Modifier
                .weight(0.58f)
                .fillMaxHeight()
                .border(1.5.dp, Color(0xFF444444), RoundedCornerShape(14.dp))
        ) {
            val darkFieldColors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color(0xFF2B2E33),
                unfocusedContainerColor = Color(0xFF2B2E33),
                focusedBorderColor = Color(0xFF64B5F6),
                unfocusedBorderColor = Color(0xFF666666),
                focusedLabelColor = Color(0xFF64B5F6),
                unfocusedLabelColor = Color(0xFFCCCCCC),
                cursorColor = Color(0xFF64B5F6)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PrimaryTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color(0xFF2B2E33),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0; errorMessage = "" }
                        ) {
                            Text("ВХОД", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1; errorMessage = "" }
                        ) {
                            Text("РЕГИСТРАЦИЯ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            errorMessage = ""
                            val clean = it.trim()
                            if (selectedTab == 0 && clean.isNotEmpty() && passInput.isNotEmpty() &&
                                PocketDatabase.isUserExists(clean) && PocketDatabase.checkPassword(clean, passInput)
                            ) {
                                completeLogin(clean, passInput)
                            }
                        },
                        label = { Text("Имя или код испытуемого", fontSize = 15.sp) },
                        textStyle = TextStyle(fontSize = 18.sp, color = Color.White),
                        colors = darkFieldColors,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(
                            onNext = { runCatching { passwordFocusRequester.requestFocus() } }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = passInput,
                        onValueChange = {
                            passInput = it
                            errorMessage = ""
                            val clean = nameInput.trim()
                            if (selectedTab == 0 && clean.isNotEmpty() && it.isNotEmpty() &&
                                PocketDatabase.isUserExists(clean) && PocketDatabase.checkPassword(clean, it)
                            ) {
                                completeLogin(clean, it)
                            }
                        },
                        label = { Text("Пароль / PIN", fontSize = 15.sp) },
                        textStyle = TextStyle(fontSize = 18.sp, color = Color.White),
                        colors = darkFieldColors,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (selectedTab == 0) performLogin() else performRegister()
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(passwordFocusRequester)
                    )
                    if (selectedTab == 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = ageInput,
                                onValueChange = { ageInput = it.filter { ch -> ch.isDigit() }.take(3) },
                                label = { Text("Возраст", fontSize = 15.sp) },
                                textStyle = TextStyle(fontSize = 18.sp, color = Color.White),
                                colors = darkFieldColors,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { performRegister() }
                                ),
                                modifier = Modifier.weight(0.45f)
                            )

                            Row(
                                modifier = Modifier.weight(0.55f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Пол:", color = Color(0xFFE0E0E0), fontSize = 17.sp)
                                RadioButton(
                                    selected = genderInput == "М",
                                    onClick = { genderInput = "М" },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = Color(0xFF64B5F6),
                                        unselectedColor = Color.LightGray
                                    )
                                )
                                Text(
                                    "М",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { genderInput = "М" }
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                RadioButton(
                                    selected = genderInput == "Ж",
                                    onClick = { genderInput = "Ж" },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = Color(0xFF64B5F6),
                                        unselectedColor = Color.LightGray
                                    )
                                )
                                Text(
                                    "Ж",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { genderInput = "Ж" }
                                )
                            }
                        }
                    }

                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = Color(0xFFFF6B6B),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { if (selectedTab == 0) performLogin() else performRegister() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedTab == 0) Color(0xFF1976D2) else Color(0xFF2E7D32)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (selectedTab == 0) "ВОЙТИ В ПРОФИЛЬ" else "СОЗДАТЬ ПРОФИЛЬ И НАЧАТЬ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }

    if (userToDelete != null) {
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            containerColor = Color(0xFF1E1E1E),
            title = {
                Text("Удаление профиля", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Удалить профиль «${userToDelete}» и все его результаты тестов? Отменить это действие нельзя.",
                    color = Color(0xFFE0E0E0),
                    fontSize = 16.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = userToDelete!!
                        PocketDatabase.deleteUser(target)
                        registeredUsers = PocketDatabase.getAllUsers()
                        if (nameInput.equals(target, ignoreCase = true)) {
                            nameInput = ""
                            passInput = ""
                        }
                        userToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text("УДАЛИТЬ", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { userToDelete = null }) {
                    Text("ОТМЕНА", color = Color(0xFF64B5F6), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
