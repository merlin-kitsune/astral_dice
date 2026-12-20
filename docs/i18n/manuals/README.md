# 两本手册多语言源文件目录

> **状态更新（`27.1-SNAPSHOT.31`）**：两本手册的四语（`zh_cn` / `zh_tw` / `en_us` / `ja_jp`）资源与运行时支持**已全面接入 `common/src/main/resources/assets/astral_dice/`**。本目录继续保留作为人工审校与重编译源正本。

## 当前完成度清单

| 手册 | 语言 | 源文件 | 游戏资源位置 | 状态 |
|---|---|---|---|---|
| 《恋的规则书》 | `zh_cn` | 离线 HTML 正本 | `patchouli_books/astral_guide/zh_cn/` + `textures/gui/ren/page_*.png` | **已接入**（自原 `en_us/` 归位） |
| 《恋的规则书》 | `zh_tw` / `zh_hk` | [astral_guide/zh_tw.json](astral_guide/zh_tw.json) | `patchouli_books/astral_guide/{zh_tw,zh_hk}/` + `textures/gui/ren/zh_tw/page_*.png` | **已接入**（26 页 / 244 热区，含 `75px` 星愿铁砧；`zh_hk` 镜像复用 `zh_tw` 贴图） |
| 《恋的规则书》 | `en_us` | [astral_guide/en_us.json](astral_guide/en_us.json) | `patchouli_books/astral_guide/en_us/` + `textures/gui/ren/en_us/page_*.png` | **已接入**（26 页 / 244 热区，零 CJK 残留） |
| 《恋的规则书》 | `ja_jp` | [astral_guide/ja_jp.json](astral_guide/ja_jp.json) | `patchouli_books/astral_guide/ja_jp/` + `textures/gui/ren/ja_jp/page_*.png` | **已接入**（26 页 / 244 热区） |
| 《米米的设计稿》 | 四语 UI | [mimi_design/ui_strings.json](mimi_design/ui_strings.json) | `mimi/ui_strings.json` | **已接入**（去掉 `_meta`） |
| 《米米的设计稿》 | `zh_cn` | `common/.../mimi/content.json` | `mimi/content.json` + `mimi/reader.ttf` | **已接入**（兼作 `sprites` 与 `gate` 权威源） |
| 《米米的设计稿》 | `zh_tw` | [mimi_design/zh_tw.json](mimi_design/zh_tw.json) | `mimi/content_zh_tw.json` + `mimi/reader_zh_tw.ttf` | **已接入**（15 章 / 450 篇 / 94 状态，Fusion Pixel 12px 子集，零缺字） |
| 《米米的设计稿》 | `en_us` | [mimi_design/en_us.json](mimi_design/en_us.json) | `mimi/content_en_us.json` + `mimi/reader_en_us.ttf` | **已接入**（15 章 / 450 篇 / 94 状态，零 CJK 残留，零缺字） |
| 《米米的设计稿》 | `ja_jp` | [mimi_design/ja_jp.json](mimi_design/ja_jp.json) | `mimi/content_ja_jp.json` + `mimi/reader_ja_jp.ttf` | **已接入**（15 章 / 450 篇 / 94 状态，零缺字） |

## 字体与许可证

- `mimi/reader.ttf`（`zh_cn`）：原有 Ark Pixel / Ren Reader 12px 子集（`mimi/OFL.txt`）。
- `mimi/reader_zh_tw.ttf`、`mimi/reader_en_us.ttf`、`mimi/reader_ja_jp.ttf`：基于 `TakWolf/fusion-pixel-font` v2026.11.10 `12px-monospaced` 按四语全量文本子集化并补入 `−` / `≥` 字形；完整 SIL OFL 1.1 许可证存于 `mimi/licenses/fusion-pixel/`。

## 复用 Codex 离线手册素材位置

- 《恋的规则书》离线交互版：`D:\MCProject\outputs\01a22c05-35c0-7a42-85c4-b68e5253a61c\恋的规则书_游戏内效果演示\恋的规则书_离线交互版.html`
- 《米米的设计稿》离线交互版：`D:\MCProject\outputs\01a22c05-35c0-7a42-85c4-b68e5253a61c\米米的设计稿_游戏内效果演示\米米的设计稿_离线交互版.html`

## 重编译命令

- 《恋的规则书》三语贴图重编译（需 `NODE_PATH` 含 `playwright-core` 或 `playwright`，`CHROME_BIN` 指向 Chrome）：
  ```bash
  node tools/compile_ren_rulebook_i18n.cjs <恋的规则书_离线交互版.html> zh_tw
  node tools/compile_ren_rulebook_i18n.cjs <恋的规则书_离线交互版.html> en_us
  node tools/compile_ren_rulebook_i18n.cjs <恋的规则书_离线交互版.html> ja_jp
  ```
- 注意：修改 `docs/i18n/manuals/mimi_design/*.json` 后需同步导出至 `common/src/main/resources/assets/astral_dice/mimi/content_*.json`（保留 `zh_cn` 权威 `gate` 值并移除 `_meta` 与 `sprites`）及 `ui_strings.json`。
