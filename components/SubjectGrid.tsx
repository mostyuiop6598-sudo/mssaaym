'use client';

import Link from 'next/link';
import type { Subject } from '@/data/types';
import { icons } from './Icons';

const Arrow = () => (
  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
    <path d="M19 12H5M11 18l-6-6 6-6" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
);

export default function SubjectGrid({ subjects }: { subjects: Subject[] }) {
  return (
    <div className="grid">
      {subjects.map((s, i) => (
        <div key={s.slug} className="rise-wrap rise" style={{ animationDelay: `${i * 70}ms` }}>
          <Link href={`/subjects/${s.slug}/`} className="card" aria-label={`افتح مادة ${s.name}`} style={{ boxShadow: `0 10px 30px ${s.tint}18` }}>
            <span className="card-accent" style={{ background: `linear-gradient(90deg, ${s.tint}, ${s.tint2})` }} aria-hidden="true" />
            <span className="orb" style={{ background: `radial-gradient(circle at 30% 30%, ${s.tint}, ${s.tint2})` }} aria-hidden="true" />
            <div className="card-top">
              <span className="badge">
                {(() => {
                  const Icon = icons[s.icon];
                  return <Icon size={15} color={s.tint} />;
                })()}
                {s.lectures.length} محاضرة
              </span>
              <span className="badge">{s.quiz.length} سؤال</span>
            </div>
            <h3>{s.name}</h3>
            <p>{s.blurb}</p>
            <div className="card-foot">
              <div className="chips">
                <span className="chip">{s.tagline.split(' و')[0]}</span>
              </div>
              <span className="go">
                ابدأ <Arrow />
              </span>
            </div>
          </Link>
        </div>
      ))}
    </div>
  );
}
