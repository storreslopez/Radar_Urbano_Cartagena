# Proyecto final de Programación Orientada a Objetos, periodo 2026-2
# Universidad de Cartagena, Programa de Ingeniería de Sistemas
# Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
"""Comprueba autoría en código, configuración y diagramas."""
from pathlib import Path
import sys
from xml.etree import ElementTree
base=Path(__file__).resolve().parents[1]
def leer_autores():
    """Comprueba la lista local cuando está disponible y usa el equipo del POM."""
    pom = ElementTree.parse(base/'pom.xml')
    nombres = [n.text.strip() for n in pom.findall('./{*}developers/{*}developer/{*}name')]
    local = base/'INTEGRANTES.md'
    if not nombres or (local.exists() and local.read_text('utf8').splitlines() != nombres):
        raise ValueError('Revise los nombres del equipo en el POM y la lista local.')
    return ', '.join(nombres)

autores = leer_autores()
archivos=[base/'pom.xml']+[p for d in ('src','tools','diagramas/fuente') for p in (base/d).rglob('*') if p.suffix in ('.java','.xml','.properties','.py','.sql','.puml','.ps1','.sh')]
def faltan():
    return [p for p in archivos if autores not in '\n'.join(p.read_text(encoding='utf8').splitlines()[:6])]
if __name__=='__main__' and faltan():
    sys.exit('Revise la autoría de '+str(faltan()))
