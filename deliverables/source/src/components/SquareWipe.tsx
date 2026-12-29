import React from 'react';
import { AbsoluteFill, interpolate, useVideoConfig } from 'remotion';
import { COLORS, EASE_OUT } from '../theme';

/**
 * Heatmap-square transition wipe (12 cols x 20 rows for 9:16; adapts for 1:1 and 16:9).
 * Progress 0 -> 0.5 fills diagonally from dim/transparent to yellow,
 * Progress 0.5 -> 1.0 clears diagonally to reveal the next scene.
 */
export const SquareWipe: React.FC<{
  progress: number; // 0..1 over ~15 frames (500 ms)
  fillColor?: string;
}> = ({ progress, fillColor = COLORS.accent }) => {
  const { width, height } = useVideoConfig();
  if (progress <= 0 || progress >= 1) return null;

  const cols = width > height ? 20 : 12;
  const rows = width > height ? 12 : width === height ? 12 : 20;
  const cellW = width / cols;
  const cellH = height / rows;
  const maxDiag = cols + rows - 2;

  const cells: React.ReactNode[] = [];
  for (let r = 0; r < rows; r++) {
    for (let c = 0; c < cols; c++) {
      const diagNorm = (r + c) / maxDiag;
      const inStart = diagNorm * 0.28;
      const outStart = 0.45 + diagNorm * 0.28;

      const scaleIn = interpolate(progress, [inStart, inStart + 0.2], [0, 1], {
        extrapolateLeft: 'clamp',
        extrapolateRight: 'clamp',
        easing: EASE_OUT,
      });
      const scaleOut = interpolate(progress, [outStart, outStart + 0.22], [1, 0], {
        extrapolateLeft: 'clamp',
        extrapolateRight: 'clamp',
        easing: EASE_OUT,
      });
      const scale = progress < 0.5 ? scaleIn : scaleOut;
      if (scale <= 0.01) continue;

      cells.push(
        <div
          key={`${r}_${c}`}
          style={{
            position: 'absolute',
            left: c * cellW,
            top: r * cellH,
            width: cellW + 1,
            height: cellH + 1,
            backgroundColor: (r + c) % 5 === 0 ? COLORS.surface : fillColor,
            borderRadius: 4,
            transform: `scale(${scale})`,
          }}
        />,
      );
    }
  }

  return <AbsoluteFill style={{ zIndex: 80, pointerEvents: 'none' }}>{cells}</AbsoluteFill>;
};
