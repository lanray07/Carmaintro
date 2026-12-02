"""Owner-approved operator/contact, with Codex-written UI translation drafts."""
from pathlib import Path
import re
from xml.sax.saxutils import escape

RES=Path(__file__).resolve().parents[1]/'app/src/main/res'
TEXT={
'values':('Privacy policy','Could not open the privacy policy. Contact %1$s.'),
'values-fr':('Politique de confidentialité','Impossible d’ouvrir la politique de confidentialité. Contactez %1$s.'),
'values-es':('Política de privacidad','No se pudo abrir la política de privacidad. Contacta con %1$s.'),
'values-de':('Datenschutzerklärung','Die Datenschutzerklärung konnte nicht geöffnet werden. Kontakt: %1$s.'),
'values-it':('Informativa sulla privacy','Impossibile aprire l’informativa sulla privacy. Contatta %1$s.'),
'values-pt':('Política de privacidade','Não foi possível abrir a política de privacidade. Contacte %1$s.'),
'values-pt-rBR':('Política de privacidade','Não foi possível abrir a política de privacidade. Entre em contato com %1$s.'),
'values-nl':('Privacybeleid','Het privacybeleid kan niet worden geopend. Neem contact op via %1$s.'),
'values-pl':('Polityka prywatności','Nie udało się otworzyć polityki prywatności. Kontakt: %1$s.'),
'values-sv':('Integritetspolicy','Det gick inte att öppna integritetspolicyn. Kontakta %1$s.'),
'values-ar':('سياسة الخصوصية','تعذر فتح سياسة الخصوصية. للتواصل: %1$s.'),
'values-hi':('गोपनीयता नीति','गोपनीयता नीति नहीं खुल सकी। संपर्क करें: %1$s.'),
'values-ja':('プライバシーポリシー','プライバシーポリシーを開けませんでした。お問い合わせ先：%1$s。'),
'values-ko':('개인정보 처리방침','개인정보 처리방침을 열 수 없습니다. 문의: %1$s.'),
'values-b+zh+Hans':('隐私政策','无法打开隐私政策。请联系：%1$s。'),
'values-b+zh+Hant':('隱私權政策','無法開啟隱私權政策。請聯絡：%1$s。'),
'values-tr':('Gizlilik politikası','Gizlilik politikası açılamadı. İletişim: %1$s.'),
'values-in':('Kebijakan privasi','Kebijakan privasi tidak dapat dibuka. Hubungi %1$s.')}

if __name__=='__main__':
    for folder,values in TEXT.items():
        path=RES/folder/'strings.xml'
        document=path.read_text(encoding='utf-8')
        for key,value in zip(('privacy_policy_label','privacy_policy_unavailable'),values):
            row=f'    <string name="{key}">{escape(value).replace(chr(39),chr(92)+chr(39))}</string>'
            if f'name="{key}"' in document:
                document=re.sub(r'    <string name="'+key+r'">.*?</string>',lambda _:row,document)
            else:document=document.replace('</resources>',row+'\n</resources>')
        path.write_text(document,encoding='utf-8')
    print(f'Prepared privacy-link UI drafts in {len(TEXT)} resource folders.')
