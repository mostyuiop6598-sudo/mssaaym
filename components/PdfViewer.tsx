'use client';

import { useCallback, useEffect, useRef, useState } from 'react';
import { asset } from '@/lib/asset';

type Doc = {
  numPages: number;
  getPage: (n: number) => Promise<{
    getViewport: (o: { scale: number }) => { width: number; height: number };
    render: (o: { canvasContext: CanvasRenderingContext2D; viewport: unknown }) => { promise: Promise<void>; cancel: () => void };
  }>;
};

/**
 * In-app PDF viewer. Renders the pages onto a canvas with pdf.js, so it works in
 * browsers and in-app webviews that refuse to display a PDF inline (they would
 * only offer to download it). Direct open/download links stay available.
 */
export default function PdfViewer({ src, title, onClose }: { src: string; title: string; onClose: () => void }) {
  const href = asset(src);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const docRef = useRef<Doc | null>(null);
  const taskRef = useRef<{ cancel: () => void } | null>(null);

  const [status, setStatus] = useState<'loading' | 'ready' | 'error'>('loading');
  const [error, setError] = useState('');
  const [page, setPage] = useState(1);
  const [pages, setPages] = useState(0);
  const [zoom, setZoom] = useState(1.15);

  // load the document once
  useEffect(() => {
    let alive = true;
    (async () => {
      try {
        const pdfjs = await import('pdfjs-dist/legacy/build/pdf');
        pdfjs.GlobalWorkerOptions.workerSrc = asset('/pdfjs/pdf.worker.min.js');
        const doc = (await pdfjs.getDocument({
          url: href,
          // Render glyphs from the embedded font program instead of re-typing the
          // text through @font-face. Arabic PDFs store glyphs in visual order, so
          // the @font-face path lets the browser re-shape and reverse them.
          disableFontFace: true,
          useSystemFonts: false,
        }).promise) as unknown as Doc;
        if (!alive) return;
        docRef.current = doc;
        setPages(doc.numPages);
        setStatus('ready');
      } catch (e) {
        if (!alive) return;
        setError(e instanceof Error ? e.message : 'تعذّر تحميل الملف');
        setStatus('error');
      }
    })();
    return () => {
      alive = false;
    };
  }, [href]);

  // draw the current page
  const draw = useCallback(async () => {
    const doc = docRef.current;
    const canvas = canvasRef.current;
    if (!doc || !canvas) return;
    try {
      const p = await doc.getPage(page);
      const viewport = p.getViewport({ scale: zoom });
      const ratio = Math.min(window.devicePixelRatio || 1, 2);
      canvas.width = Math.floor(viewport.width * ratio);
      canvas.height = Math.floor(viewport.height * ratio);
      canvas.style.width = `${Math.floor(viewport.width)}px`;
      canvas.style.height = `${Math.floor(viewport.height)}px`;
      const ctx = canvas.getContext('2d');
      if (!ctx) return;
      ctx.setTransform(ratio, 0, 0, ratio, 0, 0);
      taskRef.current?.cancel();
      const task = p.render({ canvasContext: ctx, viewport });
      taskRef.current = task;
      await task.promise;
    } catch {
      /* cancelled renders throw; ignore */
    }
  }, [page, zoom]);

  useEffect(() => {
    if (status === 'ready') void draw();
  }, [status, draw]);

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
      if (e.key === 'ArrowLeft') setPage((p) => Math.min(p + 1, pages || p));
      if (e.key === 'ArrowRight') setPage((p) => Math.max(p - 1, 1));
    };
    document.addEventListener('keydown', onKey);
    const prev = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    return () => {
      document.removeEventListener('keydown', onKey);
      document.body.style.overflow = prev;
    };
  }, [onClose, pages]);

  return (
    <div className="viewer-backdrop" role="dialog" aria-modal="true" aria-label={title} onClick={onClose}>
      <div className="viewer" onClick={(e) => e.stopPropagation()}>
        <div className="viewer-head">
          <b>{title}</b>
          <div className="viewer-tools">
            <button className="icon-btn sm" type="button" onClick={() => setZoom((z) => Math.max(0.5, +(z - 0.2).toFixed(2)))} aria-label="تصغير">
              −
            </button>
            <span className="zoom-label">{Math.round(zoom * 100)}%</span>
            <button className="icon-btn sm" type="button" onClick={() => setZoom((z) => Math.min(3, +(z + 0.2).toFixed(2)))} aria-label="تكبير">
              +
            </button>
            <a className="btn sm" href={href} download>
              تحميل
            </a>
            <a className="btn ghost sm" href={href} target="_blank" rel="noreferrer noopener">
              تاب جديد
            </a>
            <button className="icon-btn sm" type="button" onClick={onClose} aria-label="إغلاق العارض">
              ✕
            </button>
          </div>
        </div>

        <div className="viewer-body">
          {status === 'loading' && <p className="viewer-state">بيحمّل الملف…</p>}
          {status === 'error' && (
            <p className="viewer-state">
              مش قادر أعرض الملف هنا ({error}).{' '}
              <a href={href} target="_blank" rel="noreferrer noopener">
                افتحه في تاب جديد
              </a>{' '}
              أو{' '}
              <a href={href} download>
                حمّله
              </a>
              .
            </p>
          )}
          <canvas ref={canvasRef} className="pdf-canvas" style={{ display: status === 'ready' ? 'block' : 'none' }} />
        </div>

        <div className="viewer-foot">
          <div className="pager">
            <button className="icon-btn sm" type="button" onClick={() => setPage((p) => Math.max(p - 1, 1))} disabled={page <= 1} aria-label="الصفحة السابقة">
              ›
            </button>
            <span>
              صفحة {page} من {pages || '—'}
            </span>
            <button
              className="icon-btn sm"
              type="button"
              onClick={() => setPage((p) => Math.min(p + 1, pages || p))}
              disabled={!!pages && page >= pages}
              aria-label="الصفحة التالية"
            >
              ‹
            </button>
          </div>
          <span className="viewer-note">لو الصفحة مش ظاهرة، استخدم «تاب جديد» أو «تحميل».</span>
        </div>
      </div>
    </div>
  );
}
