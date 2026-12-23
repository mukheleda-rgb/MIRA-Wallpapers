package com.mira.wallpapers

import android.app.WallpaperManager
import android.content.Context
import android.content.ContentValues
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.LinearGradient
import android.graphics.Path
import android.graphics.Color as AndroidColor
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as lazyColumnItems
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.RadioButton
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.Data
import java.util.concurrent.TimeUnit
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material3.LocalTextStyle
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MiraApp(this) }
    }
}

private data class MiraTheme(
    val name: String,
    val accent: Color,
    val accent2: Color,
    val darkBg: Color,
    val lightBg: Color,
    val darkSurface: Color,
    val lightSurface: Color
)

private val miraThemes = listOf(
    MiraTheme("Midnight Mint", Color(0xFF8BE9D2), Color(0xFF45BFA8), Color(0xFF090D16), Color(0xFFF3FAF8), Color(0xFF171F2D), Color(0xFFFFFFFF)),
    MiraTheme("Ocean Blue", Color(0xFF65C7FF), Color(0xFF368DE0), Color(0xFF081321), Color(0xFFF1F7FD), Color(0xFF14263A), Color(0xFFFFFFFF)),
    MiraTheme("Royal Purple", Color(0xFFC4A5FF), Color(0xFF8C68D8), Color(0xFF120D20), Color(0xFFF7F3FD), Color(0xFF241A35), Color(0xFFFFFFFF)),
    MiraTheme("Sunset", Color(0xFFFFB078), Color(0xFFEF765F), Color(0xFF1B1014), Color(0xFFFFF5F0), Color(0xFF302027), Color(0xFFFFFFFF)),
    MiraTheme("Emerald", Color(0xFF75D6A1), Color(0xFF32A66B), Color(0xFF091810), Color(0xFFF1FAF4), Color(0xFF17291E), Color(0xFFFFFFFF)),
    MiraTheme("Rose", Color(0xFFFFA8C4), Color(0xFFE46F9A), Color(0xFF1D1019), Color(0xFFFFF3F7), Color(0xFF30202B), Color(0xFFFFFFFF)),
    MiraTheme("Graphite", Color(0xFFC4CDD8), Color(0xFF8291A5), Color(0xFF101318), Color(0xFFF2F4F6), Color(0xFF20262E), Color(0xFFFFFFFF)),
    MiraTheme("Amber", Color(0xFFFFD078), Color(0xFFE3A32F), Color(0xFF1B1509), Color(0xFFFFF9ED), Color(0xFF302714), Color(0xFFFFFFFF)),
    MiraTheme("Arctic", Color(0xFF9DEBFA), Color(0xFF54BFD5), Color(0xFF08171C), Color(0xFFF0FAFC), Color(0xFF172B31), Color(0xFFFFFFFF)),
    MiraTheme("Neon", Color(0xFF71F7FF), Color(0xFFB56BFF), Color(0xFF080A14), Color(0xFFF4F3FC), Color(0xFF17182B), Color(0xFFFFFFFF))
)

private val LocalCardAlpha = compositionLocalOf { 0.92f }

@Composable
private fun MiraBrandHeader(accent: Color, accent2: Color, text: Color) {
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "miraBrand")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(4200, easing = androidx.compose.animation.core.LinearEasing)
        ), label = "wavePhase"
    )
    Column(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(76.dp), contentAlignment = Alignment.Center) {
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                repeat(3) { n ->
                    val path = androidx.compose.ui.graphics.Path()
                    for (i in 0..80) {
                        val x = w * i / 80f
                        val y = h * (.50f + .12f * kotlin.math.sin(((i / 80f * 6.28f * 2f) + phase * 6.28f + n * .9f).toDouble()).toFloat())
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, if (n % 2 == 0) accent.copy(alpha = .30f) else accent2.copy(alpha = .24f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2.dp.toPx()))
                }
                repeat(38) { i ->
                    val x = ((i * 47f + phase * w * (if (i % 2 == 0) 1f else -1f)) % w + w) % w
                    val y = h * (.12f + ((i * 29) % 73) / 100f)
                    val fade = (0.10f + .48f * kotlin.math.abs(kotlin.math.sin((phase * 6.28f + i).toDouble()).toFloat())).coerceIn(.08f, .58f)
                    drawCircle(if (i % 2 == 0) accent.copy(alpha = fade) else accent2.copy(alpha = fade),
                        radius = (1.0f + (i % 3)) * density, center = androidx.compose.ui.geometry.Offset(x, y))
                }
            }
            Text("MIRA Wallpapers", fontSize = 35.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp,
                style = MaterialTheme.typography.headlineLarge.copy(
                    brush = Brush.horizontalGradient(listOf(accent, Color(0xFFFF8CEB), accent2, accent)),
                    shadow = Shadow(color = accent.copy(alpha = .72f), blurRadius = 25f)
                ))
        }
        Text("by MOKHALAD", color = accent.copy(alpha = .92f), fontSize = 10.sp, letterSpacing = 2.6.sp)
    }
}

internal data class WallpaperItem(val id: String, val title: String, val imageUrl: String, val source: String, val originalUrl: String = imageUrl, val attribution: String = "", val licenseUrl: String = "", val viewUrl: String = imageUrl, val width: Int = 0, val height: Int = 0)

private data class DownloadRecord(val id: Long, val title: String, val url: String, val quality: String, val source: String, val width: Int = 0, val height: Int = 0)

internal data class SearchOutcome(val items: List<WallpaperItem>, val failures: Map<String, String>, val hasMore: Boolean = false)

private fun org.json.JSONObject.safeString(key: String): String =
    if (isNull(key)) "" else optString(key).takeUnless { it == "null" }.orEmpty()

private fun secureImageUrl(value: String): String {
    val clean = value.trim()
    return when {
        clean.startsWith("//") -> "https:$clean"
        clean.startsWith("http://", ignoreCase = true) -> "https://" + clean.substringAfter("://")
        else -> clean
    }
}

internal object WallpaperRepository {
    suspend fun search(query: String, source: String): List<WallpaperItem> = searchDetailed(query, source, 0).items

