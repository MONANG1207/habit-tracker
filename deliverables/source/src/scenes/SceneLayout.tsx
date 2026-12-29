import React from 'react';
import { AbsoluteFill, interpolate, useCurrentFrame, useVideoConfig } from 'remotion';
import { COLORS, hexAlpha } from '../theme';
import { FONT_STACK } from '../components/Fonts';

export const Backdrop: React.FC<{
  glowOpacity?: number;
  glowColor?: string;
  glowY?: string;
}> = ({ glowOpacity = 0.16, glowColor = COLORS.accent, glowY = '48%' }) => {
  const frame = useCurrentFrame();
  const { width, height } = useVideoConfig();

  // Faint drifting background heatmap squares (parallax layer 1)
  const driftY = -(frame * 0.45) % 140;
  const cols = width > height ? 14 : 8;
  const rows = 12;

  return (
    <AbsoluteFill style={{ backgroundColor: COLORS.bg, overflow: 'hidden' }}>
      {/* Soft radial glow */}
      <div
        style={{
          position: 'absolute',
          inset: 0,
          background: `radial-gradient(circle at 50% ${glowY}, ${hexAlpha(glowColor, glowOpacity)} 0%, rgba(0,0,0,0) 62%)`,
        }}
      />
      {/* Faint parallax squares */}
      <div
        style={{
          position: 'absolute',
          inset: -140,
          transform: `translateY(${driftY}px)`,
          display: 'grid',
          gridTemplateColumns: `repeat(${cols}, 1fr)`,
          gridTemplateRows: `repeat(${rows}, 1fr)`,
          gap: 28,
          padding: 40,
          opacity: 0.055,
        }}
      >
        {Array.from({ length: cols * rows }).map((_, i) => (
          <div
            key={i}
            style={{
              width: 24,
              height: 24,
              borderRadius: 6,
              backgroundColor: i % 7 === 0 ? COLORS.accent : COLORS.muted,
              justifySelf: 'center',
              alignSelf: 'center',
            }}
          />
        ))}
      </div>
    </AbsoluteFill>
  );
};

export const HeadlineBlock: React.FC<{
  line1: string;
  line2?: string;
  line2Accent?: boolean;
  progress1?: number;
  progress2?: number;
  align?: 'left' | 'center';
}> = ({ line1, line2, line2Accent = true, progress1 = 1, progress2 = 1, align = 'center' }) => {
  const { width, height } = useVideoConfig();
  const isPortrait = height > width;
  const isSquare = height === width;
  const fontSize = isPortrait ? 114 : isSquare ? 64 : 88;

  const y1 = interpolate(progress1, [0, 1], [36, 0]);
  const y2 = interpolate(progress2, [0, 1], [36, 0]);

  return (
    <div
      style={{
        fontFamily: FONT_STACK,
        textAlign: align,
        lineHeight: 1.04,
        letterSpacing: '-0.02em',
      }}
    >
      <div
        style={{
          fontSize,
          fontWeight: 800,
          color: COLORS.text,
          opacity: progress1,
          transform: `translateY(${y1}px)`,
        }}
      >
        {line1}
      </div>
      {line2 && (
        <div
          style={{
            fontSize,
            fontWeight: 800,
            color: line2Accent ? COLORS.accent : COLORS.text,
            opacity: progress2,
            transform: `translateY(${y2}px)`,
            marginTop: 6,
          }}
        >
          {line2}
        </div>
      )}
    </div>
  );
};
