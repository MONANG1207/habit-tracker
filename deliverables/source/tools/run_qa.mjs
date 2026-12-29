import { execFileSync, spawnSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';
import { findFfmpeg, findFfprobe } from './build_audio.mjs';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const sourceRoot = path.resolve(__dirname, '..');
const deliverablesRoot = path.resolve(sourceRoot, '..');
const qaDir = path.join(deliverablesRoot, 'qa');
fs.mkdirSync(qaDir, { recursive: true });

const ffmpeg = findFfmpeg();
const ffprobe = findFfprobe();
const chromeHeadless = path.join(
  sourceRoot,
  'node_modules',
  '.remotion',
  'chrome-headless-shell',
  'win64',
  'chrome-headless-shell-win64',
  'chrome-headless-shell.exe',
);

const videos = [
  { file: 'habit_ad_9x16_30s.mp4', expectedW: 1080, expectedH: 1920, expectedSec: 30.0, expectedFrames: 900 },
  { file: 'habit_ad_9x16_15s.mp4', expectedW: 1080, expectedH: 1920, expectedSec: 15.0, expectedFrames: 450 },
  { file: 'habit_ad_1x1_30s.mp4', expectedW: 1080, expectedH: 1080, expectedSec: 30.0, expectedFrames: 900 },
  { file: 'habit_ad_16x9_30s.mp4', expectedW: 1920, expectedH: 1080, expectedSec: 30.0, expectedFrames: 900 },
  { file: 'habit_ad_9x16_30s_hindi.mp4', expectedW: 1080, expectedH: 1920, expectedSec: 30.0, expectedFrames: 900 },
];

const report = [];

for (const v of videos) {
  const fullPath = path.join(deliverablesRoot, v.file);
  if (!fs.existsSync(fullPath)) {
    throw new Error(`Missing deliverable: ${fullPath}`);
  }
  const sizeBytes = fs.statSync(fullPath).size;
  const probeRaw = execFileSync(
    ffprobe,
    [
      '-v', 'error',
      '-count_frames',
      '-show_entries', 'stream=codec_name,width,height,r_frame_rate,nb_read_frames,duration',
      '-show_entries', 'format=duration,size',
      '-of', 'json',
      fullPath,
    ],
    { encoding: 'utf8' },
  );
  const probe = JSON.parse(probeRaw);
  const vStream = probe.streams.find((s) => s.width);
  const aStream = probe.streams.find((s) => !s.width);

  // EBU R128 loudness check via ffmpeg loudnorm measurement
  const loudRes = spawnSync(
    ffmpeg,
    ['-i', fullPath, '-vn', '-af', 'loudnorm=I=-14:TP=-1.0:LRA=7:print_format=json', '-f', 'null', 'NUL'],
    { encoding: 'utf8' },
  );
  const lMatch = (loudRes.stderr || '').match(/\{[\s\S]*?"input_i"[\s\S]*?\}/);
  const loud = lMatch ? JSON.parse(lMatch[0]) : null;

  report.push({
    file: v.file,
    sizeMB: Number((sizeBytes / (1024 * 1024)).toFixed(2)),
    width: vStream.width,
    height: vStream.height,
    videoCodec: vStream.codec_name,
    audioCodec: aStream?.codec_name ?? null,
    fps: vStream.r_frame_rate,
    nbReadFrames: Number(vStream.nb_read_frames),
    videoDurationSec: Number(Number(vStream.duration).toFixed(3)),
    integratedLufs: loud ? Number(loud.input_i) : null,
    truePeakDbTp: loud ? Number(loud.input_tp) : null,
    expectedMatch:
      vStream.width === v.expectedW &&
      vStream.height === v.expectedH &&
      Number(vStream.nb_read_frames) === v.expectedFrames,
  });
}

// Measure master audio_mix.wav loudness directly too
const masterWav = path.join(deliverablesRoot, 'audio_mix.wav');
const wavLoud = spawnSync(
  ffmpeg,
  ['-i', masterWav, '-af', 'loudnorm=I=-14:TP=-1.0:LRA=7:print_format=json', '-f', 'null', 'NUL'],
  { encoding: 'utf8' },
);
const wavMatch = (wavLoud.stderr || '').match(/\{[\s\S]*?"input_i"[\s\S]*?\}/);
const wavStats = wavMatch ? JSON.parse(wavMatch[0]) : null;

function buildContactSheet(videoFile, intervalSec, cols, rows, thumbW, thumbH, outFile) {
  const fullPath = path.join(deliverablesRoot, videoFile);
  const tmpFrames = path.join(qaDir, '_tmp_frames');
  fs.rmSync(tmpFrames, { recursive: true, force: true });
  fs.mkdirSync(tmpFrames, { recursive: true });

  const totalSamples = cols * rows;
  const imgTags = [];
  for (let i = 0; i < totalSamples; i++) {
    const t = (i * intervalSec).toFixed(2);
    const frameFile = path.join(tmpFrames, `f_${i}.jpg`);
    spawnSync(
      ffmpeg,
      ['-y', '-ss', t, '-i', fullPath, '-frames:v', '1', '-vf', `scale=${thumbW}:${thumbH}`, frameFile],
      { stdio: 'ignore' },
    );
    const b64 = fs.readFileSync(frameFile).toString('base64');
    imgTags.push(
      `<div style="position:relative;width:${thumbW}px;height:${thumbH}px;background:#000">` +
        `<img src="data:image/jpeg;base64,${b64}" style="width:100%;height:100%;display:block"/>` +
        `<span style="position:absolute;top:4px;left:6px;background:rgba(0,0,0,0.75);color:#FFD60A;font:bold 12px sans-serif;padding:2px 5px;border-radius:4px">${t}s</span>` +
        `</div>`,
    );
  }

  const w = cols * thumbW + (cols - 1) * 4 + 16;
  const h = rows * thumbH + (rows - 1) * 4 + 16;
  const htmlPath = path.join(tmpFrames, 'sheet.html');
  fs.writeFileSync(
    htmlPath,
    `<html><body style="margin:0;padding:8px;background:#080808;overflow:hidden">` +
      `<div style="display:grid;grid-template-columns:repeat(${cols},${thumbW}px);gap:4px">${imgTags.join('')}</div>` +
      `</body></html>`,
  );

  const outPath = path.join(qaDir, outFile);
  execFileSync(chromeHeadless, [
    '--headless=new',
    '--disable-gpu',
    '--hide-scrollbars',
    `--window-size=${w},${h}`,
    `--screenshot=${outPath}`,
    pathToFileURL(htmlPath).href,
  ]);
  fs.rmSync(tmpFrames, { recursive: true, force: true });
}

buildContactSheet('habit_ad_9x16_30s.mp4', 0.5, 10, 6, 180, 320, 'contact_sheet_9x16_30s.png');
buildContactSheet('habit_ad_9x16_15s.mp4', 0.5, 6, 5, 180, 320, 'contact_sheet_9x16_15s.png');
buildContactSheet('habit_ad_1x1_30s.mp4', 1.0, 6, 5, 220, 220, 'contact_sheet_1x1_30s.png');
buildContactSheet('habit_ad_16x9_30s.mp4', 1.0, 6, 5, 320, 180, 'contact_sheet_16x9_30s.png');
buildContactSheet('habit_ad_9x16_30s_hindi.mp4', 1.0, 6, 5, 180, 320, 'contact_sheet_9x16_30s_hindi.png');

// Remove earlier single-scene jpgs if present
for (const f of fs.readdirSync(qaDir)) {
  if (f.startsWith('scene_') && f.endsWith('.jpg')) {
    fs.unlinkSync(path.join(qaDir, f));
  }
}

const fullReport = {
  masterAudioWav: wavStats
    ? {
        file: 'audio_mix.wav',
        integratedLufs: Number(wavStats.input_i),
        truePeakDbTp: Number(wavStats.input_tp),
        lra: Number(wavStats.input_lra),
      }
    : null,
  videos: report,
};

const reportPath = path.join(qaDir, 'qa_report.json');
fs.writeFileSync(reportPath, JSON.stringify(fullReport, null, 2));
console.log('QA Report:\n', JSON.stringify(fullReport, null, 2));
