# Pixel Planner ProGuard/R8 rules.
# The app is fully local (Room + Compose). Keep Room-generated code and entities.
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
