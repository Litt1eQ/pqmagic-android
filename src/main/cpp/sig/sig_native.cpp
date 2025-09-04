#include "sig_native.h"
#include "../utils/jni_utils.h"
#include <vector>
#include <memory>

#define LOG_TAG "SigNative"

extern "C" {

JNIEXPORT jobject JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeGetSigInfo(JNIEnv* env, jclass clazz, jstring algorithmName) {
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return nullptr;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        
        // Get algorithm object
        PQMAGIC_SIG* sig = PQMAGIC_SIG_new(alg_name.c_str());
        if (sig == nullptr) {
            log_error(LOG_TAG, "Failed to create signature object for %s", alg_name.c_str());
            return nullptr;
        }
        
        // Create SigAlgorithmInfo object
        jclass infoClass = env->FindClass("com/littleq/pqmagic/SigProviderImpl$SigAlgorithmInfo");
        if (infoClass == nullptr) {
            log_error(LOG_TAG, "Failed to find SigAlgorithmInfo class");
            PQMAGIC_SIG_free(sig);
            return nullptr;
        }
        
        jmethodID constructor = env->GetMethodID(infoClass, "<init>", 
                                               "(Ljava/lang/String;Ljava/lang/String;IZZZIIIIZ)V");
        if (constructor == nullptr) {
            log_error(LOG_TAG, "Failed to find SigAlgorithmInfo constructor");
            PQMAGIC_SIG_free(sig);
            return nullptr;
        }
        
        jstring name = string_to_jstring(env, sig->method_name);
        jstring version = string_to_jstring(env, sig->alg_version ? sig->alg_version : "unknown");
        
        jobject result = env->NewObject(infoClass, constructor,
                                       name, version,
                                       static_cast<jint>(sig->claimed_nist_level),
                                       static_cast<jboolean>(sig->euf_cma),
                                       static_cast<jboolean>(sig->suf_cma),
                                       static_cast<jboolean>(sig->sig_with_ctx_support),
                                       static_cast<jint>(sig->length_public_key),
                                       static_cast<jint>(sig->length_secret_key),
                                       static_cast<jint>(sig->length_signature),
                                       static_cast<jint>(255), // max context length - using default
                                       static_cast<jboolean>(true)); // pre-hash safe - using default true
        
        env->DeleteLocalRef(name);
        env->DeleteLocalRef(version);
        PQMAGIC_SIG_free(sig);
        
        return result;
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return nullptr;
    }
}

JNIEXPORT jobjectArray JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeSigGenerateKeyPair(JNIEnv* env, jclass clazz, jstring algorithmName) {
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return nullptr;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        
        // Get algorithm object
        PQMAGIC_SIG* sig = PQMAGIC_SIG_new(alg_name.c_str());
        if (sig == nullptr) {
            log_error(LOG_TAG, "Failed to create signature object for %s", alg_name.c_str());
            return nullptr;
        }
        
        // Allocate memory for keys
        std::vector<uint8_t> public_key(sig->length_public_key);
        std::vector<uint8_t> secret_key(sig->length_secret_key);
        
        // Generate key pair
        PQMAGIC_STATUS status = PQMAGIC_SIG_keypair(sig, public_key.data(), secret_key.data());
        
        if (status != PQMAGIC_SUCCESS) {
            log_error(LOG_TAG, "Key generation failed for %s: %d", alg_name.c_str(), status);
            PQMAGIC_SIG_free(sig);
            return nullptr;
        }
        
        PQMAGIC_SIG_free(sig);
        
        // Create result array
        std::vector<std::vector<uint8_t>> result_data = {public_key, secret_key};
        return create_2d_bytearray(env, result_data);
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return nullptr;
    }
}

