package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class StudyRepository(private val context: Context) {

    @Volatile
    private var cached: StudyCatalog? = null

    suspend fun loadCatalog(): StudyCatalog = withContext(Dispatchers.IO) {
        cached?.let { return@withContext it }

        val raw = context.assets.open("data/subjects.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val root = JSONObject(raw)
        val subjectsArr = root.getJSONArray("subjects")
        val subjects = buildList(subjectsArr.length()) {
            for (i in 0 until subjectsArr.length()) {
                add(parseSubject(subjectsArr.getJSONObject(i)))
            }
        }
        val totalsObj = root.getJSONObject("totals")
        val totals = StudyTotals(
            subjects = totalsObj.getInt("subjects"),
            lectures = totalsObj.getInt("lectures"),
            questions = totalsObj.getInt("questions"),
            videos = totalsObj.getInt("videos"),
        )
        StudyCatalog(subjects = subjects, totals = totals).also { cached = it }
    }

    /**
     * Copies a bundled PDF asset (e.g. "/pdf/services.pdf") into cacheDir/pdfs/
     * so PdfRenderer and FileProvider can access it as a real File.
     */
    suspend fun ensureCachedPdf(assetPath: String): File = withContext(Dispatchers.IO) {
        val clean = assetPath.trimStart('/')
        val fileName = clean.substringAfterLast('/')
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val target = File(dir, fileName)
        if (!target.exists() || target.length() == 0L) {
            context.assets.open(clean).use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                }
            }
        }
        target
    }

    private fun parseSubject(obj: JSONObject): Subject {
        val pagesObj = obj.getJSONObject("pages")
        val audioArr = obj.optJSONArray("audio")
        val audio = if (audioArr != null) {
            buildList(audioArr.length()) {
                for (i in 0 until audioArr.length()) {
                    val a = audioArr.getJSONObject(i)
                    add(
                        AudioPart(
                            label = a.getString("label"),
                            src = a.optString("src").takeIf { it.isNotBlank() },
                            dur = a.optString("dur").takeIf { it.isNotBlank() },
                        ),
                    )
                }
            }
        } else {
            emptyList()
        }

        val lecturesArr = obj.getJSONArray("lectures")
        val lectures = buildList(lecturesArr.length()) {
            for (i in 0 until lecturesArr.length()) {
                add(parseLecture(lecturesArr.getJSONObject(i)))
            }
        }

        val quiz = parseQuestions(obj.getJSONArray("quiz"))

        val filesArr = obj.optJSONArray("files")
        val files = if (filesArr != null) {
            buildList(filesArr.length()) {
                for (i in 0 until filesArr.length()) {
                    add(parseFile(filesArr.getJSONObject(i)))
                }
            }
        } else {
            emptyList()
        }

        return Subject(
            slug = obj.getString("slug"),
            name = obj.getString("name"),
            short = obj.getString("short"),
            emoji = obj.optString("emoji"),
            tagline = obj.optString("tagline"),
            blurb = obj.optString("blurb"),
            colorHex = obj.optString("color", "#6B5CFF"),
            icon = obj.optString("icon"),
            pdf = obj.getString("pdf"),
            summaryPdf = obj.optString("summaryPdf").takeIf { it.isNotBlank() },
            pages = PageCounts(
                full = pagesObj.optInt("full", 0),
                summary = pagesObj.optInt("summary", 0),
            ),
            audio = audio,
            lectures = lectures,
            quiz = quiz,
            files = files,
        )
    }

    private fun parseLecture(obj: JSONObject): Lecture {
        val pointsArr = obj.optJSONArray("points") ?: JSONArray()
        val points = buildList(pointsArr.length()) {
            for (i in 0 until pointsArr.length()) {
                add(pointsArr.getString(i))
            }
        }
        val videosArr = obj.optJSONArray("videos") ?: JSONArray()
        val videos = buildList(videosArr.length()) {
            for (i in 0 until videosArr.length()) {
                val v = videosArr.getJSONObject(i)
                add(
                    VideoLink(
                        title = v.getString("title"),
                        url = v.getString("url"),
                        channel = v.optString("channel"),
                        minutes = if (v.has("minutes") && !v.isNull("minutes")) v.getInt("minutes") else null,
                    ),
                )
            }
        }
        return Lecture(
            n = obj.getInt("n"),
            title = obj.getString("title"),
            topic = obj.optString("topic"),
            summary = obj.optString("summary"),
            points = points,
            videos = videos,
        )
    }

    private fun parseQuestions(arr: JSONArray): List<Question> = buildList(arr.length()) {
        for (i in 0 until arr.length()) {
            val q = arr.getJSONObject(i)
            val explain = if (q.has("explain") && !q.isNull("explain")) q.optString("explain") else null
            when (q.getString("type")) {
                "mcq" -> {
                    val optsArr = q.getJSONArray("options")
                    val opts = buildList(optsArr.length()) {
                        for (j in 0 until optsArr.length()) add(optsArr.getString(j))
                    }
                    add(
                        Question.Mcq(
                            q = q.getString("q"),
                            options = opts,
                            answer = q.getInt("answer"),
                            explain = explain,
                        ),
                    )
                }

                "tf" -> add(
                    Question.Tf(
                        q = q.getString("q"),
                        answer = q.getBoolean("answer"),
                        explain = explain,
                    ),
                )
            }
        }
    }

    private fun parseFile(obj: JSONObject): SubjectFile {
        val secArr = obj.optJSONArray("sections") ?: JSONArray()
        val sections = buildList(secArr.length()) {
            for (i in 0 until secArr.length()) {
                val s = secArr.getJSONObject(i)
                val bArr = s.optJSONArray("b") ?: JSONArray()
                val bullets = buildList(bArr.length()) {
                    for (j in 0 until bArr.length()) add(bArr.getString(j))
                }
                add(FileSection(h = s.optString("h"), b = bullets))
            }
        }
        val questionsArr = obj.optJSONArray("questions")
        return SubjectFile(
            id = obj.getString("id"),
            label = obj.optString("label"),
            kind = obj.optString("kind", "lecture"),
            title = obj.optString("title"),
            subtitle = obj.optString("subtitle"),
            sections = sections,
            useQuiz = obj.optBoolean("useQuiz", false),
            questions = questionsArr?.let { parseQuestions(it) },
        )
    }
}
