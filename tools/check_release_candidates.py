"""Verify signed LAT/production APK separation without installing or purchasing."""
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[1]
CERT = 'e50bf5015b9cab40ea0c076fe890ef65548fbada8b81bc9ecd13aa1750ecfd96'
COMPOSE_UI_VERSION = '1.8.3'  # Includes constraint-based full-screen dialog measurement.
HOSTS = {
    'lat': 'https://carmaintro-amazon-lat-verification.lanraybanks.workers.dev/verify-amazon',
    'production': 'https://carmaintro-amazon-production-verification.lanraybanks.workers.dev/verify-amazon',
    'sandbox': 'https://carmaintro-amazon-verification.lanraybanks.workers.dev/verify-amazon',
}


def main():
    sdk = Path(os.environ.get('ANDROID_HOME', Path.home() / 'AppData/Local/Android/Sdk'))
    build_tools = sdk / 'build-tools/36.0.0'
    signer = build_tools / ('apksigner.bat' if os.name == 'nt' else 'apksigner')
    aapt = build_tools / ('aapt2.exe' if os.name == 'nt' else 'aapt2')
    source = (ROOT / 'app/build.gradle.kts').read_text(encoding='utf-8')
    expected_name = re.search(r'versionName\s*=\s*"([^"]+)"', source).group(1)
    expected_code = re.search(r'versionCode\s*=\s*(\d+)', source).group(1)
    public_key = (ROOT / 'app/src/main/assets/AppstoreAuthenticationKey.pem').read_bytes()
    result = {'version_name': expected_name, 'version_code': int(expected_code), 'artifacts': []}
    for mode, relative in [('lat', 'lat/Carmaintro-LAT.apk'), ('production', 'production/Carmaintro-production.apk')]:
        apk = ROOT / 'deliverables/android' / relative
        signature = subprocess.check_output([str(signer), 'verify', '--print-certs', str(apk)], text=True)
        cert = re.search(r'certificate SHA-256 digest:\s*([a-fA-F0-9]+)', signature).group(1).lower()
        assert cert == CERT, f'{mode}: unexpected owner signing certificate'
        badging = subprocess.check_output([str(aapt), 'dump', 'badging', str(apk)], text=True, encoding='utf-8')
        assert "name='com.carmaintro.app'" in badging
        assert f"versionCode='{expected_code}'" in badging and f"versionName='{expected_name}'" in badging
        assert "minSdkVersion:'26'" in badging and "targetSdkVersion:'36'" in badging
        assert 'application-debuggable' not in badging, f'{mode}: debuggable release'
        with zipfile.ZipFile(apk) as archive:
            dex = b''.join(archive.read(name) for name in archive.namelist() if re.fullmatch(r'classes\d*\.dex', name))
            assert archive.read('assets/AppstoreAuthenticationKey.pem') == public_key
            compose_ui = archive.read('META-INF/androidx.compose.ui_ui.version').decode().strip()
            assert compose_ui == COMPOSE_UI_VERSION, f'{mode}: unexpected Compose UI version {compose_ui}'
        assert HOSTS[mode].encode() in dex, f'{mode}: expected verifier missing'
        for other, url in HOSTS.items():
            if other != mode:
                assert url.encode() not in dex, f'{mode}: incorrect {other} verifier embedded'
        result['artifacts'].append({'mode': mode, 'path': apk.relative_to(ROOT).as_posix(),
            'sha256': hashlib.sha256(apk.read_bytes()).hexdigest(), 'certificate_sha256': cert,
            'public_key_sha256': hashlib.sha256(public_key).hexdigest(), 'checks': 'PASS',
            'package': 'com.carmaintro.app', 'min_sdk': 26, 'target_sdk': 36,
            'compose_ui_version': compose_ui,
            'verification_url': HOSTS[mode], 'debuggable': False})
    output = ROOT / 'deliverables/reports/release-candidate-artifacts.json'
    output.write_text(json.dumps(result, indent=2) + '\n', encoding='utf-8')
    print(f'PASS: {expected_name} LAT/production signatures, versions, public keys and separate endpoints')


if __name__ == '__main__':
    main()
