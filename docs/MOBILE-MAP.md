<div dir="rtl" align="right">

# نقشه بومی و Marker راننده

## انتخاب فناوری

نقشه اپ با Neshan Android SDK مبتنی بر MapLibre Native پیاده‌سازی شده است. این انتخاب نسبت به WebView مزایای زیر را دارد:

- رندر بومی OpenGL؛
- Gesture و Camera API استاندارد؛
- Lifecycle قابل کنترل؛
- Marker و Layerهای قابل توسعه؛
- سازگاری بهتر با Compose و Foreground tracking.

## میزبانی در Compose

MapView یک Android View کلاسیک است و از طریق `AndroidView` در Compose قرار می‌گیرد. حالت Texture rendering برای نمایش صحیح کامپوننت‌های Compose روی نقشه استفاده می‌شود. Lifecycle نقشه باید رویدادهای Start، Resume، Pause، Stop و Destroy را از Activity دریافت کند تا منابع OpenGL نشت نکنند.

## مدیریت کلید نقشه

کلید Android هنگام Build از Environment محلی خوانده و به Manifest placeholder تبدیل می‌شود. مقدار واقعی در Repository، Screenshot، Log مستندات یا فایل Sample ذخیره نمی‌شود.

## جریان Marker

```mermaid
flowchart LR
    L[New Location] --> V{Valid coordinates?}
    V -->|No| DROP[Ignore]
    V -->|Yes| M{Marker exists?}
    M -->|No| CREATE[Create one marker]
    M -->|Yes| MOVE[Update marker position]
    CREATE --> CAMERA[Animate camera]
    MOVE --> CAMERA
```

برای جلوگیری از انباشت Annotation، در هر Update Marker جدید ساخته نمی‌شود. یک Marker پایدار نگهداری و فقط Position آن تغییر می‌کند.

## موقعیت اولیه

صفحه نقشه ابتدا آخرین Location شناخته‌شده GPS و Network Provider را بررسی می‌کند. این رفتار باعث می‌شود کاربر پیش از رسیدن Fix تازه نیز Marker اولیه داشته باشد. Freshness و Accuracy باید در نسخه Production کنترل شوند تا Location قدیمی به‌عنوان وضعیت لحظه‌ای تفسیر نشود.

## دنبال‌کردن دوربین

هنگام Location جدید، دوربین با انیمیشن و Zoom کنترل‌شده به مختصات راننده منتقل می‌شود. در توسعه بعدی، Follow mode باید هنگام Pan دستی کاربر موقتاً غیرفعال شود تا نقشه برخلاف قصد کاربر بازنگردد.

## مسیر طی‌شده

دو مفهوم متفاوت وجود دارد:

1. **Raw GPS trail:** اتصال نقاط ثبت‌شده با Polyline؛ بدون سرویس مسیریابی اضافی؛
2. **Road-snapped route:** تطبیق نقاط با خیابان؛ نیازمند Map Matching یا Routing service.

برای نمایش روان، نرخ Update محلی نقشه می‌تواند سریع‌تر از نرخ Persistence سرور باشد. در این حالت UI مثلاً هر چند ثانیه Marker را حرکت می‌دهد اما Backend همچنان نقاط منتخب را با فاصله زمانی کنترل‌شده ذخیره می‌کند.

## حریم خصوصی تصاویر

تصاویر عمومی این مخزن از نام و مسیر نمایشی استفاده می‌کنند. Screenshot دارای نام، کد پرسنلی یا Location واقعی کارکنان نباید Commit شود.

</div>
