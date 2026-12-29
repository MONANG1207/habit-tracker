import React from 'react';
import { AbsoluteFill, interpolate, spring, useCurrentFrame, useVideoConfig } from 'remotion';
import { Captions } from '../components/Captions';
import { FONT_STACK } from '../components/Fonts';
import { HabitCard, StreakCounter, TickButton } from '../components/HabitCard';
import { MaterialIcon } from '../components/MaterialIcons';
import { PhoneFrame } from '../components/PhoneFrame';
import { TouchPoint } from '../components/TouchPoint';
import { WeekStrip } from '../components/WeekStrip';
import { COPY } from '../copy';
import { COLORS, EASE_OUT, LangMode, SPRING_POP } from '../theme';
import { Backdrop, HeadlineBlock } from './SceneLayout';

export const Scene3OneTap: React.FC<{
  lang: LangMode;
  tapOffsetFrame?: number;
}> = ({ lang, tapOffsetFrame = 45 }) => {
  const frame = useCurrentFrame();
  const { fps, width, height } = useVideoConfig();
  const copy = COPY[lang];
  const isPortrait = height > width;
  const isSquare = height === width;
  const isLandscape = width > height;

  const slideIn = spring({ frame, fps, config: SPRING_POP });
  const cameraZoom = interpolate(frame, [0, 105], [1.0, 1.05], { extrapolateRight: 'clamp' });

  const done = frame >= tapOffsetFrame;
  const tickAnim = interpolate(frame, [tapOffsetFrame, tapOffsetFrame + 12], [0, 1], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });
  const streakRoll = frame >= tapOffsetFrame + 12;
  const streakPop = streakRoll
    ? spring({ frame: frame - (tapOffsetFrame + 12), fps, config: { damping: 10, stiffness: 220 } })
    : 0;
  const bounceScale = streakRoll ? 1 + Math.sin(streakPop * Math.PI) * 0.14 : 1;

  const p1 = spring({ frame, fps, config: SPRING_POP });
  const p2 = spring({ frame: Math.max(0, frame - tapOffsetFrame - 6), fps, config: SPRING_POP });

  const phoneScale = isPortrait ? 0.76 : isSquare ? 0.62 : 0.72;
  const phoneY = isPortrait ? (1 - slideIn) * 140 - 16 : 0;

  return (
    <AbsoluteFill>
      <Backdrop glowOpacity={0.18} />
      <AbsoluteFill
        style={{
          padding: isPortrait ? '270px 72px 510px' : isLandscape ? '60px 100px' : '54px 64px',
          display: 'flex',
          flexDirection: isLandscape ? 'row' : 'column',
          alignItems: 'center',
          justifyContent: isLandscape ? 'space-between' : 'flex-start',
          gap: isPortrait ? 28 : 16,
        }}
      >
        <div style={{ flex: isLandscape ? '0 0 42%' : undefined }}>
          <HeadlineBlock
            line1={copy.oneTapLine1}
            line2={copy.oneTapLine2}
            progress1={p1}
            progress2={p2}
            align={isLandscape ? 'left' : 'center'}
          />
        </div>

        <div
          style={{
            display: 'flex',
            justifyContent: 'center',
            alignItems: 'center',
            transform: `translateY(${phoneY}px) scale(${cameraZoom})`,
            flex: 1,
          }}
        >
          <PhoneFrame width={540} height={920} scale={phoneScale}>
            <div style={{ padding: '56px 22px 24px', fontFamily: FONT_STACK }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20 }}>
                <div style={{ fontSize: 30, fontWeight: 800, color: COLORS.text }}>
                  Today, <span style={{ color: COLORS.muted }}>Wed</span>
                </div>
                <div
                  style={{
                    padding: '8px 14px',
                    borderRadius: 999,
                    border: `1px solid ${COLORS.outline}`,
                    backgroundColor: COLORS.surface,
                    display: 'flex',
                    alignItems: 'center',
                    gap: 6,
                  }}
                >
                  <MaterialIcon name="speed" size={16} color={COLORS.accent} />
                  <span style={{ fontSize: 14, fontWeight: 700, color: COLORS.text }}>
                    {done ? '78.4%' : '74.2%'}
                  </span>
                </div>
              </div>

              <WeekStrip todayRatio={done ? 0.65 + 0.35 * tickAnim : 0.65} scale={0.95} />

              <div style={{ marginTop: 22 }}>
                <HabitCard
                  title="Gym"
                  subtitle={<StreakCounter value={streakRoll ? 21 : 20} bounceScale={bounceScale} />}
                  icon="fitness"
                  color={COLORS.accent}
                  heatmapCols={20}
                  heatmapCellSize={12}
                  todayDone={done}
                  todayPopScale={done ? 0.5 + 0.5 * tickAnim : 1}
                  rightControl={
                    <TickButton
                      color={COLORS.accent}
                      done={done}
                      ringProgress={tickAnim}
                      checkProgress={tickAnim}
                    />
                  }
                />
              </div>

              <div style={{ marginTop: 14, opacity: 0.72 }}>
                <HabitCard
                  title="Read"
                  subtitle={<span style={{ fontSize: 14, color: COLORS.muted }}>Streak: 14 days</span>}
                  icon="book"
                  color={COLORS.cyan}
                  showHeatmap={false}
                  rightControl={<TickButton color={COLORS.cyan} done={true} />}
                />
              </div>
            </div>

            <TouchPoint x={464} y={322} frame={frame} tapFrame={tapOffsetFrame} />
          </PhoneFrame>
        </div>
      </AbsoluteFill>
      <Captions text={`${copy.oneTapLine1} ${copy.oneTapLine2}`} />
    </AbsoluteFill>
  );
};
