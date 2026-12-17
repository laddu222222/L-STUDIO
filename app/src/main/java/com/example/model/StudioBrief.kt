package com.example.model

enum class BriefCategory(val label: String) {
    BRANDING("Branding"),
    SPATIAL("Spatial"),
    DIGITAL("Digital"),
    SYSTEM("System")
}

data class StudioBrief(
    val id: String,
    val title: String,
    val notes: String,
    val category: BriefCategory,
    val isPinned: Boolean,
    val createdAtLabel: String
)
