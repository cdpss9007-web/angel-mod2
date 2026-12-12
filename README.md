# AngelPorcelainFly (`angelporcelainfly`) — NeoForge 1.21.1

獨立命名空間 `angelporcelainfly` 的白瓷天使飛行模組，與原版靜態雕像模組 `angelporcelain` 完全隔離，編譯產物 `angelporcelainfly-1.0.0.jar` 可直接共存。

## 包含特效與功能
1. **三層白金光與漂浮粒子 (`PorcelainAngelFlyEntity.java`)**
   - **背後白金光核心與拖尾**：使用 `DustColorTransitionOptions` 從白金高光 (`#FAF6EC`) 過渡至暖金色 (`#F2C75C`)。
   - **周身漂浮粒子**：無重力緩慢螺旋上升的細緻光塵與 `END_ROD` 星芒微粒，懸停時也會持續營造輕盈漂浮氛圍。
   - **振翅翼尖微光**：隨翅膀下拍節奏從左右翼尖釋放微光粒子。
2. **雙關節翅膀與飛行前傾姿態 (`AngelPorcelainFlyModel.java`)**
   - 依水平飛行速度自動計算前傾角度（最高約 32°），頭部同步保持向前平視。
   - 內翼與外翼採用相位差擺動，呈現柔和羽翼波浪律動。
3. **背後白金光暈圖層 (`AngelPorcelainFlyRenderer.java`)**
   - 搭配 `entityTranslucentEmissive` 渲染背光光輪，與漂浮粒子色調一致。

## GitHub Actions 自動編譯
將解壓後的專案內容推送至 GitHub 倉庫后，`.github/workflows/build.yml` 會自動使用 JDK 21 與 Gradle 8.8 編譯，並於 Actions 頁面的 **Artifacts** 產出 `angelporcelainfly-1.0.0.jar`。
