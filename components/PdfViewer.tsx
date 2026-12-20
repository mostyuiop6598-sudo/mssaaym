'use client';

import { useEffect } from 'react';
import { asset } from '@/lib/asset';

/**
 * In-app PDF viewer. Renders the file inside the page so it can be read without
 * leaving the site, and keeps direct open/download links for browsers that
 * refuse to render PDFs inline (in-app browsers such as WhatsApp's).
 */
export default function PdfViewer({ src, title, onClose }: { src: string; title: string; onClose: () => void }) {
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    document.addEventListener('keydown', onKey);
    const prev = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    return () => {
      document.removeEventListener('keydown', onKey);
      document.body.style.overflow = prev;
    };
  }, [onClose]);

  const href = asset(src);

  return (
    <div className="viewer-backdrop" role="dialog" aria-modal="true" aria-label={title} onClick={onClose}>
      <div className="viewer" onClick={(e) => e.stopPropagation()}>
        <div className="viewer-head">
          <b>{title}</b>
          <div className="viewer-tools">
            <a className="btn sm" href={href} download>
              تحميل
            </a>
            <a className="btn ghost sm" href={href} target="_blank" rel="noreferrer noopener">
              تاب جديد
            </a>
            <button className="icon-btn" type="button" onClick={onClose} aria-label="إغلاق العارض">
              ✕
            </button>
          </div>
        </div>
        <div className="viewer-body">
          <iframe src={href} title={title} />
        </div>
        <p className="viewer-note">
          لو الملف مش ظاهر جوه الصفحة — وده بيحصل في متصفحات التطبيقات زي واتساب وفيس بوك — اضغط{' '}
          <a href={href} target="_blank" rel="noreferrer noopener">
            افتح في تاب جديد
          </a>{' '}
          أو{' '}
          <a href={href} download>
            حمّل الملف
          </a>
          .
        </p>
      </div>
    </div>
  );
}
