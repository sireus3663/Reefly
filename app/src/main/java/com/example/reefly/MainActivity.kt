package com.example.reefly

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import androidx.navigation.compose.*
import coil.compose.AsyncImage
import com.example.reefly.data.FirebaseRepository
import com.example.reefly.data.CloudUser
import com.example.reefly.data.CloudMessage
import com.example.reefly.data.CloudGroup
import com.example.reefly.data.CloudGroupMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/* ---------------- THEME ---------------- */

data class AppTheme(
    val bg: Color,
    val card: Color,
    val textColor: Color,
    val muted: Color,
    val statusBar: Color
)

val DarkTheme = AppTheme(
    bg = Color(0xFF0B0B0F),
    card = Color(0xFF12121A),
    textColor = Color.White,
    muted = Color(0xFF8E8E93),
    statusBar = Color(0xFF0B0B0F)
)

val LightTheme = AppTheme(
    bg = Color(0xFFF2F2F7),
    card = Color.White,
    textColor = Color.Black,
    muted = Color(0xFF8E8E93),
    statusBar = Color(0xFFF2F2F7)
)

val LocalTheme = staticCompositionLocalOf { DarkTheme }

/* ---------------- LOCALIZATION ---------------- */

data class Strings(
    val code: String,
    val splashTagline: String,
    val loginWelcome: String,
    val loginSubtitle: String,
    val loginPlaceholder: String,
    val loginButton: String,
    val loginTerms: String,
    val nameHint: String,
    val usernameHint: String,
    val usernameMin: String,
    val usernameTaken: String,
    val bioHint: String,
    val createTitle: String,
    val createButton: String,
    val noChats: String,
    val noMessages: String,
    val searchHint: String,
    val searchPrompt: String,
    val searchEmpty: String,
    val messageHint: String,
    val profileTitle: String,
    val infoTitle: String,
    val groupTitle: String,
    val groupSelectMembers: String,
    val groupNameHint: String,
    val groupCreate: String,
    val groupNoMembers: String,
    val myGroups: String,
    val settingsTitle: String,
    val privacyTitle: String,
    val notificationsTitle: String,
    val appearanceTitle: String,
    val storageTitle: String,
    val favoritesTitle: String,
    val aboutTitle: String,
    val archiveTitle: String,
    val mediaTitle: String,
    val fileTitle: String,
    val editProfile: String,
    val logout: String,
    val logoutConfirm: String,
    val delete: String,
    val deleteConfirm: String,
    val online: String,
    val lastSeen: String,
    val themeTitle: String,
    val appVersion: String,
    val cancel: String,
    val save: String,
    val changePhoto: String,
) {
    companion object {
        val RU = Strings(
            code = "RU",
            splashTagline = "Мессенджер нового поколения",
            loginWelcome = "Добро пожаловать!",
            loginSubtitle = "Введите номер телефона,\nчтобы войти в аккаунт",
            loginPlaceholder = "(900) 000-00-00",
            loginButton = "Получить код",
            loginTerms = "Продолжая, вы соглашаетесь\nс условиями использования",
            nameHint = "Имя",
            usernameHint = "@username",
            usernameMin = "Минимум 3 символа",
            usernameTaken = "Этот @username уже занят",
            bioHint = "О себе",
            createTitle = "Создание профиля",
            createButton = "Создать",
            noChats = "Нет чатов",
            noMessages = "Нет сообщений",
            searchHint = "@username...",
            searchPrompt = "Введите @username (мин. 2 символа)",
            searchEmpty = "Пользователь не найден",
            messageHint = "Сообщение",
            profileTitle = "Мой профиль",
            infoTitle = "Информация",
            groupTitle = "Создать группу",
            groupSelectMembers = "Выберите участников",
            groupNameHint = "Название группы",
            groupCreate = "Создать группу",
            groupNoMembers = "Выберите хотя бы одного участника",
            myGroups = "Группы",
            settingsTitle = "Настройки",
            privacyTitle = "Конфиденциальность",
            notificationsTitle = "Уведомления",
            appearanceTitle = "Оформление",
            storageTitle = "Память",
            favoritesTitle = "Избранное",
            aboutTitle = "О приложении",
            archiveTitle = "Архив",
            mediaTitle = "Медиа",
            fileTitle = "Файл",
            editProfile = "Редактировать профиль",
            logout = "Выйти",
            logoutConfirm = "Вы уверены, что хотите выйти?",
            delete = "Удалить",
            deleteConfirm = "Удалить сообщение?",
            online = "В сети",
            lastSeen = "Был(а)",
            themeTitle = "Тёмная тема",
            appVersion = "Версия приложения",
            cancel = "Отмена",
            save = "Сохранить",
            changePhoto = "Изменить фото",
        )

        val EN = Strings(
            code = "EN",
            splashTagline = "Next generation messenger",
            loginWelcome = "Welcome!",
            loginSubtitle = "Enter your phone number\nto sign in",
            loginPlaceholder = "(900) 000-00-00",
            loginButton = "Get code",
            loginTerms = "By continuing, you agree\nto the terms of use",
            nameHint = "Name",
            usernameHint = "@username",
            usernameMin = "Minimum 3 characters",
            usernameTaken = "This @username is taken",
            bioHint = "About me",
            createTitle = "Create profile",
            createButton = "Create",
            noChats = "No chats",
            noMessages = "No messages",
            searchHint = "@username...",
            searchPrompt = "Enter @username (min. 2 chars)",
            searchEmpty = "User not found",
            messageHint = "Message",
            profileTitle = "My profile",
            infoTitle = "Information",
            groupTitle = "Create group",
            groupSelectMembers = "Select members",
            groupNameHint = "Group name",
            groupCreate = "Create group",
            groupNoMembers = "Select at least one member",
            myGroups = "Groups",
            settingsTitle = "Settings",
            privacyTitle = "Privacy",
            notificationsTitle = "Notifications",
            appearanceTitle = "Appearance",
            storageTitle = "Storage",
            favoritesTitle = "Favorites",
            aboutTitle = "About",
            archiveTitle = "Archive",
            mediaTitle = "Media",
            fileTitle = "File",
            editProfile = "Edit profile",
            logout = "Log out",
            logoutConfirm = "Are you sure you want to log out?",
            delete = "Delete",
            deleteConfirm = "Delete message?",
            online = "Online",
            lastSeen = "Last seen",
            themeTitle = "Dark theme",
            appVersion = "App version",
            cancel = "Cancel",
            save = "Save",
            changePhoto = "Change photo",
        )
    }
}

