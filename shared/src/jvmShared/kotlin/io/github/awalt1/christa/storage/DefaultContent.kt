package io.github.awalt1.christa.storage

/** Der mitgelieferte Standardinhalt (ADR 0011), als Ressource in der App. */
object DefaultContent {
    const val RESOURCE = "/default-content/content.yaml"

    fun yaml(): String =
        DefaultContent::class.java.getResourceAsStream(RESOURCE)?.use { it.readBytes().toString(Charsets.UTF_8) }
            ?: throw IllegalStateException("Standardinhalt fehlt: $RESOURCE")
}
