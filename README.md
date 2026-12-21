# SOYO AI Android

Türkçe arayüzlü Android sohbet ve metin asistanı. Mesaj cevap taslakları ve profil açıklaması analizi için kullanılabilir.

## Derleme

Android Studio ile açın veya Java 17 ve Gradle 8.9 kurulu ortamda `gradle :app:assembleDebug` çalıştırın.

GitHub Actions, `main` dalına gönderilen her değişiklikte debug APK üretir. APK, Actions çalıştırmasının `SOYO-AI-debug-apk` adlı çıktısı olarak indirilir.

## API anahtarı

Uygulama OpenAI Responses API kullanır. Ayarlardaki alana kendi API anahtarınızı girmeniz gerekir. Anahtar yalnızca uygulama açıkken bellekte tutulur; uygulama kapanınca silinir. Anahtarı kaynak koda veya GitHub deposuna koymayın.

Bu ilk sürüm otomatik mesaj göndermez; kullanıcı metni yazar ve taslağı kendisi kontrol eder.
