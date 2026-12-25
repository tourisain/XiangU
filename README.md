# XiangU

![XiangU icon](docs/icon.png)

XiangU 是一册极简的私人香水档案。Kotlin + Jetpack Compose 构建，iOS 18 式的留白、悬浮控件与轻量层级，液态玻璃按钮来自 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)。

- 包名：`com.tourisain.xiangu`
- 当前版本：`1.0.8`（versionCode `9`）
- 最低系统：Android 8.0（API 26）
- 目标系统：Android 17（API 37）
- 屏幕方向：竖屏

## 设计

- 单一石灰白表面：从左上日光过渡到右下石影，叠加极轻纸纹。
- 顶栏只保留最左侧 `XiangU` 字标与最右侧设置按钮，无图标、无中文副标题，二者垂直居中对齐。
- 首页恢复香气档案标题、收藏数量、列表评分与容量信息，以及带文字的液态玻璃「记录香气」按钮；仍不使用分隔线。
- 详情页以大图展示香水照片；进入时立即固定为该照片的柔和主色调背景，退出时立即恢复原始石灰白。香调笔记、私人笔记分区与收录日期保持无分隔线。
- 编辑器支持从系统照片选择器添加/更换图片，显示预览；字段以占位提示呈现，底部为整宽「保存」玻璃按钮和「删除这支香气」入口。
- 设置页恢复排序说明、版本、隐私说明和清空档案功能，并保留「关于」开发者邮箱。
- 图标为石灰白底、黑色 Bodoni 艺术字母 `X` 与居中的小型 `U`，字母块严格居中；自适应图标的前景被收进安全区。
- 中文字体使用 Noto Serif CJK SC 子集；拉丁字标、香水名与数字使用 Cormorant / Bodoni / Inter。

## 默认香气

首次启动会写入十条示例档案，并为每一条安装对应的具体产品图；只初始化一次，删除后不会再次自动补回。旧版本升级时会自动为缺少图片的默认档案补图。

- 经典：`N°5`、`J’adore`、`Shalimar`、`Terre d’Hermès`、`Aventus`
- 小众：`Santal 33`、`Gypsy Water`、`Philosykos`、`Baccarat Rouge 540`、`Interlude Man`

## 功能

- 新增、编辑、删除香水记录
- 品牌、香调家族、浓度、容量、香调笔记、私人笔记
- 五枚星评分（点选可改，重复点当前分值可清零）
- 按最近、名称、品牌排序，选择会持久化
- 设置「关于」显示版本号与开发者 `tourisain@163.com`
- 添加/更换香水图片：自动校正方向、最长边压缩至 1600px、JPEG 86 质量
- 首页显示图片缩略图，详情页显示 4:5 大图
- 提取图片主色调，柔化后作为液态玻璃背景光
- 首次启动内置 5 个经典香水与 5 个小众香水，均带具体产品图
- 新增/编辑时可从相册选图，或联网搜索香水产品图后选择
- 搜图同时支持全球 Bing 与国内 360；中文、英文品牌和香水名都可搜索
- 结果先做严格相关性过滤：必须同时命中品牌与名称关键词，并具备产品/香水信号；不达标的结果直接隐藏
- 点选图片后自动抓取并填入名称、品牌、香调家族、香调、浓度、容量、发布年份与简介
- 产品页抓取失败时，会从搜索结果标题/描述继续补全品牌、浓度、容量与年份
- 自动填充完成后会在选图按钮下方提示实际填入的字段
- 仅自动补空字段，不覆盖用户已经填写的内容
- 清空全部香气档案（二次确认）
- 所有记录与图片保存在本机；只有图片搜索会访问 Bing 图片结果，不上传档案或图片
- 图片搜索需要 `INTERNET` 权限；相册选图使用 Android Photo Picker，不申请存储权限
- 为满足严格相关性，找不到可信结果时会显示空结果，而不是退回无关图片
- 图片仅复制到应用私有目录；删除、更换或清空记录时同步清理文件

## 构建

```bash
# 直接构建当前版本
bash ./gradlew :app:assembleRelease

# 自动发版：versionCode +1，versionName 补丁号 +1
bash scripts/release.sh

# 指定语义版本变化
bash scripts/release.sh minor
bash scripts/release.sh major

# 重新打包当前版本，不递增
bash scripts/release.sh --no-bump
```

发版脚本会：

1. 读取并递增 `version.properties`（Android 要求 `versionCode` 严格递增）。
2. 调用 Gradle 构建签名 release APK。
3. 用 `apksigner` 校验 v2/v3 签名。
4. 用 `aapt2` 校验包名、`versionCode`、`versionName`。
5. 把 APK、SHA-256 和 `latest.txt` 放到 `/sdcard/Download/DSH-Go/XiangU/`。

版本规范：`versionName` 使用 `major.minor.patch` 语义版本；`versionCode` 为单调递增整数。每次更新至少递增补丁号与 `versionCode`。

## 签名

签名配置在 `signing/keystore.properties`，密钥在 `signing/xiangu-release.jks`，别名 `xiangu`，RSA 4096，证书有效期至 2056 年。

> 后续更新必须使用同一把密钥签名，否则 Android 会拒绝覆盖安装。请把 `signing/` 整个目录备份到安全位置；密钥或密码丢失后无法找回。

签名证书 SHA-256：

```
4F:D3:BA:F5:34:8A:1C:DB:AD:DC:57:07:E8:C7:A5:67:9C:33:D6:00:83:1C:4B:57:85:E9:0F:34:44:DA:3F:2F
```

## 技术栈

- Kotlin 2.4.21 / AGP 9.5.3 / Gradle 9.9.3
- Jetpack Compose 1.13.0（仅 foundation / ui / animation，无 Material 组件）
- `io.github.kyant0:backdrop:2.0.2` 与 `io.github.kyant0:shapes:1.2.1`（Apache-2.0）
- 无网络权限、无第三方统计、无后台服务

按需求本次只做签名与包信息校验，未运行自动化 UI 测试。

## 开源许可

本项目**源代码**采用 [PolyForm Noncommercial License 1.0.0](LICENSE)（该许可属于「源码可用」许可，并非 OSI 定义的开源许可）：

- 可以自由学习、研究、修改、二次开发和再分发；
- **仅限非商业用途**；任何商业使用都必须事先取得作者的书面许可；
- 再分发或发布修改版本时，须保留本许可证及原有的版权与署名声明。

如需商业授权，请联系作者：tourisain <tourisain@163.com>。

Copyright © 2026 tourisain

注意：

- 本仓库不包含发布签名密钥（`*.jks`、`keystore.properties`、`local.properties`）与构建产物，自行构建请使用自己的签名配置。
- 第三方组件、字体、素材仍遵循其原有许可证，详见正文中的第三方声明 / 许可与署名或仓库内的许可文件。
- 特别注意：`third_party/p7zip/` 以及由它构建的 `app/src/main/jniLibs/libp7zip.so` 等属于第三方代码，遵循 GNU LGPL 2.1 / GPL 2.0 及 unRAR 许可限制，**不受本项目的非商业许可覆盖**；再分发时须同时遵守其原有许可并提供对应源码。

