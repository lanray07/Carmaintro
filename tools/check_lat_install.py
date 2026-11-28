"""Read-only preflight for the actual Amazon-distributed LAT installation.

Never installs, uninstalls, clears data, starts purchases or changes sandbox mode.
Does not collect account IDs, receipts, device serials or invitation tokens.
"""
import argparse
import datetime
import hashlib
import io
import json
import os
from pathlib import Path
import re
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[1]
PACKAGE = "com.carmaintro.app"
LAT_URL = b"https://carmaintro-amazon-lat-verification.lanraybanks.workers.dev/verify-amazon"
SANDBOX_URL = b"https://carmaintro-amazon-verification.lanraybanks.workers.dev/verify-amazon"


def inspect(adb, expected_version_code=None):
    def run(*args):
        return subprocess.check_output([adb, *args], timeout=60)

    lines = run("shell", "pm", "path", PACKAGE).decode().splitlines()
    path = next((line[8:] for line in lines if line.startswith("package:") and line.endswith("/base.apk")), None)
    if not path:
        raise RuntimeError("Carmaintro is not installed, or its base APK is unavailable")
    package = run("shell", "dumpsys", "package", PACKAGE).decode()
    version_code = int(re.search(r"versionCode=(\d+)", package).group(1))
    version_name = re.search(r"versionName=(\S+)", package).group(1)
    installers = run("shell", "pm", "list", "packages", "-i", PACKAGE).decode().splitlines()
    installer = next((line.split("installer=", 1)[1].strip() for line in installers
                      if line.startswith(f"package:{PACKAGE} ") and "installer=" in line), None)
    apk = run("exec-out", "cat", path)
    with zipfile.ZipFile(io.BytesIO(apk)) as archive:
        dex = b"".join(archive.read(name) for name in archive.namelist() if re.fullmatch(r"classes\d*\.dex", name))
        key = archive.read("assets/AppstoreAuthenticationKey.pem")
    checks = {
        "amazonInstaller": installer == "com.amazon.venezia",
        "nonDebuggable": "DEBUGGABLE" not in package,
        "sandboxDisabled": run("shell", "getprop", "debug.amazon.sandboxmode").decode().strip() in ("", "none"),
        "latEndpointEmbedded": LAT_URL in dex,
        "sandboxEndpointAbsent": SANDBOX_URL not in dex,
        "publicKeyMatches": key.replace(b"\r\n", b"\n") == (ROOT / "app/src/main/assets/AppstoreAuthenticationKey.pem").read_bytes().replace(b"\r\n", b"\n"),
    }
    if expected_version_code is not None:
        checks["expectedVersionCode"] = version_code == expected_version_code
    return {"checkedAt": datetime.datetime.now(datetime.timezone.utc).isoformat(),
            "versionName": version_name, "versionCode": version_code,
            "installer": installer, "apkSha256": hashlib.sha256(apk).hexdigest(),
            "checks": checks, "passed": all(checks.values()),
            "scope": "Installation provenance/configuration only; does not certify purchase or restore."}


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    sdk = Path(os.environ.get("ANDROID_HOME", str(Path.home() / "AppData/Local/Android/Sdk")))
    parser.add_argument("--adb", default=str(sdk / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb")))
    parser.add_argument("--output", type=Path, default=ROOT / "deliverables/reports/lat-installed-preflight.json")
    parser.add_argument("--expected-version-code", type=int, help="Fail if an older LAT build is still installed")
    args = parser.parse_args()
    report = inspect(args.adb, args.expected_version_code)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(report, indent=2))
    raise SystemExit(0 if report["passed"] else 1)
