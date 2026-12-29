import React from 'react';
import { AbsoluteFill, interpolate, spring, useCurrentFrame, useVideoConfig } from 'remotion';
import { Captions } from '../components/Captions';
import { COPY } from '../copy';
import { COLORS, EASE_OUT, hexAlpha, LangMode, SPRING_POP } from '../theme';
import { Backdrop, HeadlineBlock } from './SceneLayout';

export const Scene1Hook: React.FC<{
  lang: LangMode;
  shortCut?: boolean;
}> = ({ lang, shortCut = false }) => {
  const frame = useCurrentFrame();
  const { fps, width, height } = useVideoConfig();
  const copy = COPY[lang];
  const isPortrait = height > width;
  const isLandscape = width > height;

  const beat2Frame = shortCut ? 28 : 58;
  const p1 = spring({ frame, fps, config: SPRING_POP });
  const p2 = spring({ frame: Math.max(0, frame - beat2Frame), fps, config: SPRING_POP });

  // Grid wave fill
  const cols = isLandscape ? 12 : 9;
  const rows = isLandscape ? 6 : 7;
  const cellSize = isPortrait ? 64 : isLandscape ? 50 : 48;
  const gap = isPortrait ? 14 : 12;

  const waveStart = shortCut ? 22 : 45;
  const waveEnd = shortCut ? 54 : 108;
  const waveProgress = interpolate(frame, [waveStart, waveEnd], [0, 1], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });

  const gridOpacity = interpolate(frame, [0, 10], [0, 1], { extrapolateRight: 'clamp' });
  const collapseProgress = interpolate(frame, [waveEnd - 6, waveEnd + 10], [0, 1], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });

  const gridElement = (
    <div
      style={{
        display: 'grid',
        gridTemplateColumns: `repeat(${cols}, ${cellSize}px)`,
        gap,
        opacity: gridOpacity,
        transform: `scale(${1 - collapseProgress * 0.25})`,
      }}
    >
      {Array.from({ length: rows }).map((_, r) =>
        Array.from({ length: cols }).map((__, c) => {
          const idx = c * rows + r;
          const total = cols * rows;
          const threshold = idx / total;

          // First 3 pops on beats 1, 2, 3
          const isSeed1 = r === 3 && c === 1 && frame >= 15;
          const isSeed2 = r === 2 && c === 3 && frame >= 30;
          const isSeed3 = r === 4 && c === 5 && frame >= 45;
          const lit = isSeed1 || isSeed2 || isSeed3 || (frame >= waveStart && waveProgress >= threshold);

          const popFrame = isSeed1
            ? 15
            : isSeed2
              ? 30
              : isSeed3
                ? 45
                : waveStart + threshold * (waveEnd - waveStart);
          const localAge = Math.max(0, frame - popFrame);
          const popScale = lit
            ? spring({ frame: localAge, fps, config: { damping: 10, stiffness: 220 } })
            : 1;

          return (
            <div
              key={`${r}_${c}`}
              style={{
                width: cellSize,
                height: cellSize,
                borderRadius: Math.round(cellSize * 0.22),
                backgroundColor: lit ? COLORS.accent : hexAlpha(COLORS.accent, 0.12),
                boxShadow: lit ? `0 0 18px ${hexAlpha(COLORS.accent, 0.35)}` : 'none',
                transform: `scale(${lit ? 0.85 + 0.15 * popScale : 1})`,
              }}
            />
          );
        }),
      )}
    </div>
  );

  return (
    <AbsoluteFill>
      <Backdrop glowOpacity={0.14 + waveProgress * 0.22} />
      <AbsoluteFill
        style={{
          padding: isPortrait ? '280px 72px 460px' : isLandscape ? '70px 100px' : '80px 72px',
          display: 'flex',
          flexDirection: isLandscape ? 'row' : 'column',
          alignItems: 'center',
          justifyContent: isLandscape ? 'space-between' : 'center',
          gap: isPortrait ? 72 : 44,
        }}
      >
        <div style={{ flex: isLandscape ? '0 0 44%' : undefined }}>
          <HeadlineBlock
            line1={copy.hookLine1}
            line2={copy.hookLine2}
            progress1={p1}
            progress2={p2}
            align={isLandscape ? 'left' : 'center'}
          />
        </div>
        <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center' }}>{gridElement}</div>
      </AbsoluteFill>
      <Captions text={`${copy.hookLine1} ${copy.hookLine2}`} />
    </AbsoluteFill>
  );
};
