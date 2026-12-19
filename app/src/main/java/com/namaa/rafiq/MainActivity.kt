package com.namaa.rafiq

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------- الألوان ----------
private val RGreen = Color(0xFF1F4E4A)
private val RSage = Color(0xFF6FA58F)
private val RCream = Color(0xFFF4F1EC)
private val RInk = Color(0xFF22302E)
private val RMuted = Color(0xFF55645F)
private val RTrack = Color(0xFFE8E4DC)
private val RSageTint = Color(0xFFE4EEE8)
private val RMistTint = Color(0xFFE3ECF4)
private val RLilacTint = Color(0xFFECE8F5)
private val RBlushTint = Color(0xFFF7E6E0)
private val RBlue = Color(0xFF7FA3C7)
private val RRed = Color(0xFFB3261E)
private val kidTints = listOf(Color(0xFFCFE3F5), Color(0xFFE3D9F3), Color(0xFFD5F0E3))

private val greenBrush = Brush.verticalGradient(listOf(Color(0xFF1F4E4A), Color(0xFF3F7468)))
private val blueBrush = Brush.verticalGradient(listOf(Color(0xFF2F4A6B), Color(0xFF4F7396)))
private val plumBrush = Brush.verticalGradient(listOf(Color(0xFF4A3F6B), Color(0xFF6A5D96)))

// ---------- البيانات ----------
data class Kid(val id: Long, val name: String, val age: Int)
data class Session(val kidId: Long, val rating: Int, val note: String, val date: String)
data class Homework(val kidId: Long, val text: String, val date: String)
data class Msg(val text: String, val fromTeacher: Boolean)

class AppStore(context: Context) {
    private val prefs = context.getSharedPreferences("rafiq", Context.MODE_PRIVATE)
    val kids = mutableStateListOf<Kid>()
    val sessions = mutableStateListOf<Session>()
    val homework = mutableStateListOf<Homework>()
    val messages = mutableStateListOf<Msg>()
    var role by mutableStateOf(prefs.getString("role", "") ?: "")
        private set

    init {
        val k = JSONArray(prefs.getString("kids", "[]"))
        for (i in 0 until k.length()) {
            val o = k.getJSONObject(i)
            kids.add(Kid(o.getLong("id"), o.getString("name"), o.getInt("age")))
        }
        val s = JSONArray(prefs.getString("sessions", "[]"))
        for (i in 0 until s.length()) {
            val o = s.getJSONObject(i)
            sessions.add(Session(o.getLong("kidId"), o.getInt("rating"), o.getString("note"), o.getString("date")))
        }
        val h = JSONArray(prefs.getString("homework", "[]"))
        for (i in 0 until h.length()) {
            val o = h.getJSONObject(i)
            homework.add(Homework(o.getLong("kidId"), o.getString("text"), o.getString("date")))
        }
        val m = JSONArray(prefs.getString("messages", "[]"))
        for (i in 0 until m.length()) {
            val o = m.getJSONObject(i)
            messages.add(Msg(o.getString("text"), o.getBoolean("fromTeacher")))
        }
    }

    private fun save() {
        val k = JSONArray()
        kids.forEach { k.put(JSONObject().put("id", it.id).put("name", it.name).put("age", it.age)) }
        val s = JSONArray()
        sessions.forEach {
            s.put(JSONObject().put("kidId", it.kidId).put("rating", it.rating).put("note", it.note).put("date", it.date))
        }
        val h = JSONArray()
        homework.forEach { h.put(JSONObject().put("kidId", it.kidId).put("text", it.text).put("date", it.date)) }
        val m = JSONArray()
        messages.forEach { m.put(JSONObject().put("text", it.text).put("fromTeacher", it.fromTeacher)) }
        prefs.edit()
            .putString("kids", k.toString())
            .putString("sessions", s.toString())
            .putString("homework", h.toString())
            .putString("messages", m.toString())
            .putString("role", role)
            .apply()
    }

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    @JvmName("changeRole")
    fun setRole(r: String) { role = r; save() }

    fun addKid(name: String, age: Int) {
        kids.add(Kid(System.currentTimeMillis(), name, age)); save()
    }

