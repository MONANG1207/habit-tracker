import React from 'react';
import { AbsoluteFill, interpolate, spring, useCurrentFrame, useVideoConfig } from 'remotion';
import { Captions } from '../components/Captions';
import { TouchPoint } from '../components/TouchPoint';
import { MediumWidget, SmallWidget } from '../components/Widget';
import { COPY } from '../copy';
import { COLORS, LangMode, SPRING_POP } from '../theme';
import { Backdrop, HeadlineBlock } from './SceneLayout';

export const Scene8Widgets: React.FC<{ lang: LangMode }> = ({ lang }) => {
  const frame = useCurrentFrame();
  const { fps, width, height } = useVideoConfig();
  const copy = COPY[lang];
  const isPortrait = height > width;
  const isSquare = height === width;
  const isLandscape = width > height;

  const headIn = spring({ frame, fps, config: SPRING_POP });
  const w1 = spring({ frame: Math.max(0, frame - 4), fps, config: SPRING_POP });
  const w2 = spring({ frame: Math.max(0, frame - 10), fps, config: SPRING_POP });
  const done = frame >= 30;

  const scale = isPortrait ? 1.15 : isSquare ? 0.92 : 0.98;
  const pop = done
    ? 1 + Math.sin(spring({ frame: frame - 30, fps, config: { damping: 10, stiffness: 220 } }) * Math.PI) * 0.05
    : 1;

  return (
    <AbsoluteFill>
      <Backdrop glowOpacity={0.2} glowColor={COLORS.accent} />
      {/* Plain blurred dark gradient wallpaper surface */}
      <div
        style={{
          position: 'absolute',
          inset: isPortrait ? '520px 90px 480px' : '90px 90px',
          borderRadius: 48,
          background:
            'radial-gradient(circle at 25% 25%, rgba(255,214,10,0.12) 0%, rgba(26,26,34,0.8) 45%, rgba(8,8,10,0.95) 100%)',
          border: `1px solid ${COLORS.outline}`,
          filter: 'blur(0px)',
        }}
      />
      <AbsoluteFill
        style={{
          padding: isPortrait ? '270px 64px 430px' : isLandscape ? '60px 90px' : '54px 64px',
          display: 'flex',
          flexDirection: isLandscape ? 'row' : 'column',
          alignItems: 'center',
          justifyContent: isLandscape ? 'space-between' : 'flex-start',
          gap: isPortrait ? 54 : 28,
        }}
      >
        <div style={{ flex: isLandscape ? '0 0 42%' : undefined }}>
          <HeadlineBlock
            line1={copy.widgetsLine}
            progress1={headIn}
            align={isLandscape ? 'left' : 'center'}
          />
        </div>

        <div
          style={{
            flex: 1,
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            gap: 24,
            transform: `scale(${scale})`,
            position: 'relative',
          }}
        >
          <div
            style={{
              opacity: w1,
              transform: `translateY(${(1 - w1) * 50}px) scale(${pop})`,
              position: 'relative',
            }}
          >
            <SmallWidget title="Gym" streak={done ? 21 : 20} color={COLORS.accent} done={done} />
            <TouchPoint x={288} y={75} frame={frame} tapFrame={30} />
          </div>

          <div
            style={{
              opacity: w2,
              transform: `translateY(${(1 - w2) * 60}px)`,
            }}
          >
            <MediumWidget title="Read" color={COLORS.cyan} streak={14} done={true} />
          </div>
        </div>
      </AbsoluteFill>
      <Captions text={copy.widgetsLine} />
    </AbsoluteFill>
  );
};
