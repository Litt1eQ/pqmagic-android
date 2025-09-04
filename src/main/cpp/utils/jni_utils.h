#ifndef JNI_UTILS_H
#define JNI_UTILS_H

#include <jni.h>
#include <string>
#include <vector>
#include <cstdint>

/**
 * Utility functions for JNI operations.
 */

#ifdef __cplusplus

// String conversion utilities
std::string jstring_to_string(JNIEnv* env, jstring jstr);
jstring string_to_jstring(JNIEnv* env, const std::string& str);

// Byte array utilities
jbyteArray create_jbytearray(JNIEnv* env, const uint8_t* data, size_t length);
std::vector<uint8_t> jbytearray_to_vector(JNIEnv* env, jbyteArray jarray);

// String array utilities
jobjectArray create_string_array(JNIEnv* env, const std::vector<std::string>& strings);

// Object array utilities for 2D byte arrays
jobjectArray create_2d_bytearray(JNIEnv* env, const std::vector<std::vector<uint8_t>>& data);

extern "C" {
#endif

// Error handling
void throw_exception(JNIEnv* env, const char* exception_class, const char* message);
void throw_pqmagic_exception(JNIEnv* env, const char* message);

// Logging utilities
void log_info(const char* tag, const char* format, ...);
void log_error(const char* tag, const char* format, ...);

#ifdef __cplusplus
}
#endif

#endif // JNI_UTILS_H