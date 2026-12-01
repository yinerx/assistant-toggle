# 助理切换

给小米手机切换「长按电源键」唤起的数字助理的小工具。

会检测已安装、并且能设为系统默认助理的应用，目前支持 Gemini、Grok Bot、ChatGPT、小爱同学，以及 Claude、Perplexity、Copilot、Alexa、Muse。没有安装的，或装了但不能设为默认助理的，都不会出现在列表里。新安装且可用的助理会排在列表末尾，保存后才会进入你的自定义顺序。

本应用需要自行安装（sideload），没有上架应用商店。

## 用法

1. 先打开并激活 [Shizuku](https://shizuku.rikka.app/)。重启手机后，需要重新激活 Shizuku。
2. 安装并打开「助理切换」，按提示授权 Shizuku。
3. 按住列表右侧手柄，把更优先的助理拖到最上面，点「保存」。保存后会立刻把最上面的助理设为当前长按电源键唤起的助理。不想保存时点「还原」，会回到上次保存的顺序。
4. 把「长按电源」磁贴加到控制中心：从屏幕顶部下拉打开控制中心，点编辑（铅笔），找到「长按电源」拖上去。点一下磁贴就会按保存的顺序轮换，没安装的会自动跳过。

未保存的拖动不会影响当前助理，也不会影响磁贴轮换。当前正在使用的助理只显示在页面标题「当前长按电源键 - …」里。

## 原理

- Gemini、Grok Bot、ChatGPT 等：把系统默认数字助理（`android.app.role.ASSISTANT`）交给对应 App，并把小米设置项 `long_press_power_key` 设为 `launch_google_search`。
- 小爱同学：把 `long_press_power_key` 设为 `launch_voice_assistant`。

改系统设置和默认助理角色都需要 shell 权限，所以切换必须用 Shizuku。已经用 adb 授过 `WRITE_SECURE_SETTINGS`，也写不了这个小米私有键。系统更新，或在系统设置里改过长按电源键，可能会把设置改回去，再切换一次即可。

## 从源码构建

需要 JDK 21 和 Android SDK。

```bash
# 可选：配置签名。先把 keystore 放到项目里的对应路径，再复制示例文件并填写密码。
# gradle.properties-local 已被 gitignore，不要提交。
cp gradle.properties-local.example gradle.properties-local

export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleRelease
```

产物在 `app/build/outputs/apk/release/`。没有配置签名文件和密码时，Release 包会是未签名的。签名密码请放在 `gradle.properties-local` 或环境变量 `ASSISTANT_TOGGLE_STORE_PASSWORD`、`ASSISTANT_TOGGLE_KEY_PASSWORD` 里，不要写进源码。
