# LineageOS 23.2 (Android 16) for the Samsung Galaxy Tab Pro 10.1 LTE

> ⚠️ **Branch `lineage-24.0`: NOT TESTED.** This is an unfinished LineageOS 24.0 (Android 17)
> port that has never been compiled or booted. It boots SELinux permissive for bring-up.
> For a working build use the `main` branch (LineageOS 23.2). See
> [patches-24.0/README.md](patches-24.0/README.md) for the platform patch set and how to apply it.

Unofficial device tree for the **Samsung Galaxy Tab Pro 10.1 LTE (SM-T525,
codename `picassolte`, Qualcomm MSM8974, 32-bit)**.

> This is an unofficial, community build. It is not affiliated with, endorsed
> by or supported by the LineageOS Project, Samsung or Google. "LineageOS",
> "Samsung", "Galaxy" and "Android" are trademarks of their respective owners
> and are used here only to describe the software and the device.
> Use at your own risk; flashing can brick your device and wipe your data.

## Status

Working: display, touch, Wi-Fi (2.4 and 5 GHz; reconnects to saved networks
with the screen off), Bluetooth, LTE data, SMS,
front and rear camera, video recording, audio and volume, vibration, sensors
(accelerometer, gyroscope, compass, light, grip), GPS, zram,
SELinux enforcing, low battery power-off (BatteryGuard, see below).

Not tested: voice calls, IR blaster, NFC, MHL/HDMI.

Limitations:

- No usable recovery. A LineageOS recovery does not fit the 13.6 MB recovery
  partition, and TWRP 3.3.1 hangs once Android 16 has used the data
  partition (see "Recovery notes").
- GApps are not part of the build and have to be installed separately (see
  "Flash").

## Repositories

