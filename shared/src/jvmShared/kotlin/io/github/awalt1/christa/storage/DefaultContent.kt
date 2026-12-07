package io.github.awalt1.christa.storage

import io.github.awalt1.christa.i18n.Language

/** Der mitgelieferte Standardinhalt je Sprache (ADR 0011, 0025), als Ressource in der App. */
object DefaultContent {
    fun resource(language: Language): String = "/default-content/${language.code}/content.yaml"

    fun yaml(language: Language): String =
        DefaultContent::class.java.getResourceAsStream(resource(language))?.use { it.readBytes().toString(Charsets.UTF_8) }
            ?: throw IllegalStateException("Standardinhalt fehlt: ${resource(language)}")
}
