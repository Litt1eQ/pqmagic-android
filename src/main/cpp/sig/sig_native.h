#ifndef SIG_NATIVE_H
#define SIG_NATIVE_H

#include <jni.h>
#include "pqmagic_wrapper.h"

#ifdef __cplusplus
extern "C" {
#endif

/**
 * Native signature operations for PQMagic library.
 */

// Signature algorithm information
JNIEXPORT jobject JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeGetSigInfo(JNIEnv* env, jclass clazz, jstring algorithmName);

// Signature operations
JNIEXPORT jobjectArray JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeSigGenerateKeyPair(JNIEnv* env, jclass clazz, jstring algorithmName);

JNIEXPORT jbyteArray JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeSigSign(JNIEnv* env, jclass clazz, 
                                                       jstring algorithmName, jbyteArray message, jbyteArray privateKey);

JNIEXPORT jbyteArray JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeSigSignWithContext(JNIEnv* env, jclass clazz, 
                                                                  jstring algorithmName, jbyteArray message, 
                                                                  jbyteArray context, jbyteArray privateKey);

JNIEXPORT jboolean JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeSigVerify(JNIEnv* env, jclass clazz, 
                                                         jstring algorithmName, jbyteArray message,
                                                         jbyteArray signature, jbyteArray publicKey);

JNIEXPORT jboolean JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeSigVerifyWithContext(JNIEnv* env, jclass clazz, 
                                                                    jstring algorithmName, jbyteArray message,
                                                                    jbyteArray signature, jbyteArray context, jbyteArray publicKey);

JNIEXPORT jboolean JNICALL
Java_com_littleq_pqmagic_SigProviderImpl_nativeSigSupportsContext(JNIEnv* env, jclass clazz, jstring algorithmName);

#ifdef __cplusplus
}
#endif

#endif // SIG_NATIVE_H