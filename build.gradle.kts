plugins {
    alias(libs.plugins.fmss.android.game)
}

android {
    namespace = "com.fmsstech.fmssgames.games.junglequest"
}

dependencies {
    implementation(project(":core:game-api"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
    implementation(project(":core:model"))
    implementation(project(":core:datastore"))
    // core:datastore keeps this as `implementation`, not `api` — declare it here
    // too so the DataStore<Preferences> type is resolvable for constructor
    // injection (see configuration/JungleQuestPreferencesDataStore.kt).
    implementation(libs.androidx.datastore.preferences)
    // fmss.android.hilt does not add this; required for hiltViewModel() in Compose screens.
    implementation(libs.androidx.hilt.navigation.compose)
    // Used to detect the app's current UI language (AppCompatDelegate.getApplicationLocales())
    // without depending on core:datastore for a global preference.
    implementation(libs.androidx.appcompat)
}
