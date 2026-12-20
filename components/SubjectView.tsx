'use client';

import { useMemo, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import type { Question, Subject, SubjectFile } from '@/data/types';
import { icons, PlayIcon } from './Icons';
import { asset } from '@/lib/asset';
import PdfViewer from './PdfViewer';

type Tab = 'lessons' | 'files' | 'read' | 'quiz';

const LETTERS = ['أ', 'ب', 'ج', 'د', 'هـ'];

function Quiz({ questions, tint }: { questions: Question[]; tint: string }) {
  const [index, setIndex] = useState(0);
  const [picked, setPicked] = useState<number | null>(null);
  const [checked, setChecked] = useState(false);
  const [score, setScore] = useState(0);
  const [done, setDone] = useState(false);
  const [order, setOrder] = useState(() => questions.map((_, i) => i));

  const q = questions[order[index]];
  const progress = useMemo(() => ((index + (checked ? 1 : 0)) / questions.length) * 100, [index, checked, questions.length]);

  function check(pick: number) {
    if (checked) return;
    setPicked(pick);
    setChecked(true);
    const correct = q.type === 'mcq' ? pick === q.answer : (pick === 0) === q.answer;
    if (correct) setScore((s) => s + 1);
  }

  function next() {
    if (index + 1 >= questions.length) {
      setDone(true);
      return;
    }
    setIndex((i) => i + 1);
    setPicked(null);
    setChecked(false);
  }

  function restart() {
    setOrder(questions.map((_, i) => i).sort(() => Math.random() - 0.5));
    setIndex(0);
    setPicked(null);
    setChecked(false);
    setScore(0);
    setDone(false);
  }

  if (done) {
    const pct = Math.round((score / questions.length) * 100);
    return (
      <div className="qcard result">
        <div className="ring">
          <svg width="132" height="132" viewBox="0 0 132 132" aria-hidden="true">
            <circle cx="66" cy="66" r="56" fill="none" stroke="rgba(120,120,150,0.18)" strokeWidth="10" />
            <circle
              cx="66"
              cy="66"
              r="56"
              fill="none"
              stroke={tint}
              strokeWidth="10"
              strokeLinecap="round"
              strokeDasharray={`${(pct / 100) * 352} 352`}
              transform="rotate(-90 66 66)"
            />
          </svg>
          <span style={{ position: 'absolute', fontSize: 26, fontWeight: 700 }}>{pct}%</span>
        </div>
        <h2>
          {score} من {questions.length}
        </h2>
        <p>
          {pct >= 80 ? 'مستوى ممتاز — المادة مستقرة معاك.' : pct >= 50 ? 'كويس، بس فيه نقط محتاجة مراجعة.' : 'ارجع للمراجعة الأول وبعدين جرّب تاني.'}
        </p>
        <button className="btn" onClick={restart} type="button">
          جرّب تاني
        </button>
      </div>
    );
  }

  const isCorrect = q.type === 'mcq' ? picked === q.answer : (picked === 0) === q.answer;

  return (
    <div className="quiz-shell">
      <div className="quiz-top">
        <span className="quiz-score">
          سؤال {index + 1} من {questions.length} · النتيجة {score}
        </span>
        <button className="icon-btn" onClick={restart} type="button">
          إعادة من الأول
        </button>
      </div>
      <div className="progress" aria-hidden="true">
        <i style={{ width: `${progress}%` }} />
      </div>

      <AnimatePresence mode="wait">
        <motion.div
          key={index}
          className="qcard"
          initial={false}
          animate={{ opacity: 1, y: 0 }}
          exit={{ opacity: 0, y: -10 }}
          transition={{ duration: 0.22 }}
        >
          <div className="qmeta">
            <span className="chip">{q.type === 'mcq' ? 'اختيار من متعدد' : 'صح أو خطأ'}</span>
          </div>
          <p className="qtext">{q.q}</p>

          <div className="options">
            {(q.type === 'mcq' ? q.options : ['صح', 'خطأ']).map((opt, i) => {
              const correctIndex = q.type === 'mcq' ? q.answer : q.answer ? 0 : 1;
              let state: string | undefined;
              if (checked) {
                if (i === correctIndex) state = 'correct';
                else if (i === picked) state = 'wrong';
              }
              return (
                <button
                  key={i}
                  type="button"
                  className="option"
                  data-state={state}
                  onClick={() => check(i)}
                  aria-pressed={picked === i}
                >
                  <span className="key">{q.type === 'mcq' ? LETTERS[i] : i === 0 ? '✓' : '✗'}</span>
                  <span>{opt}</span>
                </button>
              );
            })}
          </div>

          {checked && (
            <motion.div initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }}>
              <div className="explain">
                <strong style={{ color: isCorrect ? '#0b8a3e' : '#d70015' }}>
                  {isCorrect ? 'إجابة صحيحة. ' : 'الإجابة الصح: '}
                </strong>
                {!isCorrect && q.type === 'mcq' && <span>{q.options[q.answer]} — </span>}
                {!isCorrect && q.type === 'tf' && <span>{q.answer ? 'صح' : 'خطأ'} — </span>}
                {q.explain ? q.explain : 'راجع المحاضرة المرتبطة بالسؤال ده.'}
              </div>
              <div className="quiz-actions">
                <button className="btn" onClick={next} type="button">
                  {index + 1 >= questions.length ? 'اعرض النتيجة' : 'السؤال اللي بعده'}
                </button>
              </div>
            </motion.div>
          )}
        </motion.div>
      </AnimatePresence>
    </div>
  );
}




