plugins { id("com.android.application") }

android {
    namespace = "com.luizfmdr.jiraanswer"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.luizfmdr.jiraanswer"
        minSdk = 31 // MANAGE_ONGOING_CALLS does not exist before Android 12
        targetSdk = 36
        versionCode = 3
        versionName = "1.2"
    }
}

dependencies { testImplementation("junit:junit:4.13.2") }
