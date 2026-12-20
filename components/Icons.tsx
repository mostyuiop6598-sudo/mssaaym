import type { ComponentType } from 'react';

type Props = { size?: number; color?: string };

const base = (size: number) => ({
  width: size,
  height: size,
  viewBox: '0 0 24 24',
  fill: 'none',
  stroke: 'currentColor',
  strokeWidth: 1.7,
  strokeLinecap: 'round' as const,
  strokeLinejoin: 'round' as const,
  'aria-hidden': true,
});

export function ScaleIcon({ size = 22, color }: Props) {
  return (
    <svg {...base(size)} style={{ color }}>
      <path d="M12 3v18M7 21h10M5 7h14M5 7l-3 6a3 3 0 0 0 6 0L5 7Zm14 0-3 6a3 3 0 0 0 6 0l-3-6Z" />
    </svg>
  );
}

export function TrendIcon({ size = 22, color }: Props) {
  return (
    <svg {...base(size)} style={{ color }}>
      <path d="M3 17l5-5 4 3 5-7" />
      <path d="M21 4v5h-5" />
    </svg>
  );
}

export function ChartIcon({ size = 22, color }: Props) {
  return (
    <svg {...base(size)} style={{ color }}>
      <path d="M4 20V10M10 20V4M16 20v-7M22 20H2" />
    </svg>
  );
}

export function DbIcon({ size = 22, color }: Props) {
  return (
    <svg {...base(size)} style={{ color }}>
      <ellipse cx="12" cy="6" rx="7" ry="3" />
      <path d="M5 6v6c0 1.7 3.1 3 7 3s7-1.3 7-3V6" />
      <path d="M5 12v6c0 1.7 3.1 3 7 3s7-1.3 7-3v-6" />
    </svg>
  );
}

export function CodeIcon({ size = 22, color }: Props) {
  return (
    <svg {...base(size)} style={{ color }}>
      <path d="M9 8l-4 4 4 4M15 8l4 4-4 4" />
    </svg>
  );
}

export function SunIcon({ size = 18 }: Props) {
  return (
    <svg {...base(size)}>
      <circle cx="12" cy="12" r="4" />
      <path d="M12 2v2M12 20v2M2 12h2M20 12h2M5 5l1.5 1.5M17.5 17.5L19 19M19 5l-1.5 1.5M6.5 17.5L5 19" />
    </svg>
  );
}

export function MoonIcon({ size = 18 }: Props) {
  return (
    <svg {...base(size)}>
      <path d="M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5Z" />
    </svg>
  );
}

export function PlayIcon({ size = 16 }: Props) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" aria-hidden="true">
      <rect x="2" y="4" width="20" height="16" rx="5" fill="#ff3b30" />
      <path d="M10 9.2v5.6l5-2.8z" fill="#fff" />
    </svg>
  );
}

export const icons: Record<string, ComponentType<Props>> = {
  scale: ScaleIcon,
  trend: TrendIcon,
  chart: ChartIcon,
  db: DbIcon,
  code: CodeIcon,
};
