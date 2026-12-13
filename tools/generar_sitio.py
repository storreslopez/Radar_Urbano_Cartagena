# Santiago Torres, Estiben Yesid, Jeishler Yepes
"""Compila la documentación como un HTML autónomo. Ejecutar con Python 3.10+."""
import base64
import json
import re
from pathlib import Path
from markdown_it import MarkdownIt
from verificar_encabezados import autores as AUTHORS

ROOT = Path(__file__).resolve().parents[1]
DOCS = ROOT / 'docs'
WEB = ROOT / 'tools' / 'web'
INDEX = DOCS / 'index.html'
MD = MarkdownIt('commonmark', {'html': False}).enable('table')
PAGES = {}
NAMES = {}
GROUPS = [
    ('Primeros pasos', '01 12 11 07 ERRORES'),
    ('Trabajo de campo', '05 MAPA UBICACION CONSULTA PRIORIDAD estados ZONAS 06 ARCHIVOS 08 PRIVACIDAD'),
    ('Desarrollo', '03 uml 04 10 AGREGAR_TIPO 02 09 COBERTURA REFERENCIAS'),
    ('Proyecto', '00 13 14 15 DATOS PENDIENTES THIRD_PARTY'),
    ('Decisiones técnicas', ' '.join(f'{n:04}' for n in range(1,10))),
]
TITLES = {
    'PRIORIDAD':'Calculadora de prioridad', 'estados':'Ciclo de un reporte',
    'uml':'Diagramas UML', '00':'Índice académico', 'ZONAS':'Puntos y zonas críticas',
    '13':'Guion de sustentación', '10':'SOLID y POO', 'MAPA':'Mapa sin conexión',
    'CONSULTA':'Filtros y búsqueda', 'ARCHIVOS':'Intercambio de archivos',
    '04':'Dominio y datos', 'DATOS':'Datos de demostración', 'REFERENCIAS':'Índice de métodos',
    '05':'Geolocalización y mapa',
    '12':'Instalación', '11':'Manual de usuario',
}
ALIASES = {'GUION_DEMO':'13','ESCENARIOS_CAPTURAS':'14','ARQUITECTURA':'03',
           'MODELO_DATOS':'04','SOLID_Y_POO':'10'}
FILES = sorted(DOCS.glob('*.md')) + sorted((DOCS/'adr').glob('*.md')) + [ROOT/'THIRD_PARTY.md']
# Un clon contiene la guía compilada. Las fuentes locales tienen preferencia.
if INDEX.exists():
    inicio = '<script id="content" type="application/json">'
    contenido = INDEX.read_text('utf8').partition(inicio)[2].partition('</script>')[0]
    existentes = json.loads(contenido)['pages']
    for _, ids in GROUPS:
        for key in ids.split():
            if key in existentes:
                PAGES[key] = existentes[key]
for path in FILES:
    key = path.stem.partition('-')[0]
    NAMES[path.name] = ALIASES.get(key,key)
for path in FILES:
    key = NAMES[path.name]
    if path.stem in ALIASES:
        continue
    title, _, body = path.read_text('utf8').partition('\n')
    assert title.startswith('# '),path
    body = body.lstrip().removeprefix(AUTHORS).strip()
    for filename,ident in NAMES.items():
        body = body.replace(']('+filename+')','](#'+ident+')')
    markup = MD.render(body)
    markup = re.sub(r'(?<![\w/])([\w-]+\.md)\b',lambda m: f'<a href="#{NAMES[m[1]]}">{m[1]}</a>' if m[1] in NAMES else m[0],markup)
    markup = re.sub(r'<table>(.*?)</table>',r'<div class="scroll"><table>\1</table></div>', markup,flags=re.S)
    PAGES[key]={'title':title[2:].strip(),'html':markup}
PAGES['estados']={'title':TITLES['estados'],'html':'<p>Ensaya las decisiones que se toman tras recibir un aviso. La simulación no modifica la base de datos.</p>'}
PAGES['uml']={'title':TITLES['uml'],'html':'<p>Elige una vista del sistema. Puedes ampliar los detalles o descargar el diagrama en formato vectorial.</p>'}
groups = []
for title,items in GROUPS:
    groups.append([title,items.split()])
    for key in items.split():
        PAGES[key].update(group=title,label=TITLES.get(key,PAGES[key]['title'].replace('ADR 00','')))
assert set(PAGES)=={i for _,items in groups for i in items},set(PAGES).symmetric_difference(i for _,items in groups for i in items)
for item in PAGES.values():
    for link in re.findall('href="([^"]+)"',item['html']):
        assert link.startswith(('https://','http://')) or link.startswith('#') and link[1:] in PAGES,link
def uri(path,mime):
    return 'data:'+mime+';base64,'+base64.b64encode(path.read_bytes()).decode()
diagrams={f.stem:uri(f,'image/svg+xml') for f in sorted((ROOT/'diagramas/export').glob('*.svg'))}
screens={f.stem:uri(f,'image/webp') for f in sorted((WEB/'capturas').glob('*.webp'))}
states=(ROOT/'src/main/java/co/edu/unicartagena/poo/radar/domain/model/EstadoIncidente.java').read_text('utf8')
transitions={k:v.split(', ') if v else [] for k,v in re.findall(r'case (\w+) -> List.of\((.*?)\);',states)}
assert len(transitions)==5 and len(diagrams)==14 and len(screens)==4
demo=json.loads((ROOT/'demo/simulacion_50.json').read_text('utf8'))['incidentes']
case=next(x['datos'] for x in demo if x['datos']['id']==15)
ordenadas = {k:PAGES[k] for _, keys in groups for k in keys}
data=dict(pages=ordenadas,groups=groups,diagrams=diagrams,screens=screens,states=transitions,
          authors=AUTHORS,case={k:case[k] for k in ['id','severidad','prioridad','barrio']})
site=(WEB/'portal.html').read_text('utf8')
for name in ['estilos.css','portal.js','mapa.svg']:
    site=site.replace('@@'+name+'@@',(WEB/name).read_text('utf8'))
site=site.replace('@@data@@',json.dumps(data,ensure_ascii=False,separators=(',',':')).replace('<',r'\u003c'))
assert '@@' not in site
INDEX.write_text(site,encoding='utf8',newline='\n')
print(f'{len(PAGES)} secciones, {len(diagrams)} diagramas y {len(screens)} capturas en docs/index.html')
