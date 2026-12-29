import React from 'react';
import { COLORS } from '../theme';
import { FONT_STACK } from './Fonts';

export const PhoneFrame: React.FC<{
  width?: number;
  height?: number;
  scale?: number;
  translateX?: number;
  translateY?: number;
  children: React.ReactNode;
}> = ({
  width = 560,
  height = 1140,
  scale = 1,
  translateX = 0,
  translateY = 0,
  children,
}) => {
  return (
    <div
      style={{
        width,
        height,
        borderRadius: 64,
        backgroundColor: '#0A0A0A',
        border: '5px solid #262626',
        boxShadow: '0 40px 100px rgba(0,0,0,0.85), 0 0 80px rgba(255,214,10,0.08)',
        padding: 14,
        position: 'relative',
        overflow: 'hidden',
        transform: `translate(${translateX}px, ${translateY}px) scale(${scale})`,
        transformOrigin: 'center center',
        fontFamily: FONT_STACK,
      }}
    >
      {/* Inner screen */}
      <div
        style={{
          width: '100%',
          height: '100%',
          borderRadius: 50,
          backgroundColor: COLORS.bg,
          overflow: 'hidden',
          position: 'relative',
          display: 'flex',
          flexDirection: 'column',
        }}
      >
        {/* Generic pill notch */}
        <div
          style={{
            position: 'absolute',
            top: 14,
            left: '50%',
            transform: 'translateX(-50%)',
            width: 112,
            height: 26,
            borderRadius: 999,
            backgroundColor: '#0B0B0B',
            border: '1px solid #1E1E1E',
            zIndex: 30,
          }}
        />
        {children}
      </div>
    </div>
  );
};
