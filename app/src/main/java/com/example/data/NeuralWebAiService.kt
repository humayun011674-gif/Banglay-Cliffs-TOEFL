package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

/**
 * Generates structured Neural Web v2.2 BCS study chapters using Firebase AI Logic (Gemini).
 * Enforces strict JSON schema output, Bengali prose with English section headings,
 * Learner Anchor Profile personalization, and Mnemonic Register collision avoidance.
 */
class NeuralWebAiService {

    private val noteSchema = Schema.obj(
        properties = mapOf(
            "topicTitle" to Schema.string("Chapter title in natural Bengali (or English for English subjects)"),
            "importanceStars" to Schema.integer("Importance rating 1 to 5 for BCS/Bank/PSC"),
            "sharePercent" to Schema.string("Approximate share of subject marks, e.g. '~12%'"),
            "expectedMarks" to Schema.string("Expected marks per exam, e.g. '1–2 marks / BCS'"),
            "examsSeen" to Schema.array(Schema.string("Exam short tags like 'BCS 46', 'BB-AD'")),
            "buildsOn" to Schema.string("Prerequisite concept in Bengali"),
            "connectsTo" to Schema.string("Downstream links using arrows like '⇒'"),
            "studyTimeMinutes" to Schema.integer("Estimated study time in minutes (10 to 60)"),
            "dataAsOf" to Schema.string("Date stamp e.g. 'Dec 2026'"),
            "hookQuestion" to Schema.string("Curiosity-driving Hook Question in Bengali"),
            "storyTitle" to Schema.string("Short vivid story title in Bengali"),
            "storyBody" to Schema.string("Memorable 2–3 paragraph story/analogy in modern Bengali (চলিত ভাষা)"),
            "storyReconstructionNote" to Schema.string("Short English label on whether scene is everyday analogy or reconstructed historical scene"),
            "preTestItems" to Schema.array(
                Schema.obj(
                    mapOf(
                        "question" to Schema.string("Pre-test recall question in Bengali"),
                        "answerHint" to Schema.string("Concise answer reveal in Bengali")
                    )
                )
            ),
            "storyTerms" to Schema.array(
                Schema.obj(
                    mapOf(
                        "term" to Schema.string("Term highlighted in the story"),
                        "meaning" to Schema.string("Clear Bengali definition"),
                        "cue" to Schema.string("Short memory anchor cue")
                    )
                )
            ),
            "mapNodes" to Schema.array(
                Schema.obj(
                    mapOf(
                        "title" to Schema.string("Concise Big Picture Map node title"),
                        "detail" to Schema.string("1-line explanation in Bengali"),
                        "arrowToNext" to Schema.string("One of '→', '⇒', '⇢', '↔', '↻'")
                    )
                )
            ),
            "keyTerms" to Schema.array(
                Schema.obj(
                    mapOf(
                        "term" to Schema.string("Key term name"),
                        "definition" to Schema.string("Plain-Bengali definition"),
                        "provenance" to Schema.string("One of 'Class Note', 'Explanation', 'Exam Insight'")
                    )
                )
            ),
            "factCards" to Schema.array(
                Schema.obj(
                    mapOf(
                        "fact" to Schema.string("High-yield exam fact in Bengali"),
                        "whyItMatters" to Schema.string("Why this fact matters / mechanism in Bengali"),
                        "neuralRoutes" to Schema.array(Schema.string("1–2 retrieval connection routes")),
                        "provenance" to Schema.string("One of 'Class Note', 'Explanation', 'Exam Insight'"),
                        "verifyBeforeExam" to Schema.boolean("True if volatile statistic/office-holder")
                    )
                )
            ),
            "causeEffectChains" to Schema.array(
                Schema.obj(
                    mapOf(
                        "level" to Schema.string("L2 or L3"),
                        "title" to Schema.string("Chain title in Bengali"),
                        "steps" to Schema.array(Schema.string("Ordered causal steps in Bengali")),
                        "takeaway" to Schema.string("One-line synthesis takeaway in Bengali")
                    )
                )
            ),
            "neuralWebHubs" to Schema.array(
                Schema.obj(
                    mapOf(
                        "hub" to Schema.string("Shared hub anchor (year, place, person, or principle)"),
                        "links" to Schema.array(Schema.string("Connected cross-topic facts in Bengali"))
                    )
                )
            ),
            "bridgeList" to Schema.array(
                Schema.obj(
                    mapOf(
                        "relation" to Schema.string("Bridge relation with arrow e.g. 'X ↔ Y'"),
                        "note" to Schema.string("Why these connect in Bengali")
                    )
                )
            ),
            "mnemonics" to Schema.array(
                Schema.obj(
                    mapOf(
                        "toolType" to Schema.string("e.g. 'Logic Hook', 'Natural Sentence', 'Keyword', 'Year Ladder'"),
                        "device" to Schema.string("Practical, natural-meaning mnemonic phrase (never nonsense syllables)"),
                        "encodes" to Schema.string("What exact list or rule this device encodes"),
                        "decodeLines" to Schema.array(Schema.string("Clean 1-to-1 decode mapping lines")),
                        "score" to Schema.integer("Bellezza quality score 8 to 12")
                    )
                )
            ),
            "confusionBreakers" to Schema.array(
                Schema.obj(
                    mapOf(
                        "title" to Schema.string("Comparison title in Bengali"),
                        "leftHeader" to Schema.string("Concept A"),
                        "rightHeader" to Schema.string("Concept B"),
                        "rows" to Schema.array(
                            Schema.obj(
                                mapOf(
                                    "aspect" to Schema.string("Comparison dimension"),
                                    "leftValue" to Schema.string("Concept A value"),
                                    "rightValue" to Schema.string("Concept B value")
                                )
                            )
                        ),
                        "memoryHook" to Schema.string("1-line distinguishing hook in Bengali")
                    )
                )
            ),
            "examRadarItems" to Schema.array(
                Schema.obj(
                    mapOf(
                        "examFamily" to Schema.string("One of 'BCS', 'Bank', 'PSC', 'NTRCA'"),
                        "smartTag" to Schema.string("Short tag like '[BCS-46 · 2024]' or '[BB-AD · 2023]'"),
                        "question" to Schema.string("Exam-style question in Bengali (or English for English subjects)"),
                        "correctAnswer" to Schema.string("Exact correct answer"),
                        "whyCorrect" to Schema.string("Point 2: concise reason why it is right"),
                        "distractorTrap" to Schema.string("Point 3: common wrong-option trap examiners set"),
                        "nextVariant" to Schema.string("Point 4: likely next-exam twist")
                    )
                )
            ),
            "cadreInsight" to Schema.string("2–3 sentence civil service / administrative application insight in Bengali"),
            "retrievalWhyQuestions" to Schema.array(
                Schema.obj(
                    mapOf(
                        "prompt" to Schema.string("Why-question in Bengali"),
                        "answer" to Schema.string("Concise causal answer in Bengali")
                    )
                )
            ),
            "retrievalCuedItems" to Schema.array(
                Schema.obj(
                    mapOf(
                        "prompt" to Schema.string("Short recall cue like 'সাল/পরিভাষা → ?'"),
                        "answer" to Schema.string("Exact fact")
                    )
                )
            ),
            "retrievalMcqs" to Schema.array(
                Schema.obj(
                    mapOf(
                        "question" to Schema.string("Practice MCQ stem"),
                        "options" to Schema.array(Schema.string("Exactly 4 options")),
                        "correctIndex" to Schema.integer("0-based index of the correct option (0..3)"),
                        "explanation" to Schema.string("Short Bengali explanation"),
                        "smartTag" to Schema.string("Short tag like '[BCS-45 · 2023]' or '[Practice]'")
                    )
                )
            ),
            "retrievalReverseQuestions" to Schema.array(
                Schema.obj(
                    mapOf(
                        "prompt" to Schema.string("Reverse recall prompt given the answer"),
                        "answer" to Schema.string("What question or concept matches it")
                    )
                )
            ),
            "quickRevisionLines" to Schema.array(Schema.string("8–12 ultra-dense 1-line revision bullets in Bengali")),
            "topTraps" to Schema.array(Schema.string("3–5 classic exam traps in Bengali")),
            "sources" to Schema.array(Schema.string("Authoritative textbooks/references (NCTB, Banglapedia, Constitution, etc.)"))
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = noteSchema
                temperature = 0.45f
            }
        )
    }

    suspend fun generateStudyNote(
        subject: BcsSubjectBlueprint,
        topic: String,
        mode: NoteRunMode,
        pastedSourceNotes: String,
        sourceImage: Bitmap?,
        profile: UserProfile?,
        existingMnemonics: List<MnemonicRegisterEntry>
    ): StudyNote {
        val anchorBlock = if (profile != null) {
            """
            Learner Anchor Profile (weave familiar anchors subtly into Story & Analogies; never fabricate facts):
            - Exam Target: ${profile.examTarget} (${profile.daysLeft} days left)
            - Academic Background: ${profile.levelAndSubject}
            - Familiar Campus/Places: ${profile.campus}
            - Home District: ${profile.homeDistrict}
            - Strengths: ${profile.strengths}
            - Hobbies: ${profile.hobbies}
            - Avoid Anchors: ${profile.avoidAnchors}
            """.trimIndent()
        } else {
            "Learner Anchor Profile: Bangladesh BCS & Bank candidate (University of Dhaka graduate)."
        }

        val registerCollisionBlock = if (existingMnemonics.isNotEmpty()) {
            val summary = existingMnemonics.take(15).joinToString("\n") { "- ${it.device} (${it.topicTitle})" }
            "Existing Mnemonic Register (DO NOT reuse or collide with these devices):\n$summary"
        } else {
            "Existing Mnemonic Register: empty."
        }

        val sourceInstruction = when {
            pastedSourceNotes.isNotBlank() && sourceImage != null ->
                "User supplied BOTH pasted class notes AND a handwritten/book page photo. Preserve 100% of verified facts from both sources and tag them with provenance='Class Note'; tag your conceptual explanations as 'Explanation' and exam patterns as 'Exam Insight'."
            pastedSourceNotes.isNotBlank() ->
                "User supplied class notes below. Preserve 100% of their facts with provenance='Class Note'; add clear conceptual explanations ('Explanation') and BCS exam insights ('Exam Insight').\n--- USER CLASS NOTES ---\n${pastedSourceNotes.take(6000)}\n--- END NOTES ---"
            sourceImage != null ->
                "User attached a photo of study notes / textbook page. Extract and preserve 100% of its key facts with provenance='Class Note' and organize them into this Neural Web chapter."
            else ->
                "Generate from authoritative Bangladesh BCS & NCTB / Banglapedia / Constitutional knowledge."
        }

        val modeDirective = when (mode) {
            NoteRunMode.TOPIC_FROM_SCRATCH ->
                "Mode: Topic from Scratch — produce a full, comprehensive Neural Web v2.2 chapter with 3 pre-test items, vivid story, 5-node arrow map, 4–6 fact cards, L3 cause-effect chain, 2–3 mnemonics, 1–2 confusion breakers, 4 exam radar items across BCS/Bank/PSC, 4 practice MCQs, and 8–10 quick revision lines."
            NoteRunMode.FULL_CHAPTER ->
                "Mode: Full Chapter (100% Source Preservation) — preserve every single fact, date, name, and formula from the user's pasted notes or photo without dropping details, enriching with Neural Web routes, mnemonics, confusion breakers, and exam radar."
            NoteRunMode.QUICK_REVISION ->
                "Mode: Quick Revision — keep Story concise (1 short paragraph), prioritize a crystal-clear 5-node Big Picture Map, crisp Fact Cards, high-yield Confusion Breaker, 10–12 Quick Revision lines, Top Traps, and 3 fast Retrieval MCQs."
            NoteRunMode.MNEMONIC_LAB ->
                "Mode: Mnemonic Lab — focus heavily on 4–5 high-craft mnemonics (Bellezza score 10–12/12) using natural-meaning Bengali sentences, Logic Hooks, Name Decoders, and Year Ladders (zero random nonsense syllables), plus clear decode lines and Retrieval checks."
            NoteRunMode.EXAM_RADAR ->
                "Mode: Exam Radar — emphasize 5–6 multi-exam items (BCS, Bank, PSC, NTRCA) with smart short tags like '[BCS-46 · 2024]', 4-point analysis (answer, why right, distractor trap, next variant), Confusion Breakers, and 5 exam-grade MCQs."
        }

        val prompt = """
            You are the Neural Web BCS Study Note Generator (v2.2 + Addenda A1–A4) for Bangladesh Civil Service (50th/51st BCS Preliminary), Bangladesh Bank AD, PSC Non-Cadre, and NTRCA exams.

            SUBJECT: ${subject.nameEn} (${subject.nameBn}) — 50th BCS Weight: ${subject.marks50thBcs} marks
            SUBJECT BLUEPRINT: ${subject.blueprintDirective}
            TOPIC: $topic
            $modeDirective

            STRICT QUALITY & LANGUAGE RULES:
            1. Write all explanatory prose, facts, questions, and insights in natural, crisp modern Bengali (চলিত ভাষা). For English Language or English Literature topics, keep English grammar examples, literary titles, and short quotations in English while explaining in Bengali.
            2. Keep enum/tag labels in English (`Class Note`, `Explanation`, `Exam Insight`, `BCS`, `Bank`, `PSC`, `NTRCA`, `L2`, `L3`, smart tags like `[BCS-46 · 2024]`).
            3. Practical Mnemonics (Addendum A2): Every mnemonic MUST be naturally meaningful, vivid, and easy to decode (Logic Hook, Name Decoder, Natural Sentence, Year Ladder). NEVER generate forced gibberish acronym strings.
            4. Exam Radar (Addendum A4): Always supply 4-point analysis (`correctAnswer`, `whyCorrect`, `distractorTrap`, `nextVariant`) and concise smart tags.
            5. Retrieval MCQs MUST each have exactly 4 distinct options and a valid `correctIndex` (0..3).
            6. Mark volatile current affairs/statistics/office-holders with `verifyBeforeExam = true`.
            7. Never fabricate real exam question numbers if unsure — use `[BCS Pattern]` or `[Practice]` when writing a newly modeled variant.

            $anchorBlock

            $registerCollisionBlock

            $sourceInstruction
        """.trimIndent()

        val scaledBitmap = sourceImage?.let { downscaleBitmap(it, maxDimension = 1280) }

        val responseText = withTimeout(60_000L) {
            val response = if (scaledBitmap != null) {
                model.generateContent(
                    content {
                        image(scaledBitmap)
                        text(prompt)
                    }
                )
            } else {
                model.generateContent(prompt)
            }
            response.text?.trim()
                ?: throw IllegalStateException("Gemini returned an empty response. Please try again.")
        }

        return parseNoteJson(
            rawJson = responseText,
            subjectId = subject.id,
            fallbackTopic = topic,
            mode = mode
        )
    }

    private fun downscaleBitmap(source: Bitmap, maxDimension: Int): Bitmap {
        val maxSide = maxOf(source.width, source.height)
        if (maxSide <= maxDimension) return source
        val ratio = maxDimension.toFloat() / maxSide.toFloat()
        val targetW = (source.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (source.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }

    private fun parseNoteJson(
        rawJson: String,
        subjectId: String,
        fallbackTopic: String,
        mode: NoteRunMode
    ): StudyNote {
        val obj = try {
            JSONObject(rawJson)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e("NeuralWebAiService", "JSON parse failed: ${e.message}")
            throw IllegalStateException("AI response could not be parsed as a structured chapter. Please retry.", e)
        }

        fun JSONObject.str(key: String, def: String = ""): String =
            if (has(key) && !isNull(key)) optString(key, def).trim() else def

        fun JSONObject.intVal(key: String, def: Int): Int =
            if (has(key) && !isNull(key)) optInt(key, def) else def

        fun JSONArray?.toStrList(): List<String> {
            if (this == null) return emptyList()
            return (0 until length()).mapNotNull { idx ->
                optString(idx, "").trim().takeIf { it.isNotEmpty() }
            }
        }

        fun <T> JSONArray?.mapObjects(transform: (JSONObject) -> T): List<T> {
            if (this == null) return emptyList()
            val out = mutableListOf<T>()
            for (i in 0 until length()) {
                optJSONObject(i)?.let { out.add(transform(it)) }
            }
            return out
        }

        val mcqs = obj.optJSONArray("retrievalMcqs").mapObjects { m ->
            val opts = m.optJSONArray("options").toStrList().take(4)
            val paddedOpts = if (opts.size >= 2) opts else listOf("Option A", "Option B", "Option C", "Option D")
            RetrievalMcq(
                question = m.str("question"),
                options = paddedOpts,
                correctIndex = m.intVal("correctIndex", 0).coerceIn(0, paddedOpts.lastIndex),
                explanation = m.str("explanation"),
                smartTag = m.str("smartTag", "[Practice]")
            )
        }.filter { it.question.isNotBlank() }

        return StudyNote(
            subjectId = subjectId,
            topicTitle = obj.str("topicTitle", fallbackTopic).ifEmpty { fallbackTopic },
            mode = mode.code,
            importanceStars = obj.intVal("importanceStars", 4).coerceIn(1, 5),
            sharePercent = obj.str("sharePercent", "~10%"),
            expectedMarks = obj.str("expectedMarks", "1–2 marks / BCS"),
            examsSeen = obj.optJSONArray("examsSeen").toStrList().take(12),
            buildsOn = obj.str("buildsOn"),
            connectsTo = obj.str("connectsTo"),
            studyTimeMinutes = obj.intVal("studyTimeMinutes", 25).coerceIn(5, 240),
            dataAsOf = obj.str("dataAsOf", "Dec 2026").ifEmpty { "Dec 2026" },
            hookQuestion = obj.str("hookQuestion"),
            storyTitle = obj.str("storyTitle"),
            storyBody = obj.str("storyBody"),
            storyReconstructionNote = obj.str("storyReconstructionNote"),
            preTestItems = obj.optJSONArray("preTestItems").mapObjects { m ->
                PreTestItem(m.str("question"), m.str("answerHint"))
            }.filter { it.question.isNotBlank() }.take(6),
            storyTerms = obj.optJSONArray("storyTerms").mapObjects { m ->
                StoryTerm(m.str("term"), m.str("meaning"), m.str("cue"))
            }.filter { it.term.isNotBlank() }.take(12),
            mapNodes = obj.optJSONArray("mapNodes").mapObjects { m ->
                MapNode(m.str("title"), m.str("detail"), m.str("arrowToNext", "⇒"))
            }.filter { it.title.isNotBlank() }.take(12),
            keyTerms = obj.optJSONArray("keyTerms").mapObjects { m ->
                KeyTerm(m.str("term"), m.str("definition"), m.str("provenance", "Explanation"))
            }.filter { it.term.isNotBlank() }.take(20),
            factCards = obj.optJSONArray("factCards").mapObjects { m ->
                FactCard(
                    fact = m.str("fact"),
                    whyItMatters = m.str("whyItMatters"),
                    neuralRoutes = m.optJSONArray("neuralRoutes").toStrList().take(5),
                    provenance = m.str("provenance", "Explanation"),
                    verifyBeforeExam = m.optBoolean("verifyBeforeExam", false)
                )
            }.filter { it.fact.isNotBlank() }.take(20),
            causeEffectChains = obj.optJSONArray("causeEffectChains").mapObjects { m ->
                CauseEffectChain(
                    level = m.str("level", "L3"),
                    title = m.str("title"),
                    steps = m.optJSONArray("steps").toStrList().take(8),
                    takeaway = m.str("takeaway")
                )
            }.filter { it.title.isNotBlank() || it.steps.isNotEmpty() }.take(10),
            neuralWebHubs = obj.optJSONArray("neuralWebHubs").mapObjects { m ->
                NeuralWebHub(m.str("hub"), m.optJSONArray("links").toStrList().take(8))
            }.filter { it.hub.isNotBlank() }.take(12),
            bridgeList = obj.optJSONArray("bridgeList").mapObjects { m ->
                BridgeItem(m.str("relation"), m.str("note"))
            }.filter { it.relation.isNotBlank() }.take(15),
            mnemonics = obj.optJSONArray("mnemonics").mapObjects { m ->
                MnemonicCard(
                    toolType = m.str("toolType", "Logic Hook"),
                    device = m.str("device"),
                    encodes = m.str("encodes"),
                    decodeLines = m.optJSONArray("decodeLines").toStrList().take(10),
                    score = m.intVal("score", 10).coerceIn(0, 12)
                )
            }.filter { it.device.isNotBlank() }.take(12),
            confusionBreakers = obj.optJSONArray("confusionBreakers").mapObjects { m ->
                ConfusionBreaker(
                    title = m.str("title"),
                    leftHeader = m.str("leftHeader"),
                    rightHeader = m.str("rightHeader"),
                    rows = m.optJSONArray("rows").mapObjects { r ->
                        ConfusionRow(r.str("aspect"), r.str("leftValue"), r.str("rightValue"))
                    }.take(8),
                    memoryHook = m.str("memoryHook")
                )
            }.filter { it.title.isNotBlank() }.take(10),
            examRadarItems = obj.optJSONArray("examRadarItems").mapObjects { m ->
                ExamRadarItem(
                    examFamily = m.str("examFamily", "BCS"),
                    smartTag = m.str("smartTag", "[BCS Pattern]"),
                    question = m.str("question"),
                    correctAnswer = m.str("correctAnswer"),
                    whyCorrect = m.str("whyCorrect"),
                    distractorTrap = m.str("distractorTrap"),
                    nextVariant = m.str("nextVariant")
                )
            }.filter { it.question.isNotBlank() }.take(25),
            cadreInsight = obj.str("cadreInsight"),
            retrievalWhyQuestions = obj.optJSONArray("retrievalWhyQuestions").mapObjects { m ->
                QaItem(m.str("prompt"), m.str("answer"))
            }.filter { it.prompt.isNotBlank() }.take(10),
            retrievalCuedItems = obj.optJSONArray("retrievalCuedItems").mapObjects { m ->
                QaItem(m.str("prompt"), m.str("answer"))
            }.filter { it.prompt.isNotBlank() }.take(12),
            retrievalMcqs = mcqs.take(15),
            retrievalReverseQuestions = obj.optJSONArray("retrievalReverseQuestions").mapObjects { m ->
                QaItem(m.str("prompt"), m.str("answer"))
            }.filter { it.prompt.isNotBlank() }.take(8),
            quickRevisionLines = obj.optJSONArray("quickRevisionLines").toStrList().take(20),
            topTraps = obj.optJSONArray("topTraps").toStrList().take(8),
            sources = obj.optJSONArray("sources").toStrList().take(20)
        )
    }
}
