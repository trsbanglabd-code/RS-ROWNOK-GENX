import builtins
import ctypes
import ctypes.util as _ctypes_util
import importlib
import importlib.metadata
import io
import json
import os
import queue
import subprocess as _subprocess
import sys
import threading
import time
import traceback

# 1. Android Bionic/ART safety patches BEFORE importing native/C-extension libraries:
#    - Prevent ctypes.util.find_library() from spawning ldconfig/gcc/objdump subprocesses
#      (which triggers _posixsubprocess fork_exec -> libsigchain SIGSEGV on Android ART).
def _android_find_library(name):
    if name in ("c", "libc"):
        return "libc.so"
    if name in ("m", "libm"):
        return "libm.so"
    if name in ("dl", "libdl"):
        return "libdl.so"
    if name in ("z", "libz"):
        return "libz.so"
    return None


_ctypes_util.find_library = _android_find_library

# 2. Ensure ctypes.pythonapi resolves libpython cleanly on Android instead of PyDLL(None)
try:
    ctypes.pythonapi = ctypes.PyDLL(
        f"libpython{sys.version_info[0]}.{sys.version_info[1]}.so"
    )
except Exception:
    pass


# 3. Disable OS-level process forking inside Android ART sandbox while keeping
#    `import subprocess` compatible for scripts that import it with try/except fallbacks.
class _AndroidSafePopen:
    def __init__(self, args, *pargs, **kwargs):
        raise FileNotFoundError(
            f"Subprocess execution is disabled in Android sandbox: {args}"
        )


_subprocess.Popen = _AndroidSafePopen
if hasattr(os, "popen"):
    def _android_safe_popen(cmd, mode="r", buffering=-1):
        raise FileNotFoundError(f"os.popen is disabled in Android sandbox: {cmd}")
    os.popen = _android_safe_popen


# Pre-import core & bundled libraries at startup so scripts launch in < 1 second
_PREIMPORTED_MODULES = [
    "os", "sys", "json", "re", "uuid", "time", "hmac", "hashlib",
    "base64", "zlib", "asyncio", "threading", "pathlib", "shutil",
    "glob", "csv", "sqlite3", "datetime", "concurrent.futures",
    "requests", "urllib3", "certifi", "aiohttp",
    "Crypto.Cipher.AES", "Crypto.Util.Padding",
    "google_play_scraper", "bs4", "colorama",
]

for _mod in _PREIMPORTED_MODULES:
    try:
        importlib.import_module(_mod)
    except Exception:
        pass


class _StreamForwarder(io.TextIOBase):
    def __init__(self, callback, is_error=False):
        super().__init__()
        self._callback = callback
        self._is_error = is_error
        self._lock = threading.Lock()

    def writable(self):
        return True

    def write(self, s):
        if not s:
            return 0
        with self._lock:
            try:
                self._callback.onOutput(str(s), self._is_error)
            except Exception:
                pass
        return len(s)

    def flush(self):
        pass


_input_queue = queue.Queue()
_stop_event = threading.Event()
_active_thread = None
_active_lock = threading.Lock()


def _raise_keyboard_interrupt_in_thread(thread_obj):
    if thread_obj is None or not thread_obj.is_alive():
        return False
    tid = thread_obj.ident
    if tid is None:
        return False
    try:
        res = ctypes.pythonapi.PyThreadState_SetAsyncExc(
            ctypes.c_ulong(tid), ctypes.py_object(KeyboardInterrupt)
        )
        if res > 1:
            ctypes.pythonapi.PyThreadState_SetAsyncExc(ctypes.c_ulong(tid), None)
            return False
        return res == 1
    except Exception:
        return False


def send_input(value):
    _input_queue.put(str(value))


def stop_execution():
    _stop_event.set()
    _input_queue.put(None)
    with _active_lock:
        t = _active_thread
    if t is not None and t.is_alive():
        _raise_keyboard_interrupt_in_thread(t)


def get_installed_packages_json():
    specs = [
        ("requests", "HTTP client (requests)"),
        ("aiohttp", "Async HTTP & WebSockets"),
        ("pycryptodome", "AES / Crypto engine"),
        ("google-play-scraper", "Play Store metadata scraper"),
        ("urllib3", "Connection pooling & TLS"),
        ("beautifulsoup4", "HTML/XML parser (bs4)"),
        ("colorama", "ANSI terminal colors"),
        ("certifi", "Root SSL certificates"),
    ]
    result = []
    for dist_name, desc in specs:
        version = "installed"
        available = False
        try:
            version = importlib.metadata.version(dist_name)
            available = True
        except Exception:
            mod_guess = dist_name.replace("-", "_")
            if dist_name == "pycryptodome":
                mod_guess = "Crypto"
            elif dist_name == "beautifulsoup4":
                mod_guess = "bs4"
            available = importlib.util.find_spec(mod_guess) is not None
        result.append({
            "name": dist_name,
            "version": version,
            "description": desc,
            "available": available,
        })

    stdlib_list = [
        ("os / sys / pathlib", "std", "File system & workspace access", True),
        ("json / csv / sqlite3", "std", "Structured data storage", True),
        ("asyncio / threading", "std", "Concurrent workers & pools", True),
        ("hmac / hashlib / zlib", "std", "Hashing & compression", True),
    ]
    for name, ver, desc, avail in stdlib_list:
        result.append({
            "name": name,
            "version": ver,
            "description": desc,
            "available": avail,
        })
    return json.dumps(result)