    suspend fun searchDetailed(query: String, source: String, page: Int = 0): SearchOutcome =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val term = query.trim().ifBlank { "nature" }
            val englishTerm = when (term.lowercase()) {
                "طبيعة" -> "nature"; "فضاء" -> "space art nebula"; "سيارات" -> "cars"; "بحر" -> "ocean";
                "عمارة" -> "architecture"; "حيوانات" -> "wildlife"; "غروب" -> "sunset";
                "جبال" -> "mountains"; "زهور" -> "flowers"; "مدينة" -> "city";
                "ساي فاي", "سايفاي", "خيال علمي" -> "science fiction concept art";
                "انمي", "أنمي" -> "anime illustration";
                "ابستراكت", "تجريدي", "تجريدية" -> "abstract digital art";
                "الأرض", "ارض", "كوكب الأرض" -> "planet earth satellite";
                "فن رقمي", "تصميم رقمي" -> "digital art wallpaper";
                "سايبربانك" -> "cyberpunk city art";
                "فانتازيا", "خيال" -> "fantasy illustration";
                "معدلة", "صور معدلة" -> "cinematic edited photography";
                else -> term
            }
            val providers: List<Pair<String, suspend () -> List<WallpaperItem>>> = listOf(
                "Wikimedia" to { searchCommons(englishTerm, page) },
                "NASA" to { searchNasa(englishTerm, page) },
                "Openverse" to { searchOpenverse(englishTerm, page) },
                "Art Institute" to { searchArtInstitute(englishTerm, page) },
                "The Met" to { searchMet(englishTerm, page) },
                "Cleveland Museum" to { searchClevelandMuseum(englishTerm, page) },
                "Library of Congress" to { searchLibraryOfCongress(englishTerm, page) }
            )
            val selected = if (source == "الكل") providers else providers.filter { it.first == source }
            val responses = coroutineScope {
                selected.map { (name, searcher) ->
                    async(kotlinx.coroutines.Dispatchers.IO) {
                        try { name to Result.success(searcher()) }
                        catch (cancelled: CancellationException) { throw cancelled }
                        catch (error: Exception) { name to Result.failure<List<WallpaperItem>>(error) }
                    }
                }.awaitAll()
            }
            val items = responses.flatMap { it.second.getOrElse { emptyList() } }
                .distinctBy { it.source + ":" + it.id }
            val failures = responses.mapNotNull { (provider, result) ->
                result.exceptionOrNull()?.let { provider to (it.message ?: "تعذر الاتصال بالمصدر") }
            }.toMap()
            val hasMore = responses.any { (provider, result) ->
                val count = result.getOrElse { emptyList() }.size
                count >= when (provider) {
                    "Wikimedia" -> 50
                    "Openverse", "Art Institute" -> 30
                    "NASA" -> 15
                    "The Met" -> 8
                    "Cleveland Museum", "Library of Congress" -> 30
                    else -> Int.MAX_VALUE
                }
            }
            SearchOutcome(items, failures, hasMore)
        }

    private fun request(url: String): org.json.JSONObject {
        val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
        connection.connectTimeout = 12000
        connection.readTimeout = 18000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", "MIRA-Wallpapers/1.2 (Android; image discovery app)")
        connection.setRequestProperty("Api-User-Agent", "MIRA-Wallpapers/1.1")
        connection.setRequestProperty("Accept", "application/json")
        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw java.io.IOException("Image provider HTTP $code")
            org.json.JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun searchCommons(query: String, page: Int): List<WallpaperItem> {
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        val url = "https://commons.wikimedia.org/w/api.php?action=query&format=json&formatversion=1&generator=search&gsrsearch=$encoded%20filetype%3Abitmap&gsrnamespace=6&gsrlimit=50&gsroffset=${page * 50}&prop=imageinfo&iiprop=url%7Csize%7Cextmetadata&iiextmetadatafilter=Artist%7CCredit%7CLicenseShortName%7CLicenseUrl&iiurlwidth=1000"
        val pages = request(url).optJSONObject("query")?.optJSONObject("pages") ?: return emptyList()
        val result = mutableListOf<WallpaperItem>()
        val keys = pages.keys()
        while (keys.hasNext()) {
            val page = pages.optJSONObject(keys.next()) ?: continue
            val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
            val image = info.optString("thumburl").ifBlank { info.optString("url") }
            val original = info.optString("url").ifBlank { image }
            if (image.startsWith("https://")) {
                val metadata = info.optJSONObject("extmetadata")
                fun meta(key: String): String = metadata?.optJSONObject(key)?.safeString("value").orEmpty()
                fun plainText(key: String): String =
                    android.text.Html.fromHtml(meta(key), android.text.Html.FROM_HTML_MODE_LEGACY)
                        .toString().trim()
                val attribution = listOf(plainText("Artist"), plainText("Credit"), plainText("LicenseShortName"))
                    .filter { it.isNotBlank() }.distinct().joinToString(" • ")
                val descriptionUrl = secureImageUrl(info.safeString("descriptionurl"))
                result += WallpaperItem(
                    page.optString("pageid"), page.optString("title").substringAfter("File:"),
                    image, "Wikimedia Commons", original,
                    attribution = attribution.ifBlank { "Wikimedia Commons" },
                    licenseUrl = secureImageUrl(meta("LicenseUrl")),
                    viewUrl = descriptionUrl.ifBlank { original },
                    width = info.optInt("width", 0), height = info.optInt("height", 0)
                )
            }
        }
        return result
    }

    private fun searchOpenverse(query: String, page: Int): List<WallpaperItem> {
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        val json = request("https://api.openverse.org/v1/images/?q=$encoded&license_type=commercial&mature=false&page_size=30&page=${page + 1}")
        val results = json.optJSONArray("results") ?: return emptyList()
        return (0 until results.length()).mapNotNull { i ->
            val item = results.optJSONObject(i) ?: return@mapNotNull null
            val image = secureImageUrl(item.safeString("thumbnail").ifBlank { item.safeString("url") })
            if (!image.startsWith("https://")) return@mapNotNull null
            val original = secureImageUrl(item.safeString("url").ifBlank { image })
            WallpaperItem(
                item.safeString("id").ifBlank { i.toString() },
                item.safeString("title").ifBlank { "Openverse image" },
                image, "Openverse", original,
                item.safeString("attribution").ifBlank {
                    listOf(item.safeString("creator"), item.safeString("license")).filter { it.isNotBlank() }.joinToString(" • ")
                },
                item.safeString("license_url"), item.safeString("foreign_landing_url").ifBlank { original },
                item.optInt("width", 0), item.optInt("height", 0)
            )
        }
    }

    private fun searchArtInstitute(query: String, page: Int): List<WallpaperItem> {
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        val fields = "id,title,image_id,artist_title,is_public_domain"
        val json = request("https://api.artic.edu/api/v1/artworks/search?q=$encoded&query[term][is_public_domain]=true&limit=30&page=${page + 1}&fields=$fields")
        val results = json.optJSONArray("data") ?: return emptyList()
        return (0 until results.length()).mapNotNull { i ->
            val item = results.optJSONObject(i) ?: return@mapNotNull null
            val imageId = item.optString("image_id")
            if (imageId.isBlank() || !item.optBoolean("is_public_domain", false)) return@mapNotNull null
            val image = "https://www.artic.edu/iiif/2/$imageId/full/843,/0/default.jpg"
            val original = "https://www.artic.edu/iiif/2/$imageId/full/max/0/default.jpg"
            WallpaperItem(item.optString("id"), item.optString("title", "Artwork"), image, "Art Institute", original,
                item.optString("artist_title").ifBlank { "Public domain • Art Institute of Chicago" },
                "https://creativecommons.org/publicdomain/zero/1.0/")
        }
    }

    private fun searchClevelandMuseum(query: String, page: Int): List<WallpaperItem> {
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        val fields = "id,title,share_license_status,images,creators"
        val json = request("https://openaccess-api.clevelandart.org/api/artworks/?q=$encoded&has_image=1&cc0=1&skip=${page * 30}&limit=30&fields=$fields")
        val results = json.optJSONArray("data") ?: return emptyList()
        return (0 until results.length()).mapNotNull { index ->
            val item = results.optJSONObject(index) ?: return@mapNotNull null
            if (!item.optString("share_license_status").equals("CC0", ignoreCase = true)) return@mapNotNull null
            val images = item.optJSONObject("images") ?: return@mapNotNull null
            val web = images.optJSONObject("web") ?: return@mapNotNull null
            val image = secureImageUrl(web.safeString("url"))
            if (!image.startsWith("https://")) return@mapNotNull null
            val print = images.optJSONObject("print")
            val original = secureImageUrl(print?.safeString("url").orEmpty().ifBlank { image })
            val creators = item.optJSONArray("creators")
            val creator = creators?.optJSONObject(0)?.safeString("description").orEmpty()
            WallpaperItem(
                item.optString("id"), item.safeString("title").ifBlank { "Cleveland Museum artwork" },
                image, "Cleveland Museum", original,
                listOf(creator, "Cleveland Museum of Art • CC0").filter { it.isNotBlank() }.joinToString(" • "),
                "https://creativecommons.org/publicdomain/zero/1.0/",
                item.safeString("url").ifBlank { "https://www.clevelandart.org/" },
                web.optString("width").toIntOrNull() ?: 0,
                web.optString("height").toIntOrNull() ?: 0
            )
        }
    }


    private fun searchLibraryOfCongress(query: String, page: Int): List<WallpaperItem> {
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        val json = request("https://www.loc.gov/photos/?q=$encoded&fo=json&c=30&sp=${page + 1}&at=results")
        val results = json.optJSONArray("results") ?: return emptyList()
        return (0 until results.length()).mapNotNull { index ->
            val item = results.optJSONObject(index) ?: return@mapNotNull null
            val imageUrls = item.optJSONArray("image_url") ?: return@mapNotNull null
            if (imageUrls.length() == 0) return@mapNotNull null
            val rightsArray = item.optJSONArray("rights")
            val rightsText = buildList {
                add(item.safeString("rights"))
                add(item.safeString("rights_information"))
                add(item.safeString("rights_advisory"))
                if (rightsArray != null) for (i in 0 until rightsArray.length()) add(rightsArray.optString(i))
            }.joinToString(" ").lowercase()
            val reusable = rightsText.contains("public domain") ||
                rightsText.contains("no known restrictions") ||
                rightsText.contains("no known copyright")
            if (!reusable || item.optBoolean("access_restricted", false)) return@mapNotNull null
            val largest = imageUrls.optString(imageUrls.length() - 1)
            val original = secureImageUrl(largest.substringBefore("#"))
            if (!original.startsWith("https://")) return@mapNotNull null
            val dimensions = Regex("#h=(\\d+)&w=(\\d+)").find(largest)
            val height = dimensions?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
            val width = dimensions?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
            WallpaperItem(
                id = item.safeString("id").substringAfterLast("/").ifBlank { index.toString() },
                title = item.safeString("title").ifBlank { "Library of Congress image" },
                imageUrl = original,
                source = "Library of Congress",
                originalUrl = original,
                attribution = "Library of Congress • Public domain / no known restrictions",
                viewUrl = item.safeString("url").ifBlank { "https://www.loc.gov/" },
                width = width,
                height = height
            )
        }
    }

    private suspend fun searchMet(query: String, page: Int): List<WallpaperItem> {
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        val search = request("https://collectionapi.metmuseum.org/public/collection/v1.1/search?q=$encoded&hasImages=true&isPublicDomain=true&limit=8&offset=${page * 8}")
        val ids = search.optJSONArray("objectIDs") ?: return emptyList()
        return coroutineScope {
            (0 until minOf(ids.length(), 8)).map { index ->
                async(kotlinx.coroutines.Dispatchers.IO) {
                    val id = ids.optInt(index)
                    try {
                        val item = request("https://collectionapi.metmuseum.org/public/collection/v1/objects/$id")
                        if (!item.optBoolean("isPublicDomain", false)) return@async null
                        val image = item.safeString("primaryImage")
                        if (!image.startsWith("https://")) return@async null
                        WallpaperItem(
                            id.toString(), item.safeString("title").ifBlank { "Met collection" },
                            item.safeString("primaryImageSmall").ifBlank { image }, "The Met", image,
                            item.safeString("artistDisplay").ifBlank { "Public domain • The Metropolitan Museum of Art" },
                            "https://creativecommons.org/publicdomain/zero/1.0/"
                        )
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        null
                    }
                }
            }.awaitAll().filterNotNull()
        }
    }

    private suspend fun searchNasa(query: String, page: Int): List<WallpaperItem> {
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        val json = request("https://images-api.nasa.gov/search?q=$encoded&media_type=image&page=${page + 1}")
        val items = json.optJSONObject("collection")?.optJSONArray("items") ?: return emptyList()
        return coroutineScope {
            (0 until minOf(items.length(), 15)).mapNotNull { index ->
                val item = items.optJSONObject(index) ?: return@mapNotNull null
                val data = item.optJSONArray("data")?.optJSONObject(0) ?: return@mapNotNull null
                val links = item.optJSONArray("links")
                val preview = links?.let { array ->
                    (0 until array.length()).asSequence()
                        .mapNotNull { array.optJSONObject(it)?.safeString("href") }
                        .firstOrNull { it.startsWith("https://") && !it.endsWith(".json") }
                }.orEmpty()
                if (!preview.startsWith("https://")) return@mapNotNull null
                async(kotlinx.coroutines.Dispatchers.IO) {
                    val nasaId = data.safeString("nasa_id").ifBlank { index.toString() }
                    val original = try {
                        val assets = request("https://images-api.nasa.gov/asset/$nasaId")
                            .optJSONObject("collection")?.optJSONArray("items")
                        val candidates = assets?.let { array ->
                            (0 until array.length()).mapNotNull { array.optJSONObject(it) }
                                .filter { obj ->
                                    val href = obj.safeString("href")
                                    href.startsWith("https://") &&
                                        href.substringBefore("?").lowercase().let {
                                            it.endsWith(".jpg") || it.endsWith(".jpeg") || it.endsWith(".png")
                                        }
                                }
                        }.orEmpty()
                        val largest = candidates.filter { it.optLong("size", 0L) > 0L }.maxByOrNull { it.optLong("size", 0L) }
                            ?: candidates.lastOrNull()
                        largest?.safeString("href")?.takeIf { it.isNotBlank() } ?: preview
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        preview
                    }
                    WallpaperItem(nasaId, data.safeString("title").ifBlank { "NASA image" }, preview, "NASA", original)
                }
            }.awaitAll()
        }
    }
}

