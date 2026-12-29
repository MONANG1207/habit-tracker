import React from 'react';
import { COLORS, hexAlpha } from '../theme';
import { FONT_STACK } from './Fonts';
import { MaterialIcon } from './MaterialIcons';

export const CalendarSheet: React.FC<{
  color: string;
  monthLabel?: string;
  completedDays: number[];
  tappedDay?: number;
  tappedProgress?: number; // 0..1
}> = ({ color, monthLabel = 'Month View', completedDays, tappedDay, tappedProgress = 0 }) => {
  const weekdays = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
  const cells = Array.from({ length: 30 }, (_, i) => i + 1);

  return (
    <div
      style={{
        width: '100%',
        borderTopLeftRadius: 32,
        borderTopRightRadius: 32,
        backgroundColor: COLORS.surface,
        borderTop: `1px solid ${COLORS.outline}`,
        padding: '16px 20px 24px',
        fontFamily: FONT_STACK,
        boxShadow: '0 -20px 60px rgba(0,0,0,0.85)',
      }}
    >
      <div
        style={{
          width: 44,
          height: 5,
          borderRadius: 999,
          backgroundColor: COLORS.outline,
          margin: '0 auto 14px',
        }}
      />
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
        <MaterialIcon name="chevron_left" size={24} color={COLORS.orange} />
        <span style={{ fontSize: 20, fontWeight: 700, color: COLORS.text }}>{monthLabel}</span>
        <MaterialIcon name="chevron_right" size={24} color={COLORS.outline} />
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(7, 1fr)', gap: 6, marginBottom: 8 }}>
        {weekdays.map((d) => (
          <div key={d} style={{ textAlign: 'center', fontSize: 12, color: COLORS.muted }}>
            {d}
          </div>
        ))}
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(7, 1fr)', gap: 6 }}>
        {cells.map((day) => {
          const isPreCompleted = completedDays.includes(day);
          const isTapped = tappedDay === day;
          const isFilled = isPreCompleted || (isTapped && tappedProgress > 0.25);
          const scale = isTapped && isFilled ? 1 + Math.sin(Math.min(1, tappedProgress) * Math.PI) * 0.16 : 1;
          const isFuture = day > 24;

          return (
            <div
              key={day}
              style={{
                height: 40,
                borderRadius: '50%',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                backgroundColor: isFilled ? hexAlpha(color, 0.28) : 'transparent',
                border: isFilled ? `2px solid ${color}` : '2px solid transparent',
                color: isFuture ? COLORS.outline : isFilled ? color : COLORS.text,
                fontSize: 14,
                fontWeight: isFilled ? 700 : 500,
                transform: `scale(${scale})`,
              }}
            >
              {day}
            </div>
          );
        })}
      </div>
    </div>
  );
};
