package com.example.data

object StoreCatalog {
    val templates: List<StoreTemplateItem> = listOf(
        StoreTemplateItem(
            id = "tpl_daily_planner",
            title = "Nordic Study Planner",
            subtitle = "Structured daily blocks & priority checklist",
            category = StoreCategory.STUDY_PLANNERS,
            paperTemplate = PaperTemplate.LINED,
            coverDrawableKey = "img_cover_study_planner",
            accentColorHex = 0xFFE0F2FE,
            defaultTitle = "Daily Study Planner",
            starterText = "Top 3 Study Priorities:\n1. \n2. \n3. \n\nTime Blocks:\n09:00 – Deep Focus\n11:00 – Review Cards\n14:00 – Practice Problems",
            isPremium = false
        ),
        StoreTemplateItem(
            id = "tpl_cornell_pro",
            title = "Cornell Lecture Pro",
            subtitle = "Cue column, detailed notes & synthesis strip",
            category = StoreCategory.CORNELL_NOTES,
            paperTemplate = PaperTemplate.CORNELL,
            coverDrawableKey = "img_cover_cornell_minimal",
            accentColorHex = 0xFFEDE9FE,
            defaultTitle = "Cornell Lecture Note",
            starterText = "Topic:\nDate:\n\nKey Questions / Cues:\n• \n• \n\nMain Lecture Notes:\n\n\nSummary:",
            isPremium = false
        ),
        StoreTemplateItem(
            id = "tpl_botanical_journal",
            title = "Botanical Reflection",
            subtitle = "Calming dotted journal for mind-mapping",
            category = StoreCategory.COVERS_STICKERS,
            paperTemplate = PaperTemplate.DOTTED,
            coverDrawableKey = "img_cover_botanical_journal",
            accentColorHex = 0xFFD1FAE5,
            defaultTitle = "Mindful Journal",
            starterText = "Today's Focus & Reflections:\n\n• Key insight:\n• Questions to explore:",
            isPremium = true
        ),
        StoreTemplateItem(
            id = "tpl_engineering_grid",
            title = "Precision 5mm Grid",
            subtitle = "Crisp graph paper for diagrams & math",
            category = StoreCategory.PAPER_TEMPLATES,
            paperTemplate = PaperTemplate.GRID,
            coverDrawableKey = null,
            accentColorHex = 0xFFEFF6FF,
            defaultTitle = "Math & Diagrams",
            starterText = "Equations & Sketches:",
            isPremium = false
        ),
        StoreTemplateItem(
            id = "tpl_exam_sprint",
            title = "Exam Prep Sprint",
            subtitle = "Cornell layout + weak-topic tracker",
            category = StoreCategory.STUDY_PLANNERS,
            paperTemplate = PaperTemplate.CORNELL,
            coverDrawableKey = "img_cover_study_planner",
            accentColorHex = 0xFFFFEDD5,
            defaultTitle = "Exam Prep Tracker",
            starterText = "Exam Countdown:\n\nHigh-Yield Topics:\n[ ] Chapter 1–3\n[ ] Practice Test A\n[ ] Error Log Review",
            isPremium = true
        ),
        StoreTemplateItem(
            id = "tpl_minimal_blank",
            title = "Clean Sketch Canvas",
            subtitle = "Pure distraction-free white sheet",
            category = StoreCategory.PAPER_TEMPLATES,
            paperTemplate = PaperTemplate.BLANK,
            coverDrawableKey = null,
            accentColorHex = 0xFFF8FAFC,
            defaultTitle = "Freehand Sketch",
            starterText = "",
            isPremium = false
        )
    )

    val tutorials: List<VideoTutorialItem> = listOf(
        VideoTutorialItem(
            id = "vid_1",
            title = "Mastering Cornell Notes in 60s",
            duration = "1:04",
            description = "Learn how to structure lecture cues, highlight key formulas, and turn highlights into study flashcards.",
            accentHex = 0xFF3B82F6
        ),
        VideoTutorialItem(
            id = "vid_2",
            title = "Gestures, Shapes & Multi-Page PDF",
            duration = "1:45",
            description = "Use Pen, Highlighter, and Shape snapping to diagram concepts cleanly and export multi-page PDFs.",
            accentHex = 0xFF8B5CF6
        ),
        VideoTutorialItem(
            id = "vid_3",
            title = "Active Recall with 3D Flip Cards",
            duration = "0:58",
            description = "Tag cards by subject, filter by priority colors, and run rapid spaced-repetition review sessions.",
            accentHex = 0xFF10B981
        )
    )
}
