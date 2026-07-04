# Hướng dẫn upload & cập nhật API công khai (JitPack)

API này công khai cho lập trình viên khác qua **JitPack** — miễn phí, không cần token/tài khoản trả phí.
Ý tưởng: đẩy repo lên GitHub → tạo 1 **release/tag** → JitPack tự build từ tag đó → mọi người thêm
`com.github.<user>:AuroraInteractiveCursor-API:<tag>` vào dự án của họ.

---

## A. Lần đầu upload

1. **Tạo repo GitHub** tên `AuroraInteractiveCursor-API` (Public).

2. **Đẩy thư mục này lên** (mở terminal trong thư mục `AuroraInteractiveCursor-API`):
   ```bash
   git init
   git add .
   git commit -m "AuroraCursorApi v1.0"
   git branch -M main
   git remote add origin https://github.com/auroravnliems/AuroraInteractiveCursor-API.git
   git push -u origin main
   ```

3. **Tạo release/tag `v1.0`**:
   - Trên GitHub: *Releases → Draft a new release → Choose a tag →* gõ `v1.0` → *Publish release*.
   - Hoặc bằng lệnh:
     ```bash
     git tag v1.0
     git push origin v1.0
     ```

4. **Kích hoạt build trên JitPack**:
   - Vào https://jitpack.io → dán `https://github.com/auroravnliems/AuroraInteractiveCursor-API` → *Look up*.
   - Bấm **Get it** ở dòng `v1.0`. Chờ log chuyển xanh (báo `BUILD SUCCESS`). Lần đầu mất ~1–2 phút.
   - Nếu đỏ: mở log để xem lỗi (thường là JDK — file `jitpack.yml` đã ghim `openjdk21`).

5. **Xong.** Người khác dùng:
   ```kotlin
   repositories { maven("https://jitpack.io") }
   dependencies { compileOnly("com.github.auroravnliems:AuroraInteractiveCursor-API:v1.0") }
   ```

> `README.md` đã điền sẵn username `auroravnliems`. Nếu đổi tên repo, nhớ sửa lại link/badge cho khớp.

---

## B. Cập nhật API cho mọi người (ra bản mới)

Khi bạn thêm/sửa method trong `AuroraCursorApi`:

1. **Đồng bộ interface** — quan trọng: file interface ở đây **phải giống hệt** file trong plugin
   (`AuroraInteractiveCursor/src/main/java/com/aurora/interactivecursor/api/AuroraCursorApi.java`,
   cùng package `com.aurora.interactivecursor.api`). Sửa ở plugin thì copy y hệt sang repo này (hoặc
   ngược lại). Nếu lệch chữ ký, code build được nhưng chạy sẽ `NoSuchMethodError`.

2. Tăng `version` trong `build.gradle.kts` và hằng `API_VERSION` trong interface (vd `1.1`).

3. Commit + đẩy + tạo tag mới:
   ```bash
   git add .
   git commit -m "AuroraCursorApi v1.1: thêm method ..."
   git push
   git tag v1.1 && git push origin v1.1
   ```

4. Vào JitPack bấm **Get it** ở tag `v1.1` (hoặc để người dùng tự trigger khi họ tải lần đầu).

5. Người dùng chỉ cần đổi version: `...:AuroraInteractiveCursor-API:v1.1`.

> Mẹo: giữ tương thích ngược — **chỉ thêm** method mới, tránh xoá/đổi chữ ký method cũ để không làm
> hỏng plugin của người khác. Muốn thử nhanh không cần tag: dùng version `main-SNAPSHOT`.

---

## C. Đồng bộ tự động (khuyến nghị nâng cao, không bắt buộc)

Để khỏi copy tay 2 nơi, có thể tách API thành **module con** của plugin (multi-module Gradle) rồi
JitPack build thẳng module đó — chỉ còn 1 nguồn interface duy nhất. Cách hiện tại (2 repo, copy tay)
đơn giản hơn để bắt đầu; chỉ cần nhớ bước B.1.
