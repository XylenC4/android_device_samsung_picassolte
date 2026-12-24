# Copyright (C) 2026 The LineageOS Project
# SPDX-License-Identifier: Apache-2.0

$(call inherit-product, $(SRC_TARGET_DIR)/product/full_base_telephony.mk)
$(call inherit-product, vendor/lineage/config/common_full_tablet.mk)
$(call inherit-product, device/samsung/picassolte/device.mk)

PRODUCT_NAME := lineage_picassolte
PRODUCT_DEVICE := picassolte
PRODUCT_BRAND := samsung
PRODUCT_MANUFACTURER := samsung
PRODUCT_MODEL := SM-T525

PRODUCT_BUILD_PROP_OVERRIDES += \
    DeviceName=picassolte \
    DeviceProduct=picassoltexx
