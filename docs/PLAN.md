# Lili

Android educational launcher, Spanish voice-first interface. No personal child information in this public repository.

## MVP
- Offline syllable and word games, spoken instructions, hints and repeatable audio.
- Local progress, configurable nickname, no telemetry.
- Parent area with locally configured PIN; never hardcode credentials.
- YouTube Kids launcher integration: four 30-minute sessions with 120-minute cooldown after each completed session. Persist limits across restarts. Enforcement requires tested Android device management or parental controls; do not present timer alone as a security boundary.
- AI conversation disabled until an age-appropriate, compliant integration with adult supervision and required data protections is available. No API secrets in APK or repository.

## Build
Native Android, Kotlin, Android TextToSpeech, Gradle and GitHub Actions. Start with an independent minimal implementation; review licenses and security before incorporating external projects. Test on physical tablet before child use.
