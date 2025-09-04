#include "jni_utils.h"
#include <android/log.h>
#include <cstdarg>

#define DEFAULT_TAG "PqMagicNative"

std::string jstring_to_string(JNIEnv* env, jstring jstr) {
    if (jstr == nullptr) {
        return "";
    }
    
    const char* chars = env->GetStringUTFChars(jstr, nullptr);
    std::string result(chars);
    env->ReleaseStringUTFChars(jstr, chars);
    return result;
}

jstring string_to_jstring(JNIEnv* env, const std::string& str) {
    return env->NewStringUTF(str.c_str());
}

jbyteArray create_jbytearray(JNIEnv* env, const uint8_t* data, size_t length) {
    if (data == nullptr || length == 0) {
        return nullptr;
    }
    
    jbyteArray result = env->NewByteArray(static_cast<jsize>(length));
    if (result != nullptr) {
        env->SetByteArrayRegion(result, 0, static_cast<jsize>(length), 
                               reinterpret_cast<const jbyte*>(data));
    }
    return result;
}

std::vector<uint8_t> jbytearray_to_vector(JNIEnv* env, jbyteArray jarray) {
    if (jarray == nullptr) {
        return {};
    }
    
    jsize length = env->GetArrayLength(jarray);
    jbyte* bytes = env->GetByteArrayElements(jarray, nullptr);
    
    std::vector<uint8_t> result(reinterpret_cast<uint8_t*>(bytes), 
                               reinterpret_cast<uint8_t*>(bytes) + length);
    
    env->ReleaseByteArrayElements(jarray, bytes, JNI_ABORT);
    return result;
}

jobjectArray create_string_array(JNIEnv* env, const std::vector<std::string>& strings) {
    jclass stringClass = env->FindClass("java/lang/String");
    if (stringClass == nullptr) {
        log_error(DEFAULT_TAG, "Failed to find String class");
        return nullptr;
    }
    
    jobjectArray result = env->NewObjectArray(static_cast<jsize>(strings.size()), 
                                             stringClass, nullptr);
    if (result == nullptr) {
        log_error(DEFAULT_TAG, "Failed to create string array");
        return nullptr;
    }
    
    for (size_t i = 0; i < strings.size(); ++i) {
        jstring jstr = string_to_jstring(env, strings[i]);
        if (jstr != nullptr) {
            env->SetObjectArrayElement(result, static_cast<jsize>(i), jstr);
            env->DeleteLocalRef(jstr);
        }
    }
    
    return result;
}

jobjectArray create_2d_bytearray(JNIEnv* env, const std::vector<std::vector<uint8_t>>& data) {
    if (data.empty()) {
        return nullptr;
    }
    
    jclass byteArrayClass = env->FindClass("[B");
    if (byteArrayClass == nullptr) {
        log_error(DEFAULT_TAG, "Failed to find byte array class");
        return nullptr;
    }
    
    jobjectArray result = env->NewObjectArray(static_cast<jsize>(data.size()), 
                                             byteArrayClass, nullptr);
    if (result == nullptr) {
        log_error(DEFAULT_TAG, "Failed to create 2D byte array");
        return nullptr;
    }
    
    for (size_t i = 0; i < data.size(); ++i) {
        jbyteArray jarray = create_jbytearray(env, data[i].data(), data[i].size());
        if (jarray != nullptr) {
            env->SetObjectArrayElement(result, static_cast<jsize>(i), jarray);
            env->DeleteLocalRef(jarray);
        }
    }
    
    return result;
}

void throw_exception(JNIEnv* env, const char* exception_class, const char* message) {
    jclass exceptionClass = env->FindClass(exception_class);
    if (exceptionClass != nullptr) {
        env->ThrowNew(exceptionClass, message);
    } else {
        log_error(DEFAULT_TAG, "Failed to find exception class: %s", exception_class);
        // Fallback to RuntimeException
        jclass runtimeExceptionClass = env->FindClass("java/lang/RuntimeException");
        if (runtimeExceptionClass != nullptr) {
            env->ThrowNew(runtimeExceptionClass, message);
        }
    }
}

void throw_pqmagic_exception(JNIEnv* env, const char* message) {
    throw_exception(env, "com/littleq/pqmagic/exception/PqMagicException", message);
}

void log_info(const char* tag, const char* format, ...) {
    va_list args;
    va_start(args, format);
    __android_log_vprint(ANDROID_LOG_INFO, tag ? tag : DEFAULT_TAG, format, args);
    va_end(args);
}

void log_error(const char* tag, const char* format, ...) {
    va_list args;
    va_start(args, format);
    __android_log_vprint(ANDROID_LOG_ERROR, tag ? tag : DEFAULT_TAG, format, args);
    va_end(args);
}