package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class BcsSubjectBlueprint(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val shortLabel: String,
    val marks50thBcs: Int,
    val dominantMemoryJob: String,
    val leadTools: String,
    val storyMode: String,
    val blueprintDirective: String
)

enum class NoteRunMode(val code: String, val displayLabel: String, val subtitle: String) {
    TOPIC_FROM_SCRATCH(
        "TOPIC_FROM_SCRATCH",
        "Topic from Scratch",
        "Full Neural Web chapter from verified sources"
    ),
    FULL_CHAPTER(
        "FULL_CHAPTER",
        "Full Chapter (Source)",
        "100% source preservation from notes or photo"
    ),
    QUICK_REVISION(
        "QUICK_REVISION",
        "Quick Revision",
        "Arrow Map, 10–15 lines, traps & fast check"
    ),
    MNEMONIC_LAB(
        "MNEMONIC_LAB",
        "Mnemonic Lab",
        "Practical natural-meaning & multi-cue devices"
    ),
    EXAM_RADAR(
        "EXAM_RADAR",
        "Exam Radar",
        "4-point MCQ & distractor pattern breakdown"
    );

    companion object {
        fun fromCode(raw: String): NoteRunMode =
            entries.firstOrNull { it.code == raw } ?: TOPIC_FROM_SCRATCH
    }
}

enum class ErrorReasonCode(val code: String, val title: String, val fixHint: String) {
    N("N", "Never knew", "Re-teach with a Fact Card (Why? + familiar anchor)"),
    C("C", "Confused", "Review Confusion Breaker or add a Contrast Link"),
    F("F", "Forgot device", "Rebuild mnemonic with a vivid interactive scene"),
    R("R", "Misread", "Watch key exam trap words (e.g., গৃহীত vs কার্যকর)");

    companion object {
        fun fromCode(raw: String): ErrorReasonCode =
            entries.firstOrNull { it.code == raw } ?: N
    }
}