    fun deleteKid(id: Long) {
        kids.removeAll { it.id == id }
        sessions.removeAll { it.kidId == id }
        homework.removeAll { it.kidId == id }
        save()
    }

    fun addSession(kidId: Long, rating: Int, note: String) {
        sessions.add(Session(kidId, rating, note, today())); save()
    }

    fun addHomework(kidId: Long, text: String) {
        homework.add(Homework(kidId, text, today()))
        val name = kids.firstOrNull { it.id == kidId }?.name ?: ""
        messages.add(Msg("واجب جديد لـ $name: $text", true))
        save()
    }

    fun addMessage(text: String, fromTeacher: Boolean) {
        messages.add(Msg(text, fromTeacher)); save()
    }

    fun avg(kidId: Long): Float {
        val r = sessions.filter { it.kidId == kidId }.map { it.rating }
        return if (r.isEmpty()) 0f else r.average().toFloat() / 5f
    }

    fun count(kidId: Long): Int = sessions.count { it.kidId == kidId }
}

fun buildReport(store: AppStore, kid: Kid): String {
    val ss = store.sessions.filter { it.kidId == kid.id }
    val hw = store.homework.lastOrNull { it.kidId == kid.id }
    val avg = "%.1f".format(store.avg(kid.id) * 5)
    return "تقرير الطفل: ${kid.name}\n" +
            "العمر: ${kid.age} سنين\n" +
            "عدد الجلسات: ${ss.size}\n" +
            "متوسط التقييم: $avg من 5\n" +
            "آخر ملاحظة: ${ss.lastOrNull()?.note ?: "لا يوجد"}\n" +
            "آخر واجب: ${hw?.text ?: "لا يوجد"}"
}

enum class Screen { Login, Home, Kids, Kid, Session, Chat, Parent, Account }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = AppStore(applicationContext)
        setContent { RafiqApp(store) }
    }
}

// ---------- التطبيق والتنقل ----------
@Composable
fun RafiqApp(store: AppStore) {
    var screen by remember {
        mutableStateOf(
            when (store.role) {
                "parent" -> Screen.Parent
                "teacher" -> Screen.Home
                else -> Screen.Login
            }
        )
    }
    var kidId by remember { mutableStateOf(0L) }
    val isParent = store.role == "parent"

    val teacherTabs = listOf(
        "الرئيسية" to Screen.Home, "الأطفال" to Screen.Kids,
        "الشات" to Screen.Chat, "حسابي" to Screen.Account
    )
    val parentTabs = listOf(
        "الرئيسية" to Screen.Parent, "الشات" to Screen.Chat, "حسابي" to Screen.Account
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = lightColorScheme(primary = RGreen, background = RCream)) {
            Column(Modifier.fillMaxSize().background(RCream)) {
                Box(Modifier.weight(1f)) {
                    when (screen) {
                        Screen.Login -> LoginScreen { parent ->
                            store.setRole(if (parent) "parent" else "teacher")
                            screen = if (parent) Screen.Parent else Screen.Home
                        }
                        Screen.Home -> HomeScreen(store) { kidId = it; screen = Screen.Kid }
                        Screen.Kids -> KidsScreen(store) { kidId = it; screen = Screen.Kid }
                        Screen.Kid -> KidScreen(
                            store, kidId,
                            onSession = { screen = Screen.Session },
                            onDeleted = { screen = Screen.Kids }
                        )
                        Screen.Session -> SessionScreen(store, kidId) { screen = Screen.Kid }
                        Screen.Chat -> ChatScreen(store, isParent)
                        Screen.Parent -> ParentScreen(store)
                        Screen.Account -> AccountScreen(store) {
                            store.setRole("")
                            screen = Screen.Login
                        }
                    }
                }
                if (screen != Screen.Login) {
                    BottomBar(if (isParent) parentTabs else teacherTabs, screen) { screen = it }
                }
            }
        }
    }
}

