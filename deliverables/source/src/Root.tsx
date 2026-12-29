import React from 'react';
import { Composition, Still } from 'remotion';
import { AdComposition, ThumbnailStill } from './AdComposition';
import { AdProps } from './theme';
import timeline from './timeline.json';

function dimensionsFor(aspect: AdProps['aspect']): { width: number; height: number } {
  switch (aspect) {
    case '1x1':
      return { width: 1080, height: 1080 };
    case '16x9':
      return { width: 1920, height: 1080 };
    case '9x16':
    default:
      return { width: 1080, height: 1920 };
  }
}

export const RemotionRoot: React.FC = () => {
  return (
    <>
      <Composition
        id="Ad"
        component={AdComposition}
        durationInFrames={900}
        fps={timeline.fps}
        width={1080}
        height={1920}
        defaultProps={{
          aspect: '9x16',
          cut: '30s',
          lang: 'en',
        }}
        calculateMetadata={({ props }) => {
          const typed = props as unknown as AdProps;
          const { width, height } = dimensionsFor(typed.aspect ?? '9x16');
          const durationInFrames = timeline.cuts[typed.cut ?? '30s'].durationFrames;
          return {
            width,
            height,
            durationInFrames,
            fps: timeline.fps,
          };
        }}
      />
      <Still id="Thumbnail" component={ThumbnailStill} width={1080} height={1920} />
    </>
  );
};
