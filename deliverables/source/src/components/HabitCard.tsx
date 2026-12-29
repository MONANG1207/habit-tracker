import React from 'react';
import { COLORS, hexAlpha } from '../theme';
import { FONT_STACK } from './Fonts';
import { Heatmap } from './Heatmap';
import { IconName, MaterialIcon } from './MaterialIcons';

export const TickButton: React.FC<{
  color: string;
  done: boolean;
  ringProgress?: number; // 0..1
  checkProgress?: number; // 0..1
  size?: number;
}> = ({ color, done, ringProgress = done ? 1 : 0, checkProgress = done ? 1 : 0, size = 44 }) => {
  const r = size * 0.44;
  const circ = 2 * Math.PI * r;

  return (
    <div
      style={{
        width: size,
        height: size,
        borderRadius: '50%',
        backgroundColor: done ? color : hexAlpha(color, 0.14),
        position: 'relative',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        flexShrink: 0,
      }}
    >
      {!done && ringProgress > 0 && (
        <svg width={size} height={size} style={{ position: 'absolute', inset: 0 }}>
          <circle
            cx={size / 2}
            cy={size / 2}
            r={r}
            fill="none"
            stroke={color}
            strokeWidth={3}
            strokeDasharray={circ}
            strokeDashoffset={circ * (1 - ringProgress)}
            strokeLinecap="round"
            transform={`rotate(-90 ${size / 2} ${size / 2})`}
          />
        </svg>
      )}
      <svg width={size * 0.52} height={size * 0.52} viewBox="0 0 24 24">
        <path
          d="M5 13l4 4L19 7"
          fill="none"
          stroke={done ? '#000000' : color}
          strokeWidth="3.2"
          strokeLinecap="round"
          strokeLinejoin="round"
          strokeDasharray={26}
          strokeDashoffset={done ? 26 * (1 - checkProgress) : 0}
        />
      </svg>
    </div>
  );
};

export const CountRing: React.FC<{
  color: string;
  progress: number; // 0..1
  size?: number;
}> = ({ color, progress, size = 44 }) => {
  const r = size * 0.43;
  const circ = 2 * Math.PI * r;
  return (
    <div
      style={{
        width: size,
        height: size,
        borderRadius: '50%',
        backgroundColor: hexAlpha(color, 0.14),
        position: 'relative',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        flexShrink: 0,
      }}
    >
      <svg width={size} height={size} style={{ position: 'absolute', inset: 0 }}>
        <circle cx={size / 2} cy={size / 2} r={r} fill="none" stroke={hexAlpha(color, 0.25)} strokeWidth={3.5} />
        <circle
          cx={size / 2}
          cy={size / 2}
          r={r}
          fill="none"
          stroke={color}
          strokeWidth={3.5}
          strokeLinecap="round"
          strokeDasharray={circ}
          strokeDashoffset={circ * (1 - Math.max(0, Math.min(1, progress)))}
          transform={`rotate(-90 ${size / 2} ${size / 2})`}
        />
      </svg>
      <MaterialIcon name="plus" size={size * 0.48} color={color} />
    </div>
  );
};

export const QuitButton: React.FC<{ size?: number; slipped?: boolean }> = ({ size = 44, slipped = false }) => (
  <div
    style={{
      width: size,
      height: size,
      borderRadius: '50%',
      backgroundColor: slipped ? COLORS.red : hexAlpha(COLORS.red, 0.16),
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      flexShrink: 0,
    }}
  >
    <MaterialIcon name="close" size={size * 0.48} color={slipped ? '#FFFFFF' : COLORS.red} />
  </div>
);

export const StreakCounter: React.FC<{
  value: number;
  bounceScale?: number;
  color?: string;
}> = ({ value, bounceScale = 1, color = COLORS.muted }) => (
  <div
    style={{
      display: 'inline-flex',
      alignItems: 'center',
      gap: 4,
      color,
      fontSize: 15,
      fontWeight: 500,
      fontVariantNumeric: 'tabular-nums',
      transform: `scale(${bounceScale})`,
      transformOrigin: 'left center',
    }}
  >
    <span>Streak: {value} days</span>
    <MaterialIcon name="bolt" size={16} color={COLORS.accent} />
  </div>
);

export const ChecklistRow: React.FC<{
  label: string;
  checked: boolean;
  color: string;
}> = ({ label, checked, color }) => (
  <div
    style={{
      display: 'flex',
      alignItems: 'center',
      gap: 10,
      padding: '8px 12px',
      borderRadius: 12,
      backgroundColor: COLORS.surfaceHigh,
    }}
  >
    <div
      style={{
        width: 20,
        height: 20,
        borderRadius: 6,
        backgroundColor: checked ? color : 'transparent',
        border: checked ? 'none' : `2px solid ${COLORS.muted}`,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
      }}
    >
      {checked && <MaterialIcon name="check" size={14} color="#000000" />}
    </div>
    <span
      style={{
        fontSize: 14,
        color: checked ? COLORS.muted : COLORS.text,
        textDecoration: checked ? 'line-through' : 'none',
      }}
    >
      {label}
    </span>
  </div>
);

export const HabitCard: React.FC<{
  title: string;
  subtitle: React.ReactNode;
  icon: IconName;
  color: string;
  rightControl: React.ReactNode;
  showNote?: boolean;
  showHeatmap?: boolean;
  heatmapCols?: number;
  heatmapVisibleCols?: number;
  heatmapCellSize?: number;
  todayDone?: boolean;
  todayPopScale?: number;
  seed?: number;
  width?: number | string;
}> = ({
  title,
  subtitle,
  icon,
  color,
  rightControl,
  showNote = true,
  showHeatmap = true,
  heatmapCols = 23,
  heatmapVisibleCols = heatmapCols,
  heatmapCellSize = 13,
  todayDone = true,
  todayPopScale = 1,
  seed = 1,
  width = '100%',
}) => (
  <div
    style={{
      width,
      borderRadius: 28,
      backgroundColor: COLORS.surface,
      border: `1px solid ${COLORS.outline}`,
      padding: 18,
      fontFamily: FONT_STACK,
      boxShadow: '0 16px 40px rgba(0,0,0,0.45)',
    }}
  >
    <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
      <div
        style={{
          width: 48,
          height: 48,
          borderRadius: '50%',
          backgroundColor: COLORS.surfaceHigh,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          flexShrink: 0,
        }}
      >
        <MaterialIcon name={icon} size={24} color={color} />
      </div>
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{ fontSize: 19, fontWeight: 600, color: COLORS.text }}>{title}</div>
        <div style={{ marginTop: 2 }}>{subtitle}</div>
      </div>
      {showNote && (
        <div
          style={{
            width: 40,
            height: 40,
            borderRadius: 12,
            backgroundColor: hexAlpha(color, 0.14),
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            flexShrink: 0,
          }}
        >
          <MaterialIcon name="note" size={20} color={color} />
        </div>
      )}
      {rightControl}
    </div>
    {showHeatmap && (
      <div style={{ marginTop: 14, display: 'flex', justifyContent: 'center' }}>
        <Heatmap
          color={color}
          cols={heatmapCols}
          visibleCols={heatmapVisibleCols}
          cellSize={heatmapCellSize}
          todayDone={todayDone}
          todayPopScale={todayPopScale}
          seed={seed}
        />
      </div>
    )}
  </div>
);
