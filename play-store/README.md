# Publishing My Little Sword Adventure on Google Play — checklist

Everything Google asks for is in this folder:

| File | What it is for |
|---|---|
| `store-listing.md` | App name, short and full description, category, release notes |
| `data-safety.md` | Answers for the Data safety form |
| `content-rating.md` | Content rating questionnaire, target audience, other App content forms |
| `privacy-policy.html` | Privacy policy page (needs a public web address, see step 4) |
| `icon-512.png`, `feature-graphic.png`, `screenshots/` | Store graphics |

The upload file is **`dist/my-little-sword-adventure.aab`** (Android App Bundle), built with `VERSION_CODE=28 VERSION_NAME=5.0.4 ./build-android.sh`. It targets Android 16 (API 36), which Google requires for new apps and updates from 31 August 2026.

## 1. Developer account
- Sign up at play.google.com/console (one-time US$25 fee, identity check).
- Choose **Personal** or **Organization**. A personal account created after 13 November 2023 must run a closed test first (step 6).

## 2. Back up the signing key — very important
- `android/upload-keystore.jks` and `android/upload-keystore-info.txt` (password) sign every update. They are **not in git** on purpose.
- Keep copies somewhere safe (USB stick + password manager). If you lose them you must ask Google to reset the upload key, which takes days.

## 3. Create the app
- Play Console → **Create app** → name "My Little Sword Adventure", language English, **Game**, **Free**.
- Accept the declarations.
- Free apps can never be changed to paid later.

## 4. Host the privacy policy
1. Replace `YOUR-SUPPORT-EMAIL` in `privacy-policy.html` with the email you want to show publicly.
2. Easiest host: GitHub Pages on the public repo. On github.com go to angelos1001/angelos1001 → Settings → Pages → Source "Deploy from a branch" → choose the branch that has this folder and `/ (root)` → Save.
3. After a minute the policy is at `https://angelos1001.github.io/angelos1001/play-store/privacy-policy.html`.
4. Paste that address into Play Console → App content → Privacy policy, and into the store listing.

## 5. Fill in App content
Use `data-safety.md` and `content-rating.md`: privacy policy, ads (none), app access (all open), content rating, target audience, data safety, government/financial/health (none).

## 6. Closed test (required for new personal accounts)
- Testing → Closed testing → create a track, upload the `.aab`, add testers by email list or Google Group.
- **At least 12 testers must opt in and stay opted in for 14 days in a row.** Friends and family with Android phones are fine; send them the opt-in link.
- Then Dashboard → **Apply for production** and answer the questions about the test.

## 7. Production release
- Production → Create release → **use Play App Signing** (default; Google keeps the app signing key, your keystore is the upload key).
- Upload the `.aab`, paste release notes from `store-listing.md`, choose countries, and send for review (usually a few days for a new app).

## 8. Updates later
- Increase `VERSION_CODE` by at least 1 every time (29, 30, 31 …) and set `VERSION_NAME`.
- Build with the same keystore, upload to the same track.

## Sources
- Target API level requirement: https://support.google.com/googleplay/android-developer/answer/11926878
- Testing requirement for new personal accounts: https://support.google.com/googleplay/android-developer/answer/14151465
