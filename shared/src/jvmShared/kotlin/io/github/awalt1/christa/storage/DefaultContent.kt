package io.github.awalt1.christa.storage

import io.github.awalt1.christa.i18n.Language

/** Der mitgelieferte Standardinhalt je Sprache (ADR 0011, 0025), als Ressource in der App. */
object DefaultContent {
    fun resource(language: Language): String = "/default-content/${language.code}/content.yaml"

    fun yaml(language: Language): String =
        DefaultContent::class.java.getResourceAsStream(resource(language))?.use { it.readBytes().toString(Charsets.UTF_8) }
            ?: throw IllegalStateException("Standardinhalt fehlt: ${resource(language)}")
}

/** Die mitgelieferte Häufigkeitsliste für die Wortvorschläge je Sprache (ADR 0028). `null`, wenn sie fehlt. */
object WordListResource {
    fun resource(language: Language): String = "/wordlist/${language.code}.txt"

    fun text(language: Language): String? =
        WordListResource::class.java.getResourceAsStream(resource(language))?.use { it.readBytes().toString(Charsets.UTF_8) }
}
