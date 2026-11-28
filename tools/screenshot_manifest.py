from pathlib import Path
import csv
from PIL import Image

root=Path(__file__).resolve().parents[1]
folder=root/'deliverables/screenshots'
folder.mkdir(parents=True,exist_ok=True)
with (folder/'manifest.csv').open('w',newline='',encoding='utf-8') as stream:
    writer=csv.writer(stream)
    writer.writerow(['file','width','height','locale','device','api','build','app_version','purpose','store_package_status'])
    for path in sorted(folder.rglob('*.png')):
        with Image.open(path) as image:width,height=image.size
        locale='fr-FR' if '-fr' in path.stem or 'qa-fr' in str(path.parent) else 'en-GB'
        writer.writerow([str(path.relative_to(root)),width,height,locale,'KFTRWI',28,'PS7331.4463N','0.1.0','QA capture; fictional data','NOT TESTED'])
print('Wrote manifest for existing real app screenshot files only.')
