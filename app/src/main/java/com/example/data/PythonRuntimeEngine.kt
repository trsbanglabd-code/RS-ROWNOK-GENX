package com.example.data

import android.content.Context
import android.os.PowerManager
import com.chaquo.python.PyObject
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray

interface PythonOutputListener {
  fun onOutput(chunk: String, isError: Boolean)

  fun onWaitingInput(prompt: String)

  fun onClear()

  fun onFinished(exitCode: Int)
}

class PythonRuntimeEngine(private val context: Context) {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  @Volatile private var bridgeModule: PyObject? = null
  @Volatile private var isRunningFlag = false
  @Volatile private var wakeLock: PowerManager.WakeLock? = null

  private fun acquireWakeLock() {
    try {
      if (wakeLock == null) {
        val pm = context.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "RSRownokGen::EngineWakeLock")
          ?.apply { setReferenceCounted(false) }
      }
      if (wakeLock?.isHeld != true) {
        wakeLock?.acquire(4L * 60L * 60L * 1000L)
      }
    } catch (_: Exception) {}
  }

  private fun releaseWakeLock() {
    try {
      if (wakeLock?.isHeld == true) {
        wakeLock?.release()
      }
    } catch (_: Exception) {}
  }

  suspend fun ensureInitialized(): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        if (!Python.isStarted()) {
          Python.start(AndroidPlatform(context.applicationContext))
        }
        if (bridgeModule == null) {
          bridgeModule = Python.getInstance().getModule("runner_bridge")
        }
      }
    }

  suspend fun getInstalledPackages(): List<PythonPackageInfo> =
    withContext(Dispatchers.IO) {
      ensureInitialized().getOrElse { return@withContext emptyList() }
      val jsonStr = bridgeModule?.callAttr("get_installed_packages_json")?.toString() ?: "[]"
      val arr = JSONArray(jsonStr)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.getJSONObject(i)
          add(
            PythonPackageInfo(
              name = obj.optString("name"),
              version = obj.optString("version"),
              description = obj.optString("description"),
              available = obj.optBoolean("available", false),
            )
          )
        }
      }
    }

  fun startBuiltinEngine(
    workspaceDir: File,
    listener: PythonOutputListener,
  ) {
    launchPythonCall(listener) { pyCallback ->
      bridgeModule?.callAttr(
        "run_builtin",
        workspaceDir.absolutePath,
        pyCallback,
      )
    }
  }

  fun startScript(
    scriptFile: File,
    workspaceDir: File,
    listener: PythonOutputListener,
  ) {
    launchPythonCall(listener) { pyCallback ->
      bridgeModule?.callAttr(
        "run_script",
        scriptFile.absolutePath,
        workspaceDir.absolutePath,
        pyCallback,
      )
    }
  }

  private fun launchPythonCall(
    listener: PythonOutputListener,
    block: (Any) -> Unit,
  ) {
    if (isRunningFlag) return
    isRunningFlag = true
    acquireWakeLock()
    scope.launch {
      val initRes = ensureInitialized()
      if (initRes.isFailure) {
        isRunningFlag = false
        releaseWakeLock()
        listener.onOutput(
          "\u001B[91m[ERROR] Python runtime init failed: ${initRes.exceptionOrNull()?.message}\u001B[0m\n",
          true,
        )
        listener.onFinished(1)
        return@launch
      }

      val pyCallback =
        object {
          @Suppress("unused")
          fun onOutput(chunk: String, isError: Boolean) {
            listener.onOutput(chunk, isError)
          }

          @Suppress("unused")
          fun onWaitingInput(prompt: String) {
            listener.onWaitingInput(prompt)
          }

          @Suppress("unused")
          fun onClear() {
            listener.onClear()
          }

          @Suppress("unused")
          fun onFinished(exitCode: Int) {
            isRunningFlag = false
            releaseWakeLock()
            listener.onFinished(exitCode)
          }
        }

      try {
        block(pyCallback)
      } catch (e: Exception) {
        isRunningFlag = false
        releaseWakeLock()
        listener.onOutput("\u001B[91m[ERROR] ${e.localizedMessage}\u001B[0m\n", true)
        listener.onFinished(1)
      }
    }
  }

  fun sendInput(input: String) {
    scope.launch {
      try {
        bridgeModule?.callAttr("send_input", input)
      } catch (_: Exception) {}
    }
  }

  fun stopScript() {
    scope.launch {
      try {
        bridgeModule?.callAttr("stop_execution")
      } catch (_: Exception) {}
      releaseWakeLock()
    }
  }
}
