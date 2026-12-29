import { LangMode } from './theme';

export interface CopySet {
  appName: string;
  hookLine1: string;
  hookLine2: string;
  logoSub: string;
  oneTapLine1: string;
  oneTapLine2: string;
  typesWords: [string, string, string, string];
  typesHindiCaption: string;
  consistencyLine: string;
  scoreLine: string;
  journalLine1: string;
  journalLine2Prefix: string;
  journalLine2Accent: string;
  widgetsLine: string;
  endHeadline: string;
  chips: [string, string, string];
  platforms: string;
  overallScoreLabel: string;
  outOf100: (v: string) => string;
  streakOngoing: string;
  noteText: string;
  noteSub: string;
}

export const COPY: Record<LangMode, CopySet> = {
  en: {
    appName: 'TickStreak',
    hookLine1: 'Small ticks.',
    hookLine2: 'Big streaks.',
    logoSub: 'Build habits that stick.',
    oneTapLine1: 'One tap.',
    oneTapLine2: 'Streak up.',
    typesWords: ['Tick it.', 'Count it.', 'Checklist it.', 'Quit it.'],
    typesHindiCaption: 'Tick it. Count it. Checklist it. Quit it.',
    consistencyLine: 'See your consistency.',
    scoreLine: 'Your habit score. Live.',
    journalLine1: 'Log your journey.',
    journalLine2Prefix: 'Missed a day?',
    journalLine2Accent: 'Fix it.',
    widgetsLine: 'Tick from your home screen.',
    endHeadline: 'Start your streak today.',
    chips: ['Free', 'Offline', 'No ads'],
    platforms: 'Android & iOS',
    overallScoreLabel: 'Overall Score',
    outOf100: (v: string) => `${v} out of 100`,
    streakOngoing: '21 days streak ongoing',
    noteText: 'Leg day done. Felt strong.',
    noteSub: 'Evening workout logged',
  },
  hi: {
    appName: 'TickStreak',
    hookLine1: 'छोटे टिक.',
    hookLine2: 'बड़ी स्ट्रीक.',
    logoSub: 'आदतें जो टिकें.',
    oneTapLine1: 'एक टैप.',
    oneTapLine2: 'स्ट्रीक बढ़ी.',
    typesWords: ['टिक करें.', 'गिनती रखें.', 'चेकलिस्ट.', 'छोड़ें.'],
    typesHindiCaption: 'हर आदत, आपके तरीके से.',
    consistencyLine: 'अपनी निरंतरता देखें.',
    scoreLine: 'आपका हैबिट स्कोर, लाइव.',
    journalLine1: 'अपना सफ़र लिखें.',
    journalLine2Prefix: 'एक दिन छूटा?',
    journalLine2Accent: 'ठीक करें.',
    widgetsLine: 'होम स्क्रीन से ही टिक करें.',
    endHeadline: 'आज ही अपनी स्ट्रीक शुरू करें.',
    chips: ['फ्री', 'ऑफलाइन', 'बिना विज्ञापन'],
    platforms: 'Android & iOS',
    overallScoreLabel: 'Overall Score',
    outOf100: (v: string) => `${v} out of 100`,
    streakOngoing: '21 days streak ongoing',
    noteText: 'Leg day done. Felt strong.',
    noteSub: 'Evening workout logged',
  },
};