JNIEXPORT jbyteArray JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeSigSign(JNIEnv* env, jclass clazz, 
                                                       jstring algorithmName, jbyteArray message, jbyteArray privateKey) {
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return nullptr;
    }
    
    if (message == nullptr) {
        throw_pqmagic_exception(env, "Message cannot be null");
        return nullptr;
    }
    
    if (privateKey == nullptr) {
        throw_pqmagic_exception(env, "Private key cannot be null");
        return nullptr;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        std::vector<uint8_t> msg = jbytearray_to_vector(env, message);
        std::vector<uint8_t> sec_key = jbytearray_to_vector(env, privateKey);
        
        // Get algorithm object
        PQMAGIC_SIG* sig = PQMAGIC_SIG_new(alg_name.c_str());
        if (sig == nullptr) {
            log_error(LOG_TAG, "Failed to create signature object for %s", alg_name.c_str());
            return nullptr;
        }
        
        // Allocate memory for signature
        std::vector<uint8_t> signature(sig->length_signature);
        size_t sig_len = signature.size();
        
        // Sign the message
        PQMAGIC_STATUS status = PQMAGIC_SIG_sign(sig, signature.data(), &sig_len,
                                                msg.data(), msg.size(), sec_key.data());
        
        if (status != PQMAGIC_SUCCESS) {
            log_error(LOG_TAG, "Signing failed for %s: %d", alg_name.c_str(), status);
            PQMAGIC_SIG_free(sig);
            return nullptr;
        }
        
        PQMAGIC_SIG_free(sig);
        
        // Resize signature to actual length
        signature.resize(sig_len);
        
        return create_jbytearray(env, signature.data(), signature.size());
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return nullptr;
    }
}

JNIEXPORT jbyteArray JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeSigSignWithContext(JNIEnv* env, jclass clazz, 
                                                                  jstring algorithmName, jbyteArray message, 
                                                                  jbyteArray context, jbyteArray privateKey) {
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return nullptr;
    }
    
    if (message == nullptr) {
        throw_pqmagic_exception(env, "Message cannot be null");
        return nullptr;
    }
    
    if (context == nullptr) {
        throw_pqmagic_exception(env, "Context cannot be null");
        return nullptr;
    }
    
    if (privateKey == nullptr) {
        throw_pqmagic_exception(env, "Private key cannot be null");
        return nullptr;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        std::vector<uint8_t> msg = jbytearray_to_vector(env, message);
        std::vector<uint8_t> ctx = jbytearray_to_vector(env, context);
        std::vector<uint8_t> sec_key = jbytearray_to_vector(env, privateKey);
        
        // Get algorithm object
        PQMAGIC_SIG* sig = PQMAGIC_SIG_new(alg_name.c_str());
        if (sig == nullptr) {
            log_error(LOG_TAG, "Failed to create signature object for %s", alg_name.c_str());
            return nullptr;
        }
        
        // Check if algorithm supports context
        if (!sig->sig_with_ctx_support) {
            PQMAGIC_SIG_free(sig);
            throw_pqmagic_exception(env, "Algorithm does not support context");
            return nullptr;
        }
        
        // Allocate memory for signature
        std::vector<uint8_t> signature(sig->length_signature);
        size_t sig_len = signature.size();
        
        // Sign the message with context
        PQMAGIC_STATUS status = PQMAGIC_SIG_sign_with_ctx_str(sig, signature.data(), &sig_len,
                                                             msg.data(), msg.size(),
                                                             ctx.data(), ctx.size(),
                                                             sec_key.data());
        
        if (status != PQMAGIC_SUCCESS) {
            log_error(LOG_TAG, "Signing with context failed for %s: %d", alg_name.c_str(), status);
            PQMAGIC_SIG_free(sig);
            return nullptr;
        }
        
        PQMAGIC_SIG_free(sig);
        
        // Resize signature to actual length
        signature.resize(sig_len);
        
        return create_jbytearray(env, signature.data(), signature.size());
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return nullptr;
    }
}

