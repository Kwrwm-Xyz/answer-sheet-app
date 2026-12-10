# Answer Sheet

Turns your answers into A4 PDF pages with a grid of boxes, like a lab-record cheat sheet.
Default: 4 rows × 5 columns of boxes per page, 10 pt bold text. Everything can be changed in the **Layout** tab.

It is a **web app** (works in any browser, also with no internet after the first visit)
and an **Android app** (fully offline). Both use the same files in `app/src/main/assets/www`.

## Run it on this computer (localhost)

In VS Code: **Terminal → Run Build Task** (Ctrl+Shift+B), or in a terminal:

```
npm start
```

Then open http://localhost:5178

## Put it online

1. In VS Code: Source Control → **Publish Branch** → public repository.
2. On GitHub: **Settings → Pages → Source: GitHub Actions**.
3. The "Publish web app" workflow puts it at `https://<your-user>.github.io/<repo-name>/`.

The "Build Android app" workflow builds the APK on every push (Actions → run → Artifacts).

## How to use

- **Paste answers**: paste everything at once. A line starting with `#` after an empty line begins a new answer
  (so `# Method 1` comments inside code stay with their answer).
- Answers flow into the boxes in order; a long answer continues in the next box.
- Tap an answer (or a box in **Preview**) to edit it. Use the arrows to reorder.
- **PDF** → the print window → choose **Save as PDF**.
- Several sheets can be kept (menu at the top left). They are saved in the browser / on the phone only.
