// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}

// External CI (e.g. GitHub Actions) may omit debug.keystore via .gitignore.
// Bootstrap it from debug.keystore.base64 (or keytool fallback) only if absent.
run {
  val keystoreFile = rootProject.file("debug.keystore")
  if (!keystoreFile.exists()) {
    val base64File = rootProject.file("debug.keystore.base64")
    if (base64File.exists()) {
      val cleanBase64 = base64File.readText().replace("\\s+".toRegex(), "")
      keystoreFile.writeBytes(java.util.Base64.getDecoder().decode(cleanBase64))
    } else {
      val process = ProcessBuilder(
        "keytool", "-genkeypair", "-v",
        "-keystore", keystoreFile.absolutePath,
        "-storetype", "PKCS12",
        "-storepass", "android",
        "-alias", "androiddebugkey",
        "-keypass", "android",
        "-keyalg", "RSA",
        "-keysize", "2048",
        "-validity", "10000",
        "-dname", "CN=Android Debug,O=Android,C=US"
      ).redirectErrorStream(true).start()
      process.waitFor()
    }
  }
}
