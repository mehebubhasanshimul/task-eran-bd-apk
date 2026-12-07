# TASK EARNING BD — Complete Android + Vercel Backend Project

**Branding:** TASK EARNING BD | POWERED BY CYBER TEAM HELP  
**Developer:** MEHEBUB HASAN SHIMUL  
**Backend API:** `https://task-eran-bd-backend.vercel.app/`

## Clean Project Structure (Ready for ZIP / GitHub / Vercel / Android Studio)

- `app/` — Complete Jetpack Compose Android application (`com.aistudio.taskearningbd.cyberx`)
- `gradle/`, `build.gradle.kts`, `settings.gradle.kts` — Android Gradle build configuration
- `backend/` — Vercel Serverless Node.js API + Supabase SQL schema + Server-side Telegram Bot notifications

## Security Architecture

- `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID`, and `SUPABASE_SERVICE_ROLE_KEY` are strictly stored on the **Vercel backend server** via environment variables—never embedded in the Android APK.
- All authentication, task completion verification, manual bKash/Nagad withdrawal recording, and login device telemetry alerts flow securely through `https://task-eran-bd-backend.vercel.app/`.

## Quick Setup

1. **Supabase**: Run `backend/supabase_schema.sql` in your Supabase SQL Editor.
2. **Vercel Backend**: Set `SUPABASE_URL`, `SUPABASE_ANON_KEY`, `SUPABASE_SERVICE_ROLE_KEY`, `TELEGRAM_BOT_TOKEN`, and `TELEGRAM_CHAT_ID` in Vercel Project Environment Variables and deploy `backend/`.
3. **Android App**: Export/open the project in Android Studio or build APK/AAB directly via Gradle.