private suspend fun generateOfflineWallpaper(
    context: Context, style: String, ratio: String, variation: Int
): Uri = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    val width = when (ratio) { "مربع 1:1" -> 1080; "أفقي 16:9" -> 1920; else -> 1080 }
    val height = when (ratio) { "مربع 1:1" -> 1080; "أفقي 16:9" -> 1080; else -> 1920 }
    val random = java.util.Random(variation.toLong())
    val palettes = when (style) {
        "المحيط" -> listOf(intArrayOf(0xFF061A2B.toInt(), 0xFF087E8B.toInt(), 0xFF8EDCE6.toInt()))
        "غروب" -> listOf(intArrayOf(0xFF241044.toInt(), 0xFFB13E65.toInt(), 0xFFFFB36B.toInt()))
        "زمردي" -> listOf(intArrayOf(0xFF071F1A.toInt(), 0xFF146B55.toInt(), 0xFF9BCB8D.toInt()))
        "ذهبي فاخر" -> listOf(intArrayOf(0xFF090909.toInt(), 0xFF47351D.toInt(), 0xFFD5B46A.toInt()))
        "نيون" -> listOf(intArrayOf(0xFF09051E.toInt(), 0xFF3C1768.toInt(), 0xFF00C9C8.toInt()))
        "وردي" -> listOf(intArrayOf(0xFF32152D.toInt(), 0xFFB85F83.toInt(), 0xFFFFD2C7.toInt()))
        "جبال" -> listOf(intArrayOf(0xFF101D35.toInt(), 0xFF426B87.toInt(), 0xFFD2C9B7.toInt()))
        else -> listOf(intArrayOf(0xFF101827.toInt(), 0xFF354D70.toInt(), 0xFFB5A6D8.toInt()))
    }.first()
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
    paint.shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), palettes, null, Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    paint.shader = null

    // Soft atmospheric glow
    repeat(5) {
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palettes[2]
            alpha = 18
            maskFilter = android.graphics.BlurMaskFilter((width * (0.05f + random.nextFloat() * 0.08f)), android.graphics.BlurMaskFilter.Blur.NORMAL)
        }
        val x = random.nextFloat() * width
        val y = random.nextFloat() * height
        canvas.drawCircle(x, y, width * (0.12f + random.nextFloat() * 0.18f), glow)
        glow.maskFilter = null
    }

    when (style) {
        "جبال", "المحيط", "غروب" -> {
            // Sun / moon
            val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palettes[2]; alpha = 210 }
            val sunX = width * (0.25f + random.nextFloat() * 0.5f)
            val sunY = height * (0.28f + random.nextFloat() * 0.18f)
            canvas.drawCircle(sunX, sunY, width * 0.12f, sunPaint)
            // Layered mountain / wave silhouettes
            repeat(4) { layer ->
                val path = Path()
                val baseY = height * (0.62f + layer * 0.09f)
                path.moveTo(0f, height.toFloat())
                path.lineTo(0f, baseY)
                var x = 0f
                while (x <= width) {
                    val peak = baseY - random.nextFloat() * height * (0.08f + layer * 0.025f)
                    path.lineTo(x, peak)
                    x += width / 5f
                }
                path.lineTo(width.toFloat(), height.toFloat())
                path.close()
                paint.color = palettes[(layer + 1).coerceAtMost(2)]
                paint.alpha = 95 + layer * 45
                canvas.drawPath(path, paint)
            }
        }
        else -> {
            // Abstract layered geometry and flowing ribbons
            repeat(9) { i ->
                val path = Path()
                val y = height * (0.12f + i * 0.095f)
                path.moveTo(-width * 0.1f, y)
                path.cubicTo(width * 0.25f, y - height * 0.12f, width * 0.65f, y + height * 0.14f, width * 1.1f, y - height * 0.02f)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = width * (0.004f + random.nextFloat() * 0.012f)
                paint.color = palettes[(i % 3)]
                paint.alpha = 35 + random.nextInt(65)
                canvas.drawPath(path, paint)
            }
            repeat(7) {
                val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palettes[random.nextInt(3)]
                    alpha = 45 + random.nextInt(75)
                    this.setStyle(Paint.Style.STROKE)
                    strokeWidth = width * 0.008f
                }
                val radius = width * (0.07f + random.nextFloat() * 0.18f)
                val x = random.nextFloat() * width
                val y = random.nextFloat() * height
                canvas.drawCircle(x, y, radius, shapePaint)
            }
            paint.style = Paint.Style.FILL
        }
    }

    // Fine stars / dust
    repeat(if (style == "نيون" || style == "خيال علمي") 260 else 130) {
        paint.color = AndroidColor.WHITE
        paint.alpha = 45 + random.nextInt(170)
        val radius = 1f + random.nextFloat() * (width * 0.0022f)
        canvas.drawCircle(random.nextFloat() * width, random.nextFloat() * height, radius, paint)
    }
    paint.alpha = 255
    paint.shader = null
    val filename = "MIRA_OFFLINE_" + System.currentTimeMillis() + ".jpg"
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= 29) {
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MIRA Wallpapers/Created")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
    }
    val uri = if (Build.VERSION.SDK_INT >= 29) {
        context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw java.io.IOException("تعذر إنشاء ملف الصورة")
    } else {
        val folder = java.io.File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "MIRA Wallpapers/Created").apply { mkdirs() }
        Uri.fromFile(java.io.File(folder, filename))
    }
    try {
        val output = if (Build.VERSION.SDK_INT >= 29) context.contentResolver.openOutputStream(uri)
            else java.io.FileOutputStream(java.io.File(uri.path!!))
        output?.use { stream ->
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)) throw java.io.IOException("تعذر ضغط الصورة")
        } ?: throw java.io.IOException("تعذر فتح ملف الصورة")
        if (Build.VERSION.SDK_INT >= 29) {
            val ready = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
            context.contentResolver.update(uri, ready, null, null)
        }
        uri
    } catch (e: Exception) {
        if (Build.VERSION.SDK_INT >= 29) context.contentResolver.delete(uri, null, null)
        throw e
    } finally {
        bitmap.recycle()
    }
}

@Composable
private fun AiWallpaperGeneratorScreen(
    surface: Color, text: Color, secondary: Color, accent: Color, modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var style by remember { mutableStateOf("تجريدي") }
    var ratio by remember { mutableStateOf("عمودي 9:16") }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Uri?>(null) }
    var error by remember { mutableStateOf("") }
    var variation by remember { mutableIntStateOf((System.currentTimeMillis() % 100000).toInt()) }
    val styles = listOf("تجريدي", "جبال", "المحيط", "غروب", "زمردي", "ذهبي فاخر", "نيون", "وردي")
    Column(modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("مولّد الخلفيات المحلي", color = text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("أنشئ خلفيات فنية مباشرة على هاتفك دون إنترنت أو API أو خدمات ذكاء اصطناعي.", color = secondary, fontSize = 12.sp)
        Surface(color = accent.copy(alpha = .12f), shape = RoundedCornerShape(14.dp)) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.OfflineBolt, null, tint = accent)
                Spacer(Modifier.width(8.dp))
                Text("يعمل بالكامل دون اتصال • لا يحتاج مفتاحاً أو حساباً", color = text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
        Text("اختر التصميم", color = text, fontWeight = FontWeight.SemiBold)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            styles.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { item ->
                        FilterChip(selected = style == item, onClick = { style = item }, label = { Text(item) }, modifier = Modifier.weight(1f))
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Text("أبعاد الخلفية", color = text, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("عمودي 9:16", "مربع 1:1", "أفقي 16:9").forEach { r ->
                FilterChip(selected = ratio == r, onClick = { ratio = r }, label = { Text(r, fontSize = 10.sp) })
            }
        }
        OutlinedButton(onClick = { variation = (System.nanoTime() % Int.MAX_VALUE).toInt(); result = null }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.Shuffle, null); Spacer(Modifier.width(8.dp)); Text("تغيير التكوين العشوائي")
        }
        Button(onClick = {
            busy = true
            error = ""
            scope.launch {
                try {
                    result = generateOfflineWallpaper(context, style, ratio, variation)
                    Toast.makeText(context, "تم إنشاء الخلفية وحفظها في صور الهاتف", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) { error = e.message ?: "تعذر إنشاء الخلفية" }
                finally { busy = false }
            }
        }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            if (busy) { CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp); Spacer(Modifier.width(8.dp)); Text("جارٍ إنشاء الخلفية...") }
            else { Icon(Icons.Rounded.AutoAwesome, null); Spacer(Modifier.width(8.dp)); Text("إنشاء خلفية دون إنترنت") }
        }
        if (busy) Text("يتم رسم الخلفية وحفظها محلياً على الجهاز.", color = secondary, fontSize = 11.sp)
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        result?.let { uri ->
            Text("معاينة الخلفية", color = text, fontWeight = FontWeight.Bold)
            AsyncImage(uri, "الخلفية المنشأة محلياً", Modifier.fillMaxWidth().heightIn(max = 560.dp).clip(RoundedCornerShape(18.dp)), contentScale = ContentScale.Fit)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    try { context.contentResolver.openInputStream(uri)?.use { WallpaperManager.getInstance(context).setStream(it) }; Toast.makeText(context, "تم تعيين الخلفية", Toast.LENGTH_SHORT).show() }
                    catch (_: Exception) { Toast.makeText(context, "تعذر تعيين الخلفية", Toast.LENGTH_SHORT).show() }
                }, modifier = Modifier.weight(1f)) { Icon(Icons.Rounded.Wallpaper, null); Text("تعيين") }
                OutlinedButton(onClick = {
                    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "image/*"; putExtra(android.content.Intent.EXTRA_STREAM, uri)
                        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(android.content.Intent.createChooser(intent, "مشاركة الخلفية"))
                }, modifier = Modifier.weight(1f)) { Icon(Icons.Rounded.Share, null); Text("مشاركة") }
            }
        }
        Surface(color = surface.copy(alpha = .75f), shape = RoundedCornerShape(14.dp)) {
            Text("ملاحظة: هذا مولّد رسومي محلي يعتمد على التدرجات والأشكال والمناظر التجريدية، وليس مولّداً يفهم الأوصاف النصية مثل نماذج الذكاء الاصطناعي.", color = secondary, fontSize = 11.sp, modifier = Modifier.padding(12.dp))
        }
    }
}


