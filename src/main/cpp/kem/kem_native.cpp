#include "kem_native.h"
#include "../utils/jni_utils.h"
#include <vector>
#include <memory>

#define LOG_TAG "KemNative"

extern "C" {

JNIEXPORT jobject JNICALL
Java_com_littleq_pqmagic_KemProviderImpl_nativeGetKemInfo(JNIEnv* env, jclass clazz, jstring algorithmName) {
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return nullptr;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        
        // Get algorithm object
        PQMAGIC_KEM* kem = PQMAGIC_KEM_new(alg_name.c_str());
        if (kem == nullptr) {
            log_error(LOG_TAG, "Failed to create KEM object for %s", alg_name.c_str());
            return nullptr;
        }
        
        // Create KemAlgorithmInfo object
        jclass infoClass = env->FindClass("com/littleq/pqmagic/KemProviderImpl$KemAlgorithmInfo");
        if (infoClass == nullptr) {
            log_error(LOG_TAG, "Failed to find KemAlgorithmInfo class");
            PQMAGIC_KEM_free(kem);
            return nullptr;
        }
        
        jmethodID constructor = env->GetMethodID(infoClass, "<init>", 
                                               "(Ljava/lang/String;Ljava/lang/String;IZIIII)V");
        if (constructor == nullptr) {
            log_error(LOG_TAG, "Failed to find KemAlgorithmInfo constructor");
            PQMAGIC_KEM_free(kem);
            return nullptr;
        }
        
        jstring name = string_to_jstring(env, kem->method_name);
        jstring version = string_to_jstring(env, kem->alg_version ? kem->alg_version : "unknown");
        
        jobject result = env->NewObject(infoClass, constructor,
                                       name, version,
                                       static_cast<jint>(kem->claimed_nist_level),
                                       static_cast<jboolean>(kem->ind_cca),
                                       static_cast<jint>(kem->length_public_key),
                                       static_cast<jint>(kem->length_secret_key),
                                       static_cast<jint>(kem->length_ciphertext),
                                       static_cast<jint>(kem->length_shared_secret));
        
        env->DeleteLocalRef(name);
        env->DeleteLocalRef(version);
        PQMAGIC_KEM_free(kem);
        
        return result;
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return nullptr;
    }
}

JNIEXPORT jobjectArray JNICALL
Java_com_littleq_pqmagic_KemProviderImpl_nativeKemGenerateKeyPair(JNIEnv* env, jclass clazz, jstring algorithmName) {
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return nullptr;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        
        // Get algorithm object
        PQMAGIC_KEM* kem = PQMAGIC_KEM_new(alg_name.c_str());
        if (kem == nullptr) {
            log_error(LOG_TAG, "Failed to create KEM object for %s", alg_name.c_str());
            return nullptr;
        }
        
        // Allocate memory for keys
        std::vector<uint8_t> public_key(kem->length_public_key);
        std::vector<uint8_t> secret_key(kem->length_secret_key);
        
        // Generate key pair
        PQMAGIC_STATUS status = PQMAGIC_KEM_keypair(kem, public_key.data(), secret_key.data());
        
        if (status != PQMAGIC_SUCCESS) {
            log_error(LOG_TAG, "Key generation failed for %s: %d", alg_name.c_str(), status);
            PQMAGIC_KEM_free(kem);
            return nullptr;
        }
        
        PQMAGIC_KEM_free(kem);
        
        // Create result array
        std::vector<std::vector<uint8_t>> result_data = {public_key, secret_key};
        return create_2d_bytearray(env, result_data);
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return nullptr;
    }
}

JNIEXPORT jobjectArray JNICALL
Java_com_littleq_pqmagic_KemProviderImpl_nativeKemEncapsulate(JNIEnv* env, jclass clazz, 
                                                             jstring algorithmName, jbyteArray publicKey) {
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return nullptr;
    }
    
    if (publicKey == nullptr) {
        throw_pqmagic_exception(env, "Public key cannot be null");
        return nullptr;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        std::vector<uint8_t> pub_key = jbytearray_to_vector(env, publicKey);
        
        // Get algorithm object
        PQMAGIC_KEM* kem = PQMAGIC_KEM_new(alg_name.c_str());
        if (kem == nullptr) {
            log_error(LOG_TAG, "Failed to create KEM object for %s", alg_name.c_str());
            return nullptr;
        }
        
        // Allocate memory for ciphertext and shared secret
        std::vector<uint8_t> ciphertext(kem->length_ciphertext);
        std::vector<uint8_t> shared_secret(kem->length_shared_secret);
        
        // Perform encapsulation
        PQMAGIC_STATUS status = PQMAGIC_KEM_encaps(kem, ciphertext.data(), shared_secret.data(), pub_key.data());
        
        if (status != PQMAGIC_SUCCESS) {
            log_error(LOG_TAG, "Encapsulation failed for %s: %d", alg_name.c_str(), status);
            PQMAGIC_KEM_free(kem);
            return nullptr;
        }
        
        PQMAGIC_KEM_free(kem);
        
        // Create result array
        std::vector<std::vector<uint8_t>> result_data = {ciphertext, shared_secret};
        return create_2d_bytearray(env, result_data);
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return nullptr;
    }
}

JNIEXPORT jbyteArray JNICALL
Java_com_littleq_pqmagic_KemProviderImpl_nativeKemDecapsulate(JNIEnv* env, jclass clazz, 
                                                             jstring algorithmName, jbyteArray ciphertext, jbyteArray privateKey) {
    if (algorithmName == nullptr) {
        throw_pqmagic_exception(env, "Algorithm name cannot be null");
        return nullptr;
    }
    
    if (ciphertext == nullptr) {
        throw_pqmagic_exception(env, "Ciphertext cannot be null");
        return nullptr;
    }
    
    if (privateKey == nullptr) {
        throw_pqmagic_exception(env, "Private key cannot be null");
        return nullptr;
    }
    
    try {
        std::string alg_name = jstring_to_string(env, algorithmName);
        std::vector<uint8_t> ct = jbytearray_to_vector(env, ciphertext);
        std::vector<uint8_t> sec_key = jbytearray_to_vector(env, privateKey);
        
        // Get algorithm object
        PQMAGIC_KEM* kem = PQMAGIC_KEM_new(alg_name.c_str());
        if (kem == nullptr) {
            log_error(LOG_TAG, "Failed to create KEM object for %s", alg_name.c_str());
            return nullptr;
        }
        
        // Allocate memory for shared secret
        std::vector<uint8_t> shared_secret(kem->length_shared_secret);
        
        // Perform decapsulation
        PQMAGIC_STATUS status = PQMAGIC_KEM_decaps(kem, shared_secret.data(), ct.data(), sec_key.data());
        
        if (status != PQMAGIC_SUCCESS) {
            log_error(LOG_TAG, "Decapsulation failed for %s: %d", alg_name.c_str(), status);
            PQMAGIC_KEM_free(kem);
            return nullptr;
        }
        
        PQMAGIC_KEM_free(kem);
        
        return create_jbytearray(env, shared_secret.data(), shared_secret.size());
        
    } catch (const std::exception& e) {
        throw_pqmagic_exception(env, e.what());
        return nullptr;
    }
}

} // extern "C"