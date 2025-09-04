cmake_minimum_required(VERSION 3.22.1)

project("pqmagic")

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

find_library(log-lib log)
find_library(android-lib android)

# Add pqmagic-wrapper as subdirectory
set(BUILD_TESTS OFF CACHE BOOL "Disable tests for pqmagic-wrapper")
set(BUILD_EXAMPLES OFF CACHE BOOL "Disable examples for pqmagic-wrapper")
set(BUILD_SHARED_LIBS OFF CACHE BOOL "Build static libraries for Android")

# Add pqmagic-wrapper which will handle PQMagic internally
add_subdirectory(external/pqmagic-wrapper)

# Source files organized by functionality
set(PQMAGIC_SOURCES
    # Core functionality
    core/pqmagic_core.cpp
    
    # KEM operations
    kem/kem_native.cpp
    
    # Signature operations
    sig/sig_native.cpp
    
    # Utilities
    utils/jni_utils.cpp
)

add_library(
    pqmagic
    SHARED
    ${PQMAGIC_SOURCES}
)

target_include_directories(pqmagic PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}
    ${CMAKE_CURRENT_SOURCE_DIR}/core
    ${CMAKE_CURRENT_SOURCE_DIR}/kem
    ${CMAKE_CURRENT_SOURCE_DIR}/sig
    ${CMAKE_CURRENT_SOURCE_DIR}/utils
    external/pqmagic-wrapper/include
)

target_link_libraries(
    pqmagic
    pqmagic_wrapper
    ${log-lib}
    ${android-lib}
)

target_compile_definitions(pqmagic PRIVATE
    ANDROID_NDK=1
)

set_target_properties(pqmagic PROPERTIES
    CXX_VISIBILITY_PRESET hidden
)