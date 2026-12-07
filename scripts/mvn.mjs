// Lance Maven. Si « mvn » n'est pas installé, télécharge Maven une fois dans .tools/ (aucune installation système).
import { spawn, spawnSync } from 'node:child_process';
import { existsSync, mkdirSync, rmSync, writeFileSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const VERSION = '3.9.9';
const root = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const isWin = process.platform === 'win32';
const toolsDir = join(root, '.tools');
const localMvn = join(toolsDir, `apache-maven-${VERSION}`, 'bin', isWin ? 'mvn.cmd' : 'mvn');

function mvnOnPath() {
  const r = spawnSync('mvn', ['-v'], { shell: isWin, stdio: 'ignore' });
  return !r.error && r.status === 0;
}

async function downloadMaven() {
  const url = `https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/${VERSION}/apache-maven-${VERSION}-bin.zip`;
  console.log(`Maven est absent : téléchargement de Maven ${VERSION} dans .tools/ (une seule fois)...`);
  mkdirSync(toolsDir, { recursive: true });
  const res = await fetch(url);
  if (!res.ok) throw new Error(`Téléchargement impossible (${res.status}) : ${url}`);
  const zip = join(toolsDir, 'maven.zip');
  writeFileSync(zip, Buffer.from(await res.arrayBuffer()));
  // « tar » sait lire les zip sous Windows 10+ ; « unzip » ailleurs.
  const cmd = isWin ? ['tar', ['-xf', zip, '-C', toolsDir]] : ['unzip', ['-q', '-o', zip, '-d', toolsDir]];
  const r = spawnSync(cmd[0], cmd[1], { stdio: 'inherit' });
  rmSync(zip, { force: true });
  if (r.status !== 0 || !existsSync(localMvn)) throw new Error('Extraction de Maven impossible.');
  console.log('Maven prêt.');
}

let mvn = 'mvn';
if (!mvnOnPath()) {
  if (!existsSync(localMvn)) {
    try {
      await downloadMaven();
    } catch (e) {
      console.error(`${e.message}\nInstalle Maven à la main (https://maven.apache.org/download.cgi) et ajoute son dossier bin au PATH.`);
      process.exit(1);
    }
  }
  mvn = localMvn;
}

const child = spawn(mvn, process.argv.slice(2), { stdio: 'inherit', shell: isWin });
child.on('exit', (code) => process.exit(code ?? 1));
