#include "pqmagic_core.h"
#include "../utils/jni_utils.h"
#include <vector>
#include <string>

#define LOG_TAG "PqMagicCore"

static bool initialized = false;

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeInitialize(JNIEnv* env, jclass clazz) {
    if (initialized) {
        log_info(LOG_TAG, "Library already initialized");
        return JNI_TRUE;
    }
    
    try {
        log_info(LOG_TAG, "Initializing PQMagic library");
        
        // Initialize the pqmagic wrapper library
        PQMAGIC_init();
        
        initialized = true;
        log_info(LOG_TAG, "PQMagic library initialized successfully");
        return JNI_TRUE;
        
    } catch (const std::exception& e) {
        log_error(LOG_TAG, "Exception during initialization: %s", e.what());
        return JNI_FALSE;
    } catch (...) {
        log_error(LOG_TAG, "Unknown exception during initialization");
        return JNI_FALSE;
    }
}

JNIEXPORT void JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeCleanup(JNIEnv* env, jclass clazz) {
    if (initialized) {
        log_info(LOG_TAG, "Cleaning up PQMagic library");
        PQMAGIC_cleanup();
        initialized = false;
    }
}

JNIEXPORT jstring JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeGetVersionInfo(JNIEnv* env, jclass clazz) {
    if (!initialized) {
        throw_pqmagic_exception(env, "Library not initialized");
        return nullptr;
    }
    
    try {
        const char* version = PQMAGIC_version();
        if (version == nullptr) {
            throw_pqmagic_exception(env, "Failed to get version information");
            return nullptr;
        }
        
        return string_to_jstring(env, std::string(version));
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return nullptr;
    }
}

JNIEXPORT jobjectArray JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeGetAvailableKemAlgorithms(JNIEnv* env, jclass clazz) {
    if (!initialized) {
        throw_pqmagic_exception(env, "Library not initialized");
        return nullptr;
    }
    
    try {
        std::vector<std::string> algorithms;
        
        // Get all KEM algorithms from pqmagic wrapper
        int count = PQMAGIC_KEM_alg_count();
        
        for (int i = 0; i < count; ++i) {
            const char* alg_name = PQMAGIC_KEM_alg_identifier(i);
            if (alg_name != nullptr) {
                algorithms.emplace_back(alg_name);
            }
        }
        
        return create_string_array(env, algorithms);
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return nullptr;
    }
}

JNIEXPORT jobjectArray JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeGetAvailableSignatureAlgorithms(JNIEnv* env, jclass clazz) {
    if (!initialized) {
        throw_pqmagic_exception(env, "Library not initialized");
        return nullptr;
    }
    
    try {
        std::vector<std::string> algorithms;
        
        // Get all signature algorithms from pqmagic wrapper
        int count = PQMAGIC_SIG_alg_count();
        
        for (int i = 0; i < count; ++i) {
            const char* alg_name = PQMAGIC_SIG_alg_identifier(i);
            if (alg_name != nullptr) {
                algorithms.emplace_back(alg_name);
            }
        }
        
        return create_string_array(env, algorithms);
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return nullptr;
    }
}

JNIEXPORT jboolean JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeIsKemAlgorithmEnabled(JNIEnv* env, jclass clazz, jstring algorithmName) {
    if (!initialized) {
        throw_pqmagic_exception(env, "Library not initialized");
        return JNI_FALSE;
    }
    
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return JNI_FALSE;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        
        int enabled = PQMAGIC_KEM_alg_is_enabled(alg_name.c_str());
        return enabled ? JNI_TRUE : JNI_FALSE;
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return JNI_FALSE;
    }
}

JNIEXPORT jboolean JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeIsSignatureAlgorithmEnabled(JNIEnv* env, jclass clazz, jstring algorithmName) {
    if (!initialized) {
        throw_pqmagic_exception(env, "Library not initialized");
        return JNI_FALSE;
    }
    
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return JNI_FALSE;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        
        int enabled = PQMAGIC_SIG_alg_is_enabled(alg_name.c_str());
        return enabled ? JNI_TRUE : JNI_FALSE;
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return JNI_FALSE;
    }
}

} // extern "C"