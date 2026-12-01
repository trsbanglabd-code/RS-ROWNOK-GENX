import base64 as _b
import zlib as _z

# Compressed & protected core payload (brand-updated to ROWNOK in memory)
_OMEGA = (
    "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"
    "Lf0/bcvexA=="
)

_UI_AND_MAIN_SRC = r'''
import hmac, hashlib, requests, string, random, json, os, sys, base64, re, uuid, time
import asyncio, threading, subprocess, importlib.util
from datetime import datetime, timezone, timedelta
from Crypto.Cipher import AES
from Crypto.Util.Padding import pad
from concurrent.futures import ThreadPoolExecutor, as_completed
import urllib3
urllib3.disable_warnings()

for _imp, _pkg in [("aiohttp", "aiohttp"), ("google_play_scraper", "google-play-scraper")]:
    if importlib.util.find_spec(_imp) is None:
        try:
            subprocess.check_call([sys.executable, "-m", "pip", "install", "--quiet", _pkg])
        except Exception:
            pass

import aiohttp
try:
    from google_play_scraper import app as play_scraper
except Exception:
    play_scraper = None

class C:
    R="\033[0m"; B="\033[1m"; DIM="\033[2m"
    RED="\033[91m"; GRN="\033[92m"; YLW="\033[93m"
    BLU="\033[94m"; MAG="\033[95m"; CYN="\033[96m"; WHT="\033[97m"
    GOLD="\033[38;5;220m"; PINK="\033[38;5;201m"; AQUA="\033[38;5;51m"
    LIME="\033[38;5;82m"; ORANGE="\033[38;5;208m"; PURPLE="\033[38;5;135m"

def clear():
    os.system('clear' if os.name=='posix' else 'cls')

def banner():
    print(f"""{C.PINK}{C.B}
  ╔═══════════════════════════════════════════════════════════╗
  ║  ██████╗░░█████╗░██╗░░░░░░░██╗███╗░░██╗░█████╗░██╗░░██╗   ║
  ║  ██╔══██╗██╔══██╗██║░░██╗░░██║████╗░██║██╔══██╗██║░██╔╝   ║
  ║  ██████╔╝██║░░██║██║░░██╗░░██║██╔██╗██║██║░░██║█████═╝░   ║
  ║  ██╔══██╗██║░░██║╚██╗████╗██╔╝██║╚████║██║░░██║██╔═██╗░   ║
  ║  ██║░░██║╚█████╔╝░╚██╔╝░╚██╔╝░██║░╚███║╚█████╔╝██║░░██╗   ║
  ║  ╚═╝░░╚═╝░╚════╝░░░╚═╝░░░╚═╝░░╚═╝░░╚══╝░╚════╝░╚═╝░░╚═╝   ║
  ╠═══════════════════════════════════════════════════════════╣
  ║  {C.AQUA}🇧🇩 BD & 🇮🇳 IND{C.PINK}  │  {C.LIME}ALL-IN-ONE FAST JWT SUITE{C.PINK}           ║
  ╚═══════════════════════════════════════════════════════════╝{C.R}
""")

def box(title, lines, color=C.AQUA, width=64):
    print(f"{color}╔{'═'*(width-2)}╗{C.R}")
    print(f"{color}║{C.R} {C.B}{C.WHT}{title:<{width-4}}{C.R} {color}║{C.R}")
    print(f"{color}╠{'═'*(width-2)}╣{C.R}")
    for ln in lines:
        clean = re.sub(r'\033\[[0-9;]*m', '', ln)
        pd = max(0, width - 4 - len(clean))
        print(f"{color}║{C.R} {ln}{' '*pd} {color}║{C.R}")
    print(f"{color}╚{'═'*(width-2)}╝{C.R}")

def ok(m):   print(f"  {C.LIME}✔{C.R} {m}", flush=True)
def err(m):  print(f"  {C.RED}✘{C.R} {m}", flush=True)
def warn(m): print(f"  {C.YLW}⚠{C.R} {m}", flush=True)
def info(m): print(f"  {C.CYN}ℹ{C.R} {m}", flush=True)
def ask(p, d=""):
    try:
        v = input(f"  {C.GRN}╰─▶{C.R} {p}").strip()
        return v if v else d
    except EOFError:
        return d

def ask_yn(question):
    while True:
        ans = ask(f"{C.WHT}{question}{C.R} (y/n) : ").lower()
        if ans in ("y", "yes"): return True
        if ans in ("n", "no"):  return False
        warn("Please enter Y or N!")

def progress_bar(current, total, prefix="", width=30):
    pct = current / total if total else 0
    filled = int(width * pct)
    bar = "█" * filled + "░" * (width - filled)
    color = C.LIME if pct == 1 else C.AQUA
    print(f"\r  {prefix} {color}{bar}{C.R} {C.WHT}{current}/{total}{C.R}", end="", flush=True)

def typing(msg, delay=0.015, color=C.AQUA):
    for ch in msg:
        print(f"{color}{ch}{C.R}", end="", flush=True)
        time.sleep(delay)
    print()

def main():
    clear()
    banner()

    print(f"{C.AQUA}  ╔═══════════════════════════════════════════════════════════╗{C.R}")
    print(f"{C.AQUA}  ║{C.R}  {C.B}{C.WHT}SELECT SERVER / REGION{C.R}                                 {C.AQUA}║{C.R}")
    print(f"{C.AQUA}  ╠═══════════════════════════════════════════════════════════╣{C.R}")
    print(f"{C.AQUA}  ║{C.R}    {C.LIME}[1]{C.R}  →  {C.WHT}BANGLADESH (BD){C.R}                              {C.AQUA}║{C.R}")
    print(f"{C.AQUA}  ║{C.R}    {C.LIME}[2]{C.R}  →  {C.WHT}INDIA (IND){C.R}                                  {C.AQUA}║{C.R}")
    print(f"{C.AQUA}  ╚═══════════════════════════════════════════════════════════╝{C.R}")
    print()
    while True:
        rc = ask(f"{C.WHT}Choose Region{C.R} (1/2) : ")
        if rc == "1": region = "BD"; break
        if rc == "2": region = "IND"; break
        warn("Invalid option! Choose 1 or 2.")

    print()
    while True:
        cnt_s = ask(f"{C.WHT}How many accounts?{C.R} (e.g. 4, 8, 20) : ")
        if cnt_s.isdigit() and int(cnt_s) > 0:
            total = int(cnt_s)
            break
        warn("Enter a valid positive number!")

    while True:
        th_s = ask(f"{C.WHT}Threads{C.R} [default: Turbo Auto] : ", "auto").lower()
        if th_s in ("", "auto", "turbo", "max", "0"):
            num_threads = min(total, 45)
            break
        if th_s.isdigit() and 1 <= int(th_s) <= 60:
            num_threads = min(int(th_s), total)
            break
        warn("Threads must be 'auto' or between 1 and 60!")

    print()
    clan_id = None
    while True:
        cid = ask(f"{C.WHT}Guild UID{C.R} (numeric, গিল্ড নাই হলে Enter) : ")
        if cid == "":
            break
        if cid.isdigit() and int(cid) > 0:
            clan_id = cid
            break
        warn("Guild UID must be numeric!")

    opts = {
        "bio": None,
        "c_bundle": False,
        "emote": False,
        "friend_uid": None,
        "clan_id": clan_id,
    }

    print()
    info(f"Locking turbo mirrors for {C.AQUA}{region}{C.R}...")
    vc = check_version(region)
    rel_ver, remote_v, major_base, api_base, appv = vc

    clear(); banner()
    feat_str = f"Instant Guild Join:{clan_id}" if clan_id else "Register Only"

    box(f"🚀 TURBO RUNNING {total} {region} ACCOUNTS",
        [f"{C.LIME}Region{C.R}   : {C.AQUA}{region}{C.R}  │  {C.LIME}Version{C.R}: {C.AQUA}{rel_ver} / {remote_v}{C.R}",
         f"{C.LIME}Threads{C.R}  : {C.AQUA}{num_threads}x Parallel{C.R}  │  {C.LIME}Server{C.R} : {C.LIME}24/7 Keep-Alive Mirrors{C.R}",
         f"{C.LIME}Actions{C.R}  : {C.GOLD}{feat_str}{C.R}"], color=C.PINK)
    print()

    start_reg = time.time()
    accounts = []
    lock = threading.Lock()
    stop = threading.Event()
    state_ctl = {"fails": 0, "rl_rounds": 0, "cooldown_until": 0.0, "notice_at": 0.0}
    vc_state = {"vc": vc, "last_refresh": time.time()}

    def _badge(act):
        if not clan_id:
            return ""
        if act.get("clan_joined"):
            return f"  {C.LIME}│ 🔗 Guild ✔{C.R}"
        msg = act.get("clan_msg") or "Queued"
        return f"  {C.YLW}│ ⚠ Guild: {msg}{C.R}"

    def worker():
        while not stop.is_set():
            with lock:
                if len(accounts) >= total:
                    stop.set()
                    return
                wait_sec = state_ctl["cooldown_until"] - time.time()
                cur_vc = vc_state["vc"]
            if wait_sec > 0:
                time.sleep(min(wait_sec, 0.5))
                continue

            res = register_one(region=region, vc=cur_vc, opts=opts)
            if isinstance(res, dict):
                with lock:
                    state_ctl["fails"] = 0
                    state_ctl["rl_rounds"] = 0
                    if len(accounts) >= total:
                        stop.set()
                        return
                    accounts.append(res)
                    n = len(accounts)
                    if n >= total:
                        stop.set()
                    b_str = _badge(res.get("actions", {}))
                    print(f"  {C.LIME}✅ [{n}/{total}]{C.R} "
                          f"{C.WHT}{res['name']}{C.R}  "
                          f"{C.AQUA}UID:{res['uid']}{C.R}  "
                          f"{C.CYN}ID:{res['account_id']}{C.R}  "
                          f"{C.LIME}Lv.{res['level']}{C.R}{b_str}", flush=True)
            elif res == "RATE_LIMIT":
                need_refresh = False
                with lock:
                    now = time.time()
                    if now >= state_ctl["cooldown_until"]:
                        state_ctl["rl_rounds"] += 1
                        cd = min(8 + 6 * min(state_ctl["rl_rounds"], 5), 35)
                        state_ctl["cooldown_until"] = now + cd
                        if now - state_ctl["notice_at"] >= 8.0:
                            state_ctl["notice_at"] = now
                            warn(f"Server busy (rate limit) — switching mirror & cooling down {cd}s...")
                        if now - vc_state["last_refresh"] >= 30.0:
                            need_refresh = True
                if need_refresh:
                    try:
                        fresh_vc = check_version(region, force_refresh=True)
                        with lock:
                            vc_state["vc"] = fresh_vc
                            vc_state["last_refresh"] = time.time()
                    except Exception:
                        pass
                time.sleep(0.5)
            else:
                need_refresh = False
                with lock:
                    state_ctl["fails"] += 1
                    now = time.time()
                    if state_ctl["fails"] % 8 == 0 and now - vc_state["last_refresh"] >= 10.0:
                        need_refresh = True
                        warn("Mirror timeout — auto-switching to backup server route...")
                if need_refresh:
                    try:
                        fresh_vc = check_version(region, force_refresh=True)
                        with lock:
                            vc_state["vc"] = fresh_vc
                            vc_state["last_refresh"] = time.time()
                    except Exception:
                        pass
                    time.sleep(0.5)
                else:
                    time.sleep(0.15)

    try:
        threads = [threading.Thread(target=worker, daemon=True) for _ in range(num_threads)]
        for t in threads: t.start()
        for t in threads: t.join()
    finally:
        if accounts:
            try:
                save_accounts(accounts[:total])
            except Exception:
                pass

    if len(accounts) > total:
        accounts = accounts[:total]

    if not accounts:
        print()
        err("No accounts created.")
        return

    print()
    ok(f"Registered & Verified {C.WHT}{len(accounts)}{C.R} {region} account(s) in {C.AQUA}{time.time()-start_reg:.1f}s{C.R}.")

    joined = sum(1 for a in accounts if a.get("actions", {}).get("clan_joined"))
    if clan_id:
        missed = [
            a for a in accounts
            if not a.get("actions", {}).get("clan_joined")
            and not a.get("actions", {}).get("clan_fatal")
        ]
        if missed:
            print()
            info(f"Retrying guild join for {len(missed)} pending account(s)...")
            cur_vc = vc_state["vc"]
            cur_rel = cur_vc[0] if cur_vc else rel_ver
            with ThreadPoolExecutor(max_workers=min(len(missed), 20)) as ex:
                futures = {
                    ex.submit(
                        _join_sync,
                        a["uid"],
                        a["password"],
                        clan_id,
                        region,
                        a.get("jwt_token"),
                        None,
                        cur_rel,
                        a.get("name"),
                        cur_vc,
                    ): a
                    for a in missed
                }
                for fut in as_completed(futures):
                    a = futures[fut]
                    success, detail = fut.result()
                    if success:
                        joined += 1
                        a["clan_id"] = str(clan_id)
                        a.setdefault("actions", {})["clan_joined"] = True
                        shown = detail or a.get("name") or a["uid"]
                        print(f"  {C.LIME}✔{C.R} Guild Joined (Retry): {C.WHT}{shown}{C.R} ({a['uid']})", flush=True)
                    else:
                        reason = detail or "Join failed"
                        print(f"  {C.RED}✘{C.R} Failed ({a['uid']}): {C.YLW}{reason}{C.R}", flush=True)

    j_add, j_tot, t_add, t_tot = save_accounts(accounts)

    n_acc = len(accounts)

    summary_lines = [
        f"{C.LIME}Region{C.R}            : {C.AQUA}{region}{C.R} ({rel_ver} / {remote_v})",
        f"{C.LIME}Accounts Created{C.R}  : {C.WHT}{n_acc}{C.R} (In-Game Verified)",
    ]
    if clan_id:
        summary_lines.append(f"{C.LIME}Guild Joined{C.R}      : {C.LIME}{joined}/{n_acc}{C.R}")
    summary_lines.extend([
        f"{C.LIME}accounts.json{C.R}     : {C.LIME}+{j_add} (Total: {j_tot}){C.R}",
        f"{C.LIME}accounts.txt{C.R}      : {C.CYN}+{t_add} (Total: {t_tot}){C.R}",
        f"{C.LIME}Time Taken{C.R}        : {C.CYN}{time.time()-start_reg:.1f}s{C.R}",
    ])

    print()
    box("📊 FINAL SUMMARY", summary_lines, color=C.GRN)
    print()
    print(f"  {C.LIME}✨ All done! Saved to accounts.txt & accounts.json.{C.R}\n", flush=True)
'''


