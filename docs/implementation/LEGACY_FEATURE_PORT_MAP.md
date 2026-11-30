# خريطة نقل ميزات التطبيق السابق إلى AAS2

تاريخ التدقيق: 2026-11-30  
المصدر المقروء: `asimalimikial-rgb/Ali-andd-aboudy-scholars`، فرع `main`، ملف `index.html` واختبارات `scripts/test-child-ux-regressions.mjs`.  
قاعدة النقل: التطبيق السابق للقراءة فقط؛ لا تعديل عليه ولا نقل لبنك أسئلته أو بياناته إلى AAS2.

## 1) استكمال الجلسة المحفوظة — أعلى أولوية

### ما كان يفعله التطبيق السابق فعلياً
كانت `saveLessonSession()` تحفظ في `activeLesson`:
- نسخة مخطط الجلسة `version` وهوية الطفل.
- ترتيب معرفات الأسئلة بالكامل `questionIds` ومؤشر السؤال الحالي `index`.
- عدد الإجابات الصحيحة، نوع الجولة، اليوم، المادة، والكتاب.
- نتيجة كل سؤال في `roundResults`، وعدد إجابات المراجعة الصحيحة.
- عدد المحاولات في السؤال الجاري.
- شاشة العودة (book أو dashboard) ووقت آخر تحديث.
- الحفظ يتم عند بدء الجولة، وبعد الإجابة، وبعد تسجيل النتيجة، وعند الانتقال للسؤال التالي، وعند الرجوع أو الخروج إلى الشاشة الرئيسية.

### منطق الاستعادة والتحقق
- التحقق من نسخة checkpoint وهوية الطفل وصحة قائمة معرفات الأسئلة.
- إعادة بناء queue من بنك الأسئلة باستخدام IDs المحفوظة، لا بإعادة خلط الأسئلة.
- التحقق من وجود كل سؤال وأنه تابع للطفل نفسه.
- التحقق من أن index عدد صحيح داخل حدود queue.
- إذا فشل التحقق: حذف checkpoint غير الصالح فقط، مع الاحتفاظ بسجل المحاولات والنتائج السابقة.
- إعادة roundResults بطول queue نفسه، واستعادة mode/day/subject/book/returnScreen.
- استعادة المحاولة الحالية ضمن حد المحاولتين، دون السماح بتجاوز سياسة السؤال.

## 2) الفجوة الحالية في AAS2

| المجال | الحالة الحالية في AAS2 | المطلوب لإغلاق الفجوة |
|---|---|---|
| استعادة آخر إجابة | منفذة في PR #16 من Room بحسب learner + activity + pack id/version | الاحتفاظ بها؛ لا تستبدل سجل Room |
| استعادة عدد المحاولات الخاطئة للسؤال الحالي | منفذة ومختبرة | اختبار إعادة فتح التطبيق بين المحاولتين |
| حفظ ترتيب أنشطة الدرس ومؤشر النشاط | غير مكتمل؛ `rememberSaveable` لا يكفي كـ durable local checkpoint | حفظ queue IDs + index في DataStore |
| حفظ سياق العودة | جزئي عبر Compose state فقط | حفظ domain/book/unit/lesson وreturn destination |
| حفظ نتائج الجولة وملخصها | Room يسجل كل محاولة، لكن checkpoint لا يستعيد ملخص الجولة | اشتقاق النتائج من Room وربطها بمعرفات queue؛ لا تكرر كتابة النتائج |
| استعادة الجلسة بعد force-stop | غير مثبتة حالياً | DataStore checkpoint + اختبارات process recreation |
| معالجة checkpoint قديم/محتوى محدث | لم تُغلق بالكامل | التحقق من learner + pack id/version + IDs، وإبطال checkpoint فقط عند mismatch |

## 3) تصميم AAS2 المقترح

### Data model
إنشاء `LearningSessionCheckpoint` مستقل عن Room، محفوظ محلياً في DataStore:
- `schemaVersion`
- `learnerId`
- `contentPackId` و`contentPackVersion`
- `sessionId` و`sessionMode`
- `domainId` و`bookId` و`unitId` و`lessonId`
- `activityIds` بترتيبها الثابت و`currentActivityIndex`
- `returnDestination`
- `updatedAtEpochMillis`

يظل سجل المحاولات والتقييمات في Room هو المصدر المرجعي للنتائج؛ لا نخزن نسخة ثانية متضاربة من كل الإجابات داخل DataStore. عند الاستعادة، تُستعاد حالة السؤال الجاري من `ActivitySubmissionService.restoreSessionState`.

