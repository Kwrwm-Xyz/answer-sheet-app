# Google Play listing: Answer Sheet

Copy these into Play Console. Character limits are in brackets.

## App details (Create app)
- **App name** [30]: `Answer Sheet – Answer PDF Maker`
- **Default language:** English (United Kingdom) or English (United States)
- **App or game:** App
- **Free or paid:** Free (contains ads, with a "Remove ads" subscription inside the app)
- **Package name** (fixed once uploaded): `xyz.kwrwm.answersheet`

## Store listing
**Short description** [80]:
```
Paste your answers and get a print-ready A4 PDF with 4 × 5 boxes per page.
```

**Full description** [4000]:
```
Answer Sheet turns your answers into neat, print-ready A4 pages with a grid of boxes (4 × 5 per page), so you can save them as a PDF or print them in seconds.

Made for students who write programming lab answers, short notes and practice questions.

HOW IT WORKS
• Paste all your answers at once. Each heading starts a new answer automatically.
• The app fits every answer into the boxes for you, and shows how many pages and boxes are used.
• Tap any answer to fix it, or move it up and down.
• Preview the A4 pages, change the layout, then tap PDF to save or print.

FEATURES
• Print-ready A4 PDF with a 4 × 5 grid of boxes
• Smart split: every heading becomes a new answer
• Works great for code (Python, Java, C and more) in a clear monospace font
• Live preview and layout options
• Keep several answer sheets and switch between them
• Works offline: no internet needed to make PDFs
• Free with ads, unlimited PDFs
• Remove ads for ₹10 a week (cancel anytime in Google Play)
• No sign-up

PRIVACY
Everything you type stays on your phone. Ads are provided by Google AdMob, and payments are handled by Google Play.

For educational purposes only.
```

**App icon:** `icon-512.png`
**Feature graphic:** `feature-graphic-1024x500.png`
**Phone screenshots:** everything in `screenshots/` (in order 1–6)

## Main store listing → contact details
- **Email:** your developer email (it is shown publicly on Play, so use one you're happy to share)
- **Website (optional):** `https://cheatmakerpdf.netlify.app`

## Category and tags
- **Category:** Education (or Productivity)
- **Tags:** Education, Productivity, PDF

## Privacy policy (App content → Privacy policy)
```
https://cheatmakerpdf.netlify.app/privacy.html
```

## Ads (AdMob)
1. Sign up at https://admob.google.com with the same Google account (it needs your payment/tax details to pay you).
2. **Apps → Add app** → Android → "Is the app listed on Google Play?" choose **No** for now (link it after it's live) → name `Answer Sheet`.
3. Create 2 ad units: **Banner** (name `Bottom banner`) and **Interstitial** (name `Before PDF`).
4. Put the 3 ids in `gradle.properties` (they're not secret) and push:
   ```
   ADMOB_APP_ID=ca-app-pub-…~…
   ADMOB_BANNER_ID=ca-app-pub-…/…
   ADMOB_INTERSTITIAL_ID=ca-app-pub-…/…
   ```
   Until then the app shows Google's test ads (which earn nothing).
5. **app-ads.txt**: AdMob → Apps → app-ads.txt shows one line with your `pub-…` id. Put that line in `app/src/main/assets/www/app-ads.txt` and push, so it's served at `cheatmakerpdf.netlify.app/app-ads.txt` (the website listed on Play).
6. **Privacy & messaging** → create a **GDPR** message (needed for ads in Europe/UK; the app already shows it when required).
7. Never click your own real ads: AdMob bans accounts for that. Debug builds always use test ads.

## Subscription (Monetize → Products → Subscriptions)
You need a **payments profile** first (Play Console → Setup → Payments profile), and you must have uploaded the `.aab` to a testing track at least once.

1. **Create subscription**: Product ID `remove_ads` (must be exactly this), name `Remove ads`.
2. **Add base plan**: ID `weekly`, type **Auto-renewing**, billing period **Weekly**, grace period default.
3. **Set prices**: India **₹10**. Use "Set prices" to convert for other countries (or make it India-only).
4. **Activate** the base plan.
5. Benefits (shown to buyers): `No ads`, `Supports the developer`.

To test buying without paying: Play Console → Settings → **License testing**, add your Gmail. Test purchases on that account are free, and a weekly plan renews every 5 minutes.

## App content answers
| Section | Answer |
|---|---|
| Ads | **Yes**, the app contains ads |
| In-app purchases | **Yes** (Play shows "In-app purchases" on the listing) |
| App access | **All functionality is available without special access** (no login) |
| Content rating | Fill the questionnaire: category **Utility, Productivity, Communication or Other**; answer **No** to violence, sexuality, language, drugs, gambling, user interaction/sharing, location sharing, digital purchases. Expected rating: Everyone / PEGI 3 / 3+ |
| Target audience | **13–15, 16–17, 18 and over** (don't tick under-13 groups; that brings extra Families policy rules) |
| News app | No |
| COVID-19 app | No |
| Data safety | **Yes**, because of the AdMob SDK. Declare, as *collected* and *shared*, for **Advertising or marketing** and **Analytics** (also Fraud prevention): **Device or other IDs**, **Approximate location**, **App interactions**, **Crash logs**, **Diagnostics**. Not required, processed ephemerally: no. Encrypted in transit: **Yes**. Users can request deletion: no (no accounts). Answer sheets themselves are never collected. Check Google's guide "AdMob: Data disclosure for Google Play's Data safety" when filling it in. |
| Government app | No |
| Financial features | My app doesn't provide any financial features |
| Health | My app does not have any health features |
| Advertising ID | **Yes**, used for **Advertising or marketing** (by the AdMob SDK) |

## Upload
1. On GitHub: **Actions** tab → latest **Build Android app** run → **Artifacts** → download **answer-sheet-play-aab** (a zip with `answer-sheet-play.aab`).
2. Play Console → **Testing → Closed testing** → Create track → Create release.
3. **Play App Signing:** accept "Use Google-generated key" (recommended). Your file is signed with your *upload key*; Google signs the final app.
4. Upload `answer-sheet-play.aab`, release name `1.3 (4)`, release notes: `First release.`
5. Add testers (an email list or Google Group, at least 12 people), save, send for review.
6. After 14 days with 12+ testers opted in, go to **Dashboard → Apply for production**.

## Every later update
Increase `versionCode` (and `versionName`) in `app/build.gradle`, push to `main`, download the new `.aab` from Actions, and upload it as a new release.
