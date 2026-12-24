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

GApps (MindTheGapps 16.0.0 arm) are not part of the build; sideload the zip
in TWRP after the system is flashed.

## Recovery notes

- TWRP 3.3.1 hangs on its splash screen once Android 16 has used the data
  partition. Get into Download mode, flash 4 MB of zeros to USERDATA
  (`heimdall flash --USERDATA zero4m.img`), then format data in TWRP.
- If the tablet keeps booting into recovery and the Download mode key combo
  (Home + Volume Down + Power) does not work, disconnect the battery
  connector inside the tablet briefly. After reconnecting it, the key combo
  boots into Download mode.
