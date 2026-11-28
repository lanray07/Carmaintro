"""Localized supplemental workflow labels; kept separate from the frozen 224-string drafts."""
from pathlib import Path
from xml.sax.saxutils import escape
import xml.etree.ElementTree as ET

RES=Path(__file__).resolve().parents[1]/'app/src/main/res'
LABELS={
'values':['Save sharing choices','Load saved sharing choices','Replace document'],
'values-fr':['Enregistrer les choix de partage','Charger les choix de partage enregistrés','Remplacer le document'],
'values-es':['Guardar opciones de uso compartido','Cargar opciones de uso compartido guardadas','Reemplazar documento'],
'values-de':['Freigabeauswahl speichern','Gespeicherte Freigabeauswahl laden','Dokument ersetzen'],
'values-it':['Salva scelte di condivisione','Carica scelte di condivisione salvate','Sostituisci documento'],
'values-pt':['Guardar escolhas de partilha','Carregar escolhas de partilha guardadas','Substituir documento'],
'values-pt-rBR':['Salvar opções de compartilhamento','Carregar opções de compartilhamento salvas','Substituir documento'],
'values-nl':['Deelkeuzes opslaan','Opgeslagen deelkeuzes laden','Document vervangen'],
'values-sv':['Spara delningsval','Läs in sparade delningsval','Ersätt dokument'],
'values-pl':['Zapisz wybór udostępniania','Wczytaj zapisany wybór udostępniania','Zastąp dokument'],
'values-tr':['Paylaşım seçimlerini kaydet','Kayıtlı paylaşım seçimlerini yükle','Belgeyi değiştir'],
'values-in':['Simpan pilihan berbagi','Muat pilihan berbagi tersimpan','Ganti dokumen'],
'values-ja':['共有設定を保存','保存した共有設定を読み込む','書類を差し替え'],
'values-ko':['공유 설정 저장','저장한 공유 설정 불러오기','문서 교체'],
'values-b+zh+Hans':['保存分享选项','加载已保存的分享选项','替换文件'],
'values-b+zh+Hant':['儲存分享選項','載入已儲存的分享選項','取代檔案'],
'values-ar':['حفظ خيارات المشاركة','تحميل خيارات المشاركة المحفوظة','استبدال المستند'],
'values-hi':['साझा करने के विकल्प सहेजें','सहेजे साझाकरण विकल्प लोड करें','दस्तावेज़ बदलें']}
KEYS=['save_report_settings','load_report_settings','replace_document']
for folder,values in LABELS.items():
    path=RES/folder/'strings.xml';text=path.read_text(encoding='utf-8')
    existing={node.attrib['name'] for node in ET.fromstring(text)}
    rows=''.join(f'    <string name="{key}">{escape(value)}</string>\n' for key,value in zip(KEYS,values) if key not in existing)
    path.write_text(text.replace('</resources>',rows+'</resources>'),encoding='utf-8')
