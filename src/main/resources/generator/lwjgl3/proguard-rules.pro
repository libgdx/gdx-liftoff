# To enable ProGuard in your project, edit project.properties
# to define the proguard.config property as described in that file.
#
# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in ${sdk.dir}/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the ProGuard
# include property in project.properties.
#
# For more details, see
#   https://developer.android.com/guide/developing/tools/proguard.html

# Add any project specific keep options here:

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

-verbose

# Needed by the Box2D official extension.
-keepclassmembers class com.badlogic.gdx.physics.box2d.World {
   boolean contactFilter(long, long);
   boolean getUseDefaultContactFilter();
   void    beginContact(long);
   void    endContact(long);
   void    preSolve(long, long);
   void    postSolve(long, long);
   boolean reportFixture(long);
   float   reportRayFixture(long, float, float, float, float, float);
}

# You will need the next three lines if you use scene2d for UI or gameplay.
# If you don't use scene2d at all, you can remove or comment out the next line:
-keep public class com.badlogic.gdx.scenes.scene2d.** { *; }
# You will need the next two lines if you use BitmapFont or any scene2d.ui text:
-keep public class com.badlogic.gdx.graphics.g2d.BitmapFont { *; }
# You will probably need this line in most cases:
-keep public class com.badlogic.gdx.graphics.Color { *; }

# These two lines are used with mapping files; see https://developer.android.com/build/shrink-code#retracing
-keepattributes LineNumberTable,SourceFile
-renamesourcefileattribute SourceFile

# Entry point
-keep public class gdx.liftoff.lwjgl3.Lwjgl3Launcher {
    public static void main(java.lang.String[]);
}

# Annotations and optional Vulkan bindings LWJGL references but doesn't need at runtime
-dontwarn javax.annotation.**
-dontwarn org.lwjgl.vulkan.**

# Native code finds Java methods and classes by name
-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}
# LWJGL calls back into Java from native code and loads parts of itself reflectively
-keep class org.lwjgl.** { *; }

# Stripe 2.0.0 calls TextField.next(boolean), which libGDX 1.14.0 no longer has
-dontwarn com.ray3k.stripe.Spinner$1

# libGDX parses enums by name (texture filters in atlases, etc.)
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
# Classes the UI skin JSON can name directly
-keep class com.ray3k.** { *; }
-keep class com.badlogic.gdx.graphics.g2d.freetype.** { *; }

# Skin tags classes by simple name (needs InnerClasses); Json reads generic field types (needs Signature)
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
