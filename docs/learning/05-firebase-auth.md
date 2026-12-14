# שיעור 5: התחברות והרשמה עם Firebase Auth, ו-MVVM מקצה לקצה

> הקוד בשיעור הזה נכתב בעזרת AI (Claude). זה רשום ב-`docs/ai-usage.md`.

זה המסך הראשון בפרויקט שעובד באמת לפי MVVM, מה-View ועד השרת. כדאי להבין אותו היטב, כי כל המסכים הבאים ייבנו באותה צורה.

## מה זה Firebase Auth
שירות של Google שמנהל משתמשים: הרשמה, התחברות והתנתקות. הסיסמאות נשמרות בשרתים של Google ולא אצלנו, ולכן אנחנו לא צריכים לשמור אותן ולא להצפין אותן.
- כל משתמש מקבל **`uid`**, מזהה ייחודי. בהמשך הוא ישמש כשם המסמך שלו ב-Firestore (`users/{uid}`).
- Firebase **זוכר את ההתחברות** גם אחרי שסוגרים את האפליקציה. לכן ה-Splash בודק אם כבר יש משתמש מחובר, ואם כן מדלג על מסך ההתחברות.

## הגדרה חד-פעמית (במחשב שלך)
1. ב-[Firebase console](https://console.firebase.google.com): ‏Add project.
2. בתוך הפרויקט: Add app → Android. ‏package name: ‏`com.yuval.tashchetz`. אין צורך ב-SHA-1 להתחברות עם אימייל.
3. להוריד את `google-services.json` ולשים אותו בתיקייה `app/` (ליד `app/build.gradle.kts`).
4. ‏Build → Authentication → Get started → Sign-in method → **Email/Password** → Enable.
5. ב-Android Studio: ‏Sync, ואז Run.

`google-services.json` לא נכנס ל-git (הוא ב-`.gitignore`). בלעדיו הבנייה נכשלת עם השגיאה `File google-services.json is missing`.

## מה נוסף ל-Gradle
```toml
# libs.versions.toml
googleServices = "4.4.2"
firebaseBom = "34.0.0"
firebase-bom  = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-auth = { group = "com.google.firebase", name = "firebase-auth" }      # בלי גרסה!
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }
```
```kotlin
// app/build.gradle.kts
alias(libs.plugins.google.services)          // קורא את google-services.json
implementation(platform(libs.firebase.bom))  // BoM = "Bill of Materials"
implementation(libs.firebase.auth)
```
- **הפלאגין `google-services`** קורא את `google-services.json` ומכניס לאפליקציה את פרטי הפרויקט ב-Firebase (מזהה הפרויקט, מפתח ה-API). כך האפליקציה יודעת לאיזה פרויקט להתחבר.
- **ה-BoM** קובע גרסה אחת מתואמת לכל ספריות Firebase. לכן ל-`firebase-auth` אין גרסה משלה. כשיתווסף Firestore, הוא יקבל גם הוא את הגרסה מה-BoM, ולא ייווצר מצב של שתי ספריות Firebase בגרסאות שלא מתאימות זו לזו.

וב-Manifest נוספה הרשאה אחת:
```xml
<uses-permission android:name="android.permission.INTERNET" />
```
זו הרשאה "רגילה" (normal): היא ניתנת בהתקנה, בלי לשאול את המשתמש. בלעדיה אין גישה לרשת בכלל.

## השכבות, מלמעלה למטה
```
LoginActivity ──▶ LoginViewModel ──▶ AuthRepository ──▶ AuthDataSource ──▶ Firebase
   (View)          (ViewModel)        (Repository)       (Remote)
     ▲                  │
     └── LiveData ──────┘
```
| מחלקה | תפקיד | מה היא **לא** מכירה |
|---|---|---|
| `LoginActivity` | מציגה שדות, שגיאה ומחוון טעינה. מעבירה לחיצות ל-ViewModel | את Firebase |
| `LoginViewModel` | בודקת שהשדות מלאים, מחזיקה את מצב המסך ב-LiveData | את ה-Activity, את Firebase |
| `AuthRepository` | נקודת הגישה היחידה של ה-ViewModels לנתוני משתמש | את המסכים |
| `AuthDataSource` | המחלקה **היחידה** שמדברת עם `FirebaseAuth`. מתרגמת חריגות להודעות בעברית | את המסכים |

**למה גם Repository וגם DataSource, אם ה-Repository רק מעביר הלאה?** כי בהמשך ההרשמה תעשה שני דברים: תיצור משתמש ב-Auth, ותיצור לו מסמך ב-Firestore (`nextIndex10`, `streak` וכו'). את החיבור הזה יעשה `AuthRepository`, וה-ViewModels לא ישתנו בכלל.

## פעולה אסינכרונית ו-Callback
התחברות לוקחת זמן, כי היא בקשה לשרת. אם ה-thread הראשי היה מחכה לתשובה, המסך היה קופא, ואחרי כ-5 שניות אנדרואיד הייתה מציגה הודעת "האפליקציה לא מגיבה" (ANR). לכן Firebase מחזירה מיד אובייקט `Task`, ומודיעה על התוצאה מאוחר יותר דרך מאזינים:
```java
auth.signInWithEmailAndPassword(email, password)
        .addOnSuccessListener(result -> callback.onSuccess(null))
        .addOnFailureListener(e -> callback.onFailure(toLoginMessage(e)));
```
השורה הזאת **לא מחכה**. המתודה `login` מסתיימת מיד, ורק אחרי שהשרת עונה אחת משתי הלמבדות רצה.

כדי שגם ה-ViewModel יקבל את התשובה, הוא מעביר ל-Repository אובייקט `RepositoryCallback`:
```java
public interface RepositoryCallback<T> {
    void onSuccess(T result);
    void onFailure(@StringRes int messageId);
}
```
- **`<T>` (Generics):** סוג התוצאה. בהתחברות אין תוצאה, רק הצלחה או כישלון, ולכן `RepositoryCallback<Void>` ו-`onSuccess(null)`. בהמשך ‏`PuzzleRepository` ישתמש ב-`RepositoryCallback<Puzzle>`.
- **`@StringRes int`:** ההודעה היא מזהה של מחרוזת (`R.string.error_wrong_credentials`) ולא הטקסט עצמו. הסיבה: כדי לקרוא טקסט מ-`strings.xml` צריך `Context`, ואסור ל-ViewModel להחזיק `Context` (דליפת זיכרון, ראו שיעור 1). ה-Activity, שיש לה `Context`, הופכת את המזהה לטקסט עם `textError.setText(messageId)`.

**`setValue` ולא `postValue`:** המאזינים של Firebase רצים כברירת מחדל ב-thread הראשי, ולכן ה-ViewModel יכול להשתמש ב-`setValue`.

## LoginViewModel: שלוש קופסאות LiveData
```java
private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
private final MutableLiveData<Integer> errorMessage = new MutableLiveData<>();
private final MutableLiveData<Boolean> loggedIn = new MutableLiveData<>(false);
```
| LiveData | מה ה-Activity עושה כשהיא משתנה |
|---|---|
| `loading` | מציגה את פס הטעינה ומשביתה את הכפתור, כדי שלא ישלחו שתי בקשות |
| `errorMessage` | ‏`null` → מסתירה את השגיאה; אחרת מציגה אותה |
| `loggedIn` | ‏`true` → עוברת למסך הראשי |

סדר הפעולות ב-`login`:
1. בדיקה מקומית: שדה ריק → שגיאה, **בלי** לשלוח בקשה לשרת.
2. מוחקים שגיאה קודמת ומדליקים `loading`.
3. שולחים ל-Repository, עם Callback.
4. בתשובה: מכבים `loading`, ומעדכנים `loggedIn` או `errorMessage`.

ב-`RegisterViewModel` יש עוד שתי בדיקות מקומיות: סיסמה של 6 תווים לפחות (המינימום של Firebase), ושתי הסיסמאות זהות. הפעולה `validate` מחזירה את **השגיאה הראשונה** שמצאה, או `null` אם הכול תקין.

## תרגום חריגות להודעות
Firebase מדווחת על כישלון בעזרת חריגה (Exception), ולכל סוג תקלה יש מחלקה משלה. ‏`AuthDataSource` בודקת את הסוג עם `instanceof`:
| חריגה | מתי | הודעה |
|---|---|---|
| `FirebaseAuthUserCollisionException` | הרשמה עם אימייל שכבר רשום | כבר קיים חשבון עם האימייל הזה |
| `FirebaseAuthWeakPasswordException` | סיסמה חלשה | לפחות 6 תווים |
| `FirebaseAuthInvalidCredentialsException` | בהרשמה: אימייל לא תקין. בהתחברות: סיסמה שגויה | בהתאם |
| `FirebaseAuthInvalidUserException` | אין משתמש כזה, או שהוא חסום | אימייל או סיסמה שגויים |
| `FirebaseNetworkException` | אין רשת | אין חיבור לאינטרנט |
| `FirebaseTooManyRequestsException` | יותר מדי ניסיונות | נסה בעוד כמה דקות |

שני דברים חשובים:
- **הסדר בבדיקות חשוב.** `FirebaseAuthWeakPasswordException` **יורשת** מ-`FirebaseAuthInvalidCredentialsException`. אם היינו בודקים קודם את מחלקת האב, `instanceof` היה מחזיר `true` גם עבור סיסמה חלשה, והמשתמש היה מקבל "אימייל לא תקין".
- **בהתחברות, "אימייל לא קיים" ו"סיסמה שגויה" מקבלים אותה הודעה.** כך זר לא יכול לגלות אילו כתובות אימייל רשומות באפליקציה. גם Firebase עצמה לא מבחינה ביניהם כברירת מחדל (Email enumeration protection).

## הרשמה: שתי בקשות ברצף
```java
auth.createUserWithEmailAndPassword(email, password)
        .addOnSuccessListener(result -> {
            UserProfileChangeRequest profile = new UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build();
            result.getUser().updateProfile(profile)
                    .addOnCompleteListener(task -> callback.onSuccess(null));
        })
        .addOnFailureListener(e -> callback.onFailure(toRegisterMessage(e)));
```
את שם התצוגה אפשר לשמור רק **אחרי** שהמשתמש קיים, ולכן הבקשה השנייה נשלחת מתוך המאזין של הראשונה. אם רק שמירת השם נכשלת ממשיכים בכל זאת, כי החשבון כבר נוצר. במקרה כזה דף הבית יציג "שלום!" בלי שם.
- **Builder:** דפוס תכנותי לבניית אובייקט עם הרבה שדות אופציונליים. קובעים רק את מה שצריך (כאן רק השם) וקוראים ל-`build()`.
- אחרי `createUser...` המשתמש **כבר מחובר**, ולכן ההרשמה מעבירה ישר למסך הראשי.

## ViewModelFactory
ל-ViewModels שלנו יש בנאי עם פרמטר (`AuthRepository`). ‏`ViewModelProvider` לא יודע לבד מה להעביר לבנאי, אז הוא מבקש מה-Factory:
```java
viewModel = new ViewModelProvider(this, new ViewModelFactory()).get(LoginViewModel.class);
```
```java
public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
    if (modelClass == LoginViewModel.class) {
        return (T) new LoginViewModel(authRepository);
    }
    ...
    throw new IllegalArgumentException("Unknown ViewModel: " + modelClass.getName());
}
```
- יש **Factory אחד** לכל האפליקציה, `ViewModelFactory`, ולא Factory נפרד לכל ViewModel.
- ה-Factory נקרא **רק בפעם הראשונה**. אחרי סיבוב מסך ה-Provider מחזיר את ה-ViewModel הקיים, והטקסט שהוקלד, השגיאה ומצב הטעינה נשמרים.
- `(T)` הוא casting. הוא בטוח, כי בכל ענף נוצרת בדיוק המחלקה שביקשו.

## ניווט ומחסנית המסכים (Back Stack)
כל `startActivity` מניח מסך חדש **מעל** הקודם, ו-Back חוזר למסך שמתחת. אבל אחרי התחברות לא רוצים ש-Back יחזיר למסך ההתחברות:
```java
intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
```
`CLEAR_TASK` מוחק את כל המסכים שבמחסנית, והמסך הראשי נשאר לבד. אותו דבר בהתנתקות, בכיוון ההפוך: אחרי `logout` פותחים את מסך ההתחברות ומוחקים את כל השאר.
ב-`RegisterActivity` הקישור "כבר יש לך חשבון?" קורא רק ל-`finish()`, כי מסך ההתחברות כבר נמצא מתחתיו.

הזרימה המלאה:
```
Splash ──(מחובר?)──▶ Main
   │                   ▲
   └──(לא)──▶ Login ───┤ (CLEAR_TASK)
               │  ▲    │
               ▼  │finish
             Register ─┘ (CLEAR_TASK)

Settings ──התנתקות──▶ Login (CLEAR_TASK)
```

## Fragment: ‏`getViewLifecycleOwner()`
ב-`HomeFragment` מאזינים לשם המשתמש כך:
```java
viewModel.getDisplayName().observe(getViewLifecycleOwner(), name -> ...);
```
ל-Fragment יש שני מחזורי חיים: של ה-Fragment עצמו ושל ה-View שלו. כשעוברים לטאב אחר, ה-View נהרס אבל ה-Fragment יכול להישאר. אם מאזינים עם `this`, המאזין הישן ממשיך לחיות, ובחזרה לטאב נרשם עוד מאזין. עם `getViewLifecycleOwner()` המאזין נמחק יחד עם ה-View.

## שאלות שבוחן עשוי לשאול
1. **איפה נשמרות הסיסמאות?** בשרתים של Firebase. האפליקציה לא שומרת אותן בכלל.
2. **איך האפליקציה יודעת אם המשתמש כבר מחובר?** `FirebaseAuth.getInstance().getCurrentUser() != null`. ‏Firebase שומרת את ההתחברות במכשיר. הבדיקה נמצאת ב-`AuthDataSource.isLoggedIn()`, וה-Splash קורא לה דרך `SplashViewModel`.
3. **למה ה-ViewModel לא קורא ל-Firebase ישירות?** הפרדת שכבות: אם מחר נחליף ספק התחברות, נשנה רק את `AuthDataSource`.
4. **למה ההודעה היא `int` ולא `String`?** כדי לקרוא מ-`strings.xml` צריך `Context`, ואסור ל-ViewModel להחזיק `Context`.
5. **מה יקרה אם נלחץ על "התחברות" פעמיים מהר?** הכפתור מושבת כל עוד `loading` הוא `true`, ולכן תישלח רק בקשה אחת.
6. **מה קורה בסיבוב מסך באמצע התחברות?** ה-Activity נבנית מחדש, אבל ה-ViewModel נשאר. הבקשה ממשיכה, והתשובה מגיעה ל-LiveData שה-Activity החדשה כבר מאזינה לו.
7. **למה בודקים את `WeakPassword` לפני `InvalidCredentials`?** כי היא יורשת ממנה, ו-`instanceof` מחזיר `true` גם עבור מחלקת האב.
8. **מה תפקיד ה-BoM?** קובע גרסאות מתואמות לכל ספריות Firebase.
9. **מה ההבדל בין הרשאת `INTERNET` להרשאת התראות?** `INTERNET` היא normal ומאושרת בהתקנה. התראות (`POST_NOTIFICATIONS`) היא runtime: צריך לבקש אותה מהמשתמש בזמן ריצה.
10. **שינוי שבוחן עשוי לבקש:** "הוסף בדיקה שהשם באורך 2 תווים לפחות." → שורה נוספת ב-`RegisterViewModel.validate` ומחרוזת חדשה ב-`strings.xml`.

## תרגיל
הוסף כפתור "שכחתי סיסמה" למסך ההתחברות. רמז: `FirebaseAuth.sendPasswordResetEmail(email)`. עבור בכל השכבות: מתודה ב-`AuthDataSource`, ב-`AuthRepository`, ב-`LoginViewModel`, ומאזין ב-`LoginActivity`.
