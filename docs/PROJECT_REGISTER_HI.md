# सारथी Cartoon Movie Studio — मुख्य प्रोजेक्ट रजिस्टर
अंतिम अपडेट: 30 दिसंबर 2026
कार्य शाखा: `simple-flow-v0.38`
रिपॉजिटरी: https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio

## वर्तमान संस्करण
- ऐप संस्करण: **v0.54.0** (versionCode 54)
- v0.51 में reference image को पढ़ने योग्य bitmap के रूप में खोलने की जाँच है; बड़ी तस्वीरों को preview के लिए downsample किया जाता है।
- तस्वीर की फाइल/पढ़ने की अनुमति उपलब्ध न हो तो स्पष्ट चेतावनी दिखाई जाती है और उपयोगकर्ता मौजूदा “तस्वीर चुनें / बदलें” बटन से दूसरी तस्वीर चुन सकता है।
- URI permission save fail होने पर pending character selection reset होती है।
- v0.51 commits:
  - readable image preview: `b0d34f8183e76e3b5fb2c2ffb9d2e4f6163b2a0c`
  - bounds decode fix: `7f8de9b79c972f9d1b77f99981c238b8ca81d3b1`
  - permission failure reset: `f2c6a19b213fdcb409f42c80b81847db086b3a1c`
  - version metadata: `45130d576708b869a176e909dac755896bcdb118`
  - Home version label: `6d3bdfae9ab596d9a1433604cd5ac991a086720f`