val LocalStrings = staticCompositionLocalOf { Strings.RU }

/* ---------------- UTILS ---------------- */

val locale = Locale.getDefault()

fun formatTime(ts: Long): String {
    val sdf = SimpleDateFormat("HH:mm", locale)
    return sdf.format(Date(ts))
}

fun formatPhone(raw: String): String {
    if (raw.length != 11) return "+$raw"
    return "+7 (${raw.substring(1, 4)}) ${raw.substring(4, 7)}-${raw.substring(7, 9)}-${raw.substring(9, 11)}"
}

fun formatLastSeen(ts: Long): String {
    if (ts == 0L) return ""
    val now = System.currentTimeMillis()
    val diff = now - ts
    return when {
        diff < 60_000 -> "online"
        diff < 86_400_000 -> "был(а) ${formatTime(ts)}"
        else -> {
            val sdf = SimpleDateFormat("dd.MM HH:mm", locale)
            sdf.format(Date(ts))
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            App()
        }
    }
}

/* ---------------- APP + NAVIGATION ---------------- */

@Composable
fun App() {
    val nav = rememberNavController()
    var myPhone by remember { mutableStateOf("") }
    var lang by remember { mutableStateOf(Strings.RU) }
    var isDark by remember { mutableStateOf(true) }
    var showSplash by remember { mutableStateOf(true) }

    val theme = if (isDark) DarkTheme else LightTheme

    CompositionLocalProvider(LocalStrings provides lang) {
        CompositionLocalProvider(LocalTheme provides theme) {
    if (showSplash) {
        SplashScreen(onFinish = { showSplash = false })
    } else {
        NavHost(navController = nav, startDestination = "login") {
        composable("login") { LoginScreen(nav, onLoggedIn = { phone, isNew ->
            myPhone = phone
            if (isNew) nav.navigate("createProfile") else nav.navigate("chats")
        }, onLangChange = { lang = it })}
        composable("createProfile") {
            CreateProfileScreen(nav, phone = myPhone, onCreated = {
                nav.navigate("chats") { popUpTo("login") { inclusive = true } }
            })
        }
        composable("chats") { ChatsScreen(nav, myPhone = myPhone) }
        composable("search") { SearchScreen(nav, myPhone = myPhone) }
        composable("chat/{otherPhone}") { backStackEntry ->
            val otherPhone = backStackEntry.arguments?.getString("otherPhone") ?: ""
            ChatScreen(nav, myPhone = myPhone, otherPhone = otherPhone)
        }
        composable("userInfo/{otherPhone}") { backStackEntry ->
            val otherPhone = backStackEntry.arguments?.getString("otherPhone") ?: ""
            UserInfoScreen(nav, myPhone = myPhone, otherPhone = otherPhone)
        }
        composable("createGroup") { CreateGroupScreen(nav, myPhone = myPhone) }
        composable("groupChat/{groupId}") { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
            GroupChatScreen(nav, myPhone = myPhone, groupId = groupId)
        }
        composable("settings") { SettingsScreen(nav, myPhone = myPhone, isDark = isDark, onThemeChange = { isDark = it }) }
        composable("profile") { ProfileScreen(nav, myPhone = myPhone) }
        composable("editProfile") { EditProfileScreen(nav, myPhone = myPhone) }
        composable("privacy") { PrivacyScreen(nav) }
        composable("notifications") { NotificationsScreen(nav) }
        composable("appearance") { AppearanceScreen(nav) }
        composable("storage") { StorageScreen(nav) }
        composable("favorites") { FavoritesScreen(nav) }
        composable("about") { AboutScreen(nav) }
        composable("archive") { ArchiveScreen(nav) }
        composable("media") { MediaViewerScreen(nav) }
        composable("file") { FileViewerScreen(nav) }
        }
    }
    }
    }
}

/* ---------------- BASE UI ---------------- */

@Composable
fun Screen(content: @Composable ColumnScope.() -> Unit) {
    val t = LocalTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.bg)
            .systemBarsPadding()
            .padding(20.dp),
        content = content
    )
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit = {}, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text, color = Color.Black, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun Input(hint: String, value: String = "", onValueChange: (String) -> Unit = {}, maxLines: Int = 1) {
    val t = LocalTheme.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(hint, color = t.muted) },
        singleLine = maxLines == 1,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = t.card,
            unfocusedContainerColor = t.card,
            cursorColor = t.textColor,
            focusedTextColor = t.textColor,
            unfocusedTextColor = t.textColor,
            focusedBorderColor = t.muted.copy(alpha = 0.3f),
            unfocusedBorderColor = t.card
        )
    )
}

