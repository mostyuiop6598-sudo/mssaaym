export type VideoLink = {
  title: string;
  url: string;
  channel: string;
  minutes?: number;
};

export type Lecture = {
  n: number;
  title: string;
  topic: string;
  summary: string;
  points: string[];
  videos: VideoLink[];
};

export type Mcq = {
  type: 'mcq';
  q: string;
  options: string[];
  answer: number;
  explain?: string;
};

export type Tf = {
  type: 'tf';
  q: string;
  answer: boolean;
  explain?: string;
};

export type Question = Mcq | Tf;

export type SubjectFile = {
  id: string;
  label: string;
  kind: 'book' | 'lecture' | 'bank';
  title: string;
  subtitle: string;
  sections: { h: string; b: string[] }[];
  useQuiz?: boolean;
  questions?: Question[];
};

export type Subject = {
  slug: string;
  name: string;
  short: string;
  emoji: string;
  tagline: string;
  blurb: string;
  tint: string;
  tint2: string;
  icon: string;
  /** solid book colour used across the shelf and the subject page */
  color: string;
  pdf: string;
  summaryPdf?: string;
  /** real page counts of the two PDFs, shown on the subject page */
  pages: { full: number; summary: number };
  audio?: { label: string; src?: string; dur?: string }[];
  lectures: Lecture[];
  quiz: Question[];
  files: SubjectFile[];
};
