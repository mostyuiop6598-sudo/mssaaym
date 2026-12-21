package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AudioPart
import com.example.data.Lecture
import com.example.data.Subject
import com.example.data.SubjectFile
import com.example.data.VideoLink
import com.example.ui.AudioPlaybackState
import com.example.ui.AudioPlayerController
import com.example.ui.components.FileReaderView
import com.example.ui.components.PdfViewerDialog
import com.example.ui.components.QuestionAnswerItem
import com.example.ui.components.QuizSection
import com.example.ui.components.StudyFooter
import com.example.ui.components.StudyTopBar
import com.example.ui.formatMs
import com.example.ui.theme.LocalStudyColors
import com.example.ui.theme.parseHexColor
import java.io.File

private data class PdfTarget(val assetPath: String, val title: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectScreen(
    subject: Subject,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onBackHome: () -> Unit,
    loadPdfFile: suspend (String) -> File,
    modifier: Modifier = Modifier,
) {
    val colors = LocalStudyColors.current
    val context = LocalContext.current
    val accent = remember(subject.colorHex) { parseHexColor(subject.colorHex) }

    var isQuizMode by remember { mutableStateOf(false) }
    var openLectureNum by remember { mutableStateOf<Int?>(null) }
    var showAllQuestions by remember { mutableStateOf(false) }
    var openFileId by remember { mutableStateOf<String?>(null) }
    var viewerTarget by remember { mutableStateOf<PdfTarget?>(null) }

    val audioController = remember(context) { AudioPlayerController(context.applicationContext) }
    val audioState by audioController.state.collectAsState()

    DisposableEffect(Unit) {
        onDispose {
            audioController.release()
        }
    }

    BackHandler(enabled = isQuizMode) {
        isQuizMode = false
    }

    val scrollState = rememberScrollState()
    val firstVideo = remember(subject.lectures) {
        subject.lectures.flatMap { it.videos }.firstOrNull()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        StudyTopBar(
            showThemeToggle = true,
            isDarkMode = isDarkMode,
            onBrandClick = onBackHome,
            onToggleTheme = onToggleTheme,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Colored subject header band
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accent),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1120.dp)
                        .padding(horizontal = 22.dp, vertical = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onBackHome)
                            .padding(horizontal = 2.dp, vertical = 6.dp)
                            .testTag("subject_back_home"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.back_all_subjects),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }

                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 30.sp,
                            lineHeight = 38.sp,
                        ),
                        color = Color.White,
                    )

                    Text(
                        text = subject.blurb,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.5.sp,
                            lineHeight = 25.sp,
                        ),
                        color = Color.White.copy(alpha = 0.93f),
                        modifier = Modifier.widthIn(max = 600.dp),
                    )
                }
            }

            // Main content body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp)
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (isQuizMode) {
                    SectionBlock {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "امتحان ${subject.name}",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.ink,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedButton(
                                onClick = { isQuizMode = false },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("quiz_back_to_subject"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, colors.lineStrong),
                            ) {
                                Text(
                                    text = stringResource(R.string.back_subject),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.ink2,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        QuizSection(
                            questions = subject.quiz,
                            accentColor = accent,
                        )
                    }
                } else {
                    // Top 3 resource cards: Full Book PDF, Summary PDF, Featured YouTube Video
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val isWide = maxWidth >= 760.dp
                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                PdfActionCard(
                                    title = stringResource(R.string.card_full_book),
                                    subtitle = "PDF · ${subject.pages.full} صفحة",
                                    accent = accent,
                                    onClick = {
                                        viewerTarget = PdfTarget(subject.pdf, "الكتاب الكامل — ${subject.name}")
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("open_full_pdf_card"),
                                )
                                PdfActionCard(
                                    title = stringResource(R.string.card_summary),
                                    subtitle = "PDF · ${subject.pages.summary} صفحة",
                                    accent = accent,
                                    onClick = {
                                        viewerTarget = PdfTarget(
                                            subject.summaryPdf ?: subject.pdf,
                                            "ملخص ${subject.name}",
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("open_summary_pdf_card"),
                                )
                                if (firstVideo != null) {
                                    FeaturedVideoCard(
                                        video = firstVideo,
                                        accent = accent,
                                        onClick = { openExternalUrl(context, firstVideo.url) },
                                        modifier = Modifier
                                            .weight(1.25f)
                                            .testTag("featured_video_card"),
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    PdfActionCard(
                                        title = stringResource(R.string.card_full_book),
                                        subtitle = "PDF · ${subject.pages.full} صفحة",
                                        accent = accent,
                                        onClick = {
                                            viewerTarget = PdfTarget(subject.pdf, "الكتاب الكامل — ${subject.name}")
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("open_full_pdf_card"),
                                    )
                                    PdfActionCard(
                                        title = stringResource(R.string.card_summary),
                                        subtitle = "PDF · ${subject.pages.summary} صفحة",
                                        accent = accent,
                                        onClick = {
                                            viewerTarget = PdfTarget(
                                                subject.summaryPdf ?: subject.pdf,
                                                "ملخص ${subject.name}",
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("open_summary_pdf_card"),
                                    )
                                }
                                if (firstVideo != null) {
                                    FeaturedVideoCard(
                                        video = firstVideo,
                                        accent = accent,
                                        onClick = { openExternalUrl(context, firstVideo.url) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("featured_video_card"),
                                    )
                                }
                            }
                        }
                    }

                    // Lectures Accordion
                    SectionBlock {
                        Text(
                            text = stringResource(R.string.section_lectures),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${subject.lectures.size} محاضرة — افتح أي واحدة تشوف ملخصها ونقطها والفيديوهات.",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.ink3,
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        subject.lectures.forEachIndexed { idx, lecture ->
                            if (idx > 0) HorizontalDivider(color = colors.line)
                            LectureRow(
                                lecture = lecture,
                                accent = accent,
                                expanded = openLectureNum == lecture.n,
                                onToggle = {
                                    openLectureNum = if (openLectureNum == lecture.n) null else lecture.n
                                },
                                onVideoClick = { url -> openExternalUrl(context, url) },
                            )
                        }
                    }

                    // Audio Summaries
                    if (subject.audio.isNotEmpty()) {
                        SectionBlock {
                            Text(
                                text = stringResource(R.string.section_audio),
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.ink,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.section_audio_hint),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.ink3,
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                subject.audio.forEachIndexed { idx, part ->
                                    AudioTrackRow(
                                        number = idx + 1,
                                        part = part,
                                        accent = accent,
                                        playback = audioState,
                                        onTogglePlay = { src -> audioController.togglePlay(src) },
                                        onSeek = { ms -> audioController.seekTo(ms) },
                                    )
                                }
                            }
                        }
                    }

                    // Exam Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.line),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(R.string.section_exam_title),
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                                    color = colors.ink,
                                )
                                Text(
                                    text = "${subject.quiz.size} سؤال من كل المحاضرات، وكل إجابة معاها تفسير — تقدر تمتحن نفسك أو تشوف كل الأسئلة وإجاباتها.",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
                                    color = colors.ink3,
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = { isQuizMode = true },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("start_exam_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.red,
                                        contentColor = Color.White,
                                    ),
                                ) {
                                    Text(
                                        text = stringResource(R.string.section_exam_start),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showAllQuestions = !showAllQuestions },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("toggle_all_questions_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, colors.lineStrong),
                                ) {
                                    Text(
                                        text = if (showAllQuestions) {
                                            stringResource(R.string.hide_questions)
                                        } else {
                                            "كل الأسئلة (${subject.quiz.size})"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = colors.ink2,
                                    )
                                }
                            }
                        }
                    }

                    // Inline All Questions List
                    AnimatedVisibility(visible = showAllQuestions) {
                        SectionBlock {
                            Text(
                                text = stringResource(R.string.section_all_questions_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.ink,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${subject.quiz.size} سؤال — الإجابة الصح وتفسيرها تحت كل سؤال.",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.ink3,
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            subject.quiz.forEachIndexed { idx, q ->
                                if (idx > 0) HorizontalDivider(color = colors.line)
                                QuestionAnswerItem(number = idx + 1, question = q)
                            }
                        }
                    }

                    // Subject Written Files
                    if (subject.files.isNotEmpty()) {
                        SectionBlock {
                            Text(
                                text = stringResource(R.string.section_files_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.ink,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.section_files_hint),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.ink3,
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            val activeFile = openFileId?.let { id -> subject.files.find { it.id == id } }
                            if (activeFile != null) {
                                FileReaderView(
                                    file = activeFile,
                                    fallbackQuestions = subject.quiz,
                                    accentColor = accent,
                                    onBack = { openFileId = null },
                                )
                            } else {
                                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                    val cols = if (maxWidth >= 600.dp) 3 else 1
                                    val rows = remember(subject.files, cols) { subject.files.chunked(cols) }
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        rows.forEach { rowFiles ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                rowFiles.forEach { f ->
                                                    FileTile(
                                                        file = f,
                                                        accent = accent,
                                                        onClick = { openFileId = f.id },
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                }
                                                repeat(cols - rowFiles.size) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            StudyFooter()
        }
    }

    viewerTarget?.let { target ->
        PdfViewerDialog(
            title = target.title,
            accentColor = accent,
            loadPdfFile = { loadPdfFile(target.assetPath) },
            onDismiss = { viewerTarget = null },
        )
    }
}

@Composable
private fun SectionBlock(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalStudyColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.line),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            content()
        }
    }
}

@Composable
private fun PdfActionCard(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalStudyColors.current
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 112.dp),
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.line),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.ink,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.ink3,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.card_read_now),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = accent,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun FeaturedVideoCard(
    video: VideoLink,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalStudyColors.current
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 112.dp),
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.line),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(116.dp)
                    .height(112.dp)
                    .background(accent),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(colors.red),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.card_video_title),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.ink,
                )
                Text(
                    text = video.channel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.ink3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = buildString {
                    video.minutes?.let { append("$it د · ") }
                    append(stringResource(R.string.card_video_open_yt))
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.ink3,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LectureRow(
    lecture: Lecture,
    accent: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    onVideoClick: (String) -> Unit,
) {
    val colors = LocalStudyColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(onClick = onToggle)
                .padding(vertical = 12.dp, horizontal = 2.dp)
                .testTag("lecture_row_${lecture.n}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = lecture.n.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lecture.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (expanded) accent else colors.ink,
                )
                if (lecture.topic.isNotBlank()) {
                    Text(
                        text = lecture.topic,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                        color = colors.ink3,
                    )
                }
            }

            lecture.videos.firstOrNull()?.minutes?.let { min ->
                Text(
                    text = "$min د",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink3,
                )
            }

            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "إخفاء التفاصيل" else "عرض التفاصيل",
                tint = colors.ink3,
                modifier = Modifier.size(20.dp),
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp, start = 6.dp, end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = lecture.summary,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 26.sp,
                    ),
                    color = colors.ink2,
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    lecture.points.forEach { point ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 9.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                            )
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.5.sp,
                                    lineHeight = 24.sp,
                                ),
                                color = colors.ink2,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                if (lecture.videos.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        lecture.videos.forEach { v ->
                            Surface(
                                onClick = { onVideoClick(v.url) },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                                shape = RoundedCornerShape(8.dp),
                                color = colors.surface2,
                                border = BorderStroke(1.dp, colors.line),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(Color(0xFFFF3B30)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                    Text(
                                        text = v.title,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.ink2,
                                    )
                                    if (v.channel.isNotBlank()) {
                                        Text(
                                            text = "· ${v.channel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.ink3,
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
}

@Composable
private fun AudioTrackRow(
    number: Int,
    part: AudioPart,
    accent: Color,
    playback: AudioPlaybackState,
    onTogglePlay: (String) -> Unit,
    onSeek: (Int) -> Unit,
) {
    val colors = LocalStudyColors.current
    val src = part.src
    val isActive = src != null && playback.activeSrc == src
    val isPlaying = isActive && playback.isPlaying

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = colors.surface2,
        border = BorderStroke(1.dp, if (isActive) accent else colors.line),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = number.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = part.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.ink,
                    )
                    Text(
                        text = part.dur?.let { "مدة الجزء $it" } ?: "جاهز للاستماع",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.ink3,
                    )
                }

                if (src != null) {
                    IconButton(
                        onClick = { onTogglePlay(src) },
                        modifier = Modifier.testTag("audio_play_button_$number"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            if (isActive && playback.error != null) {
                Text(
                    text = playback.error,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.red,
                )
            } else if (isActive && playback.durationMs > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = formatMs(playback.positionMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.ink3,
                    )
                    Slider(
                        value = playback.positionMs.toFloat(),
                        onValueChange = { onSeek(it.toInt()) },
                        valueRange = 0f..playback.durationMs.toFloat().coerceAtLeast(1f),
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = accent,
                            activeTrackColor = accent,
                            inactiveTrackColor = colors.lineStrong,
                        ),
                    )
                    Text(
                        text = formatMs(playback.durationMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.ink3,
                    )
                }
            }
        }
    }
}

@Composable
private fun FileTile(
    file: SubjectFile,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalStudyColors.current
    val kindLabel = when (file.kind) {
        "bank" -> "بنك أسئلة"
        "book" -> "كتاب"
        else -> "محاضرة"
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 84.dp)
            .testTag("file_tile_${file.id}"),
        shape = RoundedCornerShape(10.dp),
        color = colors.surface2,
        border = BorderStroke(1.dp, colors.line),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = kindLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = accent,
            )
            Text(
                text = file.label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.ink,
            )
            if (file.title.isNotBlank()) {
                Text(
                    text = file.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.ink3,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "تعذّر فتح الرابط", Toast.LENGTH_SHORT).show()
    }
}
