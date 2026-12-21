# ابن EST — تطبيق أندرويد لمكتبة المواد الدراسية

تطبيق أندرويد عربي (RTL) مبني بـ **Kotlin + Jetpack Compose + Material 3** لخمس مواد دراسية، مع العمل بدون إنترنت لكل الكتب والملخصات والصوتيات والاختبارات.

## المحتوى والمميزات
- **خمس مواد دراسية** بنفس التصميم والألوان: اقتصاديات الخدمات العامة، مبادئ الاستثمار، اقتصاد كلي، قواعد البيانات، تصميم برامج الحاسب الآلي.
- **33 محاضرة** قابلة للتوسيع مع الملخص والنقاط الأساسية وروابط الشرح على يوتيوب.
- **عارض PDF مدمج** (عبر `PdfRenderer`) للكتاب الكامل والملخص لكل مادة مع التكبير والتصغير، التنقل بين الصفحات، المشاركة، والفتح في تطبيق خارجي.
- **20 ملخص صوتي (MP3)** مدمج داخل التطبيق للعمل أوفلاين مع مشغّل صوتي مدمج وشريط تقديم/تأخير.
- **492 سؤال تفاعلي** (اختيار من متعدد + صح/خطأ) مع تفسير الإجابات، إعادة الترتيب العشوائي، وحلقة النتيجة النهائية، بالإضافة لعرض كل الأسئلة وإجاباتها.
- **ملفات المادة المكتوبة**: الكتب والمحاضرات وبنوك الأسئلة مقسّمة وجاهزة للقراءة داخل التطبيق.
- **وضع ليلي ونهاري محفوظ** لصفحات المواد عبر `DataStore Preferences` (مع بقاء الصفحة الرئيسية داكنة كما في التصميم الأصلي).
رابط ال apk
https://www.mediafire.com/file/3v9d3yvfj4uscuw/ابن+EST_1.0.apk/file

## البنية الأساسية
```
app/src/main/
├── assets/
│   ├── audio/        20 ملف MP3 للملخصات الصوتية
│   ├── data/         subjects.json (كامل بيانات المواد والأسئلة)
│   └── pdf/          10 ملفات PDF (الكتب الكاملة والملخصات)
├── java/com/example/
│   ├── data/         Models, StudyRepository, ThemePreferences
│   ├── ui/
│   │   ├── components/  TopBar, PdfViewerDialog, QuizSection, FileReaderView
│   │   ├── screens/     HomeScreen, SubjectScreen
│   │   ├── theme/       Theme.kt (RTL + NotoSansArabic)
│   │   ├── AudioPlayerController.kt
│   │   └── MainViewModel.kt
│   └── MainActivity.kt
└── res/
    ├── font/         Noto Sans Arabic (Regular, SemiBold, Bold)
    └── mipmap-*/     أيقونة التطبيق المخصصة (Adaptive Icon)
```

## البناء
- JDK 21, Gradle 9.3.1, AGP 9.1.1, Android SDK 36 (`minSdk 24`)
- ملف APK الناتج: `app/build/outputs/apk/debug/app-debug.apk`
