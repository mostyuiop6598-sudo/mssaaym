import type { Metadata, Viewport } from 'next';
import localFont from 'next/font/local';
import './globals.css';
import ThemeToggle from '@/components/ThemeToggle';
import { asset } from '@/lib/asset';

const notoArabic = localFont({
  src: [
    { path: '../public/fonts/NotoSansArabic-Regular.ttf', weight: '400', style: 'normal' },
    { path: '../public/fonts/NotoSansArabic-SemiBold.ttf', weight: '600', style: 'normal' },
    { path: '../public/fonts/NotoSansArabic-Bold.ttf', weight: '700', style: 'normal' },
  ],
  variable: '--font-noto-arabic',
  display: 'swap',
});

export const metadata: Metadata = {
  title: 'ابن EST — مكتبة المواد',
  description: 'مكتبة مذاكرة شخصية: شرح لكل محاضرة، ملخصات للقراءة، واختبار تفاعلي لكل مادة.',
};

export const viewport: Viewport = {
  width: 'device-width',
  initialScale: 1,
  themeColor: '#f6f5fb',
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="ar" dir="rtl" className={notoArabic.variable}>
      <body>
      <script
        dangerouslySetInnerHTML={{
          __html:
            "try{document.documentElement.dataset.page=location.pathname.indexOf('/subjects/')>-1?'inner':'home';}catch(e){document.documentElement.dataset.page='inner';}",
        }}
      />

        <div className="aura" aria-hidden="true">
          <span />
          <span />
          <span />
        </div>
        <header className="topbar">
          <div className="wrap topbar-inner">
            <a className="brand" href={asset('/')}>
              <span className="brand-mark">MO</span>
              <span>ابن EST</span>
            </a>
            <span className="spacer" />
            <ThemeToggle />
          </div>
        </header>
        {children}
        <footer className="wrap footer">
          مشروع شخصي للمذاكرة — اتبنى من ملفاتك: المحاضرات وبنوك الأسئلة.
          <span className="made-by" dir="ltr">Made By Mostafa Salah</span>
        </footer>
      </body>
    </html>
  );
}
