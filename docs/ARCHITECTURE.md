<div dir="rtl" align="right">

# معماری فنی سامانه ردیابی

## اهداف معماری

معماری برای چهار نیاز اصلی طراحی شده است: ادامه کار در پس‌زمینه، تحمل قطعی شبکه، جداسازی اپ از دیتابیس و امکان مشاهده موقعیت روی نقشه بومی. هر لایه فقط مسئولیت محدود خود را دارد و هیچ Secret زیرساختی در موبایل قرار نمی‌گیرد.

## اجزای Mobile

### Compose UI

UI یک ماشین حالت کوچک دارد:

- `Unauthenticated`: فرم ورود؛
- `TrackingStopped`: حساب معتبر با ردیابی خاموش؛
- `TrackingActive`: نقشه، Marker راننده و کنترل توقف.

UI مالک GPS نیست. فرمان‌ها را به Service می‌دهد و Locationهای تازه را به State نمایشی تبدیل می‌کند.

### Foreground Location Service

Service در Process اپ اجرا می‌شود اما چرخه آن از Activity مستقل است. وظایف اصلی:

1. ثبت GPS و Network Provider؛
2. کنترل نرخ پذیرش Location؛
3. ساخت رویداد یکتای محلی؛
4. درج رویداد در صف SQLite؛
5. Flush ترتیبی صف به Backend؛
6. انتشار Location برای Marker نقشه؛
7. نمایش اعلان دائمی و Stop action.

### Offline queue

صف SQLite یک مرز پایداری میان GPS و شبکه ایجاد می‌کند. ابتدا داده روی دستگاه نوشته می‌شود و سپس ارسال آغاز خواهد شد. خطاهای شبکه صف را حذف نمی‌کنند. این طراحی تحویل حداقل یک‌بار را فراهم می‌کند و برای تحویل دقیقاً یک‌بار به Unique `event_id` در Backend نیاز دارد.

### Native map

نقشه از Neshan Android SDK مبتنی بر MapLibre استفاده می‌کند. MapView داخل Compose میزبانی شده و چرخه حیات آن با Activity هماهنگ است. Texture rendering اجازه می‌دهد کارت وضعیت و کنترل‌ها روی نقشه نمایش داده شوند.

Marker از آخرین Location معتبر ساخته می‌شود. در Updateهای بعدی، همان Marker جابه‌جا می‌شود و از ساخت Annotationهای تکراری جلوگیری خواهد شد.

## اجزای Backend

### Flask application

Backend چهار مرز مشخص دارد:

- Authentication و صدور Token؛
- Location ingestion؛
- Live position projection؛
- Health monitoring.

شناسه کاربر از Token استخراج می‌شود. Payload فقط داده مکانی را حمل می‌کند و اجازه تعیین `user_id` ندارد.

### Gunicorn و systemd

Gunicorn Runtime درخواست‌هاست و چند Worker مستقل Flask را مدیریت می‌کند. `systemd` مالک Process است و Start در Boot و Restart هنگام Failure را انجام می‌دهد. Token secret باید ثابت و از EnvironmentFile مشترک بارگذاری شود تا تمام Workerها امضای یکسانی داشته باشند.

### SQL Server boundary

فقط Backend به SQL Server متصل می‌شود. اپ Android نه Driver دیتابیس دارد و نه Credential. تمام Queryهای دارای ورودی پارامتری هستند. اتصال از ODBC Driver 18 و حساب سرویس محدود انجام می‌شود.

## جریان ثبت Location

```mermaid
sequenceDiagram
    participant D as Android Device
    participant S as Foreground Service
    participant Q as SQLite Queue
    participant A as Flask API
    participant DB as SQL Server
    participant M as Neshan Map

    D->>S: GPS / Network location
    S->>Q: enqueue(event_id, lat, lon, timestamp)
    S->>M: update marker
    S->>A: POST location + Bearer token
    A->>A: verify token and validate payload
    A->>DB: parameterized INSERT
    DB-->>A: location_id + received_at
    A-->>S: 2xx acknowledgement
    S->>Q: delete acknowledged event
```

## مرزهای اعتماد

| مرز | سیاست |
|---|---|
| دستگاه | داده ورودی قابل اعتماد فرض نمی‌شود |
| شبکه | محیط عملیاتی باید از VPN یا HTTPS استفاده کند |
| API | Token و Payload در هر درخواست اعتبارسنجی می‌شوند |
| دیتابیس | حساب اختصاصی با حداقل مجوز |
| Build | کلید نقشه و Signing material خارج از Git |
| Repository | بدون داده واقعی، IP داخلی، Token یا Credential |

## تصمیم‌های کلیدی

- Foreground Service به‌جای Timer داخل Activity انتخاب شد تا Screen-off ردیابی را قطع نکند.
- SQLite به‌جای ارسال مستقیم انتخاب شد تا قطعی شبکه باعث حذف مسیر نشود.
- MapLibre Native به‌جای WebView انتخاب شد تا رندر، Lifecycle و Gestureها بومی باشند.
- Backend مستقل نگه داشته شد تا تغییر Tracking روی سامانه‌های دیگر سرور اثر نگذارد.
- UTC در دیتابیس ذخیره می‌شود و تبدیل منطقه زمانی در لایه نمایش انجام خواهد شد.

</div>
