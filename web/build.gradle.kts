plugins {
    java
    alias(libs.plugins.teavm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21

    sourceSets.main {
        java.srcDir("src")
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":common"))
    implementation(teavm.libs.jsoApis)
}

teavm.js {
    mainClass.set("com.def.warlords.web.Main")
    targetFileName.set("warlords.js")
    asyncEnabled.set(true)
}

val assembleWeb by tasks.registering(Sync::class) {
    dependsOn("generateJavaScript")
    into(layout.buildDirectory.dir("dist"))
    from("src/index.html")
    from("../data") {
        into("data")
    }
    from(layout.buildDirectory.dir("generated/teavm/js")) {
        into("js")
    }
}

tasks.named("assemble") {
    dependsOn(assembleWeb)
}
