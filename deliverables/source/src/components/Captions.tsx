import React from 'react';
import { useVideoConfig } from 'remotion';
import { COLORS } from '../theme';
import { FONT_STACK } from './Fonts';

export const Captions: React.FC<{ text: string }> = ({ text }) => {
  const { width, height } = useVideoConfig();
  if (!text) return null;

  const isPortrait = height > width;
  const isSquare = height === width;
  // Safe zone in 9:16: burned-in captions sit between y 1380 and 1500
  const bottom = isPortrait ? 430 : isSquare ? 68 : 54;
  const fontSize = isPortrait ? 34 : isSquare ? 28 : 30;

  return (
    <div
      style={{
        position: 'absolute',
        left: 72,
        right: 72,
        bottom,
        display: 'flex',
        justifyContent: 'center',
        pointerEvents: 'none',
        zIndex: 60,
      }}
    >
      <div
        style={{
          padding: '12px 24px',
          borderRadius: 999,
          backgroundColor: 'rgba(16, 16, 16, 0.88)',
          border: `1px solid ${COLORS.outline}`,
          color: COLORS.text,
          fontFamily: FONT_STACK,
          fontSize,
          fontWeight: 600,
          textAlign: 'center',
          boxShadow: '0 10px 30px rgba(0,0,0,0.6)',
        }}
      >
        {text}
      </div>
    </div>
  );
};
