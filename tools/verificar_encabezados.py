# Proyecto final de Programación Orientada a Objetos, periodo 2026-2
# Universidad de Cartagena, Programa de Ingeniería de Sistemas
# Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
"""Comprueba autoría en código, configuración y diagramas."""
from pathlib import Path
import sys
base=Path(__file__).resolve().parents[1]
autores=', '.join((base/'INTEGRANTES.md').read_text(encoding='utf8').splitlines())
archivos=[base/'pom.xml']+[p for d in ('src','tools','diagramas/fuente') for p in (base/d).rglob('*') if p.suffix in ('.java','.xml','.properties','.py','.sql','.puml','.ps1','.sh')]
def faltan():
    return [p for p in archivos if autores not in '\n'.join(p.read_text(encoding='utf8').splitlines()[:6])]
if __name__=='__main__' and faltan():
    sys.exit('Revise la autoría de '+str(faltan()))
