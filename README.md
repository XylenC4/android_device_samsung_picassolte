# LineageOS 23.2 for Samsung Galaxy Tab Pro 10.1 LTE (SM-T525, picassolte)

## Build

Put `local_manifests/picassolte.xml` into `.repo/local_manifests/`, sync, then:

    export TARGET_PRODUCT=lineage_picassolte TARGET_RELEASE=bp4a TARGET_BUILD_VARIANT=userdebug
    source build/envsetup.sh
    m -j8 bootimage systemimage

`bacon` and `recoveryimage` do not fit the 13.6 MB recovery partition; keep
TWRP 3.3.1 as recovery.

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
system_ext priv-app, off by default). When enabled, the tablet turns off if it
is not charging and the level drops to the chosen 5-30 % (default 10 %), or
the voltage stays below 3.55 V, confirmed over 60 s and not in the first
2 minutes after boot. A deeply drained battery can leave the tablet stuck
restarting in charging mode (only disconnecting the touch ribbon cables let
it charge again). Test: enable, `dumpsys battery unplug; dumpsys battery set
level <below limit>`; the boot reason is then `shutdown,battery_guard_low_battery`.
