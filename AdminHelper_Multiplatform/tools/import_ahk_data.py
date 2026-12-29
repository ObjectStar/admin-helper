#!/usr/bin/env python3
"""Best-effort importer for the legacy Admin Helper Data folder.
Unknown files are reported, never silently discarded or guessed into records.
"""
import json, sys, uuid
from pathlib import Path
from datetime import datetime, timezone

def uid(): return str(uuid.uuid4())
def now(): return datetime.now(timezone.utc).isoformat().replace('+00:00','Z')
def read_lines(path): return path.read_text(encoding='utf-8-sig').splitlines() if path.exists() else []
def decode(text): return text.replace('||BR||','\n')
def entry(title, body):
    stamp=now(); return {"id":uid(),"title":title.strip() or "Без назви","text":decode(body),"tags":[],"color":"#22C55E","highlightColor":"#FACC15","hotkey":None,"createdAt":stamp,"updatedAt":stamp}
def main(src,dst):
    root=Path(src); report={"source":str(root),"imported":0,"warnings":[],"unrecognizedFiles":[]}; folders=[]
    specs=[("1_Шпаргалки","cheatsheets.txt","Шпаргалки","cheat"),("2_Відповіді","replies.txt","Відповіді","reply"),("3_Мануал","manual.txt","Мануал","manual")]
    known=set()
    for dirname,filename,label,kind in specs:
        path=root/dirname/filename; known.add(path.resolve()); items=[]
        if path.exists():
            for n,line in enumerate(read_lines(path),1):
                if not line.strip(): continue
                if kind=='cheat' and '||SEP||' in line: title,body=line.split('||SEP||',1)
                elif kind=='manual':
                    parts=line.split('|',2)
                    if len(parts)<3:
                        report['warnings'].append(f'{path}:{n}: пропущено — очікується формат index|title|text'); continue
                    _,title,body=parts
                else: title,body=('Відповідь',line)
                items.append(entry(title,body))
        report['imported']+=len(items)
        folders.append({"id":uid(),"name":label,"sections":[{"id":uid(),"name":"Імпортовані","categories":[{"id":uid(),"name":"Загальні","entries":items}]}]})
    docs=root/'4_Документація'/'docs_sections.txt'; known.add(docs.resolve()); sections=[]
    if docs.exists():
        for n,line in enumerate(read_lines(docs),1):
            if '||SEC||' not in line:
                if line.strip(): report['warnings'].append(f'{docs}:{n}: невідомий формат рядка'); continue
            name,body=line.split('||SEC||',1); e=entry(name,body); report['imported']+=1
            sections.append({"id":uid(),"name":name.strip() or "Розділ","categories":[{"id":uid(),"name":"Загальні","entries":[e]}]})
    folders.append({"id":uid(),"name":"Документація","sections":sections or [{"id":uid(),"name":"Загальне","categories":[{"id":uid(),"name":"Загальні","entries":[]}]}]})
    for f in root.rglob('*'):
        if f.is_file() and f.resolve() not in known and f.suffix.lower() in {'.txt','.json','.md','.rtf','.csv'}:
            report['unrecognizedFiles'].append(str(f.relative_to(root)))
    data={"schemaVersion":2,"app":"AdminHelper","activeProfileId":"default","profiles":[{"id":"default","name":"Імпорт AHK","folders":folders}],"settings":{"alwaysOnTop":True,"autoSave":True,"autoTrimSpaces":True,"fontScale":1.0,"uiScale":1.0,"theme":"dark","characterLimit":2000,"screenshotFolder":""},"hotkeys":[],"trash":[],"updatedAt":now()}
    Path(dst).write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    Path(str(dst)+'.import-report.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(report,ensure_ascii=False,indent=2))
if __name__=='__main__':
    if len(sys.argv)!=3: raise SystemExit('Usage: python tools/import_ahk_data.py <Data-folder> <output.json>')
    main(sys.argv[1],sys.argv[2])