## बिल्ड और डिवाइस टेस्ट
- v0.48 feature [52674543660 — success](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674543660), metadata [52674556311 — success](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674556311), home [52674564608 — success](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674564608).
- v0.49 feature [52674653291 — success](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674653291), metadata [52674664128 — success](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674664128), home [52674668690 — success](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674668690).
- v0.50 feature [52674763871 — success](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674763871), metadata [52674775272 — success](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674775272), home [52674780942 — success](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674780942).
- v0.51 feature build [52674967135 — in progress](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674967135); decode fix [52674976276 — queued](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674976276); permission reset [52674986426 — in progress](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674986426); version metadata [52674996672 — queued](https://github.com/mjmanjumanjeet0-svg/Sarathi-Cartoon-Movie-Studio/actions/runs/52674996672). Home label commit भी push है; उसका Actions run अभी सूची में नहीं आया।
- Vivo Y16 पर install/phone test की पुष्टि नहीं है।
- Final signed APK / release readiness घोषित नहीं है।

## पूरा हुआ (कोड में)
- v0.39 Flow-प्रेरित Home Studio और कहानी शुरू करने का UI।
- v0.40 2D cartoon, 3D cartoon और realistic visual-style चयन।
- v0.41 storyboard scene edit और reorder।
- v0.42 कुछ स्थान/समय संकेतों की rule-based पहचान।
- v0.43 character name/scene assignment continuity audit।
- v0.44 character role और permanent look/clothing profile edit।
- v0.45 scene में character profile/reference image preview।
- v0.46 missing look/reference image continuity warnings।
- v0.47 scene से character profile edit।
- v0.48 scene से character reference image choose/replace; CI build success।
- v0.49 scene से reference image remove; picker cancellation/launch failure handling; CI builds success।
- v0.50 continuity audit में missing reference image की स्पष्ट स्थिति और बिना कैरेक्टर वाले सीन की गिनती; CI builds success।
- v0.51 unreadable/missing permission image preview warning और reselect मार्ग; CI build success।
- v0.52 reference image हटाते समय persistable read permission cleanup; CI build success।
- v0.52 storyboard में reference image की स्थिति साफ हिन्दी में दिखाना: तस्वीर नहीं जोड़ी गई / उपलब्ध और खुलने योग्य / सेव है लेकिन नहीं खुल रही।

## अधूरा / आंशिक
- Story-to-scenes parsing heuristic/rule-based है, पूर्ण AI story understanding नहीं।
- Character reference image/profile सेव और preview होता है, पर AI video में automatic visual consistency लागू नहीं होती।
- Continuity audit सेव URI की मौजूदगी जाँचता है; image visual identity match नहीं जाँचता।
- Camera/VFX/music/transition अभी planning/text स्तर पर; वास्तविक cinematic rendering नहीं।
- MP4 export storyboard-card preview है, AI animated movie नहीं।
- Voice studio phone TTS पर निर्भर; per-character recorded voice workflow पूर्ण नहीं।
- v0.38 scaffold और पुराने v0.37 source के बीच पूर्ण feature parity audit बाकी है।

## अभी नहीं हुआ
- वास्तविक text-to-video / image-to-video generation engine।
- असली 2D/3D/realistic animated video rendering।
- cross-scene face/clothes/voice consistency engine।
- recorded voice capture और speaker-to-voice mapping।
- वास्तविक VFX, animated camera, compositing, sound mixing और full timeline editor।
- long-form movie render/export।
- phone पर offline AI model feasibility/performance test।
- backup/restore/version rollback/integrity security का पूर्ण end-to-end audit।
- Vivo Y16 पर install, permissions, performance, save/reopen और export testing।
- final signed release APK और user acceptance test।

## अगला काम
1. v0.51 के सभी CI build results verify करना; failure हो तो पहले fix करना।
2. reference image read success, missing file, revoked permission और oversized image के लिए automated/manual checks जोड़ना।
3. इसके बाद scene editor में image status को साफ दिखाना और जरूरत पर फिर से चुनने का आसान flow जाँचना।

## काम के नियम
- हर बदलाव के बाद commit, build, device test, blocker और next step अलग दर्ज होंगे।
- CI success को phone test या final APK नहीं माना जाएगा।
- वास्तविक AI generation जुड़ने और जाँचे जाने तक उसे उपलब्ध नहीं बताया जाएगा।
- पुराना Sarathi AI प्रोजेक्ट इस दायरे से बाहर है; उसमें कोई बदलाव नहीं करना।

### v0.51 जाँच-व्यवस्था (30 दिसंबर 2026)
- पुराने v0.51 ऐप-बिल्ड रन #52674967135, #52674976276, #52674986426 और #52674996672 सभी **success** हैं।
- Home label रन #52675001819 और रजिस्टर रन #52675021698 की स्थिति इस अपडेट के समय जाँची जा रही है।
- नया pure helper `ReferenceImageSizing` जोड़ा; preview के लिए power-of-two downsample size निकालता है।
- JUnit 4 unit-test dependency और चार tests जोड़े: छोटी तस्वीर, बड़ी landscape, बड़ी portrait और invalid dimensions।
- GitHub Actions में APK build से पहले `gradle testDebugUnitTest` चलाने का step जोड़ा। इन नए tests/workflow commits का CI परिणाम अभी pending है।
- अभी ये unit tests image file खोलने, file missing या revoked URI permission का पूरा Android integration test नहीं हैं। उन स्थितियों के manual/device checks बाकी हैं।
- Vivo Y16 phone test अभी भी confirmed नहीं है। ऐप version अभी 0.51.0 ही है; केवल test infrastructure जोड़ा गया है।

अगला कदम: नए unit-test CI run का परिणाम देखना; fail हो तो fix करना। Success पर image missing/revoked permission के Android manual checks और scene-editor status सुधारना।
- Test-infra CI परिणाम अपडेट: helper file run #52675197316 success; MainActivity integration #52675188976 और Gradle config #52675192793 failure हुए क्योंकि उन commits में helper source file उपलब्ध नहीं था (Kotlin unresolved reference)। यह failure कारण पहचान लिया गया; बाद का helper-file commit सफल है।
- Unit-test file run #52675201541, Gradle config #52675214800, workflow test-step #52675220016 और register update #52675242811 जाँच के समय in progress थे। इनका अंतिम परिणाम बाकी है।
- helper source file और उसके बाद के commits में dependency ordering सुधर गई है; अगला निर्णायक run #52675220016 / उसके बाद का workflow run है, जहाँ tests APK से पहले चलेंगे।


### v0.52.0 — रेफरेंस तस्वीर हटाने पर permission cleanup (30 दिसंबर 2026)
- तस्वीर हटाने की पुष्टि के बाद ऐप अब सेव की हुई reference URI की persistable read permission भी छोड़ने की कोशिश करता है।
- यदि permission पहले ही revoke हो चुकी हो या URI stale हो, तो exception पकड़कर project से reference हटाने की प्रक्रिया जारी रहती है।
- ऐप version metadata: **0.52.0 / versionCode 52**।
- यह बदलाव privacy/resource cleanup है; तस्वीर पढ़ने की permission failure या missing-file के वास्तविक Android integration tests अभी पूरे नहीं हुए।
- Unit tests के चारों checks सफल: #52675201541। Workflow में unit tests के बाद APK build करने वाला run #52675220016 सफल।
- नए v0.52 commits: MainActivity cleanup `bc04cfd8f5d76c2d3334c8c3b9d70e66d9fa04ff`; version metadata `519259983673a7527ce2680cf6485aabcdca7152`।
- v0.52 के लिए नवीनतम CI run अभी जाँचना बाकी है; CI success को Vivo Y16 test या release-ready APK नहीं माना जाएगा।

- बाद में run #52675365298 **success** हुआ: unit tests, debug APK build और APK artifact upload तीनों सफल। Artifact ID `18210151030`, आकार 891,763 bytes; यह v0.51/test-infrastructure SHA `87b5145879ca73c552b4a9762efc0deee6ac0b74` का debug APK है, v0.52 का नहीं।
- v0.52 MainActivity और version metadata commits के नए CI runs #52675779845 और #52675784673 अभी queued हैं; इनके परिणाम pending हैं।


### v0.52 CI और storyboard status सुधार (30 दिसंबर 2026)
- v0.52 reference permission cleanup commit #52675779845 सफल: unit tests, debug APK build और artifact upload सभी सफल।
- v0.52 version metadata commit #52675784673 सफल: unit tests, debug APK build और artifact upload सभी सफल।
- #52675817075 और #52675798064 भी सफल CI runs हैं; दोनों में test, APK build और upload steps सफल।
- Storyboard के home subtitle में संस्करण 0.52.0 दिखाया।
- Storyboard में हर assigned character के लिए reference image status अब स्पष्ट है: URI नहीं जोड़ा, image खुल रही है, या URI सेव है लेकिन image नहीं खुल रही।
- नया pure helper `ReferenceImageStatus` और तीन unit tests जोड़े। ये status text की जाँच करते हैं; Android content URI / revoked permission integration test नहीं हैं।
- नवीनतम status-UI commits: MainActivity `9bae7c543d1dc8de5e2fe16f4906818869a9f9bf`; helper `cfa26528508e17fda78024af6de83accfbc98176`; tests `df6f44a9b22a40f504231fe5abffa08f8cabba31`.
- MainActivity-only run #52676174193 में compile failure आया क्योंकि वह helper file `ReferenceImageStatus.kt` commit होने से पहले का snapshot था; log में `Unresolved reference ReferenceImageStatus` है। यह बाद के पूर्ण source snapshot का परिणाम नहीं है।
- Helper-only run #52676179418 ने tests चलाए; उसका अंतिम workflow status अलग से verify करना बाकी है।
- पूरा source snapshot (MainActivity + helper + tests) run #52676183435 **success**: unit tests, debug APK build और artifact upload सभी सफल। Artifact ID `18208598842`, size 892,315 bytes, SHA-256 `46a0fd381e644052292f5a653747d2991f90bff0693158c731fdae951388f12e`.
- Register update commit का run #52676199617 अभी चल रहा है।
- Vivo Y16 पर install/permission/manual test की पुष्टि नहीं है; final signed release APK घोषित नहीं है।

अगला कदम: stale URI और revoked permission के लिए Android integration/manual test path जोड़ना; Vivo Y16 device test की पुष्टि अलग से करनी होगी।


### v0.53.0 — reference image picker permission validation (30 दिसंबर 2026)
- Document picker से लौटे `Intent` flags अब जाँचे जाते हैं: ऐप केवल तभी persisted URI read permission माँगता है जब result में READ और PERSISTABLE दोनों grants हों।
- दोनों में से कोई grant न होने पर URI को project में सेव नहीं किया जाता; character picker की pending selection reset होती है और उपयोगकर्ता को दूसरी तस्वीर चुनने का संदेश मिलता है।
- `ReferenceImageGrantPolicy` pure helper और चार unit tests जोड़े: दोनों flags मौजूद, read flag गायब, persistable flag गायब, और कोई flag नहीं। ये policy tests हैं; Android document-provider के वास्तविक व्यवहार का integration test नहीं हैं।
- ऐप version metadata: **0.53.0 / versionCode 53**।
- CI परिणाम, artifact और SHA-256 अभी verify होना बाकी है। Vivo Y16 test, final signed APK और वास्तविक AI generation अभी भी बाकी हैं।

अगला कदम: v0.53 CI में unit tests और APK build verify करना; उसके बाद picker cancellation, missing permission और URI revoke के Android integration/manual test plan पर काम करना।


### v0.53 CI परिणाम और अतिरिक्त सुरक्षित जाँच (30 दिसंबर 2026)
- MainActivity का शुरुआती commit snapshot run #52676668212 में unit-test step पर fail हुआ; उस commit में helper file का बाद वाला commit अभी शामिल नहीं था।
- पूरे source tree वाले run #52676671877, test commit run #52676676452, version metadata run #52676680002 और register run #52676684677 सभी **success** हुए। इन runs में unit tests, debug APK build और artifact upload सफल रहे।
- v0.53 debug APK artifact ID **18209634542**, आकार **892,791 bytes**, SHA-256 **35f0b4696c95869a3722ba12985fca66fd558bcaf23e8e84accf760d0693d915**। यह debug artifact है, signed release APK नहीं।
- अतिरिक्त सुधार: अब ऐप active project और चुने हुए character की उपलब्धता पहले जाँचता है; उसके बाद ही persistable URI permission लेता है। इससे project/character उपलब्ध न होने पर अनावश्यक permission grant लेने से बचता है।
- इस अतिरिक्त MainActivity बदलाव का CI परिणाम अभी बाकी है। Android document provider का वास्तविक integration test और Vivo Y16 device test अभी भी नहीं हुए।

अगला कदम: इस अतिरिक्त MainActivity बदलाव का CI verify करना; फिर picker cancellation / revoked permission के वास्तविक Android परीक्षण के लिए instrumentation test की व्यवहार्यता जाँचना।


### v0.53.0 — Home version label और CI जाँच (30 दिसंबर 2026)
- Home screen पर पुराना संस्करण 0.52.0 दिख रहा था, जबकि ऐप metadata 0.53.0 था। इसे ठीक करके अब Home screen पर 0.53.0 दिखाया जाएगा।
- MainActivity बदलाव commit: `4bb7953cd5029c89574c497b90e2fbf0e8cc01ff`। इस commit का CI run अभी शुरू/पूरा होना बाकी है।
- पिछले permission validation के MainActivity fix run #52676960580 और register update run #52676965853 जाँच के समय दोनों in progress थे; इन्हें success नहीं माना गया है।
- Android instrumentation test अभी project में configured नहीं है: app module में फिलहाल केवल JUnit 4 unit-test dependency है, manifest में test runner नहीं है, और GitHub workflow emulator launch नहीं करता। इसलिए वर्तमान CI केवल local JVM unit tests और debug APK build करता है; picker/provider integration test का दावा नहीं किया जाएगा।
- अगला कदम: सभी pending CI runs verify करना; उसके बाद emulator-based instrumentation test जोड़ने की लागत/व्यवहार्यता तय करना। Vivo Y16 manual test अभी भी बाकी है।


### v0.53.0 — permission fix CI की पुष्टि (30 दिसंबर 2026)
- अतिरिक्त MainActivity permission-order सुधार का run #52676960580 **success**: unit tests, debug APK build और artifact upload सभी सफल। Artifact ID **18210540838**, आकार **892,805 bytes** (debug APK)।
- उस सुधार के बाद register update run #52676965853 भी **success**।
- Home screen पर संस्करण label सुधार commit `4bb7953cd5029c89574c497b90e2fbf0e8cc01ff` का run #52677127884 अभी **queued** है; इसका परिणाम आने तक इस UI बदलाव को CI-verified नहीं कहा जाएगा।


### v0.53.0 — Android instrumentation test setup (30 दिसंबर 2026)
- App module में AndroidJUnitRunner configure किया; AndroidX test runner और AndroidX JUnit dependencies जोड़ीं।
- नया Android runtime test: `app/src/androidTest/java/com/sarathi/cartoonstudio/ReferenceImageGrantPolicyInstrumentedTest.kt`। इसमें read + persistable flags साथ होने, केवल read, केवल persistable और no-flags के चार cases हैं।
- GitHub Actions workflow में Android emulator (API 29, x86_64, Pixel 2 profile) पर `gradle connectedDebugAndroidTest` चलाने का step जोड़ा।
- यह instrumentation test Android runtime पर grant-policy helper जाँचता है; **यह वास्तविक document picker/provider, URI revoke, file missing या Vivo Y16 behaviour का end-to-end test नहीं है**।
- Commits: runner/dependencies `9dcbf49f66e2dc3fd4f29b1f876a193325856e27`; instrumentation test `0b43102bcccf8eb5b35b76469dcde87831aeb7c1`; emulator workflow `394f5f09842e2f5fe7080990bc36290f7967b33f`। CI results अभी pending हैं।
- Home version label change run #52677127884, register update runs #52677138272 और #52677159792 पिछली जाँच में in progress थे; अभी final status verify करना बाकी है।
- अगला कदम: पूरे source tree के बाद वाले Actions run में unit tests, emulator instrumentation tests, APK build और artifact upload के परिणाम जाँचना; failure हो तो logs देखकर fix करना। Vivo Y16 manual test अभी बाकी है।


### v0.53.0 — कैरेक्टर स्टूडियो में रेफरेंस तस्वीर सुरक्षा सुधार (30 दिसंबर 2026)
- कैरेक्टर स्टूडियो में अब तस्वीर दिखाने से पहले वही सुरक्षित bitmap loader इस्तेमाल होता है जो storyboard में है; बड़ी तस्वीर preview के लिए downsample होती है।
- URI सेव है लेकिन तस्वीर नहीं खुलती तो साफ स्थिति/चेतावनी दिखाई जाती है।
- कैरेक्टर स्टूडियो से तस्वीर हटाते समय अब पुष्टि माँगी जाती है और सेव की हुई persistable read permission छोड़ने की कोशिश होती है।
- तस्वीर चुनने वाला ऐप न खुले तो pending character selection reset होती है और हिन्दी संदेश दिखता है।
- बदलाव commit: `0d95fd867f60ce0f871948a0e74a63ba4a5447a3`।
- इस बदलाव का CI run अभी verify होना बाकी है।
- Android emulator instrumentation workflow run #52677256364 अभी in progress है; उसमें unit tests के बाद emulator instrumentation, फिर APK build/upload होना है। यह वास्तविक document-provider end-to-end test नहीं है।
- Vivo Y16 पर वास्तविक picker, missing/revoked URI और save/reopen परीक्षण अभी बाकी हैं।

अगला कदम: नए character-studio बदलाव का CI परिणाम देखना; emulator instrumentation run का अंतिम परिणाम भी दर्ज करना।

### v0.54.0 — कैरेक्टर reference image सुरक्षा और version update (30 दिसंबर 2026)
- कैरेक्टर स्टूडियो में reference image preview अब सुरक्षित downsample bitmap loader से होता है; unreadable URI की स्पष्ट स्थिति/चेतावनी दिखाई जाती है।
- तस्वीर हटाने से पहले confirmation और persistable read permission cleanup जोड़ा गया।
- picker launch exception पर pending character selection reset होती है।
- ऐप metadata और Home label को **0.54.0 / versionCode 54** किया।
- कोड commits: character studio `0d95fd867f60ce0f871948a0e74a63ba4a5447a3`; metadata `b8afb9e6300b7e142d07012fca10bb11ef076a08`; Home label `50e1947ef638d39660e47a891216e1713278db9f`।
- metadata commit CI run #52677469081 queued है; character studio commit #52677376497 और उसका register update #52677393978 जाँच के समय in progress हैं।
- emulator workflow run #52677256364 में unit tests success हैं और Android instrumentation step चल रहा है; APK build/upload अभी pending हैं।
- instrumentation test file commit #52677247362 और runner/dependency commit #52677239350 CI success हुए हैं; emulator run का final status अलग है और अभी pending है।
- ये emulator checks केवल grant-policy helper के चार cases हैं। असली document provider, URI revoke/missing file और Vivo Y16 behaviour अभी verify नहीं हुए।
- Vivo Y16 install/manual test, final signed APK और actual AI video generation अभी बाकी हैं।

अगला कदम: v0.54 metadata/Home CI और emulator instrumentation workflow का final result जाँचना; किसी failure पर logs देखकर सुधार करना।

### CI workflow सुधार — emulator jobs की भीड़ रोकना (30 दिसंबर 2026)
- Android APK workflow में branch के अनुसार concurrency group जोड़ा: `android-apk-${{ github.ref }}`।
- उसी branch के पुराने workflow runs अब नए run के आने पर cancel होंगे, ताकि कई emulator jobs एक साथ queue होकर नवीनतम source verification को अनावश्यक रूप से धीमा न करें।
- Workflow commit: `29e3a4a412e5c4a174c59723f30aa526b2c759f0`।
- इस workflow बदलाव का नया CI परिणाम अभी verify होना बाकी है। इससे पहले v0.54 के emulator workflow और अन्य runs लंबे समय तक in progress थे; कोई APK artifact अभी उपलब्ध नहीं था।
- यह CI scheduling सुधार है, ऐप feature या फोन test नहीं।

अगला कदम: concurrency बदलाव के बाद शुरू हुए नवीनतम workflow को देखना; unit tests, emulator instrumentation, debug APK और artifact upload सभी सफल हों तभी v0.54 build को CI-success कहना।

### Reference image URI validation — अगला सुरक्षा सुधार (30 दिसंबर 2026)
- Document picker से लौटे reference image URI को सेव करने से पहले अब scheme validation जोड़ी गई है।
- केवल non-empty `content://` URI स्वीकार होगा; `file://`, `http(s)://`, खाली और malformed URI reject होंगे।
- गलत URI पर character selection reset होगी और उपयोगकर्ता को दूसरी तस्वीर चुनने का हिन्दी संदेश मिलेगा।
- नया helper: `ReferenceImageUriPolicy.kt`; सात assertions वाले पाँच unit-test समूह: `ReferenceImageUriPolicyTest.kt`।
- Commits: MainActivity validation `513396c4cf66b55c78a53af089ec750bddcdd298`; helper `6a47ad015904040f0f881c60c45b987565e0d9e1`; tests `f2c4fd67c8c26edb456b0006e4acf2b4482e1cd9`।
- यह अभी code-level validation है; CI result इस register update के समय pending है। यह real document-provider integration test या Vivo Y16 test नहीं है।
- v0.54 emulator workflow में unit tests सफल थे; emulator instrumentation step की अंतिम स्थिति और debug APK artifact अभी निर्णायक रूप से verify होने बाकी हैं।
- अगला कदम: नवीनतम source snapshot के CI में URI policy tests, emulator instrumentation, APK build और artifact upload verify करना; failure आए तो logs के आधार पर fix करना।

### Reference URI authority validation — malformed link सुरक्षा (30 दिसंबर 2026)
- URI validation को और सख्त किया: अब सिर्फ `content://` prefix काफी नहीं है; provider authority भी खाली नहीं होनी चाहिए और उसमें whitespace नहीं होना चाहिए।
- `content:///path`, `content://   /path`, खाली URI तथा गैर-content schemes reject करने के tests जोड़े।
- Helper update commit: `b181ac303e4c3162eac541a95dbcdbb298156532`।
- Test update commit: `f1b38eda85f4552dbf9b64e418d5fc3498987c38`।
- नवीनतम पूर्ण-source CI run #52678010798 की पिछली जाँच में unit tests चल रहे थे; emulator, APK build और artifact upload pending थे। नए helper/test commits के बाद अंतिम CI run की पुष्टि बाकी है।
- पुराने v0.54 runs में unit tests success थे, लेकिन emulator step लंबे समय तक in progress दिखा; इसे emulator success नहीं माना गया है।
- अगला कदम: नए source snapshot में unit tests और emulator test पूरा होने की प्रतीक्षा; फिर APK build/artifact verify करना। Vivo Y16 test और actual AI video generation अभी बाकी हैं।


### Android emulator CI boot failure और workflow सुधार (30 दिसंबर 2026)
- नवीनतम पूर्ण-source run #52678135930 असफल हुआ। Unit tests सफल थे, लेकिन emulator boot नहीं हुआ: लॉग में बार-बार `adb: device 'emulator-5554' not found` और अंत में `Timeout waiting for emulator to boot` मिला।
- इसलिए instrumentation tests execute नहीं हुए; `Build debug APK` और `Upload APK` skipped हुए। इस run में कोई APK artifact नहीं है। इसे ऐप के URI policy code की test failure नहीं माना जाएगा; यह CI emulator startup failure है।
- Workflow सुधार commit: `71aa24e68ac20e5be804b69731ff7e37850a4b26`। Runner को Ubuntu 22.04 पर pin किया, emulator को headless software graphics/no audio/no boot animation के साथ चलाने, animations disable करने, 2048M RAM/512M heap और 900-second boot timeout की settings जोड़ीं।
- सुधार के बाद का नया Actions run अभी इस register update के समय दिखाई/verify नहीं हुआ है।
- वर्तमान स्थिति: unit tests पिछले run में सफल; emulator instrumentation pending; debug APK build/upload pending; कोई verified नया artifact नहीं। Vivo Y16 manual test, final signed APK और वास्तविक AI image/video generation अभी भी बाकी हैं।
- अगला कदम: workflow सुधार वाले run में emulator boot, instrumentation, debug APK build और artifact upload अलग-अलग verify करना; emulator फिर भी boot न हो तो logs के आधार पर runner/system-image strategy बदलना।


### Android emulator CI hang और job timeout सुरक्षा (30 दिसंबर 2026)
- Workflow सुधार के बाद run #52680066745 में unit tests सफल हुए, लेकिन emulator instrumentation step कई घंटों तक `in_progress` रहा; उसके बाद APK build और upload pending ही रहे।
- Job steps का log blob GitHub से उपलब्ध नहीं हुआ (`BlobNotFound`), इसलिए emulator के अंदर की failure का कारण निश्चित नहीं किया जा सकता।
- Workflow में `timeout-minutes: 30` जोड़ा गया ताकि emulator या किसी अन्य step के अटकने पर पूरा job अनिश्चित समय तक न चलता रहे।
- Timeout safeguard commit: `fc909723cb67780785849dc874d5f9855aa17648`।
- यह workflow सुरक्षा बदलाव है, emulator test की सफलता नहीं। पुराने run #52680066745 को सफल नहीं माना गया; उसमें कोई verified APK artifact नहीं था।
- अगला कदम: timeout बदलाव और register सहित बने नवीनतम CI run में unit tests, emulator instrumentation, debug APK build और artifact upload अलग-अलग verify करना।
- अभी भी बाकी: वास्तविक document-provider end-to-end test, Vivo Y16 manual test, final signed APK तथा actual AI image/video generation।
