<div dir="rtl" align="right">

# استقرار و عملیات Backend

این سند الگوی استقرار Backend ردیابی روی Linux را توضیح می‌دهد. تمام نام میزبان‌ها، پورت‌ها و Credentialها باید از تنظیمات محیط مقصد تأمین شوند.

## جداسازی سرویس

سرویس Tracking باید مسیر، Virtual Environment، فایل Environment، پورت و Unit مستقل داشته باشد. این جداسازی از تداخل Dependencyها و Restart ناخواسته سایر پروژه‌ها جلوگیری می‌کند.

```text
/opt/driver-tracking/
├── .venv/
├── app.py
├── requirements.txt
├── .env                 # not committed
└── deploy/
    └── driver-tracking.service
```

## Runtime chain

```text
systemd
  └── Gunicorn master
       ├── Flask worker
       ├── Flask worker
       └── Flask worker
            └── ODBC Driver 18
                 └── SQL Server
```

### systemd

وظایف Unit:

- Start خودکار بعد از آماده‌شدن شبکه؛
- اجرای سرویس با کاربر غیر root؛
- بارگذاری متغیرها از EnvironmentFile؛
- Restart هنگام Failure؛
- اعمال Permission محافظه‌کارانه روی فایل‌های Runtime.

### Gunicorn

Gunicorn سرور توسعه Flask را با یک WSGI Runtime چندپردازه جایگزین می‌کند. تعداد Worker و Thread باید با ظرفیت CPU، نرخ Locationها و رفتار Queryهای دیتابیس تنظیم شود، نه صرفاً تعداد کاربران ثبت‌شده.

## Environment contract

دسته‌های تنظیمات موردنیاز:

| دسته | نمونه مفهومی |
|---|---|
| Database | server, database, service user, password, ODBC driver |
| Authentication | token signing secret, token lifetime |
| Runtime | bind address, port, worker count, log level |

Secretها نباید در Unit file، Git history، APK یا مستند عمومی قرار گیرند.

## Health checks

Health Check باید دو سطح را تفکیک کند:

1. **Process health:** Gunicorn و Flask پاسخ می‌دهند؛
2. **Dependency health:** اتصال SQL و Query حداقلی موفق است.

پاسخ 503 به معنی فعال‌بودن Process و شکست یکی از Dependencyهای لازم است. بررسی عملیاتی باید شامل این موارد باشد:

- وضعیت Unit و Workerها؛
- Log فایل برنامه و Journal؛
- دسترسی TCP به SQL Server؛
- Login مستقیم ODBC با همان Environment؛
- قفل، Timeout و ظرفیت Connection در SQL Server.

## شبکه و Production edge

پورت داخلی Backend نباید بدون لایه محافظ مستقیماً روی اینترنت منتشر شود. دو الگوی قابل قبول:

- VPN سازمانی برای اتصال دستگاه‌های رانندگان به شبکه داخلی؛
- Reverse proxy با TLS، Rate limiting و سیاست Firewall محدود.

## Logging و پشتیبان‌گیری

- Log چرخشی برای Login و ثبت Location بدون ثبت Secret؛
- Journal برای Lifecycle سرویس و Workerها؛
- Alert روی 5xx، توقف Unit و قطع SQL؛
- Backup منظم جداول هویتی و تاریخچه Location؛
- Data retention مشخص برای کنترل رشد جدول Location.

</div>
