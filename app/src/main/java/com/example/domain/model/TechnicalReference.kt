package com.example.domain.model

/**
 * Technical reference and engineering source citations.
 */
data class TechnicalReference(
    val title: String,
    val url: String? = null,
    val notes: String? = null,
    val standardOrg: String? = null
)
