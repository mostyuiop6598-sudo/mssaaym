package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.R
import com.example.ui.theme.LocalStudyColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

@Composable
fun PdfViewerDialog(
    title: String,
    accentColor: Color,
    loadPdfFile: suspend () -> File,
    onDismiss: () -> Unit,
) {
    val colors = LocalStudyColors.current
    val context = LocalContext.current

    var pdfFile by remember { mutableStateOf<File?>(null) }
    var descriptor by remember { mutableStateOf<ParcelFileDescriptor?>(null) }
    var renderer by remember { mutableStateOf<PdfRenderer?>(null) }
    var pageCount by remember { mutableIntStateOf(0) }
    var pageIndex by remember { mutableIntStateOf(0) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var pageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(title) {
        isLoading = true
        errorMessage = null
        runCatching {
            val file = loadPdfFile()
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val r = PdfRenderer(pfd)
            pdfFile = file
            descriptor = pfd
            renderer = r
            pageCount = r.pageCount
            pageIndex = 0
            isLoading = false
        }.onFailure { err ->
            isLoading = false
            errorMessage = err.localizedMessage ?: "تعذّر فتح ملف PDF"
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { renderer?.close() }
            runCatching { descriptor?.close() }
            pageBitmap = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB808080C))
                .safeDrawingPadding()
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1000.dp),
                shape = RoundedCornerShape(14.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.line),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )

                        IconButton(
                            onClick = {
                                val next = (zoom - 0.25f).coerceAtLeast(0.75f)
                                zoom = next
                                if (next <= 1f) pan = Offset.Zero
                            },
                            modifier = Modifier.testTag("pdf_zoom_out"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Remove,
                                contentDescription = stringResource(R.string.pdf_zoom_out_cd),
                                tint = colors.ink2,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Text(
                            text = "${(zoom * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.ink3,
                            modifier = Modifier.widthIn(min = 38.dp),
                            textAlign = TextAlign.Center,
                        )

                        IconButton(
                            onClick = { zoom = (zoom + 0.25f).coerceAtMost(3f) },
                            modifier = Modifier.testTag("pdf_zoom_in"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = stringResource(R.string.pdf_zoom_in_cd),
                                tint = colors.ink2,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        IconButton(
                            onClick = {
                                pdfFile?.let { sharePdf(context, it, title) }
                            },
                            enabled = pdfFile != null,
                            modifier = Modifier.testTag("pdf_share_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = stringResource(R.string.pdf_share),
                                tint = if (pdfFile != null) accentColor else colors.ink3,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        IconButton(
                            onClick = {
                                pdfFile?.let { openPdfExternally(context, it) }
                            },
                            enabled = pdfFile != null,
                            modifier = Modifier.testTag("pdf_open_external_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.OpenInNew,
                                contentDescription = stringResource(R.string.pdf_open_external),
                                tint = if (pdfFile != null) colors.ink2 else colors.ink3,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("pdf_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.pdf_close_cd),
                                tint = colors.ink,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    HorizontalDivider(color = colors.line)

                    // Viewer canvas body
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Color(0xFF2B2B33))
                            .pointerInput(Unit) {
                                detectTransformGestures { _, panChange, zoomChange, _ ->
                                    val newZoom = (zoom * zoomChange).coerceIn(0.75f, 3.25f)
                                    zoom = newZoom
                                    pan = if (newZoom > 1.01f) pan + panChange else Offset.Zero
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        val density = LocalDensity.current
                        val targetWidthPx = remember(maxWidth, density) {
                            with(density) { (maxWidth - 24.dp).toPx().roundToInt().coerceIn(600, 1800) }
                        }

                        LaunchedEffect(renderer, pageIndex, targetWidthPx) {
                            val r = renderer ?: return@LaunchedEffect
                            if (pageCount == 0) return@LaunchedEffect
                            val bmp = withContext(Dispatchers.IO) {
                                synchronized(r) {
                                    r.openPage(pageIndex).use { page ->
                                        val scale = (targetWidthPx.toFloat() / page.width.toFloat()) * 1.4f
                                        val w = (page.width * scale).roundToInt().coerceIn(400, 2200)
                                        val h = (page.height * scale).roundToInt().coerceIn(400, 3200)
                                        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                                        bitmap.eraseColor(AndroidColor.WHITE)
                                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                        bitmap
                                    }
                                }
                            }
                            pageBitmap = bmp
                            pan = Offset.Zero
                        }

                        when {
                            isLoading -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    CircularProgressIndicator(color = accentColor)
                                    Text(
                                        text = stringResource(R.string.pdf_loading),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFD9D6CF),
                                    )
                                }
                            }

                            errorMessage != null -> {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = "${stringResource(R.string.pdf_error)}\n$errorMessage",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFD9D6CF),
                                        textAlign = TextAlign.Center,
                                    )
                                    if (pdfFile != null) {
                                        Surface(
                                            onClick = { openPdfExternally(context, pdfFile!!) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = accentColor,
                                        ) {
                                            Text(
                                                text = stringResource(R.string.pdf_open_external),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            pageBitmap != null -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState(), enabled = zoom <= 1.05f)
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        bitmap = pageBitmap!!.asImageBitmap(),
                                        contentDescription = "$title - صفحة ${pageIndex + 1}",
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.White)
                                            .graphicsLayer {
                                                scaleX = zoom
                                                scaleY = zoom
                                                translationX = pan.x
                                                translationY = pan.y
                                            },
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.line)

                    // Footer pager
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            IconButton(
                                onClick = { if (pageIndex > 0) pageIndex -= 1 },
                                enabled = pageIndex > 0,
                                modifier = Modifier.testTag("pdf_prev_page"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.pdf_prev_cd),
                                    tint = if (pageIndex > 0) colors.ink else colors.ink3.copy(alpha = 0.4f),
                                )
                            }

                            Text(
                                text = "صفحة ${if (pageCount > 0) pageIndex + 1 else "—"} من ${if (pageCount > 0) pageCount else "—"}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.ink2,
                            )

                            IconButton(
                                onClick = { if (pageIndex + 1 < pageCount) pageIndex += 1 },
                                enabled = pageIndex + 1 < pageCount,
                                modifier = Modifier.testTag("pdf_next_page"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.pdf_next_cd),
                                    tint = if (pageIndex + 1 < pageCount) colors.ink else colors.ink3.copy(alpha = 0.4f),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.widthIn(min = 8.dp))

                        Text(
                            text = stringResource(R.string.pdf_note),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.ink3,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }
            }
        }
    }
}

private fun openPdfExternally(context: Context, file: File) {
    runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "فتح ملف PDF"))
    }.onFailure {
        Toast.makeText(context, "لا يوجد تطبيق لفتح ملفات PDF", Toast.LENGTH_SHORT).show()
    }
}

private fun sharePdf(context: Context, file: File, title: String) {
    runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة $title"))
    }.onFailure {
        Toast.makeText(context, "تعذّرت مشاركة الملف", Toast.LENGTH_SHORT).show()
    }
}
