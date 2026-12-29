import React from 'react';
import { AbsoluteFill, interpolate, spring, useCurrentFrame, useVideoConfig } from 'remotion';
import { FONT_STACK } from '../components/Fonts';
import { LogoMark } from '../components/LogoMark';
import { SquareWipe } from '../components/SquareWipe';
import { COPY } from '../copy';
import { COLORS, EASE_OUT, LangMode, SPRING_POP } from '../theme';
import { Backdrop } from './SceneLayout';

export const Scene9EndCard: React.FC<{ lang: LangMode }> = ({ lang }) => {
  const frame = useCurrentFrame();
  const { fps, width, height } = useVideoConfig();
  const copy = COPY[lang];
  const isPortrait = height > width;
  const isSquare = height === width;

  // Opening wipe completes in first 14 frames
  const wipeProgress = interpolate(frame, [0, 14], [0.48, 1], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
  });

  const logoIn = spring({ frame: Math.max(0, frame - 4), fps, config: SPRING_POP });
  const textIn = spring({ frame: Math.max(0, frame - 10), fps, config: SPRING_POP });
  const ctaIn = spring({ frame: Math.max(0, frame - 15), fps, config: SPRING_POP });
  const chipsIn = interpolate(frame, [18, 28], [0, 1], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });

  return (
    <AbsoluteFill>
      <Backdrop glowOpacity={0.28} glowY="42%" />
      <AbsoluteFill
        style={{
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          padding: isPortrait ? '270px 72px 270px' : '64px 72px',
          fontFamily: FONT_STACK,
          textAlign: 'center',
        }}
      >
        <LogoMark
          size={isPortrait ? 190 : isSquare ? 150 : 140}
          tickProgress={1}
          circleScale={logoIn}
        />

        <div
          style={{
            marginTop: 28,
            fontSize: isPortrait ? 64 : 52,
            fontWeight: 800,
            color: COLORS.text,
            opacity: textIn,
            transform: `translateY(${(1 - textIn) * 20}px)`,
          }}
        >
          {copy.appName}
        </div>

        {/* CTA pill */}
        <div
          style={{
            marginTop: isPortrait ? 38 : 26,
            padding: isPortrait ? '24px 48px' : '18px 40px',
            borderRadius: 999,
            backgroundColor: COLORS.accent,
            color: '#000000',
            fontSize: isPortrait ? 44 : 36,
            fontWeight: 800,
            boxShadow: '0 16px 40px rgba(255, 214, 10, 0.32)',
            opacity: ctaIn,
            transform: `scale(${0.88 + 0.12 * ctaIn})`,
          }}
        >
          {copy.endHeadline}
        </div>

        {/* 3 chips: Free · Offline · No ads */}
        <div
          style={{
            marginTop: isPortrait ? 34 : 24,
            display: 'flex',
            flexWrap: 'wrap',
            justifyContent: 'center',
            gap: 14,
            opacity: chipsIn,
            transform: `translateY(${(1 - chipsIn) * 16}px)`,
          }}
        >
          {copy.chips.map((chip) => (
            <div
              key={chip}
              style={{
                padding: isPortrait ? '12px 24px' : '10px 20px',
                borderRadius: 999,
                backgroundColor: COLORS.surfaceHigh,
                border: `1px solid ${COLORS.outline}`,
                color: COLORS.text,
                fontSize: isPortrait ? 28 : 22,
                fontWeight: 600,
              }}
            >
              {chip}
            </div>
          ))}
        </div>

        {/* Plain text platform line */}
        <div
          style={{
            marginTop: isPortrait ? 26 : 18,
            fontSize: isPortrait ? 28 : 22,
            fontWeight: 600,
            color: COLORS.muted,
            opacity: chipsIn,
          }}
        >
          {copy.platforms}
        </div>
      </AbsoluteFill>
      <SquareWipe progress={wipeProgress} />
    </AbsoluteFill>
  );
};
