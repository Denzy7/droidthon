cmake_minimum_required(VERSION 3.22.1)
project("droidthon")

set(DROIDTHON_APPROOT "${PROJECT_SOURCE_DIR}/../../../..")
set(DROIDTHON_GENERATED_ANDROID_ASSETS "${DROIDTHON_APPROOT}/app/droidthon_generated_android_assets")

if(NOT PYTHONDIR)
    message(FATAL_ERROR "We need PYTHONDIR from build.gradle")
endif()
if(NOT PYTHONVER)
    message(FATAL_ERROR "We need PYTHONVER from build.gradle")
endif()

if(ANDROID_ABI STREQUAL "arm64-v8a")
    set(ARCH_DIR "aarch64")
elseif(ANDROID_ABI STREQUAL "armeabi-v7a")
    set(ARCH_DIR "armv7a-eabi")
#elseif(ANDROID_ABI STREQUAL "x86_64")
#    set(ARCH_DIR "x86_64")
#elseif(ANDROID_ABI STREQUAL "x86")
#    set(ARCH_DIR "x86")
else()
    message(FATAL_ERROR "Unknown architecture: ${ANDROID_ABI}")
endif()

configure_file(droidthon_config.h.in droidthon_config/droidthon_config.h)

add_library(${CMAKE_PROJECT_NAME} SHARED
        native-lib.cpp)

target_include_directories(${CMAKE_PROJECT_NAME} PRIVATE
        "${PYTHONDIR}/opt/android-libs/${ARCH_DIR}/include/python${PYTHONVER}"
        "${CMAKE_CURRENT_BINARY_DIR}/droidthon_config"
)

set(DROIDTHON_PYTHONARCHMODULES_SRC "${PYTHONDIR}/opt/android-libs/${ARCH_DIR}/lib/python${PYTHONVER}/lib-dynload")
set(DROIDTHON_PYTHONARCHMODULES "${DROIDTHON_GENERATED_ANDROID_ASSETS}/lib-dynload/${ANDROID_ABI}")

add_custom_command(
        OUTPUT "${DROIDTHON_PYTHONARCHMODULES}"

        COMMAND ${CMAKE_COMMAND} -E copy_directory
        "${DROIDTHON_PYTHONARCHMODULES_SRC}"
        "${DROIDTHON_PYTHONARCHMODULES}"

        DEPENDS "${DROIDTHON_PYTHONARCHMODULES_SRC}"
)

add_custom_target(pythonarchmodules
        DEPENDS "${DROIDTHON_PYTHONARCHMODULES}"
)

set_property(
        TARGET pythonarchmodules
        APPEND
        PROPERTY ADDITIONAL_CLEAN_FILES
        "${DROIDTHON_PYTHONARCHMODULES}")

add_library(python SHARED IMPORTED)
set_target_properties(python PROPERTIES
        IMPORTED_LOCATION ${DROIDTHON_APPROOT}/app/src/main/jniLibs/${ANDROID_ABI}/libpython${PYTHONVER}.so
)

target_link_libraries(${CMAKE_PROJECT_NAME}
        android
        log
        python)

add_dependencies(${CMAKE_PROJECT_NAME} pythonarchmodules)