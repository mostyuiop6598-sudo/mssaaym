package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StudyCatalog
import com.example.data.Subject
import com.example.ui.components.StudyFooter
import com.example.ui.components.StudyTopBar
import com.example.ui.theme.LocalStudyColors
import com.example.ui.theme.parseHexColor
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    catalog: StudyCatalog,
    onSubjectClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalStudyColors.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    var shelfY by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        StudyTopBar(
            showThemeToggle = false,
            isDarkMode = true,
            onBrandClick = {
                scope.launch { scrollState.animateScrollTo(0) }
            },
            onToggleTheme = {},
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Hero Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.bg)
                    .clipToBounds(),
                contentAlignment = Alignment.Center,
            ) {
                HeroPaperSilhouettes(modifier = Modifier.matchParentSize())

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1120.dp)
                        .padding(horizontal = 22.dp, vertical = 56.dp),
                    horizontalAlignment = Alignment.Start,
                ) {
                    // Eyebrow badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, colors.lineStrong, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(colors.amber),
                        )
                        Text(
                            text = stringResource(R.string.home_eyebrow),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.ink2,
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = stringResource(R.string.home_hero_line1),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 36.sp,
                            lineHeight = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = colors.ink,
                    )
                    Text(
                        text = stringResource(R.string.home_hero_line2),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 36.sp,
                            lineHeight = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = colors.amber,
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = stringResource(R.string.home_lede),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.sp,
                            lineHeight = 28.sp,
                        ),
                        color = colors.ink2,
                        modifier = Modifier.widthIn(max = 560.dp),
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = {
                            scope.launch { scrollState.animateScrollTo(shelfY) }
                        },
                        modifier = Modifier
                            .heightIn(min = 50.dp)
                            .testTag("home_choose_subject_cta"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.amberInk,
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 24.dp,
                            vertical = 13.dp,
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.home_cta),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Outlined.ArrowDownward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.line, thickness = 1.dp)

            // Book Shelf Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp)
                    .onGloballyPositioned { coords ->
                        shelfY = coords.positionInParent().y.toInt()
                    }
                    .padding(horizontal = 22.dp)
                    .padding(top = 42.dp, bottom = 16.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_shelf_title),
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp),
                    color = colors.ink,
                )

                Spacer(modifier = Modifier.height(26.dp))

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = when {
                        maxWidth >= 900.dp -> 5
                        maxWidth >= 600.dp -> 3
                        else -> 2
                    }
                    val rows = remember(catalog.subjects, columns) {
                        catalog.subjects.chunked(columns)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                rowItems.forEach { subject ->
                                    SubjectBookCard(
                                        subject = subject,
                                        onClick = { onSubjectClick(subject.slug) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Stats Strip
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp)
                    .padding(horizontal = 22.dp)
                    .padding(top = 24.dp, bottom = 44.dp),
            ) {
                val stats = listOf(
                    catalog.totals.subjects to stringResource(R.string.stat_subjects),
                    catalog.totals.lectures to stringResource(R.string.stat_lectures),
                    catalog.totals.questions to stringResource(R.string.stat_questions),
                    catalog.totals.videos to stringResource(R.string.stat_videos),
                )
                if (maxWidth >= 640.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        stats.forEach { (count, label) ->
                            StatTile(count = count, label = label, modifier = Modifier.weight(1f))
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            StatTile(count = stats[0].first, label = stats[0].second, modifier = Modifier.weight(1f))
                            StatTile(count = stats[1].first, label = stats[1].second, modifier = Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            StatTile(count = stats[2].first, label = stats[2].second, modifier = Modifier.weight(1f))
                            StatTile(count = stats[3].first, label = stats[3].second, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            StudyFooter()
        }
    }
}

@Composable
private fun HeroPaperSilhouettes(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        PaperSilhouette(
            rotation = -14f,
            alpha = 0.09f,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 18.dp, y = (-10).dp),
        )
        PaperSilhouette(
            rotation = 9f,
            alpha = 0.08f,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 24.dp, y = 12.dp),
        )
        PaperSilhouette(
            rotation = -8f,
            alpha = 0.07f,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-22).dp, y = 26.dp),
        )
        PaperSilhouette(
            rotation = 12f,
            alpha = 0.09f,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-24).dp, y = 24.dp),
        )
    }
}

@Composable
private fun PaperSilhouette(
    rotation: Float,
    alpha: Float,
    modifier: Modifier = Modifier,
    width: Dp = 110.dp,
    height: Dp = 142.dp,
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .rotate(rotation)
            .alpha(alpha)
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0xFFE9E5DB))
            .padding(horizontal = 12.dp, vertical = 34.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color(0xFF2A2833)),
                )
            }
        }
    }
}

@Composable
private fun SubjectBookCard(
    subject: Subject,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bookColor = remember(subject.colorHex) { parseHexColor(subject.colorHex) }
    val shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 10.dp, bottomEnd = 10.dp)

    Box(
        modifier = modifier
            .aspectRatio(3f / 4.25f)
            .graphicsLayer {
                rotationY = -8f
                rotationX = 2f
                cameraDistance = 12f * density
            }
            .shadow(elevation = 12.dp, shape = shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(bookColor)
            .border(1.dp, Color.Black.copy(alpha = 0.22f), shape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "افتح مادة ${subject.name}" }
            .testTag("subject_card_${subject.slug}"),
    ) {
        // Spine edge at start
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(11.dp)
                .fillMaxHeight()
                .background(Color.Black.copy(alpha = 0.26f)),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(Color.White.copy(alpha = 0.18f)),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 18.dp, end = 12.dp, top = 16.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = subject.short,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                thickness = 1.dp,
                color = Color.White.copy(alpha = 0.34f),
            )

            Text(
                text = subject.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "${subject.lectures.size} محاضرة",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.3f)),
                )
                Text(
                    text = "${subject.quiz.size} سؤال",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    count: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalStudyColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.line),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = colors.ink,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.ink3,
            )
        }
    }
}
