package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Question
import com.example.ui.theme.LocalStudyColors
import kotlin.math.roundToInt

private val ARABIC_LETTERS = listOf("أ", "ب", "ج", "د", "هـ")

@Composable
fun QuizSection(
    questions: List<Question>,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = LocalStudyColors.current
    if (questions.isEmpty()) return

    var order by remember(questions) { mutableStateOf(questions.indices.toList()) }
    var index by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var checked by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }

    fun restart() {
        order = questions.indices.shuffled()
        index = 0
        picked = null
        checked = false
        score = 0
        done = false
    }

    fun check(choice: Int, q: Question) {
        if (checked) return
        picked = choice
        checked = true
        val isCorrect = when (q) {
            is Question.Mcq -> choice == q.answer
            is Question.Tf -> (choice == 0) == q.answer
        }
        if (isCorrect) score += 1
    }

    fun next() {
        if (index + 1 >= questions.size) {
            done = true
        } else {
            index += 1
            picked = null
            checked = false
        }
    }

    if (done) {
        val pct = ((score.toFloat() / questions.size.toFloat()) * 100f).roundToInt()
        val animatedSweep by animateFloatAsState(
            targetValue = (pct / 100f) * 360f,
            animationSpec = tween(durationMillis = 650),
            label = "score_ring_sweep",
        )
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.line),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier.size(132.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(132.dp)) {
                        drawArc(
                            color = Color(0x2E787896),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx()),
                        )
                        drawArc(
                            color = accentColor,
                            startAngle = -90f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = colors.ink,
                    )
                }

                Text(
                    text = "$score من ${questions.size}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.ink,
                )

                Text(
                    text = when {
                        pct >= 80 -> stringResource(R.string.quiz_res_high)
                        pct >= 50 -> stringResource(R.string.quiz_res_mid)
                        else -> stringResource(R.string.quiz_res_low)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink3,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { restart() },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("quiz_retry_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.quiz_retry),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }
            }
        }
        return
    }

    val currentQ = questions[order[index]]
    val progressFraction = (index + if (checked) 1 else 0).toFloat() / questions.size.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(250),
        label = "quiz_progress",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "سؤال ${index + 1} من ${questions.size} · النتيجة $score",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.ink3,
            )
            OutlinedButton(
                onClick = { restart() },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("quiz_restart_button"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.lineStrong),
            ) {
                Text(
                    text = stringResource(R.string.quiz_restart),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink2,
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(colors.line),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(accentColor),
            )
        }

        AnimatedContent(
            targetState = index to currentQ,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically { it / 16 }) togetherWith fadeOut(tween(150))
            },
            label = "question_card",
        ) { (_, q) ->
            val options = when (q) {
                is Question.Mcq -> q.options
                is Question.Tf -> listOf(stringResource(R.string.quiz_true), stringResource(R.string.quiz_false))
            }
            val correctIndex = when (q) {
                is Question.Mcq -> q.answer
                is Question.Tf -> if (q.answer) 0 else 1
            }
            val isCorrect = picked == correctIndex

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.line),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accentColor)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = stringResource(if (q is Question.Mcq) R.string.quiz_mcq else R.string.quiz_tf),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                    }

                    Text(
                        text = q.q,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp,
                            lineHeight = 29.sp,
                        ),
                        color = colors.ink,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        options.forEachIndexed { optIdx, optText ->
                            val state = when {
                                !checked -> "idle"
                                optIdx == correctIndex -> "correct"
                                optIdx == picked -> "wrong"
                                else -> "idle"
                            }
                            val bg = when (state) {
                                "correct" -> colors.okBg
                                "wrong" -> colors.badBg
                                else -> colors.surface2
                            }
                            val border = when (state) {
                                "correct" -> colors.ok
                                "wrong" -> colors.red
                                else -> colors.line
                            }
                            val keyBg = when (state) {
                                "correct" -> colors.ok
                                "wrong" -> colors.red
                                else -> colors.line
                            }
                            val keyInk = if (state == "idle") colors.ink else Color.White
                            val keyLabel = when (q) {
                                is Question.Mcq -> ARABIC_LETTERS.getOrElse(optIdx) { "${optIdx + 1}" }
                                is Question.Tf -> if (optIdx == 0) "✓" else "✗"
                            }

                            Surface(
                                onClick = { check(optIdx, q) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("quiz_option_$optIdx"),
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                border = BorderStroke(1.dp, border),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(keyBg),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = keyLabel,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = keyInk,
                                        )
                                    }
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                        ),
                                        color = colors.ink,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = checked) {
                        Column(
                            modifier = Modifier.padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            val correctPrefix = stringResource(R.string.quiz_correct_prefix)
                            val wrongPrefix = stringResource(R.string.quiz_wrong_prefix)
                            val fallbackExplain = stringResource(R.string.quiz_no_explain)
                            val answerText = when (q) {
                                is Question.Mcq -> "${q.options.getOrElse(q.answer) { "" }} — "
                                is Question.Tf -> "${stringResource(if (q.answer) R.string.quiz_true else R.string.quiz_false)} — "
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = colors.surface2,
                                border = BorderStroke(1.dp, colors.line),
                            ) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isCorrect) Color(0xFF0B8A3E) else Color(0xFFD70015),
                                            ),
                                        ) {
                                            append(if (isCorrect) correctPrefix else wrongPrefix)
                                        }
                                        if (!isCorrect) append(answerText)
                                        append(q.explain?.takeIf { it.isNotBlank() } ?: fallbackExplain)
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.ink2,
                                    modifier = Modifier.padding(14.dp),
                                )
                            }

                            Button(
                                onClick = { next() },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("quiz_next_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Text(
                                    text = stringResource(
                                        if (index + 1 >= questions.size) R.string.quiz_show_result else R.string.quiz_next,
                                    ),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuestionAnswerItem(
    number: Int,
    question: Question,
) {
    val colors = LocalStudyColors.current
    val answerText = when (question) {
        is Question.Mcq -> {
            val letter = ARABIC_LETTERS.getOrElse(question.answer) { "${question.answer + 1}" }
            "$letter — ${question.options.getOrElse(question.answer) { "" }}"
        }

        is Question.Tf -> stringResource(if (question.answer) R.string.quiz_true else R.string.quiz_false)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = "$number. ${question.q}",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            ),
            color = colors.ink,
        )
        Text(
            text = "الإجابة: $answerText",
            style = MaterialTheme.typography.labelLarge,
            color = colors.ok,
        )
        question.explain?.takeIf { it.isNotBlank() }?.let { explain ->
            Text(
                text = explain,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp, lineHeight = 22.sp),
                color = colors.ink3,
            )
        }
    }
}
