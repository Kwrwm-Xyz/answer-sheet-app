# Google Play listing: Answer Sheet

Copy these into Play Console. Character limits are in brackets.

## App details (Create app)
- **App name** [30]: `Answer Sheet – Answer PDF Maker`
- **Default language:** English (United Kingdom) or English (United States)
- **App or game:** App
- **Free or paid:** Free (with a subscription inside the app)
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
• Works fully offline: no internet needed
• Your first PDF is free
• Unlimited PDFs: ₹10 every 2 months (cancel anytime in Google Play)
• No sign-up, no ads, no tracking

PRIVACY
Answer Sheet collects no data. Everything you type stays on your phone, and payments are handled by Google Play.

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

## Subscription (Monetize → Products → Subscriptions)
You need a **payments profile** first (Play Console → Setup → Payments profile), and you must have uploaded the `.aab` to a testing track at least once.

1. **Create subscription**: Product ID `unlimited_pdfs` (must be exactly this), name `Unlimited PDFs`.
2. **Add base plan**: ID `every-2-months`, type **Auto-renewing**, billing period **Every 2 months**, grace period default.
3. **Set prices**: India **₹10**. Use "Set prices" to convert for other countries (or make it India-only).
4. **Activate** the base plan.
5. Benefits (shown to buyers): `Unlimited PDFs`, `Print-ready A4 answer sheets`.

To test buying without paying: Play Console → Settings → **License testing**, add your Gmail. Test purchases on that account are free, and a 2-month plan renews every 10 minutes.

## App content answers
| Section | Answer |
|---|---|
| Ads | **No**, the app does not contain ads |
| In-app purchases | **Yes** (Play shows "In-app purchases" on the listing) |
| App access | **All functionality is available without special access** (no login) |
| Content rating | Fill the questionnaire: category **Utility, Productivity, Communication or Other**; answer **No** to violence, sexuality, language, drugs, gambling, user interaction/sharing, location sharing, digital purchases. Expected rating: Everyone / PEGI 3 / 3+ |
| Target audience | **13–15, 16–17, 18 and over** (don't tick under-13 groups; that brings extra Families policy rules) |
| News app | No |
| COVID-19 app | No |
| Data safety | Does your app collect or share any of the required user data types? **No** (purchases are processed by Google Play; the app sends nothing to any server of yours). Is all data encrypted in transit? Not applicable (no data leaves the device). Account deletion: **No accounts** |
| Government app | No |
| Financial features | My app doesn't provide any financial features |
| Health | My app does not have any health features |
| Advertising ID | **No**, the app doesn't use advertising ID |

## Upload
1. On GitHub: **Actions** tab → latest **Build Android app** run → **Artifacts** → download **answer-sheet-play-aab** (a zip with `answer-sheet-play.aab`).
2. Play Console → **Testing → Closed testing** → Create track → Create release.
3. **Play App Signing:** accept "Use Google-generated key" (recommended). Your file is signed with your *upload key*; Google signs the final app.
4. Upload `answer-sheet-play.aab`, release name `1.2 (3)`, release notes: `First release.`
5. Add testers (an email list or Google Group, at least 12 people), save, send for review.
6. After 14 days with 12+ testers opted in, go to **Dashboard → Apply for production**.

## Every later update
Increase `versionCode` (and `versionName`) in `app/build.gradle`, push to `main`, download the new `.aab` from Actions, and upload it as a new release.
