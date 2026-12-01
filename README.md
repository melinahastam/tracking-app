<div align="center">

# 📍 سامانه ردیابی رانندگان

### Native Android Tracking · Offline-first Delivery · Neshan MapLibre · Flask/Gunicorn · SQL Server

[![Android](https://img.shields.io/badge/Android-Kotlin%20%2B%20Compose-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Location](https://img.shields.io/badge/Location-Foreground%20Service-0D8877)](https://developer.android.com/develop/sensors-and-location/location)
[![Map](https://img.shields.io/badge/Map-Neshan%20MapLibre-0EA5E9)](https://platform.neshan.org/)
[![Backend](https://img.shields.io/badge/Backend-Flask%20%2B%20Gunicorn-111827?logo=flask&logoColor=white)](https://flask.palletsprojects.com/)
[![Database](https://img.shields.io/badge/Database-SQL%20Server-CC2927?logo=microsoftsqlserver&logoColor=white)](https://www.microsoft.com/sql-server)
[![Architecture](https://img.shields.io/badge/Architecture-Offline--first-F59E0B)](#-معماری-سطح-بالا)

**مطالعه موردی طراحی و پیاده‌سازی یک سامانه ردیابی عملیاتی برای ناوگان توزیع و ویزیت**

<img src="docs/app-preview.svg" width="1100" alt="صفحه ورود، وضعیت ردیابی و نقشه زنده راننده" />

</div>

<div dir="rtl" align="right">

## مسئله‌ای که حل شد

هدف، ساخت یک اپ مستقل اندرویدی بود که راننده یا ویزیتور با شناسه پرسنلی خود وارد شود، ردیابی را آگاهانه فعال کند و موقعیت دستگاه حتی هنگام خاموش‌بودن صفحه برای Backend ارسال شود. سامانه باید با شبکه ناپایدار موبایل سازگار باشد، به دیتابیس سازمانی متصل شود، روی سرور لینوکس به‌صورت دائمی اجرا شود و موقعیت فعلی راننده را روی نقشه بومی نشان نمایش دهد.

نتیجه، یک Pipeline کامل از GPS تا SQL Server است که در آن اپ موبایل هیچ دسترسی مستقیمی به دیتابیس ندارد و تمام ارتباطات از یک API مستقل عبور می‌کنند.

## قابلیت‌های تحویل‌شده

- [x] اپ Native اندروید با Kotlin و Jetpack Compose
- [x] رابط فارسی، راست‌چین و بهینه‌شده برای راننده
- [x] ورود مبتنی بر شناسه پرسنلی و نشست Token-based
- [x] دریافت موقعیت از GPS و Network Provider
- [x] ادامه ردیابی با Foreground Service هنگام خاموش‌شدن صفحه
- [x] اعلان دائمی Android و کنترل روشن/خاموش ردیابی
- [x] صف محلی Offline-first برای جلوگیری از حذف نقاط هنگام قطعی شبکه
- [x] Retry مرتب نقاط ارسال‌نشده پس از برقراری ارتباط
- [x] API مستقل Flask برای Login، ثبت Location، Health و Live Position
- [x] اجرای Production-style با Gunicorn روی Linux
- [x] اجرای دائمی و بازیابی سرویس با systemd
- [x] اتصال ODBC به Microsoft SQL Server و دیتابیس Tracking مستقل
- [x] ارتباط شناسه Tracking با شناسه پرسنلی/ویزیتور
- [x] نقشه بومی نشان بر پایه MapLibre Native
- [x] Marker واقعی موقعیت راننده و دنبال‌کردن تغییرات GPS روی نقشه
- [x] جداسازی Secretها، آدرس‌ها و تنظیمات محیطی از سورس

## Stack فنی

| لایه | فناوری | مسئولیت |
|---|---|---|
| Mobile UI | Kotlin · Jetpack Compose | ورود، وضعیت ردیابی، کنترل سرویس و نمایش نقشه |
| Background Tracking | Android Foreground Service | دریافت Location مستقل از Activity و صفحه نمایش |
| Local Persistence | SQLite | صف نقاط GPS و بازیابی پس از قطعی شبکه |
| Native Map | Neshan MapLibre Android SDK | رندر نقشه، Marker راننده و حرکت دوربین |
| API | Python · Flask | احراز هویت، اعتبارسنجی و ثبت موقعیت |
| WSGI Runtime | Gunicorn | مدیریت Workerها و درخواست‌های هم‌زمان |
| Process Manager | systemd | اجرای دائمی، Start هنگام Boot و Restart هنگام خطا |
| Database | Microsoft SQL Server | کاربران، تاریخچه موقعیت و Query آخرین وضعیت |
| Linux Integration | ODBC Driver 18 | ارتباط امن Backend با SQL Server |

## معماری سطح بالا

</div>

```mermaid
flowchart LR
    subgraph Mobile[Android Driver App]
        UI[Compose UI]
        GPS[GPS + Network Provider]
        FGS[Foreground Location Service]
        QUEUE[(SQLite Offline Queue)]
        MAP[Neshan MapLibre]
        MARKER[Live Driver Marker]
    end

    subgraph Server[Linux Tracking Service]
        SYS[systemd]
        GUNI[Gunicorn Workers]
        API[Flask REST API]
        VALIDATE[Auth + Validation]
    end

    subgraph Data[Data Layer]
        USERS[(users)]
        LOCATIONS[(locations)]
    end

    UI --> FGS
    GPS --> FGS
    FGS --> QUEUE
    FGS --> MAP
    MAP --> MARKER
    QUEUE -->|Bearer Token + JSON| GUNI
    SYS --> GUNI
    GUNI --> API
    API --> VALIDATE
    VALIDATE --> USERS
    VALIDATE --> LOCATIONS

    style Mobile fill:#ecfdf5,stroke:#0d8877,color:#102522
    style Server fill:#eff6ff,stroke:#2563eb,color:#102522
    style Data fill:#fff7ed,stroke:#f59e0b,color:#102522
```

<div dir="rtl" align="right">

### دو مسیر مستقل داده

سامانه عمداً نمایش نقشه و ذخیره سروری را از یکدیگر جدا می‌کند:

1. **مسیر نمایش محلی:** موقعیت تازه از Service به UI می‌رسد؛ Marker روی MapLibre جابه‌جا و دوربین روی راننده متمرکز می‌شود.
2. **مسیر ماندگاری:** همان نقطه ابتدا در SQLite صف می‌شود و سپس با Token برای API فرستاده می‌شود. فقط پاسخ موفق سرور باعث حذف نقطه از صف خواهد شد.

این جداسازی باعث می‌شود کندی یا قطعی Backend، تجربه نقشه راننده را متوقف نکند و در عین حال داده ثبت‌نشده از بین نرود.

## چرخه Location در اندروید

```mermaid
stateDiagram-v2
    [*] --> LoggedOut
    LoggedOut --> Authenticated: Personnel login
    Authenticated --> TrackingStopped
    TrackingStopped --> TrackingActive: Start tracking
    TrackingActive --> LocationQueued: New GPS fix
    LocationQueued --> Sending: Network available
    Sending --> TrackingActive: Server acknowledged
    Sending --> LocationQueued: Timeout / network failure
    TrackingActive --> TrackingStopped: Stop tracking
    TrackingStopped --> LoggedOut: Logout
```

### Foreground Service

منطق GPS در Activity قرار نگرفته است. یک Foreground Service مالک چرخه Location است و با اعلان دائمی به Android اعلام می‌کند که ردیابی یک عملیات آگاهانه و فعال است. این تصمیم باعث می‌شود خاموش‌شدن صفحه یا جابه‌جایی کاربر میان اپ‌ها، چرخه دریافت موقعیت را متوقف نکند.

Service از دو Provider استفاده می‌کند:

- `GPS_PROVIDER` برای دقت بالاتر در فضای باز؛
- `NETWORK_PROVIDER` برای Fix سریع‌تر یا محیط‌های با دید محدود ماهواره‌ای.

نرخ ثبت به‌صورت کنترل‌شده تنظیم شده است تا تعادل قابل قبولی میان دقت مسیر، مصرف باتری و حجم داده برقرار شود. زمان دقیق Callback توسط Android و شرایط رادیویی دستگاه تعیین می‌شود و یک Timer قطعی Real-time نیست.

## طراحی Offline-first

شبکه موبایل قابل اعتماد فرض نشده است. هر نقطه پیش از ارسال شامل یک شناسه رویداد محلی، مختصات، Timestamp، دقت، سرعت و جهت است و ابتدا در SQLite قرار می‌گیرد.

| رخداد | رفتار |
|---|---|
| اینترنت در دسترس | نقطه از صف برای API ارسال می‌شود |
| Timeout یا قطع شبکه | نقطه در صف باقی می‌ماند |
| پاسخ موفق | نقطه تأییدشده حذف می‌شود |
| Token نامعتبر | ارسال متوقف و نیاز به ورود مجدد اعلام می‌شود |
| بازگشت شبکه | نقاط معوق به ترتیب زمانی Retry می‌شوند |

این الگو تحویل **حداقل یک‌بار** را فراهم می‌کند. در نسخه Production، `event_id` باید در Backend نیز Unique باشد تا Retry یک درخواست به ثبت تکراری منجر نشود.

## نقشه بومی نشان و Marker راننده

پیاده‌سازی نقشه از SDK وب و WebView مستقل است و از SDK بومی نشان مبتنی بر MapLibre استفاده می‌کند. MapView در Compose از طریق AndroidView میزبانی می‌شود و برای هم‌زیستی صحیح با Overlayهای Compose در حالت Texture rendering قرار گرفته است.

جریان به‌روزرسانی Marker:

```text
LocationManager
    → Foreground Service
    → App-scoped location event
    → Compose state
    → MapLibre Marker position
    → Animated camera follow
```

هنگام ورود به صفحه نقشه، آخرین Location معتبر دستگاه برای نمایش سریع Marker استفاده می‌شود. هر Fix جدید، مختصات Marker را تغییر می‌دهد و دوربین با انیمیشن کنترل‌شده روی راننده قرار می‌گیرد. جزئیات بیشتر در [مستند نقشه موبایل](docs/MOBILE-MAP.md) آمده است.

## Backend و API

Backend از سایر سامانه‌های سازمانی جداست و سطح مسئولیت کوچکی دارد:

| Endpoint مفهومی | مسئولیت |
|---|---|
| `POST /api/tracking/login` | بررسی کاربر فعال و صدور Token زمان‌دار |
| `POST /api/tracking/location` | اعتبارسنجی، ثبت Location و برگرداندن شناسه ثبت |
| `GET /api/tracking/live` | دریافت آخرین موقعیت کاربران فعال برای مصرف مدیریتی |
| `GET /api/tracking/health` | Health Check سرویس و وابستگی دیتابیس |

شناسه کاربر از Token استخراج می‌شود و از Payload موقعیت پذیرفته نمی‌شود؛ بنابراین یک Client نمی‌تواند صرفاً با تغییر JSON، Location را به نام کاربر دیگری ثبت کند. Queryهای ورودی‌دار نیز پارامتری هستند.

## استقرار روی Linux

Backend در یک مسیر و Virtual Environment مستقل مستقر شده است تا سرویس‌های دیگر سرور تحت تأثیر قرار نگیرند.

```mermaid
flowchart TD
    BOOT[Linux Boot] --> SYSTEMD[driver-tracking.service]
    SYSTEMD --> GUNICORN[Gunicorn master]
    GUNICORN --> W1[Worker 1]
    GUNICORN --> W2[Worker 2]
    GUNICORN --> W3[Worker 3]
    W1 --> FLASK[Flask application]
    W2 --> FLASK
    W3 --> FLASK
    FLASK --> ODBC[ODBC Driver 18]
    ODBC --> SQL[(SQL Server / Track DB)]
```

`systemd` مسئول Start خودکار و بازیابی فرآیند است؛ Gunicorn درخواست‌های هم‌زمان را میان Workerها توزیع می‌کند؛ Flask منطق API را اجرا می‌کند و ODBC تنها مسیر دسترسی Backend به SQL Server است. راهنمای کامل در [استقرار و عملیات](docs/DEPLOYMENT.md) قرار دارد.

## مدل داده

مدل حداقلی از دو موجودیت اصلی تشکیل می‌شود:

- `users`: شناسه Tracking، کد پرسنلی، نام نمایشی، نقش و وضعیت فعال؛
- `locations`: شناسه کاربر، طول و عرض جغرافیایی، زمان ثبت دستگاه و زمان دریافت سرور.

در سناریوی سازمانی، شناسه کاربر Tracking با شناسه ویزیتور هم‌تراز می‌شود تا Location بدون جدول واسط اضافی به موجودیت عملیاتی مربوط باشد. جزئیات واقعی Schema، نام سرورها و Migrationهای داخلی در مخزن عمومی قرار نگرفته‌اند.

## امنیت و حریم خصوصی

- اپ موبایل هیچ Credential دیتابیسی ندارد.
- Secretها و کلیدهای نقشه از Environment زمان Build/Deploy تأمین می‌شوند.
- فایل‌های `.env`، Keystore، APK، لاگ و دیتابیس محلی در Git Ignore قرار دارند.
- موقعیت فقط پس از اقدام صریح راننده و در وضعیت Tracking Active ثبت می‌شود.
- Token در تمام درخواست‌های ثبت Location اعتبارسنجی می‌شود.
- مختصات خارج از محدوده و Timestamp نامعتبر رد می‌شوند.
- برای دسترسی خارج شبکه سازمان، VPN یا HTTPS و سیاست احراز هویت عملیاتی ضروری است.
- تصاویر این مخزن نمایشی‌اند و شامل نام یا موقعیت واقعی کارکنان نیستند.

## ساختار مخزن عمومی

```text
tracking-app/
├── docs/
│   ├── ARCHITECTURE.md
│   ├── DEPLOYMENT.md
│   ├── MOBILE-MAP.md
│   └── app-preview.svg
├── samples/
│   ├── android/TrackingForegroundService.sample.kt
│   ├── backend/tracking_api.sample.py
│   └── database/schema.example.sql
├── .env.example
├── SECURITY.md
├── LICENSE.md
└── README.md
```

نمونه‌های پوشه `samples` صرفاً برای نمایش قراردادها و الگوهای معماری هستند و جایگزین پیاده‌سازی محصول، تنظیمات زیرساخت یا Migrationهای واقعی نیستند.

## ملاحظات Production

این پیاده‌سازی هسته فنی ردیابی را پوشش می‌دهد. برای Rollout گسترده ناوگان، سیاست‌های زیر باید در محیط مقصد تکمیل شوند:

- Release signing و نگهداری امن Keystore؛
- VPN یا TLS termination برای ارتباط خارج شبکه داخلی؛
- حساب SQL با حداقل سطح دسترسی؛
- Idempotency سراسری با `event_id` یکتا؛
- مدیریت انقضا و ابطال نشست‌ها؛
- Monitoring، Alerting، Backup و Data retention؛
- تست میدانی چنددستگاهی روی برندها و نسخه‌های مختلف Android.

## مالکیت و استفاده

این مخزن با هدف ارائه معماری، تصمیم‌های مهندسی و نمونه‌های محدود ایجاد شده است. شرایط استفاده و بازنشر در [LICENSE.md](LICENSE.md) مشخص شده و گزارش آسیب‌پذیری باید مطابق [SECURITY.md](SECURITY.md) انجام شود.

</div>

---

<div align="center">

**Built as a privacy-aware, offline-first driver tracking platform.**

Kotlin · Compose · Foreground Service · SQLite · Neshan MapLibre · Flask · Gunicorn · systemd · SQL Server

</div>