@Composable
private fun MiraApp(activity: MainActivity) {
    val prefs = remember { activity.getSharedPreferences("mira_wallpapers", Context.MODE_PRIVATE) }
    var themeIndex by remember { mutableIntStateOf(prefs.getInt("theme_index", 0).coerceIn(0, miraThemes.lastIndex)) }
    var appearance by remember { mutableStateOf(prefs.getString("appearance", "system") ?: "system") }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabHistory = remember { mutableStateListOf<Int>() }
    var showExitDialog by remember { mutableStateOf(false) }
    var search by rememberSaveable { mutableStateOf("") }
    var source by rememberSaveable { mutableStateOf("الكل") }
    var dim by remember { mutableFloatStateOf(prefs.getFloat("background_dim", .68f)) }
    var blur by remember { mutableFloatStateOf(prefs.getFloat("background_blur", 0f)) }
    var cardAlpha by remember { mutableFloatStateOf(prefs.getFloat("card_alpha", .88f)) }
    var fontChoice by remember { mutableStateOf(prefs.getString("font_choice", "sans") ?: "sans") }
    var backgroundTab by remember { mutableIntStateOf(0) }
    val downloadRecords = remember { mutableStateListOf<DownloadRecord>().apply {
        try {
            val array = org.json.JSONArray(prefs.getString("downloads_json", "[]"))
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                add(DownloadRecord(item.optLong("id"), item.optString("title"), item.optString("url"), item.optString("quality"), item.optString("source"), item.optInt("width"), item.optInt("height")))
            }
        } catch (_: Exception) { }
    } }
    fun persistDownloads() {
        val array = org.json.JSONArray()
        downloadRecords.forEach { item -> array.put(org.json.JSONObject().put("id", item.id).put("title", item.title).put("url", item.url).put("quality", item.quality).put("source", item.source).put("width", item.width).put("height", item.height)) }
        prefs.edit().putString("downloads_json", array.toString()).apply()
    }
    val favoriteItems = remember { mutableStateListOf<WallpaperItem>().apply {
        try {
            val array = org.json.JSONArray(prefs.getString("favorites_json", "[]"))
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                add(WallpaperItem(
                    id = item.safeString("id"), title = item.safeString("title"),
                    imageUrl = item.safeString("url"), source = item.safeString("source"),
                    originalUrl = item.safeString("original").ifBlank { item.safeString("url") },
                    attribution = item.safeString("attribution"), licenseUrl = item.safeString("license"),
                    viewUrl = item.safeString("view").ifBlank { item.safeString("url") }
                ))
            }
        } catch (_: Exception) { }
    } }
    val tabBackgrounds = remember { mutableStateMapOf<Int, String>().apply {
        for (i in 0..3) prefs.getString("tab_bg_$i", null)?.let { put(i, it) }
    } }
    var pendingBackgroundTab by remember { mutableIntStateOf(0) }
    val backgroundPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            try { activity.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
            tabBackgrounds[pendingBackgroundTab] = uri.toString()
            prefs.edit().putString("tab_bg_${pendingBackgroundTab}", uri.toString()).apply()
        }
    }
    val theme = miraThemes[themeIndex]
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val dark = when (appearance) { "dark" -> true; "light" -> false; else -> systemDark }
    val bg = if (dark) theme.darkBg else theme.lightBg
    val surface = if (dark) theme.darkSurface else theme.lightSurface
    val text = if (dark) Color(0xFFF7F8FC) else Color(0xFF17202C)
    val secondaryText = if (dark) Color(0xFFADB7C7) else Color(0xFF687587)
    val accent by animateColorAsState(theme.accent, label = "accent")
    val colors = if (dark) darkColorScheme(primary = accent, secondary = theme.accent2, background = bg, surface = surface, onBackground = text, onSurface = text)
        else lightColorScheme(primary = theme.accent2, secondary = theme.accent, background = bg, surface = surface, onBackground = text, onSurface = text)

    LaunchedEffect(themeIndex, appearance, dim, blur, cardAlpha, fontChoice) {
        prefs.edit().putInt("theme_index", themeIndex).putString("appearance", appearance)
            .putFloat("background_dim", dim).putFloat("background_blur", blur)
            .putFloat("card_alpha", cardAlpha).putString("font_choice", fontChoice).apply()
    }
    LaunchedEffect(favoriteItems.toList()) {
        val array = org.json.JSONArray()
        favoriteItems.forEach { item ->
            array.put(org.json.JSONObject()
                .put("id", item.id).put("title", item.title).put("url", item.imageUrl)
                .put("source", item.source).put("original", item.originalUrl)
                .put("attribution", item.attribution).put("license", item.licenseUrl).put("view", item.viewUrl))
        }
        prefs.edit().putString("favorites_json", array.toString()).apply()
    }
    val toggleFavorite: (WallpaperItem) -> Unit = { item ->
        val index = favoriteItems.indexOfFirst { it.id == item.id && it.source == item.source }
        if (index >= 0) favoriteItems.removeAt(index) else favoriteItems.add(item)
    }
    val downloadImage: (WallpaperItem, String) -> Unit = { item, quality ->
        try {
            val url = if (quality == "720p") item.imageUrl else item.originalUrl
            val safeName = item.title.replace(Regex("[^\\p{L}\\p{N}_-]"), "_").trim('_').take(60).ifBlank { "MIRA_Wallpaper" }
            val referer = when (item.source) {
                "Wikimedia Commons" -> "https://commons.wikimedia.org/"
                "NASA" -> "https://images.nasa.gov/"
                "Openverse" -> "https://openverse.org/"
                "Art Institute" -> "https://www.artic.edu/"
                "The Met" -> "https://www.metmuseum.org/"
                "Cleveland Museum" -> "https://www.clevelandart.org/"
                "Library of Congress" -> "https://www.loc.gov/"
                else -> item.viewUrl
            }
            val extension = android.net.Uri.parse(url).lastPathSegment?.substringAfterLast('.', "")?.lowercase()
                ?.takeIf { it in setOf("jpg", "jpeg", "png", "webp") } ?: "jpg"
            val request = android.app.DownloadManager.Request(android.net.Uri.parse(url))
                .setTitle("${item.title} • $quality").setDescription("MIRA Wallpapers")
                .addRequestHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/125.0 Mobile Safari/537.36")
                .addRequestHeader("Referer", referer)
                .addRequestHeader("Accept", "image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8")
                .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_PICTURES, "MIRA Wallpapers/$safeName-$quality.$extension")
            val manager = activity.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
            val downloadId = manager.enqueue(request)
            downloadRecords.removeAll { it.id == downloadId }
            downloadRecords.add(0, DownloadRecord(downloadId, item.title, url, quality, item.source, item.width, item.height))
            persistDownloads()
        } catch (error: Exception) {
            Toast.makeText(activity, "تعذر بدء التنزيل: ${error.message ?: "تحقق من الاتصال"}", Toast.LENGTH_LONG).show()
        }
    }

    BackHandler {
        if (showExitDialog) {
            showExitDialog = false
        } else if (tabHistory.isNotEmpty()) {
            selectedTab = tabHistory.removeAt(tabHistory.lastIndex)
        } else {
            showExitDialog = true
        }
    }

    MaterialTheme(colorScheme = colors) {
        Scaffold(
            containerColor = bg,
            bottomBar = {
                NavigationBar(containerColor = surface, contentColor = text) {
                    val tabs = listOf("اكتشف", "التصنيفات", "التنزيلات", "المفضلة", "المولّد", "الإعدادات")
                    val icons = listOf(Icons.Rounded.Explore, Icons.Rounded.GridView, Icons.Rounded.Download, Icons.Rounded.FavoriteBorder, Icons.Rounded.AutoAwesome, Icons.Rounded.Settings)
                    tabs.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = {
                                if (selectedTab != index) {
                                    tabHistory.add(selectedTab)
                                    if (tabHistory.size > 30) tabHistory.removeAt(0)
                                    selectedTab = index
                                }
                            },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = accent, indicatorColor = accent.copy(alpha = .15f), selectedTextColor = accent, unselectedTextColor = secondaryText)
                        )
                    }
                }
            }
        ) { padding ->
            val fontFamily = when (fontChoice) { "serif" -> FontFamily.Serif; "mono" -> FontFamily.Monospace; else -> FontFamily.SansSerif }
            CompositionLocalProvider(LocalCardAlpha provides cardAlpha, LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = fontFamily)) {
                Box(Modifier.fillMaxSize().padding(padding)) {
                    tabBackgrounds[selectedTab]?.let { uri ->
                        AsyncImage(model = uri, contentDescription = null, modifier = Modifier.fillMaxSize().blur(blur.dp), contentScale = ContentScale.Crop)
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim.coerceIn(0f, 1f))))
                    }
                    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
                        if (selectedTab != 0) MiraBrandHeader(accent, theme.accent2, text)
                        when (selectedTab) {
                            0 -> DiscoverScreen(search, { search = it }, source, { source = it }, theme, surface, text, secondaryText, accent,
                                favoriteItems.map { fav -> "${fav.source}:${fav.id}" }.toSet(), toggleFavorite, downloadImage, Modifier.weight(1f).fillMaxWidth())
                            1 -> CategoriesScreen(theme, surface, text, secondaryText, accent, Modifier.weight(1f).fillMaxWidth()) { term ->
                                if (term == "__ALL__") { search = ""; source = "الكل" } else search = term
                                if (selectedTab != 0) { tabHistory.add(selectedTab); selectedTab = 0 }
                            }
                            2 -> DownloadsScreen(downloadRecords.toList(),
                                onRemove = { record ->
                                    try { (activity.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager).remove(record.id) } catch (_: Exception) { }
                                    downloadRecords.removeAll { it.id == record.id }; persistDownloads()
                                },
                                onRetry = { record ->
                                    val retryItem = WallpaperItem(record.id.toString(), record.title, record.url, record.source, record.url, width = record.width, height = record.height)
                                    downloadImage(retryItem, record.quality)
                                },
                                onApply = { record, target ->
                                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                                        val uri = (activity.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager).getUriForDownloadedFile(record.id)
                                        val applied = try {
                                            if (uri == null) false else kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                activity.contentResolver.openInputStream(uri)?.use { stream ->
                                                    WallpaperManager.getInstance(activity).setStream(stream, null, true, target)
                                                } ?: return@withContext false
                                                true
                                            }
                                        } catch (_: Exception) { false }
                                        Toast.makeText(activity, if (applied) "تم تعيين الخلفية" else "تعذر تعيين الخلفية", Toast.LENGTH_LONG).show()
                                    }
                                },
                                surface, text, secondaryText, accent, Modifier.weight(1f).fillMaxWidth())
                            3 -> FavoritesScreen(favoriteItems, toggleFavorite, { item -> downloadImage(item, "original") }, surface, text, secondaryText, accent, Modifier.weight(1f).fillMaxWidth())
                            4 -> AiWallpaperGeneratorScreen(surface, text, secondaryText, accent, Modifier.weight(1f).fillMaxWidth())
                            else -> SettingsScreen(themeIndex, { themeIndex = it }, appearance, { appearance = it },
                                dim, { dim = it }, blur, { blur = it }, cardAlpha, { cardAlpha = it },
                                fontChoice, { fontChoice = it }, backgroundTab, { backgroundTab = it },
                                { tab -> pendingBackgroundTab = tab; backgroundPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                { tab -> tabBackgrounds.remove(tab); prefs.edit().remove("tab_bg_$tab").apply() },
                                surface, text, secondaryText, accent, Modifier.weight(1f).fillMaxWidth())
                        }
                    }
                }
            }
        }

        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                title = { Text("الخروج من MIRA Wallpapers", fontWeight = FontWeight.Bold) },
                text = { Text("هل تريد إغلاق التطبيق؟") },
                confirmButton = { TextButton(onClick = { showExitDialog = false; activity.finish() }) { Text("خروج", color = accent) } },
                dismissButton = { TextButton(onClick = { showExitDialog = false }) { Text("إلغاء") } },
                containerColor = surface,
                titleContentColor = text,
                textContentColor = secondaryText
            )
        }
    }
}