_SAVE_OVERRIDE_SRC = r'''
def save_accounts(accounts):
    base_dir = os.getcwd()
    account_json_path = os.path.join(base_dir, "accounts.json")
    account_txt_path = os.path.join(base_dir, "accounts.txt")

    existing = []
    if os.path.exists(account_json_path):
        try:
            with open(account_json_path, "r", encoding="utf-8") as f:
                loaded = json.load(f)
                if isinstance(loaded, list):
                    existing = loaded
        except Exception:
            existing = []

    existing_by_uid = {}
    for item in existing:
        if isinstance(item, dict) and "uid" in item:
            existing_by_uid[str(item["uid"])] = item

    json_added = 0
    for a in accounts:
        uid_s = str(a["uid"])
        if uid_s in existing_by_uid:
            if a.get("clan_id") and not existing_by_uid[uid_s].get("clan_id"):
                existing_by_uid[uid_s]["clan_id"] = str(a["clan_id"])
            continue
        clean_entry = {k: v for k, v in a.items() if k not in ("actions", "_surl", "_rel_ver")}
        existing.append(clean_entry)
        existing_by_uid[uid_s] = clean_entry
        json_added += 1

    tmp_json = account_json_path + ".tmp"
    with open(tmp_json, "w", encoding="utf-8") as f:
        json.dump(existing, f, indent=2, ensure_ascii=False)
    os.replace(tmp_json, account_json_path)

    txt_entries = []
    if os.path.exists(account_txt_path):
        try:
            with open(account_txt_path, "r", encoding="utf-8") as f:
                raw_txt = f.read().strip()
            if raw_txt.startswith("["):
                loaded_txt = json.loads(raw_txt)
                if isinstance(loaded_txt, list):
                    for item in loaded_txt:
                        if isinstance(item, dict) and "uid" in item and "password" in item:
                            txt_entries.append({
                                "uid": str(item["uid"]),
                                "password": str(item["password"]),
                            })
            else:
                for line in raw_txt.splitlines():
                    if ":" in line:
                        u_part, p_part = line.strip().split(":", 1)
                        if u_part:
                            txt_entries.append({"uid": u_part, "password": p_part})
        except Exception:
            txt_entries = []

    have_txt = {entry["uid"] for entry in txt_entries}
    txt_added = 0
    for a in accounts:
        u = str(a["uid"])
        if u in have_txt:
            continue
        txt_entries.append({
            "uid": u,
            "password": str(a["password"]),
        })
        have_txt.add(u)
        txt_added += 1

    tmp_txt = account_txt_path + ".tmp"
    with open(tmp_txt, "w", encoding="utf-8") as f:
        json.dump(txt_entries, f, indent=2, ensure_ascii=False)
    os.replace(tmp_txt, account_txt_path)

    return json_added, len(existing), txt_added, len(txt_entries)
'''


