import React from 'react';
import { COLORS } from '../theme';
import { FONT_STACK } from './Fonts';

export const WeekStrip: React.FC<{
  todayRatio?: number; // 0..1
  scale?: number;
}> = ({ todayRatio = 0.65, scale = 1 }) => {
  const days = [
    { l: 'T', d: 26, r: 0.85 },
    { l: 'F', d: 27, r: 1.0 },
    { l: 'S', d: 28, r: 0.75 },
    { l: 'S', d: 29, r: 0.5 },
    { l: 'M', d: 30, r: 1.0 },
    { l: 'T', d: 1, r: 0.8 },
    { l: 'W', d: 2, r: todayRatio, today: true },
  ];

  const r = 19 * scale;
  const stroke = 3.2 * scale;
  const circ = 2 * Math.PI * r;
  const box = 46 * scale;

  return (
    <div
      style={{
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        width: '100%',
        fontFamily: FONT_STACK,
      }}
    >
      {days.map((day, idx) => {
        const dashOffset = circ * (1 - Math.max(0, Math.min(1, day.r)));
        return (
          <div
            key={idx}
            style={{
              display: 'flex',
              flexDirection: 'column',
              alignItems: 'center',
              gap: 6 * scale,
            }}
          >
            <span
              style={{
                fontSize: 12 * scale,
                fontWeight: day.today ? 700 : 500,
                color: day.today ? COLORS.text : COLORS.muted,
              }}
            >
              {day.l}
            </span>
            <div
              style={{
                width: box,
                height: box,
                position: 'relative',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
              }}
            >
              {day.today && (
                <div
                  style={{
                    position: 'absolute',
                    width: 34 * scale,
                    height: 34 * scale,
                    borderRadius: '50%',
                    backgroundColor: COLORS.surfaceHigh,
                  }}
                />
              )}
              <svg width={box} height={box} style={{ position: 'absolute', inset: 0 }}>
                <circle
                  cx={box / 2}
                  cy={box / 2}
                  r={r}
                  fill="none"
                  stroke={COLORS.outline}
                  strokeWidth={stroke}
                />
                {day.r > 0 && (
                  <circle
                    cx={box / 2}
                    cy={box / 2}
                    r={r}
                    fill="none"
                    stroke={COLORS.accent}
                    strokeWidth={stroke}
                    strokeLinecap="round"
                    strokeDasharray={circ}
                    strokeDashoffset={dashOffset}
                    transform={`rotate(-90 ${box / 2} ${box / 2})`}
                  />
                )}
              </svg>
              <span
                style={{
                  position: 'relative',
                  fontSize: 13 * scale,
                  fontWeight: day.today ? 700 : 500,
                  color: day.today ? COLORS.accent : COLORS.muted,
                  fontVariantNumeric: 'tabular-nums',
                }}
              >
                {day.d}
              </span>
            </div>
          </div>
        );
      })}
    </div>
  );
};
