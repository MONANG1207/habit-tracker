import React from 'react';
import { AbsoluteFill, Audio, interpolate, Sequence, spring, staticFile, useCurrentFrame, useVideoConfig } from 'remotion';
import { FontLoader, FONT_STACK } from './components/Fonts';
import { LogoMark } from './components/LogoMark';
import { SquareWipe } from './components/SquareWipe';
import { COPY } from './copy';
import { Scene1Hook } from './scenes/Scene1_Hook';
import { Scene2Logo } from './scenes/Scene2_Logo';
import { Scene3OneTap } from './scenes/Scene3_OneTap';
import { Scene4HabitTypes } from './scenes/Scene4_HabitTypes';
import { Scene5Consistency } from './scenes/Scene5_Consistency';
import { Scene6Score } from './scenes/Scene6_Score';
import { Scene7Journal } from './scenes/Scene7_Journal';
import { Scene8Widgets } from './scenes/Scene8_Widgets';
import { Scene9EndCard } from './scenes/Scene9_EndCard';
import { Backdrop } from './scenes/SceneLayout';
import { AdProps, COLORS, SPRING_POP } from './theme';
import timeline from './timeline.json';

const WipeOverlay: React.FC<{ startFrame: number; duration?: number }> = ({
  startFrame,
  duration = 16,
}) => {
  const frame = useCurrentFrame();
  const progress = interpolate(frame, [startFrame, startFrame + duration], [0, 1], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
  });
  return <SquareWipe progress={progress} />;
};

export const AdComposition: React.FC<AdProps> = ({ cut = '30s', lang = 'en' }) => {
  const cutCfg = timeline.cuts[cut];
  const audioFile = cut === '15s' ? 'audio_mix_15s.wav' : 'audio_mix_30s.wav';

  const wipeFrames =
    cut === '30s'
      ? [292, 412, 532, 652, 772, 832]
      : [52, 157, 247, 367];

  return (
    <FontLoader>
      <AbsoluteFill style={{ backgroundColor: COLORS.bg }}>
        <Audio src={staticFile(audioFile)} />

        {cutCfg.scenes.map((scene) => (
          <Sequence key={scene.id} from={scene.from} durationInFrames={scene.duration}>
            {scene.id === 'hook' && <Scene1Hook lang={lang} shortCut={cut === '15s'} />}
            {scene.id === 'logo' && <Scene2Logo lang={lang} />}
            {scene.id === 'onetap' && (
              <Scene3OneTap lang={lang} tapOffsetFrame={cut === '15s' ? 30 : 45} />
            )}
            {scene.id === 'types' && (
              <Scene4HabitTypes lang={lang} twoCardsOnly={cut === '15s'} />
            )}
            {scene.id === 'consistency' && <Scene5Consistency lang={lang} />}
            {scene.id === 'score' && <Scene6Score lang={lang} />}
            {scene.id === 'journal' && <Scene7Journal lang={lang} />}
            {scene.id === 'widgets' && <Scene8Widgets lang={lang} />}
            {scene.id === 'endcard' && <Scene9EndCard lang={lang} />}
          </Sequence>
        ))}

        {wipeFrames.map((wf) => (
          <WipeOverlay key={wf} startFrame={wf} />
        ))}
      </AbsoluteFill>
    </FontLoader>
  );
};

export const ThumbnailStill: React.FC = () => {
  const { fps } = useVideoConfig();
  const copy = COPY.en;
  const s = spring({ frame: 30, fps, config: SPRING_POP });
  void s;

  return (
    <FontLoader>
      <AbsoluteFill>
        <Backdrop glowOpacity={0.28} glowY="44%" />
        <AbsoluteFill
          style={{
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            padding: '270px 72px',
            fontFamily: FONT_STACK,
            textAlign: 'center',
          }}
        >
          <LogoMark size={240} tickProgress={1} circleScale={1} />
          <div
            style={{
              marginTop: 34,
              fontSize: 92,
              fontWeight: 800,
              color: COLORS.text,
              letterSpacing: '-0.02em',
            }}
          >
            {copy.appName}
          </div>
          <div
            style={{
              marginTop: 18,
              fontSize: 128,
              fontWeight: 800,
              color: COLORS.accent,
              letterSpacing: '-0.02em',
              lineHeight: 1.05,
            }}
          >
            {copy.hookLine2}
          </div>
          <div
            style={{
              marginTop: 28,
              fontSize: 40,
              fontWeight: 500,
              color: COLORS.muted,
            }}
          >
            {copy.logoSub}
          </div>
        </AbsoluteFill>
      </AbsoluteFill>
    </FontLoader>
  );
};
