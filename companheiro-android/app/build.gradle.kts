plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.hueberpedro.myday.companheiro"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.hueberpedro.myday.companheiro"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}

kotlin {
    jvmToolchain(17)
}

// TODO Wear Engine (ver EnviadorWearEngine.kt e README do MyDay):
// a dependencia oficial e com.huawei.hms:wearengine (repositorio
// Maven da Huawei) e exige permissao Wear Engine aprovada no
// AppGallery Connect. Ela NAO esta incluida aqui de proposito:
// sem a permissao e sem o SDK neste ambiente, o envio real nao
// compila nem funciona. O app usa EnviadorTesteLocal por enquanto.