_GUILD_OVERRIDE_SRC = r'''
CLAN_JOIN_API = ""
_ORIG_EXTRACT_ML = extract_major_login
_ORIG_CHECK_VERSION = check_version
_SURL_BY_JWT = {}
_SURL_LOCK = threading.Lock()
_MIRROR_POOLS = {}
_MIRROR_LOCK = threading.Lock()
_VERSION_CACHE = {}
_APPV_STATE = {"ver": FALLBACK_APP_VERSION, "started": False}
_THREAD_LOCAL = threading.local()

_BACKUP_MAJOR_HOSTS = [
    FALLBACK_MAJOR_BASE,
    "https://loginbp.ggpolarbear.com",
    "https://loginbp.ggblueshark.com",
]
_BACKUP_API_HOSTS = [
    FALLBACK_API_BASE,
]


def _get_thread_session():
    s = getattr(_THREAD_LOCAL, "session", None)
    if s is None:
        s = requests.Session()
        s.verify = False
        from requests.adapters import HTTPAdapter
        from urllib3.util.retry import Retry
        r = Retry(total=0, connect=0, read=0, redirect=0, status=0,
                  backoff_factor=0.0, status_forcelist=[], allowed_methods=None)
        ad = HTTPAdapter(max_retries=r, pool_connections=64, pool_maxsize=64)
        s.mount("https://", ad)
        s.mount("http://", ad)
        _THREAD_LOCAL.session = s
    return s


def _reset_thread_session():
    s = getattr(_THREAD_LOCAL, "session", None)
    if s is not None:
        try:
            s.close()
        except Exception:
            pass
        _THREAD_LOCAL.session = None


def _bg_refresh_app_version():
    if _APPV_STATE["started"] or not play_scraper:
        return
    _APPV_STATE["started"] = True
    def _run():
        try:
            av = play_scraper("com.dts.freefireth").get("version")
            if av:
                _APPV_STATE["ver"] = av
        except Exception:
            pass
    threading.Thread(target=_run, daemon=True).start()


def _dedup_urls(urls):
    seen = set()
    out = []
    for u in urls:
        s = str(u or "").strip().rstrip("/")
        if not s:
            continue
        if not s.startswith(("http://", "https://")):
            s = "https://" + s
        if s not in seen:
            seen.add(s)
            out.append(s)
    return out


def check_version(region="BD", force_refresh=False):
    region_up = str(region or "BD").upper()
    if not force_refresh:
        with _MIRROR_LOCK:
            cached = _VERSION_CACHE.get(region_up)
            if cached and (time.time() - cached["ts"] < 600.0):
                return cached["vc"]

    _bg_refresh_app_version()
    appv = _APPV_STATE["ver"] or FALLBACK_APP_VERSION

    aliases = list(REGION_ALIASES.get(region_up, [region_up]))
    for extra in ("BD", "IND", "ID", "SG"):
        if extra not in aliases:
            aliases.append(extra)

    found_primary = None
    major_candidates = []
    api_candidates = []

    for reg_code in aliases:
        lang = REGION_LANG_MAP.get(reg_code, "en")
        url = (
            f"https://version.ggwhitehawk.com/live/ver.php?version={appv}&lang={lang}"
            f"&device=android&channel=android&appstore=googleplay&region={reg_code}"
            f"&whitelist_version=1.3.0&whitelist_sp_version=1.0.0"
        )
        try:
            r = requests.get(url, timeout=4, verify=False)
            if r.status_code != 200:
                continue
            j = r.json()
            su = (j.get("server_url") or "").strip().rstrip("/")
            gops = [u.strip().rstrip("/") for u in (j.get("gop_url") or "").split(";") if u.strip()]
            if su:
                major_candidates.append(su)
            api_candidates.extend(gops)
            if su:
                rel = j.get("latest_release_version") or FALLBACK_RELEASE_VERSION
                rv = j.get("remote_version") or appv
                gop1 = gops[0] if gops else FALLBACK_API_BASE
                found_primary = (rel, rv, su, gop1, appv)
                break
        except Exception:
            pass

    if found_primary is None:
        found_primary = (
            FALLBACK_RELEASE_VERSION,
            appv or FALLBACK_APP_VERSION,
            FALLBACK_MAJOR_BASE,
            FALLBACK_API_BASE,
            appv or FALLBACK_APP_VERSION,
        )

    major_pool = _dedup_urls(major_candidates + [found_primary[2]] + _BACKUP_MAJOR_HOSTS)
    api_pool = _dedup_urls(api_candidates + [found_primary[3]] + _BACKUP_API_HOSTS)

    with _MIRROR_LOCK:
        _MIRROR_POOLS[region_up] = {
            "api_bases": api_pool,
            "major_bases": major_pool,
            "updated_at": time.time(),
        }
        _VERSION_CACHE[region_up] = {"vc": found_primary, "ts": time.time()}
    return found_primary


def _get_mirrors(region, vc):
    region_up = str(region or "BD").upper()
    with _MIRROR_LOCK:
        entry = _MIRROR_POOLS.get(region_up)
        if entry:
            return list(entry["api_bases"]), list(entry["major_bases"])
    rel_ver, remote_v, major_base, api_base, appv = vc or (
        FALLBACK_RELEASE_VERSION,
        FALLBACK_APP_VERSION,
        FALLBACK_MAJOR_BASE,
        FALLBACK_API_BASE,
        FALLBACK_APP_VERSION,
    )
    return _dedup_urls([api_base] + _BACKUP_API_HOSTS), _dedup_urls([major_base] + _BACKUP_MAJOR_HOSTS)


def _promote_mirror(region, kind, good_base):
    region_up = str(region or "BD").upper()
    with _MIRROR_LOCK:
        entry = _MIRROR_POOLS.get(region_up)
        if not entry:
            return
        lst = entry.get(kind, [])
        if good_base in lst and lst[0] != good_base:
            lst.remove(good_base)
            lst.insert(0, good_base)


def _post_with_failover(session, bases, path, headers_builder, data, timeout=10):
    saw_rate_limit = False
    last_resp = None
    for idx, base in enumerate(bases):
        url = f"{base}{path}"
        hdrs = headers_builder(base)
        for retry in range(2):
            try:
                r = session.post(url, headers=hdrs, data=data, timeout=timeout, verify=False)
                last_resp = r
                if r.status_code in (429, 503):
                    saw_rate_limit = True
                    break
                if r.status_code in (500, 502, 504):
                    if retry == 0:
                        time.sleep(0.15)
                        continue
                    break
                return "OK", r, base
            except Exception:
                if retry == 0:
                    time.sleep(0.12)
                    continue
                break
        if idx < len(bases) - 1:
            time.sleep(0.05)
    if saw_rate_limit:
        return "RATE_LIMIT", last_resp, None
    return "ERR", last_resp, None


def extract_major_login(ml_resp):
    res = _ORIG_EXTRACT_ML(ml_resp)
    if isinstance(res, dict) and res.get("jwt") and res.get("url"):
        u = str(res["url"]).strip()
        if not u.startswith(("http://", "https://")):
            u = "https://" + u
        u = u.rstrip("/")
        with _SURL_LOCK:
            _SURL_BY_JWT[res["jwt"]] = u
    return res


def _extract_join_error(resp):
    if resp is None:
        return "No response"
    code = getattr(resp, "status_code", 0)
    raw = getattr(resp, "content", b"") or b""
    txt = raw.decode("utf-8", errors="ignore").strip()
    m = re.search(r"(BR_[A-Z0-9_]+|ERR_[A-Z0-9_]+)", txt)
    if m:
        return f"HTTP {code}: {m.group(1)}"
    if txt.startswith("{"):
        try:
            j = json.loads(txt)
            msg = j.get("message") or j.get("error") or j.get("code")
            if msg is not None:
                return f"HTTP {code}: {msg}"
        except Exception:
            pass
    if raw:
        for off in (0, 64, 32):
            if off < len(raw):
                try:
                    dp = dec_proto(raw[off:])
                    if dp:
                        for v in dp.values():
                            if isinstance(v, str) and ("BR_" in v or "ERR_" in v or len(v) > 2):
                                return f"HTTP {code}: {v}"
                except Exception:
                    pass
    if txt and len(txt) <= 80 and all(32 <= ord(ch) < 127 for ch in txt):
        return f"HTTP {code}: {txt}"
    return f"HTTP {code}"


def _post_request_join_clan(session, jwt, surl, rel_ver, clan_id):
    hdrs = _client_headers(jwt, surl, rel_ver)
    hdrs["x-ga-sv"] = str(int(time.time()))
    payload = encrypt_bytes(build_proto({1: int(clan_id)}))
    r = session.post(f"{surl}/RequestJoinClan", headers=hdrs, data=payload, timeout=15, verify=False)
    if r.status_code == 200:
        if r.content:
            txt = r.content.decode("utf-8", errors="ignore")
            m = re.search(r"(BR_[A-Z0-9_]+|ERR_[A-Z0-9_]+)", txt)
            if m:
                return False, m.group(1), r.status_code
        return True, "OK", 200
    return False, _extract_join_error(r), r.status_code


def _join_clan_immediate(session, jwt, surl, rel_ver, clan_id):
    try:
        cid_int = int(str(clan_id).strip())
    except Exception:
        return False, "Invalid Guild UID", True

    last_err = "Join failed"
    for attempt in range(3):
        try:
            ok_flag, msg, status = _post_request_join_clan(session, jwt, surl, rel_ver, cid_int)
            if ok_flag:
                return True, "OK", False
            last_err = msg
            if status in (429, 500, 502, 503, 504):
                if attempt < 2:
                    time.sleep(0.6 * (attempt + 1))
                continue
            return False, last_err, (400 <= status < 500 and status not in (401, 403, 408, 429))
        except Exception as exc:
            last_err = str(exc)[:60] or "Network error"
            if attempt < 2:
                time.sleep(0.6)
    return False, last_err, False


def _relogin_for_clan(session, uid, password, region="BD", vc=None):
    reg = str(region or "BD").upper()
    aliases = REGION_ALIASES.get(reg, [reg])
    if vc:
        rel_ver, remote_v, major_base, api_base, appv = vc
    else:
        rel_ver, remote_v, major_base, api_base, appv = check_version(reg)
    api_pool, major_pool = _get_mirrors(reg, (rel_ver, remote_v, major_base, api_base, appv))
    client_ver = remote_v or appv
    ua = random_ua(reg, appv)
    dev_id = _random_device_id()

    tok_payload = (
        '{"client_id":100067,"client_secret":"%s","client_type":2,'
        '"device_id":"%s","password":"%s","response_type":"token","uid":%s}'
    ) % (API_HEX_KEY, dev_id, password, uid)

    def _tok_hdr(base):
        th = dict(REG_HEADERS)
        th["Host"] = base.replace("https://", "").replace("http://", "").split("/")[0]
        th["User-Agent"] = ua
        th["Cookie"] = COOKIE
        th["Authorization"] = f"Signature {gen_signature(tok_payload)}"
        return th

    st, r, good_api = _post_with_failover(session, api_pool, "/api/v2/oauth/guest/token:grant", _tok_hdr, tok_payload, timeout=15)
    if st != "OK" or r is None or r.status_code != 200:
        code = getattr(r, "status_code", 0)
        return None, None, rel_ver, f"Auth HTTP {code or st}"
    _promote_mirror(reg, "api_bases", good_api)
    j = r.json()
    if j.get("code") != 0:
        return None, None, rel_ver, f"Auth code {j.get('code')}"
    access_token = j["data"]["access_token"]
    open_id = j["data"]["open_id"]

    enc_login, _ = build_majorlogin_payload(open_id, access_token, region=reg, client_ver=client_ver)
    if not enc_login:
        return None, None, rel_ver, "Login payload error"

    def _ml_hdr(_base):
        mh = dict(MAJOR_HEADERS)
        mh["User-Agent"] = ua
        mh["ReleaseVersion"] = str(rel_ver)
        mh["X-GA-SV"] = str(int(time.time()))
        mh["Authorization"] = f"Bearer {access_token}"
        return mh

    st, r, good_major = _post_with_failover(session, major_pool, "/MajorLogin", _ml_hdr, enc_login, timeout=15)
    if st != "OK" or r is None or r.status_code != 200:
        code = getattr(r, "status_code", 0)
        return None, None, rel_ver, f"MajorLogin HTTP {code or st}"
    _promote_mirror(reg, "major_bases", good_major)

    parsed = extract_major_login(r.content)
    jwt = parsed.get("jwt") if parsed else None
    surl = parsed.get("url") if parsed else None

    if not surl and jwt:
        ch_hdr = dict(MAJOR_HEADERS)
        ch_hdr["User-Agent"] = ua
        ch_hdr["ReleaseVersion"] = str(rel_ver)
        ch_hdr["X-GA-SV"] = str(int(time.time()))
        ch_hdr["Authorization"] = f"Bearer {jwt}"
        for reg_try in aliases:
            cr_enc = encrypt_bytes(build_proto({1: reg_try}))
            cr = session.post(f"{good_major}/ChooseRegion", headers=ch_hdr, data=cr_enc, timeout=15, verify=False)
            if cr.status_code == 200:
                r2 = session.post(f"{good_major}/MajorLogin", headers=_ml_hdr(good_major), data=enc_login, timeout=15, verify=False)
                p2 = extract_major_login(r2.content) if r2.status_code == 200 else None
                if p2 and p2.get("url"):
                    jwt = p2.get("jwt") or jwt
                    surl = p2["url"]
                    break

    if not jwt or not surl:
        return None, None, rel_ver, "Missing session URL"
    if not surl.startswith(("http://", "https://")):
        surl = "https://" + surl
    surl = surl.rstrip("/")

    gld_hdr = dict(MAJOR_HEADERS)
    gld_hdr["User-Agent"] = ua
    gld_hdr["ReleaseVersion"] = str(rel_ver)
    gld_hdr["X-GA-SV"] = str(int(time.time()))
    gld_hdr["Authorization"] = f"Bearer {jwt}"
    session.post(f"{surl}/GetLoginData", headers=gld_hdr, data=enc_login, timeout=15, verify=False)
    return jwt, surl, rel_ver, None


def register_one(region="BD", vc=None, opts=None):
    opts = opts or {}
    reg = str(region or "BD").upper()
    lang_reg = REGION_LANG_MAP.get(reg, "bn")
    aliases = REGION_ALIASES.get(reg, [reg])
    server_name = "INDIA" if reg == "IND" else "BANGLADESH"

    if vc:
        rel_ver, remote_v, major_base, api_base, appv = vc
    else:
        rel_ver, remote_v, major_base, api_base, appv = check_version(reg)
    client_ver = remote_v or appv
    api_pool, major_pool = _get_mirrors(reg, (rel_ver, remote_v, major_base, api_base, appv))

    session = _get_thread_session()
    try:
        name = _make_rownok_name()
        password = generate_password()
        ua = random_ua(reg, appv)
        dev_id = _random_device_id()

        # ── Step 1: guest:register (with mirror failover) ──
        reg_payload = '{"app_id":100067,"client_type":2,"password":"%s","source":2}' % password

        def _reg_hdr(base):
            rh = dict(REG_HEADERS)
            rh["Host"] = base.replace("https://", "").replace("http://", "").split("/")[0]
            rh["User-Agent"] = ua
            rh["Cookie"] = COOKIE
            rh["Authorization"] = f"Signature {gen_signature(reg_payload)}"
            return rh

        st, r, good_api = _post_with_failover(session, api_pool, "/api/v2/oauth/guest:register", _reg_hdr, reg_payload, timeout=10)
        if st == "RATE_LIMIT":
            return "RATE_LIMIT"
        if st != "OK" or r is None or r.status_code != 200:
            return None
        _promote_mirror(reg, "api_bases", good_api)
        j = r.json()
        if j.get("code") != 0:
            return None
        uid = j["data"]["uid"]

        # ── Step 2: token:grant (prefer working mirror first) ──
        tok_payload = (
            '{"client_id":100067,"client_secret":"%s","client_type":2,'
            '"device_id":"%s","password":"%s","response_type":"token","uid":%s}'
        ) % (API_HEX_KEY, dev_id, password, uid)

        def _tok_hdr(base):
            th = dict(REG_HEADERS)
            th["Host"] = base.replace("https://", "").replace("http://", "").split("/")[0]
            th["User-Agent"] = ua
            th["Cookie"] = COOKIE
            th["Authorization"] = f"Signature {gen_signature(tok_payload)}"
            return th

        ordered_api = [good_api] + [u for u in api_pool if u != good_api]
        st, r, _ = _post_with_failover(session, ordered_api, "/api/v2/oauth/guest/token:grant", _tok_hdr, tok_payload, timeout=10)
        if st == "RATE_LIMIT":
            return "RATE_LIMIT"
        if st != "OK" or r is None or r.status_code != 200:
            return None
        j = r.json()
        if j.get("code") != 0:
            return None
        access_token = j["data"]["access_token"]
        open_id = j["data"]["open_id"]

        # ── Step 3: MajorRegister (with mirror failover) ──
        proto = build_proto({
            1: name, 2: access_token, 3: open_id, 5: 102000007, 6: 4, 7: 1, 13: 1,
            14: build_field_14(open_id), 15: lang_reg, 16: 1, 22: FIELD_22,
        })
        enc_reg = encrypt_bytes(proto)

        def _maj_hdr(_base):
            mh = dict(MAJOR_HEADERS)
            mh["User-Agent"] = ua
            mh["ReleaseVersion"] = str(rel_ver)
            mh["X-GA-SV"] = str(int(time.time()))
            mh["Authorization"] = f"Bearer {access_token}"
            return mh

        st, r, good_major = _post_with_failover(session, major_pool, "/MajorRegister", _maj_hdr, enc_reg, timeout=10)
        if st == "RATE_LIMIT":
            return "RATE_LIMIT"
        if st != "OK" or r is None or r.status_code != 200:
            return None
        _promote_mirror(reg, "major_bases", good_major)

        # ── Step 4: MajorLogin ──
        enc_login, used_ip = build_majorlogin_payload(open_id, access_token, region=reg, client_ver=client_ver)
        if not enc_login:
            return None
        ordered_major = [good_major] + [u for u in major_pool if u != good_major]
        st, r, active_major = _post_with_failover(session, ordered_major, "/MajorLogin", _maj_hdr, enc_login, timeout=10)
        if st == "RATE_LIMIT":
            return "RATE_LIMIT"
        if st != "OK" or r is None or r.status_code != 200:
            return None

        parsed = extract_major_login(r.content)
        if parsed and parsed.get("jwt"):
            token = parsed["jwt"]
            surl = parsed.get("url")
            acc_id = parsed.get("account_id")
        else:
            m = re.search(rb"eyJ[A-Za-z0-9_\-]+\.[A-Za-z0-9_\-]+\.[A-Za-z0-9_\-]+", r.content)
            if not m:
                return None
            token = m.group(0).decode("utf-8", errors="ignore")
            surl = None
            acc_id = None

        # ── ChooseRegion (if needed) ──
        if not surl:
            chosen = None
            ch_hdr = dict(MAJOR_HEADERS)
            ch_hdr["User-Agent"] = ua
            ch_hdr["ReleaseVersion"] = str(rel_ver)
            ch_hdr["X-GA-SV"] = str(int(time.time()))
            ch_hdr["Authorization"] = f"Bearer {token}"
            for reg_try in aliases:
                cr_enc = encrypt_bytes(build_proto({1: reg_try}))
                cr = session.post(f"{active_major}/ChooseRegion", headers=ch_hdr, data=cr_enc, timeout=10, verify=False)
                if cr.status_code == 200:
                    chosen = reg_try
                    break
            if not chosen:
                return None
            time.sleep(0.05)
            r2 = session.post(f"{active_major}/MajorLogin", headers=_maj_hdr(active_major), data=enc_login, timeout=10, verify=False)
            p2 = extract_major_login(r2.content) if r2.status_code == 200 else None
            if p2 and p2.get("url"):
                token = p2.get("jwt") or token
                surl = p2["url"]
                acc_id = p2.get("account_id") or acc_id
            else:
                return None

        if not surl.startswith(("http://", "https://")):
            surl = "https://" + surl
        surl = surl.rstrip("/")

        # ── Step 5: GetLoginData (In-Game Verify) ──
        gld_hdr = dict(MAJOR_HEADERS)
        gld_hdr["User-Agent"] = ua
        gld_hdr["ReleaseVersion"] = str(rel_ver)
        gld_hdr["X-GA-SV"] = str(int(time.time()))
        gld_hdr["Authorization"] = f"Bearer {token}"
        gr = session.post(f"{surl}/GetLoginData", headers=gld_hdr, data=enc_login, timeout=10, verify=False)
        if gr.status_code in (429, 503):
            return "RATE_LIMIT"
        if gr.status_code != 200 or not gr.content:
            return None

        ld = None
        for off in [0, 64, 48, 32, 80, 16, 128, 8, 96]:
            if off >= len(gr.content):
                continue
            c = dec_proto(gr.content[off:])
            if c and len(c) >= 3:
                ld = c
                break
        if not ld:
            return None

        try:
            level = int(ld.get(6, 1) or 1)
        except Exception:
            level = 1
        acc_id = acc_id or ld.get(1) or ld.get(5)

        if not acc_id:
            try:
                pb = token.split(".")[1]
                pad_ = "=" * (4 - len(pb) % 4)
                dj = json.loads(base64.urlsafe_b64decode(pb + pad_))
                acc_id = dj.get("account_id") or dj.get("external_id") or dj.get("uid")
            except Exception:
                acc_id = None
        if not acc_id:
            return None

        # ── Step 6: Immediate Actions + Instant Guild Join using same JWT ──
        act = {}
        if opts.get("bio"):
            act["bio"] = _do_bio(session, token, surl, rel_ver, opts["bio"])
        if opts.get("c_bundle"):
            act["c_bundle"] = _do_c_bundle(session, token, surl, rel_ver)
        if opts.get("emote"):
            act["emote"] = _do_emote(session, token, surl, rel_ver)
        if opts.get("friend_uid"):
            act["friend"] = _do_friend(session, token, surl, rel_ver, opts["friend_uid"])

        out_entry = {
            "uid": str(uid),
            "password": password,
            "account_id": str(acc_id),
            "name": name,
            "region": reg,
            "server": server_name,
            "level": level,
            "ip": used_ip,
            "device_id": dev_id,
            "jwt_token": token,
            "actions": act,
            "date_created": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
        }

        if opts.get("clan_id"):
            ok_clan, clan_msg, is_fatal = _join_clan_immediate(session, token, surl, rel_ver, opts["clan_id"])
            act["clan_joined"] = ok_clan
            act["clan_msg"] = clan_msg
            act["clan_fatal"] = is_fatal
            if ok_clan:
                out_entry["clan_id"] = str(opts["clan_id"])

        return out_entry
    except Exception:
        _reset_thread_session()
        return None


def _join_sync(uid, password, clan_id, region="BD", jwt_token=None, surl=None, rel_ver=None, nick=None, vc=None):
    display_name = str(nick or uid)
    try:
        cid_int = int(str(clan_id).strip())
    except Exception:
        return False, "Invalid Guild UID"

    session = make_session()
    try:
        cur_jwt = jwt_token
        with _SURL_LOCK:
            cur_surl = surl or (_SURL_BY_JWT.get(cur_jwt) if cur_jwt else None)
        cur_rel = rel_ver or (vc[0] if vc else FALLBACK_RELEASE_VERSION)
        last_err = "Join failed"

        for attempt in range(3):
            try:
                if not cur_jwt or not cur_surl:
                    cur_jwt, cur_surl, cur_rel, auth_err = _relogin_for_clan(session, uid, password, region, vc)
                    if not cur_jwt or not cur_surl:
                        last_err = auth_err or "Login failed"
                        if attempt < 2:
                            time.sleep(1.0)
                        continue

                ok_flag, msg, status = _post_request_join_clan(session, cur_jwt, cur_surl, cur_rel, cid_int)
                if ok_flag:
                    return True, display_name

                last_err = msg
                if status in (401, 403):
                    cur_jwt = None
                    cur_surl = None
                    if attempt < 2:
                        time.sleep(0.5)
                    continue
                if status in (429, 500, 502, 503, 504):
                    if attempt < 2:
                        time.sleep(1.2)
                    continue
                return False, last_err
            except Exception as exc:
                last_err = str(exc)[:60] or "Network error"
                if attempt < 2:
                    time.sleep(1.0)

        return False, last_err
    finally:
        try:
            session.close()
        except Exception:
            pass


async def _join_async(uid, password, clan_id, region="BD"):
    return _join_sync(uid, password, clan_id, region)
'''


