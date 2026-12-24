# LineageOS 23.2 for Samsung Galaxy Tab Pro 10.1 LTE (SM-T525, picassolte)

## Build

Put `local_manifests/picassolte.xml` into `.repo/local_manifests/`, sync, then:

    export TARGET_PRODUCT=lineage_picassolte TARGET_RELEASE=bp4a TARGET_BUILD_VARIANT=userdebug
    source build/envsetup.sh
    m -j8 bootimage systemimage

`bacon` and `recoveryimage` do not fit the 13.6 MB recovery partition; keep
TWRP 3.3.1 as recovery.

Branches:

- `main`: daily build. SELinux enforcing, adb needs the usual RSA
  authorization. Needs the kernel with `CONFIG_TMPFS_XATTR=y` (kernel branch
  `picasso`), because `/metadata` is a tmpfs on this device.
- `dev`: bring-up/debug. Same policy, but SELinux permissive
  (`androidboot.selinux=permissive`); build it with `WITH_ADB_INSECURE=true`
  for adb without authorization.

Known issue: the sensors (accelerometer, gyro, compass, light) are probed by
the kernel, but the Samsung `sensors.msm8974.so` blob reports no sensors to
Android 16, so there is no auto-rotation.

## Flash (Heimdall, Download mode)

    simg2img system.img system.raw.img
    heimdall flash --BOOT boot.img --SYSTEM system.raw.img

GApps (MindTheGapps 16.0.0 arm) are not part of the build. TWRP 3.3.1 does
not work after Android 16 has run (see below), so they were installed from
the running system with root adb, doing what the zip's update-binary does:
unzip `system/*`, `mount -o remount,rw /`, chmod 0755 dirs / 0644 files,
chown root:root, chcon `system_file`, generate `addon.d/30-gapps.sh`,
`cp -a ./* /system/`, remove `/system/system_ext/priv-app/Provision`.
Push big files over WiFi adb; USB passthrough to the build VM drops on long
transfers.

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

Settings > Battery > "Bei niedrigem Akkustand ausschalten" (BatteryGuard,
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
