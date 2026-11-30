# خطة التنفيذ المتوازي — AAS2

تاريخ البدء: 2026-11-30
فرع العمل: `feat/learning-engine-and-source-adoption`
قاعدة العمل: `main` دون تعديل مباشر.

## مسارات التنفيذ

### P0-A — استمرارية حالة السؤال (تنفيذ أولي في PR #16)
- أُضيفت استعادة حالة آخر إجابة مسجلة من Room بحسب learner + activity + pack id/version.
- تُستعاد الإجابة الصحيحة أو الخاطئة والتغذية الراجعة وعدد الأخطاء المتتالية بعد إعادة إنشاء Compose/process.
- أُضيفت اختبارات لعزل الطفلين والـ pack version واستعادة المحاولة الأولى والنجاح والخطأ النهائي.
- لا توجد Room migration؛ يعتمد الحل على أعمدة snapshot الموجودة في schema v2.
- أُغلق حفظ موضع الدرس وترتيب النشاط الكامل عبر DataStore checkpoint مستقل لكل learner، مع تحقق pack/version والمسار وقائمة النشاط canonical وترتيبها والمؤشر الحالي. اختبار Android instrumentation وJVM يثبتان الاستعادة والعزل؛ اختبار Force Stop على هاتف فعلي يبقى قبولاً يدوياً.
- الحفاظ على سياسة المحاولتين.

### P0-B — مواءمة كتالوج الكتب
- مقارنة bookId وruntimeMappedActivities وunit/lesson mapping مع content packs الفعلية.
- لا تُغيّر status أو أعداد التغطية قبل تحديد دلالة كل حقل ومصدره.
- إضافة validator يمنع اختلاف counts والمراجع غير الموجودة، ويصدر تقريراً يميز authored عن runtime mapped وعن Additional Practice.

### P1-A — Spaced Retrieval
- تنفيذ أولي deterministic مشتق من سجل المحاولات، دون Room migration.
- الخطأ due now؛ الصحيح بمساعدة +1 يوم؛ الاسترجاع المستقل يوسع 1/3/7/14/30 يوماً.
- هذه فواصل تجريبية وليست عتبات علمية ثابتة؛ تُعاير بعد بيانات استخدام ومراجعة تربوية.
- لا تتغير سياسة المحاولتين.

### P1-B — معايرة الإتقان
- إبقاء عتبات الإتقان provisional.
- حساب الإتقان على skill-level عبر أنشطة مستقلة وجلسات متعددة.
- عدم اعتبار hints أو تكرار نفس السؤال دليلاً مكافئاً للاسترجاع المستقل.

### P2 — تجربة الطفل وولي الأمر
- إعادة تصميم Phonics، والألعاب، والرسم والتتبع، ودفتر الأخطاء.
- لوحة ولي الأمر تعرض اتجاهات ومهارات وتوصيات قصيرة، لا تصنيفات عقابية أو streak pressure.
- الأنشطة مرتبطة بمهارة ودرس ومصدر؛ لا أسئلة/إجابات تولد وقت التشغيل.

## بوابات الدمج
- لا تعديل على main مباشرة.
- لا نسخ أصول قبل توثيق الترخيص على مستوى الأصل.
- لا تغيير بنك الأسئلة أو بيانات الكتب دون content validation.
- CI وUnit Tests وContent Validation كلها مطلوبة.
- مراجعة PR والتقرير قبل الدمج.
- لا تغييرات في Package ID أو signing أو مفاتيح التوقيع.

## الحالة
- تم إنشاء الفرع المستقل من main.
- أضيفت أول نسخة من SpacedReviewScheduler واختباراته إلى الفرع.
- سجل اعتماد المصادر والخطة موجودان في docs/implementation.
- لم يتم الدمج أو نشر إصدار.


## تحديث التنفيذ المتوازي — 30 نوفمبر 2026