@Composable
private fun DownloadsScreen(
    records: List<DownloadRecord>,
    onRemove: (DownloadRecord) -> Unit,
    onRetry: (DownloadRecord) -> Unit,
    onApply: (DownloadRecord, Int) -> Unit,
    surface: Color, text: Color, secondary: Color, accent: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var snapshots by remember { mutableStateOf<Map<Long, DownloadSnapshot>>(emptyMap()) }
    var preview by remember { mutableStateOf<String?>(null) }
    var targetRecord by remember { mutableStateOf<DownloadRecord?>(null) }
    var targetFlag by remember { mutableIntStateOf(WallpaperManager.FLAG_SYSTEM) }
    LaunchedEffect(records.map { it.id }) {
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
        while (true) {
            val updated = mutableMapOf<Long, DownloadSnapshot>()
            records.forEach { record ->
                try {
                    manager.query(android.app.DownloadManager.Query().setFilterById(record.id))?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val status = cursor.getInt(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_STATUS))
                            val downloaded = cursor.getLong(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                            val total = cursor.getLong(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                            val local = cursor.getString(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_LOCAL_URI))
                            val reason = cursor.getInt(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_REASON))
                            updated[record.id] = DownloadSnapshot(status, downloaded, total, local, reason)
                        }
                    }
                } catch (_: Exception) { }
            }
            snapshots = updated
            delay(900)
        }
    }
    Column(modifier.fillMaxSize()) {
        Text("التنزيلات", color = text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("تابع الصور التي تقوم بتنزيلها واعرض ما اكتمل منها", color = secondary, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        if (records.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Download, null, tint = accent, modifier = Modifier.size(54.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("لا توجد تنزيلات بعد", color = text, fontWeight = FontWeight.SemiBold)
                    Text("ستظهر الصور هنا بمجرد بدء تنزيلها", color = secondary, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                lazyColumnItems(records, key = { it.id }) { record ->
                    val snap = snapshots[record.id]
                    val status = snap?.status ?: -1
                    val total = snap?.total ?: -1L
                    val downloaded = snap?.downloaded ?: 0L
                    val progress = if (total > 0) (downloaded.toFloat() / total).coerceIn(0f, 1f) else 0f
                    val complete = status == android.app.DownloadManager.STATUS_SUCCESSFUL
                    val failed = status == android.app.DownloadManager.STATUS_FAILED
                    val localUri = snap?.localUri
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(surface).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (complete && !localUri.isNullOrBlank()) {
                            AsyncImage(model = android.net.Uri.parse(localUri), contentDescription = record.title, modifier = Modifier.size(92.dp).clip(RoundedCornerShape(12.dp)).clickable { preview = localUri }, contentScale = ContentScale.Crop)
                        } else {
                            Box(Modifier.size(92.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                                Icon(if (failed) Icons.Rounded.ErrorOutline else Icons.Rounded.Downloading, null, tint = accent, modifier = Modifier.size(32.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(record.title, color = text, fontWeight = FontWeight.SemiBold, maxLines = 2, fontSize = 13.sp)
                            Text(record.source + " • " + record.quality, color = secondary, fontSize = 10.sp)
                            if (record.width > 0 && record.height > 0) Text("الأبعاد: ${record.width} × ${record.height} px", color = secondary, fontSize = 10.sp)
                            if (complete && total > 0) Text("حجم الملف: ${formatDownloadBytes(total)}", color = secondary, fontSize = 10.sp)
                            Spacer(Modifier.height(7.dp))
                            when {
                                complete -> Text("اكتمل التنزيل", color = Color(0xFF36B978), fontSize = 11.sp)
                                failed -> Text("فشل التنزيل (رمز " + (snap?.reason ?: 0) + ")", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                                status == android.app.DownloadManager.STATUS_PAUSED -> Text("متوقف مؤقتاً", color = secondary, fontSize = 11.sp)
                                status == android.app.DownloadManager.STATUS_RUNNING || status == android.app.DownloadManager.STATUS_PENDING -> Text("جارٍ التنزيل • " + (progress * 100).toInt() + "%", color = secondary, fontSize = 11.sp)
                                else -> Text("بانتظار بدء التنزيل", color = secondary, fontSize = 11.sp)
                            }
                            if (!complete && !failed) {
                                Spacer(Modifier.height(5.dp))
                                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = accent)
                                Text(if (total > 0) formatDownloadBytes(downloaded) + " / " + formatDownloadBytes(total) else formatDownloadBytes(downloaded), color = secondary, fontSize = 9.sp)
                            } else if (failed) {
                                TextButton(onClick = { onRetry(record) }, contentPadding = PaddingValues(0.dp)) { Text("إعادة المحاولة", color = accent, fontSize = 11.sp) }
                            } else if (complete && !localUri.isNullOrBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { preview = localUri }, contentPadding = PaddingValues(0.dp)) { Text("عرض", color = accent, fontSize = 11.sp) }
                                    TextButton(onClick = { targetRecord = record }, contentPadding = PaddingValues(0.dp)) { Text("تعيين خلفية", color = accent, fontSize = 11.sp) }
                                }
                            }
                        }
                        IconButton(onClick = { onRemove(record) }) { Icon(Icons.Rounded.DeleteOutline, "حذف", tint = secondary) }
                    }
                }
            }
        }
    }
    targetRecord?.let { record ->
        AlertDialog(onDismissRequest = { targetRecord = null }, title = { Text("تعيين الخلفية") },
            text = { Column {
                Text(record.title, fontWeight = FontWeight.SemiBold)
                listOf(WallpaperManager.FLAG_SYSTEM to "الشاشة الرئيسية", WallpaperManager.FLAG_LOCK to "شاشة القفل", (WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK) to "الشاشتان معاً").forEach { (flag, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = targetFlag == flag, onClick = { targetFlag = flag })
                        Text(label, modifier = Modifier.clickable { targetFlag = flag })
                    }
                }
            } },
            confirmButton = { TextButton(onClick = { onApply(record, targetFlag); targetRecord = null }) { Text("تطبيق") } },
            dismissButton = { TextButton(onClick = { targetRecord = null }) { Text("إلغاء") } })
    }
    preview?.let { uri ->
        Dialog(onDismissRequest = { preview = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars), color = Color(0xFF05070D)) {
                Column(Modifier.fillMaxSize().padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("معاينة الصورة المحمّلة", color = Color.White, modifier = Modifier.weight(1f))
                        IconButton(onClick = { preview = null }) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
                    }
                    AsyncImage(model = android.net.Uri.parse(uri), contentDescription = null, modifier = Modifier.weight(1f).fillMaxWidth(), contentScale = ContentScale.Fit)
                }
            }
        }
    }
}

private data class DownloadSnapshot(val status: Int, val downloaded: Long, val total: Long, val localUri: String?, val reason: Int)

