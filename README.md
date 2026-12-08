# TP14 — SOAPCompteApp

Client Android Kotlin du service SOAP BanqueWS. L’écran affiche les comptes, ouvre
un formulaire d’ajout et demande confirmation avant une suppression.

## Compiler depuis VS Code sous Windows

Configure un **JDK 17** avec `JAVA_HOME` et le SDK Android avec `ANDROID_HOME`.
Les [outils Android en ligne de commande](https://developer.android.com/tools)
permettent d’installer la plateforme de compilation sans Android Studio.
L’application fonctionne à partir d’Android 5.0 (API 21).

```powershell
sdkmanager "platforms;android-35" "build-tools;34.0.0" "platform-tools"
sdkmanager --licenses
cd tp14
.\gradlew.bat :app:assembleDebug
```

Le Gradle Wrapper télécharge Gradle 8.9 au premier lancement. L’APK est généré dans
`app/build/outputs/apk/debug/app-debug.apk`.

## Connecter le client au serveur

Lance le backend Spring Boot sur le port 8082. Le contrat est accessible sur
[localhost:8082/ws?wsdl](http://localhost:8082/ws?wsdl).

- **Émulateur Android** — l’application utilise `http://10.0.2.2:8082/ws`.
- **Téléphone en USB** — active le débogage USB, lance `adb reverse tcp:8082 tcp:8082`,
  puis compile avec `.\gradlew.bat :app:assembleDebug "-PsoapUrl=http://127.0.0.1:8082/ws"`.
- **Téléphone sur le même réseau** — compile avec
  `.\gradlew.bat :app:assembleDebug "-PsoapUrl=http://IP_DU_PC:8082/ws"`.

Installe l’APK sur l’appareil connecté avec
`adb install -r app/build/outputs/apk/debug/app-debug.apk`.
Les données sont celles du serveur H2 en mémoire et repartent de zéro à son arrêt.

