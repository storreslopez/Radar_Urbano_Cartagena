# Proyecto final de Programación Orientada a Objetos, periodo 2026-2
# Universidad de Cartagena, Programa de Ingeniería de Sistemas
# Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
"""Regenera los diagramas con PlantUML y el modelo editable de clases."""
from pathlib import Path
import subprocess,sys,re,xml.etree.ElementTree as ET,shutil
base=Path(__file__).resolve().parents[1]
jar=Path(sys.argv[1]).resolve() if len(sys.argv)>1 else base/'.local/plantuml.jar'
out=base/'diagramas/export'
out.mkdir(parents=True,exist_ok=True)
src=base/'diagramas/fuente'
for ext in ['png','svg']:
    subprocess.run(['java','-Djava.awt.headless=true','-jar',str(jar),'-charset','UTF-8','-t'+ext,'-o',str(out),*map(str,src.glob('*.puml'))],check=True)
model=(src/'U1-clases.puml').read_text(encoding='utf8')
xml=ET.Element('mxfile',host='app.diagrams.net')
page=ET.SubElement(xml,'diagram',name='Clases generales',id='RUC')
root=ET.SubElement(ET.SubElement(page,'mxGraphModel',pageWidth='1550',pageHeight='980',grid='1'),'root')
ET.SubElement(root,'mxCell',id='0')
ET.SubElement(root,'mxCell',id='1',parent='0')
def box(name,x,y,label,style,w=214,h=65):
    cell=ET.SubElement(root,'mxCell',id=name,parent='1',vertex='1',value=label,style=style)
    ET.SubElement(cell,'mxGeometry',x=str(x),y=str(y),width=str(w),height=str(h),**{'as':'geometry'})
box('title',45,15,'Radar Urbano Cartagena     /     Diagrama general de clases     /     1.0.0     /     2026-12-12','text;align=left;fontSize=22;fontColor=#103744;fontStyle=1;',1300)
rows=[['TaskRunner','MapaPresenter','Escritorio','App','Intercambio'],['MapaAdapter','MapaPort','EstadisticasService','IncidenteService','IncidenteRepository'],['LocationProvider','Coordenada','Datos','Incidente','SqliteIncidenteRepository'],['PoliticaPrioridad','TipoIncidenciaRegistry','Basurero','Inundacion','DanioVial']]
for y,row in enumerate(rows):
    for x,name in enumerate(row):
        kind=re.search('(?m)^(abstract class|class|interface) '+name+r'\b(.*)$',model)
        tag='«interface»\n' if kind[1]=='interface' else ('«record»\n' if 'record' in kind[2] else '«sealed»\n' if 'sealed' in kind[2] else '')
        box(name,45+x*295,110+y*202,tag+name,'rounded=0;whiteSpace=wrap;strokeColor=#0B6E8A;fillColor=#EAF5F5;fontColor=#103744;fontSize=15;fontStyle=1;')
for n,(a,rel,b) in enumerate(re.findall(r'(?m)^(\w+) (?:\"1\" )?([<|.*>-]+) (?:\"1\" )?(\w+)$',model)):
    arrow='startArrow=block;startFill=0;endArrow=none;' if rel.startswith('<') else 'startArrow=diamond;endArrow=none;' if '*' in rel else 'endArrow=open;'
    edge=ET.SubElement(root,'mxCell',id='e'+str(n),edge='1',source=a,target=b,parent='1',style='edgeStyle=orthogonalEdgeStyle;rounded=1;strokeColor=#105567;'+arrow+('dashed=1;' if '.' in rel else ''))
    geom=ET.SubElement(edge,'mxGeometry',relative='1',**{'as':'geometry'})
    if a in ['TipoIncidenciaRegistry','IncidenteService'] and b in ['TipoIncidenciaRegistry','IncidenteService']:
        pts=ET.SubElement(geom,'Array',**{'as':'points'})
        for x,y in [(875,420),(300,420),(300,752)]:ET.SubElement(pts,'mxPoint',x=str(x),y=str(y))
dest=base/'diagramas/drawio/diagrama_clases.drawio'
dest.parent.mkdir(exist_ok=True)
ET.indent(xml)
ET.ElementTree(xml).write(dest,encoding='utf-8',xml_declaration=True)
shutil.copyfile(dest,base/'diagramas/diagrama_clases.drawio')
shutil.copyfile(out/'U1-clases.png',base/'diagramas/diagrama_clases.png')
shutil.copyfile(out/'U6-componentes.png',base/'diagramas/arquitectura.png')
