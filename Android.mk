LOCAL_PATH := $(call my-dir)

ifeq ($(TARGET_DEVICE),picassolte)
include $(call all-subdir-makefiles,$(LOCAL_PATH))
endif
