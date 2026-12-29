import { execFileSync, spawnSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const sourceRoot = path.resolve(__dirname, '..');
const deliverablesRoot = path.resolve(sourceRoot, '..');

export function findFfmpeg() {
  const candidates = [
    path.join(sourceRoot, 'node_modules', '@remotion', 'compositor-win32-x64-msvc', 'ffmpeg.exe'),
    path.join(sourceRoot, 'node_modules', '@remotion', 'compositor-win32-x64', 'ffmpeg.exe'),
    path.join(sourceRoot, 'node_modules', '@remotion', 'compositor-linux-x64', 'ffmpeg'),
    path.join(sourceRoot, 'node_modules', '@remotion', 'compositor-darwin-arm64', 'ffmpeg'),
    'ffmpeg',
  ];
  for (const c of candidates) {
    if (c === 'ffmpeg' || fs.existsSync(c)) return c;
  }
  throw new Error('Could not locate ffmpeg binary');
}

export function findFfprobe() {
  const candidates = [
    path.join(sourceRoot, 'node_modules', '@remotion', 'compositor-win32-x64-msvc', 'ffprobe.exe'),
    path.join(sourceRoot, 'node_modules', '@remotion', 'compositor-win32-x64', 'ffprobe.exe'),
    path.join(sourceRoot, 'node_modules', '@remotion', 'compositor-linux-x64', 'ffprobe'),
    'ffprobe',
  ];
  for (const c of candidates) {
    if (c === 'ffprobe' || fs.existsSync(c)) return c;
  }
  throw new Error('Could not locate ffprobe binary');
}

function normalizeToLufs(ffmpeg, inPath, outPath) {
  const pass1 = spawnSync(
    ffmpeg,
    ['-y', '-i', inPath, '-af', 'loudnorm=I=-14:TP=-2.0:LRA=7:print_format=json', '-f', 'null', 'NUL'],
    { encoding: 'utf8' },
  );
  const stderr = pass1.stderr || '';
  const match = stderr.match(/\{[\s\S]*?"input_i"[\s\S]*?\}/);
  if (match) {
    const m = JSON.parse(match[0]);
    const af = `loudnorm=I=-14:TP=-2.0:LRA=7:measured_I=${m.input_i}:measured_TP=${m.input_tp}:measured_LRA=${m.input_lra}:measured_thresh=${m.input_thresh}:offset=${m.target_offset}:linear=true`;
    execFileSync(ffmpeg, ['-y', '-i', inPath, '-af', af, '-ar', '48000', '-ac', '2', '-c:a', 'pcm_s16le', outPath], {
      stdio: 'inherit',
    });
  } else {
    execFileSync(
      ffmpeg,
      ['-y', '-i', inPath, '-af', 'loudnorm=I=-14:TP=-2.0:LRA=7', '-ar', '48000', '-ac', '2', '-c:a', 'pcm_s16le', outPath],
      { stdio: 'inherit' },
    );
  }
}

const isMain = process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url);
if (isMain) {
  console.log('Generating synthesized music & SFX stems...');
  execFileSync('py', [path.join(__dirname, 'make_audio.py')], { stdio: 'inherit' });

  const ffmpeg = findFfmpeg();
  console.log('Using ffmpeg:', ffmpeg);

  const raw30 = path.join(sourceRoot, 'public', 'raw_mix_30s.wav');
  const norm30 = path.join(sourceRoot, 'public', 'audio_mix_30s.wav');
  const raw15 = path.join(sourceRoot, 'public', 'raw_mix_15s.wav');
  const norm15 = path.join(sourceRoot, 'public', 'audio_mix_15s.wav');

  normalizeToLufs(ffmpeg, raw30, norm30);
  normalizeToLufs(ffmpeg, raw15, norm15);

  fs.copyFileSync(norm30, path.join(deliverablesRoot, 'audio_mix.wav'));
  fs.unlinkSync(raw30);
  fs.unlinkSync(raw15);
  console.log('Normalized audio_mix.wav (-14 LUFS) ready.');
}
