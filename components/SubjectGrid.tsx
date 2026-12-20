'use client';

import Link from 'next/link';
import type { Subject } from '@/data/types';

export default function SubjectGrid({ subjects }: { subjects: Subject[] }) {
  return (
    <div className="books">
      {subjects.map((s) => (
        <Link
          key={s.slug}
          href={`/subjects/${s.slug}/`}
          className="book"
          aria-label={`افتح مادة ${s.name}`}
          style={{ ['--c' as string]: s.color } as React.CSSProperties}
        >
          <span className="book-inner">
            <span className="book-sub">{s.short}</span>
            <span className="book-rule" aria-hidden="true" />
            <span className="book-title">{s.name}</span>
            <span className="book-foot">
              <span>{s.lectures.length} محاضرة</span>
              <span className="rule" aria-hidden="true" />
              <span>{s.quiz.length} سؤال</span>
            </span>
          </span>
        </Link>
      ))}
    </div>
  );
}
