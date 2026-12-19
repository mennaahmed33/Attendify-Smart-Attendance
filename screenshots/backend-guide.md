# لقيتها – دليل الباك اند

الفرونت ملف واحد: `laqitaha.html`. كل التعامل مع السيرفر داخل كائن `api` في أول السكريبت. استبدل جسم كل دالة بـ `fetch` للـ endpoint المقابل وسيب شكل البيانات المرجعة كما هو.

## جداول SQL

```sql
CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(150) UNIQUE NOT NULL,
  phone VARCHAR(20),
  password_hash VARCHAR(255),
  google_id VARCHAR(100),
  notify_match BOOLEAN DEFAULT TRUE,
  notify_claim BOOLEAN DEFAULT TRUE,
  notify_message BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  status ENUM('lost','found','closed') NOT NULL,
  type VARCHAR(50) NOT NULL,          -- هاتف، محفظة، مفاتيح، حقيبة، أخرى
  place VARCHAR(200) NOT NULL,
  governorate VARCHAR(50),
  description VARCHAR(500),
  image_url VARCHAR(300),
  event_date DATETIME,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE claims (
  id INT AUTO_INCREMENT PRIMARY KEY,
  item_id INT NOT NULL,
  claimer_id INT NOT NULL,
  status ENUM('pending','accepted','rejected','delivered') DEFAULT 'pending',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE,
  FOREIGN KEY (claimer_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE threads (
  id INT AUTO_INCREMENT PRIMARY KEY,
  item_id INT NOT NULL,
  user_a INT NOT NULL,
  user_b INT NOT NULL,
  FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE
);

CREATE TABLE messages (
  id INT AUTO_INCREMENT PRIMARY KEY,
  thread_id INT NOT NULL,
  sender_id INT NOT NULL,
  body TEXT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (thread_id) REFERENCES threads(id) ON DELETE CASCADE
);

CREATE TABLE contact_messages (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100), email VARCHAR(150),
  subject VARCHAR(50), message TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## الـ API

| الدالة في الفرونت | الطلب | الإدخال | المرجع |
|---|---|---|---|
| listItems | GET /api/items | q, gov, type, status (lost,found) | مصفوفة إعلانات |
| getItem | GET /api/items/:id | – | إعلان واحد |
| createItem | POST /api/items | status, type, place, desc, image (multipart) | الإعلان الجديد |
| updateItem | PUT /api/items/:id | type, place, desc, status | – |
| deleteItem | DELETE /api/items/:id | – | – |
| requestPickup | POST /api/items/:id/claim | – | true |
| login | POST /api/auth/login | identifier, password | {name,email,phone} |
| register | POST /api/auth/register | name, email, password | {name,email,phone} |
| – | GET /api/auth/google | – | تسجيل بجوجل |
| logout | POST /api/auth/logout | – | – |
| myItems | GET /api/me/items | – | إعلانات المستخدم |
| myClaims | GET /api/me/claims | – | طلبات الاستلام الواردة |
| answerClaim | POST /api/claims/:id/accept أو /reject | – | – |
| threads | GET /api/threads | – | المحادثات مع رسائلها |
| sendMessage | POST /api/threads/:id/messages | text | – |
| confirmDelivery | POST /api/threads/:id/confirm | – | يغلق الإعلان |
| saveProfile | PUT /api/me | name, email, phone | – |
| changePassword | PUT /api/me/password | old, new | – |
| deleteAccount | DELETE /api/me | – | – |
| contact | POST /api/contact | name, email, subject, message | true |

## شكل الإعلان المرجع

```json
{ "id": 1, "title": "هاتف سامسونج أسود", "type": "هاتف", "place": "محطة السادات",
  "gov": "القاهرة", "status": "found", "when": "منذ ساعتين", "date": "اليوم، 9:30 ص",
  "by": "أحمد م.", "desc": "هاتف سامسونج أسود بغلاف شفاف", "mine": false }
```

`when` نص نسبي ("منذ ساعتين") ويحسبه الباك اند، و`mine` تساوي true لو الإعلان للمستخدم الحالي.

## ملاحظات

- المصادقة: يفضّل جلسة بكوكي أو JWT، والفرونت جاهز لأي منهما.
- لو الطلب فشل يرجع الفرونت شاشة "حدث خطأ غير متوقع" تلقائيًا، فالمطلوب أن ترجع الدوال خطأ (throw).
- الصور: ترفع كـ multipart ويرجع الباك اند رابطها في `image_url`. الفرونت حاليًا يعرض أيقونة بدل الصورة.
- التفاصيل المميزة للغرض (للحماية) لازم تُخفى في الباك اند، ولا تُرسل في GET العام.