- اكتمل Android CI السابق على commit `159c50a` بنجاح، بما في ذلك JVM وDebug APK وRoom وAndroid emulator tests.
- حُسّن تقرير مطابقة الكتب ليستخدم `docs/data/learning-library.json` مرجعاً canonical: book-level `activityIds` هي الإسناد الصريح، وlesson-level IDs يجب أن تطابقها. الاستدلال من skill-to-lesson أصبح تشخيصاً فقط ولا يُستخدم لتعيين كتاب.
- نتيجة المقارنة الأولية: KG2 لديه 139 نشاطاً في runtime، منها 103 إسناد صريح إلى الكتب، و36 نشاطاً إضافياً/غير مسند. Grade 2 لديه 367 نشاطاً، منها 249 إسناداً صريحاً، و118 نشاطاً إضافياً/غير مسند. كل الـ352 IDs الصريحة موجودة في runtime، ولا توجد تكرارات أو اختلافات بين book-level وlesson-level في بيانات المرجع التي فُحصت.
- أضيف `PhonicsCoverageAnalyzer.kt` واختباراته: فحص segmentation صريح للكلمات مع graphemes التي سبق تدريسها، دون تخمين pronunciation أو إدخال محتوى خارجي.
- أضيف `PORTING_LEDGER.md` لتوثيق المصدر، والميزة، وطبقة AAS2 المستهدفة، وطريقة التكييف، والقيود القانونية.
- هذه التغييرات على الفرع فقط. CI الجديد مطلوب قبل اعتبارها validated؛ PR #16 يبقى Draft ولا merge حتى انتهاء المراجعة.


## تصحيح الحالة والتحقق — 30 نوفمبر 2026

هذا القسم الأحدث supersedes أي وصف سابق متعارض في هذه الخطة:

- PR #16 الحالي مفتوح كـ Draft على الفرع `feat/learning-engine-and-source-adoption`، والرأس الذي جرى التحقق منه هو `a6c5af962771317f271d2824b7a24ec15fafeaac`.
- Android CI run [46442432150](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46442432150) اكتمل بنجاح. جميع خطوات JVM unit tests، وتجميع Debug APK وInstrumentation APK، وRoom schema verification، وAndroid API 35 emulator instrumentation tests كانت `completed/success`.
- Content validation run [46442432444](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46442432444) اكتمل بنجاح، بما في ذلك catalog/media validation، وcatalog-to-pack diagnostic، وbook coverage، وJavaScript syntax، وweb book-to-lesson mapping.
- Vercel status على الرأس الحالي Success، ومعاينة الفرع Ready: https://aas2-web-git-feat-learning-engine-and-source-adoption-mikial.vercel.app
- لا توجد inline review threads أو submitted PR reviews في الفحص الحالي. تعليق PR الوحيد المرئي هو تعليق Vercel bot الخاص بالمعاينة، وليس فشلاً برمجياً.
- وصف PR السابق الذي يقول إن اختبارات المحاكي ما زالت قيد التشغيل أصبح قديماً؛ يجب تحديثه ليعكس نجاح run أعلاه.
- لا تزال اختبارات process-death/force-stop على جهاز فعلي، ومراجعة UX المرئية، واستكمال Phonics Studio والصوت Offline، وتوسعة Parent Dashboard وError Notebook وWord Collector وLearning Coach، ومعايرة فواصل المراجعة تربوياً، بوابات مستقلة لم تُثبت بعد.
- لا يوجد APK Release نهائي ولا دمج إلى main في هذه المرحلة. نجاح Debug APK compilation لا يساوي إصداراً موقعاً ومختبراً للتوزيع.


## تقوية تحقق استعادة الجلسة — 30 نوفمبر 2026

