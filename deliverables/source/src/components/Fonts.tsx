import React, { useEffect, useState } from 'react';
import { continueRender, delayRender, staticFile } from 'remotion';

export const FontLoader: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [handle] = useState(() => delayRender('Loading Fira Sans and Devanagari fonts'));
  const [loaded, setLoaded] = useState(false);

  useEffect(() => {
    const style = document.createElement('style');
    style.textContent = `
      @font-face {
        font-family: 'Fira Sans';
        src: url('${staticFile('fonts/fira_sans_regular.ttf')}') format('truetype');
        font-weight: 400;
        font-style: normal;
      }
      @font-face {
        font-family: 'Fira Sans';
        src: url('${staticFile('fonts/fira_sans_medium.ttf')}') format('truetype');
        font-weight: 500;
        font-style: normal;
      }
      @font-face {
        font-family: 'Fira Sans';
        src: url('${staticFile('fonts/fira_sans_semibold.ttf')}') format('truetype');
        font-weight: 600;
        font-style: normal;
      }
      @font-face {
        font-family: 'Fira Sans';
        src: url('${staticFile('fonts/fira_sans_bold.ttf')}') format('truetype');
        font-weight: 700;
        font-style: normal;
      }
      @font-face {
        font-family: 'Fira Sans';
        src: url('${staticFile('fonts/fira_sans_extrabold.ttf')}') format('truetype');
        font-weight: 800;
        font-style: normal;
      }
      @font-face {
        font-family: 'Noto Sans Devanagari';
        src: url('${staticFile('fonts/noto_sans_devanagari.ttf')}') format('truetype');
        font-weight: 100 900;
        font-style: normal;
      }
      * {
        box-sizing: border-box;
      }
    `;
    document.head.appendChild(style);
    document.fonts.ready.then(() => {
      setLoaded(true);
      continueRender(handle);
    });
    return () => {
      document.head.removeChild(style);
    };
  }, [handle]);

  if (!loaded) return null;
  return <>{children}</>;
};

export const FONT_STACK = "'Fira Sans', 'Noto Sans Devanagari', sans-serif";
