SOYO AI - GitHub'a yüklenecek proje dosyaları

ÖNEMLİ:
Bu arşivi açınca SOYOAI_PROJE klasörünü göreceksin.
İçindeki dosya ve klasörleri GitHub deposunun ana dizinine, klasör yapısını BOZMADAN yükle.

Dosya yapısı:
SOYOAI_PROJE/
  settings.gradle.kts
  build.gradle.kts
  gradle.properties
  app/
    build.gradle.kts
    src/main/AndroidManifest.xml
    src/main/java/com/soyoai/app/MainActivity.kt
  .github/workflows/build-apk.yml

Not:
- Bu paket kaynak kod ve derleme ayarlarını içerir; hazır APK değildir.
- GitHub'a yükledikten sonra Actions sekmesinde "Build SOYO AI APK" iş akışını çalıştır.
- Başarılı derlemeden sonra SOYO-AI-debug adlı artifact içinden APK'yı indir.
- OpenAI API anahtarı uygulama içinde kullanıcı tarafından girilir.
