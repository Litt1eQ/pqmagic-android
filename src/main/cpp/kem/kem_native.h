#ifndef KEM_NATIVE_H
#define KEM_NATIVE_H

#include <jni.h>
#include "pqmagic_wrapper.h"

#ifdef __cplusplus
extern "C" {
#endif

/**
 * Native KEM operations for PQMagic library.
 */

// KEM algorithm information
JNIEXPORT jobject JNICALL
Java_com_littleq_pqmagic_KemProviderImpl_nativeGetKemInfo(JNIEnv* env, jclass clazz, jstring algorithmName);

// KEM operations
JNIEXPORT jobjectArray JNICALL
Java_com_littleq_pqmagic_KemProviderImpl_nativeKemGenerateKeyPair(JNIEnv* env, jclass clazz, jstring algorithmName);

JNIEXPORT jobjectArray JNICALL
Java_com_littleq_pqmagic_KemProviderImpl_nativeKemEncapsulate(JNIEnv* env, jclass clazz, 
                                                             jstring algorithmName, jbyteArray publicKey);

JNIEXPORT jbyteArray JNICALL
Java_com_littleq_pqmagic_KemProviderImpl_nativeKemDecapsulate(JNIEnv* env, jclass clazz, 
                                                             jstring algorithmName, jbyteArray ciphertext, jbyteArray privateKey);

#ifdef __cplusplus
}
#endif

#endif // KEM_NATIVE_H