@Composable
fun Avatar(size: Int, avatarUrl: String, name: String, modifier: Modifier = Modifier) {
    val t = LocalTheme.current
    if (avatarUrl.isNotBlank()) {
        AsyncImage(
            model = avatarUrl,
            contentDescription = null,
            modifier = modifier.size(size.dp).clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier.size(size.dp).background(t.card, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                name.firstOrNull()?.uppercase() ?: "?",
                color = t.textColor,
                fontWeight = FontWeight.Bold,
                fontSize = (size / 2).sp
            )
        }
    }
}

/* ---------------- 1 SPLASH ---------------- */

@Composable
fun SplashScreen(onFinish: () -> Unit = {}) {
    val animAlpha = remember { Animatable(0f) }
    val animScale = remember { Animatable(0.85f) }

    LaunchedEffect(Unit) {
        launch {
            animAlpha.animateTo(1f, animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing))
        }
        launch {
            animScale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
        delay(1300)
        onFinish()
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Image(
            painter = painterResource(id = R.drawable.zagruzka),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.fillMaxSize().graphicsLayer { alpha = animAlpha.value; scaleX = animScale.value; scaleY = animScale.value }.padding(bottom = 80.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("REEFLY", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Medium, letterSpacing = 6.sp)
            Spacer(Modifier.height(8.dp))
            Text(LocalStrings.current.splashTagline, color = Color.White.copy(alpha = 0.65f), fontSize = 14.sp)
        }
    }
}

/* ---------------- 2 LOGIN ---------------- */

@Composable
fun LoginScreen(nav: NavController, onLoggedIn: (phone: String, isNew: Boolean) -> Unit, onLangChange: (Strings) -> Unit) {
    val scope = rememberCoroutineScope()
    var phone by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var showLang by remember { mutableStateOf(false) }
    val strings = LocalStrings.current

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fon_vxoda),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(18.dp))

            Box(Modifier.fillMaxWidth()) {
                Row(Modifier.align(Alignment.CenterEnd).clickable { showLang = true }, verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.code, color = Color.White, fontSize = 14.sp)
                    Spacer(Modifier.width(4.dp))
                    Text("⌄", color = Color.White, fontSize = 10.sp)
                }
                DropdownMenu(expanded = showLang, onDismissRequest = { showLang = false }) {
                    DropdownMenuItem(text = { Text("Русский") }, onClick = { onLangChange(Strings.RU); showLang = false })
                    DropdownMenuItem(text = { Text("English") }, onClick = { onLangChange(Strings.EN); showLang = false })
                }
            }

            Spacer(Modifier.height(40.dp))

            Box(
                modifier = Modifier.size(120.dp).background(brush = Brush.radialGradient(colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent)), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {}

            Spacer(Modifier.height(20.dp))
            Text("R E E F L Y", color = Color.White, fontSize = 28.sp, letterSpacing = 6.sp)
            Spacer(Modifier.height(10.dp))
            Text(strings.loginWelcome, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            Text(strings.loginSubtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(30.dp))

            Row(
                modifier = Modifier.fillMaxWidth().height(56.dp).background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(18.dp)).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("+7", color = Color.White)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.width(1.dp).height(20.dp).background(Color.White.copy(alpha = 0.3f)))
                Spacer(Modifier.width(10.dp))
                TextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                    placeholder = { Text(strings.loginPlaceholder, color = Color.White.copy(alpha = 0.5f)) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color.White,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = {
                    loading = true
                    scope.launch {
                        val full = "7$phone"
                        val exists = FirebaseRepository.userExists(full)
                        if (exists) FirebaseRepository.updateLastSeen(full)
                        onLoggedIn(full, !exists)
                    }
                },
                enabled = phone.length == 10 && !loading,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.loginButton, color = Color.Black)
                    Spacer(Modifier.width(10.dp))
                    Text("→", color = Color.Black)
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(strings.loginTerms, color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}

/* ---------------- 3 CREATE PROFILE ---------------- */

@Composable
fun CreateProfileScreen(nav: NavController, phone: String, onCreated: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current
    val t = LocalTheme.current
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var usernameTaken by remember { mutableStateOf(false) }
    var avatarUri by remember { mutableStateOf<Uri?>(null) }
    var avatarUrl by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            avatarUri = uri
            scope.launch {
                val bytes = ctx.contentResolver.openInputStream(uri)?.readBytes()
                if (bytes != null) {
                    val url = FirebaseRepository.uploadAvatar(phone, bytes)
                    if (url != null) avatarUrl = url
                }
            }
        }
    }

    Screen {
        Spacer(Modifier.height(40.dp))
        Text(strings.createTitle, color = t.textColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(32.dp))

        Box(Modifier.size(110.dp).clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, contentAlignment = Alignment.Center) {
            if (avatarUri != null) {
                AsyncImage(
                    model = avatarUri,
                    contentDescription = null,
                    modifier = Modifier.size(110.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(Modifier.size(110.dp).background(t.card, CircleShape).clip(CircleShape).border(2.dp, t.muted.copy(alpha = 0.3f), CircleShape), contentAlignment = Alignment.Center) {
                    Text("📷", fontSize = 32.sp)
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        Input(strings.nameHint, value = name, onValueChange = { name = it })
        Spacer(Modifier.height(12.dp))
        Input(strings.usernameHint, value = username, onValueChange = {
            if (it.all { c -> c in 'a'..'z' || c in 'A'..'Z' || c.isDigit() || c == '_' || c == '@' } && it.length <= 30) {
                username = it.filter { c -> c != '@' }; usernameTaken = false
            }
        })
        if (username.isNotBlank() && username.length < 3) Text(strings.usernameMin, color = Color(0xFFFF4444), fontSize = 12.sp)
        if (usernameTaken) Text(strings.usernameTaken, color = Color(0xFFFF4444), fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Input(strings.bioHint, value = bio, onValueChange = { bio = it })
        Spacer(Modifier.height(24.dp))

        PrimaryButton(strings.createButton, onClick = {
            loading = true
            scope.launch {
                val u = username.trim()
                if (u.isNotBlank() && FirebaseRepository.isUsernameTaken(u)) {
                    usernameTaken = true; loading = false; return@launch
                }
                FirebaseRepository.saveUser(phone = phone, name = name.trim(), username = u, bio = bio.trim(), avatarUrl = avatarUrl)
                onCreated()
            }
        }, enabled = name.isNotBlank() && !loading && username.length >= 3)
    }
}

/* ---------------- 6 CHATS ---------------- */

@Composable
fun ChatsScreen(nav: NavController, myPhone: String) {
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current
    val t = LocalTheme.current
    var contacts by remember { mutableStateOf<List<CloudUser>>(emptyList()) }
    var groups by remember { mutableStateOf<List<CloudGroup>>(emptyList()) }
    var lastMsgs by remember { mutableStateOf<Map<String, CloudMessage?>>(emptyMap()) }
    var unreadCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    fun reload() {
        scope.launch {
            groups = FirebaseRepository.getMyGroups(myPhone)
            val c = FirebaseRepository.getContacts(myPhone)
            contacts = c
            val lm = mutableMapOf<String, CloudMessage?>()
            val unread = mutableMapOf<String, Int>()
            for (u in c) {
                val msg = FirebaseRepository.getLastMessage(myPhone, u.phone)
                lm[u.phone] = msg
                val lastRead = FirebaseRepository.getLastReadTimestamp(myPhone, u.phone)
                if (lastRead > 0 && msg != null && msg.senderPhone != myPhone && msg.timestamp > lastRead) {
                    val count = FirebaseRepository.getUnreadCount(myPhone, u.phone, lastRead)
                    if (count > 0) unread[u.phone] = count
                }
            }
            lastMsgs = lm
            unreadCounts = unread
        }
    }

    LaunchedEffect(myPhone) { reload() }
    DisposableEffect(myPhone) {
        val cListener = FirebaseRepository.listenContacts(myPhone) { reload() }
        val gListener = FirebaseRepository.listenGroups(myPhone) { reload() }
        onDispose { cListener.remove(); gListener.remove() }
    }

    Screen {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("REEFLY", color = t.textColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Row {
                Text("👥", Modifier.clickable { nav.navigate("createGroup") })
                Spacer(Modifier.width(16.dp))
                Text("🔍", Modifier.clickable { nav.navigate("search") })
                Spacer(Modifier.width(16.dp))
                Text("⚙️", Modifier.clickable { nav.navigate("settings") })
            }
        }
        Spacer(Modifier.height(20.dp))

        val hasGroups = groups.isNotEmpty()
        val hasContacts = contacts.isNotEmpty()

        if (!hasGroups && !hasContacts) {
            Spacer(Modifier.weight(1f)); Text(strings.noChats, color = t.muted); Spacer(Modifier.weight(1f))
        } else {
            LazyColumn {
                if (hasGroups) {
                    item {
                        Text(strings.myGroups, color = t.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(4.dp))
                    }
                    items(groups) { g ->
                        Row(
                            Modifier.fillMaxWidth().clickable { nav.navigate("groupChat/${g.id}") }.padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Avatar(size = 48, avatarUrl = g.avatarUrl, name = g.name)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(g.name, color = t.textColor, fontWeight = FontWeight.Medium)
                                Text(
                                    if (g.lastMessageText.isNotBlank()) g.lastMessageText else strings.noMessages,
                                    color = t.muted, fontSize = 12.sp, maxLines = 1
                                )
                            }
                        }
                    }
                    if (hasContacts) {
                        item { HorizontalDivider(color = t.card, modifier = Modifier.padding(vertical = 8.dp)) }
                    }
                }
                if (hasContacts) {
                    items(contacts) { user ->
                        val msg = lastMsgs[user.phone]
                        val isUnread = msg != null && msg.senderPhone != myPhone
                        val unreadCount = unreadCounts[user.phone] ?: 0

                        Row(
                            Modifier.fillMaxWidth().clickable { nav.navigate("chat/${user.phone}") }.padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Avatar(size = 48, avatarUrl = user.avatarUrl, name = user.name)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(user.name, color = t.textColor, fontWeight = FontWeight.Medium)
                                Text(
                                    msg?.text ?: strings.noMessages,
                                    color = if (isUnread) t.textColor else t.muted,
                                    fontSize = 12.sp, maxLines = 1,
                                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            if (unreadCount > 0) {
                                Box(Modifier.size(8.dp).background(Color(0xFF007AFF), CircleShape))
                            }
                            if (isUnread && unreadCount == 0) {
                                Box(Modifier.size(8.dp).background(Color(0xFF007AFF), CircleShape))
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ---------------- 7 SEARCH ---------------- */

@Composable
fun SearchScreen(nav: NavController, myPhone: String) {
    val strings = LocalStrings.current
    val t = LocalTheme.current
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<CloudUser>>(emptyList()) }

    LaunchedEffect(query) {
        if (query.length >= 2) results = FirebaseRepository.searchByUsername(query, myPhone)
        else results = emptyList()
    }

    Screen {
        Input(strings.searchHint, value = query, onValueChange = {
            if (it.all { c -> c in 'a'..'z' || c in 'A'..'Z' || c.isDigit() || c == '_' || c == '@' } && it.length <= 30) {
                query = it.filter { c -> c != '@' }
            }
        })
        Spacer(Modifier.height(16.dp))
        if (query.length < 2) Text(strings.searchPrompt, color = t.muted)
        else if (results.isEmpty()) Text(strings.searchEmpty, color = t.muted)
        else {
            LazyColumn {
                items(results) { user ->
                    Row(Modifier.fillMaxWidth().clickable { nav.navigate("userInfo/${user.phone}") }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Avatar(size = 48, avatarUrl = user.avatarUrl, name = user.name)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(user.name, color = t.textColor)
                            if (user.username.isNotBlank()) Text("@${user.username}", color = t.muted, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

/* ---------------- 8 CHAT ---------------- */

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(nav: NavController, myPhone: String, otherPhone: String) {
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current
    val t = LocalTheme.current
    var messages by remember { mutableStateOf<List<CloudMessage>>(emptyList()) }
    var text by remember { mutableStateOf("") }
    var otherUser by remember { mutableStateOf<CloudUser?>(null) }
    var deleteTarget by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(otherPhone) {
        otherUser = FirebaseRepository.getUser(otherPhone)
        messages = FirebaseRepository.getConversation(myPhone, otherPhone)
        FirebaseRepository.setLastReadTimestamp(myPhone, otherPhone)
    }

    LaunchedEffect(myPhone) {
        FirebaseRepository.updateLastSeen(myPhone)
    }

    DisposableEffect(otherPhone) {
        val listener = FirebaseRepository.listenConversation(myPhone, otherPhone) { updated ->
            messages = updated
            scope.launch { FirebaseRepository.setLastReadTimestamp(myPhone, otherPhone) }
        }
        onDispose { listener.remove() }
    }

    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(strings.deleteConfirm) },
            confirmButton = {
                TextButton(onClick = {
                    FirebaseRepository.deleteMessage(deleteTarget!!)
                    deleteTarget = null
                }) { Text(strings.delete, color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(strings.cancel) }
            }
        )
    }

    Column(Modifier.fillMaxSize().background(t.bg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).statusBarsPadding(), verticalAlignment = Alignment.CenterVertically) {
            Text("←", Modifier.clickable { nav.popBackStack() }, color = t.textColor, fontSize = 20.sp)
            Spacer(Modifier.width(12.dp))
            Row(Modifier.weight(1f).clickable { nav.navigate("userInfo/$otherPhone") }, verticalAlignment = Alignment.CenterVertically) {
                Avatar(size = 40, avatarUrl = otherUser?.avatarUrl ?: "", name = otherUser?.name ?: "?")
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(otherUser?.name ?: formatPhone(otherPhone), color = t.textColor, fontWeight = FontWeight.Medium)
                    val lastSeen = otherUser?.lastSeen ?: 0L
                    val status = formatLastSeen(lastSeen)
                    if (status.isNotBlank()) {
                        Text(
                            if (status == "online") strings.online else "$strings.lastSeen ${status.removePrefix("был(а) ")}",
                            color = if (status == "online") Color(0xFF34C759) else t.muted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = t.card)

        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(messages) { msg ->
                val isMe = msg.senderPhone == myPhone
                Column(Modifier.fillMaxWidth(), horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                    Box(
                        Modifier.background(if (isMe) Color.White else t.card, RoundedCornerShape(12.dp)).padding(10.dp)
                            .let { mod ->
                                if (isMe) mod.combinedClickable(onClick = {}, onLongClick = { deleteTarget = msg.id })
                                else mod
                            }
                    ) {
                        Text(msg.text, color = if (isMe) Color.Black else t.textColor, fontSize = 14.sp)
                    }
                    Text(formatTime(msg.timestamp), color = t.muted, fontSize = 10.sp)
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(12.dp).navigationBarsPadding(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier.weight(1f).height(48.dp).background(t.card, RoundedCornerShape(24.dp)).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text(strings.messageHint, color = t.muted.copy(alpha = 0.5f)) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = t.textColor,
                        focusedTextColor = t.textColor,
                        unfocusedTextColor = t.textColor
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                if (text.isNotBlank()) {
                    Text("→", Modifier.clickable {
                        FirebaseRepository.sendMessage(sender = myPhone, receiver = otherPhone, text = text.trim())
                        text = ""
                    }.padding(8.dp), color = Color(0xFF007AFF), fontSize = 22.sp)
                }
            }
        }
    }
}

/* ---------------- PROFILE ---------------- */

@Composable
fun ProfileScreen(nav: NavController, myPhone: String) {
    val strings = LocalStrings.current
    val t = LocalTheme.current
    var user by remember { mutableStateOf<CloudUser?>(null) }

    LaunchedEffect(myPhone) { user = FirebaseRepository.getUser(myPhone) }

    Screen {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(strings.profileTitle, color = t.textColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("✏️", Modifier.clickable { nav.navigate("editProfile") }, fontSize = 20.sp)
        }
        Spacer(Modifier.height(24.dp))
        Avatar(size = 72, avatarUrl = user?.avatarUrl ?: "", name = user?.name ?: "?")
        Spacer(Modifier.height(16.dp))
        Text(user?.name ?: "", color = t.textColor, fontSize = 18.sp)
        if (user?.username?.isNotBlank() == true) Text("@${user?.username}", color = t.muted, fontSize = 14.sp)
        Text(formatPhone(user?.phone ?: ""), color = t.muted, fontSize = 14.sp)
        if (user?.bio?.isNotBlank() == true) {
            Spacer(Modifier.height(8.dp))
            Text(user?.bio ?: "", color = t.muted, fontSize = 14.sp)
        }
    }
}

/* ---------------- EDIT PROFILE ---------------- */

@Composable
fun EditProfileScreen(nav: NavController, myPhone: String) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current
    val t = LocalTheme.current
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var avatarUrl by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var usernameTaken by remember { mutableStateOf(false) }

    LaunchedEffect(myPhone) {
        val u = FirebaseRepository.getUser(myPhone)
        if (u != null) {
            name = u.name; username = u.username; bio = u.bio; avatarUrl = u.avatarUrl
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val bytes = ctx.contentResolver.openInputStream(uri)?.readBytes()
                if (bytes != null) {
                    val url = FirebaseRepository.uploadAvatar(myPhone, bytes)
                    if (url != null) avatarUrl = url
                }
            }
        }
    }

    Screen {
        Text(strings.editProfile, color = t.textColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Box(Modifier.size(110.dp).clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, contentAlignment = Alignment.Center) {
            if (avatarUrl.isNotBlank()) {
                AsyncImage(model = avatarUrl, contentDescription = null, modifier = Modifier.size(110.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            } else {
                Avatar(size = 110, avatarUrl = "", name = name.ifBlank { "?" })
            }
            Box(Modifier.matchParentSize().clip(CircleShape).background(Color.Black.copy(alpha = 0.4f)), contentAlignment = Alignment.Center) {
                Text(strings.changePhoto, color = Color.White, fontSize = 11.sp, textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.height(32.dp))
        Input(strings.nameHint, value = name, onValueChange = { name = it })
        Spacer(Modifier.height(12.dp))
        Input(strings.usernameHint, value = username, onValueChange = {
            if (it.all { c -> c in 'a'..'z' || c in 'A'..'Z' || c.isDigit() || c == '_' || c == '@' } && it.length <= 30) {
                username = it.filter { c -> c != '@' }; usernameTaken = false
            }
        })
        if (username.isNotBlank() && username.length < 3) Text(strings.usernameMin, color = Color(0xFFFF4444), fontSize = 12.sp)
        if (usernameTaken) Text(strings.usernameTaken, color = Color(0xFFFF4444), fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Input(strings.bioHint, value = bio, onValueChange = { bio = it })
        Spacer(Modifier.height(24.dp))

        PrimaryButton(strings.save, onClick = {
            loading = true
            scope.launch {
                val u = username.trim()
                if (u.isNotBlank() && FirebaseRepository.isUsernameTaken(u, myPhone)) {
                    usernameTaken = true; loading = false; return@launch
                }
                FirebaseRepository.updateUser(myPhone, name.trim(), u, bio.trim())
                nav.popBackStack()
            }
        }, enabled = name.isNotBlank() && !loading && (username.isBlank() || username.length >= 3))

        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { nav.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
            Text(strings.cancel, color = t.textColor)
        }
    }
}

/* ---------------- SETTINGS ---------------- */

@Composable
fun SettingsScreen(nav: NavController, myPhone: String, isDark: Boolean, onThemeChange: (Boolean) -> Unit) {
    val strings = LocalStrings.current
    val t = LocalTheme.current
    var showLogout by remember { mutableStateOf(false) }

    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false },
            title = { Text(strings.logoutConfirm) },
            confirmButton = {
                TextButton(onClick = {
                    showLogout = false
                    nav.navigate("login") { popUpTo("settings") { inclusive = true } }
                }) { Text(strings.logout, color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showLogout = false }) { Text(strings.cancel) }
            }
        )
    }

    Screen {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("←", Modifier.clickable { nav.popBackStack() }, color = t.textColor, fontSize = 20.sp)
            Spacer(Modifier.width(12.dp))
            Text(strings.settingsTitle, color = t.textColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))

        // Profile
        Row(Modifier.fillMaxWidth().clickable { nav.navigate("editProfile") }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(size = 48, avatarUrl = "", name = "P")
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(strings.editProfile, color = t.textColor, fontWeight = FontWeight.Medium)
            }
            Text("›", color = t.muted, fontSize = 20.sp)
        }
        HorizontalDivider(color = t.card)

        // Theme
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(strings.themeTitle, color = t.textColor, modifier = Modifier.weight(1f))
            Switch(checked = isDark, onCheckedChange = onThemeChange, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF007AFF)))
        }
        HorizontalDivider(color = t.card)

        // About
        Row(Modifier.fillMaxWidth().clickable { /* go to about */ }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(strings.aboutTitle, color = t.textColor, modifier = Modifier.weight(1f))
            Text("v1.2", color = t.muted, fontSize = 14.sp)
        }
        HorizontalDivider(color = t.card)

        // Logout
        Row(Modifier.fillMaxWidth().clickable { showLogout = true }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(strings.logout, color = Color(0xFFFF4444), fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(24.dp))
        Text("Reefly v1.2", color = t.muted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

/* ---------------- 9–22 SIMPLE SCREENS ---------------- */

@Composable
fun UserInfoScreen(nav: NavController, myPhone: String, otherPhone: String) {
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current
    val t = LocalTheme.current
    var user by remember { mutableStateOf<CloudUser?>(null) }
    var isContact by remember { mutableStateOf(false) }
    var contactName by remember { mutableStateOf<String?>(null) }
    var showRename by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf("") }
    var myContacts by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(otherPhone) {
        user = FirebaseRepository.getUser(otherPhone)
        val phones = FirebaseRepository.getMyContactPhones(myPhone)
        myContacts = phones
        isContact = otherPhone in phones
        contactName = FirebaseRepository.getContactName(myPhone, otherPhone)
    }

    if (showRename) {
        AlertDialog(
            onDismissRequest = { showRename = false },
            title = { Text("Сменить имя") },
            text = {
                OutlinedTextField(value = renameText, onValueChange = { renameText = it },
                    placeholder = { Text("Новое имя") },
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = t.card, unfocusedContainerColor = t.card,
                        focusedTextColor = t.textColor, unfocusedTextColor = t.textColor,
                        cursorColor = t.textColor, focusedBorderColor = t.muted.copy(alpha = 0.3f), unfocusedBorderColor = t.card))
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        FirebaseRepository.setContactName(myPhone, otherPhone, renameText.trim())
                        contactName = renameText.trim()
                        showRename = false
                    }
                }) { Text("Готово") }
            },
            dismissButton = { TextButton(onClick = { showRename = false }) { Text("Отмена") } }
        )
    }

    Screen {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("←", Modifier.clickable { nav.popBackStack() }, color = t.textColor, fontSize = 20.sp)
            Spacer(Modifier.width(12.dp))
            Text(strings.infoTitle, color = t.textColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(32.dp))

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Avatar(size = 96, avatarUrl = user?.avatarUrl ?: "", name = user?.name ?: "?")
        }
        Spacer(Modifier.height(16.dp))
        Text(contactName ?: user?.name ?: "", color = t.textColor, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        if (contactName != null && user?.name != contactName) {
            Text("@${user?.name ?: ""}", color = t.muted, fontSize = 13.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
        if (user?.username?.isNotBlank() == true) {
            Text("@${user?.username}", color = t.muted, fontSize = 14.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
        Text(formatPhone(user?.phone ?: ""), color = t.muted, fontSize = 14.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        if (user?.bio?.isNotBlank() == true) {
            Spacer(Modifier.height(12.dp))
            Text(user?.bio ?: "", color = t.muted, fontSize = 14.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(32.dp))

        Button(
            onClick = { nav.navigate("chat/$otherPhone") },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Написать сообщение", color = Color.Black)
        }
        Spacer(Modifier.height(12.dp))

        if (isContact) {
            Button(
                onClick = { showRename = true; renameText = contactName ?: user?.name ?: "" },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = t.card),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Сменить имя", color = t.textColor) }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    scope.launch {
                        FirebaseRepository.removeContact(myPhone, otherPhone)
                        isContact = false; myContacts = myContacts - otherPhone
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF4444)),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Удалить из контактов") }
        } else {
            Button(
                onClick = {
                    scope.launch {
                        FirebaseRepository.addContact(myPhone, otherPhone)
                        isContact = true; myContacts = myContacts + otherPhone
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Добавить в контакты", color = Color.White) }
        }
    }
}
@Composable
fun CreateGroupScreen(nav: NavController, myPhone: String) {
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current
    val t = LocalTheme.current
    var contacts by remember { mutableStateOf<List<CloudUser>>(emptyList()) }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var groupName by remember { mutableStateOf("") }
    var avatarUri by remember { mutableStateOf<Uri?>(null) }
    var avatarUrl by remember { mutableStateOf("") }
    var creating by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { contacts = FirebaseRepository.getContacts(myPhone) }

    Screen {
        Text(strings.groupTitle, color = t.textColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Text(strings.groupSelectMembers, color = t.textColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))

        if (contacts.isEmpty()) {
            Text("Нет контактов", color = t.muted, fontSize = 14.sp)
        } else {
            LazyColumn(Modifier.weight(1f)) {
                items(contacts) { user ->
                    val isSel = user.phone in selected
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            selected = if (isSel) selected - user.phone else selected + user.phone
                        }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = isSel, onCheckedChange = {
                            selected = if (it) selected + user.phone else selected - user.phone
                        })
                        Spacer(Modifier.width(8.dp))
                        Avatar(size = 40, avatarUrl = user.avatarUrl, name = user.name)
                        Spacer(Modifier.width(10.dp))
                        Text(user.name, color = t.textColor)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Input(strings.groupNameHint, value = groupName, onValueChange = { groupName = it })
        Spacer(Modifier.height(16.dp))

        val canCreate = selected.isNotEmpty() && groupName.isNotBlank()
        PrimaryButton(strings.groupCreate, enabled = canCreate && !creating, onClick = {
            if (!canCreate) return@PrimaryButton
            creating = true
            scope.launch {
                val gid = FirebaseRepository.createGroup(groupName.trim(), myPhone, selected.toList(), "")
                if (gid != null) {
                    nav.navigate("groupChat/$gid") { popUpTo("createGroup") { inclusive = true } }
                }
            }
        })
        if (!canCreate && selected.isEmpty()) {
            Text(strings.groupNoMembers, color = Color(0xFFFF4444), fontSize = 12.sp)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GroupChatScreen(nav: NavController, myPhone: String, groupId: String) {
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current
    val t = LocalTheme.current
    var messages by remember { mutableStateOf<List<CloudGroupMessage>>(emptyList()) }
    var text by remember { mutableStateOf("") }
    var group by remember { mutableStateOf<CloudGroup?>(null) }
    var deleteTarget by remember { mutableStateOf<String?>(null) }
    var myName by remember { mutableStateOf("") }

    LaunchedEffect(groupId) {
        group = FirebaseRepository.getGroup(groupId)
        messages = FirebaseRepository.getGroupMessages(groupId)
        myName = FirebaseRepository.getUser(myPhone)?.name ?: myPhone
    }

    DisposableEffect(groupId) {
        val listener = FirebaseRepository.listenGroupMessages(groupId) { messages = it }
        onDispose { listener.remove() }
    }

    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(strings.deleteConfirm) },
            confirmButton = {
                TextButton(onClick = { FirebaseRepository.deleteMessage(deleteTarget!!); deleteTarget = null }) {
                    Text(strings.delete, color = Color.Red)
                }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(strings.cancel) } }
        )
    }

    Column(Modifier.fillMaxSize().background(t.bg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).statusBarsPadding(), verticalAlignment = Alignment.CenterVertically) {
            Text("←", Modifier.clickable { nav.popBackStack() }, color = t.textColor, fontSize = 20.sp)
            Spacer(Modifier.width(12.dp))
            Avatar(size = 40, avatarUrl = group?.avatarUrl ?: "", name = group?.name ?: "Г")
            Spacer(Modifier.width(10.dp))
            Column {
                Text(group?.name ?: "Группа", color = t.textColor, fontWeight = FontWeight.Medium)
                Text("${group?.participants?.size ?: 0} участников", color = t.muted, fontSize = 11.sp)
            }
        }

        HorizontalDivider(color = t.card)

        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(messages) { msg ->
                val isMe = msg.senderPhone == myPhone
                Column(Modifier.fillMaxWidth(), horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                    if (!isMe) {
                        Text(msg.senderName, color = Color(0xFF007AFF), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                    Box(
                        Modifier.background(if (isMe) Color.White else t.card, RoundedCornerShape(12.dp)).padding(10.dp)
                            .let { mod -> if (isMe) mod.combinedClickable(onClick = {}, onLongClick = { deleteTarget = msg.id }) else mod }
                    ) {
                        Text(msg.text, color = if (isMe) Color.Black else t.textColor, fontSize = 14.sp)
                    }
                    Text(formatTime(msg.timestamp), color = t.muted, fontSize = 10.sp)
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(12.dp).navigationBarsPadding(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier.weight(1f).height(48.dp).background(t.card, RoundedCornerShape(24.dp)).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = text, onValueChange = { text = it },
                    placeholder = { Text(strings.messageHint, color = t.muted.copy(alpha = 0.5f)) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = t.textColor, focusedTextColor = t.textColor, unfocusedTextColor = t.textColor
                    ),
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                if (text.isNotBlank()) {
                    Text("→", Modifier.clickable {
                        FirebaseRepository.sendGroupMessage(groupId, myPhone, myName, text.trim())
                        text = ""
                    }.padding(8.dp), color = Color(0xFF007AFF), fontSize = 22.sp)
                }
            }
        }
    }
}
@Composable fun PrivacyScreen(nav: NavController) = Screen { val s = LocalStrings.current; val t = LocalTheme.current; Text(s.privacyTitle, color = t.textColor) }
@Composable fun NotificationsScreen(nav: NavController) = Screen { val s = LocalStrings.current; val t = LocalTheme.current; Text(s.notificationsTitle, color = t.textColor) }
@Composable fun AppearanceScreen(nav: NavController) = Screen { val s = LocalStrings.current; val t = LocalTheme.current; Text(s.appearanceTitle, color = t.textColor) }
@Composable fun StorageScreen(nav: NavController) = Screen { val s = LocalStrings.current; val t = LocalTheme.current; Text(s.storageTitle, color = t.textColor) }
@Composable fun FavoritesScreen(nav: NavController) = Screen { val s = LocalStrings.current; val t = LocalTheme.current; Text(s.favoritesTitle, color = t.textColor) }
@Composable fun AboutScreen(nav: NavController) = Screen { val s = LocalStrings.current; val t = LocalTheme.current; Text(s.aboutTitle, color = t.textColor) }
@Composable fun ArchiveScreen(nav: NavController) = Screen { val s = LocalStrings.current; val t = LocalTheme.current; Text(s.archiveTitle, color = t.textColor) }
@Composable fun MediaViewerScreen(nav: NavController) = Screen { val s = LocalStrings.current; val t = LocalTheme.current; Box(Modifier.fillMaxSize()) { Text(s.mediaTitle, color = t.textColor) } }
@Composable fun FileViewerScreen(nav: NavController) = Screen { val s = LocalStrings.current; val t = LocalTheme.current; Text(s.fileTitle, color = t.textColor) }
