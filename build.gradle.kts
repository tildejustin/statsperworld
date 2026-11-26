plugins {
    id("net.fabricmc.fabric-loom-remap") version "1.19-SNAPSHOT"
    id("ploceus") version "1.19-SNAPSHOT"
    id("maven-publish")
}

version = property("mod_version") as String + "+" + stonecutter.current.version
group = property("maven_group") as String

base {
    archivesName = property("archives_name") as String
}

repositories {
    maven("https://jitpack.io")
}

loom {
    if (stonecutter.current.parsed < "1.3") {
        clientOnlyMinecraftJar()
    }
    fabricModJsonPath = rootDir.resolve("src/main/resources/fabric.mod.json")
    decompilers {
        named("vineflower") {
            options.putAll(mapOf("mark-corresponding-synthetics" to "1", "indent-string" to "    "))
        }
    }
}

ploceus {
    setIntermediaryGeneration(2)
}

dependencies {
    minecraft("com.mojang:minecraft:" + property("minecraft"))
    (findProperty("raven_build") as? String)?.let {
        if (stonecutter.current.parsed < "1.3") clientExceptions(ploceus.raven(it, "client"))
        else exceptions(ploceus.raven(it))
    }
    (findProperty("sparrow_build") as? String)?.let {
        if (stonecutter.current.parsed < "1.3") clientSignatures(ploceus.sparrow(it, "client"))
        else signatures(ploceus.sparrow(it))
    }
    (findProperty("nests_build") as? String)?.let {
        if (stonecutter.current.parsed < "1.3") clientNests(ploceus.nests(it, "client"))
        else nests(ploceus.nests(it))
    }
    mappings(ploceus.featherMappings(property("feather_build") as String))
    modImplementation("net.fabricmc:fabric-loader:" + property("fabric_loader"))
}

tasks.named<JavaCompile>("compileJava") {
    options.encoding = "UTF-8"
    options.release = 8
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
    withSourcesJar()
}

tasks.jar {
    from("LICENSE") {
        into("META-INF/LICENSES/MIT.txt")
    }
}

tasks.processResources {
    val fmjProperties = mapOf("version" to version, "minecraft" to project.property("minecraft_range"))
    inputs.properties(fmjProperties)
    filesMatching("fabric.mod.json") {
        expand(fmjProperties)
    }
}

publishing {
    publications.create<MavenPublication>("mavenJava") {
        from(components["java"])
    }
    repositories {}
}