// ---------- مكونات مشتركة ----------
@Composable
fun Txt(
    text: String, size: Int = 14, bold: Boolean = false,
    color: Color = RInk, align: TextAlign? = null
) {
    Text(
        text, color = color, fontSize = size.sp, textAlign = align,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
    )
}

@Composable
fun Sprout(boxSize: Dp = 80.dp) {
    Canvas(Modifier.size(boxSize)) {
        val w = size.width
        drawLine(
            Color.White, Offset(w * 0.5f, w * 0.9f), Offset(w * 0.5f, w * 0.47f),
            strokeWidth = w * 0.06f, cap = StrokeCap.Round
        )
        val left = Path().apply {
            moveTo(w * 0.5f, w * 0.56f)
            cubicTo(w * 0.22f, w * 0.56f, w * 0.16f, w * 0.34f, w * 0.19f, w * 0.19f)
            cubicTo(w * 0.41f, w * 0.19f, w * 0.53f, w * 0.34f, w * 0.5f, w * 0.56f)
            close()
        }
        drawPath(left, Color.White)
        val right = Path().apply {
            moveTo(w * 0.5f, w * 0.47f)
            cubicTo(w * 0.5f, w * 0.25f, w * 0.66f, w * 0.16f, w * 0.84f, w * 0.16f)
            cubicTo(w * 0.88f, w * 0.38f, w * 0.75f, w * 0.5f, w * 0.5f, w * 0.47f)
            close()
        }
        drawPath(right, Color.White, alpha = 0.75f)
    }
}

@Composable
fun Header(title: String, subtitle: String, brush: Brush = greenBrush) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
            .background(brush)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Sprout(44.dp)
        Column {
            Txt(title, 26, true, Color.White)
            Txt(subtitle, 14, false, Color.White)
        }
    }
}

@Composable
fun Page(
    title: String, subtitle: String, brush: Brush = greenBrush,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header(title, subtitle, brush)
        Column(
            Modifier.offset(y = (-30).dp).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@Composable
fun AppCard(
    modifier: Modifier = Modifier, bg: Color = Color.White,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun Bar(p: Float, color: Color = RSage) {
    Box(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(RTrack)) {
        Box(Modifier.fillMaxWidth(p).fillMaxHeight().clip(CircleShape).background(color))
    }
}

@Composable
fun Ring(p: Float, color: Color = RSage) {
    Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            val inset = 6.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            drawArc(
                color = RTrack, startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize, style = stroke
            )
            drawArc(
                color = color, startAngle = -90f, sweepAngle = 360f * p, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize, style = stroke
            )
        }
        Txt("${(p * 100).toInt()}%", 26, true)
    }
}

@Composable
fun BigButton(
    text: String, filled: Boolean = true,
    modifier: Modifier = Modifier.fillMaxWidth(), onClick: () -> Unit
) {
    Box(
        modifier.height(52.dp).clip(CircleShape)
            .background(if (filled) RGreen else Color.White)
            .border(2.dp, RGreen, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Txt(text, 16, true, if (filled) Color.White else RGreen) }
}

@Composable
fun RowText(a: String, b: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Txt(a, 14, true)
        Txt(b, 14, false, RMuted)
    }
}

@Composable
fun KidCard(k: Kid, progress: Float, sessionsCount: Int, onClick: () -> Unit) {
    AppCard(Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(50.dp)
                    .clip(RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp, bottomEnd = 25.dp, bottomStart = 6.dp))
                    .background(kidTints[(k.id % 3).toInt()]),
                contentAlignment = Alignment.Center
            ) { Txt(k.name.take(1), 22, true, RGreen) }
            Column {
                Txt(k.name, 16, true)
                Txt("${k.age} سنين – $sessionsCount جلسة", 13, false, RMuted)
            }
        }
        Bar(progress)
    }
}

@Composable
fun BottomBar(items: List<Pair<String, Screen>>, current: Screen, onClick: (Screen) -> Unit) {
    Row(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)
            .clip(RoundedCornerShape(30.dp)).background(RGreen).padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items.forEach { (label, target) ->
            val selected = current == target ||
                    (target == Screen.Kids && (current == Screen.Kid || current == Screen.Session))
            Box(
                Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(24.dp))
                    .background(if (selected) Color.White else Color.Transparent)
                    .clickable { onClick(target) },
                contentAlignment = Alignment.Center
            ) {
                Txt(label, 13, true, if (selected) RGreen else Color(0xFFD3E3DB))
            }
        }
    }
}

