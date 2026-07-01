pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven( url = "https://jitpack.io")
        google()
        mavenCentral()
        // 阿里云镜像
        maven {
            url = uri( path = "https://maven.aliyun.com/repository/google")
        }
        maven {
            url = uri( path = "https://maven.aliyun.com/repository/public")
        }
        maven {
            url = uri( path = "https://maven.aliyun.com/repository/gradle-plugin")
        }
    }
}

// 这里修改了项目名，和你的实际情况匹配
rootProject.name = "your_app_name"
include(":app")