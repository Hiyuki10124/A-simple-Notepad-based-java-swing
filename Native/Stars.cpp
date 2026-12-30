#include "com_withwind_Stars.h"
#include <iostream>
#include <fstream>
#include <string>


using namespace std;

/*
 * Class:     com_withwind_Stars
 * Method:    open
 * Signature: (Ljava/lang/String;)Ljava/lang/String;
 */
extern "C"
JNIEXPORT jstring JNICALL Java_com_withwind_Stars_open
  (JNIEnv * env, jobject obj, jstring filepath){
	  const char * path = env -> GetStringUTFChars(filepath,NULL);
	  ifstream in;
	  in.open(path);
	  if(!in.is_open()){
		  env -> ThrowNew(env -> FindClass("java/io/IOException"), "Can not open this file,Is other appliction using it?");
		  return NULL;
	  }
	  in.seekg(0,ios::end);
	  int length = in.tellg();
	  in.seekg(0,ios::beg);
	  char * result = new char[length];
	  in.read(result ,length);
	  if(!in){
		  env -> ThrowNew(env -> FindClass("java/io/IOException"), "Can not read this file,Is other appliction using it?");
		  return NULL;
	  }
	  env -> ReleaseStringUTFChars(filepath, path);
	  jstring text = env -> NewStringUTF(result);
	  in.close();
	  delete[] result;
	  return text;
  }
  
/*
 * Class:     com_withwind_Stars
 * Method:    save
 * Signature: (Ljava/lang/String;Ljava/lang/String;)V
 */
extern "C"
JNIEXPORT void JNICALL Java_com_withwind_Stars_save
  (JNIEnv * env, jobject obj, jstring filepath, jstring data){
	  const char * path = env -> GetStringUTFChars(filepath,NULL);
	  const char * Data = env -> GetStringUTFChars(data,NULL);
	  ofstream out;
	  out.open(path);
	  if(!out.is_open()){
		  env -> ThrowNew(env -> FindClass("java/io/IOException"), "Can not open this file,Is other appliction using it?");
		  return;
	  }
	  out << Data;
	  if(!out){
		  env -> ThrowNew(env -> FindClass("java/io/IOException"), "Can not write this file,Is other appliction using it?");
		  return;
	  }
	  out.close();
	  env -> ReleaseStringUTFChars(filepath, path);
	  env -> ReleaseStringUTFChars(data,Data);
	  return;
  }
	  
