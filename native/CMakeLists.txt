cmake_minimum_required(VERSION 3.22.1)
project("rakovar_native")

add_library(rakovar_native SHARED rakovar_native.cpp)

find_library(log-lib log)
target_link_libraries(rakovar_native ${log-lib})
