rootProject.name = "schedule-service"

dependencyResolutionManagement {
    repositories {
		maven("https://mvn-mirror.gitverse.ru/")
		maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }

    versionCatalogs {
        create("libs") {
            from(files("../../gradle/libs.versions.toml"))
        }
    }
}

includeBuild("../../build-logic")
includeBuild("../../libs/java")
