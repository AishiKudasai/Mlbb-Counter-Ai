# MLBB Counter AI

## Build on an Android phone (browser only)
1. On github.com, create a repository with a README.
2. Add file > Upload files > choose `mlbb-stage1.zip` > Commit.
3. Code > Codespaces > Create codespace (use the browser's desktop site).
4. In its terminal run:
   `unzip -o mlbb-stage1.zip && rm mlbb-stage1.zip && git add -A && git commit -m "Stage 1" && git push`
5. Open Actions > Build APK. When it is green, download the artifact.
6. Unzip it, tap `app-debug.apk`, and allow installs from your browser or file manager.

If the push is rejected because of the workflow file, create `.github/workflows/build.yml`
in the GitHub web editor, paste its contents, then push the rest.

Each CI build has a new debug signature: uninstall the old app before installing a new one.

## Testing Stage 1
Open the app, tap every card, and check that Back returns to the dashboard.

## Structure
    .github/workflows/build.yml
    settings.gradle.kts, build.gradle.kts, gradle.properties
    app/build.gradle.kts
    app/src/main/AndroidManifest.xml
    app/src/main/java/com/mlbbcounter/ai/  MainActivity, Screens, Theme, Feature
    app/src/main/res/

## Stages
- [x] 1 Project, dashboard, cloud build (awaiting first CI run)
- [ ] 2 Overlay and screen capture
- [ ] 3 Hero recognition
- [ ] 4 Hero database and roles
- [ ] 5 Role selection and draft tracker
- [ ] 6 Counter engine
- [ ] 7 Ban engine
- [ ] 8 Items, emblems, spells
- [ ] 9 Patch tracker and meta
- [ ] 10 Cloud updates (planned: Supabase, for relational data, row-level security and file storage)
- [ ] 11 Integration and testing
- [ ] 12 Release signing, final APK, installation
