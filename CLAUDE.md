# פרויקט תשחץ AI — אנדרואיד (Java), פרויקט גמר 5 יח"ל

## Next Steps
**בפעם הבאה — קודם כול: ללמוד עם המשתמש את קוד ההתחברות וההרשמה (בקשת המשתמש, 2026-12-14).** לעבור יחד, לפי שיעור 05 (`docs/learning/05-firebase-auth.md`), על כל השכבות לפי הסדר: `LoginActivity`/`RegisterActivity` → `LoginViewModel`/`RegisterViewModel` → `AuthRepository` → `AuthDataSource` → Firebase, וגם `RepositoryCallback`, `ViewModelFactory`, `SplashViewModel`, ניווט עם `CLEAR_TASK`. להסביר ולשאול את המשתמש שאלות בחינה מהשיעור, ולוודא שהוא מבין לפני שממשיכים לקוד חדש. להציע לפתור את התרגיל ("שכחתי סיסמה") בעצמו.

**התחברות והרשמה עם Firebase Auth (2026-12-14, לבקשת המורה):** הקוד נכתב, **אבל עדיין לא נבנה בהצלחה**: בענן אין גישה ל-Android SDK ול-Google Maven. נשאר למשתמש, במחשב שלו: ליצור פרויקט ב-Firebase console, להוסיף אפליקציית Android ‏`com.yuval.tashchetz`, לשים את `google-services.json` ב-`app/`, להפעיל Email/Password ב-Authentication, ואז Sync, Build ו-Run. ההוראות בשיעור 05. אם `firebaseBom = "34.0.0"` או `googleServices = "4.4.2"` נכשלים — לעדכן לגרסה שמציע Android Studio.

0. **סקיצת מסכים להצגה למורה (2026-11-04)** — נבנתה. כל המסכים ניתנים לניווט, עם נתוני placeholder. חובות שנשארו מהסקיצה, לטפל בהם כשכל מסך נבנה באמת:
   - טקסטים כתובים ישירות ב-layouts — להעביר ל-`strings.xml`. (Login, Register, כפתור ההתנתקות והברכה בבית כבר הועברו.)
   - רשימות ממולאות ב-`LinearLayout` ממערכי placeholder ב-Fragments — להחליף ב-RecyclerView + Adapters.
   - אין ViewModels במסכים — להוסיף לפי MVVM. (יש כבר ל-Splash, ל-Login, ל-Register, לבית ולהגדרות.)
   - `GameActivity`: הגריד הוא מלבן placeholder, המקלדת לא מקלידה. לחיצה על פס ההגדרה פותחת את דיאלוג הסיום (רק להדגמה).
   - אין שיעור על Activities/Fragments/ניווט — לכתוב כשהמסכים נבנים באמת.
1. מחלקות ה-model, לפי תוכנית מאושרת ב-4 שלבים, כל שלב עם בדיקות וחלק בשיעור `docs/learning/04-model.md`:
   - ~~שלב 1: enums~~ — הושלם.
   - **שלב 2 (הבא):** `Cell` (מופשטת), `LetterCell` (`solution`, `userLetter`, `isFilled`, `isCorrect`; `setUserLetter` עובר דרך `HebrewNormalizer.toRegular`), `ClueCell` (עד 2 `Clue`, `addClue` זורקת חריגה כשמלאה), `BlockedCell`. בדיקות ל-`LetterCell` ול-`ClueCell`.
   - שלב 3: `Word` (`answer` מנורמל, משבצת התחלה, `Direction`, `length()`, `getRowAt(i)`/`getColAt(i)`), `Clue` (`text`, `hint`, `Arrow`, הפניה ל-`Word`).
   - שלב 4: `Grid` (`Cell[][]`, `getCell`/`setCell`, `isInside`, `getSize`), `Puzzle` (`isSolved`, `findWordAt(row, col, direction)`).
   לפני כל שלב — לחכות לאישור המשתמש.
   אחר כך: `ArrowGridGenerator` עם שיעור משלו.
