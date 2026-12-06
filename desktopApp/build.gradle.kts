// Desktop-Variante zum Entwickeln und Ausprobieren am PC (ADR 0003).
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

dependencies {
    implementation(project(":shared"))
    // Compose enthält die Desktop-Bibliotheken für alle Betriebssysteme, ein eigenes Artefakt je System entfällt.
    implementation(libs.compose.ui)
    implementation(libs.kotlinx.coroutines.swing)
}

compose.desktop {
    application {
        mainClass = "io.github.awalt1.christa.desktop.MainKt"
        // Die Grafikbibliothek lädt nativen Code, ab Java 24 muss das ausdrücklich erlaubt sein.
        jvmArgs += "--enable-native-access=ALL-UNNAMED"
    }
}
