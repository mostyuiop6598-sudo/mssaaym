# ابن EST — مكتبة المواد الدراسية

موقع مراجعة عربي (RTL) لخمس مواد دراسية، مبني بـ Next.js 15 + React 19 + TypeScript، بواجهة زجاجية (glassmorphism) وتدرجات لونية، ووضع ليلي ونهاري.

## المحتوى
- خمس مواد: اقتصاديات الخدمات العامة، مبادئ الاستثمار، اقتصاد كلي، قواعد البيانات، تصميم برامج الحاسب الآلي.
- لكل مادة: ملخص كل محاضرة + نقاط أساسية + روابط شرح على يوتيوب.
- لكل مادة ملفات مستقلة تُقرأ لوحدها: الكتاب، المحاضرات، بنوك الأسئلة، المقالي والمصفوفات.
- بنوك أسئلة تفاعلية (اختيار من متعدد + صح/خطأ) مع الإجابات.
- ملخص PDF لكل مادة (باك المراجعة) + مشغّل صوتي لأربع أجزاء لكل مادة.
- وضع ليلي/نهاري محفوظ.

## التشغيل محليًا
```bash
npm install
npm run dev
```
ثم افتح http://localhost:3000

## البناء
```bash
npm run build
npm run start
```

## النشر (Deploy)

الموقع منشور على استضافتين، وكل واحدة بتتبني بـbase path مختلف:

| الاستضافة | اللينك | إزاي بتتنشر |
| --- | --- | --- |
| GitHub Pages | https://mostyuiop6598-sudo.github.io/mssaaym/ | أوتوماتيك مع كل push على `main` — `.github/workflows/deploy.yml`، والبناء بـ`NEXT_PUBLIC_BASE_PATH=/mssaaym` |
| Cloudflare Workers | https://mssaaym.mostyuiop6598.workers.dev | أوتوماتيك مع كل push على `main` — `.github/workflows/deploy-cloudflare.yml` (محتاج الـsecrets `CLOUDFLARE_API_TOKEN` و`CLOUDFLARE_ACCOUNT_ID` في إعدادات الريبو) |

**مهم:** Cloudflare مش مربوط بالريبو من لوحة Cloudflare (مفيش Git integration)، فالنشر عليه بيتم من الـGitHub Action اللي فوق. لو الـAction فشل أو نشرت يدوي، اتأكد إن النسختين الاتنين اتحدّثوا.

### نشر يدوي على Cloudflare
```bash
npm ci
NEXT_PUBLIC_BASE_PATH= npm run build   # لازم basePath تبقى فاضية
npx wrangler deploy                    # بيقرأ الإعدادات من wrangler.jsonc (assets → ./out)
```
لو محتاج توكن صريح: `CLOUDFLARE_API_TOKEN=... CLOUDFLARE_ACCOUNT_ID=f5f072a4e235f56aac988ab5b46de3cf npx wrangler deploy`.

### نشر يدوي على GitHub Pages
مش محتاج أمر: أي push على `main` بيشغّل الـworkflow. تقدر تشغّله يدوي من تبويب Actions → «Deploy to GitHub Pages» → Run workflow.

## البنية
```
app/                 صفحات التطبيق (layout, page, globals.css)
app/subjects/[slug]/ صفحة المادة الواحدة
components/          SubjectView, SubjectGrid, ThemeToggle, Icons
data/                بيانات المواد: types, services, investment, macro, db, java, index
public/fonts/        خط Noto Sans Arabic
public/pdf/          ملخصات PDF لكل مادة
public/audio/        الأجزاء الصوتية لكل مادة (mp3)
```

## ملاحظة عن الصوت
مجلد `public/audio` فيه ٢٠ ملف mp3 (٤ أجزاء × ٥ مواد). لو نزّلت النسخة اللي من غير صوت، حط الملفات بنفس الأسماء: `services-1..4.mp3`، `macro-1..4.mp3`، `inv-1..4.mp3`، `db-1..4.mp3`، `java-1..4.mp3`.

## الحقوق
المحتوى مبني من محاضرات وبنوك أسئلة الطالب. الفيديوهات شرح عربي من يوتيوب (روابط خارجية). الموقع للاستخدام الشخصي في المراجعة.
