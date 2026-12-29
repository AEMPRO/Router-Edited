# Keep app classes intact (Moshi/Retrofit may access them by reflection).
# Libraries are still shrunk and optimized by R8.
-keep class com.example.** { *; }

# Needed by moshi-kotlin reflection
-keep class kotlin.Metadata { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