private fun formatDownloadBytes(bytes: Long): String {
    if (bytes < 1024) return bytes.toString() + " B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(java.util.Locale.US, "%.1f KB", kb)
    return String.format(java.util.Locale.US, "%.1f MB", kb / 1024.0)
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun DiscoverScreen(
    search: String, onSearch: (String) -> Unit, source: String, onSource: (String) -> Unit,
    theme: MiraTheme, surface: Color, text: Color, secondary: Color, accent: Color,
    favoriteKeys: Set<String>, onFavorite: (WallpaperItem) -> Unit, onDownload: (WallpaperItem, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val discoverViewModel: DiscoverViewModel = viewModel()
    val discoverState by discoverViewModel.state.collectAsStateWithLifecycle()
    var orientationFilter by rememberSaveable { mutableStateOf("الكل") }
    var resolutionFilter by rememberSaveable { mutableStateOf("الكل") }
    val images = remember(discoverState.items, orientationFilter, resolutionFilter) {
        discoverState.items.filter { item ->
            val knownSize = item.width > 0 && item.height > 0
            val orientationMatches = when (orientationFilter) {
                "عمودي" -> !knownSize || item.height > item.width
                "أفقي" -> !knownSize || item.width > item.height
                "مربع" -> !knownSize || kotlin.math.abs(item.width - item.height).toFloat() / maxOf(item.width, item.height) < .08f
                else -> true
            }
            val longestSide = maxOf(item.width, item.height)
            val minimumSide = when (resolutionFilter) {
                "HD+" -> 1280
                "Full HD+" -> 1920
                "4K+" -> 3840
                else -> 0
            }
            orientationMatches && (!knownSize || longestSide >= minimumSide)
        }
    }
    val loading = discoverState.loading
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var menuItem by remember { mutableStateOf<WallpaperItem?>(null) }
    var infoItem by remember { mutableStateOf<WallpaperItem?>(null) }
    LaunchedEffect(search, source) { discoverViewModel.load(search, source) }
    LazyColumn(
        state = discoverViewModel.listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            Column(Modifier.fillMaxWidth()) {
                MiraBrandHeader(accent, theme.accent2, text)
                Text("اكتشف خلفيتك القادمة", color = text, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("صور من مكتبات مجانية متعددة في مكان واحد", color = secondary, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = search, onValueChange = onSearch, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("ابحث عن طبيعة، فضاء، سيارات...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) }, singleLine = true, shape = RoundedCornerShape(18.dp))
                Spacer(Modifier.height(10.dp))
                Text("أنواع الخلفيات", color = secondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    (listOf("الكل" to "wallpaper") + listOf(
                        "Sci-Fi" to "science fiction concept art",
                        "أنمي" to "anime illustration wallpaper",
                        "Abstract" to "abstract digital art",
                        "الفضاء" to "space art nebula",
                        "الأرض" to "planet earth satellite",
                        "فن رقمي" to "digital art wallpaper",
                        "Cyberpunk" to "cyberpunk city art",
                        "فانتازيا" to "fantasy illustration",
                        "طبيعة سينمائية" to "cinematic edited nature photography"
                    )).forEach { (label, query) ->
                        FilterChip(selected = if (label == "الكل") search.isBlank() || search == "wallpaper" else search.equals(query, ignoreCase = true),
                            onClick = { onSearch(query) }, label = { Text(label, fontSize = 10.sp) })
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                    .background(MaterialTheme.colorScheme.background.copy(alpha = .97f))
                    .padding(vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("الكل", "Wikimedia", "NASA", "Openverse", "Art Institute", "The Met", "Cleveland Museum", "Library of Congress").forEach { platform ->
                    FilterChip(selected = source == platform, onClick = { onSource(platform) },
                        label = { Text(if (platform == "الكل") "جميع المنصات" else platform) })
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 6.dp)) {
                Text("اتجاه الصورة", color = secondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("الكل", "عمودي", "أفقي", "مربع").forEach { option ->
                        FilterChip(selected = orientationFilter == option, onClick = { orientationFilter = option },
                            label = { Text(option, fontSize = 10.sp) })
                    }
                }
                Text("الدقة", color = secondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("الكل", "HD+", "Full HD+", "4K+").forEach { option ->
                        FilterChip(selected = resolutionFilter == option, onClick = { resolutionFilter = option },
                            label = { Text(option, fontSize = 10.sp) })
                    }
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("الصور المتاحة", color = text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(Modifier.weight(1f))
                    Text(if (loading) "جارٍ البحث..." else "${images.size} من ${discoverState.items.size} صورة", color = secondary, fontSize = 11.sp)
                }
                if (discoverState.failures.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("تعذر تحميل: " + discoverState.failures.keys.joinToString("، "), color = MaterialTheme.colorScheme.error, fontSize = 10.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { discoverViewModel.load(search, source, force = true) }) { Text("إعادة المحاولة") }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        if (loading && images.isEmpty()) {
            item { Box(Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = accent) } }
        } else if (images.isEmpty()) {
            item { EmptyScreen(Icons.Rounded.CloudOff, "لم نعثر على صور", "جرّب كلمة بحث أخرى أو تحقق من الاتصال", text, secondary, accent, Modifier.height(260.dp)) }
        } else {
            lazyColumnItems(images.chunked(2), key = { row -> row.joinToString("|") { it.source + it.id } }) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { item ->
                        Box(Modifier.weight(1f).padding(bottom = 10.dp)) {
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                .background(surface.copy(alpha = LocalCardAlpha.current))
                                .combinedClickable(
                                    onClick = {
                                        selectedIndex = images.indexOfFirst { it.id == item.id && it.source == item.source }
                                    },
                                    onLongClick = { menuItem = item }
                                )) {
                                MiraWallpaperImage(url = item.imageUrl, description = item.title,
                                    modifier = Modifier.fillMaxWidth().height(205.dp), contentScale = ContentScale.Crop,
                                    darkSurface = surface, fallbackUrl = item.originalUrl)
                                Text(item.title, color = text, fontSize = 11.sp, maxLines = 2, modifier = Modifier.padding(9.dp))
                                Row(Modifier.fillMaxWidth().padding(horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.source, color = secondary, fontSize = 9.sp, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { onFavorite(item) }) {
                                        Icon(if (favoriteKeys.contains("${item.source}:${item.id}")) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "المفضلة", tint = accent)
                                    }
                                }
                            }
                            DropdownMenu(
                                expanded = menuItem?.let { it.id == item.id && it.source == item.source } == true,
                                onDismissRequest = { menuItem = null }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("تنزيل مباشر") },
                                    leadingIcon = { Icon(Icons.Rounded.Download, null) },
                                    onClick = { menuItem = null; onDownload(item, "original") }
                                )
                                DropdownMenuItem(
                                    text = { Text("تحديد / استخدام") },
                                    leadingIcon = { Icon(Icons.Rounded.Wallpaper, null) },
                                    onClick = {
                                        menuItem = null
                                        selectedIndex = images.indexOfFirst { it.id == item.id && it.source == item.source }
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("معلومات الصورة") },
                                    leadingIcon = { Icon(Icons.Rounded.Info, null) },
                                    onClick = { menuItem = null; infoItem = item }
                                )
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        if (discoverState.hasMore || discoverState.loadingMore) {
            item {
                Box(Modifier.fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    OutlinedButton(
                        onClick = { discoverViewModel.loadMore(search, source) },
                        enabled = !discoverState.loadingMore
                    ) {
                        if (discoverState.loadingMore) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("جارٍ تحميل المزيد...")
                        } else {
                            Icon(Icons.Rounded.ExpandMore, null)
                            Spacer(Modifier.width(6.dp))
                            Text("تحميل المزيد من الصور")
                        }
                    }
                }
            }
        }
    }
    infoItem?.let { item ->
        AlertDialog(
            onDismissRequest = { infoItem = null },
            title = { Text("معلومات الصورة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.title, fontWeight = FontWeight.Bold)
                    Text("المصدر: ${item.source}")
                    if (item.attribution.isNotBlank()) Text("صاحب الصورة / الإسناد: ${item.attribution}")
                    if (item.licenseUrl.isNotBlank()) Text("رابط الترخيص: ${item.licenseUrl}", color = accent)
                    else Text("لم يوفر المصدر رابط ترخيص منفصلاً لهذه الصورة.")
                }
            },
            confirmButton = { TextButton(onClick = { infoItem = null }) { Text("إغلاق") } },
            containerColor = surface,
            titleContentColor = text,
            textContentColor = secondary
        )
    }
    if (selectedIndex >= 0 && images.isNotEmpty()) {
        WallpaperViewer(images, selectedIndex, favoriteKeys, { selectedIndex = -1 }, onFavorite, onDownload, accent)
    }
}

@Composable
private fun ViewerSideAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    scale: Float = 1f,
    action: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = action, modifier = Modifier.size((42f * scale).dp)) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size((21f * scale).dp))
        }
        Text(label, color = Color.White.copy(alpha = .9f), fontSize = (8f * scale).sp, maxLines = 1)
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun WallpaperViewer(
    images: List<WallpaperItem>, startIndex: Int, favoriteKeys: Set<String>,
    onClose: () -> Unit, onFavorite: (WallpaperItem) -> Unit,
    onDownload: (WallpaperItem, String) -> Unit, accent: Color
) {
    val pager = rememberPagerState(initialPage = startIndex, pageCount = { images.size })
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showQuality by remember { mutableStateOf(false) }
    var showSchedule by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var showApplyTarget by remember { mutableStateOf(false) }
    var wallpaperTarget by remember { mutableIntStateOf(WallpaperManager.FLAG_SYSTEM) }
    var quality by remember { mutableStateOf("1080p") }
    val current = images[pager.currentPage]
    var remoteBytes by remember { mutableLongStateOf(-1L) }
    LaunchedEffect(current.originalUrl, current.imageUrl, quality) {
        remoteBytes = -1L
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val probeUrl = if (quality == "720p") current.imageUrl else current.originalUrl
                val connection = (java.net.URL(probeUrl).openConnection() as? java.net.HttpURLConnection) ?: return@withContext
                connection.requestMethod = "HEAD"
                connection.connectTimeout = 7000
                connection.readTimeout = 7000
                connection.setRequestProperty("User-Agent", "MIRA-Wallpapers/1.2 (Android; image info)")
                connection.connect()
                remoteBytes = connection.contentLengthLong
                connection.disconnect()
            } catch (_: Exception) { remoteBytes = -1L }
        }
    }
    var days by remember { mutableIntStateOf(1) }
    var rotation by remember { mutableFloatStateOf(0f) }
    var brightness by remember { mutableFloatStateOf(1f) }
    var cropRatio by rememberSaveable { mutableStateOf("الأصلية") }
    var imageFilter by rememberSaveable { mutableStateOf("طبيعي") }
    var overlayText by rememberSaveable { mutableStateOf("") }
    var freeCropRect by remember { mutableStateOf(androidx.compose.ui.geometry.Rect(.08f, .08f, .92f, .92f)) }
    var freeCropStart by remember { mutableStateOf(androidx.compose.ui.geometry.Offset(.08f, .08f)) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var zoomOffset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var toolbarScale by rememberSaveable { mutableFloatStateOf(1f) }
    var toolbarOffset by remember { mutableStateOf(androidx.compose.ui.unit.IntOffset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        val nextScale = (zoomScale * zoomChange).coerceIn(1f, 5f)
        zoomScale = nextScale
        zoomOffset = if (nextScale <= 1f) androidx.compose.ui.geometry.Offset.Zero else zoomOffset + panChange
    }
    LaunchedEffect(pager.currentPage) {
        zoomScale = 1f
        zoomOffset = androidx.compose.ui.geometry.Offset.Zero
    }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Surface(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
            color = Color(0xFF05070D)
        ) {
            Column(Modifier.fillMaxSize().padding(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 14.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
                    Text(current.title, color = Color.White, maxLines = 1, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text("${pager.currentPage + 1}/${images.size}", color = Color.White, fontSize = 12.sp)
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                    val pageOffset = (pager.currentPage - page) + pager.currentPageOffsetFraction
                    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        val editingCurrent = showEditor && page == pager.currentPage
                        val previewRatio = if (editingCurrent) when (cropRatio) {
                            "9:16" -> 9f / 16f
                            "1:1" -> 1f
                            "16:9" -> 16f / 9f
                            else -> 0f
                        } else 0f
                        val availableRatio = maxWidth.value / maxHeight.value.coerceAtLeast(1f)
                        val frameModifier = if (previewRatio <= 0f) Modifier.fillMaxSize()
                            else if (availableRatio > previewRatio) Modifier.fillMaxHeight().aspectRatio(previewRatio)
                            else Modifier.fillMaxWidth().aspectRatio(previewRatio)
                        val previewColor = if (editingCurrent) androidx.compose.ui.graphics.ColorFilter.colorMatrix(
                            androidx.compose.ui.graphics.ColorMatrix().apply {
                                when (imageFilter) {
                                    "حيوي" -> setToSaturation(1.35f)
                                    "أبيض وأسود" -> setToSaturation(0f)
                                    "دافئ" -> setToScale(1.08f, 1f, .90f, 1f)
                                    "بارد" -> setToScale(.92f, 1f, 1.08f, 1f)
                                }
                            }
                        ) else null
                        MiraWallpaperImage(url = images[page].imageUrl, description = images[page].title,
                            modifier = frameModifier.clip(RoundedCornerShape(4.dp)).graphicsLayer {
                                val distance = kotlin.math.abs(pageOffset).coerceIn(0f, 1f)
                                alpha = 1f - distance * .28f
                                val zoom = if (page == pager.currentPage) zoomScale else 1f
                                scaleX = (1f - distance * .075f) * zoom
                                scaleY = (1f - distance * .075f) * zoom
                                translationX = size.width * pageOffset * .10f + if (page == pager.currentPage) zoomOffset.x else 0f
                                translationY = if (page == pager.currentPage) zoomOffset.y else 0f
                                rotationZ = if (editingCurrent) rotation else 0f
                            }.transformable(state = transformState, canPan = { zoomScale > 1.01f }),
                            contentScale = if (previewRatio > 0f) ContentScale.Crop else ContentScale.Fit,
                            colorFilter = previewColor,
                            darkSurface = Color(0xFF111722),
                            fallbackUrl = images[page].originalUrl)
                        if (editingCurrent && cropRatio == "حر") {
                            androidx.compose.foundation.Canvas(
                                Modifier.fillMaxSize().pointerInput(page, cropRatio) {
                                    detectDragGestures(
                                        onDragStart = { point ->
                                            val x = (point.x / size.width).coerceIn(0f, 1f)
                                            val y = (point.y / size.height).coerceIn(0f, 1f)
                                            freeCropStart = androidx.compose.ui.geometry.Offset(x, y)
                                            freeCropRect = androidx.compose.ui.geometry.Rect(x, y, x, y)
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val x = (change.position.x / size.width).coerceIn(0f, 1f)
                                            val y = (change.position.y / size.height).coerceIn(0f, 1f)
                                            freeCropRect = androidx.compose.ui.geometry.Rect(
                                                minOf(freeCropStart.x, x), minOf(freeCropStart.y, y),
                                                maxOf(freeCropStart.x, x), maxOf(freeCropStart.y, y)
                                            )
                                        }
                                    )
                                }
                            ) {
                                val l = freeCropRect.left * size.width
                                val t = freeCropRect.top * size.height
                                val r = freeCropRect.right * size.width
                                val b = freeCropRect.bottom * size.height
                                val shade = Color.Black.copy(alpha = .48f)
                                drawRect(shade, size = androidx.compose.ui.geometry.Size(size.width, t.coerceAtLeast(0f)))
                                drawRect(shade, topLeft = androidx.compose.ui.geometry.Offset(0f, b), size = androidx.compose.ui.geometry.Size(size.width, (size.height - b).coerceAtLeast(0f)))
                                drawRect(shade, topLeft = androidx.compose.ui.geometry.Offset(0f, t), size = androidx.compose.ui.geometry.Size(l.coerceAtLeast(0f), (b - t).coerceAtLeast(0f)))
                                drawRect(shade, topLeft = androidx.compose.ui.geometry.Offset(r, t), size = androidx.compose.ui.geometry.Size((size.width - r).coerceAtLeast(0f), (b - t).coerceAtLeast(0f)))
                                drawRect(Color.White, topLeft = androidx.compose.ui.geometry.Offset(l, t),
                                    size = androidx.compose.ui.geometry.Size((r - l).coerceAtLeast(1f), (b - t).coerceAtLeast(1f)),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
                            }
                        }
                        if (editingCurrent && overlayText.isNotBlank()) {
                            Text(overlayText, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.headlineSmall.copy(shadow = Shadow(Color.Black, blurRadius = 12f)),
                                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(24.dp))
                        }
                    }
                }
                Surface(
                    modifier = Modifier.align(Alignment.CenterEnd).offset { toolbarOffset }
                        .pointerInput(Unit) {
                            detectDragGestures { change, drag ->
                                change.consume()
                                toolbarOffset = androidx.compose.ui.unit.IntOffset(
                                    (toolbarOffset.x + drag.x.toInt()).coerceIn(-260, 24),
                                    (toolbarOffset.y + drag.y.toInt()).coerceIn(-520, 520)
                                )
                            }
                        },
                    color = Color(0xD91A2230),
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.width((56f * toolbarScale).dp).padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { toolbarScale = (toolbarScale - .15f).coerceIn(.65f, 1.5f) }, modifier = Modifier.size((25f * toolbarScale).dp)) {
                                Icon(Icons.Rounded.Remove, "تصغير الأزرار", tint = Color.White, modifier = Modifier.size((15f * toolbarScale).dp))
                            }
                            Icon(Icons.Rounded.OpenWith, "اسحب لنقل شريط التحكم", tint = Color.White.copy(alpha = .75f), modifier = Modifier.size((15f * toolbarScale).dp))
                            IconButton(onClick = { toolbarScale = (toolbarScale + .15f).coerceIn(.65f, 1.5f) }, modifier = Modifier.size((25f * toolbarScale).dp)) {
                                Icon(Icons.Rounded.Add, "تكبير الأزرار", tint = Color.White, modifier = Modifier.size((15f * toolbarScale).dp))
                            }
                        }
                        ViewerSideAction(Icons.Rounded.FavoriteBorder, "مفضلة", toolbarScale) { onFavorite(current) }
                        ViewerSideAction(Icons.Rounded.Download, "تحميل", toolbarScale) { showQuality = true }
                        ViewerSideAction(Icons.Rounded.Schedule, "جدولة", toolbarScale) { showSchedule = true }
                        ViewerSideAction(Icons.Rounded.Tune, "تعديل", toolbarScale) { showEditor = !showEditor }
                        ViewerSideAction(Icons.Rounded.Wallpaper, "تعيين", toolbarScale) { showApplyTarget = true }
                    }
                }
                }
                Text("${current.source} • اسحب يميناً ويساراً لتقليب الصور", color = Color.LightGray, fontSize = 11.sp,
                    modifier = Modifier.fillMaxWidth().padding(top = 5.dp), textAlign = TextAlign.Center)
                if (current.attribution.isNotBlank()) {
                    Text(current.attribution, color = Color.LightGray.copy(alpha = .78f), fontSize = 9.sp,
                        maxLines = 2, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp), textAlign = TextAlign.Center)
                }
                if (showEditor) {
                    Text("التدوير: ${rotation.toInt()}°", color = Color.White, fontSize = 11.sp)
                    Slider(value = rotation, onValueChange = { rotation = it }, valueRange = -180f..180f)
                    Text("السطوع: ${(brightness * 100).toInt()}%", color = Color.White, fontSize = 11.sp)
                    Slider(value = brightness, onValueChange = { brightness = it }, valueRange = .5f..1.5f)
                    Text("قص الصورة", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("الأصلية", "9:16", "1:1", "16:9", "حر").forEach { ratio ->
                            FilterChip(selected = cropRatio == ratio, onClick = {
                                cropRatio = ratio
                                if (ratio == "حر") freeCropRect = androidx.compose.ui.geometry.Rect(.08f, .08f, .92f, .92f)
                            }, label = { Text(if (ratio == "حر") "قص حر" else ratio, fontSize = 10.sp) })
                        }
                    }
                    if (cropRatio == "حر") Text("اسحب إصبعك فوق الصورة لتحديد مساحة القص الحرة", color = Color.LightGray, fontSize = 10.sp)
                    Text("الفلاتر", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("طبيعي", "حيوي", "أبيض وأسود", "دافئ", "بارد").forEach { filter ->
                            FilterChip(selected = imageFilter == filter, onClick = { imageFilter = filter }, label = { Text(filter, fontSize = 10.sp) })
                        }
                    }
                    OutlinedTextField(value = overlayText, onValueChange = { overlayText = it.take(80) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("نص على الصورة (اختياري)") },
                        placeholder = { Text("اكتب عبارة قصيرة") })
                    TextButton(onClick = {
                        rotation = 0f; brightness = 1f; cropRatio = "الأصلية"
                        imageFilter = "طبيعي"; overlayText = ""
                        freeCropRect = androidx.compose.ui.geometry.Rect(.08f, .08f, .92f, .92f)
                    }, modifier = Modifier.align(Alignment.End)) { Text("إعادة ضبط التعديلات") }
                    Button(onClick = {
                        scope.launch {
                            val saved = saveEditedWallpaper(context, current, rotation, brightness, cropRatio, imageFilter, overlayText, freeCropRect)
                            Toast.makeText(context, if (saved) "تم حفظ الصورة المعدلة في مجلد الصور" else "تعذر حفظ الصورة", Toast.LENGTH_LONG).show()
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("حفظ الصورة المعدلة") }
                }
                Spacer(Modifier.navigationBarsPadding().height(2.dp))
            }
        }
    }
    if (showApplyTarget) AlertDialog(
        onDismissRequest = { showApplyTarget = false },
        title = { Text("أين تريد تعيين الخلفية؟") },
        text = {
            Column {
                listOf(
                    WallpaperManager.FLAG_SYSTEM to "الشاشة الرئيسية",
                    WallpaperManager.FLAG_LOCK to "شاشة القفل",
                    (WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK) to "الشاشتان معاً"
                ).forEach { (flag, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = wallpaperTarget == flag, onClick = { wallpaperTarget = flag })
                        Text(label, modifier = Modifier.clickable { wallpaperTarget = flag })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                showApplyTarget = false
                scope.launch {
                    val applied = applyWallpaper(
                        context, current, if (showEditor) rotation else 0f,
                        if (showEditor) brightness else 1f, wallpaperTarget,
                        if (showEditor) cropRatio else "الأصلية",
                        if (showEditor) imageFilter else "طبيعي",
                        if (showEditor) overlayText else "",
                        if (showEditor) freeCropRect else androidx.compose.ui.geometry.Rect(.08f, .08f, .92f, .92f)
                    )
                    Toast.makeText(context, if (applied) "تم تعيين الخلفية" else "تعذر تعيين الخلفية", Toast.LENGTH_LONG).show()
                }
            }) { Text("تطبيق") }
        },
        dismissButton = { TextButton(onClick = { showApplyTarget = false }) { Text("إلغاء") } }
    )
    if (showQuality) AlertDialog(onDismissRequest = { showQuality = false }, title = { Text("جودة التنزيل") },
        text = { Column {
            Text("الأبعاد الأصلية: ${if (current.width > 0 && current.height > 0) "${current.width} × ${current.height} px" else "غير متاحة من المصدر"}", fontSize = 12.sp)
            Text("حجم التنزيل المتوقع: ${if (remoteBytes > 0) formatDownloadBytes(remoteBytes) else "غير متاح حالياً"}", fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            listOf("720p" to "عادية • حجم أقل", "1080p" to "عالية • موصى بها", "original" to "الأصلية • أعلى دقة متاحة").forEach { (key, label) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = quality == key, onClick = { quality = key })
                    Text(label, modifier = Modifier.clickable { quality = key })
                }
            }
        } },
        confirmButton = { TextButton(onClick = { onDownload(current, quality); showQuality = false }) { Text("تنزيل") } },
        dismissButton = { TextButton(onClick = { showQuality = false }) { Text("إلغاء") } })
    if (showSchedule) AlertDialog(onDismissRequest = { showSchedule = false }, title = { Text("جدولة الخلفية") },
        text = { Column {
            listOf(1 to "يومياً", 7 to "أسبوعياً", 30 to "شهرياً").forEach { (d, label) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = days == d, onClick = { days = d })
                    Text(label, modifier = Modifier.clickable { days = d })
                }
            }
        } },
        confirmButton = { TextButton(onClick = { scheduleWallpaper(context, current, days); showSchedule = false }) { Text("تفعيل الجدولة") } },
        dismissButton = { TextButton(onClick = { showSchedule = false }) { Text("إلغاء") } })
}



private fun buildEditedBitmap(
    source: Bitmap, rotation: Float, brightness: Float, cropRatio: String,
    filter: String, overlayText: String,
    freeCropRect: androidx.compose.ui.geometry.Rect = androidx.compose.ui.geometry.Rect(.08f, .08f, .92f, .92f)
): Bitmap {
    val matrix = Matrix().apply { postRotate(rotation) }
    val rotated = Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    var cropped: Bitmap? = null
    try {
        val targetRatio = when (cropRatio) {
            "9:16" -> 9f / 16f
            "1:1" -> 1f
            "16:9" -> 16f / 9f
            else -> 0f
        }
        val currentRatio = rotated.width.toFloat() / rotated.height.toFloat()
        val cropWidth: Int
        val cropHeight: Int
        if (cropRatio == "حر") {
            cropWidth = (rotated.width * (freeCropRect.right - freeCropRect.left).coerceIn(.02f, 1f)).toInt().coerceIn(1, rotated.width)
            cropHeight = (rotated.height * (freeCropRect.bottom - freeCropRect.top).coerceIn(.02f, 1f)).toInt().coerceIn(1, rotated.height)
        } else if (targetRatio <= 0f) {
            cropWidth = rotated.width
            cropHeight = rotated.height
        } else if (currentRatio > targetRatio) {
            cropHeight = rotated.height
            cropWidth = (cropHeight * targetRatio).toInt().coerceIn(1, rotated.width)
        } else {
            cropWidth = rotated.width
            cropHeight = (cropWidth / targetRatio).toInt().coerceIn(1, rotated.height)
        }
        val cropX = if (cropRatio == "حر") (rotated.width * freeCropRect.left).toInt().coerceIn(0, rotated.width - cropWidth) else (rotated.width - cropWidth) / 2
        val cropY = if (cropRatio == "حر") (rotated.height * freeCropRect.top).toInt().coerceIn(0, rotated.height - cropHeight) else (rotated.height - cropHeight) / 2
        cropped = Bitmap.createBitmap(rotated, cropX, cropY, cropWidth, cropHeight)
        val colorMatrix = ColorMatrix()
        when (filter) {
            "حيوي" -> colorMatrix.setSaturation(1.35f)
            "أبيض وأسود" -> colorMatrix.setSaturation(0f)
            "دافئ" -> colorMatrix.set(floatArrayOf(
                1.08f,0f,0f,0f,8f, 0f,1.0f,0f,0f,2f, 0f,0f,.90f,0f,0f, 0f,0f,0f,1f,0f
            ))
            "بارد" -> colorMatrix.set(floatArrayOf(
                .92f,0f,0f,0f,0f, 0f,1.0f,0f,0f,2f, 0f,0f,1.08f,0f,8f, 0f,0f,0f,1f,0f
            ))
        }
        colorMatrix.postConcat(ColorMatrix(floatArrayOf(
            brightness,0f,0f,0f,0f, 0f,brightness,0f,0f,0f,
            0f,0f,brightness,0f,0f, 0f,0f,0f,1f,0f
        )))
        val output = Bitmap.createBitmap(cropped.width, cropped.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { colorFilter = ColorMatrixColorFilter(colorMatrix) }
        canvas.drawBitmap(cropped, 0f, 0f, imagePaint)
        if (overlayText.isNotBlank()) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textAlign = Paint.Align.CENTER
                textSize = (output.width * .065f).coerceIn(28f, 110f)
                typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD)
                setShadowLayer(7f, 2f, 3f, AndroidColor.BLACK)
            }
            val maxWidth = output.width * .88f
            val measured = textPaint.measureText(overlayText)
            if (measured > maxWidth) textPaint.textSize *= maxWidth / measured
            canvas.drawText(overlayText, output.width / 2f, output.height * .90f, textPaint)
        }
        return output
    } finally {
        if (cropped != null && cropped !== rotated) cropped.recycle()
        if (rotated !== source) rotated.recycle()
    }
}