### قواعد الحفظ
- الحفظ بعد اختيار النشاط وقبل عرضه.
- الحفظ بعد كل إجابة مقيمة وبعد تحديث index.
- الحفظ عند الرجوع من السؤال إلى الدرس، وعند إيقاف التطبيق أو الانتقال للخلفية عندما يكون ذلك ممكناً.
- تحديث checkpoint atomically في DataStore.
- لا تحفظ بيانات طفل في checkpoint طفل آخر؛ learnerId جزء إلزامي من المفتاح والتحقق.

### قواعد الاستعادة
1. قراءة checkpoint بعد تحميل content pack.
2. التحقق من schemaVersion وlearnerId وpackId/version.
3. التحقق من أن جميع activityIds موجودة مرة واحدة في الحزمة وتتبع الدرس المحدد.
4. التحقق من index وحدود القائمة.
5. إذا كان صحيحاً: إعادة فتح نفس الدرس ونفس النشاط دون إعادة shuffle.
6. إذا كان غير صالح: مسح checkpoint فقط وإظهار خيار بدء الدرس من جديد؛ لا تمسح Room attempts أو progress.
7. بعد إكمال الدرس بالكامل: مسح checkpoint الخاص بهذه الجولة فقط.

## 4) Phonics Studio — ما يمكن نقله

- التطبيق السابق يحتوي على شاشة Phonics Studio، تقسيم مجموعات أصوات، بطاقة لكل grapheme، IPA، مثال، مؤشر تقدم، وتشغيل صوت منفصل لكل صوت.
- الصوتيات مدمجة محلياً في التطبيق السابق عبر 49 ملف MP3؛ لا يعني ذلك أن أصول الصوت تنتقل تلقائياً إلى AAS2. يلزم تحقق الترخيص على مستوى الحزمة والالتزام بالإسناد وعدم توفير الملفات منفصلة.
- لا ننقل عناوين/نصوص Jolly Phonics أو الأغاني أو تعليمات عربية أو تصميم CSS/HTML كما هي.
- يعاد بناء التجربة بـ Compose: sound group → grapheme card → IPA/word example → offline audio → learner mastery marker.
- المحتوى التعليمي في AAS2 يكون English-first، وتُراجع مجموعات Ali KG2 وAboudy Grade 2 بشكل منفصل.

## 5) بقية ميزات التطبيق السابق

| الميزة | القرار في AAS2 | التنفيذ/الاعتماد |
|---|---|---|
| Error Notebook | اعتماد | ربط الأخطاء بمهارة/نشاط، ومراجعتها دون عقوبة |
| Smart Learning Coach | اعتماد تدريجي | توصية deterministic من المهارات المستحقة وغير المتقنة؛ لا نموذج أسود |
| My Word Collector | اعتماد بعد توسيع القراءة | حفظ الكلمات المرتبطة بنشاط/سياق مع الصوت المحلي إن توفر |
| Sound Safari / Word Builder / Number Trail | اعتماد بعد إعادة تصميم | ألعاب قصيرة مرتبطة بمهارات ومحتوى pack؛ لا توليد سؤال عشوائي غير معتمد |
| Daily Challenge | اختياري/مؤجل | لا ضغط streak ولا عقوبة على عدم الاستخدام |
| Phonics Studio | اعتماد | وحدة مستقلة بمحتوى وتدرج مناسبين لكل طفل |
| Parent Dashboard | اعتماد | مؤشرات تقدم لكل طفل، دقة، محاولات، دروس ومهارات؛ لا مقارنة بين الأخوين |
| Stars / streak pressure / leaderboard | مرفوض | لا منافسة ولا ضغط يومي |
| Auto-generated distractors وقت التشغيل | مرفوض | الخيارات والإجابات ثابتة ومراجعة ضمن المحتوى |

## 6) معايير قبول نقل الجلسة

- [ ] يستأنف الطفل نفسه الجلسة بنفس ترتيب الأنشطة ونفس المؤشر بعد force-stop وإعادة الفتح.
- [ ] لا تتسرب جلسة علي إلى عبودي أو العكس.
- [ ] لا تُستعاد جلسة إذا تغيّر contentPackId أو contentPackVersion.
- [ ] لا يقبل checkpoint نشاطاً مفقوداً أو مكرراً أو خارج الدرس.
- [ ] لا يمسح checkpoint غير الصالح سجلات Room أو التقدم السابق.
- [ ] تستعاد حالة السؤال الجاري وعدد المحاولات بصورة صحيحة.
- [ ] تظل سياسة المحاولتين كما هي.
- [ ] لا يتطلب الاستكمال اتصالاً بالإنترنت.
- [ ] تُختبر العودة إلى الكتاب/الدرس الصحيح، لا إلى الشاشة الرئيسية دائماً.

