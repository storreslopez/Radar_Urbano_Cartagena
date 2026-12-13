# Proyecto final de Programación Orientada a Objetos, periodo 2026-2
# Universidad de Cartagena, Programa de Ingeniería de Sistemas
# Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
"""Forma una entrega a partir de fuentes, informe, presentación y entorno Java portátil."""
from pathlib import Path
from shutil import copy2
from zipfile import ZipFile, ZIP_DEFLATED
import argparse
import hashlib
import filecmp
import os
import xml.etree.ElementTree as ET

BASE = Path(__file__).resolve().parents[1]
os.chdir(BASE)
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--java", type=Path, default=Path(".local/java21"))
parser.add_argument("--capturas", type=Path, default=Path(".local/capturas"))
args = parser.parse_args()
raiz = Path("Entrega_Radar_Urbano_Cartagena")
archivo = raiz.with_suffix(".zip")
incluidos = set()
vetados = {".git", ".local", "target", "__pycache__", ".idea", ".env", "node_modules"}

def copiar(origen, destino, excluir=()):
    """Copia únicamente las rutas aceptadas y conserva un inventario de distribución."""
    origen = Path(origen)
    assert origen.exists(), origen
    if origen.is_dir():
        for p in sorted(origen.iterdir()):
            if p.name not in vetados and p.name not in excluir:
                copiar(p, destino / p.name, excluir)
        return
    assert not origen.is_symlink() and not origen.name.startswith("~$"), origen
    assert origen.suffix.lower() not in {".db", ".db-wal", ".db-shm", ".log", ".tmp", ".pyc", ".pfx", ".key", ".pem", ".env"}, origen
    assert raiz.resolve() in destino.resolve().parents
    destino.parent.mkdir(parents=True, exist_ok=True)
    if not destino.is_file() or not filecmp.cmp(origen, destino, shallow=False):
        copy2(origen, destino)
    incluidos.add(destino)

doc, ppt, src, app, uml, tec, datos = [raiz / n for n in (
    "01_Documento_Final", "02_Presentacion", "03_Codigo_Fuente", "04_Aplicacion_Ejecutable",
    "05_Diagramas_UML", "06_Documentacion_Tecnica", "07_Datos_Demostracion")]
copiar("entregables/LEEME.md", raiz / "LEEME.md")
for d, nombre in [(doc, "Radar_Urbano_Cartagena.docx"), (ppt, "Sustentacion_RUC.pptx")]:
    copiar(Path("entregables") / nombre, d / nombre)
    with ZipFile(d / nombre) as z:
        assert z.testzip() is None
        if d == ppt:
            for n in range(1, 11):
                notas = ET.fromstring(z.read(f"ppt/notesSlides/notesSlide{n}.xml"))
                assert len("".join(notas.itertext())) > 80
for nombre, titulo in zip(["vista0","oscuro","formulario","vista1","detalle","vista2","vista3"],
                        ["01_Mapa","02_Tema_oscuro","03_Formulario","04_Lista","05_Detalle","06_Estadisticas","07_Archivos"]):
    if (args.capturas / (nombre + ".png")).exists():
        copiar(args.capturas / (nombre + ".png"), doc / "Capturas" / (titulo + ".png"))
if Path("entregables/Capturas").is_dir():
    copiar("entregables/Capturas", doc / "Capturas")
guion = "13-guion-de-sustentacion.md"
copiar(Path("docs") / guion, ppt / guion)
for n in ["pom.xml", "README.md", "INTEGRANTES.md", "THIRD_PARTY.md", "DECISIONES.md",
          "CHANGELOG.md", ".gitignore", ".gitattributes",
          "src", "tools", "demo", "ejemplos", "diagramas/fuente", "docs"]:
    copiar(n, src / n, ("api",))
copiar("target/radar.jar", app / "radar.jar")
copiar("entregables/Iniciar_Radar.cmd", app / "Iniciar_Radar.cmd")
copiar(args.java, app / "java21")
assert (app / "java21/bin/javaw.exe").is_file()
copiar("THIRD_PARTY.md", app / "THIRD_PARTY.md")
copiar("diagramas", uml)
copiar("docs", tec)
for n in ["DECISIONES.md", "CHANGELOG.md", "THIRD_PARTY.md", "INTEGRANTES.md"]:
    copiar(n, tec / n)
for n in Path("target/surefire-reports").glob("*Test.txt"):
    copiar(n, tec / "pruebas" / n.name)
copiar("target/site/jacoco/jacoco.csv", tec / "pruebas/jacoco.csv")
copiar("demo", datos)
assert (tec / "api/apidocs/index.html").is_file()
assert len(list((uml / "export").glob("*.png"))) >= 8
cells = ET.parse(uml / "diagrama_clases.drawio").findall(".//mxCell")
ids = {c.get("id") for c in cells}
assert len(ids) == len(cells) and len(ids) > 20
for c in cells:
    for k in ("parent", "source", "target"):
        if c.get(k):
            assert c.get(k) in ids
extra = set(p for p in raiz.rglob("*") if p.is_file()) - incluidos
if extra:
    raise ValueError(f"Revise los archivos adicionales antes de empaquetar: {extra}")
with ZipFile(archivo, "w", compression=ZIP_DEFLATED, compresslevel=6) as z:
    for p in sorted(incluidos):
        z.write(p, p.as_posix())
with ZipFile(archivo) as z:
    assert z.testzip() is None
    assert set(z.namelist()) == {p.as_posix() for p in incluidos}
    assert not any(vetados.intersection(Path(p).parts) for p in z.namelist())
print(len(incluidos), "archivos. Tamaño en MB", round(archivo.stat().st_size/1e6, 2))
print("Ruta máxima", max(len(str(p.resolve())) for p in incluidos))
print("SHA-256", hashlib.sha256(archivo.read_bytes()).hexdigest())
