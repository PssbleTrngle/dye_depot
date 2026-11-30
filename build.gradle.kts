plugins {
    id("com.possible-triangle.neoforge")
}

neoforge {
    accessTransformer()

    dataGen {
        splitSourceSet()
    }
}

repositories {
    maven {
        url = uri("https://maven.blamejared.com/")
        content {
            includeGroup("mezz.jei")
            includeGroupAndSubgroups("net.mezzdev")
        }
    }

    nexus {
        content {
            includeGroup("com.possible-triangle")
        }
    }
}

dependencies {
    modCompileOnly(libs.jei.common.api)
    modCompileOnly(libs.jei.api)
    modRuntimeOnly(libs.jei)

    "dataImplementation"(pack.modrinth.moonlight)
    "dataImplementation"(pack.modrinth.supplementaries)

    "dataImplementation"(libs.multikulti.datagen)
}

upload.maven.nexus()

enableSpotless()
