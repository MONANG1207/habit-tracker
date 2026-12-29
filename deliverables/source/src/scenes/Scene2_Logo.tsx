import React from 'react';
import { AbsoluteFill, interpolate, spring, useCurrentFrame, useVideoConfig } from 'remotion';
import { Captions } from '../components/Captions';
import { FONT_STACK } from '../components/Fonts';
import { LogoMark } from '../components/LogoMark';
import { SquareWipe } from '../components/SquareWipe';
import { COPY } from '../copy';
import { COLORS, EASE_OUT, LangMode, SPRING_POP } from '../theme';
import { Backdrop } from './SceneLayout';

export const Scene2Logo: React.FC<{ lang: LangMode }> = ({ lang }) => {
  const frame = useCurrentFrame();
  const { fps, width, height } = useVideoConfig();
  const copy = COPY[lang];
  const isPortrait = height > width;

  const circleScale = spring({ frame, fps, config: SPRING_POP });
  const tickProgress = interpolate(frame, [6, 22], [0, 1], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });
  const textIn = spring({ frame: Math.max(0, frame - 12), fps, config: SPRING_POP });
  const wipeProgress = interpolate(frame, [45, 60], [0, 1], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
  });

  return (
    <AbsoluteFill>
      <Backdrop glowOpacity={0.25} glowY="46%" />
      <AbsoluteFill
        style={{
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          padding: '120px 72px',
          fontFamily: FONT_STACK,
        }}
      >
        <LogoMark size={isPortrait ? 240 : 200} tickProgress={tickProgress} circleScale={circleScale} />
        <div
          style={{
            marginTop: 36,
            fontSize: isPortrait ? 108 : 88,
            fontWeight: 800,
            color: COLORS.text,
            letterSpacing: '-0.02em',
            opacity: textIn,
            transform: `translateY(${(1 - textIn) * 28}px)`,
          }}
        >
          {copy.appName}
        </div>
        <div
          style={{
            marginTop: 14,
            fontSize: isPortrait ? 44 : 36,
            fontWeight: 500,
            color: COLORS.muted,
            opacity: textIn,
            transform: `translateY(${(1 - textIn) * 24}px)`,
            textAlign: 'center',
          }}
        >
          {copy.logoSub}
        </div>
      </AbsoluteFill>
      <Captions text={`${copy.appName} — ${copy.logoSub}`} />
      <SquareWipe progress={wipeProgress} />
    </AbsoluteFill>
  );
};
