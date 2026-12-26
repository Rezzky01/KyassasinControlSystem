#include <jni.h>
#include <cstdlib>
#include <cstring>
#include "node.h"
extern "C" JNIEXPORT jint JNICALL
Java_com_kyassasin_control_BotRuntimeService_startNodeWithArguments(JNIEnv *env, jobject, jobjectArray arguments) {
    jsize count = env->GetArrayLength(arguments);
    if (count <= 0) return 1;
    char **argv = (char**) std::calloc(count, sizeof(char*));
    for (jsize i = 0; i < count; ++i) {
        jstring item = (jstring) env->GetObjectArrayElement(arguments, i);
        const char *s = env->GetStringUTFChars(item, nullptr);
        argv[i] = strdup(s);
        env->ReleaseStringUTFChars(item, s);
        env->DeleteLocalRef(item);
    }
    int result = node::Start(count, argv);
    for (jsize i = 0; i < count; ++i) std::free(argv[i]);
    std::free(argv);
    return result;
}
