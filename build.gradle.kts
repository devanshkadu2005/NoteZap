plugins {
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.googleServices) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room3) apply false
    alias(libs.plugins.kotlinSerialization) apply false
}

subprojects {
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    // Compose Multiplatform's generated resource accessors (Res.font.*, etc.) get
    // added as Kotlin source dirs in shared/build/generated/** and picked up by
    // ktlint's per-source-set tasks. Excluding by directory pattern alone proved
    // unreliable across the different roots those tasks register, so exclude by
    // the generator's own (stable, never hand-written) file names too.
    tasks.withType<org.jlleitschuh.gradle.ktlint.tasks.BaseKtLintCheckTask>().configureEach {
        exclude("**/generated/**")
        exclude("**/resourceGenerator/**")
        exclude("**/Res.kt")
        exclude("**/*ResourceCollectors.kt")
        exclude("**/Font0.*.kt")
        exclude("**/Drawable0.*.kt")
        exclude("**/String0.*.kt")
    }
}