- أثناء مراجعة مسار الاستعادة، ظهر أن السياسة السابقة تتحقق من وجود معرفات الأنشطة وعدم تكرارها وصحة المؤشر، لكنها لا تقارن قائمة الأنشطة المحفوظة بالترتيب canonical للدرس/المجال الحالي.
- عولجت الفجوة بإضافة `expectedActivityIds` إلى `LearningSessionCheckpointPolicy`؛ يجب أن تتطابق قائمة checkpoint وترتيبها تماماً مع القائمة المتوقعة التي يعيد بناءها `LearningExperienceScreen` من حزمة المحتوى.
- أضيف فحص توافق المجال مع الكتاب المحفوظ، حتى لا يستعاد مسار يجمع domain وbook غير متطابقين.
- أضيف اختبار JVM يرفض queue بترتيب مختلف أو عضوية مختلفة، ويقبل المطابقة الدقيقة.
- التغييرات على الفرع فقط، ولا تمس بنك الأسئلة أو Room schema أو سياسة المحاولتين.
- Android CI وContent Validation مطلوبان على أحدث commit بعد هذا الإصلاح قبل تسجيله Verified.


## تحديث بوابات الاختبار بعد اكتمال CI — 1 ديسمبر 2026

- Android CI run [46447642494](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46447642494) اكتمل الآن بنجاح كامل على commit `36b15e6`، بما في ذلك JVM tests وتجميع Debug وInstrumentation APK وفحص Room واختبارات Android API 35 emulator.
- Content Validation run [46447642764](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46447642764) نجح على نفس commit.
- لم يُعثر على أي review threads أو submitted reviews أو تعليقات فشل في PR #16؛ التعليق الوحيد هو Vercel bot ويؤكد نجاح المعاينة. قائمة artifacts في Android CI فارغة لأن هذا workflow مخصص للتحقق ولا ينشر APK.
- أضيف اختبار Android instrumentation `UserPreferencesCheckpointTest` للتحقق من أن checkpoint يبقى قابلاً للقراءة عبر إنشاء instance جديدة من UserPreferences، وأن مفاتيح علي وعبودي مستقلة. الاختبار يكتب بيانات اختبار مؤقتة ويزيلها في finally.
- هذا الاختبار الجديد لم يُتحقق منه بعد؛ ينتظر تشغيل Android CI على commit الذي أضافه.
- لا يزال اختبار process death الحقيقي على جهاز مادي غير قابل للإثبات من CI emulator وحده، ويظل بوابة قبول يدوية قبل اعتماد الإصدار.
- PR #16 يبقى Draft وغير مدمج حتى نجاح CI الجديد ومراجعة السلوك وتجربة الجهاز الفعلي. لا يُنشر APK Release من فرع التغيير.


## تحقق نهائي لاختبار DataStore الجديد — 1 ديسمبر 2026

- اكتمل Android CI run [46526682064](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46526682064) بنجاح على commit `c7d0d71`، وشمل JVM unit tests، وتجميع Debug وInstrumentation APK، وSHA-256، وفحص Room schema، واختبارات Android API 35 emulator. جميع الخطوات كانت completed/success، بما فيها `UserPreferencesCheckpointTest`.
- الاختبار يثبت أن checkpoint يُقرأ بعد إنشاء instance جديدة من `UserPreferences`، وأن checkpoint الخاص بعلي لا يظهر لعبودي.
- Content Validation run [46526703601](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46526703601) نجح على head التوثيقي الحالي `253a7b0`.
- Android CI run [46526703841](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46526703841) أُلغي بسبب تداخل concurrency؛ لا يمثل فشل كود، لأن Android CI run 46526682064 اكتمل بنجاح على كود الاختبار نفسه. لم تتغير ملفات Android بعد ذلك، وكانت الإضافة اللاحقة توثيقية فقط.
- PR #16 ما زال Draft وغير مدمج. لا توجد review threads أو submitted reviews؛ تعليق PR الوحيد Vercel bot ويؤكد Ready للمعاينة.
- اختبار force-stop/process-death على هاتف فعلي ومراجعة UX المرئية لا يمكن إثباتهما من GitHub Actions. كما أن Phonics Studio/audio Offline وتوسعة Parent Dashboard وError Notebook وWord Collector وLearning Coach ما زالت أعمالاً غير منفذة بالكامل، وليست بوابات مكتملة.
- لا يوجد APK Release جديد من هذا الفرع؛ Android CI الحالي للتحقق ولا ينشر APK artifacts. لا يجوز اعتبار Debug APK إصدار توزيع.


