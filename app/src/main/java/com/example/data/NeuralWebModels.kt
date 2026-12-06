package com.example.data

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
@Immutable
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val examTarget: String = "51st BCS Preliminary",
    val daysLeft: Int = 90,
    val levelAndSubject: String = "Honours Graduate, University of Dhaka",
    val campus: String = "Curzon Hall, TSC, Central Library, DU",
    val homeDistrict: String = "Dhaka",
    val strengths: String = "Analytical reasoning, causal timelines, everyday science",
    val hobbies: String = "Cricket, Bengali literature, tea-stall adda",
    val avoidAnchors: String = "None",
    val starterSeeded: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(ownerUid: String): Map<String, Any> = mapOf(
        "userId" to ownerUid,
        "examTarget" to examTarget.trim().ifEmpty { "51st BCS Preliminary" }.take(120),
        "daysLeft" to daysLeft.coerceIn(1, 730),
        "levelAndSubject" to levelAndSubject.trim().take(200),
        "campus" to campus.trim().take(240),
        "homeDistrict" to homeDistrict.trim().take(160),
        "strengths" to strengths.trim().take(400),
        "hobbies" to hobbies.trim().take(240),
        "avoidAnchors" to avoidAnchors.trim().take(240),
        "starterSeeded" to starterSeeded,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "examTarget" to examTarget.trim().ifEmpty { "51st BCS Preliminary" }.take(120),
        "daysLeft" to daysLeft.coerceIn(1, 730),
        "levelAndSubject" to levelAndSubject.trim().take(200),
        "campus" to campus.trim().take(240),
        "homeDistrict" to homeDistrict.trim().take(160),
        "strengths" to strengths.trim().take(400),
        "hobbies" to hobbies.trim().take(240),
        "avoidAnchors" to avoidAnchors.trim().take(240),
        "starterSeeded" to starterSeeded,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Immutable
data class PreTestItem(
    val question: String = "",
    val answerHint: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "question" to question.take(400),
        "answerHint" to answerHint.take(400)
    )
}

@Immutable
data class StoryTerm(
    val term: String = "",
    val meaning: String = "",
    val cue: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "term" to term.take(120),
        "meaning" to meaning.take(300),
        "cue" to cue.take(160)
    )
}

@Immutable
data class MapNode(
    val title: String = "",
    val detail: String = "",
    val arrowToNext: String = "⇒"
) {
    fun toMap(): Map<String, Any> = mapOf(
        "title" to title.take(120),
        "detail" to detail.take(240),
        "arrowToNext" to arrowToNext.take(8)
    )
}

@Immutable
data class KeyTerm(
    val term: String = "",
    val definition: String = "",
    val provenance: String = "Explanation"
) {
    fun toMap(): Map<String, Any> = mapOf(
        "term" to term.take(120),
        "definition" to definition.take(360),
        "provenance" to provenance.take(40)
    )
}

@Immutable
data class FactCard(
    val fact: String = "",
    val whyItMatters: String = "",
    val neuralRoutes: List<String> = emptyList(),
    val provenance: String = "Explanation",
    val verifyBeforeExam: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "fact" to fact.take(360),
        "whyItMatters" to whyItMatters.take(450),
        "neuralRoutes" to neuralRoutes.take(5).map { it.take(240) },
        "provenance" to provenance.take(40),
        "verifyBeforeExam" to verifyBeforeExam
    )
}

@Immutable
data class CauseEffectChain(
    val level: String = "L3",
    val title: String = "",
    val steps: List<String> = emptyList(),
    val takeaway: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "level" to level.take(10),
        "title" to title.take(160),
        "steps" to steps.take(8).map { it.take(240) },
        "takeaway" to takeaway.take(300)
    )
}

@Immutable
data class NeuralWebHub(
    val hub: String = "",
    val links: List<String> = emptyList()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "hub" to hub.take(120),
        "links" to links.take(8).map { it.take(220) }
    )
}

@Immutable
data class BridgeItem(
    val relation: String = "",
    val note: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "relation" to relation.take(160),
        "note" to note.take(280)
    )
}

