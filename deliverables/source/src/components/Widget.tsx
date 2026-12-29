import React from 'react';
import { COLORS, hexAlpha } from '../theme';
import { FONT_STACK } from './Fonts';
import { MaterialIcon } from './MaterialIcons';

export const SmallWidget: React.FC<{
  title: string;
  streak: number;
  color: string;
  done: boolean;
}> = ({ title, streak, color, done }) => (
  <div
    style={{
      width: 340,
      height: 150,
      borderRadius: 28,
      backgroundColor: COLORS.surface,
      border: `1.5px solid ${COLORS.outline}`,
      padding: '20px 24px',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'space-between',
      fontFamily: FONT_STACK,
      boxShadow: '0 24px 60px rgba(0,0,0,0.65)',
    }}
  >
    <div>
      <div style={{ fontSize: 24, fontWeight: 700, color: COLORS.text }}>{title}</div>
      <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginTop: 8 }}>
        <MaterialIcon name="flame" size={20} color={color} />
        <span style={{ fontSize: 17, fontWeight: 600, color: COLORS.muted, fontVariantNumeric: 'tabular-nums' }}>
          {streak} DAYS
        </span>
      </div>
    </div>
    <div
      style={{
        width: 56,
        height: 56,
        borderRadius: '50%',
        backgroundColor: done ? color : hexAlpha(color, 0.16),
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        transition: 'none',
      }}
    >
      <MaterialIcon name="check" size={28} color={done ? '#000000' : color} />
    </div>
  </div>
);

export const MediumWidget: React.FC<{
  title: string;
  color: string;
  streak: number;
  done: boolean;
}> = ({ title, color, streak, done }) => {
  const letters = ['S', 'M', 'T', 'W', 'T', 'F', 'S'];
  const dim = hexAlpha(color, 0.16);

  return (
    <div
      style={{
        width: 420,
        borderRadius: 28,
        backgroundColor: COLORS.surface,
        border: `1.5px solid ${COLORS.outline}`,
        padding: 20,
        fontFamily: FONT_STACK,
        boxShadow: '0 24px 60px rgba(0,0,0,0.65)',
      }}
    >
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 14 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
          <div
            style={{
              width: 36,
              height: 36,
              borderRadius: '50%',
              backgroundColor: done ? color : dim,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
            }}
          >
            <MaterialIcon name="check" size={20} color={done ? '#000000' : color} />
          </div>
          <span style={{ fontSize: 20, fontWeight: 700, color: COLORS.text }}>{title}</span>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
          <MaterialIcon name="flame" size={18} color={color} />
          <span style={{ fontSize: 17, fontWeight: 700, color }}>{streak}</span>
        </div>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(7, 1fr)', gap: 8, marginBottom: 8 }}>
        {letters.map((l, i) => (
          <div key={i} style={{ textAlign: 'center', fontSize: 12, fontWeight: 600, color: COLORS.muted }}>
            {l}
          </div>
        ))}
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(7, 1fr)', gap: 8 }}>
        {Array.from({ length: 28 }).map((_, i) => {
          const filled = i < 22 && i % 5 !== 3;
          return (
            <div
              key={i}
              style={{
                height: 30,
                borderRadius: 7,
                backgroundColor: filled ? color : dim,
              }}
            />
          );
        })}
      </div>
    </div>
  );
};
