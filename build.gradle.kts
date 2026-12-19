plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    oneconfig()
}

if (sc.current.version == "1.8.9") {
    tasks.processResources {
        // the core shaders are for the modern render pipeline only
        exclude("assets/colorsaturation/shaders/**")
    }
}
