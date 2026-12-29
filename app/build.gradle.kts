plugins { id("com.android.application") }

android {
    namespace = "com.redeyesforge.jiraanswer"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.redeyesforge.jiraanswer"
        minSdk = 31 // MANAGE_ONGOING_CALLS does not exist before Android 12
        targetSdk = 36
        versionCode = 4
        versionName = "1.3"
    }
}

dependencies { testImplementation("junit:junit:4.13.2") }