| Path | Repository | Branch |
|---|---|---|
| `device/samsung/picassolte` | this repository | `main` (daily), `dev` (debug) |
| `device/samsung/msm8974-common` | [XylenC4/android_device_samsung_msm8974-common](https://github.com/XylenC4/android_device_samsung_msm8974-common) | `picassolte-23.2` |
| `kernel/samsung/msm8974` | [XylenC4/android_kernel_samsung_msm8974](https://github.com/XylenC4/android_kernel_samsung_msm8974) | `picasso` |
| `vendor/samsung` | [SpinStudios77/proprietary_vendor_samsung](https://github.com/SpinStudios77/proprietary_vendor_samsung) + `extract-files.py` (below) | `lineage-23.2` |

Everything else comes from LineageOS 23.2 and SpinStudios77's 32-bit
LineageOS 23.2 repositories, see `local_manifests/picassolte.xml`.

Branches of this repository:

- `main`: daily build. SELinux enforcing, adb needs the usual RSA
  authorization. Needs the kernel with `CONFIG_TMPFS_XATTR=y` (kernel branch
  `picasso`), because `/metadata` is a tmpfs on this device.
- `dev`: bring-up/debug. Same policy, but SELinux permissive
  (`androidboot.selinux=permissive`); build it with `WITH_ADB_INSECURE=true`
  for adb without authorization.

## Build

    repo init -u https://github.com/LineageOS/android.git -b lineage-23.2 --git-lfs
    mkdir -p .repo/local_manifests
    curl -o .repo/local_manifests/picassolte.xml \
        https://raw.githubusercontent.com/XylenC4/android_device_samsung_picassolte/main/local_manifests/picassolte.xml
    repo sync

### Proprietary files

The proprietary files (Samsung and Qualcomm binaries: RIL, camera, sensors,
GPU, firmware) are **not** included in these repositories, because they may
not be redistributed. Extract them yourself from Valera1978's LineageOS 18.1
build for picassolte (`lineage-18.1-20210509-UNOFFICIAL-picassolte.zip`),
either from the zip or from a tablet running it:

    cd device/samsung/picassolte
    ./extract-files.py /path/to/lineage-18.1-20210509-UNOFFICIAL-picassolte.zip
    # or, with the tablet running 18.1 and adb connected:
    ./extract-files.py

This creates `vendor/samsung/picassolte`. `proprietary-files.txt` lists every
file; `extract-files.py` contains the fixups applied to them.

### Compile

    export TARGET_PRODUCT=lineage_picassolte TARGET_RELEASE=bp4a TARGET_BUILD_VARIANT=userdebug
    source build/envsetup.sh
    m -j8 bootimage systemimage

`bacon` and `recoveryimage` do not fit the 13.6 MB recovery partition.

Sensors: `sensors.msm8974.so` is the multihal; it loads Samsung's
`sensors.vendor.msm8974.so` as configured in
`/vendor/etc/sensors/_hals.conf`.

## Flash (Heimdall, Download mode)

    simg2img system.img system.raw.img
    heimdall flash --BOOT boot.img --SYSTEM system.raw.img

Download mode: Home + Volume Down + Power, then Volume Up.

GApps (MindTheGapps 16.0.0 arm) are not part of the build. TWRP 3.3.1 does
not work after Android 16 has run (see below), so they were installed from
the running system with root adb, doing what the zip's update-binary does:
unzip `system/*`, `mount -o remount,rw /`, chmod 0755 dirs / 0644 files,
chown root:root, chcon `system_file`, generate `addon.d/30-gapps.sh`,
`cp -a ./* /system/`, remove `/system/system_ext/priv-app/Provision`.
Flashing the system image again removes them. Push big files over Wi-Fi
adb; some USB setups drop long transfers.

## Factory reset without recovery

`/data` is `formattable`: zero its start and Android formats it on boot.

    adb reboot download
    heimdall flash --USERDATA zero4m.img     # 4 MB of zeros

Do not `dd` the block device from the running system: the running kernel
can write the superblock back and /data then stays unmounted.

## Recovery notes

- TWRP 3.3.1 hangs on its splash screen once Android 16 has used the data
  partition. Get into Download mode, flash 4 MB of zeros to USERDATA
  (`heimdall flash --USERDATA zero4m.img`), then format data in TWRP.
- If the tablet keeps booting into recovery and the Download mode key combo
  (Home + Volume Down + Power) does not work, disconnect the battery
  connector inside the tablet briefly. After reconnecting it, the key combo
  boots into Download mode.

## Low battery power-off

Settings > Battery > "Low battery power-off" (German: "Bei niedrigem
Akkustand ausschalten"; BatteryGuard,
system_ext priv-app, off by default). When enabled, and the tablet is not
charging:

- at power-off level + 5-20 % (default +10 %) a full screen red warning
  ("Akku fast leer! Das Gerät schaltet sich bald aus. Bitte aufladen!") opens,
  also over the lock screen, with vibration and the notification sound; it
  shows again every 5 % lower and closes when a charger is connected;
- at the power-off level (5-30 %, default 15 %), or when the voltage stays
  below 3.40 V, it turns off. The condition must hold for 60 s, and the
  power-off never happens in the first 2 minutes after boot.

A deeply drained battery can leave the tablet stuck restarting in charging
mode (only disconnecting the touch ribbon cables let it charge again). This
battery sags to ~3.54 V at 45 % under load, so the voltage floor must stay
well below that.

Test: enable, `dumpsys battery unplug; dumpsys battery set level <n>`
(`dumpsys battery reset` afterwards). After a power-off the boot reason is
`shutdown,battery_guard_low_battery`.

Updating a system app in place (adb, no reflash): raise `versionCode` and
`rm -rf /data/system/package_cache/*` before rebooting, or the package
manager keeps the old manifest.

## Credits

This build stands on the work of many people. Thank you to:

- **The Android Open Source Project**, **CyanogenMod** and the
  **LineageOS Project** and all their contributors: the operating system and
  the original msm8974 / hlte device trees this tree derives from.
- **SpinStudios77**: the 32-bit LineageOS 23.2 (Android 16) port for
  msm8974, the `hlte` / `msm8974-common` device trees, the Android 16 kernel
  for msm8974 and the common vendor repository this build is based on.
- **Valera1978**: LineageOS 18.1 for the Galaxy Tab Pro (`picassolte`):
  the Tab Pro kernel support (`lineage-18.1_pro`), the Tab Pro device
  configuration (audio, Bluetooth, key layouts, sensors, camera, radio,
  thermal and media configs) and the proprietary file set extracted here.
- **WunderWungiel**: the msm8974 CAF audio and media HALs
  (`lineage-22.2-caf-msm8974`).
- **All authors in the kernel history**, among them the authors of kcal
  (savoca, Paul Reioux), doubletap2wake and blu_plug, and the Samsung and
  Qualcomm kernel developers.
- **MindTheGapps**, **TWRP** and **Heimdall** (Benjamin Dobell): the tools
  used to install and flash, which are not part of this repository.

Changes made for this port (Tab Pro device tree, SELinux policy, libril fixes
for Qualcomm qcril, kernel fixes, BatteryGuard, sensors, audio, Wi-Fi and
radio fixes) are listed in the git history of each repository. They were
developed with Claude (Anthropic) as co-author.

## License

The device tree is licensed under the **Apache License 2.0** (see `LICENSE`),
like the LineageOS and AOSP code it is based on. Files keep their original
copyright headers. The kernel is licensed under the **GNU GPL v2**. The
proprietary files that `extract-files.py` extracts are owned by Samsung,
Qualcomm and their suppliers and are not covered by these licenses.
