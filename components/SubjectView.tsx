'use client';

import { useMemo, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import type { Question, Subject, SubjectFile } from '@/data/types';
import { PlayIcon } from './Icons';
import { asset } from '@/lib/asset';
import PdfViewer from './PdfViewer';

const LETTERS = ['أ', 'ب', 'ج', 'د', 'هـ'];

/** "57 د" — the lecture's video length, kept honest (minutes only in the data). */
function minutes(m?: number) {
  return m ? `${m} د` : '';
}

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
        <p>{pct >= 80 ? 'مستوى ممتاز — المادة مستقرة معاك.' : pct >= 50 ? 'كويس، بس فيه نقط محتاجة مراجعة.' : 'ارجع للمراجعة الأول وبعدين جرّب تاني.'}</p>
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
        <motion.div key={index} className="qcard" initial={false} animate={{ opacity: 1, y: 0 }} exit={{ opacity: 0, y: -10 }} transition={{ duration: 0.22 }}>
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
                <button key={i} type="button" className="option" data-state={state} onClick={() => check(i)} aria-pressed={picked === i}>
                  <span className="key">{q.type === 'mcq' ? LETTERS[i] : i === 0 ? '✓' : '✗'}</span>
                  <span>{opt}</span>
                </button>
              );
            })}
          </div>

          {checked && (
            <motion.div initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }}>
              <div className="explain">
                <strong style={{ color: isCorrect ? '#0b8a3e' : '#d70015' }}>{isCorrect ? 'إجابة صحيحة. ' : 'الإجابة الصح: '}</strong>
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

function FileReader({ file, subject, onBack }: { file: SubjectFile; subject: Subject; onBack: () => void }) {
  return (
    <div className="stack">
      <button type="button" className="back" onClick={onBack} style={{ background: 'none', border: 0, cursor: 'pointer', padding: 0, color: 'var(--ink-3)' }}>
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M9 6l6 6-6 6" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
        كل ملفات المادة
      </button>
      <div className="file-head">
        <span className="file-kind" style={{ background: subject.color }}>
          {file.kind === 'bank' ? 'بنك' : file.kind === 'book' ? 'كتاب' : 'محاضرة'}
        </span>
        <h2>{file.title}</h2>
        <p>{file.subtitle}</p>
      </div>

      {file.useQuiz ? (
        <div>
          {(file.questions ?? subject.quiz).map((q, i) => (
            <div className="qa" key={i}>
              <p className="qq">
                {i + 1}. {q.q}
              </p>
              <p className="aa">الإجابة: {q.type === 'mcq' ? `${LETTERS[q.answer]} — ${q.options[q.answer]}` : q.answer ? 'صح' : 'خطأ'}</p>
              {q.explain && <p className="rr">{q.explain}</p>}
            </div>
          ))}
        </div>
      ) : (
        file.sections.map((sec, i) => (
          <section className="file-sec" key={i}>
            <h3>{sec.h}</h3>
            <ul className="points">
              {sec.b.map((b, j) => (
                <li key={j}>{b}</li>
              ))}
            </ul>
          </section>
        ))
      )}
    </div>
  );
}

