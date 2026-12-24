# قواعد الحفاظ على جداول قاعدة بيانات Room عند تفعيل R8 / ProGuard في وضع release
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
