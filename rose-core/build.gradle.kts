plugins { `java-library` }
dependencies {
    api(project(":rose-api"))
    compileOnly("io.papermc.paper:paper-api:${property("paperVersion")}")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
tasks.test { useJUnitPlatform() }
