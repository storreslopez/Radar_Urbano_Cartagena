# Proyecto final de Programación Orientada a Objetos, periodo 2026-2
# Universidad de Cartagena, Programa de Ingeniería de Sistemas
# Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
"""Abre un perfil nuevo y deja que la aplicación genere los 50 casos sintéticos."""
from pathlib import Path
import subprocess,sys,tempfile
jar=Path(sys.argv[1] if len(sys.argv)>1 else 'target/radar.jar').resolve(strict=True)
home=tempfile.mkdtemp(prefix='ruc-demo-')
subprocess.run(['java','-Druc.home='+home,'-jar',str(jar)],check=True)
