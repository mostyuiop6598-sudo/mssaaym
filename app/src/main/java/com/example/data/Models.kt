package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class VideoLink(
    val title: String,
    val url: String,
    val channel: String,
    val minutes: Int? = null,
)

@Immutable
data class Lecture(
    val n: Int,
    val title: String,
    val topic: String,
    val summary: String,
    val points: List<String>,
    val videos: List<VideoLink>,
)

@Immutable
sealed class Question {
    abstract val q: String
    abstract val explain: String?

    @Immutable
    data class Mcq(
        override val q: String,
        val options: List<String>,
        val answer: Int,
        override val explain: String? = null,
    ) : Question()

    @Immutable
    data class Tf(
        override val q: String,
        val answer: Boolean,
        override val explain: String? = null,
    ) : Question()
}

@Immutable
data class FileSection(
    val h: String,
    val b: List<String>,
)

@Immutable
data class SubjectFile(
    val id: String,
    val label: String,
    val kind: String, // "book" | "lecture" | "bank"
    val title: String,
    val subtitle: String,
    val sections: List<FileSection>,
    val useQuiz: Boolean = false,
    val questions: List<Question>? = null,
)

@Immutable
data class AudioPart(
    val label: String,
    val src: String? = null,
    val dur: String? = null,
)

@Immutable
data class PageCounts(
    val full: Int,
    val summary: Int,
)

@Immutable
data class Subject(
    val slug: String,
    val name: String,
    val short: String,
    val emoji: String,
    val tagline: String,
    val blurb: String,
    val colorHex: String,
    val icon: String,
    val pdf: String,
    val summaryPdf: String?,
    val pages: PageCounts,
    val audio: List<AudioPart>,
    val lectures: List<Lecture>,
    val quiz: List<Question>,
    val files: List<SubjectFile>,
)

@Immutable
data class StudyTotals(
    val subjects: Int,
    val lectures: Int,
    val questions: Int,
    val videos: Int,
)

@Immutable
data class StudyCatalog(
    val subjects: List<Subject>,
    val totals: StudyTotals,
)
