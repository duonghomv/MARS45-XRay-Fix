# MARS 4.5 — MIPS X-Ray Fix

Bản sửa MIPS X-Ray trên [MARS 4.5 của Pete Sanderson và Kenneth Vollmar](https://github.com/dpetersanderson/MARS/releases/tag/v.4.5.1).

## Chạy trên Windows

Tải `Mars4_5-XRay-fixed.jar`, mở PowerShell trong thư mục chứa file rồi chạy:

```powershell
java -jar .\Mars4_5-XRay-fixed.jar
```

Mở `test-datapath.asm` trong MARS, bỏ chọn **Settings → Delayed Branching** và nhấn **F3** để Assemble. Mở **Tools → MIPS X-Ray**, chọn **Connect to MIPS**, rồi nhấn **F7** để chạy từng lệnh.

Cuối bài test, `$t2 = 4`, `$t3 = $t4 = 10`, `$t5 = 1` và `0x10010004` chứa `10`.

## Các phần đã sửa

- Hiển thị toán hạng và offset của `add`, `sub`, `lui`, `sw`, `lw` và `beq` theo lệnh MARS đã assemble.
- Tô đường chọn thanh ghi đích, toán hạng ALU, bộ nhớ và kết quả ghi về thanh ghi cho các lệnh trong bài test.
- Hiển thị hai đường cập nhật PC của `beq` theo giá trị thanh ghi và đường nhảy của `j`.

Hai file sửa nằm ở `mars/tools/MipsXray.java` và `MipsXRayOpcode.xml`. File JAR chứa bản chạy được và toàn bộ mã nguồn MARS. `syscall` dùng để kết thúc bài test và vẫn hiển thị bằng sơ đồ R-type chung.

Giấy phép gốc được giữ trong [MARSlicense.txt](MARSlicense.txt).