## تدقيق حالة الوحدات والوسائط — 1 ديسمبر 2026

- اختبار Android CI الجديد على commit `c7d0d71`، بما فيه `UserPreferencesCheckpointTest`، اجتاز جميع خطوات JVM وAndroid API 35 emulator في run [46526682064](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46526682064).
- Content Validation على commit التوثيق `c8c32bb` نجح في run [46527750515](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46527750515). Android CI على `c8c32bb` في run [46527750585](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46527750585) اجتاز JVM tests وDebug/Instrumentation compilation وRoom schema وSHA-256؛ اختبار emulator كان قيد التنفيذ عند تسجيل هذه الملاحظة.
- **Parent Dashboard منفذ جزئياً بالفعل** في `ParentDashboardScreen.kt`: ملخص المحاولات والدقة، الأنشطة والدروس التي بدأها الطفل، review queue، وتقدم المهارات/مستوى الإتقان. المطلوب تحسين UX والتفاصيل، لا إنشاء الشاشة من الصفر.
- **Offline audio للأنشطة الإنجليزية منفذ ومربوط**: `OfflineAudioController.kt` + `ActivityRenderer.kt`. يوجد 2,976 ملف OGG (47,339,154 bytes)، وتغطي manifest جميع 496 نشاطاً إنجليزياً بمراجع prompt و3 options وcorrect/incorrect feedback؛ كل المراجع موجودة ومطابقة. Content Validation يفحص الملفات والأحجام وSHA-256 والنصوص والسرعة 0.70. توجد 4 أنشطة عربية في KG2 و6 في Grade 2 بلا audio، وهي خارج English activity flow.
- **Phonics Studio كشاشة/وحدة مستقلة غير منفذة**؛ `GraphemeCoverageAnalyzer` أداة تحقق بيانات وليست تجربة Phonics.
- **Error Notebook وWord Collector وLearning Coach** لا توجد لها شاشات مستقلة حالياً؛ تبقى ميزات مفتوحة. الألعاب Sound Safari/Word Builder/Number Trail تحتاج كذلك بناءً منفصلاً.
- اختبار force-stop/process-death على هاتف فعلي والمراجعة البصرية لا يمكن إغلاقهما من CI emulator وحده.


## إغلاق مسارات الميزات البرمجية — 1 ديسمبر 2026

- **Learning Coach:** واجهة التوصية الموجودة في الصفحة الرئيسية أصبحت تستخدم محرك LearningCoachRecommendationEngine؛ ترتيبها: أخطاء متكررة مرتين → مراجعة مستحقة → مهارة غير مجربة → أقل مهارة غير متقنة. المنطق deterministic ومفصول لكل learner.
- **Learning Studio:** أضيفت شاشة مستقلة مرتبطة بالصفحة الرئيسية. تضم Phonics Studio وWord Collector وثلاثة أنماط ألعاب.
- **Phonics Studio:** تعرض الأنشطة الإنجليزية ذات المهارات/النواتج الموسومة صراحةً بالصوتيات أو الأصوات أو القوافي أو blends أو vowels أو graphemes أو letters. لا تُخترع IPA أو phoneme mappings؛ وتستخدم ActivitySession وسياسة المحاولتين وسجل Room.
- **Word Collector:** يستخرج الإجابات الصحيحة المكونة من كلمة إنجليزية واحدة من أنشطة English/Literacy المعتمدة. يحفظها DataStore محلياً بمفتاح منفصل لكل learner، مع إضافة/إزالة الكلمة.
- **Sound Safari / Word Builder / Number Trail:** أوضاع لعب متسلسلة تستخدم أنشطة pack المعتمدة للصوتيات واللغة والرياضيات على التوالي؛ تسجل المحاولات في Room عبر ActivitySession ولا تولّد أسئلة أو distractors وقت التشغيل.
- **Error Notebook:** لوحة ولي الأمر تعرض الأنشطة التي دخلت قائمة المراجعة بعد خطأين متتاليين، وآخر إجابة خاطئة وعدد الأخطاء والإجابة الصحيحة. القائمة unresolved فقط؛ تختفي عند إجابة صحيحة لاحقة وفق سياسة المراجعة.
- **Parent Dashboard:** الشاشة الأصلية قائمة؛ أضيفت تفاصيل Error Notebook ولم يتم استبدال بنية التقدم الحالية.
- **Offline audio:** 2,976 OGG، 47,339,154 bytes، تغطي 496 نشاطاً إنجليزياً prompt/options/correct/incorrect. لا يُضاف صوت خارجي أو خدمة شبكة.

