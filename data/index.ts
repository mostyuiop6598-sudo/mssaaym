import type { Subject } from './types';
import * as services from './services';
import * as investment from './investment';
import * as macro from './macro';
import * as db from './db';
import * as java from './java';

export const subjects: Subject[] = [
  {
    slug: 'services',
    name: 'اقتصاديات الخدمات العامة',
    short: 'الخدمات العامة',
    emoji: '🏛️',
    tagline: 'المالية العامة والسلع العامة والتسعير',
    blurb: 'من مدخل المالية العامة لحد تسعير الخدمات ورسم التزاحم — سبع محاضرات وبنك أسئلة كامل بالإجابات.',
    tint: '#00b894',
    tint2: '#0ea5e9',
    icon: 'scale',
    pdf: '/pdf/services.pdf',
    summaryPdf: '/pdf/summary-services.pdf',
    audio: [
      { label: 'الجزء ١ — المحاضرة ١ و٢: مدخل المالية العامة وأدوات التدخل', src: '/audio/services-1.mp3', dur: '4:59' },
      { label: 'الجزء ٢ — المحاضرة ٣ و٤: تقسيمات السلع والمشروعات العامة', src: '/audio/services-2.mp3', dur: '4:53' },
      { label: 'الجزء ٣ — المحاضرة ٥ و٦: القياس القومي والخصخصة', src: '/audio/services-3.mp3', dur: '4:40' },
      { label: 'الجزء ٤ — المحاضرة ٧ + الفخاخ: التسعير والكفاءة', src: '/audio/services-4.mp3', dur: '4:59' },
    ],
    lectures: services.lectures,
    quiz: services.quiz,
    files: services.files,
  },
  {
    slug: 'investment',
    name: 'مبادئ الاستثمار',
    short: 'الاستثمار',
    emoji: '📈',
    tagline: 'رأس المال العامل وتقييم المقترحات والأسواق',
    blurb: 'النظام المالي قصير الأجل، طرق تقييم المشروعات، الأسواق المالية وأدواتها، وصناديق الاستثمار.',
    tint: '#7c3aed',
    tint2: '#db2777',
    icon: 'trend',
    pdf: '/pdf/investment.pdf',
    summaryPdf: '/pdf/summary-investment.pdf',
    audio: [
      { label: 'الجزء ١ — المحاضرة ١ و٢: رأس المال العامل والاستثمارات طويلة الأجل', src: '/audio/inv-1.mp3', dur: '5:06' },
      { label: 'الجزء ٢ — المحاضرة ٣ و٤: طرق التقييم والأسواق المالية', src: '/audio/inv-2.mp3', dur: '4:39' },
      { label: 'الجزء ٣ — المحاضرة ٥ و٦: سوق المال المصري وأدواته', src: '/audio/inv-3.mp3', dur: '4:47' },
      { label: 'الجزء ٤ — المحاضرة ٧ و٨: المخاطرة والعائد وصناديق الاستثمار', src: '/audio/inv-4.mp3', dur: '4:35' },
    ],
    lectures: investment.lectures,
    quiz: investment.quiz,
    files: investment.files,
  },
  {
    slug: 'macro',
    name: 'اقتصاد كلي',
    short: 'اقتصاد كلي',
    emoji: '📊',
    tagline: 'الحسابات القومية والسياسات الاقتصادية',
    blurb: 'الناتج المحلي والقومي، الاستهلاك والادخار، الطلب والعرض الكلي، وأدوات السياسة المالية والنقدية.',
    tint: '#f59e0b',
    tint2: '#ef4444',
    icon: 'chart',
    pdf: '/pdf/macro.pdf',
    summaryPdf: '/pdf/summary-macro.pdf',
    audio: [
      { label: 'الجزء ١ — المحاضرة ١ و٢: المفاهيم الأساسية والحسابات القومية', src: '/audio/macro-1.mp3', dur: '5:06' },
      { label: 'الجزء ٢ — المحاضرة ٣ و٤: الاستهلاك والادخار والطلب والعرض الكلي', src: '/audio/macro-2.mp3', dur: '5:01' },
      { label: 'الجزء ٣ — المحاضرة ٥ و٦: البطالة والتضخم والناتج القومي', src: '/audio/macro-3.mp3', dur: '5:08' },
      { label: 'الجزء ٤ — المحاضرة ٧ و٨: المسألة المحلولة والسياسات', src: '/audio/macro-4.mp3', dur: '5:12' },
    ],
    lectures: macro.lectures,
    quiz: macro.quiz,
    files: macro.files,
  },
  {
    slug: 'databases',
    name: 'قواعد البيانات',
    short: 'قواعد البيانات',
    emoji: '🗄️',
    tagline: 'SQL والتصميم المفاهيمي والعلاقات',
    blurb: 'البيانات والمعلومات، النماذج والعلاقات، التصميم المفاهيمي، ولغة الاستعلامات SQL — مع بنك أسئلة بمفتاح إجابة.',
    tint: '#2563eb',
    tint2: '#06b6d4',
    icon: 'db',
    pdf: '/pdf/databases.pdf',
    summaryPdf: '/pdf/summary-databases.pdf',
    audio: [
      { label: 'الجزء ١ — المحاضرة ١ و٢: البيانات وقواعد البيانات والملفات', src: '/audio/db-1.mp3', dur: '5:00' },
      { label: 'الجزء ٢ — المحاضرة ٣ و٤: SQL والنماذج والعلاقات', src: '/audio/db-2.mp3', dur: '4:57' },
      { label: 'الجزء ٣ — المحاضرة ٥ و٦: التصميم المفاهيمي والاستعلامات', src: '/audio/db-3.mp3', dur: '5:06' },
      { label: 'الجزء ٤ — مراجعة المادة وأهم الفخاخ', src: '/audio/db-4.mp3', dur: '4:53' },
    ],
    lectures: db.lectures,
    quiz: db.quiz,
    files: db.files,
  },
  {
    slug: 'java',
    name: 'تصميم برامج الحاسب الآلي',
    short: 'تصميم برامج',
    emoji: '☕',
    tagline: 'الخوارزميات ولغة جافا',
    blurb: 'الخوارزميات والمخططات، المتغيرات والشروط والحلقات، وأول برنامج بلغة جافا خطوة بخطوة.',
    tint: '#e11d48',
    tint2: '#f97316',
    icon: 'code',
    pdf: '/pdf/java.pdf',
    summaryPdf: '/pdf/summary-java.pdf',
    audio: [
      { label: 'الجزء ١ — الخوارزميات وأول برنامج جافا', src: '/audio/java-1.mp3', dur: '5:00' },
      { label: 'الجزء ٢ — المتغيرات والأنواع وحلقة while', src: '/audio/java-2.mp3', dur: '4:38' },
      { label: 'الجزء ٣ — الشروط وfor والمدخلات', src: '/audio/java-3.mp3', dur: '5:01' },
      { label: 'الجزء ٤ — تطبيقات عملية ومراجعة', src: '/audio/java-4.mp3', dur: '4:56' },
    ],
    lectures: java.lectures,
    quiz: java.quiz,
    files: java.files,
  },
];

export const totals = {
  subjects: subjects.length,
  lectures: subjects.reduce((n, s) => n + s.lectures.length, 0),
  questions: subjects.reduce((n, s) => n + s.quiz.length, 0),
  videos: subjects.reduce((n, s) => n + s.lectures.reduce((m, l) => m + l.videos.length, 0), 0),
};

export function getSubject(slug: string): Subject | undefined {
  return subjects.find((s) => s.slug === slug);
}
