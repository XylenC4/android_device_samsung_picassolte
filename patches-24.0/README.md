# picassolte LineageOS 24.0 patch set — NOT TESTED

> **Status: not tested.** This set has **never been compiled and never been booted.**
> It is a work-in-progress port. Use the `main` branch (LineageOS 23.2) for a working build.

These are the 32-bit / legacy-kernel (3.4) changes from SpinStudios77's
lineage-23.2 trees, ported onto LineageOS 24.0 (Android 17, `android-17.0.0_r1`),
plus a few fixes needed for picassolte. One directory per repository
(`/` in the path replaced by `_`).

## Use

```
repo init -u https://github.com/LineageOS/android.git -b lineage-24.0 --git-lfs
mkdir -p .repo/local_manifests
curl -o .repo/local_manifests/picassolte.xml \
  https://raw.githubusercontent.com/XylenC4/android_device_samsung_picassolte/lineage-24.0/local_manifests/picassolte-24.0.xml
repo sync
device/samsung/picassolte/patches-24.0/apply.sh
source build/envsetup.sh
lunch lineage_picassolte-cp2a-userdebug
m bootimage systemimage
```

## What is in it

- Applied unchanged where they still fit; otherwise rebased by hand:
  - system/core: SELinux policy version cap + xperms CIL stripping for pre-5.4 kernels,
    property overrides (ro.apex.updatable etc.), charger built-in health.
  - system/fs/fs_mgr (split out of system/core in Android 17): quota/projid off on legacy
    devices, ext4 repair retry.
  - Connectivity: NetBpfLoad legacy-kernel opt-in and interpreter fallback.
  - frameworks/base: camera2 legacy (HAL1) series, hwui ashmem fallback when memfd sealing
    is missing (the ashmem path was removed upstream and is restored here), slider haptics
    switch, WebView 32-bit fix.
  - frameworks/native: GLES RenderEngine restore + legacy backend, Adreno 3xx shader fixes,
    Samsung sensor/miscpower changes, ASTC→ETC2.
  - hardware/lineage/interfaces: vibrator amplitude control (CAP_ON_CALLBACK kept).
- Deliberately dropped:
  - system/core "Panic into recovery rather than bootloader" and
    "init: reboot to recovery on fatal errors" (panics go to Download mode so Heimdall can reflash).
  - GSI / other-vendor only changes (Kirin charger, AVB fallback, FDE flags, own OTA,
    MTK GED, FOD, SF backpressure / mode-change / power-on GSI fixes, dynamic shim libs,
    per-process vendor props).
  - Spin's software face unlock (needs FaceUnlock, tensorflow and yifan repos).
- Not ported yet (cosmetic): several SystemUI lock-screen/shade tweaks, Launcher3
  wallpaper/inset changes, Updater `config_hideRecoveryUpdate`, setupcompat, two Settings
  commits (three-finger screenshot switch, page compile).

## Known open points

- Never built: expect compile errors (Soong/API changes in Android 17).
- `debug.renderengine.backend` / HWC behaviour on Android 17 unverified.
- The device branch boots SELinux **permissive** for bring-up.
- `system/tools/mkbootimg` and `hardware/qcom-caf/wlan` still come from Spin's 23.2 branches.
