cmake_minimum_required(VERSION 3.22.1)
project("fclient")

# ========== БАЗОВАЯ НАСТРОЙКА ==========
find_library(log-lib log)

add_library(${CMAKE_PROJECT_NAME} SHARED
    native-lib.cpp
)

target_include_directories(${CMAKE_PROJECT_NAME} PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}
)

# ========== SPDLOG (header-only) ==========
set(SPDLOG_RAW_PATH ${CMAKE_CURRENT_SOURCE_DIR}/../../../../libs/spdlog/spdlog/include)
get_filename_component(SPDLOG_INCLUDE ${SPDLOG_RAW_PATH} ABSOLUTE)

if(EXISTS ${SPDLOG_INCLUDE}/spdlog/spdlog.h)
    target_include_directories(${CMAKE_PROJECT_NAME} PRIVATE ${SPDLOG_INCLUDE})
    target_compile_definitions(${CMAKE_PROJECT_NAME} PRIVATE SPDLOG_HEADER_ONLY)
    message(STATUS "✓ spdlog connected: ${SPDLOG_INCLUDE}")
else()
    message(FATAL_ERROR "✗ spdlog not found at ${SPDLOG_INCLUDE}/spdlog/spdlog.h")
endif()

# ========== MBEDTLS (заголовки) ==========
set(MBED_RAW_PATH ${CMAKE_CURRENT_SOURCE_DIR}/../../../../libs/mbedtls/mbedtls/include)
get_filename_component(MBED_INCLUDE ${MBED_RAW_PATH} ABSOLUTE)

if(EXISTS ${MBED_INCLUDE}/mbedtls/ctr_drbg.h)
    target_include_directories(${CMAKE_PROJECT_NAME} PRIVATE ${MBED_INCLUDE})
    message(STATUS "✓ mbedtls headers connected: ${MBED_INCLUDE}")
else()
    message(WARNING "✗ mbedtls headers not found: ${MBED_INCLUDE}")
endif()

# ========== MBEDTLS (.so библиотека) ==========
set(MBEDCRYPTO_PATH ${CMAKE_CURRENT_SOURCE_DIR}/../../../nativeLibs/${ANDROID_ABI}/libmbedcrypto.so)
get_filename_component(MBEDCRYPTO_ABS ${MBEDCRYPTO_PATH} ABSOLUTE)

if(EXISTS ${MBEDCRYPTO_ABS})
    add_library(mbedcrypto SHARED IMPORTED)
    set_target_properties(mbedcrypto PROPERTIES IMPORTED_LOCATION ${MBEDCRYPTO_ABS})
    message(STATUS "✓ mbedcrypto.so connected: ${MBEDCRYPTO_ABS}")
else()
    message(WARNING "✗ mbedcrypto.so not found: ${MBEDCRYPTO_ABS}")
endif()

# ========== ФИНАЛЬНАЯ ЛИНКОВКА (ОДИН ВЫЗОВ!) ==========
target_link_libraries(${CMAKE_PROJECT_NAME}
    ${log-lib}
    mbedcrypto
    # spdlog НЕ добавляем — header-only!
)

set_target_properties(${CMAKE_PROJECT_NAME} PROPERTIES
    CXX_STANDARD 17
    CXX_STANDARD_REQUIRED ON
)