// ---------- نوافذ الحوار ----------
@Composable
fun AddKidDialog(onAdd: (String, Int) -> Unit, onClose: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("إضافة طفل") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("اسم الطفل") }, singleLine = true)
                OutlinedTextField(
                    age, { age = it }, label = { Text("السن") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (error.isNotEmpty()) Txt(error, 13, false, RRed)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val a = age.toIntOrNull()
                if (name.isBlank()) error = "اكتبي اسم الطفل"
                else if (a == null || a !in 1..18) error = "السن لازم يكون من 1 لـ 18"
                else onAdd(name.trim(), a)
            }) { Text("إضافة") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}

@Composable
fun HomeworkDialog(kidName: String, onSend: (String) -> Unit, onClose: () -> Unit) {
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("واجب لـ $kidName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(text, { text = it }, label = { Text("اكتبي الواجب") })
                if (error.isNotEmpty()) Txt(error, 13, false, RRed)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (text.isBlank()) error = "اكتبي نص الواجب" else onSend(text.trim())
            }) { Text("إرسال") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}

@Composable
fun ConfirmDialog(title: String, text: String, onYes: () -> Unit, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onYes) { Text("تأكيد") } },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}

@Composable
fun ReportDialog(report: String, onClose: () -> Unit) {
    val ctx = LocalContext.current
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("التقرير") },
        text = { Text(report) },
        confirmButton = {
            TextButton(onClick = {
                val i = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, report)
                }
                ctx.startActivity(Intent.createChooser(i, "مشاركة التقرير"))
            }) { Text("مشاركة") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إغلاق") } }
    )
}

// ---------- الشاشات ----------
@Composable
fun LoginScreen(onLogin: (Boolean) -> Unit) {
    var parent by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 44.dp, bottomEnd = 44.dp))
                .background(greenBrush).statusBarsPadding()
                .padding(top = 40.dp, bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Sprout(90.dp)
            Txt("رفيق", 48, true, Color.White)
            Txt("كل طفل بيكبر بطريقته، ورفيق جنبه", 15, false, Color.White)
        }
        Column(Modifier.offset(y = (-40).dp).padding(horizontal = 20.dp)) {
            AppCard {
                Row(Modifier.fillMaxWidth().clip(CircleShape).background(RSageTint).padding(4.dp)) {
                    listOf("أنا مدرس" to false, "ولي أمر" to true).forEach { (label, value) ->
                        Box(
                            Modifier.weight(1f).height(46.dp).clip(CircleShape)
                                .background(if (parent == value) RGreen else Color.Transparent)
                                .clickable { parent = value },
                            contentAlignment = Alignment.Center
                        ) { Txt(label, 15, true, if (parent == value) Color.White else RGreen) }
                    }
                }
                OutlinedTextField(
                    email, { email = it }, Modifier.fillMaxWidth(),
                    label = { Text("البريد الإلكتروني") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(20.dp)
                )
                OutlinedTextField(
                    pass, { pass = it }, Modifier.fillMaxWidth(),
                    label = { Text("كلمة المرور") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(20.dp)
                )
                if (error.isNotEmpty()) Txt(error, 13, false, RRed)
                BigButton("يلا نبدأ") {
                    error = when {
                        !email.contains("@") || !email.contains(".") -> "اكتبي بريد إلكتروني صحيح"
                        pass.length < 6 -> "كلمة المرور لازم تكون 6 حروف على الأقل"
                        else -> ""
                    }
                    if (error.isEmpty()) onLogin(parent)
                }
            }
        }
    }
}