JNIEXPORT jboolean JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeSigVerify(JNIEnv* env, jclass clazz, 
                                                         jstring algorithmName, jbyteArray message,
                                                         jbyteArray signature, jbyteArray publicKey) {
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return JNI_FALSE;
    }
    
    if (message == nullptr) {
        throw_pqmagic_exception(env, "Message cannot be null");
        return JNI_FALSE;
    }
    
    if (signature == nullptr) {
        throw_pqmagic_exception(env, "Signature cannot be null");
        return JNI_FALSE;
    }
    
    if (publicKey == nullptr) {
        throw_pqmagic_exception(env, "Public key cannot be null");
        return JNI_FALSE;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        std::vector<uint8_t> msg = jbytearray_to_vector(env, message);
        std::vector<uint8_t> sig_bytes = jbytearray_to_vector(env, signature);
        std::vector<uint8_t> pub_key = jbytearray_to_vector(env, publicKey);
        
        // Get algorithm object
        PQMAGIC_SIG* sig = PQMAGIC_SIG_new(alg_name.c_str());
        if (sig == nullptr) {
            log_error(LOG_TAG, "Failed to create signature object for %s", alg_name.c_str());
            return JNI_FALSE;
        }
        
        // Verify the signature
        PQMAGIC_STATUS status = PQMAGIC_SIG_verify(sig, msg.data(), msg.size(),
                                                  sig_bytes.data(), sig_bytes.size(),
                                                  pub_key.data());
        
        PQMAGIC_SIG_free(sig);
        
        return (status == PQMAGIC_SUCCESS) ? JNI_TRUE : JNI_FALSE;
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return JNI_FALSE;
    }
}

JNIEXPORT jboolean JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeSigVerifyWithContext(JNIEnv* env, jclass clazz, 
                                                                    jstring algorithmName, jbyteArray message,
                                                                    jbyteArray signature, jbyteArray context, jbyteArray publicKey) {
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return JNI_FALSE;
    }
    
    if (message == nullptr) {
        throw_pqmagic_exception(env, "Message cannot be null");
        return JNI_FALSE;
    }
    
    if (signature == nullptr) {
        throw_pqmagic_exception(env, "Signature cannot be null");
        return JNI_FALSE;
    }
    
    if (context == nullptr) {
        throw_pqmagic_exception(env, "Context cannot be null");
        return JNI_FALSE;
    }
    
    if (publicKey == nullptr) {
        throw_pqmagic_exception(env, "Public key cannot be null");
        return JNI_FALSE;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        std::vector<uint8_t> msg = jbytearray_to_vector(env, message);
        std::vector<uint8_t> sig_bytes = jbytearray_to_vector(env, signature);
        std::vector<uint8_t> ctx = jbytearray_to_vector(env, context);
        std::vector<uint8_t> pub_key = jbytearray_to_vector(env, publicKey);
        
        // Get algorithm object
        PQMAGIC_SIG* sig = PQMAGIC_SIG_new(alg_name.c_str());
        if (sig == nullptr) {
            log_error(LOG_TAG, "Failed to create signature object for %s", alg_name.c_str());
            return JNI_FALSE;
        }
        
        // Verify the signature with context
        PQMAGIC_STATUS status = PQMAGIC_SIG_verify_with_ctx_str(sig, msg.data(), msg.size(),
                                                               sig_bytes.data(), sig_bytes.size(),
                                                               ctx.data(), ctx.size(),
                                                               pub_key.data());
        
        PQMAGIC_SIG_free(sig);
        
        return (status == PQMAGIC_SUCCESS) ? JNI_TRUE : JNI_FALSE;
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return JNI_FALSE;
    }
}

JNIEXPORT jboolean JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeSigSupportsContext(JNIEnv* env, jclass clazz, jstring algorithmName) {
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return JNI_FALSE;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        
        return PQMAGIC_SIG_supports_ctx_str(alg_name.c_str()) ? JNI_TRUE : JNI_FALSE;
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return JNI_FALSE;
    }
}

} // extern "C"