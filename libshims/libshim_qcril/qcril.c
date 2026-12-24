/*
 * Copyright (C) 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 *
 * libril-qc-qmi-1.so (picassolte, 18.1 blob) links libmedia.so only for three
 * AudioSystem calls used by voice-call audio. libmedia.so cannot be loaded from
 * the vendor namespace, so it is replaced by this shim (see blob_fixup).
 */

/* android::String8::String8() from libutils */
void _ZN7android7String8C1Ev(void *self);

/* String8 AudioSystem::getParameters(audio_io_handle_t, const String8&)
 * (returned by value: the caller passes the result address first) */
void _ZN7android11AudioSystem13getParametersEiRKNS_7String8E(void *ret, int io,
                                                            const void *keys) {
    (void)io;
    (void)keys;
    _ZN7android7String8C1Ev(ret);
}

/* status_t AudioSystem::setParameters(audio_io_handle_t, const String8&) */
int _ZN7android11AudioSystem13setParametersEiRKNS_7String8E(int io, const void *kv) {
    (void)io;
    (void)kv;
    return 0;
}

/* void AudioSystem::setErrorCallback(audio_error_callback) */
void _ZN7android11AudioSystem16setErrorCallbackEPFviE(void (*cb)(int)) {
    (void)cb;
}
