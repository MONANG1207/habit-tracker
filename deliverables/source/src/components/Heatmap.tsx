import React from 'react';
import { hexAlpha } from '../theme';

// Deterministic pseudo-random pattern per habit seed
function isFilledPattern(col: number, row: number, seed: number): boolean {
  const v = Math.sin((col + 1) * 12.9898 + (row + 1) * 78.233 + seed * 37.719) * 43758.5453;
  const frac = v - Math.floor(v);
  return frac > 0.28;
}

export const Heatmap: React.FC<{
  color: string;
  cols?: number;
  visibleCols?: number; // animatable 1..cols
  seed?: number;
  todayDone?: boolean;
  todayPopScale?: number;
  cellSize?: number;
  gap?: number;
}> = ({
  color,
  cols = 23,
  visibleCols = cols,
  seed = 1,
  todayDone = true,
  todayPopScale = 1,
  cellSize = 13,
  gap = 4,
}) => {
  const dim = hexAlpha(color, 0.12);
  const rows = 7;

  return (
    <div
      style={{
        display: 'grid',
        gridTemplateColumns: `repeat(${cols}, ${cellSize}px)`,
        gridTemplateRows: `repeat(${rows}, ${cellSize}px)`,
        gap,
      }}
    >
      {Array.from({ length: rows }).map((_, r) =>
        Array.from({ length: cols }).map((__, c) => {
          const isLastCol = c === cols - 1;
          const isToday = isLastCol && r === 2; // Wed (row 2)
          if (isLastCol && r > 2) {
            return <div key={`${r}_${c}`} style={{ width: cellSize, height: cellSize }} />;
          }
          const colVisible = c < visibleCols;
          const filled = isToday ? todayDone : colVisible && isFilledPattern(c, r, seed);
          const scale = isToday && todayDone ? todayPopScale : colVisible ? 1 : 0.2;
          const opacity = colVisible ? 1 : 0.15;

          return (
            <div
              key={`${r}_${c}`}
              style={{
                width: cellSize,
                height: cellSize,
                borderRadius: Math.max(2, Math.round(cellSize * 0.25)),
                backgroundColor: filled ? color : dim,
                transform: `scale(${scale})`,
                opacity,
              }}
            />
          );
        }),
      )}
    </div>
  );
};
