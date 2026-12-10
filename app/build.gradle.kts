plugins {
    id("com.android.application")
}

android {
    namespace = "com.recensepro.mobile"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.recensepro.mobile"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // AndroidX de base (equivalent d'un "framework runtime" deja fourni par Android,
    // mais AndroidX est une bibliotheque de compatibilite qu'on ajoute explicitement).
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.2")
    // RecyclerView : affiche une liste en "recyclant" les vues visibles a l'ecran,
    // comparable a la virtualisation de liste (react-window) mais integre a Android.
    implementation("androidx.recyclerview:recyclerview:1.4.0")

    // Retrofit : transforme une interface Java annotee en vrai client HTTP, un peu comme
    // un client genere depuis une spec OpenAPI. Gson convertit automatiquement le JSON
    // de l'API en objets Java (et inversement) : equivalent de JSON.parse/stringify typés.
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    // Journalise chaque requete/reponse HTTP dans Logcat (tres utile pour deboguer,
    // equivalent d'un middleware de logging Express comme morgan).
    // OkHttp 5.x (okhttp-android) exige compileSdk 37, pas encore installe sur cette
    // machine : on reste sur la derniere version stable de la branche 4.x, amplement
    // suffisante pour ce TP.
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.1")
}
