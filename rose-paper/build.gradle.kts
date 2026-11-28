plugins { java }
dependencies {
    implementation(project(":rose-core"))
    implementation("com.zaxxer:HikariCP:6.3.3")
    implementation("com.mysql:mysql-connector-j:9.3.0")
    compileOnly("io.papermc.paper:paper-api:${property("paperVersion")}")
}
tasks.jar {
    archiveBaseName.set("RoseKingdom")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    val runtime = configurations.runtimeClasspath.get()
    dependsOn(runtime)
    from({ runtime.map { if (it.isDirectory) it else zipTree(it) } })
    exclude("META-INF/MANIFEST.MF", "META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA", "module-info.class", "META-INF/versions/**/module-info.class")
}
tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("plugin.yml") { expand("version" to project.version) }
}
