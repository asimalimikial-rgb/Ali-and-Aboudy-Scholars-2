# مصفوفة إغلاق الميزات — Ali & Aboudy Scholars 2

تاريخ التدقيق: 1 ديسمبر 2026  
المستودع: asimalimikial-rgb/Ali-and-Aboudy-Scholars-2  
الفرع: feat/learning-engine-and-source-adoption

| الميزة | ما هو موجود الآن | التحقق / الحد |
|---|---|---|
| ملفا Ali KG2 وAboudy Grade 2 | ملفان مستقلان ومحرك مشترك | learner-scoped Room/DataStore |
| المحاولتان لكل سؤال | مطبقة عبر ActivitySession | لا تغيير |
| استعادة حالة السؤال | Room + DataStore checkpoint | JVM وAndroid instrumentation؛ لا يساوي اختبار force-stop على هاتف |
| مراجعة متباعدة | Due → Unseen → Future | intervals 1/3/7/14/30 تجريبية وتحتاج معايرة تربوية |
| Learning Coach | أخطاء مرتين → مراجعة مستحقة → جديد → الأقل إتقاناً | محرك deterministic واختبارات JVM |
| Parent Dashboard | محاولات ودقة وأنشطة ودروس ومهارات ومراجعات | Error Notebook أضيفت |
| Error Notebook | قائمة الأخطاء unresolved، آخر خطأ، عدد المحاولات، الإجابة الصحيحة | مبنية على Room ReviewQueue |
| Phonics Studio | اختيار أنشطة الصوتيات ذات الوسوم الصريحة | لا IPA chart شامل ولا تخمين للنطق |
| Word Collector | جمع الإجابات الصحيحة من كلمة واحدة وتخزينها محلياً | DataStore لكل متعلم؛ Android instrumentation persistence/isolation test passed في run 46535280450 |
| Sound Safari | وضع لعب على أنشطة الصوتيات المعتمدة | يستخدم ActivitySession |
| Word Builder | وضع لعب على أنشطة English/Literacy | يستخدم ActivitySession |
| Number Trail | وضع لعب على أنشطة Mathematics/Numeracy | يستخدم ActivitySession |
| Offline audio | 2,976 OGG / 496 نشاطاً إنجليزياً / 70% | Content Validation؛ اختبار سماع فعلي ما زال للهاتف |
| محتوى الكتب | 7 كتب + My World Discovery companion path | لا نسخ لنصوص الكتب |
| وسائط الصور | رسوم AAS2 أصلية + manifests/checksums | فحص العرض الفعلي/الوصولية على الهاتف |
| الخصوصية | لا INTERNET permission؛ allowBackup=false؛ Room/DataStore محليان | لا مزامنة سحابية ولا analytics مضافة في manifest/dependencies الحالية |
| حقوق المحتوى | لا أصول كتابية أو صوتية منقولة حرفياً | المستودع لا يحتوي ملف LICENSE عام؛ لا تُضف ترخيصاً دون قرار مالك المشروع |

## ضوابط قبول الإصدار

- Android CI: passed في run 46535280450 على commit 6009467، وrun 46535970165 على main commit dafa2ea.
- Content Validation: passed في run 46535280308 و46536423969؛ validator الخاص بإدارة التقييمات passed في run 46536168053.
- Vercel: Ready للـ main commit c3e8674؛ توثيق README-only commit c00a838 بانتظار نشر Vercel.
- PR #16 و#17 مدمجان بعد مراجعة diff والتعليقات؛ لا توجد PRs أو Issues مفتوحة.
- Debug Preview ليس production-signed.
- لا يُدعى اختبار الهاتف الفعلي أو جودة السماع/الصور أو Force Stop ما لم يُجرَ على الهاتف المستهدف.

## نتيجة تدقيق الحقوق والخصوصية

- لا يوجد ملف LICENSE في جذر المستودع؛ هذا يعني عدم منح ترخيص عام صريح للكود، ولا ينبغي افتراض MIT تلقائياً.
- سجل الوسائط يحدد أن الصور المضافة أصلية للمشروع. الصوت المولد محلياً عبر Supertonic موثق في workflow/manifest؛ لا تُنقل ملفات Phonicademy أو أصول التطبيق القديم.
- لا يوجد تصريح INTERNET في AndroidManifest الحالي، وallowBackup=false. البيانات التعليمية تحفظ محلياً في Room/DataStore.
- لا توجد بيانات شخصية حقيقية للأطفال في سجلات التطبيق؛ معرفات Ali/Aboudy ومساراتهما التعليمية فقط.
- لم تُضف SDKs للتحليلات أو الإعلانات أو مزامنة خارجية في هذا التغيير.

## الموانع التي لا يمكن إغلاقها من بيئة GitHub

1. اختبار تثبيت وتشغيل الصوت والصور وForce Stop/process-death على هاتف Android فعلي يتطلب الجهاز المستهدف بيد المستخدم.
2. Production-signed APK يتطلب قراراً ومواد توقيع إنتاجية معتمدة؛ لم أغير أو أطلب أو أستخرج مفاتيح التوقيع. يمكن نشر Debug Preview بعد CI، ولا يجوز وصفه بأنه production release.


## حالة الإصدار المنشور

- PR #16 و#17 مدمجان إلى main.
- آخر README commit: c00a838e7c02842afecc6565a5e3f0e74359457b.
- Android CI run 46535970165 وContent Validation run 46536423969 ناجحان.
- GitHub pre-release v0.3.0-preview.1 منشور عبر workflow run 46536727942، ويحتوي APK وSHA-256.
- لا توجد Pull Requests أو Issues مفتوحة.
- لا يزال اختبار الهاتف الفعلي ومتطلبات production signing خارج نطاق CI السحابي.