@Composable
fun KidsSection(store: AppStore, onKid: (Long) -> Unit) {
    var showAdd by remember { mutableStateOf(false) }
    if (store.kids.isEmpty()) {
        AppCard { Txt("لسه مفيش أطفال. دوسي «إضافة طفل» عشان تبدأي.", 14, false, RMuted) }
    }
    store.kids.forEach { k ->
        KidCard(k, store.avg(k.id), store.count(k.id)) { onKid(k.id) }
    }
    BigButton("+ إضافة طفل") { showAdd = true }
    if (showAdd) {
        AddKidDialog(
            onAdd = { n, a -> store.addKid(n, a); showAdd = false },
            onClose = { showAdd = false }
        )
    }
}

@Composable
fun HomeScreen(store: AppStore, onKid: (Long) -> Unit) {
    Page("صباح الخير", "عندك ${store.kids.size} أطفال في المتابعة") {
        AppCard(bg = RSageTint) {
            Txt("ملخص", 16, true)
            RowText("عدد الأطفال", "${store.kids.size}")
            RowText("عدد الجلسات المسجلة", "${store.sessions.size}")
            RowText("الواجبات المرسلة", "${store.homework.size}")
        }
        Txt("أطفالي", 19, true)
        KidsSection(store, onKid)
    }
}

@Composable
fun KidsScreen(store: AppStore, onKid: (Long) -> Unit) {
    Page("الأطفال", "اختاري طفل لعرض ملفه") {
        KidsSection(store, onKid)
    }
}

@Composable
fun KidScreen(store: AppStore, kidId: Long, onSession: () -> Unit, onDeleted: () -> Unit) {
    val kid = store.kids.firstOrNull { it.id == kidId }
    var hw by remember { mutableStateOf(false) }
    var report by remember { mutableStateOf(false) }
    var del by remember { mutableStateOf(false) }
    if (kid == null) {
        Page("الطفل", "مش موجود") { BigButton("رجوع", onClick = onDeleted) }
        return
    }
    Page(kid.name, "${kid.age} سنين – صعوبات تعلم") {
        AppCard {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Ring(store.avg(kid.id)) }
            Txt("متوسط تقييم الجلسات (${store.count(kid.id)} جلسة)", 14, false, RMuted, TextAlign.Center)
        }
        AppCard(bg = RMistTint) {
            Txt("آخر الجلسات", 16, true)
            val list = store.sessions.filter { it.kidId == kid.id }.reversed().take(5)
            if (list.isEmpty()) Txt("لسه مفيش جلسات مسجلة", 14, false, RMuted)
            list.forEach { Txt("• ${it.date} – تقييم ${it.rating}/5 – ${it.note}", 14) }
        }
        BigButton("تسجيل جلسة", onClick = onSession)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BigButton("إرسال واجب", false, Modifier.weight(1f)) { hw = true }
            BigButton("التقرير", false, Modifier.weight(1f)) { report = true }
        }
        Box(
            Modifier.fillMaxWidth().clickable { del = true }.padding(12.dp),
            contentAlignment = Alignment.Center
        ) { Txt("حذف الطفل", 14, true, RRed) }
    }
    if (hw) {
        HomeworkDialog(kid.name, onSend = { store.addHomework(kid.id, it); hw = false }, onClose = { hw = false })
    }
    if (report) ReportDialog(buildReport(store, kid)) { report = false }
    if (del) {
        ConfirmDialog(
            "حذف ${kid.name}", "هيتم حذف الطفل وكل جلساته وواجباته. متأكدة؟",
            onYes = { del = false; store.deleteKid(kid.id); onDeleted() },
            onClose = { del = false }
        )
    }
}

@Composable
fun SessionScreen(store: AppStore, kidId: Long, onDone: () -> Unit) {
    val kid = store.kids.firstOrNull { it.id == kidId }
    var rating by remember { mutableStateOf(4) }
    var note by remember { mutableStateOf("") }
    Page("جلسة جديدة", "مع ${kid?.name ?: ""}", plumBrush) {
        AppCard(bg = RSageTint) {
            Txt("الجلسة كانت عاملة إزاي؟", 16, true)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                (1..5).forEach { i ->
                    Box(
                        Modifier.size(52.dp).clip(CircleShape)
                            .background(if (i <= rating) RGreen else Color.White)
                            .clickable { rating = i },
                        contentAlignment = Alignment.Center
                    ) { Txt("$i", 18, true, if (i <= rating) Color.White else RGreen) }
                }
            }
        }
        OutlinedTextField(
            note, { note = it }, Modifier.fillMaxWidth(),
            label = { Text("ملاحظات الجلسة") }, shape = RoundedCornerShape(20.dp)
        )
        BigButton("حفظ الجلسة") {
            store.addSession(kidId, rating, note.trim().ifBlank { "بدون ملاحظات" })
            onDone()
        }
        BigButton("إلغاء", false) { onDone() }
    }
}

