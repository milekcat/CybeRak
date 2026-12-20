#include <jni.h>
#include <cmath>
#include <cstdint>
#include <vector>

extern "C" {

// Shannon entropy (0.0 .. 8.0 bits/byte) for binary/APK/forensics inspection
JNIEXPORT jdouble JNICALL
Java_com_rakovar_cyberos_nativebridge_RakovarNativeBridge_computeEntropy(
    JNIEnv* env, jobject /* thiz */, jbyteArray data) {
    jsize len = env->GetArrayLength(data);
    if (len <= 0) return 0.0;
    jbyte* bytes = env->GetByteArrayElements(data, nullptr);
    uint64_t freq[256] = {0};
    for (jsize i = 0; i < len; ++i) {
        freq[static_cast<uint8_t>(bytes[i])]++;
    }
    env->ReleaseByteArrayElements(data, bytes, JNI_ABORT);
    double entropy = 0.0;
    double total = static_cast<double>(len);
    for (int i = 0; i < 256; ++i) {
        if (freq[i] > 0) {
            double p = static_cast<double>(freq[i]) / total;
            entropy -= p * std::log2(p);
        }
    }
    return entropy;
}

// RFC 1071 IPv4 header checksum
JNIEXPORT jint JNICALL
Java_com_rakovar_cyberos_nativebridge_RakovarNativeBridge_ipv4Checksum(
    JNIEnv* env, jobject /* thiz */, jbyteArray header, jint length) {
    jbyte* buf = env->GetByteArrayElements(header, nullptr);
    uint32_t sum = 0;
    for (int i = 0; i + 1 < length; i += 2) {
        uint16_t word = (static_cast<uint8_t>(buf[i]) << 8) | static_cast<uint8_t>(buf[i + 1]);
        sum += word;
    }
    if (length & 1) {
        sum += static_cast<uint8_t>(buf[length - 1]) << 8;
    }
    while (sum >> 16) {
        sum = (sum & 0xFFFF) + (sum >> 16);
    }
    env->ReleaseByteArrayElements(header, buf, JNI_ABORT);
    return static_cast<jint>((~sum) & 0xFFFF);
}

} // extern "C"
