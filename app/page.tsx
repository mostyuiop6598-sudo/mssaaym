import SubjectGrid from '@/components/SubjectGrid';
import { subjects, totals } from '@/data';

export default function HomePage() {
  return (
    <main>
      <section className="hero">
        <div className="hero-papers" aria-hidden="true">
          <i style={{ top: '8%', left: '4%', transform: 'rotate(-14deg)' }} />
          <i style={{ top: '1%', left: '30%', transform: 'rotate(9deg)', opacity: 0.09 }} />
          <i style={{ top: '10%', right: '2%', transform: 'rotate(12deg)', opacity: 0.13 }} />
          <i style={{ bottom: '6%', right: '26%', transform: 'rotate(-8deg)', opacity: 0.08 }} />
          <i style={{ bottom: '-6%', left: '14%', transform: 'rotate(6deg)', opacity: 0.08 }} />
          <i style={{ bottom: '2%', right: '3%', transform: 'rotate(-18deg)', opacity: 0.11 }} />
        </div>
        <div className="wrap">
          <span className="eyebrow">
            <span className="dot" aria-hidden="true" />
            فصل أول — خمس مواد
          </span>
          <h1>
            كل موادك في مكان واحد،
            <br />
            <em>ومرتّبة للمراجعة</em>
          </h1>
          <p className="lede">
            شرح لكل محاضرة، ملخص للقراءة والتحميل، ملخصات صوتية تسمعها في الطريق، وامتحان تفاعلي بإجابات
            وتفسير — مبني من محاضراتك وبنوك أسئلتك.
          </p>
          <a className="cta" href="#subjects">
            اختار المادة
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <path d="M12 5v14M6 13l6 6 6-6" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" />
            </svg>
          </a>
        </div>
      </section>

      <section className="wrap shelf" id="subjects">
        <h2 className="ask">تبدأ بإيه النهارده؟</h2>
        <SubjectGrid subjects={subjects} />
      </section>

      <section className="wrap stats-row">
        <div className="stat">
          <b>{totals.subjects}</b>
          <span>مواد</span>
        </div>
        <div className="stat">
          <b>{totals.lectures}</b>
          <span>محاضرة</span>
        </div>
        <div className="stat">
          <b>{totals.questions}</b>
          <span>سؤال في الاختبارات</span>
        </div>
        <div className="stat">
          <b>{totals.videos}</b>
          <span>فيديو شرح</span>
        </div>
      </section>
    </main>
  );
}
