package com.example.data

import com.example.BuildConfig
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

class UpdateRepository(private val workspaceRepository: WorkspaceRepository) {

  private val client =
    OkHttpClient.Builder()
      .connectTimeout(10, TimeUnit.SECONDS)
      .readTimeout(15, TimeUnit.SECONDS)
      .build()

  suspend fun checkForUpdates(
    manifestUrl: String,
    activeScriptName: String,
  ): UpdateCheckState =
    withContext(Dispatchers.IO) {
      val now = System.currentTimeMillis()
      val trimmed = manifestUrl.trim()
      val displayName =
        if (activeScriptName == BUILTIN_ENGINE_KEY) BUILTIN_ENGINE_DISPLAY else activeScriptName
      if (trimmed.isEmpty()) {
        val localHash = workspaceRepository.sha256(activeScriptName).take(12)
        return@withContext UpdateCheckState.UpToDate(
          checkedAtMillis = now,
          message =
            "Bundled engine v${BuildConfig.VERSION_NAME} verified • $displayName [$localHash]",
        )
      }

      if (!trimmed.startsWith("https://", ignoreCase = true)) {
        return@withContext UpdateCheckState.Error(
          message = "Manifest URL must use HTTPS for secure updates.",
          checkedAtMillis = now,
        )
      }

      try {
        val request = Request.Builder().url(trimmed).get().build()
        client.newCall(request).execute().use { response ->
          if (!response.isSuccessful) {
            return@withContext UpdateCheckState.Error(
              message = "Update server returned HTTP ${response.code}",
              checkedAtMillis = now,
            )
          }
          val body = response.body?.string().orEmpty()
          val json = JSONObject(body)
          val remoteAppVer = json.optString("latestAppVersion", BuildConfig.VERSION_NAME)
          val remoteAppCode = json.optInt("latestAppVersionCode", BuildConfig.VERSION_CODE)
          val releaseUrl = json.optString("releaseUrl", "")
          val changelog = json.optString("changelog", "Performance & library updates.")
          val scriptVer = json.optString("scriptVersion", "").ifBlank { null }
          val scriptUrl = json.optString("scriptUrl", "").ifBlank { null }
          val scriptSha = json.optString("scriptSha256", "").ifBlank { null }

          val localHash = workspaceRepository.sha256(activeScriptName)
          val appHasUpdate = remoteAppCode > BuildConfig.VERSION_CODE
          val scriptHasUpdate =
            activeScriptName != BUILTIN_ENGINE_KEY &&
              scriptUrl != null &&
              scriptSha != null &&
              !scriptSha.equals(localHash, ignoreCase = true)

          if (appHasUpdate || scriptHasUpdate) {
            UpdateCheckState.UpdateAvailable(
              manifest =
                UpdateManifest(
                  latestAppVersion = remoteAppVer,
                  latestAppVersionCode = remoteAppCode,
                  releaseUrl = releaseUrl,
                  changelog = changelog,
                  scriptVersion = scriptVer,
                  scriptUrl = scriptUrl,
                  scriptSha256 = scriptSha,
                ),
              checkedAtMillis = now,
            )
          } else {
            UpdateCheckState.UpToDate(
              checkedAtMillis = now,
              message = "RS ROWNOK GEN v${BuildConfig.VERSION_NAME} is up to date.",
            )
          }
        }
      } catch (e: Exception) {
        UpdateCheckState.Error(
          message = e.localizedMessage ?: "Network unavailable during update check.",
          checkedAtMillis = now,
        )
      }
    }

  suspend fun syncScriptFromManifest(
    manifest: UpdateManifest,
    targetScriptName: String,
  ): Result<WorkspaceFile> =
    withContext(Dispatchers.IO) {
      runCatching {
        val url = manifest.scriptUrl ?: error("No script update URL provided in manifest.")
        require(url.startsWith("https://", ignoreCase = true)) {
          "Script update URL must use HTTPS."
        }
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).execute().use { response ->
          if (!response.isSuccessful) {
            error("Failed to download script (HTTP ${response.code}).")
          }
          val content = response.body?.string() ?: error("Empty script response.")
          val expectedSha = manifest.scriptSha256
          if (!expectedSha.isNullOrBlank()) {
            val actualSha =
              MessageDigest.getInstance("SHA-256")
                .digest(content.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
            require(actualSha.equals(expectedSha, ignoreCase = true)) {
              "SHA-256 verification failed! Aborting update."
            }
          }
          workspaceRepository.saveScriptText(targetScriptName, content)
        }
      }
    }
}