### التحقق بعد إضافة Learning Studio

- Android CI run [46532882233](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46532882233): JVM tests وتجميع Debug/AndroidTest وفحوص SHA-256 وRoom schema نجحت؛ اختبار واجهة PersonalBookShelfFlowTest أخفق بمهلة Compose عند ظهور مجالات التعلم. التحقيق أظهر أن زر Learning Studio أُدرج فوق قائمة المجالات، ما دفعها لأسفل؛ نُقل الزر بعد زر تبديل المتعلم في أسفل الصفحة حتى لا يزاحم أي عنصر من تدفق التنقل الأصلي وجرى تحسين وصف فشل الاختبار وزمن الانتظار. أُعيد تشغيل job للتحقق من الإصلاح.
- أضيف اختبار Android instrumentation لتخزين كلمات Word Collector واستمرارها عبر instance جديدة وعزلها بين المتعلمين.
- لا تُسجل هذه التغييرات Verified نهائياً حتى نجاح Android CI rerun على آخر commit.

### حدود التغطية التي لا ينبغي إخفاؤها

- Phonics Studio الحالية واجهة تدريب لأنشطة الصوتيات الموجودة، وليست بعد sound chart شاملًا يحوي IPA لكل grapheme. لا يوجد مصدر موثوق كامل للـ IPA/phoneme inventory داخل packs الحالية، لذلك لا نختلقه.
- ألعاب AAS2 الثلاثة أوضاع quiz قصيرة على الأنشطة المعتمدة؛ لا تنقل رسومات أو بيانات ألعاب التطبيق السابق ولا تولّد ألغازاً جديدة.
- لا يمكن إثبات Force Stop/process-death أو مظهر التطبيق على الهاتف الأسري من GitHub emulator وحده.


## إغلاق التنفيذ والدمج والإصدار — 1 ديسمبر 2026

- PR #16 دُمج إلى main بعد نجاح Android CI run 46535280450 (7/7 API 35 emulator tests) وContent Validation run 46535280308.
- PR #17 لإدارة التقييمات الأبوية دُمج إلى main بعد نجاح Content Validation run 46536168053؛ وأُغلق Issue #14.
- أُغلقت PRs التاريخية #1 و#7 و#8 و#15 بعد حفظ الفروع؛ #15 استُبدل بالنسخة المعاد تأسيسها في PR #17. لا توجد PRs أو Issues مفتوحة.
- Android CI على main commit dafa2ea نجح في run 46535970165؛ Content Validation على main commit c3e8674 نجح في run 46536423969.
- Build and deliver APK run 46535970163 نجح وأنشأ APK version 0.3.0 / versionCode 4.
- Debug Preview release run 46536727942 نجح ونشر tag v0.3.0-preview.1 مع APK وSHA-256.
- README العربي والإنجليزي حُدثا بروابط الإصدار والـ checksum.
- آخر commit للـ README على main: c00a838e7c02842afecc6565a5e3f0e74359457b.
- لا يزال اختبار Force Stop/process-death والسماع/المظهر على هاتف Android فعلي خارج قدرة GitHub emulator. لا توجد production signing credentials، لذلك الإصدار المنشور Debug Preview وليس Production-signed.
