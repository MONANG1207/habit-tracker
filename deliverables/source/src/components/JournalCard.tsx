import React from 'react';
import { COLORS, hexAlpha } from '../theme';
import { FONT_STACK } from './Fonts';
import { IconName, MaterialIcon } from './MaterialIcons';

export const JournalCard: React.FC<{
  habitName: string;
  dateLabel: string;
  color: string;
  icon: IconName;
  kind: 'photo' | 'text' | 'milestone';
  text?: string;
  subText?: string;
  isLast?: boolean;
}> = ({ habitName, dateLabel, color, icon, kind, text, subText, isLast = false }) => (
  <div style={{ display: 'flex', width: '100%', fontFamily: FONT_STACK }}>
    {/* Left timeline rail */}
    <div style={{ width: 52, display: 'flex', flexDirection: 'column', alignItems: 'center', flexShrink: 0 }}>
      <div
        style={{
          width: 40,
          height: 40,
          borderRadius: '50%',
          backgroundColor: hexAlpha(color, 0.2),
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          zIndex: 2,
        }}
      >
        <MaterialIcon name={icon} size={20} color={color} />
      </div>
      {!isLast && <div style={{ width: 2, flex: 1, backgroundColor: COLORS.outline, marginTop: 4 }} />}
    </div>

    {/* Card */}
    <div
      style={{
        flex: 1,
        marginLeft: 10,
        marginBottom: 16,
        borderRadius: 24,
        backgroundColor: COLORS.surface,
        border: `1px solid ${COLORS.outline}`,
        padding: 16,
      }}
    >
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 10 }}>
        <span style={{ fontSize: 16, fontWeight: 700, color }}>{habitName}</span>
        <span style={{ fontSize: 13, color: COLORS.muted }}>{dateLabel}</span>
      </div>

      {kind === 'photo' && (
        <div>
          {/* Abstract gradient art generated in code (never a real photo) */}
          <div
            style={{
              width: '100%',
              height: 170,
              borderRadius: 16,
              background:
                'radial-gradient(circle at 25% 30%, #FFD60A 0%, rgba(255,138,0,0.65) 35%, rgba(192,64,255,0.45) 70%, #141414 100%)',
              position: 'relative',
              overflow: 'hidden',
              marginBottom: 10,
            }}
          >
            <div
              style={{
                position: 'absolute',
                right: -30,
                bottom: -30,
                width: 140,
                height: 140,
                borderRadius: '50%',
                background: 'rgba(10,157,255,0.35)',
                filter: 'blur(12px)',
              }}
            />
          </div>
          {text && <div style={{ fontSize: 16, color: COLORS.text, fontWeight: 500 }}>{text}</div>}
          {subText && <div style={{ fontSize: 13, color: COLORS.muted, marginTop: 4 }}>{subText}</div>}
        </div>
      )}

      {kind === 'text' && (
        <div>
          <div style={{ fontSize: 17, color: COLORS.text, fontWeight: 500 }}>{text}</div>
          {subText && <div style={{ fontSize: 13, color: COLORS.muted, marginTop: 4 }}>{subText}</div>}
        </div>
      )}

      {kind === 'milestone' && (
        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
          <MaterialIcon name="bolt" size={20} color={color} />
          <span style={{ fontSize: 16, fontWeight: 600, color: COLORS.text }}>{text}</span>
        </div>
      )}
    </div>
  </div>
);
