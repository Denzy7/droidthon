#include <jni.h>
#include <string>
#include <iostream>
#include <cstdio>
#include <Python.h>
#include "droidthon_config.h"

typedef struct
{
    PyObject* main;
    PyObject* globals;
    std::string externalFilesDir;
}DroidthonApp;

static DroidthonApp app;

extern "C" JNIEXPORT jstring JNICALL
Java_com_denzygames_droidthon_MainActivity_stringFromJNI(
        JNIEnv* env,
        jobject /* this */) {
    return env->NewStringUTF(app.externalFilesDir.c_str());
}
extern "C"
JNIEXPORT void JNICALL
Java_com_denzygames_droidthon_MainActivity_setExternalFilesDir(JNIEnv *env, jobject thiz,
                                                               jstring path) {
    const char* utf8 = env->GetStringUTFChars(path, nullptr);
    app.externalFilesDir = utf8 ? utf8 : "";
    env->ReleaseStringUTFChars(path, utf8);
}
extern "C"
JNIEXPORT void JNICALL
Java_com_denzygames_droidthon_MainActivity_initPython(JNIEnv *env, jobject thiz) {
    PyConfig config;
    PyConfig_InitPythonConfig(&config);
    char home[1024];
    std::snprintf(home, sizeof(home), "%s/python-stdlib/python%s",
                  app.externalFilesDir.c_str(),
                  PYTHONVER);

    char path[2048];
    std::snprintf(path, sizeof(path), "%s:%s/lib-dynload/%s",
                  home,
                  app.externalFilesDir.c_str(),
                  ANDROID_ABI
                  );

    config.home = Py_DecodeLocale(home, nullptr);
    config.pythonpath_env = Py_DecodeLocale(path, nullptr);
    Py_InitializeFromConfig(&config);

    PyRun_SimpleString(
            "import sys, io\n"
            "sys.stdout = io.StringIO()\n"
    );
    app.main = PyImport_AddModule("__main__");
    app.globals = PyModule_GetDict(app.main);
}
extern "C"
JNIEXPORT jstring JNICALL
Java_com_denzygames_droidthon_MainActivity_runPythonToString(JNIEnv *env, jobject thiz,
                                                             jstring pythoncode) {
    const char* pythoncode_str = env->GetStringUTFChars(pythoncode, nullptr);
    std::string code = pythoncode_str ? pythoncode_str : "";
    env->ReleaseStringUTFChars(pythoncode, pythoncode_str);

    PyRun_SimpleString(
            "sys.stdout.seek(0)\n"
            "sys.stdout.truncate(0)\n"
    );
    PyRun_String(code.c_str(), Py_file_input, app.globals, app.globals);
    PyObject *py_result = PyRun_String(
            "sys.stdout.getvalue()",
            Py_eval_input,
            app.globals,
            app.globals
    );

    std::string result;
    if (py_result && PyUnicode_Check(py_result))
        result = PyUnicode_AsUTF8(py_result);

    Py_XDECREF(py_result);
    return env->NewStringUTF(result.c_str());
}