import SubjectGrid from '@/components/SubjectGrid';
import { subjects, totals } from '@/data';

export default function HomePage() {
  return (
    <main className="wrap">
      <section className="hero">
        <span className="eyebrow">
          <span className="dot" aria-hidden="true" />
          فصل أول — خمس مواد
        </span>
        <h1 className="display">
          كل موادك في مكان واحد، <em>مرتّبة للمراجعة</em>
        </h1>
        <p className="lede">
          كل مادة فيها كارت واحد: شرح لكل محاضرة مع فيديو عربي، ملخص للقراءة تقدر تفتحه أو تحمّله PDF،
          واختبار تفاعلي بإجابات وتفسير — مبني من محاضراتك وبنوك أسئلتك.
        </p>
        <div className="stats">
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
        </div>
      </section>

      <div className="section-head">
        <h2>المواد</h2>
        <p>اختار المادة وابدأ من الدروس أو الاختبار</p>
      </div>

      <SubjectGrid subjects={subjects} />
    </main>
  );
}
