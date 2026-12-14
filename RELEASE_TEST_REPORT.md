# گزارش بررسی فنی، آزمایش‌ها و وضعیت Release مایکت — SHAH BASIT AI

## ۱. بررسی معماری، کد و وابستگی‌ها
- **پکیج اپلیکیشن:** `com.aistudio.shahbasitai.sbxkmq` (`namespace = "com.example"`)
- **نسخه SDK:** `minSdk = 24`، `targetSdk = 36`، `compileSdk = 36.1`
- **ساختار داده‌ها:** پایگاه‌داده Room (`AppDatabase`) با ۷ جدول (`users`, `projects`, `project_versions`, `generated_files`, `chat_messages`, `support_tickets`, `platform_config`) + `SettingsDataStore`.
- **احراز هویت و کنترل دسترسی مالک:** ثبت‌نام و ورود محلی با هش SHA-256؛ نقش `OWNER` فقط برای مشخصات ثابت مالک اصلی (`@Pv_Shah_Basit` و شناسه `8266296985`) و از طریق بررسی سمت مخزن داده مجاز است.

## ۲. وضعیت اتصال Firebase و Gemini
- **وضعیت فعلی:** فایل `app/google-services.json` در مخزن وجود ندارد زیرا راه‌اندازی Firebase در جریان قبلی رد شده است (`User declined Firebase setup`).
- **تأثیر بر برنامه:** تمام فراخوانی‌های هوش مصنوعی از طریق رابط واحد `AiRepository` و پیاده‌سازی شفاف `PlaceholderAiRepository` انجام می‌شوند و بنر اطلاع‌رسانی «نیازمند Firebase» در بخش‌های مرتبط نمایش داده می‌شود. هیچ کلید API سخت‌کدشده‌ای در سورس وجود ندارد.

## ۳. نتایج آزمایش‌های واقعی انجام‌شده در محیط ساخت
- **کامپایل Debug APK:** دستور `./gradlew :app:assembleDebug` با موفقیت اجرا شد و خروجی `app/build/outputs/apk/debug/app-debug.apk` تولید گردید.
- **بررسی Android Lint:** دستور `./gradlew lint` بدون خطای مسدودکننده با موفقیت به پایان رسید (`BUILD SUCCESSFUL`).
- **آزمایش‌های واحد و Robolectric (`./gradlew :app:testDebugUnitTest`):**
  - تأیید پاسخ هویت ثابت سازنده (عبدالباسط انصاری) در پرسش‌های فارسی و انگلیسی
  - تأیید برچسب‌گذاری شفاف خروجی‌های نمونه و اطلاعیه Firebase
  - تأیید پایپ‌لاین ۱۲ عامل هوش مصنوعی و تولید فایل‌های پروژه
  - تأیید ثبت‌نام، ورود، بازیابی رمز، مسدودسازی کاربر و جلوگیری از ارتقای غیرمجاز به مالک
  - تأیید تاریخچه نسخه‌ها، بازگشت به نسخه قبلی و تولید واقعی فایل فشرده `ZIP`
  - تأیید رندر رابط Compose در صفحات احراز هویت و معرفی سازنده

## ۴. وضعیت Release APK مخصوص مایکت و محدودیت محیط فعلی
1. **عدم وجود کلید امضای Release در کانتینر:** فایل `my-upload-key.jks` و متغیرهای `STORE_PASSWORD` / `KEY_PASSWORD` در این محیط وجود ندارند؛ بنابراین فایل `SHAH_BASIT_AI_RELEASE.apk` بدون امضای واقعی و معتبر ساخته نشده است.
2. **گردش‌کار اختصاصی مایکت (بدون AAB و بدون Google Play):** فایل `.github/workflows/android-release.yml` به‌طور اختصاصی برای ساخت و امضای **فقط `SHAH_BASIT_AI_RELEASE.apk`** تنظیم شده و خروجی را مستقیماً در بخش **GitHub Releases** و **Artifacts** منتشر می‌کند تا بدون نیاز به کامپیوتر و فقط با گوشی دانلود شود.
3. **راهنمای کامل گوشی‌محور:** مراحل ساخت کلید امضا با Termux روی گوشی، ثبت Secrets و بارگذاری در پنل مایکت در فایل `MYKET_RELEASE_GUIDE.md` نوشته شده است.
