package app.oltnm.ui.components

import android.Manifest
import android.app.DownloadManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import app.oltnm.R
import app.oltnm.data.model.MediaAttachment
import app.oltnm.ui.theme.LocalOltnSemantics
import coil3.compose.AsyncImage

@Composable
fun MediaGrid(
    media: List<MediaAttachment>,
    modifier: Modifier = Modifier
) {
    if (media.isEmpty()) return
    val mediaBg = LocalOltnSemantics.current.mediaBg
    val shown = media.take(4)
    var viewerIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = modifier.padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (shown.size == 1) {
            MediaThumb(
                attachment = shown.first(),
                modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f),
                mediaBg = mediaBg,
                single = true,
                onClick = { viewerIndex = 0 }
            )
        } else {
            shown.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    row.forEach { attachment ->
                        MediaThumb(
                            attachment = attachment,
                            modifier = Modifier.weight(1f).aspectRatio(1.3f),
                            mediaBg = mediaBg,
                            onClick = { viewerIndex = media.indexOf(attachment) }
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        if (media.size > shown.size) {
            Text(
                text = stringResource(R.string.more_media, media.size - shown.size),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    viewerIndex?.let { index ->
        MediaViewerDialog(
            media = media,
            initialIndex = index,
            onDismiss = { viewerIndex = null }
        )
    }
}

@Composable
private fun MediaThumb(
    attachment: MediaAttachment,
    modifier: Modifier,
    mediaBg: Color,
    single: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(mediaBg)
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = attachment.bestPreview,
            contentDescription = attachment.description,
            contentScale = if (single) ContentScale.Fit else ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (attachment.type != "image") {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.24f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayCircle,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

@Composable
private fun MediaViewerDialog(
    media: List<MediaAttachment>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, media.lastIndex),
        pageCount = { media.size }
    )
    val context = LocalContext.current
    var pendingDownload by remember { mutableStateOf<Int?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val index = pendingDownload
        pendingDownload = null
        if (granted && index != null) {
            downloadMedia(context, media[index])
        } else {
            Toast.makeText(context, R.string.download_permission, Toast.LENGTH_SHORT).show()
        }
    }
    val downloadCurrent = {
        val index = pagerState.currentPage
        if (
            Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingDownload = index
            permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            downloadMedia(context, media[index])
        }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                MediaViewerPage(attachment = media[page])
            }

            Text(
                text = "${pagerState.currentPage + 1} / ${media.size}",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = downloadCurrent,
                    modifier = Modifier.background(
                        Color.Black.copy(alpha = 0.45f),
                        CircleShape
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = stringResource(R.string.download),
                        tint = Color.White
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.background(
                        Color.Black.copy(alpha = 0.45f),
                        CircleShape
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.dismiss),
                        tint = Color.White
                    )
                }
            }

            val description = media[pagerState.currentPage].description
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(24.dp)
                        .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun MediaViewerPage(attachment: MediaAttachment) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (attachment.type == "image") {
            AsyncImage(
                model = attachment.bestUrl,
                contentDescription = attachment.description,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AndroidView(
                factory = { context ->
                    VideoView(context).apply {
                        val controller = MediaController(context)
                        controller.setAnchorView(this)
                        setMediaController(controller)
                        setVideoURI(Uri.parse(attachment.bestUrl))
                        setOnPreparedListener { player ->
                            player.isLooping = attachment.type == "gifv"
                            start()
                        }
                    }
                },
                onRelease = { it.stopPlayback() },
                modifier = Modifier.fillMaxSize()
            )
            if (attachment.type == "audio") {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AudioFile,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = attachment.description
                            .orEmpty()
                            .ifBlank { stringResource(R.string.media_audio) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }
}

private fun downloadMedia(context: Context, attachment: MediaAttachment) {
    if (attachment.bestUrl.isBlank()) {
        Toast.makeText(context, R.string.download_failed, Toast.LENGTH_SHORT).show()
        return
    }
    val request = DownloadManager.Request(Uri.parse(attachment.bestUrl))
        .setTitle(mediaFileName(attachment))
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        .setDestinationInExternalPublicDir(
            Environment.DIRECTORY_DOWNLOADS,
            mediaFileName(attachment)
        )
        .setMimeType(mediaMimeType(attachment))
    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
    if (manager == null) {
        Toast.makeText(context, R.string.download_failed, Toast.LENGTH_SHORT).show()
        return
    }
    runCatching { manager.enqueue(request) }
        .onSuccess {
            Toast.makeText(context, R.string.download_started, Toast.LENGTH_SHORT).show()
        }
        .onFailure {
            Toast.makeText(context, R.string.download_failed, Toast.LENGTH_SHORT).show()
        }
}

private fun mediaFileName(attachment: MediaAttachment): String {
    val extension = Uri.parse(attachment.bestUrl).lastPathSegment
        ?.substringAfterLast('.', "")
        ?.substringBefore('?')
        ?.lowercase()
        ?.takeIf { it.matches(Regex("[a-z0-9]{1,5}")) }
        ?: when (attachment.type) {
            "image" -> "jpg"
            "video", "gifv" -> "mp4"
            "audio" -> "mp3"
            else -> "bin"
        }
    val id = attachment.id
        .ifBlank { System.currentTimeMillis().toString() }
        .replace(Regex("[^A-Za-z0-9_-]"), "_")
    return "oltnm-$id.$extension"
}

private fun mediaMimeType(attachment: MediaAttachment): String = when (attachment.type) {
    "image" -> "image/*"
    "video", "gifv" -> "video/*"
    "audio" -> "audio/*"
    else -> "application/octet-stream"
}