## الحالة
- تدقيق التطبيق السابق: اكتمل على مستوى الوظائف الأساسية في ملف الواجهة واختبارات UX.
- حالة السؤال الجاري: منفذة في PR #16 واجتازت CI على commit `49182c6`.
- Durable lesson/session checkpoint: مواصفة محددة، التنفيذ والاختبارات ما زالت مفتوحة.
- Phonics Studio: مواصفة نقل جاهزة؛ لم يتم استيراد محتوى أو أصول بعد.


## تصحيح الحالة الحالية — 1 ديسمبر 2026

هذا التحديث يحل محل أي وصف سابق في الجدول أعلاه يتعارض مع حالة التنفيذ الحالية:

- Durable lesson/session checkpoint أُضيف في PR #16 عبر DataStore بمفتاح منفصل لكل متعلم، مع تحقق من pack/version والقائمة canonical والترتيب والمؤشر. اختبار Android instrumentation يثبت القراءة عبر instance جديدة وعزل الطفلين، وقد اجتاز Android CI run [46526682064](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46526682064) على API 35 emulator. هذا لا يساوي اختبار force-stop/process-death على هاتف فعلي.
- Parent Dashboard موجودة في `ParentDashboardScreen.kt` وتعرض summary وreview queue وتقدم المهارات؛ المطلوب توسيعها ومراجعة UX.
- Offline audio العام موجود ومربوط بالـ renderer؛ 2,976 ملف OGG تغطي 496 نشاطاً إنجليزياً في prompt/options/correct feedback/incorrect feedback، وتتحقق Content Validation من سلامة الملفات والمراجع. لا تخلط ذلك بوجود Phonics Studio مستقلة.
- Phonics Studio المستقلة، Error Notebook، Word Collector، Learning Coach والألعاب المنقولة ما زالت غير مكتملة/غير موجودة كواجهات مستقلة.
- لا يتم اعتبار الاختبار اليدوي على هاتف فعلي منجزاً بناءً على emulator CI.


## تحديث الميزات المنقولة — 1 ديسمبر 2026

- **Learning Coach:** مفعّل في الصفحة الرئيسية عبر محرك توصية شفاف يقدّم الأخطاء المتكررة والمراجعات المستحقة قبل المهارات الجديدة.
- **Phonics Studio:** شاشة تدريب مبنية على أنشطة الصوتيات المعلّمة صراحةً في content pack؛ لا تنشئ IPA أو نطقاً من التخمين.
- **Error Notebook:** موجودة داخل Parent Dashboard، وتعرض unresolved review items وآخر إجابة خاطئة والإجابة الصحيحة وعدد المحاولات.
- **Word Collector:** يحفظ كلمات الإجابة الصحيحة ذات الكلمة الواحدة من أنشطة اللغة محلياً لكل متعلم في DataStore.
- **Sound Safari / Word Builder / Number Trail:** أوضاع لعب قصيرة تستخدم بنك الأسئلة المعتمد وسجل المحاولات الأصلي؛ لا تُنشئ distractors عشوائية.
- **Offline audio:** يعاد استخدام الصوت المحلي الموثق للأنشطة الإنجليزية؛ لم تُنسخ أصوات Phonicademy أو التطبيق القديم.
- هذه الميزات موجودة في PR #16 على الفرع feat/learning-engine-and-source-adoption. لا يعتبر Android CI مكتملًا حتى ينجح rerun بعد إصلاح Compose timeout. لا يُساوى emulator QA باختبار الهاتف الفعلي.


## حالة الإغلاق النهائية — 1 ديسمبر 2026

- Durable session checkpoint، Learning Coach، Phonics Studio، Word Collector، Sound Safari، Word Builder، Number Trail، Error Notebook وOffline audio كلها مدمجة في main عبر PR #16.
- Android CI run 46535280450 على commit 6009467 نجح بجميع الاختبارات، بما فيها 7/7 اختبارات API 35 emulator. Main CI run 46535970165 نجح كذلك.
- Parent assessment manager دُمج في PR #17 بعد Content Validation run 46536168053، وIssue #14 مغلق.
- PR #16 و#17 مدمجان؛ PR #1 و#7 و#8 و#15 مغلقة مع حفظ الفروع التاريخية. لا توجد PRs أو Issues مفتوحة.
- Debug APK v0.3.0 / versionCode 4 منشور في GitHub pre-release v0.3.0-preview.1؛ هذا Debug Preview وليس production-signed.
- الاختبارات على هاتف فعلي (Force Stop/process-death، سماع جميع الأصوات، ومراجعة UX/visual) تظل اختبار قبول ميدانياً لا يستطيع GitHub emulator إثباته.