@Composable
fun ChatScreen(store: AppStore, isParent: Boolean) {
    var text by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Header("المحادثة", if (isParent) "مع المدرس" else "مع أولياء الأمور", plumBrush)
        if (store.messages.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Txt("ابدأي المحادثة بأول رسالة", 14, false, RMuted)
            }
        } else {
            LazyColumn(
                Modifier.weight(1f).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(store.messages) { m ->
                    val mine = m.fromTeacher != isParent
                    Box(
                        Modifier.fillMaxWidth(),
                        contentAlignment = if (mine) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Box(
                            Modifier.widthIn(max = 260.dp).clip(RoundedCornerShape(22.dp))
                                .background(if (mine) RGreen else Color.White)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) { Txt(m.text, 14, false, if (mine) Color.White else RInk) }
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().imePadding().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                text, { text = it }, Modifier.weight(1f),
                placeholder = { Text("اكتب رسالة") }, singleLine = true,
                shape = RoundedCornerShape(26.dp)
            )
            BigButton("إرسال", modifier = Modifier.width(90.dp)) {
                if (text.isNotBlank()) {
                    store.addMessage(text.trim(), !isParent)
                    text = ""
                }
            }
        }
    }
}

@Composable
fun ParentScreen(store: AppStore) {
    var sel by remember { mutableStateOf(0L) }
    var report by remember { mutableStateOf(false) }
    val kid = store.kids.firstOrNull { it.id == sel } ?: store.kids.firstOrNull()
    Page("أهلاً بيك", if (kid == null) "متابعة الأطفال" else "رحلة ${kid.name}", blueBrush) {
        if (kid == null) {
            AppCard { Txt("المدرس لسه ما أضافش أطفال.", 14, false, RMuted) }
        } else {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                store.kids.forEach { k ->
                    Box(
                        Modifier.clip(CircleShape)
                            .background(if (k.id == kid.id) RGreen else Color.White)
                            .clickable { sel = k.id }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) { Txt(k.name, 14, true, if (k.id == kid.id) Color.White else RGreen) }
                }
            }
            AppCard {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Ring(store.avg(kid.id), RBlue) }
                Txt("متوسط تقييم الجلسات", 14, false, RMuted, TextAlign.Center)
            }
            AppCard(bg = RMistTint) {
                Txt("آخر ملاحظة من المدرس", 16, true)
                val last = store.sessions.lastOrNull { it.kidId == kid.id }
                Txt(last?.let { "${it.date}: ${it.note}" } ?: "لسه مفيش ملاحظات", 14, false, RMuted)
            }
            AppCard(bg = RBlushTint) {
                Txt("الواجب المطلوب", 16, true)
                Txt(store.homework.lastOrNull { it.kidId == kid.id }?.text ?: "مفيش واجب حاليًا", 14, false, RMuted)
            }
            BigButton("عرض التقرير") { report = true }
        }
    }
    if (report && kid != null) ReportDialog(buildReport(store, kid)) { report = false }
}

@Composable
fun AccountScreen(store: AppStore, onLogout: () -> Unit) {
    Page("حسابي", if (store.role == "parent") "ولي أمر" else "مدرس") {
        AppCard {
            RowText("الدور", if (store.role == "parent") "ولي أمر" else "مدرس")
            RowText("عدد الأطفال", "${store.kids.size}")
            RowText("عدد الجلسات", "${store.sessions.size}")
        }
        BigButton("تسجيل الخروج", onClick = onLogout)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun LoginPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LoginScreen { }
    }
}