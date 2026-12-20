import type { Metadata, Viewport } from 'next';
import './globals.css';
import ThemeToggle from '@/components/ThemeToggle';

export const metadata: Metadata = {
  title: 'مدارك — مكتبة المواد',
  description: 'مكتبة مذاكرة شخصية: شرح لكل محاضرة، ملخصات للقراءة، واختبار تفاعلي لكل مادة.',
};

export const viewport: Viewport = {
  width: 'device-width',
  initialScale: 1,
  themeColor: '#f6f5fb',
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="ar" dir="rtl">
      <body>
        <div className="aura" aria-hidden="true">
          <span />
          <span />
          <span />
        </div>
        <header className="topbar">
          <div className="wrap topbar-inner">
            <a className="brand" href="/">
              <span className="brand-mark">م</span>
              <span>مدارك</span>
            </a>
            <span className="spacer" />
            <ThemeToggle />
          </div>
        </header>
        {children}
        <footer className="wrap footer">
          مشروع شخصي للمذاكرة — اتبنى من ملفاتك: المحاضرات وبنوك الأسئلة.
        </footer>
      </body>
    </html>
  );
}
