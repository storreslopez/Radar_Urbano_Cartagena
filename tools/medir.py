# Proyecto final de Programación Orientada a Objetos, periodo 2026-2
# Universidad de Cartagena, Programa de Ingeniería de Sistemas
# Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
"""Obtiene cobertura real por paquete y referencias de métodos en el código."""
from pathlib import Path
import csv,re
from collections import defaultdict
b=Path(__file__).resolve().parents[1]
autores=', '.join((b/'INTEGRANTES.md').read_text(encoding='utf8').splitlines())
valores=defaultdict(lambda:[0,0])
for r in csv.DictReader((b/'target/site/jacoco/jacoco.csv').open(encoding='utf8')):
    capa=r['PACKAGE'].split('radar')[-1].strip('.').split('.')[0]
    if r['CLASS'].endswith('Presenter'):capa='presentadores'
    if capa not in ('domain','service','location','geo','io','presentadores'):continue
    x=valores[capa]
    x[0]+=int(r['LINE_COVERED'])
    x[1]+=int(r['LINE_MISSED'])
rows=['# Cobertura de líneas',autores,'','|Capa|Cubiertas|Total|Porcentaje|','|---|---:|---:|---:|']
for k,(c,m) in sorted(valores.items()):
    rows.append(f'|{k}|{c}|{c+m}|{100*c/(c+m):.1f} %|')
    assert c/(c+m)>.70
(b/'docs/COBERTURA.md').write_text('\n'.join(rows)+'\n',encoding='utf8')
lines=['# Referencias de implementación',autores,'','Líneas en la versión 1.0.0.','','|Fuente|Método|Línea|','|---|---|---:|']
for file in sorted((b/'src').rglob('*.java')):
    for n,l in enumerate(file.read_text(encoding='utf8').splitlines(),1):
        m=re.match(r'\s*(?:public |protected |private |static |default )+[\w<>, ?]+ (\w+)\(',l)
        if m:lines.append(f'|{file.name}|{m[1]}|{n}|')
(b/'docs/REFERENCIAS.md').write_text('\n'.join(lines)+'\n',encoding='utf8')