export default function SubjectView({ subject }: { subject: Subject }) {
  const [mode, setMode] = useState<'page' | 'quiz'>('page');
  const [openLec, setOpenLec] = useState<number | null>(null);
  const [allQuestions, setAllQuestions] = useState(false);
  const [openFile, setOpenFile] = useState<string | null>(null);
  const [viewer, setViewer] = useState<{ src: string; title: string } | null>(null);

  const full = { src: subject.pdf, title: `الكتاب الكامل — ${subject.name}` };
  const summary = { src: subject.summaryPdf ?? subject.pdf, title: `ملخص ${subject.name}` };
  const firstVideo = subject.lectures.flatMap((l) => l.videos)[0];

  return (
    <div style={{ ['--c' as string]: subject.color } as React.CSSProperties}>
      <section className="sub-band">
        <div className="wrap">
          <a className="back" href={asset('/')}>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <path d="M9 6l6 6-6 6" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
            </svg>
            كل المواد
          </a>
          <h1>{subject.name}</h1>
          <p className="lede">{subject.blurb}</p>
        </div>
      </section>

      <div className="wrap page-body">
        {mode === 'quiz' ? (
          <section className="block">
            <div className="quiz-top" style={{ marginBottom: 14 }}>
              <h2 style={{ margin: 0, fontSize: 19, fontWeight: 800 }}>امتحان {subject.name}</h2>
              <button className="btn ghost sm" type="button" onClick={() => setMode('page')}>
                رجوع للمادة
              </button>
            </div>
            <Quiz questions={subject.quiz} tint={subject.color} />
          </section>
        ) : (
          <>
            <div className="cards3">
              <button className="paper" type="button" onClick={() => setViewer(full)}>
                <span>
                  <b>الكتاب الكامل</b>
                  <span className="pages">PDF · {subject.pages.full} صفحة</span>
                </span>
                <span className="paper-act">
                  اقرأ الآن
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                    <path d="M15 6l-6 6 6 6" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" />
                  </svg>
                </span>
              </button>

              <button className="paper" type="button" onClick={() => setViewer(summary)}>
                <span>
                  <b>الملخص</b>
                  <span className="pages">PDF · {subject.pages.summary} صفحة</span>
                </span>
                <span className="paper-act">
                  اقرأ الآن
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                    <path d="M15 6l-6 6 6 6" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" />
                  </svg>
                </span>
              </button>

              {firstVideo && (
                <a className="video-card" href={firstVideo.url} target="_blank" rel="noreferrer noopener">
                  <span className="video-thumb">
                    <span className="play" aria-hidden="true">
                      <PlayIcon size={18} />
                    </span>
                  </span>
                  <span className="video-cap">
                    <b>شرح المادة بالفيديو</b>
                    <span>{firstVideo.channel}</span>
                    <span>{minutes(firstVideo.minutes)} · افتح على يوتيوب</span>
                  </span>
                </a>
              )}
            </div>

            <section className="block">
              <h2>المحاضرات</h2>
              <p className="hint">{subject.lectures.length} محاضرة — افتح أي واحدة تشوف ملخصها ونقطها والفيديوهات.</p>
              <ul className="lec-list">
                {subject.lectures.map((l) => {
                  const open = openLec === l.n;
                  return (
                    <li className="lec" key={l.n}>
                      <button className="lec-row" type="button" onClick={() => setOpenLec(open ? null : l.n)} aria-expanded={open}>
                        <span className="lec-n">{l.n}</span>
                        <span className="lec-name">
                          {l.title}
                          <span className="lec-topic">{l.topic}</span>
                        </span>
                        <span className="lec-dur">{minutes(l.videos[0]?.minutes)}</span>
                      </button>
                      {open && (
                        <motion.div className="lec-body" initial={{ opacity: 0, height: 0 }} animate={{ opacity: 1, height: 'auto' }} style={{ overflow: 'hidden' }}>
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
                                <span className="ch">· {v.channel}</span>
                              </a>
                            ))}
                          </div>
                        </motion.div>
                      )}
                    </li>
                  );
                })}
              </ul>
            </section>

            {subject.audio && subject.audio.length > 0 && (
              <section className="block">
                <h2>الملخصات الصوتية</h2>
                <p className="hint">أربع أجزاء تسمعها في أي وقت — من غير ما تقرا.</p>
                <div className="audio-list">
                  {subject.audio.map((p, i) => (
                    <div className="audio-row" key={i}>
                      <span className="audio-n">{i + 1}</span>
                      <div className="audio-meta">
                        <b>{p.label}</b>
                        <span>{p.dur ? `مدة الجزء ${p.dur}` : 'جاهز للاستماع'}</span>
                      </div>
                      {p.src && <audio className="audio-player" controls preload="metadata" src={asset(p.src)} />}
                    </div>
                  ))}
                </div>
              </section>
            )}

            <section className="exam">
              <div className="exam-txt">
                <h3>امتحان المادة</h3>
                <p>
                  {subject.quiz.length} سؤال من كل المحاضرات، وكل إجابة معاها تفسير — تقدر تمتحن نفسك أو تشوف كل
                  الأسئلة وإجاباتها.
                </p>
              </div>
              <div className="exam-actions">
                <button className="btn red" type="button" onClick={() => setMode('quiz')}>
                  ابدأ الامتحان
                </button>
                <button className="btn ghost" type="button" onClick={() => setAllQuestions((v) => !v)}>
                  {allQuestions ? 'اخفِ الأسئلة' : `كل الأسئلة (${subject.quiz.length})`}
                </button>
              </div>
            </section>

            {allQuestions && (
              <section className="block">
                <h2>كل الأسئلة والإجابات</h2>
                <p className="hint">{subject.quiz.length} سؤال — الإجابة الصح وتفسيرها تحت كل سؤال.</p>
                <div>
                  {subject.quiz.map((q, i) => (
                    <div className="qa" key={i}>
                      <p className="qq">
                        {i + 1}. {q.q}
                      </p>
                      <p className="aa">الإجابة: {q.type === 'mcq' ? `${LETTERS[q.answer]} — ${q.options[q.answer]}` : q.answer ? 'صح' : 'خطأ'}</p>
                      {q.explain && <p className="rr">{q.explain}</p>}
                    </div>
                  ))}
                </div>
              </section>
            )}

            {subject.files.length > 0 && (
              <section className="block">
                <h2>ملفات المادة</h2>
                <p className="hint">الكتاب والمحاضرات وبنك الأسئلة — مكتوبة ومقسّمة.</p>
                {openFile ? (
                  <FileReader
                    file={subject.files.find((f) => f.id === openFile) ?? subject.files[0]}
                    subject={subject}
                    onBack={() => setOpenFile(null)}
                  />
                ) : (
                  <div className="file-grid">
                    {subject.files.map((f) => (
                      <button key={f.id} type="button" className="file-btn" onClick={() => setOpenFile(f.id)}>
                        <span className="file-btn-kind">{f.kind === 'bank' ? 'بنك أسئلة' : f.kind === 'book' ? 'كتاب' : 'محاضرة'}</span>
                        <span className="file-btn-label">{f.label}</span>
                        <span className="file-btn-title">{f.title}</span>
                      </button>
                    ))}
                  </div>
                )}
              </section>
            )}
          </>
        )}
      </div>

      {viewer && <PdfViewer src={viewer.src} title={viewer.title} onClose={() => setViewer(null)} />}
    </div>
  );
}
