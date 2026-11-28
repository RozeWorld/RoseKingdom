plugins { `java-library`; `maven-publish` }
dependencies { compileOnlyApi("io.papermc.paper:paper-api:${property("paperVersion")}") }
publishing {
    publications { create<MavenPublication>("api") { from(components["java"]) } }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/RozeWorld/RoseKingdom")
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN")
            }
        }
    }
}
