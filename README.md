# fxapp

แอป JavaFX (Java 21) ที่เปิดหน้าเว็บของ [fxwebapp](https://github.com/preechadrp/fxwebapp) ใน `WebView`
และเปิดให้ JavaScript ในหน้าเว็บเรียก method ของ Java ได้ผ่าน `window.fxBridge`

สื่อสารได้ 2 ทิศทาง:

- **หน้าเว็บ → fxapp:** กดปุ่มบนหน้าเว็บ fxapp จะทำงานจำลอง 3 วินาที (หน้าเว็บแสดงตัวหมุนระหว่างรอ)
  แล้วแสดง popup ข้อความที่ส่งมา และตอบกลับไปที่หน้าเว็บ
- **fxapp → หน้าเว็บ:** พิมพ์ข้อความในแถบด้านบนของหน้าต่าง fxapp แล้วกด **ส่งไปยังเว็บ** (หรือกด Enter)
  ข้อความจะไปแสดงในส่วน "fxapp → fxwebapp" ของหน้าเว็บ

## สิ่งที่ต้องมี (สำหรับนักพัฒนา)

| เครื่องมือ | เวอร์ชัน |
|---|---|
| JDK | 21 |
| Maven | 3.9 ขึ้นไป |
| JavaFX SDK | 21 ([ดาวน์โหลด](https://gluonhq.com/products/javafx/)) ใช้เฉพาะตอนรันด้วย `mvn compile exec:exec` |
| fxwebapp | ต้องรันอยู่ที่ `http://localhost:8080/` |

JavaFX ที่ใช้ compile และรวมเข้าไปใน jar ดาวน์โหลดจาก Maven Central อัตโนมัติ (เวอร์ชันตาม `javafx.version` ใน `pom.xml`)

### ตั้งค่า path ของ JavaFX SDK

`mvn compile exec:exec` ใช้ JavaFX SDK ที่ติดตั้งในเครื่อง ค่าเริ่มต้นใน `pom.xml` คือ:

```xml
<javafx.sdk>D:/devtools/openjfx/javafx-sdk-21.0.13.1</javafx.sdk>
```

ถ้า SDK อยู่ที่อื่น ให้แก้ค่านี้ใน `pom.xml` หรือส่งค่าตอนรันแทน:

```powershell
mvn compile exec:exec "-Djavafx.sdk=C:/path/to/javafx-sdk-21"
```

ถ้าไม่มี SDK ให้ build เป็น jar แล้วรันด้วย `java -jar` แทน (ดูหัวข้อ [Build เป็นไฟล์ jar](#build-เป็นไฟล์-jar))

## วิธีรัน (ตอนพัฒนา)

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

## Build เป็นไฟล์ jar

```powershell
cd fxapp
mvn clean package
```

ได้โฟลเดอร์ `target/dist/` ที่พร้อมนำไปให้ user:

| ไฟล์ | หน้าที่ |
|---|---|
| `fxapp.jar` | โปรแกรมทั้งหมดในไฟล์เดียว (ประมาณ 46 MB) รวม JavaFX และไฟล์ native ของ Windows ไว้แล้ว |
| `fxapp.properties` | ตั้งค่า URL ของ fxwebapp |
| `fxapp.bat` | ดับเบิลคลิกเพื่อเปิดโปรแกรมโดยไม่มีหน้าต่าง console |

ทดสอบ jar ในเครื่องตัวเอง:

```powershell
java -jar target/dist/fxapp.jar
```

หมายเหตุ:
- **jar ใช้ได้กับ OS เดียวกับเครื่องที่ build** เพราะไฟล์ native ของ JavaFX ที่รวมเข้าไปเป็นของ OS นั้น
  build บน Windows จึงได้ jar สำหรับ Windows 64-bit ถ้าต้องการ jar สำหรับ macOS หรือ Linux ให้ build บน OS นั้น
- **คำเตือน `Unsupported JavaFX configuration: classes were loaded from 'unnamed module'` ไม่มีผลกับการทำงาน**
  เป็นคำเตือนปกติเมื่อรวม JavaFX ไว้ใน jar เดียว
- **main class ของ jar คือ `Launcher` ไม่ใช่ `MainApp`** เพราะถ้า main class สืบทอดจาก `Application` โดยตรง
  Java จะไม่ยอมรันและแจ้ง `JavaFX runtime components are missing`

## คู่มือ deploy ให้ user

### สิ่งที่เครื่อง user ต้องมี

- **Windows 64-bit**
- **Java 21 ขึ้นไป** (JRE ก็พอ เช่น [Eclipse Temurin JRE 21](https://adoptium.net/temurin/releases/?version=21&package=jre))
  ตอนติดตั้งให้เลือก "Add to PATH" และ "Associate .jar" ด้วย ตรวจสอบได้ด้วยคำสั่ง `java -version` ใน Command Prompt
- **เข้าถึงเครื่องที่รัน fxwebapp ผ่าน network ได้**
  ทดสอบโดยเปิด URL ของ fxwebapp ในเบราว์เซอร์ของเครื่อง user ควรเห็นหน้าเว็บ (ปุ่มจะใช้ `alert` ของเบราว์เซอร์แทน)

ไม่ต้องติดตั้ง JavaFX SDK เพราะรวมอยู่ใน `fxapp.jar` แล้ว

### ขั้นตอนติดตั้ง

1. คัดลอกไฟล์ทั้ง 3 ไฟล์จาก `target/dist/` ไปไว้ในโฟลเดอร์เดียวกันที่เครื่อง user เช่น `C:\fxapp\`
2. แก้ `fxapp.properties` ให้ชี้ไปที่เครื่องที่รัน fxwebapp

   ```properties
   web.url=http://192.168.1.10:8080/
   ```

3. ดับเบิลคลิก `fxapp.bat` เพื่อเปิดโปรแกรม ถ้าติดตั้ง Java แบบ associate .jar ไว้ ดับเบิลคลิก `fxapp.jar` ได้เลย
4. (ไม่บังคับ) สร้าง shortcut บน Desktop: คลิกขวาที่ `fxapp.bat` → **Send to** → **Desktop (create shortcut)**

ลำดับการหา URL ของ fxwebapp (ใช้ค่าแรกที่พบ):
1. system property `-Dweb.url=...` เช่น `java -Dweb.url=http://server:8080/ -jar fxapp.jar`
2. `web.url` ใน `fxapp.properties` ที่อยู่โฟลเดอร์เดียวกับ `fxapp.jar`
3. ค่าเริ่มต้น `http://localhost:8080/`

### อัปเดตเวอร์ชันใหม่

แทนที่เฉพาะ `fxapp.jar` ส่วน `fxapp.properties` ไม่ต้องแทน เพื่อเก็บค่า URL ที่ตั้งไว้

### แก้ปัญหา

| อาการ | สาเหตุและวิธีแก้ |
|---|---|
| ดับเบิลคลิก `fxapp.bat` แล้วไม่มีอะไรขึ้น | ส่วนใหญ่เกิดจากไม่ได้ติดตั้ง Java หรือ Java ไม่อยู่ใน PATH ให้เปิด Command Prompt ในโฟลเดอร์โปรแกรม แล้วรัน `java -jar fxapp.jar` เพื่อดูข้อความ error |
| `UnsupportedClassVersionError` | Java เก่ากว่า 21 ให้ติดตั้ง Java 21 ขึ้นไป |
| หน้าต่างขึ้น "Cannot open http://..." | ติดต่อ fxwebapp ไม่ได้ ตรวจว่า server เปิดอยู่ URL ใน `fxapp.properties` ถูกต้อง และ firewall ไม่ได้บล็อกพอร์ต จากนั้นกด **F5** เพื่อโหลดใหม่ |
| เปิดครั้งแรกช้า | ปกติ JavaFX แตกไฟล์ native ไปไว้ที่ `%USERPROFILE%\.openjfx\cache` ในครั้งแรก ครั้งต่อไปจะเร็วขึ้น |

## โครงสร้างโค้ด

| ไฟล์ | หน้าที่ |
|---|---|
| `src/main/java/com/example/fxapp/Launcher.java` | main class ของ jar เรียกต่อไปที่ `MainApp` |
| `src/main/java/com/example/fxapp/MainApp.java` | สร้าง `WebView` โหลด URL ของ fxwebapp (จาก `-Dweb.url`, `fxapp.properties` หรือค่าเริ่มต้น) ใส่ `window.fxBridge` ทุกครั้งที่หน้าเว็บโหลดเสร็จ และมีแถบส่งข้อความไปหน้าเว็บ (method `sendToWeb`) |
| `src/main/java/com/example/fxapp/FxBridge.java` | method `showMessage(String, JSObject callback)` ที่ JavaScript เรียก ทำงานบน background thread แล้วตอบกลับผ่าน callback และแสดง popup |
| `src/dist/` | ไฟล์ที่ถูกคัดลอกไปไว้ข้าง jar ตอน build (`fxapp.properties`, `fxapp.bat`) |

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
