# Natural Disasters Mod (Fabric 1.20.1)

Mod thiên tai dành cho Minecraft Java Edition 1.20.1 (Fabric Loader + Fabric API).

## Các thiên tai có sẵn
- **Lốc xoáy (`tornado`)**: Di chuyển trên mặt đất, cuốn bay người chơi/quái vật và bốc các khối đất đá lên không trung theo hình xoắn ốc.
- **Mưa thiên thạch (`meteor`)**: Thiên thạch rực lửa lao từ bầu trời xuống, phát nổ và để lại hố dung nham/đá magma.
- **Động đất (`earthquake`)**: Rung chuyển mặt đất trong 10 giây, làm nứt vỡ địa hình và hất văng các thực thể đứng trên đất.
- **Bão sét cuồng nộ (`storm`)**: Kéo mây giông và giáng hàng loạt tia sét xuống khu vực xung quanh người chơi.

## Lệnh trong game (cần OP / Cheats)
- `/disaster start <tornado|meteor|earthquake|storm> [player]` — Triệu hồi thiên tai.
- `/disaster stop` — Dừng toàn bộ thiên tai đang diễn ra.
- `/disaster auto <on|off>` — Bật/tắt chế độ thiên tai tự động xảy ra ngẫu nhiên.
- `/disaster status` — Kiểm tra trạng thái mod.

## Cách build thành file `.jar`
1. Cài đặt **JDK 17** và **Gradle** (hoặc dùng Gradle Wrapper).
2. Mở terminal trong thư mục này và chạy:
   - Windows: `gradle build` (hoặc `gradlew.bat build` nếu có wrapper)
   - Linux/macOS: `gradle build`
3. Lấy file `.jar` thành phẩm trong `build/libs/naturaldisasters-fabric-1.20.1-1.0.0.jar` (không lấy file `-sources.jar`) bỏ vào `.minecraft/mods/` cùng với **Fabric API 1.20.1**.