2. כשמוסיפים ל-Manifest רכיב (Activity, Receiver, הרשאה) או ספרייה ל-Gradle — לעשות זאת רק ביחד עם הקובץ שצריך אותם, ולהסביר.
3. ליישב אי-התאמות קטנות במסמכים:
   - `RoomSyncListener` מופיע ב-`architecture.md` תחת `data/remote`, אבל לא ב-`project-structure.md`.
   - בשיעור 04, בתרשים הקואורדינטות, "שלום" מופיע עם ם סופית — בגריד אין סופיות.
4. פתוח: ספק ה-AI וכמות היצירה מראש — מחכים לתקציב.

## מסמכי ייחוס
- מכוון הדרישות של משרד החינוך: `docs/smartphonesProject-5.pdf` — לקרוא לפני כל החלטת תכנון.
- סיכום טקסטואלי שלו: `docs/requirements-summary.md`.
- ארכיטקטורה (טיוטה): `docs/architecture.md`.
- מבנה קבצים (סקיצה): `docs/project-structure.md`.
- חומרי לימוד למשתמש: `docs/learning/` (קובץ ממוספר לכל נושא).

## Key Decisions — החלטות שהתקבלו
החלטה חדשה נרשמת כאן מיד כשהיא מתקבלת, עם הסיבה שלה בקצרה.
- **המשחק הוא תשחץ (תשבץ חץ), לא תשבץ.** ההגדרות כתובות בתוך משבצות בגריד, עם חץ שמצביע על כיוון התשובה (שמאלה או למטה). יש גם חיצים שבורים (ההגדרה מעל והתשובה שמאלה, או ההגדרה מימין והתשובה למטה), והם נכללים כבר בגרסה הראשונה. אין רשימת הגדרות נפרדת ואין משבצות שחורות רגילות. בקוד ובמסמכים משתמשים במונח "תשחץ" בלבד.
- שנת הגשה: תשפ"ז — חלים כללי תשפ"ז מהמכוון (AI חובה, 2 נושאים מסעיף 6, סעיף 8 המחמיר).
- שפה: Java.
- AI מייצר כל תשחץ חדש (דרישה). מבנה: ה-AI מחזיר מילים והגדרות, אלגוריתם בקוד משבץ בגריד ומאמת.
- תשחצים נשמרים במאגר גלובלי ב-Firebase; AI מייצר חדש רק כשהמשתמש סיים את כל השמורים.
- SQLite/Room מקומי: מטמון אופליין, שמירת התקדמות, תור סנכרון, סטטיסטיקות והישגים.
- רק אותיות רגילות בגריד, בלי סופיות.
- שני גדלי גריד קבועים לבחירה: 15×15 ו-10×10.
- הוצאו מהתכנון: "המחברת שלי", עוזר תבניות.
- תשחץ לפי בקשה יוצג כפיצ'ר לימודי.
- תקציב/כמות יצירה מראש — נדחה. ספק ה-AI ייבחר כשהתקציב יהיה ידוע.
- אלגוריתם השיבוץ רץ באפליקציה, ב-Java. השרת (Cloud Functions) רק מתווך מול ה-AI ומאמת לפני שמירה.
- התחברות: Firebase Auth עם אימייל וסיסמה.
- שם החבילה: `com.yuval.tashchetz`.
- MVVM מלא בכל המסכים: ViewModel לכל מסך, LiveData, Repository כנקודת גישה יחידה לנתונים.
- כל קוד שנוצר בעזרת AI חייב להיות מסומן בתיעוד (דרישת המכוון). הסימון נעשה ב-`docs/ai-usage.md` בלבד (טבלה: תאריך, קובץ, מה נעשה, שיעור), **לא בהערות בקוד**. הסיבה: בקשת המשתמש, כדי שהקוד יהיה נקי והתיעוד ירוכז במקום אחד.
- **הערות בקוד נכתבות באנגלית.** מסמכים ושיעורים ב-`docs/` נשארים בעברית. מותר להשתמש בדוגמאות בעברית בתוך הערה באנגלית (למשל "ם" → "מ").
- `HebrewNormalizer`: הבדיקה (`isValidAnswer`) נפרדת מההמרה (`normalize`). הסיבה: `normalize` מוחקת בשקט כל תו לא מוכר, ובלי בדיקה נפרדת תשובה פגומה מה-AI ("שלום1") הייתה נכנסת לגריד. גרש, מקף ורווח מותרים ונמחקים; ספרות ואותיות לועזיות פוסלות. אורך מינימלי לתשובה: 2.
- Gradle: ‏Kotlin DSL וקטלוג גרסאות (`libs.versions.toml`), Gradle 9.3.1 ו-AGP 8.13.0. הסיבה: זו התבנית הנוכחית של Android Studio, ואותן גרסאות כבר עובדות במחשב של המשתמש (SchoolQuest, UpDown).
- `minSdk` 28 (Android 9), `compileSdk`/`targetSdk` 36, Java 11. הסיבה: כמו בפרויקטים הקודמים, ומכסה כמעט כל טלפון בבחינה.
- כרגע רק ספריות בסיס (AppCompat, Material, Lifecycle, JUnit). Room, WorkManager ו-Firebase ייכנסו כל אחת עם השיעור שלה. הסיבה: שהמשתמש יכיר כל שורה בקובץ, וגם כי Firebase צריך `google-services.json`.
- Manifest מינימלי (רק `<application>` עם `supportsRtl`). כל רכיב והרשאה ייכנסו יחד עם הקובץ שלהם.
- קבצי ה-XML שהיו ריקים ב-`res/` קיבלו מעטפת תקינה מינימלית (`<resources />`, `<menu />`, `FrameLayout` ריק). הסיבה: קובץ XML ריק שובר את הבנייה.
- **קואורדינטות בגריד: שורה 0 למעלה, עמודה 0 היא הימנית ביותר.** "שמאלה" = `col + 1`. הסיבה: האלגוריתם צועד בכיוון הקריאה בעברית בלי מינוסים, וקל להסביר בבחינה. רק `ArrowGridView` הופך בציור: `x = (size - 1 - col) * cellSize`.
- `ArrowGridGenerator` עובד על `char[][]` משלו בזמן ה-backtracking, ובונה `Grid` עם עצמי `Cell` רק בסוף. הסיבה: קל ומהיר לשים ולבטל אות במערך, ומחלקות ה-model נשארות פשוטות ומתארות תשחץ גמור.
- `Difficulty` הוא enum (`EASY`, `MEDIUM`, `HARD`) ולא `int`. הסיבה: אי אפשר להעביר ערך לא חוקי.
- `GameRoom`, `UserProfile`, `ScoreEntry`, `Achievement` נדחו עד Firestore והמסכים שלהן — לא לכתוב קוד שאין לו עדיין שימוש.
- `Arrow` שומר היסט של משבצת ההתחלה ו-`Direction`; `isBent()` מחושב (היסט ≠ צעד הכיוון) ולא נשמר כשדה.
- **שפה עיצובית (סקיצה):** Material 3, רקע "נייר" חם (`#F7F4EE`), כחול דיו (`#2B3A67`) כצבע ראשי, ענבר (`#F2A541`) להדגשות, כרטיסים לבנים מעוגלים (20dp) עם קו דק. במסך המשחק: פס הגדרה גדול מעל הגריד, ומקלדת עברית מותאמת בלי סופיות (הגריד בלי סופיות). הסיבה: מראה של תשחץ על נייר, ניגודיות גבוהה וקריאות; ההגדרה בגדול פותרת את בעיית הטקסט הקטן במשבצות.
- **Firebase:** גרסאות דרך Firebase BoM (‏`platform(libs.firebase.bom)`), כך שלספריות Firebase אין גרסה משלהן. הסיבה: גרסאות מתואמות כשיתווסף Firestore. `google-services.json` לא נכנס ל-git.
- **שכבת ההתחברות:** `AuthDataSource` הוא המחלקה היחידה שמכירה את `FirebaseAuth` ומתרגם חריגות להודעות; `AuthRepository` רק מעביר הלאה כרגע, ובהמשך גם ייצור את מסמך המשתמש ב-Firestore בהרשמה. שם התצוגה נשמר בפרופיל של Firebase Auth (‏`UserProfileChangeRequest`), עדיין בלי Firestore.
- **הודעות שגיאה עוברות כ-`@StringRes int`** (ב-`RepositoryCallback.onFailure` וב-LiveData של ה-ViewModels), לא כ-`String`. הסיבה: ל-ViewModel אסור להחזיק `Context`, ובלעדיו אי אפשר לקרוא את `strings.xml`.
- `RepositoryCallback<T>` גנרי; `Void` כשאין תוצאה.
- `ViewModelFactory` אחד לכל האפליקציה (לא Factory לכל ViewModel). גם ל-Splash יש ViewModel (`SplashViewModel`, נוסף למבנה), כדי שה-View לא תיגש לנתונים ישירות.
- בדיקות יחידה ב-JUnit 4, ברירת המחדל של אנדרואיד (`junit:junit:4.13.2`) — כדי שה-template הרגיל של Android Studio יעבוד בלי הגדרות נוספות.

