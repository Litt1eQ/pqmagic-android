#ifndef PQMAGIC_CORE_H
#define PQMAGIC_CORE_H

#include <jni.h>
#include "pqmagic_wrapper.h"

#ifdef __cplusplus
extern "C" {
#endif

/**
 * Core PQMagic native functions for library management.
 */

// Library initialization and management
JNIEXPORT jboolean JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeInitialize(JNIEnv* env, jclass clazz);

JNIEXPORT void JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeCleanup(JNIEnv* env, jclass clazz);

JNIEXPORT jstring JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeGetVersionInfo(JNIEnv* env, jclass clazz);

// Algorithm enumeration
JNIEXPORT jobjectArray JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeGetAvailableKemAlgorithms(JNIEnv* env, jclass clazz);

JNIEXPORT jobjectArray JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeGetAvailableSignatureAlgorithms(JNIEnv* env, jclass clazz);

JNIEXPORT jboolean JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeIsKemAlgorithmEnabled(JNIEnv* env, jclass clazz, jstring algorithmName);

JNIEXPORT jboolean JNICALL
Java_com_littleq_pqmagic_PQMagicCoreImpl_nativeIsSignatureAlgorithmEnabled(JNIEnv* env, jclass clazz, jstring algorithmName);

#ifdef __cplusplus
}
#endif

#endif // PQMAGIC_CORE_H