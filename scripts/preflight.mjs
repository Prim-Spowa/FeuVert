// Vérifie que Java 21+ est installé avant de lancer l'API (Maven, lui, est téléchargé au besoin par scripts/mvn.mjs).
import { spawnSync } from 'node:child_process';

function run(cmd, args) {
  const r = spawnSync(cmd, args, { encoding: 'utf8', shell: process.platform === 'win32' });
  return r.error || r.status !== 0 ? null : `${r.stdout}${r.stderr}`;
}

const problems = [];
const java = run('java', ['-version']);
const raw = java ? /version "(\d+)(?:\.(\d+))?/.exec(java) : null;
// Java 8 et antérieurs s'annoncent « 1.8 » : la version majeure est alors le second nombre.
const major = raw ? Number(raw[1] === '1' ? raw[2] : raw[1]) : NaN;
if (!java) problems.push('Java est introuvable. Installe un JDK 21 (ex. : winget install EclipseAdoptium.Temurin.21.JDK) puis rouvre RepoLaunch.');
else if (!(major >= 21)) problems.push(`Java ${Number.isNaN(major) ? '?' : major} détecté : un JDK 21 ou plus est nécessaire.`);

if (problems.length > 0) {
  console.error('Prérequis manquants :\n- ' + problems.join('\n- '));
  process.exit(1);
}
console.log('Prérequis OK (Java ' + major + ').');
