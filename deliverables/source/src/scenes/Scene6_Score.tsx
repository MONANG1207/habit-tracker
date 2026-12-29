import React from 'react';
import { AbsoluteFill, interpolate, spring, useCurrentFrame, useVideoConfig } from 'remotion';
import { Captions } from '../components/Captions';
import { FONT_STACK } from '../components/Fonts';
import { Gauge } from '../components/Gauge';
import { COPY } from '../copy';
import { COLORS, EASE_OUT, LangMode, SPRING_POP } from '../theme';
import { Backdrop, HeadlineBlock } from './SceneLayout';

export const Scene6Score: React.FC<{ lang: LangMode }> = ({ lang }) => {
  const frame = useCurrentFrame();
  const { fps, width, height } = useVideoConfig();
  const copy = COPY[lang];
  const isPortrait = height > width;
  const isSquare = height === width;
  const isLandscape = width > height;

  const headIn = spring({ frame, fps, config: SPRING_POP });
  const cardIn = spring({ frame: Math.max(0, frame - 6), fps, config: SPRING_POP });

  // Needle sweeps 0 -> overshoot 84 -> settles at 78.40
  const rawSweep = interpolate(frame, [15, 58], [0, 84], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });
  const settle = interpolate(frame, [58, 76], [84, 78.4], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });
  const gaugeVal = frame < 58 ? rawSweep : settle;

  const displayNum = interpolate(frame, [15, 65], [0, 78.4], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  }).toFixed(2);

  const mini1 = spring({ frame: Math.max(0, frame - 68), fps, config: SPRING_POP });
  const mini2 = spring({ frame: Math.max(0, frame - 74), fps, config: SPRING_POP });
  const mini3 = spring({ frame: Math.max(0, frame - 80), fps, config: SPRING_POP });

  const minis = [
    { name: 'Gym', val: 82.1, p: mini1 },
    { name: 'Read', val: 74.6, p: mini2 },
    { name: 'Meditate', val: 69.3, p: mini3 },
  ];

  return (
    <AbsoluteFill>
      <Backdrop glowOpacity={0.18} glowColor={COLORS.scoreGreen} />
      <AbsoluteFill
        style={{
          padding: isPortrait ? '270px 64px 430px' : isLandscape ? '56px 90px' : '54px 64px',
          display: 'flex',
          flexDirection: isLandscape ? 'row' : 'column',
          alignItems: 'center',
          justifyContent: isLandscape ? 'space-between' : 'flex-start',
          gap: isPortrait ? 32 : 20,
          fontFamily: FONT_STACK,
        }}
      >
        <div style={{ flex: isLandscape ? '0 0 38%' : undefined }}>
          <HeadlineBlock
            line1={copy.scoreLine}
            progress1={headIn}
            align={isLandscape ? 'left' : 'center'}
          />
        </div>

        <div
          style={{
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            gap: isPortrait ? 22 : 16,
            width: isPortrait ? '100%' : isSquare ? 720 : 660,
            maxWidth: 740,
            flex: isLandscape ? 1 : undefined,
          }}
        >
          {/* Overall Score Card */}
          <div
            style={{
              width: '100%',
              borderRadius: 32,
              backgroundColor: COLORS.surface,
              border: `1px solid ${COLORS.outline}`,
              padding: isPortrait ? '28px 24px' : '20px 20px',
              display: 'flex',
              justifyContent: 'center',
              opacity: cardIn,
              transform: `scale(${0.92 + 0.08 * cardIn})`,
            }}
          >
            <Gauge
              value={gaugeVal}
              width={isPortrait ? 420 : 320}
              strokeWidth={isPortrait ? 26 : 20}
              label={copy.overallScoreLabel}
              pillText={copy.outOf100(displayNum)}
            />
          </div>

          {/* 3 Mini Gauges */}
          <div style={{ display: 'flex', gap: 14, width: '100%' }}>
            {minis.map((m) => (
              <div
                key={m.name}
                style={{
                  flex: 1,
                  borderRadius: 24,
                  backgroundColor: COLORS.surface,
                  border: `1px solid ${COLORS.outline}`,
                  padding: isPortrait ? '18px 10px' : '12px 8px',
                  display: 'flex',
                  flexDirection: 'column',
                  alignItems: 'center',
                  opacity: m.p,
                  transform: `translateY(${(1 - m.p) * 30}px) scale(${0.9 + 0.1 * m.p})`,
                }}
              >
                <div style={{ fontSize: isPortrait ? 20 : 16, fontWeight: 600, color: COLORS.text, marginBottom: 6 }}>
                  {m.name}
                </div>
                <Gauge
                  value={m.val * m.p}
                  width={isPortrait ? 180 : 140}
                  strokeWidth={isPortrait ? 14 : 11}
                  pillText={`${m.val.toFixed(1)}%`}
                />
              </div>
            ))}
          </div>
        </div>
      </AbsoluteFill>
      <Captions text={copy.scoreLine} />
    </AbsoluteFill>
  );
};
