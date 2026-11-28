plugins { java }
dependencies {
    implementation(project(":rose-core"))
    compileOnly("io.papermc.paper:paper-api:${property("paperVersion")}")
}
tasks.jar {
    archiveBaseName.set("RoseKingdom")
    duplicatesStrategy = DuplicatesStrategy.FAIL
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
    exclude("META-INF/MANIFEST.MF")
}
tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("plugin.yml") { expand("version" to project.version) }
}