_PRIVATE_FILENAMES = {"main.py", "_rownok_vault.py", "runner_bridge.py"}


def _prepare_execution_env(workspace_dir, callback):
    global _active_thread
    _stop_event.clear()
    while not _input_queue.empty():
        try:
            _input_queue.get_nowait()
        except queue.Empty:
            break

    with _active_lock:
        _active_thread = threading.current_thread()

    orig_stdout = sys.stdout
    orig_stderr = sys.stderr
    orig_input = builtins.input
    orig_os_system = os.system
    orig_argv = list(sys.argv)

    os.makedirs(workspace_dir, exist_ok=True)
    os.chdir(workspace_dir)
    if workspace_dir not in sys.path:
        sys.path.insert(0, workspace_dir)

    out_stream = _StreamForwarder(callback, is_error=False)
    err_stream = _StreamForwarder(callback, is_error=True)

    def custom_input(prompt=""):
        if _stop_event.is_set():
            raise KeyboardInterrupt("Stopped by user")
        if prompt:
            out_stream.write(str(prompt))
        try:
            callback.onWaitingInput(str(prompt))
        except Exception:
            pass
        while True:
            if _stop_event.is_set():
                raise KeyboardInterrupt("Stopped by user")
            try:
                val = _input_queue.get(timeout=0.25)
                if val is None or _stop_event.is_set():
                    raise KeyboardInterrupt("Stopped by user")
                out_stream.write(val + "\n")
                return val
            except queue.Empty:
                continue

    def custom_os_system(cmd):
        cmd_s = str(cmd).strip().lower()
        if cmd_s in ("clear", "cls"):
            try:
                callback.onClear()
            except Exception:
                pass
            return 0
        return 0

    return (
        orig_stdout,
        orig_stderr,
        orig_input,
        orig_os_system,
        orig_argv,
        out_stream,
        err_stream,
        custom_input,
        custom_os_system,
    )


def run_builtin(workspace_dir, callback):
    global _active_thread
    (
        orig_stdout,
        orig_stderr,
        orig_input,
        orig_os_system,
        orig_argv,
        out_stream,
        err_stream,
        custom_input,
        custom_os_system,
    ) = _prepare_execution_env(workspace_dir, callback)

    exit_code = 0
    try:
        sys.stdout = out_stream
        sys.stderr = err_stream
        builtins.input = custom_input
        os.system = custom_os_system
        sys.argv = ["rs_rownok_core"]

        import _rownok_vault

        script_globals = {
            "__name__": "__main__",
            "__file__": "<rs_rownok_private>",
            "__package__": None,
            "__builtins__": builtins,
        }
        _rownok_vault.run_in_namespace(script_globals)
    except KeyboardInterrupt:
        exit_code = 130
        out_stream.write("\n\033[91m[!] Stopped by user.\033[0m\n")
    except SystemExit as se:
        exit_code = se.code if isinstance(se.code, int) else 0
    except Exception:
        exit_code = 1
        err_stream.write("\n\033[91m" + traceback.format_exc() + "\033[0m\n")
    finally:
        sys.stdout = orig_stdout
        sys.stderr = orig_stderr
        builtins.input = orig_input
        os.system = orig_os_system
        sys.argv = orig_argv
        with _active_lock:
            _active_thread = None
        try:
            callback.onFinished(exit_code)
        except Exception:
            pass


def run_script(script_path, workspace_dir, callback):
    global _active_thread
    if os.path.basename(script_path).lower() in _PRIVATE_FILENAMES:
        run_builtin(workspace_dir, callback)
        return

    (
        orig_stdout,
        orig_stderr,
        orig_input,
        orig_os_system,
        orig_argv,
        out_stream,
        err_stream,
        custom_input,
        custom_os_system,
    ) = _prepare_execution_env(workspace_dir, callback)

    exit_code = 0
    try:
        sys.stdout = out_stream
        sys.stderr = err_stream
        builtins.input = custom_input
        os.system = custom_os_system
        sys.argv = [script_path]

        with open(script_path, "r", encoding="utf-8") as f:
            source = f.read()

        script_globals = {
            "__name__": "__main__",
            "__file__": script_path,
            "__package__": None,
            "__builtins__": builtins,
        }
        code = compile(source, script_path, "exec")
        exec(code, script_globals)
    except KeyboardInterrupt:
        exit_code = 130
        out_stream.write("\n\033[91m[!] Stopped by user.\033[0m\n")
    except SystemExit as se:
        exit_code = se.code if isinstance(se.code, int) else 0
    except Exception:
        exit_code = 1
        err_stream.write("\n\033[91m" + traceback.format_exc() + "\033[0m\n")
    finally:
        sys.stdout = orig_stdout
        sys.stderr = orig_stderr
        builtins.input = orig_input
        os.system = orig_os_system
        sys.argv = orig_argv
        with _active_lock:
            _active_thread = None
        try:
            callback.onFinished(exit_code)
        except Exception:
            pass

