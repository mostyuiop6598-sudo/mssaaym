'use client';

import { useEffect, useState } from 'react';
import { MoonIcon, SunIcon } from './Icons';

export default function ThemeToggle() {
  const [dark, setDark] = useState(false);

  useEffect(() => {
    try {
      const saved = window.localStorage.getItem('mudarak-theme');
      const prefers = window.matchMedia('(prefers-color-scheme: dark)').matches;
      const next = saved ? saved === 'dark' : prefers;
      setDark(next);
      document.documentElement.dataset.theme = next ? 'dark' : 'light';
    } catch {
      document.documentElement.dataset.theme = 'light';
    }
  }, []);

  function toggle() {
    const next = !dark;
    setDark(next);
    document.documentElement.dataset.theme = next ? 'dark' : 'light';
    try {
      window.localStorage.setItem('mudarak-theme', next ? 'dark' : 'light');
    } catch {
      /* ignore */
    }
  }

  return (
    <button className="icon-btn theme-btn" onClick={toggle} type="button" aria-label="تبديل الوضع الليلي">
      {dark ? <SunIcon /> : <MoonIcon />}
      <span>{dark ? 'نهاري' : 'ليلي'}</span>
    </button>
  );
}
