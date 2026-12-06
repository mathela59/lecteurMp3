-dontwarn java.awt.**
-dontwarn javax.imageio.**
-dontwarn javax.swing.**
# jaudiotagger instancie trames et types de données par réflexion
-keep class org.jaudiotagger.tag.id3.framebody.** { *; }
-keep class org.jaudiotagger.tag.datatype.** { *; }
-keep class org.jaudiotagger.tag.id3.** { *; }
