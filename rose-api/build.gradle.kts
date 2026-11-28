plugins { `java-library`; `maven-publish` }
dependencies {
    compileOnlyApi("io.papermc.paper:paper-api:${property("paperVersion")}")
}
publishing {
    publications {
        create<MavenPublication>("api") { from(components["java"]) }
    }
}
