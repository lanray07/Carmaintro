"""Codex-authored plural drafts. Human language review remains required."""
from pathlib import Path
from xml.sax.saxutils import escape

RES=Path(__file__).resolve().parents[1]/'app/src/main/res'
CATALOGS={
'es':({'one':'%1$d entrada registrada','other':'%1$d entradas registradas'},{'one':'%1$d documento justificativo guardado localmente','other':'%1$d documentos justificativos guardados localmente'}),
'de':({'one':'%1$d erfasster Eintrag','other':'%1$d erfasste Einträge'},{'one':'%1$d lokal gespeicherter Beleg','other':'%1$d lokal gespeicherte Belege'}),
'it':({'one':'%1$d voce registrata','other':'%1$d voci registrate'},{'one':'%1$d documento giustificativo salvato localmente','other':'%1$d documenti giustificativi salvati localmente'}),
'pt':({'one':'%1$d registo guardado','other':'%1$d registos guardados'},{'one':'%1$d comprovativo guardado localmente','other':'%1$d comprovativos guardados localmente'}),
'pt-rBR':({'one':'%1$d registro salvo','other':'%1$d registros salvos'},{'one':'%1$d comprovante salvo localmente','other':'%1$d comprovantes salvos localmente'}),
'nl':({'one':'%1$d vastgelegde registratie','other':'%1$d vastgelegde registraties'},{'one':'%1$d lokaal opgeslagen bewijsstuk','other':'%1$d lokaal opgeslagen bewijsstukken'}),
'pl':({'one':'%1$d zapisany wpis','few':'%1$d zapisane wpisy','many':'%1$d zapisanych wpisów','other':'%1$d zapisanego wpisu'},{'one':'%1$d dokument zapisany lokalnie','few':'%1$d dokumenty zapisane lokalnie','many':'%1$d dokumentów zapisanych lokalnie','other':'%1$d dokumentu zapisanego lokalnie'}),
'sv':({'one':'%1$d registrerad post','other':'%1$d registrerade poster'},{'one':'%1$d underlag sparat lokalt','other':'%1$d underlag sparade lokalt'}),
'ar':({f:'عدد السجلات المسجلة: %1$d' for f in ['zero','one','two','few','many','other']},{f:'عدد المستندات الداعمة المحفوظة محليًا: %1$d' for f in ['zero','one','two','few','many','other']}),
'hi':({'one':'%1$d दर्ज प्रविष्टि','other':'%1$d दर्ज प्रविष्टियाँ'},{'one':'%1$d सहायक दस्तावेज़ स्थानीय रूप से सहेजा गया','other':'%1$d सहायक दस्तावेज़ स्थानीय रूप से सहेजे गए'}),
'ja':({'other':'記録件数：%1$d'},{'other':'端末に保存された関連書類：%1$d件'}),
'ko':({'other':'기록 %1$d개'},{'other':'기기에 저장된 증빙 문서 %1$d개'}),
'b+zh+Hans':({'other':'已记录 %1$d 条'},{'other':'本地保存的证明文件：%1$d 份'}),
'b+zh+Hant':({'other':'已記錄 %1$d 筆'},{'other':'本機儲存的佐證文件：%1$d 份'}),
'tr':({'one':'%1$d kaydedilmiş kayıt','other':'%1$d kaydedilmiş kayıt'},{'one':'Yerel olarak saklanan %1$d destekleyici belge','other':'Yerel olarak saklanan %1$d destekleyici belge'}),
'in':({'other':'%1$d catatan tersimpan'},{'other':'%1$d dokumen pendukung disimpan secara lokal'})}
for folder,catalog in CATALOGS.items():
    target=RES/f'values-{folder}'
    if not (target/'strings.xml').exists():
        if (target/'plurals.xml').exists():(target/'plurals.xml').unlink()
        continue
    text='<resources>\n'
    for name,forms in zip(['record_count','supporting_document_count'],catalog):
        text+=f'    <plurals name="{name}">'+''.join(f'<item quantity="{form}">{escape(value)}</item>' for form,value in forms.items())+'</plurals>\n'
    (target/'plurals.xml').write_text(text+'</resources>\n',encoding='utf-8')
