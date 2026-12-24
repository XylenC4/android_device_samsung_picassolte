#!/usr/bin/env -S PYTHONPATH=../../../tools/extract-utils python3
#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

from extract_utils.fixups_lib import (
    lib_fixups,
    lib_fixups_user_type,
)
from extract_utils.fixups_blob import (
    blob_fixup,
    blob_fixups_user_type,
)
from extract_utils.main import (
    ExtractUtils,
    ExtractUtilsModule,
)

namespace_imports = [
]

lib_fixups: lib_fixups_user_type = {
    **lib_fixups,
}

blob_fixups: blob_fixups_user_type = {
    ('vendor/lib/libarcsoft_nighthawk.so', 'vendor/lib/libarcsoft_selfie_camera_lite.so'): blob_fixup()
        .remove_needed('libandroid.so'),
    'vendor/lib/libvdis.so': blob_fixup()
        .replace_needed('libandroid.so', 'libsensorndkbridge.so'),
    'vendor/bin/thermal-engine': blob_fixup()
        .regex_replace('/system/etc', '/vendor/etc'),
    'vendor/lib/hw/camera.vendor.msm8974.so': blob_fixup()
        .add_needed('libshim_camera.so')
        .add_needed('libshim_sdk22.so')
        .remove_needed('libcamera_client.so'),
    'vendor/lib/libperipheral_client.so': blob_fixup()
        .add_needed('libshim_binder.so'),
    'vendor/bin/mm-qcamera-daemon': blob_fixup()
        .add_needed('libshim_sdk22.so'),
    'vendor/lib/libmmcamera2_sensor_modules.so': blob_fixup()
        .regex_replace('system/etc', 'vendor/etc')
        .regex_replace('/system/lib', '/vendor/lib'),
    'vendor/lib/libril-qc-qmi-1.so': blob_fixup()
        .replace_needed('libmedia.so', 'libshim_qcril.so')
        .replace_needed('libril.so', 'libril_samsung.so'),
    'vendor/lib/libril-qcril-hook-oem.so': blob_fixup()
        .replace_needed('libril.so', 'libril_samsung.so'),
}  # fmt: skip

module = ExtractUtilsModule(
    'picassolte',
    'samsung',
    blob_fixups=blob_fixups,
    lib_fixups=lib_fixups,
    namespace_imports=namespace_imports,
    check_elf=False,
)

if __name__ == '__main__':
    utils = ExtractUtils.device(module)
    utils.run()
