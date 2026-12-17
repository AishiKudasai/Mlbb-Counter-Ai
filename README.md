# MLBB Counter AI

## Build on an Android phone (browser only)
1. On github.com, create a repository with a README.
2. Add file > Upload files > choose `mlbb-stage10.zip` > Commit.
3. Code > Codespaces > Create codespace (use the browser's desktop site).
4. In its terminal run:
   `unzip -o mlbb-stage10.zip && rm mlbb-stage10.zip && git add -A && git commit -m "Stage 10" && git push`
5. Open Actions > Build APK. When it is green, download the artifact.
6. Unzip it, tap `app-debug.apk`, and allow installs from your browser or file manager.

If the push is rejected because of the workflow file, create `.github/workflows/build.yml`
in the GitHub web editor, paste its contents, then push the rest.

Each CI build has a new debug signature: uninstall the old app before installing a new one.

## Testing Stage 1
Open the app, tap every card, and check that Back returns to the dashboard.

## Testing Stage 2
1. Tap Start screen reader, allow display over other apps, then tap it again.
2. Allow capture (choose entire screen if asked).
3. Drag the AI bubble, open it, and check the frame count rises as the screen changes.
4. Rotate to landscape: the reported size should swap.
5. Test Stop capture, Start capture, Change size, Minimize, Close and the notification's Stop.

## Testing Stage 3
1. Start capture, open a full-lineup draft screen, keep the panel closed for a few seconds.
2. Open the bubble and tap Review scan. Check that each crop is centred on a portrait.
3. Name the portraits, scan the same screen again, and check the names return.
4. If a workflow edit is rejected on push, paste build.yml in the GitHub web editor.

## Structure
    .github/workflows/build.yml
    settings.gradle.kts, build.gradle.kts, gradle.properties
    app/build.gradle.kts
    app/src/main/AndroidManifest.xml
    app/src/main/java/com/mlbbcounter/ai/  MainActivity, Screens, Theme, Feature
    app/src/main/res/

## Stages
- [x] 1 Project, dashboard, cloud build (awaiting first CI run)
- [x] 2 Overlay and screen capture (test on device)
- [x] 3 Hero recognition, first version (one screen layout, player-labelled portraits)
- [x] 4 Hero database (sample) and roles
- [x] 5 Role selection and draft tracker (pick position is manual)
- [x] 6 Counter engine (rule-based, unverified traits)
- [x] 7 Ban engine (role and team modes; meta mode needs data)
- [x] 8 Items, emblems, spells (rule-based, unverified data)
- [~] 9 Meta statistics with manual import (patch tracker still to do)
- [x] 10 Data updates from a local file (no server)
- [ ] 11 Integration and testing
- [ ] 12 Release signing, final APK, installation
