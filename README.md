<div align="center">

# 📍 سامانه ردیابی رانندگان

### Android Background Location Tracking · Flask API · SQL Server

[![Android](https://img.shields.io/badge/Android-Kotlin-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Backend](https://img.shields.io/badge/Backend-Flask-111827?logo=flask&logoColor=white)](https://flask.palletsprojects.com/)
[![Database](https://img.shields.io/badge/Database-SQL%20Server-CC2927?logo=microsoftsqlserver&logoColor=white)](https://www.microsoft.com/sql-server)
[![Architecture](https://img.shields.io/badge/Architecture-Offline--first-0F766E)](#-معماری-سامانه)
[![License](https://img.shields.io/badge/License-All%20Rights%20Reserved-E11D48)](LICENSE.md)

**یک نمونه‌کار فنی از طراحی و پیاده‌سازی سامانه ثبت موقعیت رانندگان در پس‌زمینه**

<img src="docs/app-preview.svg" width="760" alt="نمای رابط کاربری سامانه ردیابی رانندگان" />

</div>

<div dir="rtl" align="right">

> [!IMPORTANT]
> این مخزن صرفاً برای نمایش معماری، تصمیم‌های فنی و بخش‌های محدودی از پیاده‌سازی منتشر شده است. سورس کامل محصول، تنظیمات زیرساخت، اطلاعات اتصال، منطق تجاری و فایل قابل نصب عمداً در این مخزن قرار ندارند. این پروژه Open Source نیست.

## نمای کلی

این سامانه برای دریافت موقعیت جغرافیایی رانندگان از گوشی اندرویدی و ارسال امن آن به یک Backend مستقل طراحی شده است. اپلیکیشن پس از احراز هویت راننده، با استفاده از یک **Foreground Service** در پس‌زمینه فعال می‌ماند، نقاط GPS را در بازه‌های زمانی کنترل‌شده دریافت می‌کند و آن‌ها را در SQL Server ثبت می‌کند.

معماری به‌صورت **Offline-first** طراحی شده است؛ بنابراین قطع موقت شبکه باعث ازدست‌رفتن نقاط نمی‌شود. موقعیت‌های ارسال‌نشده در صف محلی دستگاه باقی می‌مانند و پس از برقراری ارتباط، به‌ترتیب برای سرور ارسال می‌شوند.

## قابلیت‌های پیاده‌سازی‌شده

| بخش | قابلیت |
|---|---|
| اپ اندروید | توسعه Native با Kotlin و Jetpack Compose |
| اجرای پس‌زمینه | Foreground Service همراه با اعلان دائمی سیستم |
| دریافت موقعیت | ترکیب GPS و Network Provider با کنترل نرخ نمونه‌برداری |
| احراز هویت | ورود با کد پرسنلی و دریافت توکن امضاشده |
| پایداری ارتباط | صف محلی و ارسال مجدد نقاط پس از بازگشت شبکه |
| Backend | REST API مستقل با Flask و اعتبارسنجی ورودی‌ها |
| دیتابیس | ثبت تاریخچه موقعیت و ارتباط هر نقطه با شناسه کاربر |
| رابط کاربری | رابط فارسی، راست‌چین و مینیمال برای استفاده راننده |
| کنترل کاربر | شروع و توقف شفاف ردیابی از داخل اپ و اعلان اندروید |
| امنیت | Query پارامتری، تنظیمات محیطی و عدم نگهداری Secret در سورس |

## معماری سامانه

</div>

```mermaid
flowchart LR
    A[Android Device] --> B[Foreground Location Service]
    B --> C[(Offline Queue)]
    C --> D[Authenticated HTTPS API]
    D --> E[Validation & Token Verification]
    E --> F[(SQL Server)]
    F --> G[Live Tracking / History]

    style A fill:#E4F7EC,stroke:#0F766E,color:#111827
    style B fill:#CCFBF1,stroke:#0F766E,color:#111827
    style C fill:#FEF3C7,stroke:#D97706,color:#111827
    style D fill:#DBEAFE,stroke:#2563EB,color:#111827
    style E fill:#EDE9FE,stroke:#7C3AED,color:#111827
    style F fill:#FEE2E2,stroke:#DC2626,color:#111827
    style G fill:#F1F5F9,stroke:#475569,color:#111827
```

<div dir="rtl" align="right">

### جریان داده

1. راننده با کد پرسنلی وارد اپ می‌شود.
2. Backend وضعیت فعال‌بودن حساب را بررسی و یک توکن زمان‌دار صادر می‌کند.
3. سرویس Foreground اندروید دریافت موقعیت را مستقل از صفحه اپ ادامه می‌دهد.
4. هر نقطه ابتدا با یک شناسه محلی وارد صف دستگاه می‌شود.
5. در صورت دسترسی به Backend، نقاط با توکن احراز هویت ارسال می‌شوند.
6. Backend مختصات، محدوده طول و عرض جغرافیایی و زمان ثبت را اعتبارسنجی می‌کند.
7. داده با Query پارامتری در SQL Server ذخیره می‌شود.
8. نقاط تأییدشده از صف دستگاه حذف می‌شوند؛ نقاط ناموفق برای Retry باقی می‌مانند.

## طراحی اپ اندروید

رابط اپ عمداً ساده نگه داشته شده است تا راننده با کمترین تعامل بتواند عملیات را انجام دهد:

- صفحه ورود شامل کد پرسنلی، رمز عبور و یک اقدام اصلی است.
- بعد از ورود، وضعیت ردیابی با نشان رنگی و پیام قابل‌فهم نمایش داده می‌شود.
- جزئیات فنی مانند مختصات خام، صف داخلی و آدرس API از راننده پنهان هستند.
- توقف و فعال‌سازی مجدد ردیابی بدون خروج از حساب امکان‌پذیر است.
- وضعیت فعال‌بودن سرویس توسط اعلان دائمی Android قابل مشاهده است.

## طراحی Backend

Backend از اپلیکیشن‌های دیگر سازمان مستقل است و مسئولیت‌های محدودی دارد:

| Endpoint نمونه | مسئولیت |
|---|---|
| `POST /api/tracking/login` | بررسی کاربر فعال و صدور توکن |
| `POST /api/tracking/location` | اعتبارسنجی و ثبت نقطه GPS |
| `GET /api/tracking/live` | دریافت آخرین موقعیت کاربران فعال |
| `GET /api/tracking/health` | بررسی سلامت API و اتصال دیتابیس |

جزئیات بیشتر در [مستند معماری](docs/ARCHITECTURE.md) قرار دارد.

## راهبرد پایداری و Offline-first

ارسال مستقیم GPS بدون صف محلی در شبکه‌های موبایل قابل اعتماد نیست. در این پروژه هر نقطه قبل از ارسال روی دستگاه نگهداری می‌شود. تنها پس از دریافت پاسخ موفق از سرور حذف خواهد شد. این طراحی سه مزیت اصلی دارد:

- جلوگیری از ازدست‌رفتن مسیر در زمان قطعی اینترنت؛
- کنترل Retry بدون مسدودکردن Thread رابط کاربری؛
- امکان مشاهده تعداد نقاط معوق برای عیب‌یابی داخلی.

## ملاحظات امنیتی

- اطلاعات اتصال دیتابیس فقط از Environment Variable خوانده می‌شوند.
- هیچ رمز، IP داخلی، توکن یا کلید امضایی در این مخزن وجود ندارد.
- درخواست ثبت موقعیت بدون Bearer Token معتبر پذیرفته نمی‌شود.
- همه Queryهای ورودی‌دار به‌صورت پارامتری اجرا می‌شوند.
- زمان‌های بسیار قدیمی یا آینده و مختصات خارج از محدوده رد می‌شوند.
- برای محیط عملیاتی، HTTPS و حساب دیتابیس با حداقل سطح دسترسی الزامی است.

## ساختار این مخزن

```text
tracking-app/
├── docs/
│   ├── ARCHITECTURE.md
│   └── app-preview.svg
├── samples/
│   ├── android/TrackingForegroundService.sample.kt
│   ├── backend/tracking_api.sample.py
│   └── database/schema.example.sql
├── .env.example
├── .gitignore
├── LICENSE.md
├── SECURITY.md
└── README.md
```

## نمونه‌کدها

نمونه‌های پوشه `samples` از الگوهای واقعی همین پروژه استخراج و عمداً ناقص شده‌اند. این فایل‌ها برای توضیح معماری هستند و بدون اجزای خصوصی پروژه قابل Build یا Deploy نیستند.

## وضعیت و ادامه مسیر

- [x] احراز هویت راننده
- [x] دریافت GPS در Foreground Service
- [x] صف آفلاین و Retry
- [x] ذخیره تاریخچه موقعیت در SQL Server
- [x] رابط فارسی و راست‌چین
- [ ] استقرار عمومی Backend پشت HTTPS
- [ ] تعریف شناسه یکتای سمت سرور برای Idempotency کامل
- [ ] اتصال سفارش‌ها به موقعیت راننده
- [ ] تشخیص ورود راننده به شعاع سفارش (Geofencing)
- [ ] داشبورد مدیریتی زنده و گزارش تاریخچه مسیر

## مالکیت معنوی

این مخزن یک Portfolio فنی است و تحت مجوز متن‌باز منتشر نشده است. مشاهده مخزن به‌معنای اعطای اجازه برای کپی، استفاده تجاری، بازنشر یا ساخت محصول مشتق‌شده نیست. برای جزئیات، [LICENSE.md](LICENSE.md) را مطالعه کنید.

</div>

---

<div align="center">

Designed and engineered as a privacy-aware, offline-first tracking platform.

</div>