private suspend fun saveEditedWallpaper(
    context: Context, item: WallpaperItem, rotation: Float, brightness: Float,
    cropRatio: String, filter: String, overlayText: String,
    freeCropRect: androidx.compose.ui.geometry.Rect = androidx.compose.ui.geometry.Rect(.08f, .08f, .92f, .92f)
): Boolean = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    var source: Bitmap? = null
    var output: Bitmap? = null
    try {
        source = decodeWallpaperBitmap(item.originalUrl) ?: return@withContext false
        output = buildEditedBitmap(source, rotation, brightness, cropRatio, filter, overlayText, freeCropRect)
        val name = "MIRA_${System.currentTimeMillis()}.jpg"
        if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MIRA Wallpapers")
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext false
            val written = context.contentResolver.openOutputStream(uri)?.use {
                output!!.compress(Bitmap.CompressFormat.JPEG, 94, it)
            } ?: false
            if (!written) context.contentResolver.delete(uri, null, null)
            written
        } else {
            val folder = java.io.File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "MIRA Wallpapers").apply { mkdirs() }
            java.io.File(folder, name).outputStream().use { output.compress(Bitmap.CompressFormat.JPEG, 94, it) }
        }
    } catch (_: Exception) { false }
    finally { source?.recycle(); output?.recycle() }
}

