# Proyecto final de Programación Orientada a Objetos, periodo 2026-2
# Universidad de Cartagena, Programa de Ingeniería de Sistemas
# Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
"""Inserta el bloque de autoría en archivos nuevos del proyecto."""
from verificar_encabezados import autores,faltan
for p in faltan():
    text=p.read_text(encoding='utf8')
    lines=['Proyecto final de Programación Orientada a Objetos, periodo 2026-2','Universidad de Cartagena, Programa de Ingeniería de Sistemas','Autores: '+autores]
    prefix={'.java':'// ','.sql':'-- ','.puml':"' "}.get(p.suffix,'# ')
    comment='\n'.join(prefix+l for l in lines)
    if p.suffix=='.xml':comment='<!-- '+'\n'.join(lines)+' -->'
    p.write_text(comment+'\n'+text,encoding='utf8')
