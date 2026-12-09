// What other plugins compile against: published as io.github.tst-038:kingofthehill-api.
plugins {
    `java-library`
    `maven-publish`
}

base {
    archivesName = "KingOfTheHill-api"
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
    withSourcesJar()
    withJavadocJar()
}

dependencies {
    compileOnlyApi(libs.paper.api)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-Xlint:all")
}

publishing {
    publications {
        create<MavenPublication>("library") {
            artifactId = "kingofthehill-api"
            from(components["java"])
        }
    }

    repositories {
        maven("https://maven.pkg.github.com/tst-038/KingOfTheHill") {
            name = "GitHubPackages"
            credentials(PasswordCredentials::class)
        }
    }
}
