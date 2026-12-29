import React from 'react';
import { COLORS } from '../theme';

export const LogoMark: React.FC<{
  size?: number;
  tickProgress?: number; // 0..1 stroke draw
  circleScale?: number;
}> = ({ size = 180, tickProgress = 1, circleScale = 1 }) => {
  const pathLength = 72;
  const dashOffset = pathLength * (1 - Math.max(0, Math.min(1, tickProgress)));

  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 120 120"
      style={{
        transform: `scale(${circleScale})`,
        filter: 'drop-shadow(0 18px 40px rgba(255, 214, 10, 0.25))',
        display: 'block',
      }}
    >
      <circle cx="60" cy="60" r="54" fill={COLORS.accent} />
      <path
        d="M34 62 L52 80 L87 43"
        fill="none"
        stroke="#000000"
        strokeWidth="12"
        strokeLinecap="round"
        strokeLinejoin="round"
        strokeDasharray={pathLength}
        strokeDashoffset={dashOffset}
      />
    </svg>
  );
};
