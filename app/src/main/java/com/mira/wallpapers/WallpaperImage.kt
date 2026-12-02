package com.mira.wallpapers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest

@Composable
internal fun MiraWallpaperImage(
    url: String,
    description: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    darkSurface: Color = MaterialTheme.colorScheme.surface,
    colorFilter: ColorFilter? = null,
    fallbackUrl: String? = null
) {
    val context = LocalContext.current
    var retry by remember(url) { mutableIntStateOf(0) }
    var usingFallback by remember(url) { androidx.compose.runtime.mutableStateOf(false) }
    val activeUrl = if (usingFallback && !fallbackUrl.isNullOrBlank()) fallbackUrl else url
    val request = remember(activeUrl, retry) {
        val uri = android.net.Uri.parse(activeUrl)
        val referer = if (!uri.host.isNullOrBlank()) "${uri.scheme}://${uri.host}/" else "https://www.google.com/"
        ImageRequest.Builder(context)
            .data(activeUrl)
            .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/125.0 Mobile Safari/537.36")
            .addHeader("Referer", referer)
            .addHeader("Accept", "image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8")
            .memoryCacheKey("mira-wallpaper:$activeUrl:" + if (contentScale == ContentScale.Fit) "full" else "thumb")
            .apply { if (contentScale == ContentScale.Fit) placeholderMemoryCacheKey("mira-wallpaper:$url:thumb") }
            .diskCacheKey("mira-wallpaper:$activeUrl")
            .crossfade(true)
            .build()
    }

    SubcomposeAsyncImage(
        model = request,
        contentDescription = description,
        modifier = modifier,
        contentScale = contentScale,
        colorFilter = colorFilter
    ) {
        val imageState = painter.state
        androidx.compose.runtime.LaunchedEffect(imageState) {
            if (imageState is coil.compose.AsyncImagePainter.State.Error &&
                !usingFallback && !fallbackUrl.isNullOrBlank() && fallbackUrl != url
            ) usingFallback = true
        }
        when (imageState) {
            is coil.compose.AsyncImagePainter.State.Loading -> {
                Box(Modifier.fillMaxSize().background(darkSurface.copy(alpha = .18f)), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                }
            }
            is coil.compose.AsyncImagePainter.State.Error -> {
                Column(
                    Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                        .background(darkSurface.copy(alpha = .55f)).padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.BrokenImage, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f))
                    Text("تعذر تحميل الصورة", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall)
                    TextButton(onClick = { retry++; usingFallback = false }) {
                        Icon(Icons.Rounded.Refresh, null)
                        Text("إعادة المحاولة")
                    }
                }
            }
            else -> SubcomposeAsyncImageContent()
        }
    }
}
