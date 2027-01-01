plugins {
    id("me.champeau.jmh") version "0.7.3"
}

dependencies {
    jmh(project(":jdc-core"))
    jmh(project(":jdc-collection"))
    jmh("com.google.code.gson:gson:2.13.1")
    jmh("com.fasterxml.jackson.core:jackson-databind:2.19.0")
    jmh("com.esotericsoftware:kryo:5.6.2")
}

jmh {
    // Quick run. Raise these for numbers you intend to publish.
    fork.set(1)
    warmupIterations.set(3)
    warmup.set("1s")
    iterations.set(5)
    timeOnIteration.set("1s")
    profilers.add("gc")
}
