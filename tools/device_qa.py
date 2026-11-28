"""ADB helpers for inspecting this app and explicitly invoked system export UI.

Run individual functions through Python while reviewing each observed UI state.
There is no automatic launch, tap, deletion, or account action on import.
"""
import os
from pathlib import Path
import re
import subprocess
import time
import xml.etree.ElementTree as ET

ADB=Path(os.environ.get('ANDROID_HOME',str(Path.home()/'AppData/Local/Android/Sdk')))/'platform-tools/adb.exe'

def adb(*args):
    return subprocess.run([str(ADB),*args],check=True,capture_output=True,text=True,encoding='utf-8').stdout

def hierarchy():
    adb('shell','uiautomator','dump','/sdcard/carmaintro-qa-hierarchy.xml')
    return ET.fromstring(adb('exec-out','cat','/sdcard/carmaintro-qa-hierarchy.xml'))

def inspect():
    root=hierarchy()
    for node in root.iter('node'):
        if node.get('text') or node.get('content-desc'):
            print({key:node.get(key) for key in ['text','content-desc','resource-id','class','package','bounds','enabled']})

def tap(text,package='com.carmaintro.app',contains=False):
    root=hierarchy()
    candidates=[]
    for node in root.iter('node'):
        if node.get('package')!=package or node.get('enabled')!='true':continue
        values=[node.get('text',''),node.get('content-desc','')]
        if not any((text in value if contains else text==value) for value in values):continue
        coordinates=list(map(int,re.findall(r'\d+',node.get('bounds',''))))
        if len(coordinates)==4 and coordinates[2]>coordinates[0] and coordinates[3]>coordinates[1]:candidates.append(coordinates)
    if len(candidates)!=1:raise RuntimeError(f'Expected one visible {text!r} in {package}; found {len(candidates)}')
    x1,y1,x2,y2=candidates[0]
    adb('shell','input','tap',str((x1+x2)//2),str((y1+y2)//2))

def type_demo(value):
    if not re.fullmatch(r'[A-Za-z0-9_.-]+',value):raise ValueError('Only fixed ASCII demonstration values are allowed')
    adb('shell','input','text',value)

if __name__=='__main__':inspect()
