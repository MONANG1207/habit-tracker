import React from 'react';
import { interpolate } from 'remotion';
import { COLORS, EASE_OUT } from '../theme';

export const TouchPoint: React.FC<{
  x: number;
  y: number;
  frame: number;
  tapFrame: number;
}> = ({ x, y, frame, tapFrame }) => {
  const appear = interpolate(frame, [tapFrame - 12, tapFrame - 3], [0, 1], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });
  const fade = interpolate(frame, [tapFrame + 8, tapFrame + 18], [1, 0], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
  });
  const pressScale = interpolate(frame, [tapFrame - 3, tapFrame, tapFrame + 6], [1.15, 0.78, 1.05], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
  });
  const rippleProgress = interpolate(frame, [tapFrame, tapFrame + 16], [0, 1], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
    easing: EASE_OUT,
  });

  const opacity = appear * fade;
  if (opacity <= 0.01) return null;

  return (
    <div
      style={{
        position: 'absolute',
        left: x,
        top: y,
        pointerEvents: 'none',
        zIndex: 50,
        opacity,
      }}
    >
      {/* Expanding ripple */}
      {frame >= tapFrame && (
        <div
          style={{
            position: 'absolute',
            left: -40,
            top: -40,
            width: 80,
            height: 80,
            borderRadius: '50%',
            border: `3px solid ${COLORS.accent}`,
            transform: `scale(${0.4 + rippleProgress * 1.4})`,
            opacity: 1 - rippleProgress,
          }}
        />
      )}
      {/* Flat white touch circle */}
      <div
        style={{
          position: 'absolute',
          left: -20,
          top: -20,
          width: 40,
          height: 40,
          borderRadius: '50%',
          backgroundColor: 'rgba(255,255,255,0.9)',
          boxShadow: '0 6px 20px rgba(0,0,0,0.45)',
          transform: `scale(${pressScale})`,
        }}
      />
    </div>
  );
};
