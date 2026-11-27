# AHMED MOD — Android Studio Project

এটি AHMED MOD-এর প্রথম নিরাপদ starter build (v1.0)।

## কী আছে
- Android ডিভাইস ও kernel version দেখায়
- Android ABI দেখায়
- `su -c id` দিয়ে root shell পাওয়া যায় কি না পরীক্ষা করে
- `.ko` / `.kpm` ফাইল picker
- নিরাপত্তা নোট ও status log

## কী এখনো নেই
- কোনো `.ko` বা `.kpm` লোড/ইনস্টল করে না
- APatch-এর KPM API integration এখনো যোগ করা হয়নি
- Flokpatch-এর নির্ভরযোগ্য public API নিশ্চিত না হওয়া পর্যন্ত integration নেই
- Kernel compatibility যাচাই এখনো পূর্ণাঙ্গ নয়

শুধু kernel version মিলে গেলেই module compatible হয় না। Device-specific kernel ABI, symbol versions, config, compiler/toolchain, SELinux এবং module signing policy যাচাই জরুরি।

## APK build
1. Android Studio-তে এই project folder খুলুন।
2. Gradle sync সম্পন্ন করুন।
3. Build > Build Bundle(s) / APK(s) > Build APK(s) নির্বাচন করুন।
4. Debug APK পাওয়া যাবে `app/build/outputs/apk/debug/app-debug.apk`-এ।

প্রয়োজন: Android Studio, JDK 17, Android SDK Platform 35, Gradle plugin download-এর জন্য internet।

## ফোন থেকে Cloud Build (GitHub Actions)

এই প্রজেক্টে `.github/workflows/build-apk.yml` যোগ করা হয়েছে। GitHub-এ প্রজেক্টের ফাইলগুলো repository-তে আপলোড করে `Actions` ট্যাব থেকে **Build AHMED MOD APK** workflow চালানো যাবে। Build সফল হলে workflow run-এর নিচে `Artifacts` থেকে `AHMED-MOD-debug-apk` ডাউনলোড করা যাবে।

**গুরুত্বপূর্ণ:** GitHub account/repository-তে source upload ও workflow চালানোর কাজ ব্যবহারকারীকেই করতে হবে; এই চ্যাট থেকে আপনার GitHub account-এ ফাইল আপলোড বা cloud build চালানো সম্ভব নয়। Debug APK পরীক্ষামূলক এবং release signing করা নয়।
