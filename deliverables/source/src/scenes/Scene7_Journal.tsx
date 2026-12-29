import React from 'react';
import { AbsoluteFill, interpolate, spring, useCurrentFrame, useVideoConfig } from 'remotion';
import { CalendarSheet } from '../components/CalendarSheet';
import { Captions } from '../components/Captions';
import { FONT_STACK } from '../components/Fonts';
import { JournalCard } from '../components/JournalCard';
import { PhoneFrame } from '../components/PhoneFrame';
import { TouchPoint } from '../components/TouchPoint';
import { COPY } from '../copy';
import { COLORS, EASE_OUT, LangMode, SPRING_POP } from '../theme';
import { Backdrop, HeadlineBlock } from './SceneLayout';

export const Scene7Journal: React.FC<{ lang: LangMode }> = ({ lang }) => {
  const frame = useCurrentFrame();
  const { fps, width, height } = useVideoConfig();
  const copy = COPY[lang];
  const isPortrait = height > width;
  const isSquare = height === width;
  const isLandscape = width > height;

  const head1 = spring({ frame, fps, config: SPRING_POP });
  const head2 = spring({ frame: Math.max(0, frame - 60), fps, config: SPRING_POP });
  const showSecondHeadline = frame >= 56;

  const photoIn = spring({ frame: Math.max(0, frame - 8), fps, config: SPRING_POP });
  const textIn = spring({ frame: Math.max(0, frame - 26), fps, config: SPRING_POP });
  const milestoneIn = spring({ frame: Math.max(0, frame - 42), fps, config: SPRING_POP });

  const typedChars = Math.floor(
    interpolate(frame, [28, 52], [0, copy.noteText.length], {
      extrapolateLeft: 'clamp',
      extrapolateRight: 'clamp',
    }),
  );

  // Calendar sheet rises at f=58
  const sheetRise = interpolate(frame, [58, 76], [1, 0], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });
  const tapProgress = interpolate(frame, [85, 102], [0, 1], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });

  const phoneScale = isPortrait ? 0.76 : isSquare ? 0.62 : 0.72;

  return (
    <AbsoluteFill>
      <Backdrop glowOpacity={0.16} glowColor={COLORS.orange} />
      <AbsoluteFill
        style={{
          padding: isPortrait ? '270px 72px 510px' : isLandscape ? '56px 90px' : '54px 64px',
          display: 'flex',
          flexDirection: isLandscape ? 'row' : 'column',
          alignItems: 'center',
          justifyContent: isLandscape ? 'space-between' : 'flex-start',
          gap: isPortrait ? 24 : 16,
          fontFamily: FONT_STACK,
        }}
      >
        <div style={{ flex: isLandscape ? '0 0 42%' : undefined }}>
          {!showSecondHeadline ? (
            <HeadlineBlock
              line1={copy.journalLine1}
              progress1={head1}
              align={isLandscape ? 'left' : 'center'}
            />
          ) : (
            <HeadlineBlock
              line1={copy.journalLine2Prefix}
              line2={copy.journalLine2Accent}
              progress1={head2}
              progress2={head2}
              align={isLandscape ? 'left' : 'center'}
            />
          )}
        </div>

        <div style={{ flex: 1, display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
          <PhoneFrame width={540} height={920} scale={phoneScale}>
            <div style={{ padding: '52px 20px 20px', position: 'relative', flex: 1 }}>
              <div style={{ fontSize: 24, fontWeight: 800, color: COLORS.text, marginBottom: 16 }}>
                Journal
              </div>

              <div style={{ opacity: photoIn, transform: `translateY(${(1 - photoIn) * 30}px)` }}>
                <JournalCard
                  habitName="Gym"
                  dateLabel="Wed"
                  color={COLORS.accent}
                  icon="fitness"
                  kind="photo"
                  text={copy.noteText.slice(0, typedChars) || ' '}
                  subText={copy.noteSub}
                />
              </div>

              <div style={{ opacity: textIn, transform: `translateY(${(1 - textIn) * 30}px)` }}>
                <JournalCard
                  habitName="Sleep early"
                  dateLabel="Tue"
                  color={COLORS.orange}
                  icon="sleep"
                  kind="text"
                  text="Lights out before 10:30"
                />
              </div>

              <div style={{ opacity: milestoneIn, transform: `translateY(${(1 - milestoneIn) * 24}px)` }}>
                <JournalCard
                  habitName="Gym"
                  dateLabel="Mon"
                  color={COLORS.accent}
                  icon="fitness"
                  kind="milestone"
                  text={copy.streakOngoing}
                  isLast
                />
              </div>

              {/* Backdate calendar sheet */}
              {frame >= 58 && (
                <div
                  style={{
                    position: 'absolute',
                    left: 0,
                    right: 0,
                    bottom: 0,
                    transform: `translateY(${sheetRise * 480}px)`,
                    zIndex: 20,
                  }}
                >
                  <CalendarSheet
                    color={COLORS.accent}
                    completedDays={[14, 15, 16, 17, 19, 20, 21, 22]}
                    tappedDay={18}
                    tappedProgress={tapProgress}
                  />
                </div>
              )}

              <TouchPoint x={265} y={712} frame={frame} tapFrame={85} />
            </div>
          </PhoneFrame>
        </div>
      </AbsoluteFill>
      <Captions
        text={
          showSecondHeadline
            ? `${copy.journalLine2Prefix} ${copy.journalLine2Accent}`
            : copy.journalLine1
        }
      />
    </AbsoluteFill>
  );
};
