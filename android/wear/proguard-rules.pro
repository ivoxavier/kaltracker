# Keep Gson-serialized Wear sync models and generic TypeToken metadata.
-keepattributes Signature,InnerClasses,EnclosingMethod
-keep class com.ivoxavier.kaltracker.wearsync.** { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
