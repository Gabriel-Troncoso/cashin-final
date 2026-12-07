"""Verifica la dirección de dependencias. Ejecutar desde cualquier carpeta."""
from pathlib import Path
import re
import sys

root = Path(__file__).resolve().parents[1] / 'androidApp/src/main/java/org/ucb/cashin'
errores = []
for archivo in root.rglob('*.kt'):
    ruta = archivo.relative_to(root)
    texto = archivo.read_text()
    imports = re.findall(r'^import ([\w.]+)', texto, re.M)
    if 'domain' in ruta.parts:
        for imp in imports:
            if '.data.' in imp or '.presentation.' in imp or imp.startswith(('android.', 'androidx.', 'com.google.firebase.', 'io.ktor.', 'org.koin.')):
                errores.append(f'{ruta}: dominio depende de {imp}')
    if archivo.name.endswith('ViewModel.kt'):
        for imp in imports:
            if '.data.' in imp or '.firestore.' in imp or '.notificaciones.' in imp or '.database.' in imp:
                errores.append(f'{ruta}: ViewModel depende de infraestructura {imp}')
for error in errores:
    print(error)
print(f'Arquitectura: {len(errores)} infracciones de dependencias')
sys.exit(bool(errores))