object BcsSubjects {
    val all: List<BcsSubjectBlueprint> = listOf(
        BcsSubjectBlueprint(
            id = "bangla_language",
            nameEn = "Bangla Language (Grammar)",
            nameBn = "বাংলা ভাষা",
            shortLabel = "Bangla Gram.",
            marks50thBcs = 15,
            dominantMemoryJob = "Rules + exceptions",
            leadTools = "Rule Cards, Name Decoders, Phonetics",
            storyMode = "Two Friends Talk / Origin Story",
            blueprintDirective = "Use Rule Cards with articulatory phonetics (কণ্ঠ্য→ওষ্ঠ্য), Name Decoders (সমাস names as examples), Logic Hooks instead of acronyms for rules, and Confusion Breakers (সন্ধি ✕ সমাস, ণ ✕ ন)."
        ),
        BcsSubjectBlueprint(
            id = "bangla_literature",
            nameEn = "Bangla Literature",
            nameBn = "বাংলা সাহিত্য",
            shortLabel = "Bangla Lit.",
            marks50thBcs = 15,
            dominantMemoryJob = "Author–work–year–era web",
            leadTools = "Author Cards, Title Clusters, Era Spine",
            storyMode = "Historical Scene / Work Origin Story",
            blueprintDirective = "Build Era Timeline Spine, Author Cards clustered by semantic theme or year, pen names, periodicals, firsts, and Confusion Breakers for look-alike titles."
        ),
        BcsSubjectBlueprint(
            id = "english_language",
            nameEn = "English Language",
            nameBn = "English Grammar",
            shortLabel = "English Gram.",
            marks50thBcs = 15,
            dominantMemoryJob = "Rules, roots & vocabulary",
            leadTools = "Rule Cards, Root Families, Keywords",
            storyMode = "Two Friends Talk / Idiom Origin",
            blueprintDirective = "Keep English examples, rules, and quotations in English with Bengali explanations. Use Root Families first, Bengali sound-alike Keywords second, and Confusable Pairs tables."
        ),
        BcsSubjectBlueprint(
            id = "english_literature",
            nameEn = "English Literature",
            nameBn = "English Literature",
            shortLabel = "English Lit.",
            marks50thBcs = 15,
            dominantMemoryJob = "Period–author–work–quote web",
            leadTools = "Period Cards, Author Hubs, Name Decoders",
            storyMode = "Historical Scene / Period Turning Point",
            blueprintDirective = "Keep English titles and short classic lines in English with Bengali analysis. Explain literary periods causally (Background ⇒ Features), cross-link to Bangla literature where real."
        ),
        BcsSubjectBlueprint(
            id = "bangladesh_affairs",
            nameEn = "Bangladesh Affairs",
            nameBn = "বাংলাদেশ বিষয়াবলি",
            shortLabel = "Bangladesh",
            marks50thBcs = 25,
            dominantMemoryJob = "Causal timeline, articles & stats",
            leadTools = "Timeline Spine, L3 Chains, Article Map",
            storyMode = "Historical Scene / Case File / Journey",
            blueprintDirective = "Anchor to the reusable 1905–1971 Timeline Spine, use L3 Cause→Effect chains, date-stamp volatile constitutional/economic facts with 'পরীক্ষার আগে যাচাই করো', and include Cadre Insight."
        ),
        BcsSubjectBlueprint(
            id = "international_affairs",
            nameEn = "International Affairs",
            nameBn = "আন্তর্জাতিক বিষয়াবলি",
            shortLabel = "International",
            marks50thBcs = 25,
            dominantMemoryJob = "Organizations, HQs, treaties & geopolitics",
            leadTools = "Origin Stories, City Clusters, Conflict Cards",
            storyMode = "Origin Story / Border Journey",
            blueprintDirective = "Use City Clusters for HQ memorization, Origin Chains for institutions, Bangladesh membership links, ICJ✕ICC style Compare Grids, and date-stamp volatile office-holders/memberships."
        ),
        BcsSubjectBlueprint(
            id = "geography_environment",
            nameEn = "Geography, Environment & DM",
            nameBn = "ভূগোল, পরিবেশ ও দুর্যোগ",
            shortLabel = "Geography",
            marks50thBcs = 10,
            dominantMemoryJob = "Place + process + causal 'why here'",
            leadTools = "Geo Sketch, Fan-in Chains, DRR Cycle",
            storyMode = "You-Are-There (তুমি) / River Journey",
            blueprintDirective = "Connect to physics/chemistry mechanisms (pressure, Coriolis, pH), use Fan-in chains for 'why here' questions, DRR cycles, and year clusters (e.g., 2015 Sendai/SDG/Paris)."
        ),
        BcsSubjectBlueprint(
            id = "general_science",
            nameEn = "General Science",
            nameBn = "সাধারণ বিজ্ঞান",
            shortLabel = "Science",
            marks50thBcs = 15,
            dominantMemoryJob = "Mechanisms, formulas & named facts",
            leadTools = "Phenomenon Cards, Name Decoders, Logic Hooks",
            storyMode = "Everyday Phenomenon / Mystery",
            blueprintDirective = "Start from an everyday Bangladeshi observation (pressure cooker, blood camp, sky color), explain Condition → Mechanism → Observable → Exam Fact, use Greek/Latin Name Decoders, and Logic Hooks over acronyms."
        ),
        BcsSubjectBlueprint(
            id = "computer_ict",
            nameEn = "Computer & ICT",
            nameBn = "কম্পিউটার ও তথ্যপ্রযুক্তি",
            shortLabel = "ICT",
            marks50thBcs = 15,
            dominantMemoryJob = "Concepts, full forms & protocol layers",
            leadTools = "Everyday Analogies, Stack Maps, Full-Form Decoders",
            storyMode = "Everyday Digital Phenomenon (bKash, Wi-Fi)",
            blueprintDirective = "Use honest analogies with explicit limits, layer stack maps (OSI/TCP-IP), Full-Form Decoders, powers-of-2 Logic Hooks, and Confusion Breakers (Internet✕WWW, RAM✕ROM, IPv4✕IPv6)."
        ),
        BcsSubjectBlueprint(
            id = "mathematical_reasoning",
            nameEn = "Mathematical Reasoning",
            nameBn = "গাণিতিক যুক্তি",
            shortLabel = "Math",
            marks50thBcs = 20,
            dominantMemoryJob = "Procedures & method recognition",
            leadTools = "Formula Meaning, Proof Shortcuts, Interleaved Mix",
            storyMode = "Short Real-Life Money/Train Puzzle",
            blueprintDirective = "Always derive shortcuts in 2–4 lines before showing them, define every formula symbol and unit, highlight recognition cues and option traps, and mix problem types in Retrieval Check (interleaving)."
        ),
        BcsSubjectBlueprint(
            id = "mental_ability",
            nameEn = "Mental Ability",
            nameBn = "মানসিক দক্ষতা",
            shortLabel = "Mental Ability",
            marks50thBcs = 15,
            dominantMemoryJob = "Pattern library & rapid sketching",
            leadTools = "Pattern Cards, EJOTY/27 Logic, Drawing Conventions",
            storyMode = "Short Logic Puzzle / Two Friends Talk",
            blueprintDirective = "Teach recognition cues and step-by-step ①②③ drawing methods, derive clock/direction formulas via relative velocity/vectors, and include mixed timed retrieval practice."
        ),
        BcsSubjectBlueprint(
            id = "ethics_governance",
            nameEn = "Ethics, Values & Good Governance",
            nameBn = "নৈতিকতা, মূল্যবোধ ও সুশাসন",
            shortLabel = "Ethics",
            marks50thBcs = 15,
            dominantMemoryJob = "Conceptual distinctions, thinkers & dilemmas",
            leadTools = "Case Files, Compare Grids, RE-CARPET",
            storyMode = "Fictional Civil Servant Case File",
            blueprintDirective = "Open with a realistic fictional officer Case File, contrast Ethics✕Morality✕Law and Transparency✕Accountability, include Philosopher Chains and Cadre Insights without moralizing."
        )
    )

    fun byId(id: String): BcsSubjectBlueprint =
        all.firstOrNull { it.id == id } ?: all.first { it.id == "bangladesh_affairs" }
}