function DocIcon() {
  return (
    <svg width="19" height="19" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <path d="M7 3.5h6.5L19 9v11.5H7z" stroke="currentColor" strokeWidth="1.7" strokeLinejoin="round" />
      <path d="M13 3.8V9h5" stroke="currentColor" strokeWidth="1.7" strokeLinejoin="round" />
      <path d="M9.6 13.2h5M9.6 16.2h3.4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" />
    </svg>
  );
}

function WaveIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <path d="M4 12v1M8 8v8M12 5v14M16 8v8M20 11v2" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
    </svg>
  );
}

function Extras({ subject, onOpen }: { subject: Subject; onOpen: (src: string, title: string) => void }) {
  const parts = subject.audio ?? [
    { label: 'الجزء ١' }, { label: 'الجزء ٢' }, { label: 'الجزء ٣' }, { label: 'الجزء ٤' },
  ];
  return (
    <div className="extras">
      <section className="extra glass" style={{ ['--c1' as string]: subject.tint, ['--c2' as string]: subject.tint2 } as React.CSSProperties}>
        <div className="extra-head">
          <span className="extra-ico"><DocIcon /></span>
          <div>
            <b>ملخص PDF — باك المراجعة</b>
            <span>كل محاضرات المادة ونقاطها في ملف واحد، جاهز للتحميل أو الطباعة.</span>
          </div>
        </div>
        <div className="extra-actions">
          <a className="btn" href={asset(subject.summaryPdf ?? subject.pdf)} download>
            تحميل PDF
          </a>
          <a
            className="btn ghost"
            href={asset(subject.summaryPdf ?? subject.pdf)}
            onClick={(e) => {
              e.preventDefault();
              onOpen(subject.summaryPdf ?? subject.pdf, `ملخص ${subject.name} — PDF`);
            }}
          >
            افتح قبل ما تحمّل
          </a>
        </div>
      </section>

      <section className="extra glass" style={{ ['--c1' as string]: subject.tint, ['--c2' as string]: subject.tint2 } as React.CSSProperties}>
        <div className="extra-head">
          <span className="extra-ico wave">
            <WaveIcon />
          </span>
          <div>
            <b>الملخصات الصوتية</b>
            <span>أربع أجزاء تسمعها في أي وقت، من غير ما تقرا.</span>
          </div>
        </div>
        <div className="audio-list">
          {parts.map((p, i) => (
            <div className={p.src ? 'audio-row ready' : 'audio-row'} key={i}>
              <span className="audio-n">{i + 1}</span>
              <div className="audio-meta">
                <b>{p.label}</b>
                <span>{p.src ? p.dur ? `مدة الجزء ${p.dur}` : 'جاهز للاستماع' : 'الصوت هيتضاف هنا قريب'}</span>
              </div>
              {p.src ? (
                <audio className="audio-player" controls preload="metadata" src={asset(p.src)} />
              ) : (
                <span className="audio-ph">
                  <WaveIcon />
                </span>
              )}
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}

function FileReader({ file, subject, onBack }: { file: SubjectFile; subject: Subject; onBack: () => void }) {
  return (
    <div className="stack">
      <button type="button" className="back" onClick={onBack} style={{ background: 'none', border: 0, cursor: 'pointer', padding: 0 }}>
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M9 6l6 6-6 6" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
        كل ملفات المادة
      </button>
      <div className="file-head glass">
        <span className="file-kind" style={{ background: `linear-gradient(135deg, ${subject.tint}, ${subject.tint2})` }}>
          {file.kind === 'bank' ? 'بنك' : file.kind === 'book' ? 'كتاب' : 'محاضرة'}
        </span>
        <h2>{file.title}</h2>
        <p>{file.subtitle}</p>
      </div>

      {file.useQuiz ? (
        <div className="lecture">
          <div className="reader-article" style={{ padding: 0, background: 'none', border: 0, boxShadow: 'none' }}>
            {(file.questions ?? subject.quiz).map((q, i) => (
              <div className="qa" key={i}>
                <p className="qq">{i + 1}. {q.q}</p>
                <p className="aa">الإجابة: {q.type === 'mcq' ? `${LETTERS[q.answer]} — ${q.options[q.answer]}` : q.answer ? 'صح' : 'خطأ'}</p>
                {q.explain && <p className="rr">{q.explain}</p>}
              </div>
            ))}
          </div>
        </div>
      ) : (
        file.sections.map((sec, i) => (
          <section className="file-sec glass" key={i}>
            <h3>{sec.h}</h3>
            <ul className="points">
              {sec.b.map((b, j) => <li key={j}>{b}</li>)}
            </ul>
          </section>
        ))
      )}
    </div>
  );
}

export default function SubjectView({ subject }: { subject: Subject }) {
  const [tab, setTab] = useState<Tab>('lessons');
  const [openLecture, setOpenLecture] = useState<number | null>(1);
  const [openFile, setOpenFile] = useState<string | null>(null);
  const [viewer, setViewer] = useState<{ src: string; title: string } | null>(null);

  const tabs: { id: Tab; label: string }[] = [
    { id: 'lessons', label: 'الدروس' },
    { id: 'files', label: 'الملفات' },
    { id: 'read', label: 'المراجعة' },
    { id: 'quiz', label: `الاختبار (${subject.quiz.length})` },
  ];

  return (
    <>
      <section className="sub-hero">
        <a className="back" href={asset('/')}>
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path d="M9 6l6 6-6 6" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
          كل المواد
        </a>
        <div className="sub-title">
          <span className="sub-emoji" aria-hidden="true" style={{ color: subject.tint }}>
            {(() => {
              const Icon = icons[subject.icon];
              return <Icon size={26} />;
            })()}
          </span>
          <h1>{subject.name}</h1>
        </div>
        <p className="lede" style={{ marginTop: 10 }}>
          {subject.blurb}
        </p>
      </section>

      <div className="tabs" role="tablist" aria-label="أقسام المادة">
        {tabs.map((t) => (
          <button
            key={t.id}
            role="tab"
            aria-selected={tab === t.id}
            data-active={tab === t.id}
            className="tab"
            type="button"
            onClick={() => setTab(t.id)}
          >
            {tab === t.id && (
              <motion.span
                layoutId="tab-pill"
                className="tab-pill"
                style={{ inset: '5px 5px 5px 5px', background: `linear-gradient(120deg, ${subject.tint}, ${subject.tint2})` }}
                transition={{ type: 'spring', stiffness: 400, damping: 32 }}
              />
            )}
            <span style={{ position: 'relative', zIndex: 1 }}>{t.label}</span>
          </button>
        ))}
      </div>

      <AnimatePresence mode="wait">
        <motion.div
          key={tab}
          initial={false}
          animate={{ opacity: 1, y: 0 }}
          exit={{ opacity: 0, y: -8 }}
          transition={{ duration: 0.22 }}
        >
          {tab === 'lessons' && (
            <div className="stack">
              {subject.lectures.map((l) => (
                <article className="lecture" key={l.n}>
                  <div className="lecture-head">
                    <span className="num" style={{ background: `linear-gradient(135deg, ${subject.tint}, ${subject.tint2})` }}>
                      {l.n}
                    </span>
                    <div>
                      <h3>{l.title}</h3>
                      <div className="topic">{l.topic}</div>
                    </div>
                  </div>
                  <p>{l.summary}</p>
                  <ul className="points">
                    {l.points.map((p, i) => (
                      <li key={i}>{p}</li>
                    ))}
                  </ul>
                  <div className="videos">
                    {l.videos.map((v) => (
                      <a key={v.url + v.title} className="video-link" href={v.url} target="_blank" rel="noreferrer noopener">
                        <PlayIcon />
                        <span>{v.title}</span>
                        <span style={{ color: 'var(--ink-3)', fontWeight: 500 }}>· {v.channel}</span>
                      </a>
                    ))}
                  </div>
                </article>
              ))}
            </div>
          )}

          {tab === 'files' && (
            subject.files.length === 0 ? (
              <div className="lecture">
                <p>ملفات المادة دي لسه بتتجهز — هتظهر هنا كل ملف لوحده (الكتاب، المحاضرات، بنك الأسئلة).</p>
              </div>
            ) : openFile ? (
              <FileReader
                file={subject.files.find((f) => f.id === openFile) ?? subject.files[0]}
                subject={subject}
                onBack={() => setOpenFile(null)}
              />
            ) : (
              <div className="stack">
                <Extras subject={subject} onOpen={(src, title) => setViewer({ src, title })} />
                <div className="file-grid">
                  {subject.files.map((f) => (
                    <button
                      key={f.id}
                      type="button"
                      className="file-btn"
                      onClick={() => setOpenFile(f.id)}
                      style={{ ['--c1' as string]: subject.tint, ['--c2' as string]: subject.tint2 } as React.CSSProperties}
                    >
                      <span className="file-btn-kind">{f.kind === 'bank' ? 'بنك أسئلة' : f.kind === 'book' ? 'كتاب' : 'محاضرة'}</span>
                      <span className="file-btn-label">{f.label}</span>
                      <span className="file-btn-title">{f.title}</span>
                    </button>
                  ))}
                </div>
              </div>
            )
          )}

          {tab === 'read' && (
            <div className="stack">
              <div className="reader-bar">
                <div>
                  <b>ملخص المادة كامل — PDF</b>
                  <br />
                  <span>نسخة منسّقة للقراءة أو الطباعة، فيها كل محاضرة وأسئلتها.</span>
                </div>
                <a
                  className="btn"
                  href={asset(subject.pdf)}
                  onClick={(e) => {
                    e.preventDefault();
                    setViewer({ src: subject.pdf, title: `الكتاب الكامل — ${subject.name}` });
                  }}
                >
                  افتح الـ PDF
                </a>
              </div>

              {subject.lectures.map((l) => {
                const open = openLecture === l.n;
                return (
                  <div className="lecture" key={l.n}>
                    <button
                      type="button"
                      className="lecture-head"
                      onClick={() => setOpenLecture(open ? null : l.n)}
                      style={{ background: 'none', border: 0, padding: 0, cursor: 'pointer', width: '100%', textAlign: 'start' }}
                      aria-expanded={open}
                    >
                      <span className="num" style={{ background: `linear-gradient(135deg, ${subject.tint}, ${subject.tint2})` }}>
                        {l.n}
                      </span>
                      <div style={{ flex: 1 }}>
                        <h3>{l.title}</h3>
                        <div className="topic">{l.topic}</div>
                      </div>
                      <span style={{ color: 'var(--ink-3)', fontSize: 18 }} aria-hidden="true">
                        {open ? '−' : '+'}
                      </span>
                    </button>
                    {open && (
                      <motion.div initial={{ opacity: 0, height: 0 }} animate={{ opacity: 1, height: 'auto' }} style={{ overflow: 'hidden' }}>
                        <p>{l.summary}</p>
                        <ul className="points">
                          {l.points.map((p, i) => (
                            <li key={i}>{p}</li>
                          ))}
                        </ul>
                      </motion.div>
                    )}
                  </div>
                );
              })}

              <div className="lecture">
                <h3 style={{ marginBottom: 10 }}>الأسئلة والإجابات</h3>
                <div className="reader-article" style={{ padding: 0, background: 'none', border: 0, boxShadow: 'none' }}>
                  {subject.quiz.map((q, i) => (
                    <div className="qa" key={i}>
                      <p className="qq">
                        {i + 1}. {q.q}
                      </p>
                      <p className="aa">
                        الإجابة: {q.type === 'mcq' ? `${LETTERS[q.answer]} — ${q.options[q.answer]}` : q.answer ? 'صح' : 'خطأ'}
                      </p>
                      {q.explain && <p className="rr">{q.explain}</p>}
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )}

          {tab === 'quiz' && <Quiz questions={subject.quiz} tint={subject.tint} />}
        </motion.div>
      </AnimatePresence>

      {viewer && <PdfViewer src={viewer.src} title={viewer.title} onClose={() => setViewer(null)} />}
    </>
  );
}