private suspend fun applyWallpaper(
    context: Context, item: WallpaperItem, rotation: Float, brightness: Float, which: Int,
    cropRatio: String = "الأصلية", filter: String = "طبيعي", overlayText: String = "",
    freeCropRect: androidx.compose.ui.geometry.Rect = androidx.compose.ui.geometry.Rect(.08f, .08f, .92f, .92f)
): Boolean = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    var source: Bitmap? = null
    var output: Bitmap? = null
    try {
        source = decodeWallpaperBitmap(item.originalUrl) ?: return@withContext false
        output = buildEditedBitmap(source, rotation, brightness, cropRatio, filter, overlayText, freeCropRect)
        WallpaperManager.getInstance(context).setBitmap(output!!, null, true, which)
        true
    } catch (_: Exception) { false }
    finally { source?.recycle(); output?.recycle() }
}

private fun scheduleWallpaper(context: Context, item: WallpaperItem, days: Int) {
    val data = Data.Builder().putString("fallback_url", item.originalUrl).build()
    val request = PeriodicWorkRequestBuilder<WallpaperScheduleWorker>(days.toLong(), TimeUnit.DAYS)
        .setInputData(data)
        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
        .build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "mira_wallpaper_schedule", ExistingPeriodicWorkPolicy.UPDATE, request
    )
}

class WallpaperScheduleWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("mira_wallpapers", Context.MODE_PRIVATE)
        val fallback = inputData.getString("fallback_url").orEmpty()
        val favorites = try { org.json.JSONArray(prefs.getString("favorites_json", "[]")) } catch (_: Exception) { org.json.JSONArray() }
        val index = ScheduleSelection.favoriteIndex(prefs.getInt("schedule_favorite_index", 0), favorites.length())
        val favorite = index?.let { favorites.optJSONObject(it) }
        val candidates = ScheduleSelection.candidateUrls(
            favorite?.safeString("original").orEmpty(),
            favorite?.safeString("url").orEmpty(),
            fallback
        )
        if (candidates.isEmpty()) return Result.failure()
        return try {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                var applied = false
                for (url in candidates) {
                    ensureActive()
                    var bitmap: Bitmap? = null
                    try {
                        bitmap = decodeWallpaperBitmap(url) ?: continue
                        ensureActive()
                        WallpaperManager.getInstance(applicationContext).setBitmap(
                            bitmap, null, true, WallpaperManager.FLAG_SYSTEM
                        )
                        applied = true
                        break
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        android.util.Log.w("WallpaperSchedule", "Wallpaper application failed", error)
                    } finally {
                        bitmap?.recycle()
                    }
                }
                if (!applied) return@withContext Result.retry()
                // Only move on after the image has actually been applied.
                ScheduleSelection.nextIndex(index, favorites.length())?.let {
                    prefs.edit().putInt("schedule_favorite_index", it).apply()
                }
                Result.success()
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            android.util.Log.w("WallpaperSchedule", "Scheduled work failed", error)
            Result.retry()
        }
    }
}

@Composable
private fun FavoritesScreen(
    items: List<WallpaperItem>, onRemove: (WallpaperItem) -> Unit, onDownload: (WallpaperItem) -> Unit,
    surface: Color, text: Color, secondary: Color, accent: Color, modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(horizontal = 4.dp)) {
        Text("خلفياتك المفضلة", color = text, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("${items.size} خلفية محفوظة محلياً على هذا الجهاز", color = secondary, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        if (items.isEmpty()) {
            EmptyScreen(Icons.Rounded.FavoriteBorder, "لا توجد مفضلات بعد", "احفظ الصور التي تعجبك من شاشة اكتشف", text, secondary, accent)
        } else {
            LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(items, key = { it.id + it.source }) { item ->
                    Column(Modifier.clip(RoundedCornerShape(18.dp)).background(surface.copy(alpha = LocalCardAlpha.current))) {
                        MiraWallpaperImage(url = item.imageUrl, description = item.title, modifier = Modifier.fillMaxWidth().height(190.dp), contentScale = ContentScale.Crop, darkSurface = surface, fallbackUrl = item.originalUrl)
                        Text(item.title, color = text, fontSize = 11.sp, maxLines = 2, modifier = Modifier.padding(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            TextButton(onClick = { onDownload(item) }) { Icon(Icons.Rounded.Download, null); Text("تنزيل") }
                            TextButton(onClick = { onRemove(item) }) { Icon(Icons.Rounded.DeleteOutline, null); Text("إزالة") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoriesScreen(theme: MiraTheme, surface: Color, text: Color, secondary: Color, accent: Color, modifier: Modifier = Modifier, onSelect: (String) -> Unit) {
    val categories = listOf(
        Triple("عرض الكل", "صور من جميع المنصات في واجهة واحدة", listOf(Color(0xFF164E63), Color(0xFF7C3AED))),
        Triple("طبيعة", "مناظر وغابات", listOf(Color(0xFF164E63), Color(0xFF67E8F9))),
        Triple("فضاء", "الكون والكواكب", listOf(Color(0xFF1E1B4B), Color(0xFF818CF8))),
        Triple("سيارات", "سيارات وفخامة", listOf(Color(0xFF78350F), Color(0xFFFBBF24))),
        Triple("بحر", "محيطات وشواطئ", listOf(Color(0xFF075985), Color(0xFF5EEAD4))),
        Triple("تجريدي", "ألوان وأشكال", listOf(Color(0xFF581C87), Color(0xFFC084FC))),
        Triple("عمارة", "مدن وتصاميم", listOf(Color(0xFF334155), Color(0xFF94A3B8))),
        Triple("حيوانات", "الحياة البرية", listOf(Color(0xFF14532D), Color(0xFF86EFAC))),
        Triple("AMOLED", "أسود عميق", listOf(Color(0xFF020617), Color(0xFF334155)))
    )
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Text("التصنيفات", color = text, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("اختر الأجواء التي تناسب شاشتك", color = secondary)
        Spacer(Modifier.height(18.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(categories) { item ->
                Column(Modifier.fillMaxWidth().height(145.dp).clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(item.third.map { it.copy(alpha = LocalCardAlpha.current) })).clickable { onSelect(if (item.first == "عرض الكل") "__ALL__" else item.first) }.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Icon(Icons.Rounded.Wallpaper, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    Column {
                        Text(item.first, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(item.second, color = Color.White.copy(alpha = .8f), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyScreen(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, message: String, text: Color, secondary: Color, accent: Color, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(54.dp))
            Spacer(Modifier.height(14.dp))
            Text(title, color = text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(message, color = secondary, fontSize = 13.sp)
        }
    }
}

@Composable
private fun SettingsScreen(
    themeIndex: Int, onTheme: (Int) -> Unit, appearance: String, onAppearance: (String) -> Unit,
    dim: Float, onDim: (Float) -> Unit, blur: Float, onBlur: (Float) -> Unit,
    cardAlpha: Float, onCardAlpha: (Float) -> Unit, fontChoice: String, onFontChoice: (String) -> Unit,
    backgroundTab: Int, onBackgroundTab: (Int) -> Unit, onPickBackground: (Int) -> Unit, onRemoveBackground: (Int) -> Unit,
    surface: Color, text: Color, secondary: Color, accent: Color, modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(20.dp))
        Text("الإعدادات", color = text, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("تحكم كامل بمظهر MIRA Wallpapers", color = secondary, fontSize = 12.sp)
        Spacer(Modifier.height(20.dp))
        Text("نمط المظهر", color = text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("light" to "فاتح", "dark" to "غامق", "system" to "حسب النظام").forEach { (key, label) ->
                FilterChip(selected = appearance == key, onClick = { onAppearance(key) }, label = { Text(label) }, leadingIcon = {
                    if (appearance == key) Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp))
                })
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("ثيمات التطبيق • 10 أنماط", color = text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text("اختر اللون والهوية البصرية التي تناسبك", color = secondary, fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(miraThemes.size) { index ->
                val item = miraThemes[index]
                val chosen = themeIndex == index
                Column(Modifier.clip(RoundedCornerShape(16.dp)).background(if (appearance == "light") item.lightBg else item.darkBg).clickable { onTheme(index) }.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(18.dp).clip(RoundedCornerShape(50)).background(item.accent))
                        Spacer(Modifier.width(7.dp))
                        Box(Modifier.size(18.dp).clip(RoundedCornerShape(50)).background(item.accent2))
                        Spacer(Modifier.weight(1f))
                        if (chosen) Icon(Icons.Rounded.CheckCircle, null, tint = item.accent)
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(item.name, color = if (appearance == "light") Color(0xFF202633) else Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(if (chosen) "محدد حالياً" else "اضغط للتطبيق", color = if (appearance == "light") Color.DarkGray else Color.LightGray, fontSize = 10.sp)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("خلفية مستقلة لكل تبويب", color = text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text("اختر التبويب ثم حدد صورة من جهازك", color = secondary, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("اكتشف", "التصنيفات", "المفضلة", "الإعدادات").forEachIndexed { index, label ->
                FilterChip(selected = backgroundTab == index, onClick = { onBackgroundTab(index) }, label = { Text(label, fontSize = 10.sp) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onPickBackground(backgroundTab) }) { Icon(Icons.Rounded.Image, null); Spacer(Modifier.width(6.dp)); Text("اختيار صورة") }
            TextButton(onClick = { onRemoveBackground(backgroundTab) }) { Text("إزالة الخلفية") }
        }
        Text("تعتيم الخلفية: ${(dim * 100).toInt()}%", color = secondary, fontSize = 12.sp)
        Slider(value = dim, onValueChange = onDim, valueRange = 0f..1f)
        Text("تمويه الخلفية: ${blur.toInt()}", color = secondary, fontSize = 12.sp)
        Slider(value = blur, onValueChange = onBlur, valueRange = 0f..24f)
        Text("شفافية البطاقات: ${(cardAlpha * 100).toInt()}%", color = secondary, fontSize = 12.sp)
        Slider(value = cardAlpha, onValueChange = onCardAlpha, valueRange = .25f..1f)
        Text("نوع الخط", color = text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("sans" to "حديث", "serif" to "كلاسيكي", "mono" to "تقني").forEach { (key, label) ->
                FilterChip(selected = fontChoice == key, onClick = { onFontChoice(key) }, label = { Text(label) })
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("مصادر الصور المدمجة", color = text, fontWeight = FontWeight.Bold)
        Text("Wikimedia Commons وNASA وOpenverse وArt Institute of Chicago وThe Met وCleveland Museum of Art وLibrary of Congress. جميعها مصادر يمكن البحث فيها دون مفتاح API. نعرض من مكتبة الكونغرس الصور التي توضح بياناتها أنها ملكية عامة أو لا توجد قيود معروفة عليها، مع إبقاء بيانات المصدر.", color = secondary, fontSize = 12.sp)
        Spacer(Modifier.height(24.dp))
    }
}
