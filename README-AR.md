# Velcord — بداية المشروع

هذه نسخة أولية لواجهة أندرويد باستخدام Kotlin وJetpack Compose.
حالياً هي واجهة تجريبية فقط؛ لا يوجد تسجيل دخول إلى Discord أو اتصال بخوادمه بعد.

## إعدادات المشروع
- اسم التطبيق: Velcord
- package: `com.velcord.app`
- minSdk: 24
- compileSdk / targetSdk: 36
- Kotlin + Jetpack Compose

## الخطوة التالية
افتح المشروع في Android Studio ثم نفّذ Gradle Sync وشغّل التطبيق على محاكي أو هاتف.
بعد التأكد من البناء، نضيف التنقل بين الصفحات ثم ندرس تسجيل الدخول الرسمي عبر Discord OAuth2.
لا تستخدم user token أو أساليب تسجيل دخول غير رسمية.
