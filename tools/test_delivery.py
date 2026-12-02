import unittest
from package_delivery import ROOT,include_source

class DeliveryPrivacyTests(unittest.TestCase):
    def test_private_configuration_and_signing_material_are_excluded(self):
        for name in ['server/.dev.vars','server/.dev.vars.production','.env','.env.local','server/.env.production','signing/release.jks','signing/password.dpapi','signing/recovery.crmsigning','certs/private.pem','certs/private.key','signing/apple.p12','server/.wrangler/state/secret.json']:
            with self.subTest(name=name):self.assertFalse(include_source(ROOT/name))
    def test_public_configuration_and_required_app_key_are_included(self):
        for name in ['.env.example','server/.env.example','server/wrangler.jsonc','app/src/main/assets/AppstoreAuthenticationKey.pem']:
            with self.subTest(name=name):self.assertTrue(include_source(ROOT/name))
    def test_runtime_caches_and_generated_output_are_excluded(self):
        for name in ['node_modules/tool.js','.kotlin/session','app/build/output.apk','output/pdf/file.pdf','deliverables/android/source.zip']:
            with self.subTest(name=name):self.assertFalse(include_source(ROOT/name))

if __name__=='__main__':unittest.main()
