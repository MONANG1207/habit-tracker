import React from 'react';
import { COLORS } from '../theme';
import { FONT_STACK } from './Fonts';

export const Gauge: React.FC<{
  value: number; // 0..100
  width?: number;
  strokeWidth?: number;
  pillText?: string;
  label?: string;
}> = ({ value, width = 360, strokeWidth = 22, pillText, label }) => {
  const height = width * 0.56;
  const cx = width / 2;
  const cy = height - strokeWidth * 0.7;
  const r = width * 0.39;

  const arcPath = (startDeg: number, endDeg: number) => {
    const sRad = (startDeg * Math.PI) / 180;
    const eRad = (endDeg * Math.PI) / 180;
    const x1 = cx + r * Math.cos(sRad);
    const y1 = cy + r * Math.sin(sRad);
    const x2 = cx + r * Math.cos(eRad);
    const y2 = cy + r * Math.sin(eRad);
    return `M ${x1} ${y1} A ${r} ${r} 0 0 1 ${x2} ${y2}`;
  };

  const clamped = Math.max(0, Math.min(100, value));
  const needleDeg = 180 + (clamped / 100) * 180;
  const needleRad = (needleDeg * Math.PI) / 180;
  const needleLen = r - strokeWidth * 0.85;
  const nx = cx + needleLen * Math.cos(needleRad);
  const ny = cy + needleLen * Math.sin(needleRad);

  return (
    <div
      style={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        fontFamily: FONT_STACK,
      }}
    >
      {label && (
        <div style={{ fontSize: 22, fontWeight: 600, color: COLORS.text, marginBottom: 8 }}>{label}</div>
      )}
      <svg width={width} height={height} style={{ overflow: 'visible' }}>
        <path d={arcPath(180, 228)} fill="none" stroke={COLORS.scoreRed} strokeWidth={strokeWidth} strokeLinecap="round" />
        <path d={arcPath(248, 292)} fill="none" stroke={COLORS.scoreAmber} strokeWidth={strokeWidth} strokeLinecap="round" />
        <path d={arcPath(312, 360)} fill="none" stroke={COLORS.scoreGreen} strokeWidth={strokeWidth} strokeLinecap="round" />
        <line
          x1={cx}
          y1={cy}
          x2={nx}
          y2={ny}
          stroke="#B4B4BC"
          strokeWidth={Math.max(4, strokeWidth * 0.32)}
          strokeLinecap="round"
        />
        <circle cx={cx} cy={cy} r={Math.max(6, strokeWidth * 0.42)} fill="#D4D4DC" />
      </svg>
      {pillText && (
        <div
          style={{
            marginTop: 12,
            padding: '10px 24px',
            borderRadius: 999,
            backgroundColor: COLORS.surfaceHigh,
            color: COLORS.text,
            fontSize: width > 250 ? 22 : 16,
            fontWeight: 600,
            fontVariantNumeric: 'tabular-nums',
          }}
        >
          {pillText}
        </div>
      )}
    </div>
  );
};