def _brand_patch(src: str) -> str:
    replacements = [
        (_b.b64decode(b"X0FSSVlBTl9TVFlMSVpFRCA9ICJByoDJqsqP4bSAybQi").decode("utf-8"), '_ROWNOK_STYLIZED = "Rᴏᴡɴᴏᴋ"'),
        (_b.b64decode(b"X0FSSVlBTl9TVFlMSVpFRA==").decode("utf-8"), "_ROWNOK_STYLIZED"),
        (_b.b64decode(b"Rk9VS19CWV9BUklZQU5f").decode("utf-8"), "FOUK_BY_ROWNOK_"),
        (_b.b64decode(b"X21ha2VfYXJpeWFuX25hbWU=").decode("utf-8"), "_make_rownok_name"),
        (_b.b64decode(b"QVJJWUFOX0E5WA==").decode("utf-8"), "ROWNOK_A9X"),
    ]
    for old, new in replacements:
        src = src.replace(old, new)
    return src


def run_in_namespace(ns: dict):
    exec(compile(_UI_AND_MAIN_SRC, "<rownok_ui>", "exec"), ns)
    core_src = _brand_patch(_z.decompress(_b.b64decode(_OMEGA)).decode("utf-8"))
    exec(compile(core_src, "<rownok_core>", "exec"), ns)
    exec(compile(_SAVE_OVERRIDE_SRC, "<rownok_save>", "exec"), ns)
    exec(compile(_GUILD_OVERRIDE_SRC, "<rownok_guild>", "exec"), ns)
    ns["main"]()
