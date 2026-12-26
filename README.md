# fxapp

แอป JavaFX (Java 21) ที่เปิดหน้าเว็บของ [fxwebapp](https://github.com/preechadrp/fxwebapp) ใน `WebView`
และเปิดให้ JavaScript ในหน้าเว็บเรียก method ของ Java ได้ผ่าน `window.fxBridge`

สื่อสารได้ 2 ทิศทาง:

- **หน้าเว็บ → fxapp:** กดปุ่มบนหน้าเว็บ fxapp จะทำงานจำลอง 3 วินาที (หน้าเว็บแสดงตัวหมุนระหว่างรอ)
  แล้วแสดง popup ข้อความที่ส่งมา และตอบกลับไปที่หน้าเว็บ
- **fxapp → หน้าเว็บ:** พิมพ์ข้อความในแถบด้านบนของหน้าต่าง fxapp แล้วกด **ส่งไปยังเว็บ** (หรือกด Enter)
  ข้อความจะไปแสดงในส่วน "fxapp → fxwebapp" ของหน้าเว็บ

## สิ่งที่ต้องมี

| เครื่องมือ | เวอร์ชัน |
|---|---|
| JDK | 21 |
| Maven | 3.9 ขึ้นไป |
| JavaFX SDK | 21 ([ดาวน์โหลด](https://gluonhq.com/products/javafx/)) |
| fxwebapp | ต้องรันอยู่ที่ `http://localhost:8080/` |

### ตั้งค่า path ของ JavaFX SDK

โปรเจกต์นี้ใช้ jar จาก JavaFX SDK ที่ติดตั้งในเครื่อง ไม่ได้ดาวน์โหลดจาก Maven Central
ค่าเริ่มต้นใน `pom.xml` คือ:

```xml
<javafx.sdk>D:/devtools/openjfx/javafx-sdk-21.0.13.1</javafx.sdk>
```

ถ้า SDK อยู่ที่อื่น ให้แก้ค่านี้ใน `pom.xml` หรือส่งค่าตอนรันแทน:

```powershell
mvn compile exec:exec "-Djavafx.sdk=C:/path/to/javafx-sdk-21"
```

## วิธีรัน

1. รัน fxwebapp ก่อน (ดูรายละเอียดใน [README ของ fxwebapp](https://github.com/preechadrp/fxwebapp))

   ```powershell
   cd fxwebapp
   mvn spring-boot:run
   ```

2. เปิด terminal อีกอัน แล้วรัน fxapp

   ```powershell
   cd fxapp
   mvn compile exec:exec
   ```

3. หน้าต่าง **fxapp - JavaFX WebView** จะเปิดขึ้นและแสดงหน้าเว็บของ fxwebapp
   - ส่งจากหน้าเว็บ: กรอกข้อความ (ค่าเริ่มต้น `hello fxapp`) แล้วกดปุ่ม **ส่งไปยัง fx**
   - ส่งจาก fxapp: พิมพ์ในช่อง **ข้อความถึงเว็บ** ด้านบน (ค่าเริ่มต้น `hello fxwebapp`) แล้วกด **ส่งไปยังเว็บ**

- ถ้าเปิด fxapp ก่อนที่ fxwebapp จะพร้อม จะเห็นหน้า "Cannot open ..." ให้รัน fxwebapp แล้วกด **F5** เพื่อโหลดใหม่
- ถ้า fxwebapp ไม่ได้อยู่ที่พอร์ต 8080 ให้เปลี่ยน URL ตอนรัน: `mvn compile exec:exec "-Dweb.url=http://localhost:9090/"`

## โครงสร้างโค้ด

| ไฟล์ | หน้าที่ |
|---|---|
| `src/main/java/com/example/fxapp/MainApp.java` | สร้าง `WebView` โหลด URL ของ fxwebapp ใส่ `window.fxBridge` ทุกครั้งที่หน้าเว็บโหลดเสร็จ และมีแถบส่งข้อความไปหน้าเว็บ (method `sendToWeb`) |
| `src/main/java/com/example/fxapp/FxBridge.java` | method `showMessage(String, JSObject callback)` ที่ JavaScript เรียก ทำงานบน background thread แล้วตอบกลับผ่าน callback และแสดง popup |

**JavaScript → Java:** หน้าเว็บเรียก method ของ `FxBridge`

```javascript
window.fxBridge.showMessage("hello fxapp", function (reply, error) {
    // reply = ข้อความตอบกลับจาก Java, error = ข้อความ error (ถ้ามี)
});
```

**Java → JavaScript:** fxapp เรียกฟังก์ชัน `window.receiveFromFx(text)` ที่หน้าเว็บประกาศไว้

```java
JSObject window = (JSObject) engine.executeScript("window");
window.call("receiveFromFx", text);
```

## ข้อควรรู้เรื่อง JavaScript ↔ Java bridge

- **ต้องเก็บ bridge ไว้ใน field** เพราะ `JSObject.setMember` อ้างถึง object แบบ weak reference
  ถ้าสร้างแบบ inline object จะถูก GC เก็บไป และการเรียกจาก JavaScript จะหยุดทำงานโดยไม่มี error
- **class และ method ที่ JavaScript เรียกต้องเป็น `public`**
- **ต้องใส่ bridge ใหม่ทุกครั้งที่หน้าเว็บโหลดเสร็จ** (state `SUCCEEDED`) เพราะแต่ละการโหลดจะได้ `window` ใหม่
- **อย่าทำงานนานๆ ใน method ที่ JavaScript เรียก** เพราะ method นั้นรันบน JavaFX Application Thread
  ซึ่งเป็น thread ที่วาด WebView ด้วย ถ้าทำงานนานหน้าต่างจะค้าง ให้ย้ายงานไป background thread
  แล้วส่งผลกลับด้วย `Platform.runLater` เพราะ `JSObject` และ UI ใช้ได้บน FX thread เท่านั้น
- **ส่งข้อความจาก Java ไป JavaScript ด้วย `JSObject.call` แทนการต่อ string เป็น script**
  เช่น `executeScript("receiveFromFx('" + text + "')")` จะพังเมื่อข้อความมี `'`
  และเปิดช่องให้ข้อความถูกรันเป็นโค้ด ส่วน `call` ส่งค่าเป็น argument ตรงๆ จึงปลอดภัย
