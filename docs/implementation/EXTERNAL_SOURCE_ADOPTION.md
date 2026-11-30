# سجل اعتماد المصادر الخارجية — AAS2

تاريخ المراجعة: 2026-11-30

## سياسة النسخ

لا يعني وصف المشروع بأنه Open Source أن جميع مكوناته قابلة للنسخ. يجب فحص كود المصدر والبيانات والدروس والصور والصوت والخطوط كلٌ على حدة. لا تُدمج ملفات خارجية قبل حفظ نسخة الترخيص والإسناد وملف NOTICE المناسب. المصادر التي لا تسمح بوضوح بإعادة الاستخدام التجاري أو التعديل لا تُنسخ إلى التطبيق.

## نتائج التدقيق

| المصدر | ترخيص/شرط تم التحقق منه | ما يمكن الاستفادة منه | القرار |
|---|---|---|---|
| [Open Phonics — jonajinga/open-phonics](https://github.com/jonajinga/open-phonics) | README يعلن MIT للكود؛ يلزم تثبيت نسخة LICENSE الفعلية ومراجعة بيانات الدروس/القصص منفصلة قبل النسخ | بنية الدرس، teacher script/child view، تتبع المؤشر، ملفات تقدم محلية، PWA/offline | مرجع أولي. لا نسخ نصوص الدروس/القصص أو ملفات البيانات حتى تدقيق الحقوق على مستوى الملف |
| [GCompris](https://github.com/KDE/gcompris) | AGPL-3.0؛ المشروع يعلن عدم قبول مساهمات كود مولدة بالذكاء الاصطناعي | أفكار تنوع الأنشطة والتدرج والتفاعل فقط | لا نسخ للكود/الأصول إلى AAS2؛ استلهام تصميمي عام فقط |
| [Open Source Phonics](https://www.opensourcephonics.org/terms-of-use/) | CC BY-NC-SA 4.0 | مبادئ التسلسل الصوتي والأنشطة مع الاستخدام غير التجاري وبمراعاة ShareAlike | غير مناسب لدمج المحتوى في تطبيق قد يُوزع تجارياً؛ لا نسخ |
| [Phonicademy Audio](https://phonicademy.com/audio-license) | Audio License v2.1، 2026-11-05؛ يسمح بتضمين الأصول داخل التطبيقات التجارية وتوزيع التطبيق عالمياً؛ الترخيص شخصي وغير قابل للتحويل؛ يمنع توفير الملفات منفصلة أو استخراجها أو استخدامها لتدريب/اختبار AI أو استنساخ الصوت | التسجيلات التي يثبت أنها من الحزمة المرخصة فقط | 49 تسجيل MP3 موجودة في التطبيق السابق؛ لم تُنسخ إلى المستودع العام. يمكن تضمينها في التطبيق النهائي فقط إذا كان نفس المرخّص له، مع الإسناد Phonics sounds: Phonicademy (phonicademy.com) في About/Credits/Settings، ودون توفيرها كملفات منفصلة |
| [Open International Phonics Library](https://openphonics.org/en/terms/api-terms) | API قيد التطوير؛ الاستخدام التجاري غير مسموح افتراضياً؛ الصوت CC BY-NC 4.0 | بحث/تعلم غير تجاري فقط وفق شروط API | لا تعتمد في نسخة AAS2 التجارية أو الموزعة حتى إذن مكتوب |
| [Smithsonian Open Access](https://www.si.edu/openaccess/faq) | CC0 للعناصر المحددة بعلامة CC0؛ قد توجد حقوق أطراف ثالثة | صور علمية محددة بعد التحقق من كل عنصر | مسموح عنصر بعنصر مع تسجيل بيانات المصدر |
| [NASA Media](https://www.nasa.gov/nasa-brand-center/images-and-media/) | كثير من المواد ليست محمية بحقوق نشر أمريكية؛ استثناءات للأطراف الثالثة والشعارات والتأييد | صور علمية محددة مع التحقق من صفحة الأصل | فحص عنصر بعنصر؛ لا شعارات أو إيحاء بالتأييد |
| [Illustrative Mathematics](https://illustrativemathematics.org/terms-of-use/) | طبعة IM K–12 الأولى 2019–2021: CC BY 4.0؛ IM v.360 K–5: CC BY-NC 4.0 | الطبعة الأولى فقط وفق attribution/indication of changes | لا تخلط الطبعات؛ لا تستخدم NC في منتج تجاري |


| [Phonix — ajanec01/phonix](https://github.com/ajanec01/phonix) | MIT, copyright Aron Janecki 2025؛ Flutter/Material 3. ملف LICENSE مستقل تم فحصه. | تقسيم curriculum / repository / service / progress، مراحل phonics، blending/segmenting، practice، audio service، واختبارات طبقات البيانات. | أفضل مرجع بنيوي لـ Phonics على Android؛ لا ننسخ Dart مباشرة إلى Kotlin. يمكن port لمكوّنات صغيرة مع حفظ MIT notice. ملف Letters and Sounds PDF منفصل ولا يُنسخ دون فحص حقوقه. |
| [Read Steps](https://github.com/Squidly1408/read-steps) | MIT، copyright Lucas Newman 2026؛ LICENSE مستقل. | adaptive placement test، learner path، read-along، progress محلي، جلسات قصيرة. | يمكن إعادة استخدام خوارزميات عامة بعد مراجعة الكود وإضافة MIT notice؛ لا نستورد القصص أو المحتوى دون تدقيق مستقل. Web Speech API/Browser storage غير مناسبتين كحل Android Offline-first. |
| [Yara Reads](https://github.com/finereli/yarareads) | كود MIT، copyright Eli Finer 2026؛ القصص والصور CC BY 4.0 منفصلة؛ CMU dictionary BSD؛ خطوط Andika/Fredoka OFL 1.1؛ الصوت المسجل بصوت المؤلف ليس متاحاً تلقائياً لإعادة الاستخدام. | word-level phoneme segmentation، sound-to-word highlighting، story decodability checker الذي يرفض الكلمات خارج مجموعة الأصوات التي تعلمها الطفل. | مرجع قوي لمحرك Phonics/decodability. لا تُنسخ التسجيلات الصوتية. القصص/الصور لا تُستخدم إلا بإسناد CC BY لكل مؤلف وتوضيح التعديل؛ الأفضل إنشاء محتوى AAS2 أصلي. |
| [Buzzphonics](https://github.com/hellodeborahuk/buzzphonics) | MIT، copyright Debbie Dann 2022؛ LICENSE مستقل. README ينسب الأيقونات إلى Freepik؛ ملفات الصوت موجودة لكن لم يظهر ترخيص منفصل لكل تسجيل. | sound chart، عرض حرف/صورة، Phase 2–5، mini matching game. | يمكن فحص/port منطق الواجهة مع MIT notice؛ لا نسخ أيقونات Freepik أو تسجيلات الصوت قبل فحص حقوق كل أصل. |
| [Phonicorn](https://github.com/onatm/phonicorn) | MIT، copyright Onat Yiğit Mercan 2026؛ LICENSE مستقل. بيانات الكلمات والصوت تحتاج تدقيق منفصل. | بطاقة phonics تعرض word/IPA/sound segmentation/example؛ بناء قاموس قابل للبحث. | مرجع لهيكلة بطاقات الكلمات وIPA فقط. لا ننسخ قائمة الكلمات/التسجيلات قبل تدقيق المصدر؛ توليد الصوت يعتمد Google Cloud TTS، وليس Offline-first. |
| [Brightleap](https://github.com/brightleap-app/brightleap) | MIT، copyright Brightleap 2026؛ LICENSE مستقل. | SRS engine يرتب due أولاً ثم unseen ثم mastered، ويخلط داخل كل فئة؛ audio-first، جلسات قصيرة، وصولية، بلا leaderboards أو dark patterns. | مرجع ممتاز لتصميم session queue ومبادئ UX. المحتوى موجّه إلى UK Year 6، فلا يُنقل محتواه إلى KG2/Grade 2. خوارزمية SRS الحالية في AAS2 مكتوبة من جديد ومختبرة، وليست نسخاً من هذا الكود. |
| [Phonics Pronunciation Coach — alfredang/phonicsapp_android](https://github.com/alfredang/phonicsapp_android) | لم يُعثر على LICENSE مستقل في المستودع وقت الفحص؛ التسجيلات المذكورة في README من Wiktionary/Wikimedia Commons CC BY-SA، ولكل ملف attribution. | Android Compose، offline word recordings، accent selection، minimal pairs، articulation cues، وTTS pseudo-word cue لعرض phoneme. | مرجع تقني فقط؛ لا نسخ للكود قبل إثبات ترخيصه. لا نسخ لتسجيلات CC BY-SA دون حفظ attribution/ShareAlike والتأكد من كل ملف. التطبيق موجه للبالغين وليس للأطفال. |


## متطلبات قبل استيراد أي أصل

1. حفظ ملف الترخيص/شروط الاستخدام بتاريخ الاسترجاع.
2. تحديد commit أو release أو URL الأصلي واسم المؤلف.
3. تحديد ما إذا كان الترخيص يغطي الكود أم البيانات أم الصوت/الصورة.
4. حفظ LICENSE/NOTICE والإسناد في المشروع.
5. فحص العلامات التجارية وحقوق الخصوصية وحقوق الأطراف الثالثة.
6. فحص أمان الاعتماديات والتوافق مع Android/Kotlin وOffline-first.
7. عدم إدخال أي أصل في APK قبل اجتياز فحص الترخيص وContent QA.

## قرار النسخ البرمجي

سيُفضّل port للمكوّنات المناسبة إلى Kotlin/Compose بدلاً من نسخ تطبيق ويب/Flutter كامل. كود MIT ذو ملف LICENSE واضح يمكن نسخه أو تعديله عند وجود حاجة تقنية حقيقية، مع حفظ إشعار حقوق النشر والترخيص وفحص التبعيات. لا يُنسخ كود من مشروع لم يُعثر له على LICENSE. لا تُنسخ تراخيص AGPL أو NC إلى التطبيق دون قرار قانوني منفصل. حتى الآن لم يُنسخ أي كود طرف ثالث إلى AAS2؛ محرك المراجعة واستعادة الجلسة كُتبا خصيصاً للمشروع.


## سجل التكييف البرمجي الفعلي

التفاصيل التنفيذية ومطابقة كل مصدر بالملف المقابل والاختبارات موجودة في [PORTING_LEDGER.md](./PORTING_LEDGER.md). أضيف في PR #16 فحص تغطية grapheme للكلمات في Kotlin، مع اختبار التقسيم الصريح ومقاطع لم تُدرّس بعد. هذا يكيّف مفهوم decodability في Yara Reads دون نقل قصصه أو تسجيلاته أو بياناته. كما أضيف ترتيب مراجعات Due/Unseen/Future المستوحى من نمط Brightleap بإعادة تنفيذ مستقلة. لا توجد ملفات كود أو أصول خارجية منسوخة حرفياً في التغييرات الحالية.