## דרך עבודה
- המשתמש צריך לשלוט בכל הקוד בבחינה (25% מהציון). כשנכנס נושא חדש (כמו MVVM, Room, WorkManager), להסביר אותו ולכתוב שיעור קצר ב-`docs/learning/` עם דוגמאות מהפרויקט ושאלות שבוחן עשוי לשאול.
- להעדיף קוד פשוט וקריא על פני קוד מתוחכם.
- הערות בקוד באנגלית, בלי ציון שהקוד נכתב בעזרת AI. כל קובץ שנכתב או שונה בעזרת AI נרשם מיד ב-`docs/ai-usage.md`.
- תווי יוניקוד שאינם אותיות (ניקוד וכו') נכתבים בקוד כמספר הקסדצימלי (`0x05B8`) ולא כתו או כ-`'ָ'`, כי אחרת הם נשמרים כתו בלתי נראה.

## Session Log
- **2026-10-29** (ענן): הוראות הפרויקט וסיכום מכוון הדרישות.
- **2026-10-30** (ענן): טיוטת ארכיטקטורה ראשונה. מעבר לתשחץ. הוחלט על Firebase Auth ועל הרצת אלגוריתם השיבוץ באפליקציה. MVVM מלא ושיעור 01. חיצים שבורים נכללים כבר בגרסה הראשונה.
- **2026-11-02** (ענן): סקיצת מבנה הקבצים. כל הקבצים והתיקיות נוצרו ריקים.
- **2026-11-03** (מחשב מקומי): ה-repository שוכפל ל-`C:\Users\yuval\AndroidStudioProjects\ai-crossword-android`. נבדק שכל הקבצים מהסקיצה קיימים וריקים. נוספו ל-CLAUDE.md הסעיפים Next Steps, Key Decisions ו-Session Log. נכתבו `HebrewNormalizer`, `HebrewNormalizerTest` (10 בדיקות) ושיעור 02. בלי Gradle, הבדיקות הורצו ידנית עם JDK 17 המקומי (`C:\Program Files (x86)\Android\openjdk\jdk-17.0.8.101-hotspot`) ו-stub של JUnit: 10/10 עברו.
- **2026-11-03** (המשך): הוקם Gradle (Wrapper הועתק מ-SchoolQuest), נוסף Manifest מינימלי, וקבצי ה-XML הריקים קיבלו מעטפת תקינה. `gradlew testDebugUnitTest` — 10/10 עברו; `gradlew assembleDebug` — נבנה APK. שיעור 03 על Gradle. כדי להריץ משורת הפקודה צריך `JAVA_HOME` שמצביע ל-JDK 17 (למשל `C:\Program Files (x86)\Android\openjdk\jdk-17.0.8.101-hotspot`); Android Studio מסתדר לבד.
- **2026-11-03** (המשך): לבקשת המשתמש — כל ההערות בקוד תורגמו לאנגלית, והוסרו מהן ההערות "נכתב בעזרת AI". נוסף `docs/ai-usage.md` כתיעוד המרכזי של שימוש ב-AI. קבועי הניקוד ב-`HebrewNormalizer` נכתבו כ-`0x0591`/`0x05C7` (קודם נשמרו כתווים בלתי נראים).
- **2026-11-03** (המשך): אושרה תוכנית ה-model (4 שלבים). שלב 1 הושלם: `Direction`, `Arrow`, `PuzzleSize`, `PuzzleSource`, `Difficulty` (חדש) + `ArrowTest` (8 בדיקות). סה"כ 18/18 בדיקות עוברות. שיעור 04, חלק א' (enums וקואורדינטות). `architecture.md` ו-`project-structure.md` עודכנו.
- **2026-11-03** (המשך): המשתמש צריך להגיש סקיצה למורה מחר — הלוגיקה הושהתה (שלב 2 של ה-model ממתין). נבנו כל המסכים: Splash, התחברות, הרשמה, מסך ראשי עם 5 טאבים (בית, לימוד, יומי, חברים, פרופיל), מסך משחק (פס הגדרה, placeholder לגריד, מקלדת עברית), הגדרות, וארבעה דיאלוגים. ניווט עובד בין כולם. ה-APK נבנה, 18/18 בדיקות עוברות.
- **2026-12-14** (ענן): נסרק כל הפרויקט. לבקשת המורה — Login ו-Register עובדים עם Firebase Auth לפי MVVM (DataSource → Repository → ViewModel → Activity), Splash מדלג על ההתחברות אם המשתמש כבר מחובר, דף הבית מברך בשם מ-Firebase, וכפתור ההתנתקות בהגדרות מתנתק באמת. שיעור 05. תוקנו אי-ההתאמות `GameViewModelFactory` ו-`RegisterActivity`. **לא נבנה ולא נבדק במכשיר** — אין SDK בענן; מחכה ל-`google-services.json` במחשב המשתמש.
- **2026-12-14** (המשך, במחשב של המשתמש `user1`, פרויקט ב-`D:\AndroidStudioProjects\ai-crossword-android`): המשתמש חיבר Firebase. היו בעיות: (1) Firebase חובר בטעות לאפליקציה אחרת — הוסבר איך לנתק. (2) הפרויקט שוכפל על `main` (רק הסקיצה) — הועבר ל-branch ‏`claude/vigilant-pasteur-blikar`; השינויים של ה-Firebase Assistant בקבצי Gradle נשמרו ב-`git stash` מקומי (לא נחוצים, אפשר `git stash drop`). (3) **מטמון Gradle נשבר שוב ושוב** (`Invalid byte 1 of 1-byte UTF-8 sequence`, ואחר כך `Could not load module metadata ... descriptor.bin`) גם אחרי מחיקת `caches`. החשד: מסנן רשת (כנראה מחשב בית ספר) או אנטי-וירוס. הוצע: `Gradle user home` = `D:\gradle-home`, ו-Sync ראשון דרך נקודה חמה. **עדיין לא ידוע אם נפתר** — לשאול בתחילת הסשן הבא. המשתמש שאל אם Firestore צריך לשמור את המשתמשים — הוצע מסמך `users/{uid}` בהרשמה (שיעור 06), לא התחיל.
