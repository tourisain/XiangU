# XiangU

> 极简的私人香水档案：石灰白纸面、Bodoni 字母与液态玻璃。

![XiangU banner](docs/banner.png)

[![License](https://img.shields.io/badge/license-CC%20BY--NC--SA%204.0-111111)](LICENSE)
[![Latest release](https://img.shields.io/github/v/release/tourisain/XiangU?color=111111)](https://github.com/tourisain/XiangU/releases/latest)
![Platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84)
![Language](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)

[下载 APK](https://github.com/tourisain/XiangU/releases/latest) · [更新日志](CHANGELOG.md) · [问题反馈](https://github.com/tourisain/XiangU/issues) · [参与贡献](CONTRIBUTING.md)

## 简介

XiangU 是一册极简的私人香水档案，使用 Kotlin 与 Jetpack Compose 构建，采用 iOS 18 式的留白、悬浮控件与轻量层级。液态玻璃按钮来自 [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)，视觉以单一石灰白表面、黑色 Bodoni 字母与克制的纸纹为主。

- 应用名：**XiangU**
- 包名：`com.tourisain.xiangu`
- 当前版本：**1.0.8**（versionCode 9）
- 最低系统：Android 8.0（API 26） · 目标系统：Android 17（API 37）
- 屏幕方向：竖屏
- 技术栈：Kotlin 2.4.21 · Jetpack Compose 1.13.0 · AGP 9.5.3 · Gradle 9.9.3

## 特性

- 新增、编辑、删除香水记录；品牌、香调家族、浓度、容量、香调笔记、私人笔记。
- 五枚星评分（点选可改，重复点当前分值可清零）。
- 按最近、名称、品牌排序，选择会持久化。
- 添加 / 更换香水图片：自动校正方向、最长边压缩至 1600 px、JPEG 86 质量；首页显示缩略图，详情页显示 4:5 大图。
- 提取图片主色调，柔化后作为详情页液态玻璃背景光；进入详情固定为图片主色调，退出恢复原始石灰白。
- **图片搜索**：支持全球 Bing 与国内 360 双源，中英文品牌和香水名均可搜索；结果先做严格相关性过滤，需要同时命中品牌与名称关键词并具备产品 / 香水信号。
- 点选图片后自动抓取并填入名称、品牌、香调家族、香调、浓度、容量、发布年份与简介；只补空字段，不覆盖用户已填写的内容。
- 首次启动写入 10 条默认香气（经典：`N°5`、`J’adore`、`Shalimar`、`Terre d’Hermès`、`Aventus`；小众：`Santal 33`、`Gypsy Water`、`Philosykos`、`Baccarat Rouge 540`、`Interlude Man`），只初始化一次。
- 清空全部香气档案（二次确认）。
- 所有记录与图片保存在本机；只有图片搜索会访问网络，不上传档案或图片。

## 下载安装

最新版 APK 通过 [GitHub Releases](https://github.com/tourisain/XiangU/releases/latest) 发布：

- `XiangU-1.0.8.apk`（[下载](https://github.com/tourisain/XiangU/releases/download/v1.0.8/XiangU-1.0.8.apk)）
- SHA-256：

```text
971c241e442be1cf75b7e9e5b49f92ca40f58aba338d8be28fd0953500909787  XiangU-1.0.8.apk
```

```bash
adb install -r XiangU-1.0.8.apk
```

## 构建

环境要求：JDK 21、Android SDK Platform 37.2、Build-Tools 37.0.0、Gradle 9.9.3（项目自带 wrapper）。

1. 创建 `local.properties`（不提交）：

   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```

2. 构建与发版：

   ```bash
   bash ./gradlew :app:assembleRelease   # 直接构建当前版本
   bash scripts/release.sh               # 递增 versionCode 与 patch 号后构建、签名、校验
   bash scripts/release.sh minor         # 递增 minor
   bash scripts/release.sh major         # 递增 major
   bash scripts/release.sh --no-bump     # 同版本重新打包
   ```

发行构建需要自己的签名密钥：`signing/xiangu-release.jks` 与 `signing/keystore.properties`（均被 git 忽略）。脚本会校验 v2 / v3 签名、包名与版本号，并输出 APK 与 SHA-256。**仓库不含发布签名密钥。**

## 项目结构

```text
app/src/main/
  java/com/tourisain/xiangu/
    MainActivity.kt
    MainApp.kt               页面与状态
    data/                    香气记录、存储、图片搜索与自动填充
    ui/                      首页、详情、编辑器、设置与液态玻璃控件
    util/                    图片处理与工具
  res/font/                  Bodoni Moda / Cormorant Garamond / Inter / Noto Serif CJK SC 子集
  res/drawable-nodpi/        纸纹与图标资源
scripts/                     版本递增与发行脚本
docs/                        横幅与图标
version.properties           当前发行版本
```

## 技术栈

- Kotlin 2.4.21 / AGP 9.5.3 / Gradle 9.9.3
- Jetpack Compose 1.13.0（仅 foundation / ui / animation，无 Material 组件）
- `io.github.kyant0:backdrop:2.0.2`、`io.github.kyant0:shapes:1.2.1`（Apache-2.0）
- `androidx.core:core-ktx`、`androidx.activity:activity-compose`
- 图片搜索来源：Bing 图片结果与 360 搜索

## 权限与隐私

| 权限 | 用途 |
| --- | --- |
| `INTERNET` | 仅在用户主动搜索香水图片时访问 Bing / 360 图片结果与产品页 |

- 相册选图使用 Android Photo Picker，不申请存储权限。
- 所有记录与图片保存在本机应用私有目录；删除、更换或清空记录时同步清理图片文件。
- 图片搜索不会上传档案或用户图片；无广告、无统计、无后台服务。

## 第三方与致谢

- [AndroidLiquidGlass / Backdrop](https://github.com/Kyant0/AndroidLiquidGlass)，Apache License 2.0。
- Bodoni Moda、Cormorant Garamond、Inter、Noto Serif CJK SC，SIL Open Font License 1.1。
- 默认产品图片与品牌名称的权利归各自权利人所有，不在本项目代码许可范围内。

完整声明见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

## 许可证

本项目**源代码**采用 [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International（CC BY-NC-SA 4.0）](LICENSE)：

- **署名**：再分发或修改时须保留作者署名（tourisain）与许可链接，并说明是否做过修改；
- **非商业**：不得将本项目用于商业目的；商业使用必须事先取得作者的书面许可；
- **相同方式共享**：基于本项目创作的派生作品须以相同的 CC BY-NC-SA 4.0 许可发布。

该许可证不是 OSI 认可的软件开源许可证。

商业授权请联系作者：tourisain <tourisain@163.com>。

Copyright © 2026 tourisain

本仓库不包含发布签名密钥（`*.jks`、`keystore.properties`、`local.properties`）与构建产物；APK 仅通过 Releases 提供。第三方组件、字体与素材仍遵循各自原有的许可证。
## 参与贡献

欢迎通过 [Issues](https://github.com/tourisain/XiangU/issues) 反馈问题或提出建议，也欢迎提交 Pull Request。请先阅读 [CONTRIBUTING.md](CONTRIBUTING.md) 与 [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)；安全问题请按 [SECURITY.md](SECURITY.md) 私下报告。

## 联系

- 作者：tourisain
- 邮箱：tourisain@163.com