@Immutable
data class MnemonicCard(
    val toolType: String = "Story / Keyword",
    val device: String = "",
    val encodes: String = "",
    val decodeLines: List<String> = emptyList(),
    val score: Int = 10
) {
    fun toMap(): Map<String, Any> = mapOf(
        "toolType" to toolType.take(60),
        "device" to device.take(200),
        "encodes" to encodes.take(360),
        "decodeLines" to decodeLines.take(10).map { it.take(200) },
        "score" to score.coerceIn(0, 12)
    )
}

@Immutable
data class ConfusionRow(
    val aspect: String = "",
    val leftValue: String = "",
    val rightValue: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "aspect" to aspect.take(100),
        "leftValue" to leftValue.take(220),
        "rightValue" to rightValue.take(220)
    )
}

@Immutable
data class ConfusionBreaker(
    val title: String = "",
    val leftHeader: String = "",
    val rightHeader: String = "",
    val rows: List<ConfusionRow> = emptyList(),
    val memoryHook: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "title" to title.take(160),
        "leftHeader" to leftHeader.take(80),
        "rightHeader" to rightHeader.take(80),
        "rows" to rows.take(8).map { it.toMap() },
        "memoryHook" to memoryHook.take(240)
    )
}

@Immutable
data class ExamRadarItem(
    val examFamily: String = "BCS",
    val smartTag: String = "[BCS-46 · 2024]",
    val question: String = "",
    val correctAnswer: String = "",
    val whyCorrect: String = "",
    val distractorTrap: String = "",
    val nextVariant: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "examFamily" to examFamily.take(30),
        "smartTag" to smartTag.take(50),
        "question" to question.take(400),
        "correctAnswer" to correctAnswer.take(240),
        "whyCorrect" to whyCorrect.take(360),
        "distractorTrap" to distractorTrap.take(360),
        "nextVariant" to nextVariant.take(300)
    )
}

@Immutable
data class QaItem(
    val prompt: String = "",
    val answer: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "prompt" to prompt.take(360),
        "answer" to answer.take(420)
    )
}

@Immutable
data class RetrievalMcq(
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanation: String = "",
    val smartTag: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "question" to question.take(400),
        "options" to options.take(4).map { it.take(200) },
        "correctIndex" to correctIndex.coerceIn(0, 3),
        "explanation" to explanation.take(420),
        "smartTag" to smartTag.take(50)
    )
}

