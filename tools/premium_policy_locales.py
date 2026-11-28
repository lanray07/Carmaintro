"""Owner-approved policy copy; Codex-written translation drafts, not linguistic sign-off."""
from pathlib import Path
from xml.sax.saxutils import escape
import re

RES=Path(__file__).resolve().parents[1]/'app/src/main/res'
TEXT={
'values':'Free includes one vehicle and report previews. Premium adds more vehicles, PDF/CSV exports and encrypted backup creation. Existing records and backup restoration stay available without Premium.',
'values-fr':'La version gratuite inclut un véhicule et les aperçus des rapports. Premium ajoute des véhicules, les exports PDF/CSV et la création de sauvegardes chiffrées. Les données existantes et la restauration restent accessibles sans Premium.',
'values-es':'La versión gratuita incluye un vehículo y vistas previas de informes. Premium añade más vehículos, exportaciones PDF/CSV y copias de seguridad cifradas. Los registros existentes y la restauración siguen disponibles sin Premium.',
'values-de':'Kostenlos sind ein Fahrzeug und Berichtsvorschauen enthalten. Premium bietet weitere Fahrzeuge, PDF-/CSV-Exporte und das Erstellen verschlüsselter Sicherungen. Vorhandene Einträge und das Wiederherstellen bleiben ohne Premium verfügbar.',
'values-it':'La versione gratuita include un veicolo e le anteprime dei rapporti. Premium aggiunge altri veicoli, esportazioni PDF/CSV e la creazione di backup cifrati. I dati esistenti e il ripristino restano disponibili senza Premium.',
'values-pt':'A versão gratuita inclui um veículo e pré-visualizações dos relatórios. Premium acrescenta mais veículos, exportações PDF/CSV e a criação de cópias de segurança encriptadas. Os registos existentes e o restauro continuam disponíveis sem Premium.',
'values-pt-rBR':'A versão gratuita inclui um veículo e prévias dos relatórios. Premium permite mais veículos, exportações PDF/CSV e criação de backups criptografados. Os registros existentes e a restauração continuam disponíveis sem Premium.',
'values-nl':'Gratis omvat één voertuig en rapportvoorbeelden. Premium voegt meer voertuigen, PDF-/CSV-export en het maken van versleutelde back-ups toe. Bestaande gegevens en het herstellen van back-ups blijven zonder Premium beschikbaar.',
'values-pl':'Wersja bezpłatna obejmuje jeden pojazd i podgląd raportów. Premium dodaje kolejne pojazdy, eksport PDF/CSV i tworzenie zaszyfrowanych kopii zapasowych. Istniejące dane i przywracanie pozostają dostępne bez Premium.',
'values-sv':'Gratisversionen omfattar ett fordon och förhandsvisning av rapporter. Premium ger fler fordon, PDF-/CSV-export och möjlighet att skapa krypterade säkerhetskopior. Befintliga uppgifter och återställning är tillgängliga utan Premium.',
'values-ar':'تشمل النسخة المجانية مركبة واحدة ومعاينة التقارير. يتيح Premium إضافة مركبات أخرى وتصدير PDF وCSV وإنشاء نسخ احتياطية مشفرة. تظل السجلات الحالية واستعادة النسخ الاحتياطية متاحة دون Premium.',
'values-hi':'मुफ़्त संस्करण में एक वाहन और रिपोर्ट का पूर्वावलोकन शामिल है। Premium से अधिक वाहन, PDF/CSV निर्यात और एन्क्रिप्टेड बैकअप बनाना उपलब्ध होता है। मौजूदा रिकॉर्ड और बैकअप बहाल करना Premium के बिना भी उपलब्ध रहते हैं।',
'values-ja':'無料版では車両1台とレポートのプレビューを利用できます。Premiumでは車両の追加、PDF・CSVの書き出し、暗号化バックアップの作成が可能です。既存の記録とバックアップの復元はPremiumなしでも利用できます。',
'values-ko':'무료 버전에는 차량 1대와 보고서 미리보기가 포함됩니다. Premium에서는 차량 추가, PDF/CSV 내보내기, 암호화된 백업 생성이 가능합니다. 기존 기록과 백업 복원은 Premium 없이도 이용할 수 있습니다.',
'values-b+zh+Hans':'免费版支持一辆车和报告预览。Premium 支持添加更多车辆、导出 PDF/CSV 和创建加密备份。无需 Premium 也可访问现有记录和恢复备份。',
'values-b+zh+Hant':'免費版支援一輛車及報告預覽。Premium 支援新增更多車輛、匯出 PDF/CSV 及建立加密備份。無需 Premium 也可存取現有紀錄及還原備份。',
'values-tr':'Ücretsiz sürüm bir araç ve rapor önizlemelerini içerir. Premium ile daha fazla araç, PDF/CSV dışa aktarma ve şifreli yedek oluşturma sunulur. Mevcut kayıtlar ve yedek geri yükleme Premium olmadan da kullanılabilir.',
'values-in':'Versi gratis mencakup satu kendaraan dan pratinjau laporan. Premium menambahkan kendaraan lainnya, ekspor PDF/CSV, dan pembuatan cadangan terenkripsi. Catatan yang sudah ada dan pemulihan cadangan tetap tersedia tanpa Premium.'}

if __name__=='__main__':
    for folder,value in TEXT.items():
        path=RES/folder/'strings.xml'
        text=path.read_text(encoding='utf-8')
        row=f'    <string name="premium_access_note">{escape(value).replace(chr(39),chr(92)+chr(39))}</string>'
        if 'name="premium_access_note"' in text:
            text=re.sub(r'    <string name="premium_access_note">.*?</string>',lambda _:row,text)
        else:text=text.replace('</resources>',row+'\n</resources>')
        path.write_text(text,encoding='utf-8')

    # The current TTS action announces readiness; it does not narrate vehicle history.
    voice={
        'values':'Announce report readiness','values-fr':'Annoncer que le rapport est prêt',
        'values-es':'Anunciar que el informe está listo','values-de':'Berichtsbereitschaft ansagen',
        'values-it':'Annuncia che il rapporto è pronto','values-pt':'Anunciar que o relatório está pronto',
        'values-pt-rBR':'Anunciar que o relatório está pronto','values-nl':'Melden dat het rapport klaar is',
        'values-pl':'Odczytaj informację o gotowości raportu','values-sv':'Läs upp att rapporten är klar',
        'values-ar':'الإعلان عن جاهزية التقرير','values-hi':'रिपोर्ट तैयार होने की सूचना सुनाएँ',
        'values-ja':'レポートの準備完了を読み上げる','values-ko':'보고서 준비 완료 알림 읽기',
        'values-b+zh+Hans':'播报报告已准备就绪','values-b+zh+Hant':'播報報告已準備就緒',
        'values-tr':'Raporun hazır olduğunu seslendir','values-in':'Umumkan laporan siap'}
    # Regional overlays can override the base label even when the device uses
    # the same language. Keep any existing override aligned with its parent.
    for folder,parent in {'values-en-rUS':'values','values-en-rGB':'values',
                          'values-en-rAU':'values','values-fr-rCA':'values-fr',
                          'values-b+es+419':'values-es'}.items():
        voice[folder]=voice[parent]
    for folder,value in voice.items():
        path=RES/folder/'strings.xml'
        if not path.exists():
            continue
        text=path.read_text(encoding='utf-8')
        row=f'<string name="spoken_feedback">{escape(value)}</string>'
        path.write_text(re.sub(r'<string name="spoken_feedback">.*?</string>',lambda _:row,text),encoding='utf-8')
