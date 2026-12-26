# VoltHub Android Gaming Hub

Native Android gaming hub built with Kotlin, Jetpack Compose, Material 3, Cloud Firestore, and Google Sign-In (Jetpack Credential Manager).

## Project Configuration
- **App Name:** VoltHub
- **Application ID:** `com.aistudio.volthub.k7m9xq`
- **Firebase Project:** `gen-lang-client-0812247423`
- **Debug APK Output Path:** `app/build/outputs/apk/debug/app-debug.apk`

## Download APK via GitHub Actions (Using Chrome)

1. Push this project to a GitHub repository using the **GitHub** button in AI Studio.
2. Open your repository in **Chrome** (`https://github.com/<your-username>/<your-repo>`).
3. Tap the **Actions** tab at the top.
4. Select **Build VoltHub Debug APK** on the left (or tap **Run workflow** if it hasn't started yet).
5. Wait until the workflow run shows a green checkmark (**Success**).
6. Tap the completed run, scroll down to **Artifacts**, and tap **VoltHub-debug-apk** to download the ZIP file.
7. Extract the downloaded ZIP on your phone using your Files app to get **`app-debug.apk`**.
8. Tap `app-debug.apk` to install (allow *Install unknown apps* if prompted).

## Google Sign-In Note for CI-Built APKs

If you install an APK built on GitHub Actions using an auto-generated `debug.keystore`, Google Sign-In requires that APK's SHA-1 fingerprint to be registered in Firebase:

1. In the completed GitHub Actions run, open the **Prepare debug.keystore for debugConfig signing** step log and copy the printed `SHA1:` and `SHA256:` values.
2. Open the Firebase Console → Project **`gen-lang-client-0812247423`** → **Project settings** → **Your apps** → **`com.aistudio.volthub.k7m9xq`**.
3. Click **Add fingerprint** and paste the SHA-1 and SHA-256 values.
4. Alternatively, add your existing `debug.keystore` as a base64 GitHub Actions Secret named `DEBUG_KEYSTORE_BASE64` so every CI build uses the already-registered signing key.

## Firebase Admin Setup
- Verified admin email configured in `firestore.rules`: `gamersourob393@gmail.com`
- Additional admins can be granted by creating a document `/admins/{uid}` with `{ "enabled": true }` in Firestore.
- After signing in, open **Account → Admin Dashboard → SEED** to publish the starter catalog of official games, categories, banners, and announcements.
