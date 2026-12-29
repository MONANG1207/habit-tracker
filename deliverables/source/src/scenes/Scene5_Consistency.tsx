import React from 'react';
import { AbsoluteFill, interpolate, spring, useCurrentFrame, useVideoConfig } from 'remotion';
import { Captions } from '../components/Captions';
import { HabitCard, TickButton } from '../components/HabitCard';
import { COPY } from '../copy';
import { COLORS, EASE_OUT, LangMode, SPRING_POP } from '../theme';
import { Backdrop, HeadlineBlock } from './SceneLayout';

export const Scene5Consistency: React.FC<{ lang: LangMode }> = ({ lang }) => {
  const frame = useCurrentFrame();
  const { fps, width, height } = useVideoConfig();
  const copy = COPY[lang];
  const isPortrait = height > width;
  const isSquare = height === width;
  const isLandscape = width > height;

  const headIn = spring({ frame, fps, config: SPRING_POP });

  // Phase 1 (0..65): push into 1 card while heatmap grows 1 -> 23 weeks
  const visibleCols = Math.round(
    interpolate(frame, [10, 60], [1, 23], {
      extrapolateLeft: 'clamp',
      extrapolateRight: 'clamp',
      easing: EASE_OUT,
    }),
  );

  // Phase 2 (65..120): pull back to show 3 habits in 3 colours
  const pullBack = interpolate(frame, [62, 82], [0, 1], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });

  const heroScale = interpolate(pullBack, [0, 1], [isPortrait ? 1.18 : 1.05, isPortrait ? 0.94 : 0.78]);
  const extraOpacity = interpolate(pullBack, [0.3, 1], [0, 1], { extrapolateLeft: 'clamp' });
  const extraSlide = interpolate(pullBack, [0, 1], [60, 0]);

  const cardWidth = isPortrait ? 680 : isSquare ? 620 : 680;

  return (
    <AbsoluteFill>
      <Backdrop glowOpacity={0.18} glowColor={COLORS.accent} />
      <AbsoluteFill
        style={{
          padding: isPortrait ? '270px 64px 430px' : isLandscape ? '56px 90px' : '54px 64px',
          display: 'flex',
          flexDirection: isLandscape ? 'row' : 'column',
          alignItems: 'center',
          justifyContent: isLandscape ? 'space-between' : 'flex-start',
          gap: isPortrait ? 28 : 20,
        }}
      >
        <div style={{ flex: isLandscape ? '0 0 38%' : undefined }}>
          <HeadlineBlock
            line1={copy.consistencyLine}
            progress1={headIn}
            align={isLandscape ? 'left' : 'center'}
          />
        </div>

        <div
          style={{
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            gap: 14,
            transform: `scale(${heroScale})`,
            flex: 1,
          }}
        >
          <div style={{ width: cardWidth }}>
            <HabitCard
              title="Gym"
              subtitle={<span style={{ fontSize: 15, color: COLORS.muted }}>Streak: 21 days</span>}
              icon="fitness"
              color={COLORS.accent}
              heatmapCols={23}
              heatmapVisibleCols={visibleCols}
              heatmapCellSize={16}
              seed={1}
              rightControl={<TickButton color={COLORS.accent} done={true} />}
            />
          </div>

          <div
            style={{
              width: cardWidth,
              opacity: extraOpacity,
              transform: `translateY(${extraSlide}px)`,
            }}
          >
            <HabitCard
              title="Read"
              subtitle={<span style={{ fontSize: 15, color: COLORS.muted }}>Streak: 14 days</span>}
              icon="book"
              color={COLORS.cyan}
              heatmapCols={23}
              heatmapCellSize={16}
              seed={2}
              rightControl={<TickButton color={COLORS.cyan} done={true} />}
            />
          </div>

          <div
            style={{
              width: cardWidth,
              opacity: extraOpacity,
              transform: `translateY(${extraSlide * 1.4}px)`,
            }}
          >
            <HabitCard
              title="Meditate"
              subtitle={<span style={{ fontSize: 15, color: COLORS.muted }}>Streak: 9 days</span>}
              icon="meditate"
              color={COLORS.purple}
              heatmapCols={23}
              heatmapCellSize={16}
              seed={3}
              rightControl={<TickButton color={COLORS.purple} done={true} />}
            />
          </div>
        </div>
      </AbsoluteFill>
      <Captions text={copy.consistencyLine} />
    </AbsoluteFill>
  );
};
