import { spawn } from 'node:child_process';
import { createInterface } from 'node:readline';
import { fileURLToPath } from 'node:url';

const raiz = fileURLToPath(new URL('../', import.meta.url));
const colores = {
  verde: '\u001b[32m',
  rojo: '\u001b[31m',
  amarillo: '\u001b[33m',
  normal: '\u001b[0m',
};

function imprimir(texto, color) {
  const salida = process.stdout.isTTY && !('NO_COLOR' in process.env) && color
    ? colores[color] + texto + colores.normal
    : texto;
  console.log(salida);
}

const argumentos = [':app:testDevDebugUnitTest', '--rerun-tasks', '--console=plain'];
const windows = process.platform === 'win32';
const comando = windows ? 'cmd.exe' : 'sh';
const inicio = windows ? ['/d', '/c', 'gradlew.bat'] : ['gradlew'];
let aprobadas = 0;
let fallidas = 0;
let omitidas = 0;

imprimir('Ejecutando las pruebas unitarias Kotlin de Cashin...');
const gradle = spawn(comando, [...inicio, ...argumentos], {
  cwd: raiz,
  stdio: ['inherit', 'pipe', 'pipe'],
});

function mostrar(linea) {
  if (/ > .+ PASSED$/.test(linea)) {
    aprobadas++;
    imprimir(linea, 'verde');
  } else if (/ > .+ FAILED$/.test(linea)) {
    fallidas++;
    imprimir(linea, 'rojo');
  } else if (/ > .+ SKIPPED$/.test(linea)) {
    omitidas++;
    imprimir(linea, 'amarillo');
  } else {
    // El resumen verde solo se muestra al comprobar el código de salida de Gradle.
    imprimir(linea);
  }
}

createInterface({ input: gradle.stdout }).on('line', mostrar);
createInterface({ input: gradle.stderr }).on('line', mostrar);

gradle.on('error', (error) => {
  imprimir('No se pudo iniciar Gradle: ' + error.message, 'rojo');
  process.exitCode = 1;
});

gradle.on('close', (codigo, señal) => {
  if (codigo === 0 && aprobadas > 0 && fallidas === 0) {
    imprimir(
      `Pruebas completadas: ${aprobadas} aprobadas, ${omitidas} omitidas.`,
      'verde',
    );
    imprimir('Informe HTML: app/build/reports/tests/testDevDebugUnitTest/index.html');
  } else {
    const motivo = señal ? `interrumpido por ${señal}` : `código de salida ${codigo}`;
    imprimir(`Ejecución sin éxito (${motivo}). Aprobadas: ${aprobadas}. Fallidas: ${fallidas}.`, 'rojo');
    if (codigo === 0 && aprobadas === 0) {
      imprimir('Gradle terminó sin mostrar pruebas aprobadas. Revisa su salida y el informe.', 'amarillo');
    }
    process.exitCode = codigo && codigo > 0 ? codigo : 1;
  }
});

for (const señal of ['SIGINT', 'SIGTERM']) {
  process.on(señal, () => gradle.kill(señal));
}
