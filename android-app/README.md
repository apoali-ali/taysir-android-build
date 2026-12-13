# التيسير في التفسير - Android

تطبيق Android خفيف يعرض واجهة البحث المستضافة عبر HTTPS.

## البناء

يتطلب JDK 17 و Android SDK API 35.

```bash
gradle assembleDebug
```

الناتج:
`app/build/outputs/apk/debug/app-debug.apk`

## الاتصال

عند أول تشغيل أدخل عنوان HTTPS العام للخادم.
يمكن تغييره من قائمة التطبيق.

لا يحتوي APK على قواعد بيانات البحث.
