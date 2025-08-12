set(DROIDTHON_GENERATED_ANDROID_ASSETS "droidthon_generated_android_assets")
set(DROIDTHON_PYTHONSTDLIB "${DROIDTHON_GENERATED_ANDROID_ASSETS}/python-stdlib")

#we just want the stdlib, we'll strip it of architecture specific binaries
set(DROIDTHON_PYTHONSTDLIB_SRC "${PYTHONDIR}/opt/android-libs/armv7a-eabi/lib/python${PYTHONVER}")
file(COPY "${DROIDTHON_PYTHONSTDLIB_SRC}" DESTINATION "${DROIDTHON_PYTHONSTDLIB}")

# stip uneeded
file(GLOB config_dir "${DROIDTHON_PYTHONSTDLIB}/python${PYTHONVER}/config-${PYTHONVER}*")
file(REMOVE_RECURSE "${config_dir}")
file(REMOVE_RECURSE "${DROIDTHON_PYTHONSTDLIB}/python${PYTHONVER}/lib-dynload")
file(GLOB_RECURSE pyc "${DROIDTHON_PYTHONSTDLIB}/python${PYTHONVER}/*.pyc")
file(REMOVE ${pyc})