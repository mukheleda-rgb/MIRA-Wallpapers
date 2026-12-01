package com.mira.wallpapers

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MiraApp() }
    }
}

private data class WallCategory(val title: String, val subtitle: String, val colors: List<Color>, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val categories = listOf(
    WallCategory("طبيعة", "مناظر وسماء", listOf(Color(0xFF164E63), Color(0xFF67E8F9)), Icons.Rounded.Landscape),
    WallCategory("تجريدي", "ألوان وأشكال", listOf(Color(0xFF581C87), Color(0xFFC084FC)), Icons.Rounded.AutoAwesome),
    WallCategory("AMOLED", "أسود عميق", listOf(Color(0xFF020617), Color(0xFF334155)), Icons.Rounded.DarkMode),
    WallCategory("عمارة", "مدن وتصاميم", listOf(Color(0xFF78350F), Color(0xFFFBBF24)), Icons.Rounded.Apartment),
    WallCategory("فضاء", "الكون والكواكب", listOf(Color(0xFF1E1B4B), Color(0xFF818CF8)), Icons.Rounded.Public),
    WallCategory("بسيط", "Minimal", listOf(Color(0xFF14532D), Color(0xFF86EFAC)), Icons.Rounded.Circle)
)

@Composable
private fun MiraApp() {
    var selectedTab by remember { mutableStateOf(0) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val bg = Color(0xFF090B13)
    val surface = Color(0xFF151A28)
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF8BE9D2),
            secondary = Color(0xFFB8A5FF),
            background = bg,
            surface = surface
        )
    ) {
        Scaffold(
            containerColor = bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF111522), contentColor = Color.White) {
                    val tabs = listOf("اكتشف", "التصنيفات", "المفضلة", "الإعدادات")
                    val icons = listOf(Icons.Rounded.Explore, Icons.Rounded.GridView, Icons.Rounded.FavoriteBorder, Icons.Rounded.Settings)
                    tabs.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when (selectedTab) {
                    0 -> DiscoverScreen(search, { search = it }, selectedCategory, { selectedCategory = it }, surface)
                    1 -> CategoriesScreen(surface) { selectedCategory = it; selectedTab = 0 }
                    2 -> EmptyScreen(Icons.Rounded.FavoriteBorder, "مفضلتك تنتظرك", "أضف الخلفيات التي تعجبك إلى قائمة المفضلة")
                    else -> SettingsScreen(surface)
                }
            }
        }
    }
}

@Composable
private fun DiscoverScreen(
    search: String,
    onSearch: (String) -> Unit,
    selectedCategory: String?,
    onCategory: (String?) -> Unit,
    surface: Color
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("MIRA", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                Text("WALLPAPERS  •  YOUR SCREEN, YOUR STYLE", color = Color(0xFF8BE9D2), fontSize = 9.sp, letterSpacing = 1.2.sp)
            }
            Surface(shape = RoundedCornerShape(16.dp), color = surface) {
                Icon(Icons.Rounded.NotificationsNone, null, tint = Color.White, modifier = Modifier.padding(12.dp))
            }
        }
        Spacer(Modifier.height(26.dp))
        Text("اكتشف خلفيتك القادمة", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("مساحة من الإلهام لشاشتك", color = Color.LightGray, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = search, onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("ابحث عن خلفية أو لون...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            trailingIcon = { if (search.isNotEmpty()) IconButton(onClick = { onSearch("") }) { Icon(Icons.Rounded.Close, null) } },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF8BE9D2),
                unfocusedBorderColor = Color(0xFF30394B),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = surface,
                unfocusedContainerColor = surface
            )
        )
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("التصنيفات", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = { onCategory(null) }) { Text("عرض الكل") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
            categories.take(3).forEach { category ->
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(category.colors))
                        .clickable { onCategory(category.title) }.padding(12.dp)
                ) {
                    Icon(category.icon, null, tint = Color.White)
                    Spacer(Modifier.height(16.dp))
                    Text(category.title, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Text(if (selectedCategory == null) "مختارة لك" else selectedCategory, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(22.dp)).background(surface), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(22.dp)) {
                Icon(Icons.Rounded.Collections, null, tint = Color(0xFF8BE9D2), modifier = Modifier.size(42.dp))
                Spacer(Modifier.height(12.dp))
                Text("مكتبة الخلفيات قيد التجهيز", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("سيتم ربط مصادر الصور المجانية وإظهار النتائج هنا في المرحلة التالية.", color = Color.LightGray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CategoriesScreen(surface: Color, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("التصنيفات", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("اختر الأجواء التي تناسب شاشتك", color = Color.LightGray)
        Spacer(Modifier.height(18.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(categories) { item ->
                Column(
                    Modifier.fillMaxWidth().height(145.dp).clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(item.colors)).clickable { onSelect(item.title) }.padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(item.icon, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    Column {
                        Text(item.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(item.subtitle, color = Color.White.copy(alpha = .8f), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyScreen(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, message: String) {
    Box(Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Color(0xFF8BE9D2), modifier = Modifier.size(54.dp))
            Spacer(Modifier.height(14.dp))
            Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(message, color = Color.LightGray, fontSize = 13.sp)
        }
    }
}

@Composable
private fun SettingsScreen(surface: Color) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("الإعدادات", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        listOf(
            "مصادر الصور" to "Unsplash • Pexels • Pixabay • Wikimedia • NASA",
            "جودة التنزيل" to "اختيار الدقة قبل الحفظ",
            "التخزين المؤقت" to "إدارة الصور والملفات المحلية",
            "التغيير التلقائي" to "جدولة الخلفيات لاحقاً",
            "الخصوصية" to "لا حسابات ولا مزامنة سحابية"
        ).forEach { (title, detail) ->
            Surface(color = surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(detail, color = Color.LightGray, fontSize = 12.sp)
                }
            }
        }
    }
}
