// مستودع محلي اختياري (للبناء دون اتصال): عيّن PRIVGUARD_LOCAL_MAVEN لمسار مجلد
// يحتوي الاعتماديات بصيغة Maven، وسيُستخدم قبل المستودعات العامة.

pluginManagement {
    repositories {
        System.getenv("PRIVGUARD_LOCAL_MAVEN")?.let { maven { url = uri(it) } }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        System.getenv("PRIVGUARD_LOCAL_MAVEN")?.let { maven { url = uri(it) } }
        google()
        mavenCentral()
    }
}
rootProject.name = "PrivGuard"
include(":app")
