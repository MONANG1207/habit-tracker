import React from 'react';
import { AbsoluteFill, interpolate, spring, useCurrentFrame, useVideoConfig } from 'remotion';
import { Captions } from '../components/Captions';
import { FONT_STACK } from '../components/Fonts';
import { ChecklistRow, CountRing, HabitCard, QuitButton, TickButton } from '../components/HabitCard';
import { PhoneFrame } from '../components/PhoneFrame';
import { COPY } from '../copy';
import { COLORS, EASE_OUT, LangMode, SPRING_POP } from '../theme';
import { Backdrop } from './SceneLayout';

export const Scene4HabitTypes: React.FC<{
  lang: LangMode;
  twoCardsOnly?: boolean;
}> = ({ lang, twoCardsOnly = false }) => {
  const frame = useCurrentFrame();
  const { fps, width, height } = useVideoConfig();
  const copy = COPY[lang];
  const isPortrait = height > width;
  const isSquare = height === width;
  const isLandscape = width > height;

  const cardBeat1 = 12;
  const cardBeat2 = 28;
  const cardBeat3 = 44;
  const cardBeat4 = 60;

  const s1 = spring({ frame: Math.max(0, frame - cardBeat1), fps, config: SPRING_POP });
  const s2 = spring({ frame: Math.max(0, frame - cardBeat2), fps, config: SPRING_POP });
  const s3 = spring({ frame: Math.max(0, frame - cardBeat3), fps, config: SPRING_POP });
  const s4 = spring({ frame: Math.max(0, frame - cardBeat4), fps, config: SPRING_POP });

  const countProgress = interpolate(frame, [cardBeat2, cardBeat2 + 22], [0.25, 0.75], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });

  const phoneShrink = interpolate(frame, [0, 18], [0.76, 0.64], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });

  const cardsList = (
    <div
      style={{
        display: 'flex',
        flexDirection: 'column',
        gap: isPortrait ? 18 : 14,
        width: isPortrait ? 820 : isSquare ? 560 : 620,
      }}
    >
      {/* 1. Tick */}
      <div style={{ opacity: s1, transform: `translateX(${(1 - s1) * 90}px)` }}>
        <HabitCard
          title="Gym"
          subtitle={<span style={{ fontSize: 15, color: COLORS.muted }}>Streak: 21 days</span>}
          icon="fitness"
          color={COLORS.accent}
          showHeatmap={false}
          rightControl={<TickButton color={COLORS.accent} done={true} />}
        />
      </div>

      {/* 2. Count */}
      <div style={{ opacity: s2, transform: `translateX(${(1 - s2) * 90}px)` }}>
        <HabitCard
          title="Water"
          subtitle={<span style={{ fontSize: 15, color: COLORS.blue, fontWeight: 600 }}>6/8 Glasses</span>}
          icon="water"
          color={COLORS.blue}
          showHeatmap={false}
          rightControl={<CountRing color={COLORS.blue} progress={countProgress} />}
        />
      </div>

      {!twoCardsOnly && (
        <>
          {/* 3. Checklist */}
          <div style={{ opacity: s3, transform: `translateX(${(1 - s3) * 90}px)` }}>
            <HabitCard
              title="Read"
              subtitle={
                <div style={{ display: 'flex', flexDirection: 'column', gap: 6, marginTop: 8 }}>
                  <ChecklistRow label="10 pages" checked={frame >= cardBeat3 + 4} color={COLORS.cyan} />
                  <ChecklistRow label="Key notes" checked={frame >= cardBeat3 + 9} color={COLORS.cyan} />
                  <ChecklistRow label="Summary" checked={frame >= cardBeat3 + 14} color={COLORS.cyan} />
                </div>
              }
              icon="book"
              color={COLORS.cyan}
              showHeatmap={false}
              showNote={false}
              rightControl={<TickButton color={COLORS.cyan} done={frame >= cardBeat3 + 14} />}
            />
          </div>

          {/* 4. Quit */}
          <div style={{ opacity: s4, transform: `translateX(${(1 - s4) * 90}px)` }}>
            <HabitCard
              title="No smoking"
              subtitle={<span style={{ fontSize: 15, color: COLORS.muted }}>Streak: 12 days</span>}
              icon="quit_smoke"
              color={COLORS.red}
              showHeatmap={false}
              rightControl={<QuitButton />}
            />
          </div>
        </>
      )}
    </div>
  );

  const wordColors = [COLORS.accent, COLORS.blue, COLORS.cyan, COLORS.red];
  const wordSprings = [s1, s2, s3, s4];
  const activeWords = twoCardsOnly ? copy.typesWords.slice(0, 2) : copy.typesWords;

  return (
    <AbsoluteFill>
      <Backdrop glowOpacity={0.16} glowColor={COLORS.blue} />
      <AbsoluteFill
        style={{
          padding: isPortrait ? '270px 72px 500px' : isLandscape ? '56px 90px' : '54px 64px',
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          fontFamily: FONT_STACK,
        }}
      >
        {/* Word-by-word kinetic header */}
        <div
          style={{
            display: 'flex',
            flexWrap: 'wrap',
            justifyContent: 'center',
            gap: '8px 20px',
            marginBottom: isPortrait ? 34 : 20,
          }}
        >
          {activeWords.map((w, idx) => (
            <span
              key={idx}
              style={{
                fontSize: isPortrait ? 52 : isSquare ? 44 : 52,
                fontWeight: 800,
                color: wordColors[idx],
                opacity: wordSprings[idx],
                transform: `translateY(${(1 - wordSprings[idx]) * 24}px)`,
              }}
            >
              {w}
            </span>
          ))}
        </div>

        {/* Left minimized phone + right staggered cards */}
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            gap: isPortrait ? 20 : 40,
            flex: 1,
            width: '100%',
          }}
        >
          {!isPortrait && (
            <div style={{ transform: `translateX(${isLandscape ? -10 : 0}px)` }}>
              <PhoneFrame width={380} height={680} scale={phoneShrink * 1.15}>
                <div style={{ padding: '48px 16px', display: 'flex', flexDirection: 'column', gap: 12 }}>
                  <div style={{ fontSize: 22, fontWeight: 800, color: COLORS.text }}>Habits</div>
                  <div style={{ height: 64, borderRadius: 18, backgroundColor: COLORS.surface, border: `1px solid ${COLORS.outline}` }} />
                  <div style={{ height: 64, borderRadius: 18, backgroundColor: COLORS.surface, border: `1px solid ${COLORS.outline}` }} />
                  <div style={{ height: 64, borderRadius: 18, backgroundColor: COLORS.surface, border: `1px solid ${COLORS.outline}` }} />
                </div>
              </PhoneFrame>
            </div>
          )}
          {cardsList}
        </div>
      </AbsoluteFill>
      <Captions text={lang === 'hi' ? copy.typesHindiCaption : activeWords.join(' ')} />
    </AbsoluteFill>
  );
};