@Keep
@IgnoreExtraProperties
@Immutable
data class StudyNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectId: String = "bangladesh_affairs",
    val topicTitle: String = "",
    val mode: String = NoteRunMode.TOPIC_FROM_SCRATCH.code,
    val importanceStars: Int = 4,
    val sharePercent: String = "~12%",
    val expectedMarks: String = "1–2 marks / BCS",
    val examsSeen: List<String> = emptyList(),
    val buildsOn: String = "",
    val connectsTo: String = "",
    val studyTimeMinutes: Int = 25,
    val dataAsOf: String = "Dec 2026",
    val hookQuestion: String = "",
    val storyTitle: String = "",
    val storyBody: String = "",
    val storyReconstructionNote: String = "",
    val preTestItems: List<PreTestItem> = emptyList(),
    val storyTerms: List<StoryTerm> = emptyList(),
    val mapNodes: List<MapNode> = emptyList(),
    val keyTerms: List<KeyTerm> = emptyList(),
    val factCards: List<FactCard> = emptyList(),
    val causeEffectChains: List<CauseEffectChain> = emptyList(),
    val neuralWebHubs: List<NeuralWebHub> = emptyList(),
    val bridgeList: List<BridgeItem> = emptyList(),
    val mnemonics: List<MnemonicCard> = emptyList(),
    val confusionBreakers: List<ConfusionBreaker> = emptyList(),
    val examRadarItems: List<ExamRadarItem> = emptyList(),
    val cadreInsight: String = "",
    val retrievalWhyQuestions: List<QaItem> = emptyList(),
    val retrievalCuedItems: List<QaItem> = emptyList(),
    val retrievalMcqs: List<RetrievalMcq> = emptyList(),
    val retrievalReverseQuestions: List<QaItem> = emptyList(),
    val quickRevisionLines: List<String> = emptyList(),
    val topTraps: List<String> = emptyList(),
    val sources: List<String> = emptyList(),
    val reviewCount: Int = 0,
    val nextReviewEpochMs: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(ownerUid: String): Map<String, Any> {
        val validMode = NoteRunMode.fromCode(mode).code
        return mapOf(
            "userId" to ownerUid,
            "subjectId" to subjectId.trim().ifEmpty { "bangladesh_affairs" }.take(40),
            "topicTitle" to topicTitle.trim().ifEmpty { "Untitled BCS Topic" }.take(200),
            "mode" to validMode,
            "importanceStars" to importanceStars.coerceIn(1, 5),
            "sharePercent" to sharePercent.take(30),
            "expectedMarks" to expectedMarks.take(80),
            "examsSeen" to examsSeen.take(12).map { it.take(40) },
            "buildsOn" to buildsOn.take(240),
            "connectsTo" to connectsTo.take(360),
            "studyTimeMinutes" to studyTimeMinutes.coerceIn(5, 240),
            "dataAsOf" to dataAsOf.trim().ifEmpty { "Dec 2026" }.take(40),
            "hookQuestion" to hookQuestion.take(600),
            "storyTitle" to storyTitle.take(160),
            "storyBody" to storyBody.take(4000),
            "storyReconstructionNote" to storyReconstructionNote.take(240),
            "preTestItems" to preTestItems.take(6).map { it.toMap() },
            "storyTerms" to storyTerms.take(12).map { it.toMap() },
            "mapNodes" to mapNodes.take(12).map { it.toMap() },
            "keyTerms" to keyTerms.take(20).map { it.toMap() },
            "factCards" to factCards.take(20).map { it.toMap() },
            "causeEffectChains" to causeEffectChains.take(10).map { it.toMap() },
            "neuralWebHubs" to neuralWebHubs.take(12).map { it.toMap() },
            "bridgeList" to bridgeList.take(15).map { it.toMap() },
            "mnemonics" to mnemonics.take(12).map { it.toMap() },
            "confusionBreakers" to confusionBreakers.take(10).map { it.toMap() },
            "examRadarItems" to examRadarItems.take(25).map { it.toMap() },
            "cadreInsight" to cadreInsight.take(2500),
            "retrievalWhyQuestions" to retrievalWhyQuestions.take(10).map { it.toMap() },
            "retrievalCuedItems" to retrievalCuedItems.take(12).map { it.toMap() },
            "retrievalMcqs" to retrievalMcqs.take(15).map { it.toMap() },
            "retrievalReverseQuestions" to retrievalReverseQuestions.take(8).map { it.toMap() },
            "quickRevisionLines" to quickRevisionLines.take(20).map { it.take(320) },
            "topTraps" to topTraps.take(8).map { it.take(280) },
            "sources" to sources.take(20).map { it.take(240) },
            "reviewCount" to reviewCount.coerceIn(0, 50),
            "nextReviewEpochMs" to nextReviewEpochMs.coerceAtLeast(0L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
@Immutable
data class ErrorLogEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val noteId: String = "",
    val subjectId: String = "bangladesh_affairs",
    val topicTitle: String = "",
    val question: String = "",
    val correctAnswer: String = "",
    val explanation: String = "",
    val reasonCode: String = ErrorReasonCode.N.code,
    val consecutiveCorrect: Int = 0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(ownerUid: String): Map<String, Any> = mapOf(
        "userId" to ownerUid,
        "noteId" to noteId.trim().ifEmpty { "general" }.take(128),
        "subjectId" to subjectId.trim().ifEmpty { "bangladesh_affairs" }.take(40),
        "topicTitle" to topicTitle.trim().ifEmpty { "Study Topic" }.take(200),
        "question" to question.trim().ifEmpty { "Question" }.take(1000),
        "correctAnswer" to correctAnswer.trim().ifEmpty { "Answer" }.take(400),
        "explanation" to explanation.trim().take(1000),
        "reasonCode" to ErrorReasonCode.fromCode(reasonCode).code,
        "consecutiveCorrect" to consecutiveCorrect.coerceIn(0, 10),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
@Immutable
data class MnemonicRegisterEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val noteId: String = "",
    val subjectId: String = "bangladesh_affairs",
    val topicTitle: String = "",
    val device: String = "",
    val encodes: String = "",
    val score: Int = 10,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(ownerUid: String): Map<String, Any> = mapOf(
        "userId" to ownerUid,
        "noteId" to noteId.trim().ifEmpty { "general" }.take(128),
        "subjectId" to subjectId.trim().ifEmpty { "bangladesh_affairs" }.take(40),
        "topicTitle" to topicTitle.trim().ifEmpty { "Study Topic" }.take(200),
        "device" to device.trim().ifEmpty { "Mnemonic" }.take(200),
        "encodes" to encodes.trim().ifEmpty { "Concept" }.take(500),
        "score" to score.coerceIn(0, 12),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

// --- Safe Firestore Snapshot Parsers ---

private fun Any?.asString(default: String = ""): String = this as? String ?: default
private fun Any?.asInt(default: Int = 0): Int = (this as? Number)?.toInt() ?: default
private fun Any?.asLong(default: Long = 0L): Long = (this as? Number)?.toLong() ?: default
private fun Any?.asBool(default: Boolean = false): Boolean = this as? Boolean ?: default

private fun Any?.asStringList(): List<String> =
    (this as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

@Suppress("UNCHECKED_CAST")
private fun Any?.asMapList(): List<Map<String, Any?>> =
    (this as? List<*>)?.mapNotNull { it as? Map<String, Any?> } ?: emptyList()

fun DocumentSnapshot.toUserProfileOrNull(): UserProfile? {
    val data = getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
    return UserProfile(
        id = id,
        userId = data["userId"].asString(id),
        examTarget = data["examTarget"].asString("51st BCS Preliminary"),
        daysLeft = data["daysLeft"].asInt(90),
        levelAndSubject = data["levelAndSubject"].asString(),
        campus = data["campus"].asString(),
        homeDistrict = data["homeDistrict"].asString(),
        strengths = data["strengths"].asString(),
        hobbies = data["hobbies"].asString(),
        avoidAnchors = data["avoidAnchors"].asString(),
        starterSeeded = data["starterSeeded"].asBool(false),
        createdAt = data["createdAt"] as? Timestamp,
        updatedAt = data["updatedAt"] as? Timestamp
    )
}

fun DocumentSnapshot.toStudyNoteOrNull(): StudyNote? {
    val data = getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
    return StudyNote(
        id = id,
        userId = data["userId"].asString(),
        subjectId = data["subjectId"].asString("bangladesh_affairs"),
        topicTitle = data["topicTitle"].asString("Untitled Topic"),
        mode = data["mode"].asString(NoteRunMode.TOPIC_FROM_SCRATCH.code),
        importanceStars = data["importanceStars"].asInt(4).coerceIn(1, 5),
        sharePercent = data["sharePercent"].asString(),
        expectedMarks = data["expectedMarks"].asString(),
        examsSeen = data["examsSeen"].asStringList(),
        buildsOn = data["buildsOn"].asString(),
        connectsTo = data["connectsTo"].asString(),
        studyTimeMinutes = data["studyTimeMinutes"].asInt(25),
        dataAsOf = data["dataAsOf"].asString("Dec 2026"),
        hookQuestion = data["hookQuestion"].asString(),
        storyTitle = data["storyTitle"].asString(),
        storyBody = data["storyBody"].asString(),
        storyReconstructionNote = data["storyReconstructionNote"].asString(),
        preTestItems = data["preTestItems"].asMapList().map { m ->
            PreTestItem(m["question"].asString(), m["answerHint"].asString())
        },
        storyTerms = data["storyTerms"].asMapList().map { m ->
            StoryTerm(m["term"].asString(), m["meaning"].asString(), m["cue"].asString())
        },
        mapNodes = data["mapNodes"].asMapList().map { m ->
            MapNode(m["title"].asString(), m["detail"].asString(), m["arrowToNext"].asString("⇒"))
        },
        keyTerms = data["keyTerms"].asMapList().map { m ->
            KeyTerm(m["term"].asString(), m["definition"].asString(), m["provenance"].asString("Explanation"))
        },
        factCards = data["factCards"].asMapList().map { m ->
            FactCard(
                fact = m["fact"].asString(),
                whyItMatters = m["whyItMatters"].asString(),
                neuralRoutes = m["neuralRoutes"].asStringList(),
                provenance = m["provenance"].asString("Explanation"),
                verifyBeforeExam = m["verifyBeforeExam"].asBool(false)
            )
        },
        causeEffectChains = data["causeEffectChains"].asMapList().map { m ->
            CauseEffectChain(
                level = m["level"].asString("L3"),
                title = m["title"].asString(),
                steps = m["steps"].asStringList(),
                takeaway = m["takeaway"].asString()
            )
        },
        neuralWebHubs = data["neuralWebHubs"].asMapList().map { m ->
            NeuralWebHub(m["hub"].asString(), m["links"].asStringList())
        },
        bridgeList = data["bridgeList"].asMapList().map { m ->
            BridgeItem(m["relation"].asString(), m["note"].asString())
        },
        mnemonics = data["mnemonics"].asMapList().map { m ->
            MnemonicCard(
                toolType = m["toolType"].asString("Story"),
                device = m["device"].asString(),
                encodes = m["encodes"].asString(),
                decodeLines = m["decodeLines"].asStringList(),
                score = m["score"].asInt(10)
            )
        },
        confusionBreakers = data["confusionBreakers"].asMapList().map { m ->
            ConfusionBreaker(
                title = m["title"].asString(),
                leftHeader = m["leftHeader"].asString(),
                rightHeader = m["rightHeader"].asString(),
                rows = m["rows"].asMapList().map { r ->
                    ConfusionRow(r["aspect"].asString(), r["leftValue"].asString(), r["rightValue"].asString())
                },
                memoryHook = m["memoryHook"].asString()
            )
        },
        examRadarItems = data["examRadarItems"].asMapList().map { m ->
            ExamRadarItem(
                examFamily = m["examFamily"].asString("BCS"),
                smartTag = m["smartTag"].asString(),
                question = m["question"].asString(),
                correctAnswer = m["correctAnswer"].asString(),
                whyCorrect = m["whyCorrect"].asString(),
                distractorTrap = m["distractorTrap"].asString(),
                nextVariant = m["nextVariant"].asString()
            )
        },
        cadreInsight = data["cadreInsight"].asString(),
        retrievalWhyQuestions = data["retrievalWhyQuestions"].asMapList().map { m ->
            QaItem(m["prompt"].asString(), m["answer"].asString())
        },
        retrievalCuedItems = data["retrievalCuedItems"].asMapList().map { m ->
            QaItem(m["prompt"].asString(), m["answer"].asString())
        },
        retrievalMcqs = data["retrievalMcqs"].asMapList().map { m ->
            RetrievalMcq(
                question = m["question"].asString(),
                options = m["options"].asStringList(),
                correctIndex = m["correctIndex"].asInt(0),
                explanation = m["explanation"].asString(),
                smartTag = m["smartTag"].asString()
            )
        },
        retrievalReverseQuestions = data["retrievalReverseQuestions"].asMapList().map { m ->
            QaItem(m["prompt"].asString(), m["answer"].asString())
        },
        quickRevisionLines = data["quickRevisionLines"].asStringList(),
        topTraps = data["topTraps"].asStringList(),
        sources = data["sources"].asStringList(),
        reviewCount = data["reviewCount"].asInt(0),
        nextReviewEpochMs = data["nextReviewEpochMs"].asLong(0L),
        createdAt = data["createdAt"] as? Timestamp,
        updatedAt = data["updatedAt"] as? Timestamp
    )
}

fun DocumentSnapshot.toErrorLogOrNull(): ErrorLogEntry? {
    val data = getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
    return ErrorLogEntry(
        id = id,
        userId = data["userId"].asString(),
        noteId = data["noteId"].asString(),
        subjectId = data["subjectId"].asString("bangladesh_affairs"),
        topicTitle = data["topicTitle"].asString(),
        question = data["question"].asString(),
        correctAnswer = data["correctAnswer"].asString(),
        explanation = data["explanation"].asString(),
        reasonCode = data["reasonCode"].asString(ErrorReasonCode.N.code),
        consecutiveCorrect = data["consecutiveCorrect"].asInt(0),
        createdAt = data["createdAt"] as? Timestamp,
        updatedAt = data["updatedAt"] as? Timestamp
    )
}

fun DocumentSnapshot.toMnemonicEntryOrNull(): MnemonicRegisterEntry? {
    val data = getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
    return MnemonicRegisterEntry(
        id = id,
        userId = data["userId"].asString(),
        noteId = data["noteId"].asString(),
        subjectId = data["subjectId"].asString("bangladesh_affairs"),
        topicTitle = data["topicTitle"].asString(),
        device = data["device"].asString(),
        encodes = data["encodes"].asString(),
        score = data["score"].asInt(10),
        createdAt = data["createdAt"] as? Timestamp,
        updatedAt = data["updatedAt"] as? Timestamp
    )
}
