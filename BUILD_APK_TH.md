# วิธีสร้าง APK ของ น้องรับตังค์

## Android Studio
1. เปิดโฟลเดอร์ CCRMsAlert ด้วย Android Studio
2. ติดตั้ง Android SDK Platform 35 และ Build Tools หาก Android Studio แจ้ง
3. Sync Gradle
4. เลือก Build > Build APK(s)
5. ไฟล์จะอยู่ที่ `app/build/outputs/apk/debug/app-debug.apk`

## สร้าง APK บน GitHub Actions
1. อัปโหลดโปรเจกต์นี้ขึ้น GitHub repository และใช้ branch `main`
2. ไปที่แท็บ Actions
3. เลือก workflow `Build น้องรับตังค์ APK`
4. กด Run workflow (หรือ push ไป main เพื่อเริ่ม build)
5. เมื่อสำเร็จ ดาวน์โหลด artifact `nong-rub-tang-apk`

APK debug ใช้สำหรับทดสอบ/ติดตั้งส่วนตัว ไม่ใช่ APK สำหรับเผยแพร่ Play Store
