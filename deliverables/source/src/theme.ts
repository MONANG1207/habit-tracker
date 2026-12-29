import { Easing } from 'remotion';

export const COLORS = {
  bg: '#000000',
  surface: '#101010',
  surfaceHigh: '#1A1A1A',
  outline: '#2A2A2A',
  text: '#FFFFFF',
  muted: '#8E8E93',
  accent: '#FFD60A',
  green: '#1DB87A',
  red: '#FF3B5C',
  blue: '#0A9DFF',
  cyan: '#00BCD4',
  orange: '#FF8A00',
  purple: '#C040FF',
  scoreRed: '#E5533D',
  scoreAmber: '#F2B01E',
  scoreGreen: '#2E8B57',
} as const;

export const EASE_OUT = Easing.bezier(0.2, 0.8, 0.2, 1);

export const SPRING_POP = {
  damping: 12,
  stiffness: 180,
  mass: 1,
} as const;

export function hexAlpha(hex: string, alpha: number): string {
  const clean = hex.replace('#', '');
  const r = parseInt(clean.slice(0, 2), 16);
  const g = parseInt(clean.slice(2, 4), 16);
  const b = parseInt(clean.slice(4, 6), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

export type AspectMode = '9x16' | '1x1' | '16x9';
export type CutMode = '30s' | '15s';
export type LangMode = 'en' | 'hi';

export type AdProps = {
  aspect: AspectMode;
  cut: CutMode;
  lang: LangMode;
} & Record<string, unknown>;
