# सारथी कार्टून मूवी स्टूडियो — प्रोजेक्ट रजिस्टर

अंतिम अपडेट: 30 दिसंबर 2026

## नवीनतम प्रगति

| संस्करण | काम | स्थिति |
|---|---|---|
| v0.65 | saved look से मूंछ/दाढ़ी के साधारण vector cues | CI run 52708962053 सफल; artifact 18223975625; ZIP 912,337 bytes; app-debug.apk 920,060 bytes; SHA256 a82c003891e6b219f1240ebca7ef52a536de5c79d913ecd9fc07a7744926d20a |\n| v0.64 | saved look के रंग शब्द से टोपी का रंग | CI build सफल; run 52708640650; artifact 18222978783, ZIP 911,740 bytes; app-debug.apk 919,456 bytes; SHA256 9592ef8964f942e43d91368528959f6eee74c1cdb24cee63967c0d2fa4fb80b8 |
| v0.63 | saved look text से साधारण टोपी/चश्मा cues | CI build सफल; run 52708530541; artifact 18223925119, ZIP 911,152 bytes; app-debug.apk 918,852 bytes |
| v0.62 | पात्र के saved look विवरण से बालों का रंग; कपड़ों का रंग v0.61 palette से अलग | CI build सफल; run 52708212728; artifact 18222353185, ZIP 910,410 bytes; ZIP में app-debug.apk 918,128 bytes |
| v0.61 | सेव किए गए प्रति-पात्र रंग पैलेट को 2D सीन प्रीव्यू में लागू करना | दो CI builds सफल; run 52694755262 का artifact 18217915636 (909,583 bytes ZIP), run 52694759715 का artifact 18216974190 (909,584 bytes ZIP) |
| v0.60 | तीन-पात्र सीमा में पहले डायलॉग स्पीकर दिखाना; डायलॉग में मौजूद लेकिन assigned न किए गए पात्रों के expression controls और reference preview जोड़ना | CI build सफल; run 52694447347; artifact 18217251656, 908,271 bytes ZIP |
| v0.59 | असाइन किए गए पात्रों को बिना डायलॉग वाले सीन प्रीव्यू में भी दिखाना | CI builds सफल; artifacts 18216388226, 18217351135 और 18216513370 |

## v0.65 में जोड़ा गया\n\n- saved look में मूंछ/moustache/mustache शब्द से साधारण vector मूंछ।\n- saved look में दाढ़ी/beard शब्द से साधारण vector दाढ़ी।\n- CI run 52708962053 सफल; artifact ZIP 912,337 bytes; ZIP integrity PASS; `app-debug.apk` 920,060 bytes; SHA256 `a82c003891e6b219f1240ebca7ef52a536de5c79d913ecd9fc07a7744926d20a`।\n- Vivo Y16 पर परीक्षण नहीं हुआ।\n\n## v0.64 में जोड़ा गया

- saved look में रंग शब्द से टोपी का रंग चुना जाता है; अज्ञात रंग पर गहरा default।
- CI run 52708640650 सफल; artifact ZIP डाउनलोड और सूची जाँची; `app-debug.apk` 919,456 bytes; SHA256 `9592ef8964f942e43d91368528959f6eee74c1cdb24cee63967c0d2fa4fb80b8`।
- Vivo Y16 पर परीक्षण नहीं हुआ।

## v0.63 में जोड़ा गया

- saved look text में टोपी/hat/cap होने पर साधारण vector टोपी cue।
- saved look text में चश्मा/glasses/spectacles होने पर साधारण vector चश्मा cue।
- CI run 52708530541 सफल; artifact 18223925119, ZIP 911,152 bytes; `app-debug.apk` 918,852 bytes।
- Vivo Y16 पर परीक्षण नहीं हुआ।

## v0.62 में जोड़ा गया

- saved character look text से सीमित हिंदी/अंग्रेज़ी रंग शब्द पहचानकर बालों का रंग बदला जाता है।
- कपड़ों का रंग v0.61 के colorPalette से अलग रहता है।
- रंग न पहचाने जाने पर पुराना गहरा बाल रंग fallback है।
- यह procedural vector preview है; generative AI नहीं।

## v0.61 में जोड़ा गया

- कैरेक्टर स्टूडियो के saved `colorPalette` text को सीन प्रीव्यू तक भेजा जाता है।
- सीमित हिंदी/अंग्रेज़ी रंग शब्दों से प्रत्येक पात्र की कमीज़ का रंग अलग दिखता है।
- अनपहचाने रंग पर लाल fallback रहता है।
- पहला artifact डाउनलोड करके ZIP जाँचा गया: उसमें `app-debug.apk` मौजूद है; APK का आकार 917,292 bytes है।
- यह procedural 2D rendering है; वास्तविक AI video generation नहीं।

## पहले से मौजूद क्षमताएँ

- स्थानीय/procedural 2D storyboard preview और MP4 export का आधार।
- scene/dialogue preview, सीमित multi-character speaker focus।
- character reference/continuity fields और कुछ palette/style cues।
- scene-level expression override/auto keyword detection।
- प्रति-पात्र expression controls और character look fields।

## अभी अधूरा / नहीं किया गया

- वास्तविक आवाज़ से phoneme/audio-synced lip-sync।
- realistic/human-like generative video; cartoon/realistic AI generation।
- उन्नत 3D animation, विस्तृत character rigging, पूर्ण Flow-जैसा AI filmmaking।
- final APK release, performance और compatibility verification।
- Vivo Y16 पर वास्तविक install और व्यवहार परीक्षण।

## Build और test स्थिति

- v0.61 run 52694755262: CI build और artifact upload सफल; artifact 18217915636, ZIP 909,583 bytes, SHA256 `fad64010fdb57693f068d25be2f9dea5031c67c74dcc775d85dd7de00e4fc3ad`; ZIP में `app-debug.apk` 917,292 bytes।
- v0.61 run 52694759715: CI build और artifact upload सफल; artifact 18216974190, ZIP 909,584 bytes, SHA256 `11997fb6b710519fd90d69f6facb2794c0d2180c54bf579d90e2f72a0c0b4bd3`।
- v0.60 run 52694447347 सफल; artifact 18217251656, ZIP 908,271 bytes।
- v0.59 runs 52693925980, 52693936924 और 52693993064 सफल; artifacts 18216388226 (906,876 bytes), 18217351135 (906,875 bytes), 18216513370 (906,871 bytes)।
- v0.58: CI runs 52693686533 और 52693690269 सफल; artifacts 18216403158 (906,302 bytes) और 18217151942 (906,304 bytes)।
- v0.57: CI runs 52693577299 और 52693581587 सफल; APK artifact 18217272271 (904,314 bytes); run 52693603671 भी सफल।
- v0.56: CI build सफल; artifact 18215784054 (904,195 bytes)।
- Vivo Y16 पर फोन परीक्षण अभी तक नहीं हुआ। CI success को phone test या feature quality test नहीं माना जाएगा।

## v0.65 build\n\n- Branch: `v0.65-character-face-style-cues`.\n- ScenePreviewView में saved look से मूंछ और दाढ़ी के cues जोड़े गए।\n- Workflow में v0.65 branch शामिल।\n- CI run 52708962053 सफल; artifact 18223975625 डाउनलोड और ZIP integrity जाँची; `app-debug.apk` 920,060 bytes।\n- Vivo Y16 पर परीक्षण नहीं हुआ।\n\n## v0.64 build

- Branch: `v0.64-accessory-color-controls`.
- ScenePreviewView में accessoryColorFor() जोड़ा; saved look text से टोपी का रंग चुना जाता है।
- Workflow में v0.64 branch जोड़ी गई।
- CI run 52708640650 सफल; artifact 18222978783, ZIP 911,740 bytes; `app-debug.apk` 919,456 bytes; SHA256 `9592ef8964f942e43d91368528959f6eee74c1cdb24cee63967c0d2fa4fb80b8`।
- Vivo Y16 पर परीक्षण नहीं हुआ।

## v0.63 build

- Branch: `v0.63-character-accessory-preview`.
- ScenePreviewView में saved look के आधार पर hat और glasses cues जोड़े गए।
- Workflow में v0.63 branch जोड़ी गई।
- CI run 52708530541 सफल; artifact 18223925119, ZIP 911,152 bytes; `app-debug.apk` 918,852 bytes।
- Vivo Y16 पर परीक्षण नहीं हुआ।

## v0.62 build

- Branch: `v0.62-character-hair-palette`.
- ScenePreviewView में characterLooks map और hairColorFor() जोड़ा; MainActivity से saved `look` value भेजी जाती है।
- Workflow में v0.62 branch जोड़ी गई।
- CI run 52708212728 सफल; सभी 7 मुख्य steps सफल, artifact upload सहित।
- Artifact 18222353185, ZIP 910,410 bytes; डाउनलोड करके ZIP सूची जाँची, उसमें `app-debug.apk` 918,128 bytes मौजूद है।
- Vivo Y16 पर परीक्षण नहीं हुआ।

## v0.61 build

- Branch: `v0.61-character-palette-preview`.
- MainActivity और ScenePreviewView में प्रति-पात्र palette pass/render जोड़ा गया।
- Workflow में v0.61 branch शामिल।
- दोनों CI runs सफल; artifacts की जाँच ऊपर दर्ज है।
- फोन परीक्षण नहीं हुआ।

## अगला कदम

1. v0.65 में प्रति-पात्र accessory और चेहरे के style cues को और स्पष्ट करना।
2. character look text की रंग/शब्द पहचान के परीक्षण बढ़ाना।
3. जब ऐप का मुख्य फीचर सेट पूरा हो, तब ही final APK बनाकर Vivo Y16 पर install और व्यवहार परीक्षण करना।

 
## v0.66 — पात्रों की आँख और चश्मे की शैली (CI सफल; APK सत्यापित)
- Branch: `v0.66-character-eye-and-glasses-cues`.
- saved character look में बड़ी/छोटी/बंद आँख के हिंदी/अंग्रेज़ी keyword cues जोड़े।
- चश्मे के लिए चौकोर फ्रेम और मोटे फ्रेम के cues जोड़े; सामान्य गोल फ्रेम default है।
- Workflow में v0.66 branch शामिल की।
- Documentation: `docs/V0.66_CHARACTER_EYE_AND_GLASSES_CUES_HI.md`.
- तीन CI runs सफल और तीन APK artifacts ZIP integrity सहित सत्यापित; विवरण नीचे v0.66 सत्यापन अनुभाग में। Vivo Y16 पर परीक्षण नहीं हुआ।


## v0.66 — CI और APK सत्यापन अपडेट (30 दिसंबर 2026)
- Branch: `v0.66-character-eye-and-glasses-cues`.
- तीनों CI runs सफल: 52709366792, 52709371292 और 52709378976.
- तीन APK artifacts डाउनलोड करके ZIP integrity जाँची; तीनों में `app-debug.apk` मौजूद है और ZIP test PASS.
- Artifact 18223456815: ZIP 913,486 bytes; APK 921,232 bytes; APK SHA256 `ea37f1220a7d41d6670f7cb822987741bb920beceeb2bb19d47f8a750ceb6f5a`.
- Artifact 18223383427: ZIP 913,484 bytes; APK 921,232 bytes; APK SHA256 `d2523414ea822daea3ed2c7da524f6ada0793fbc0d190184aa8a96589479ee6b`.
- Artifact 18223641539: ZIP 913,483 bytes; APK 921,232 bytes; APK SHA256 `0118b9f8d0687d3f62fdb663c69d1ffa6e3db021708e4406294db0c52e58dbd3`.
- CI build और artifact सत्यापित हैं; इसका अर्थ फोन पर परीक्षण सफल होना नहीं है। Vivo Y16 पर install/व्यवहार परीक्षण अभी बाकी है।
- ऐप अभी final release नहीं है; वास्तविक generative AI video और Flow-जैसी क्षमताएँ अधूरी हैं।


## v0.67 — saved look से चेहरे का आकार (काम जोड़ा गया; CI लंबित)
- Branch: `v0.67-character-face-shape-cues`.
- saved look में "लंबा चेहरा/अंडाकार चेहरा/oval face/long face" से अंडाकार चेहरा।
- "चौकोर चेहरा/वर्गाकार चेहरा/square face/boxy face" से rounded-square चेहरा।
- कोई cue न हो तो पुराना गोल चेहरा default।
- Documentation: `docs/V0.67_CHARACTER_FACE_SHAPE_CUES_HI.md`.
- Workflow में v0.67 branch शामिल।
- CI build और APK artifact अभी लंबित; Vivo Y16 पर परीक्षण नहीं हुआ।


## v0.67 — CI और APK सत्यापन अपडेट (30 दिसंबर 2026)
- Branch: `v0.67-character-face-shape-cues`.
- CI run 52709846850 सफल; build और artifact upload दोनों सफल।
- Artifact ID: 18223603307; ZIP आकार 914,139 bytes।
- ZIP integrity test PASS; ZIP में `app-debug.apk` मौजूद है, आकार 921,856 bytes।
- Artifact ZIP SHA256: `1e7ac7aec622f9a6ef9c8eabb1ed5a18863cab54f112fb757b2df6805c02ccbb`.
- Vivo Y16 पर install/व्यवहार परीक्षण अभी बाकी है; इसे final release नहीं माना गया है।


## v0.68 — पात्रों की भौंहों की शैली (कोड/दस्तावेज़ जोड़े; CI लंबित)
- Branch: `v0.68-character-eyebrow-style-cues`.
- saved look text से मोटी, पतली और धनुषाकार भौंहों के साधारण vector cues जोड़े।
- कोई matching cue न होने पर सामान्य भौंहें default हैं।
- Documentation: `docs/V0.68_CHARACTER_EYEBROW_STYLE_CUES_HI.md`.
- Android workflow में v0.68 branch शामिल।
- CI build/APK artifact अभी सत्यापित नहीं; Vivo Y16 पर install/व्यवहार परीक्षण नहीं हुआ।


## v0.68 — CI और APK सत्यापन अपडेट (30 दिसंबर 2026)
- CI run 52710198614 सफल; build और APK upload दोनों सफल।
- Artifact ID: 18223557711; ZIP आकार 914,863 bytes; ZIP integrity test PASS।
- ZIP में app-debug.apk मौजूद है; आकार 922,572 bytes; SHA256: 0e1fb4930ddceeb8472ac3b5ab55abe87483ab7f9ae34a7bc702e1ab2e5229fe.
- यह CI build और ZIP/APK file verification है; Vivo Y16 पर install/व्यवहार परीक्षण अभी बाकी है। ऐप final release नहीं है।


## v0.69 — पात्रों की आँखों का रंग (कोड/दस्तावेज़ जोड़े; CI लंबित)
- Branch: `v0.69-character-eye-color-cues`.
- saved look text से नीली/blue, हरी/green, भूरी/brown और ग्रे/gray/grey आँखों के सीमित keyword cues जोड़े; default काला है।
- यह procedural 2D vector preview है, फोटो-आधारित पहचान या generative AI नहीं।
- Documentation: `docs/V0.69_CHARACTER_EYE_COLOR_CUES_HI.md`; Android workflow में v0.69 branch शामिल।
- CI build/APK artifact अभी लंबित; Vivo Y16 पर install/व्यवहार परीक्षण नहीं हुआ।

- Character editor में आँखों के रंग के supported शब्दों का hint जोड़ा गया; उपयोगकर्ता को cue लिखने में मदद मिलेगी।


## v0.70 — पात्रों की नाक की शैली (कोड/दस्तावेज़ जोड़े; CI लंबित)
- Branch: `v0.70-character-nose-style-cues`.
- saved look text से छोटी, गोल/button और लंबी/नुकीली नाक के सीमित हिंदी/अंग्रेज़ी cues जोड़े; default सामान्य नाक है।
- Character editor में supported शब्दों का hint जोड़ा।
- Documentation: `docs/V0.70_CHARACTER_NOSE_STYLE_CUES_HI.md`.
- Workflow में v0.70 branch शामिल।
- v0.69 CI run 52710624217 सफल; artifact 18223118426, ZIP 915,734 bytes; ZIP integrity PASS; app-debug.apk 923,464 bytes; APK SHA256 `3cd47e7f4857d5e1d004cea0ed175263bc05a76b87d5a65b4a4b7906dbba1736`।
- Vivo Y16 पर install/व्यवहार परीक्षण नहीं हुआ।
- यह procedural 2D vector preview है, generative AI नहीं।


## v0.71 — पात्रों की त्वचा के रंग के विकल्प (कोड/दस्तावेज़ जोड़े; CI लंबित)
- Branch: `v0.71-character-skin-tone-cues`.
- saved look से हल्की, गेहुँआ और सांवली त्वचा के सीमित हिंदी/अंग्रेज़ी cues; default मौजूदा रंग है।
- Character editor में उदाहरण hint जोड़ा।
- Documentation: `docs/V0.71_CHARACTER_SKIN_TONE_CUES_HI.md`.
- Workflow में v0.71 branch शामिल।
- CI/APK सत्यापन और Vivo Y16 परीक्षण लंबित।
- यह केवल procedural 2D character design है; किसी व्यक्ति की त्वचा का अनुमान या generative AI नहीं।


## v0.71 — CI और APK सत्यापन अपडेट (30 दिसंबर 2026)
- CI run 52710959567 सफल; सभी मुख्य चरण सफल, Android debug APK build और upload सहित।
- Artifact ID: 18223079027; ZIP आकार 916,617 bytes; SHA256 digest `5359edb4de26ac6b8c5ea749213d8ebf3f095547711a6f11ce38d8822ca4f6e6`।
- Artifact उपलब्ध है; ZIP डाउनलोड करके अंदर की APK integrity जाँच अभी अलग से बाकी है।
- Vivo Y16 पर install/व्यवहार परीक्षण नहीं हुआ। यह final release नहीं है।

- Artifact ZIP डाउनलोड करके जाँचा: ZIP integrity PASS; `app-debug.apk` मौजूद है, आकार 924,376 bytes; APK SHA256 `709d6a50ab6e009dbd18e5f075c541b9ff9bfcfaae94cf3d07a0073a41e8c129`।


## v0.72 — पात्रों की पोशाक शैली (कोड/दस्तावेज़ जोड़े; CI लंबित)
- Branch: `v0.72-character-clothing-style-cues`.
- saved look और स्थायी wardrobe text से शर्ट (default), कुर्ता/kurta, फ्रॉक/frock/dress और जैकेट/jacket के साधारण vector silhouette cues जोड़े।
- wardrobe text को प्रति-पात्र scene preview तक भेजा जाता है; रंग पहले से सेव character palette से आता है।
- Character editor में पोशाक के supported शब्दों का hint जोड़ा।
- Documentation: `docs/V0.72_CHARACTER_CLOTHING_STYLE_CUES_HI.md`; workflow में v0.72 branch शामिल।
- CI build/APK verification लंबित; Vivo Y16 पर परीक्षण नहीं हुआ।
- यह procedural 2D preview है, वास्तविक कपड़ा simulation या generative AI नहीं।


## v0.72 — CI और APK सत्यापन अपडेट (30 दिसंबर 2026)
- CI run 52711409796 सफल; Android debug APK build और artifact upload दोनों सफल।
- Artifact ID: 18224630802; ZIP आकार 918,068 bytes; ZIP integrity test PASS।
- ZIP में app-debug.apk मौजूद है; आकार 925,844 bytes; APK SHA256: 5b483ab04b69d57d7460632367acd3981e0d8cd2038f3511c0b8aabd4a713e2d.
- Artifact ZIP SHA256: 7eb6b83eb30a7abb23d0756fff794cf28c70287dbf9df89b8a1778f97ce9d254.
- Vivo Y16 पर install/व्यवहार परीक्षण अभी बाकी है; यह final release नहीं है।


## v0.73 — कपड़ों के पैटर्न (कोड/दस्तावेज़ जोड़े; CI लंबित)
- Branch: `v0.73-character-clothing-pattern-cues`.
- saved look/wardrobe text से धारीदार, खड़ी धारी, चेकदार और बिंदीदार कपड़े के सरल vector pattern cues जोड़े।
- नया/संपादन character dialog में pattern लिखने के लिए हिंदी hint जोड़ा।
- पैटर्न garment silhouette के भीतर clip होता है; रंग saved character palette से आता है।
- जूते/बूट/सैंडल/चप्पल और नंगे पैर के छोटे vector cues जोड़े; सीमित सफेद/भूरा/लाल/नीला footwear color cues और editor hints जोड़े।
- स्कूल बैग/backpack का छोटा vector cue और लाल/नीला/हरा रंग संकेत जोड़ा; editor hint और docs अपडेट किए।
- Documentation: `docs/V0.73_CHARACTER_CLOTHING_PATTERN_CUES_HI.md`; Android workflow में v0.73 branch शामिल।
- पहली CI run `52711691721` सफल; artifact `18225025165` डाउनलोड और ZIP integrity PASS। ZIP 919,632 bytes; `app-debug.apk` 927,408 bytes; APK SHA256 `e5bad9f7f36850a03b22bb9ea0f71bcc8c0c6763fb78cc856a319b15ac4d665c`।
- Editor hint सहित CI run `52711816244` अभी चल रही थी; footwear/backpack बदलावों के लिए नई CI run आवश्यक है। Vivo Y16 पर install/व्यवहार परीक्षण नहीं हुआ।
- यह procedural 2D preview है, वास्तविक कपड़ा simulation या generative AI नहीं।


## v0.73 — backpack सहित APK सत्यापन अपडेट (30 दिसंबर 2026)

- Backpack cue वाले source commit `93bd7f39c5fa1eb70a2d11100b6f86488b4b94b5` का CI run `52712086548` सफल।
- Build और Upload APK दोनों चरण सफल।
- Artifact ID: `18224019968`; artifact ZIP आकार 921,812 bytes; SHA256 `f3db6cc33a3de0c9f548edee978af4d253f52fb160b90fcdf1d1bc41a6086933`।
- ZIP डाउनलोड करके integrity जाँची: PASS; इसमें `app-debug.apk` 929,540 bytes है।
- इस सत्यापित build में clothing patterns, footwear और backpack source बदलाव शामिल हैं।
- Vivo Y16 पर install/व्यवहार परीक्षण अभी नहीं हुआ; यह final release नहीं है।
- अन्य editor-hint और documentation commits के CI runs `52712098307` और `52712104818` भी सफल हैं।
- नवीनतम register commit का CI run `52712162293` अभी चल रहा है; उसका परिणाम और artifact अलग से जाँचना बाकी है।


## v0.73 — नवीनतम CI build की पुष्टि (30 दिसंबर 2026)

- CI run `52712162293` पूर्ण और सफल; सभी build/upload/post steps सफल।
- Artifact ID: `18224802626`; ZIP आकार 921,860 bytes; ZIP SHA256 `79f8b4290d151f9010f271f6b7cfd5fa7063d79db4ef4d078e25223a482d5129`।
- ZIP डाउनलोड करके integrity जाँची: PASS; `app-debug.apk` 929,576 bytes।
- यह build backpack सहित v0.73 source और register update से पहले वाले source commit पर बना है; बाद का register-only दस्तावेज़ commit code नहीं बदलता।
- Vivo Y16 पर install/व्यवहार परीक्षण बाकी है। ऐप final release नहीं है।


## v0.74 — सीन में वस्तुओं के संकेत (कोड जोड़ा; CI जाँच लंबित)

- Branch: `v0.74-scene-prop-cues`.
- Scene description के हिंदी/अंग्रेज़ी शब्दों से मेज़, कुर्सी, दरवाज़ा, खिड़की, कार, फूल और बेंच के हल्के vector props जोड़े।
- Props को ScenePreviewView के Canvas पर स्थिर 2D shapes के रूप में बनाया गया; यह 3D/AI-generated objects नहीं हैं।
- Documentation: `docs/V0.74_SCENE_PROP_CUES_HI.md`.
- Source commit `5008270bc55d5b6a8ea6134ecfecbe5f2cbbdee6`; workflow commit `abdadb92d1a87fd10060ca770dce55f41ecbc19d`; docs commit `d83602c3684f44d2433c432c57fcc8ce889c31c8`.
- CI build/APK verification अभी लंबित; Vivo Y16 पर परीक्षण नहीं हुआ।
- v0.73 APK final release नहीं है; फोन पर परीक्षण और बाकी मुख्य फीचर सत्यापन अभी आवश्यक हैं।


## v0.75 — वातावरण के संकेत (कोड जोड़ा; CI लंबित)

- Branch: `v0.75-environment-cue-preview`, v0.74 से।
- Scene description के हिंदी/अंग्रेज़ी cues से पेड़, पहाड़, बादल, सूरज और नदी/तालाब/झील के साधारण 2D vector shapes जोड़े।
- Source commit: `306a0d22c5e5fd0da0587dc686db007d9926ccce`.
- Workflow commit: `0febb50eaf5ac36c5a677f6fd3137f4cc0263226`.
- Documentation commit: `775a27745e3bb2d57823d0cf715f0262fe366ee5`.
- CI build/APK जाँच लंबित; Vivo Y16 परीक्षण नहीं हुआ।
- v0.74 CI run `52712572331` की पिछली जाँच में Build debug APK चल रहा था; अंतिम नतीजा अभी सत्यापित नहीं।


### v0.75 build त्रुटि और सुधार

- पहला CI run `52712771903` compile में असफल हुआ: `ScenePreviewView.kt` में Android `Path` import नहीं था।
- सुधार commit `01d1f32a4dea80d9417527f1bce27d9142280a07`: `android.graphics.Path` import जोड़ा।
- सुधार के बाद नया CI build अभी लंबित है; APK उपलब्ध नहीं माना जाएगा जब तक build और artifact जाँच सफल न हों।


### v0.75 पर्यावरण संकेत — Build और APK जाँच सफल

- सुधार commit `01d1f32a4dea80d9417527f1bce27d9142280a07` के बाद CI run `52712929182` सफल।
- Build debug APK और Upload APK दोनों steps सफल।
- Artifact ID `18225081165`; ZIP size 924,400 bytes।
- ZIP integrity: PASS।
- `app-debug.apk`: 932,140 bytes।
- APK SHA256: `eb5899032a08b07e0ab1b5e9f860b6806f496b2bd08464795b93e3c444e24734`।
- ZIP SHA256: `803a8c20df5d5a0a96590573e677d48a4f9a705af2053cf707987a425c764f3c`।
- यह procedural 2D environment preview है; generative AI video नहीं।
- Vivo Y16 पर install, playback, export और memory/performance परीक्षण अभी बाकी हैं। यह final release नहीं है।


### v0.76 मौसम संकेत प्रीव्यू — काम शुरू

- नया branch: `v0.76-weather-cue-preview` (v0.75 से)।
- `ScenePreviewView.kt` में बारिश, बर्फ और कोहरे के सरल वेक्टर संकेत जोड़े; scene render में call जोड़ा।
- workflow में v0.76 branch शामिल।
- विवरण: `docs/V0.76_WEATHER_CUE_PREVIEW_HI.md`।
- स्रोत commit: `a402848b6b424ba3ea049962456e33e71fa2e8d2`; render call commit: `40e5196a8afa32ffa2b8aa098473960e68f9486f`; workflow commit: `7e6ae2881e31f9516852db9482ea3881a8cece9c`; docs commit: `396d2fb66a4229240946e31e2fd6ffc509078c84`।
- CI Build: लंबित; APK artifact: उपलब्ध नहीं; Vivo Y16 परीक्षण: नहीं हुआ।

### v0.75 पर्यावरण संकेत — Build और APK जाँच सफल

- CI run `52712929182` सफल; Build debug APK और Upload APK दोनों सफल।
- Artifact ID `18225081165`; ZIP 924,400 bytes; ZIP integrity PASS।
- APK 932,140 bytes; APK SHA256 `eb5899032a08b07e0ab1b5e9f860b6806f496b2bd08464795b93e3c444e24734`।
- ZIP SHA256 `803a8c20df5d5a0a96590573e677d48a4f9a705af2053cf707987a425c764f3c`।
- Vivo Y16 परीक्षण बाकी; final release नहीं।


### v0.76 मौसम संकेत — Build और APK जाँच सफल

- CI run `52713248159` सफल; Build debug APK और Upload APK दोनों सफल।
- Artifact ID `18225221560`; ZIP size 924,849 bytes।
- ZIP integrity: PASS।
- `app-debug.apk`: 932,624 bytes।
- APK SHA256: `4238cd896878658edbe9e20ea9a00841d2ee32f6276250f505068de18d80cde8`।
- ZIP SHA256: `30f3deed46d393f4559763ef4572260abccda7ce8453d949c67e41c06796e389`।
- बारिश, बर्फबारी और कोहरे के संकेतों का procedural preview build में शामिल।
- Vivo Y16 पर install, playback, export और performance परीक्षण बाकी; final release नहीं।


### v0.77 दिन/रात दृश्य संकेत — काम शुरू

- नया branch `v0.77-day-night-scene-cues`, v0.76 से बनाया।
- दृश्य विवरण में रात/रात्रि/चाँदनी/night/midnight/moonlight संकेत पर गहरा आकाश, चाँद और तारे; अन्यथा मौजूदा दिन का आकाश।
- स्रोत commit `e5d0b2f14e590a710de8f6fab5c28f568d02304e`; workflow commit `6eb9d4a977d1ae1a2e50b4e80e87653446d72241`।
- विवरण `docs/V0.77_DAY_NIGHT_SCENE_CUES_HI.md`।
- CI लंबित; APK उपलब्ध नहीं; Vivo Y16 परीक्षण नहीं हुआ।

### v0.76 मौसम संकेत — Build और APK जाँच सफल

- CI run `52713248159` सफल; Build और Upload दोनों सफल।
- Artifact ID `18225221560`; ZIP 924,849 bytes; ZIP integrity PASS।
- APK 932,624 bytes; APK SHA256 `4238cd896878658edbe9e20ea9a00841d2ee32f6276250f505068de18d80cde8`।
- ZIP SHA256 `30f3deed46d393f4559763ef4572260abccda7ce8453d949c67e41c06796e389`।
- फोन परीक्षण बाकी; final release नहीं।


### v0.77 दिन/रात दृश्य संकेत — CI और APK सत्यापन सफल

- CI run `52713579155` सफल; Build debug APK और Upload APK दोनों सफल।
- Artifact ID `18225546048`; ZIP size 925,326 bytes; ZIP integrity PASS।
- `app-debug.apk`: 933,132 bytes।
- APK SHA256: `b3c07edc5d171187819344e42e4f265b162f84579a7608868d19b3fc26777bef`।
- ZIP SHA256: `dd39e8172cbd1e8a0986961cb8a5fd81fc07f38bf614cf52e80512348b18636f`।
- दिन/रात cues वाला procedural 2D preview build में शामिल है; यह generative AI video नहीं।
- Vivo Y16 पर install, playback, export और performance परीक्षण बाकी हैं; यह final release नहीं है।


### v0.78 सुबह/शाम दृश्य संकेत — Build लंबित

- नया branch `v0.78-morning-evening-scene-cues`, v0.77 से बनाया।
- सीन विवरण में सुबह/प्रातः/सवेरा/भोर/morning/sunrise/dawn पर गुलाबी-नारंगी आकाश और क्षितिज के पास सूरज।
- शाम/संध्या/सूर्यास्त/evening/sunset/dusk पर नारंगी-लाल आकाश और नीचे सूरज। रात के cue को प्राथमिकता।
- स्रोत commit `cce456db91a2a9c843634de7911920ca4b58b82b`; workflow commit `210a1e77e2221e03b3b04fcd9d7fe0bd810e37dc`।
- विवरण `docs/V0.78_MORNING_EVENING_SCENE_CUES_HI.md`।
- CI Build/APK लंबित; Vivo Y16 परीक्षण नहीं हुआ; final release नहीं।


### v0.78 सुबह/शाम दृश्य संकेत — CI और APK सत्यापन सफल (30 दिसंबर 2026)

- Branch: `v0.78-morning-evening-scene-cues`.
- CI runs `52713929383`, `52713941776` और नवीनतम `52713950440` सफल; build और upload steps सफल।
- नवीनतम artifact ID: `18225712179`; artifact ZIP 925,965 bytes; ZIP SHA256 `d9a61ade04cfca504484f413cca7f823d87aa7ae1e7171db91f9a2d2b36e53b0`।
- ZIP integrity test PASS; `app-debug.apk` 933,732 bytes; APK SHA256 `2d6d6489827c575319fcb97dbcde413275a010c5be50300b72679fb0e9f4624d`।
- Build और APK archive सत्यापित हैं; Vivo Y16 पर install/playback/export/performance परीक्षण अभी नहीं हुआ। यह final release नहीं है।


### v0.79 — हवा और पेड़ की हल्की गति (कोड जोड़ा; CI लंबित)

- Branch: `v0.79-wind-tree-motion-cues`, v0.78 से।
- पेड़/tree cue मिलने पर पेड़ को trunk base के आसपास हल्का sway animation दिया।
- हवा/wind/breeze/windy cue मिलने पर चलती हवा की हल्की रेखाएँ जोड़ीं।
- Preview pause होने पर animation स्थिर रहती है; चलने पर frame के साथ गति होती है।
- Documentation: `docs/V0.79_WIND_TREE_MOTION_CUES_HI.md`; Android workflow में v0.79 branch शामिल।
- CI build/APK अभी लंबित; Vivo Y16 पर परीक्षण नहीं हुआ।
- यह procedural 2D animation है, वास्तविक wind simulation या generative AI नहीं।


### v0.79 — हवा और पेड़ की गति: CI/APK सत्यापन सफल (30 दिसंबर 2026)

- CI run 52714329367 सफल; Build debug APK और Upload APK दोनों सफल।
- Artifact ID 18225381710; ZIP आकार 926,358 bytes; ZIP SHA256 15c9d736f73a7dbfb2ce27978fedd2029c4ba164f3c36fe684b503162927b4b0।
- ZIP integrity test PASS; इसमें app-debug.apk 934,092 bytes मौजूद है।
- APK SHA256 5b1ee25889377e7ba27293d1923f1beb5515a5dd15cee6d4fd8f5b31387f5d62।
- यह CI build और archive/APK file verification है; Vivo Y16 पर install, playback, export और performance परीक्षण अभी बाकी है। यह final release नहीं है।


### v0.80 — कैमरा मूवमेंट संकेत (कोड/दस्तावेज़ जोड़े; CI लंबित)

- Branch: `v0.80-camera-motion-cues`, v0.79 से।
- सीन विवरण में ज़ूम इन/आउट के cues से हल्का camera zoom; कैमरा बाएं/दाएं या pan left/right से हल्का horizontal pan।
- Preview pause होने पर camera movement स्थिर रहती है।
- Documentation: `docs/V0.80_CAMERA_MOTION_CUES_HI.md`; Android workflow में v0.80 branch शामिल।
- CI build/APK सत्यापन लंबित; Vivo Y16 पर परीक्षण नहीं हुआ।
- यह procedural 2D camera effect है, वास्तविक AI video generation नहीं।


### v0.80 — कैमरा मूवमेंट संकेत: CI और APK सत्यापन सफल (30 दिसंबर 2026)

- CI run `52714624716` सफल; Build debug APK और Upload APK दोनों सफल।
- Artifact ID `18226335558`; ZIP आकार 927,319 bytes; ZIP SHA256 `65016f0cd4d792f0aa3fd87aad7d990ec2a9a191018355af309235f0d0500172`।
- ZIP integrity test PASS; इसमें `app-debug.apk` 935,036 bytes मौजूद है।
- APK SHA256 `e9d2c35d63843dc912a75f063ddc3ed85ec5d1d9aa2f92a089267a5086e30fef`।
- यह CI build और ZIP/APK file verification है; Vivo Y16 पर install, camera preview behavior, export और performance परीक्षण अभी बाकी हैं। यह final release नहीं है।



### v0.81 — सीन ट्रांज़िशन संकेत (कोड/दस्तावेज़ जोड़े; CI लंबित)

- Branch: `v0.81-scene-transition-cues`, v0.80 से।
- Scene description में fade/fade in/fade out/dissolve/विलय cues पर हल्का बदलता overlay; blackout/dip to black cues पर गहरा overlay।
- Preview pause होने पर overlay animation रुकती है।
- यह एकल सीन के procedural 2D preview में overlay है; वास्तविक multi-scene video compositor या generative AI नहीं।
- Documentation: `docs/V0.81_SCENE_TRANSITION_CUES_HI.md`; Android workflow में v0.81 branch शामिल।
- CI Build/APK सत्यापन लंबित; Vivo Y16 पर परीक्षण नहीं हुआ।



### v0.82 — कैमरा शेक संकेत (कोड/दस्तावेज़ जोड़े; CI लंबित)

- Branch: `v0.82-camera-shake-cues`, v0.81 से।
- Scene description में कैमरा हिले/कैमरा कंपन/हल्का कंपन या camera shake/shaky camera/earthquake cues पर हल्का horizontal और vertical shake।
- Preview pause होने पर shake रुकता है; प्रभाव कम रखा गया है।
- Documentation: `docs/V0.82_CAMERA_SHAKE_CUES_HI.md`; Android workflow में v0.82 branch शामिल।
- CI Build/APK सत्यापन लंबित; Vivo Y16 पर परीक्षण नहीं हुआ।
- यह procedural 2D camera effect है, वास्तविक AI video generation नहीं।


## v0.82 — CI और APK सत्यापन (30 दिसंबर 2026)
- Branch: `v0.82-camera-shake-cues`; source commit `ebb8790fe84bf4d55c8607fcca505ecdc4c84140`।
- CI run `52715478298` सफल; artifact `18225863783`, ZIP 927,968 bytes; ZIP SHA256 `553a57e038c557e4671cd6e293cd85aee35f2b1888efd713673a1bf3f634b9e3`।
- ZIP integrity PASS; `app-debug.apk` 935,712 bytes; APK SHA256 `b9cdcb3b239b786a00e494d42dc1207ea155ca900eb06246cf1c6bd16e670c37`।
- दूसरा CI run `52715467005` भी सफल; artifact `18225317900`।
- Vivo Y16 पर install/playback/export/performance परीक्षण बाकी; यह final release नहीं है।

## v0.83 — संपादन योग्य स्टोरीबोर्ड टाइमलाइन (कोड और दस्तावेज़ जोड़े; CI लंबित)
- Branch: `v0.83-editable-storyboard-timeline`, v0.82 से।
- स्टोरीबोर्ड में scene-by-scene timeline summary जोड़ी; हर सीन का default duration 4 सेकंड।
- प्रत्येक सीन की अवधि 1–30 सेकंड के बीच −1/+1 सेकंड बटन से बदली जा सकती है; बदलाव project में save होते हैं।
- प्रत्येक सीन का अनुमानित start/end और कुल अनुमानित अवधि दिखाई देती है।
- यह planning timeline है; अभी multi-scene playback/compositing या MP4 export duration पर लागू नहीं।
- Documentation: `docs/V0.83_EDITABLE_STORYBOARD_TIMELINE_HI.md`.
- CI build/APK सत्यापन लंबित; Vivo Y16 परीक्षण नहीं हुआ।


## v0.83 — CI और APK सत्यापन अपडेट (30 दिसंबर 2026)

- Branch: `v0.83-editable-storyboard-timeline`.
- CI run `52716043235` और `52716032590` दोनों सफल; Android debug APK build और artifact upload पूरे हुए।
- सत्यापन के लिए artifact `18225029204` डाउनलोड किया गया; ZIP आकार 929,252 bytes; ZIP SHA256 `a15a2c5ff596af114ec43c8f3c5d7700e39668685bc2156de0e818bcb4196eea`।
- ZIP integrity test PASS; इसमें `app-debug.apk` 936,984 bytes है; APK SHA256 `e540564509a6833accf9d55116e9fd7d87aa6ccb2126c2d3a4d98837cf30b261`।
- दूसरा सफल artifact `18224764754` भी उपलब्ध है; ZIP आकार 929,250 bytes।
- CI और ZIP/APK file verification सफल है; Vivo Y16 पर install, timeline व्यवहार, playback, export और performance परीक्षण अभी नहीं हुआ।
- Timeline अभी planning summary है; scene duration को वास्तविक multi-scene playback और MP4 export timing से जोड़ना बाकी है।
- यह final release नहीं है; user को intermediate APK डाउनलोड करने की आवश्यकता नहीं।


## v0.83 — MP4 export में scene duration जोड़ना (30 दिसंबर 2026)

- `StoryboardVideoExporter.kt` में हर scene के `durationSeconds` को पढ़ना जोड़ा; पुरानी project files में default 4 सेकंड और सीमा 1–30 सेकंड है।
- अब प्रत्येक सीन के लिए चुनी अवधि × 24 FPS के अनुसार frame count बनेगा; पहले exporter हर सीन को स्थिर 4 सेकंड render करता था।
- Source commit: `e0ddc808eadfa0e22197294026365fd24d6a84bc`; docs commit: `1c7a228f80711c781611825dd3916baef0464737`.
- इस नए बदलाव का CI build अभी लंबित है; सफल v0.83 artifact 18225029204 पुराने exporter बदलाव से पहले का है और इसे इस integration का प्रमाण नहीं माना जाएगा।
- Vivo Y16 पर export-duration और playback परीक्षण बाकी हैं।


## v0.83 — MP4 duration integration build fix (30 दिसंबर 2026)

- पहले CI run `52716933915` में Kotlin compile failure आया: `Scene` constructor को `durationSeconds` नहीं दिया गया था; इसलिए उस run में APK बना/अपलोड नहीं हुआ।
- सुधार commit `a5145b235b8e4017a4cde250f11d22ac4cb72557`: scene JSON से `durationSeconds` पढ़कर 1–30 सेकंड clamp किया; पुराने प्रोजेक्ट में default 4 सेकंड। प्रत्येक scene के लिए frame count अब चुनी अवधि × 24 FPS है।
- सुधार के बाद नया CI run स्वतः शुरू होना चाहिए; उसकी build और artifact जाँच अभी लंबित है।
- Vivo Y16 पर वास्तविक export/playback जाँच बाकी है; final release नहीं।


## v0.83 — MP4 duration integration build verification (30 दिसंबर 2026)

- सुधार commit `a5145b235b8e4017a4cde250f11d22ac4cb72557` के बाद CI run `52717301033` सफल; Build debug APK और Upload APK दोनों सफल।
- Artifact ID `18227415162`; ZIP 929,349 bytes; ZIP SHA256 `26a4a5a087d41ded92dbdf02d9295bb3db7b22be7c96304679e54f2821257462`; ZIP integrity PASS।
- ZIP में `app-debug.apk` मौजूद; आकार 937,100 bytes; APK SHA256 `c8ae891b5eb1a99459bbe8d9c4592768553f2358e5dffb4e15a9345e3da462b4`।
- अब exporter JSON से प्रति-सिन duration पढ़ता है; पुरानी project files में default 4 सेकंड और सीमा 1–30 सेकंड है; frames की संख्या duration × 24 FPS के अनुसार बनती है।
- यह CI build और ZIP/APK file verification है। Vivo Y16 पर install, अलग-अलग duration के साथ वास्तविक MP4 export, playback और performance परीक्षण बाकी हैं।
- ऐप final release नहीं है; यह procedural 2D exporter है, वास्तविक generative AI/Google Flow जैसी video generation नहीं।
- विस्तृत रिकॉर्ड: `docs/V0.83_MP4_DURATION_BUILD_VERIFICATION_HI.md`।


## v0.84 — MP4 export preflight summary (30 दिसंबर 2026)

- Branch: `v0.84-export-preflight-summary`.
- MP4 export शुरू करने से पहले confirmation dialog में scene count, total duration, estimated frame count at 24 FPS और 1280×720 output दिखाने का UI जोड़ा।
- खाली storyboard पर export शुरू करने के बजाय संदेश दिखता है। लंबी export के समय और storage की जरूरत के बारे में चेतावनी दी जाती है।
- यह केवल export से पहले की जानकारी है; वास्तविक MP4 render success या फोन performance का परीक्षण नहीं।
- Documentation: `docs/V0.84_EXPORT_PREFLIGHT_SUMMARY_HI.md`.
- CI build/APK verification अभी लंबित; Vivo Y16 पर install/export परीक्षण नहीं हुआ। ऐप final release नहीं है।


## v0.84 — CI और APK archive सत्यापन (30 दिसंबर 2026)

- Branch `v0.84-export-preflight-summary`; CI run `52717826041` सफल; build और artifact upload सफल।
- Artifact `18226903359`; ZIP 930,234 bytes; ZIP SHA256 `84da550c5e081b60f0b3b9e4bf0378536bf82c7989abef3a05a35dd738c76b4c`।
- ZIP integrity test PASS; इसमें `app-debug.apk` 937,972 bytes है; APK SHA256 `b5eafd74fd92274cd187f3c150d5ba0db97af4955916c1449c11be84160f6e29`।
- अतिरिक्त CI runs `52717836602` और `52717848786` में भी build और artifact upload सफल/पूरा हुआ; उनके artifacts `18226614531` और `18227012851` उपलब्ध हैं।
- CI build और ZIP/APK file verification सफल है; Vivo Y16 पर install, MP4 export, playback, storage और performance परीक्षण अभी नहीं हुआ। यह final release नहीं है।


## v0.85 — MP4 export storage preflight (30 दिसंबर 2026)

- Branch: `v0.85-export-storage-preflight`, v0.84 से।
- Export confirmation में उपलब्ध storage और अनुमानित MP4 आकार दिखाने का काम जोड़ा।
- अनुमान 3 Mbps target bitrate पर 20% margin सहित है; यह वास्तविक आकार की गारंटी नहीं।
- अनुमानित आकार के बाद लगभग 50 MB reserve न बचे तो चेतावनी दिखाई जाती है; export block नहीं होता।
- Frame count calculation को Long में बदला।
- Documentation: `docs/V0.85_EXPORT_STORAGE_PREFLIGHT_HI.md`.
- CI build/APK verification लंबित; Vivo Y16 पर install/export/playback/storage/performance परीक्षण नहीं हुआ।
- यह preflight सुविधा है, MP4 export की सफलता का प्रमाण नहीं; final release नहीं।


## v0.86 — MP4 export progress feedback (30 दिसंबर 2026)

- Branch: `v0.86-export-progress-feedback`, v0.85 से।
- Exporter हर लगभग एक सेकंड में rendered frame count और total frames का progress callback देता है।
- UI में horizontal progress dialog दिखता है; success/failure पर dialog बंद कर परिणाम या error दिखाया जाता है।
- प्रतिशत केवल frame rendering को दर्शाता है; अंतिम encoder/muxer finalize चरण का सटीक progress नहीं।
- Documentation: `docs/V0.86_EXPORT_PROGRESS_FEEDBACK_HI.md`.
- CI build/APK verification pending; Vivo Y16 पर install, real MP4 export, playback और performance test बाकी।
- यह procedural 2D export सुविधा है; generative AI video नहीं और final release नहीं।


### v0.85 CI/APK verification follow-up

- CI run `52718238382` completed the APK build and uploaded artifact `18225709695`.
- Artifact ZIP: 930,907 bytes; ZIP integrity PASS; SHA256 `b2e6003f48c00241c95d14025ad8be368e7c97c1049f097ea1a63296f4d5e445`.
- APK `app-debug.apk`: 938,660 bytes; SHA256 `89c6439f707501974dc530c1a8325da7873540e7192cf22e402b69f9418bb42e`.
- This verifies the CI artifact only. Vivo Y16 installation and real MP4 export/storage tests remain pending.


### v0.86 CI compile failure and fix

- CI run `52718368731` failed at Kotlin compile: `ProgressDialog.max` expects Int, while total frame count is Long.
- Fixed by using a 0–1000 progress scale and converting the callback frame ratio to that range. Displayed frame counts remain actual counts.
- Fix commit: `65307fa1c979356ccfda82d475de563d80d4222f`. Rebuild pending.


### v0.86 CI और APK archive सत्यापन (30 दिसंबर 2026)

- सुधार commit `65307fa1c979356ccfda82d475de563d80d4222f` के बाद CI run `52719332405` सफल; Build debug APK और Upload APK दोनों सफल।
- Artifact ID `18227826624`; ZIP आकार 932,041 bytes; ZIP SHA256 `05351c0fa4fbd79c4247e20a7d1624130dda4cbe9424a6691a26180921808c7e`।
- ZIP integrity test PASS; इसमें `app-debug.apk` 939,824 bytes मौजूद है।
- यह CI build और archive verification है। Vivo Y16 पर install, वास्तविक MP4 export, playback, progress accuracy और performance परीक्षण अभी बाकी हैं। ऐप final release नहीं है।


## v0.87 — MP4 export रद्द करने का विकल्प (30 दिसंबर 2026)

- Branch: `v0.87-cancel-mp4-export`, v0.86 से।
- Export progress dialog में “रद्द करें” बटन जोड़ा; cancellation flag को exporter तक भेजा जाता है।
- Exporter frame loop और encoder finalize loop में cancellation जाँचता है।
- रद्द होने पर cleanup path codec/muxer release करता है और अधूरी output URI/file हटाने की कोशिश करता है।
- Source changes और documentation commit किए गए; CI run 52719676724 सफल हुआ और APK upload भी पूरा हुआ।
- Artifact ID 18226704228; ZIP आकार 932,879 bytes; ZIP SHA256 abf2e886c8c24a4800bd4d16df63bd4f8217bfb8e02d17e1868a01ed398ee864; ZIP integrity PASS।
- ZIP में app-debug.apk 940,656 bytes मौजूद; APK SHA256 8b90f8a1b0f2dc8d0020687c5d81d162b8b6d20952c97f2e79c79af18d56fd41।
- यह CI build और archive/APK file verification है; Vivo Y16 पर install, cancellation behavior, cleanup, normal MP4 export, playback और performance परीक्षण बाकी हैं। यह final release नहीं है।
- Vivo Y16 पर cancellation, cleanup, normal MP4 export, playback और performance परीक्षण बाकी हैं। यह final release नहीं है।
- विस्तृत विवरण: `docs/V0.87_CANCEL_MP4_EXPORT_HI.md`।


## 31 दिसंबर 2026 — उपयोगकर्ता द्वारा भेजे MP4 का वास्तविक आउटपुट निरीक्षण

- उपयोगकर्ता ने `Sarathi_Cartoon_Animation_20261230_155307.mp4` भेजा।
- मीडिया निरीक्षण: H.264 video stream, 1280×720, लगभग 17.02 सेकंड; कोई audio stream मौजूद नहीं।
- उपयोगकर्ता ने पात्र के पैर/निचले शरीर के अस्पष्ट होने और आवाज़/बैकग्राउंड ध्वनि न होने की शिकायत की; यह रिपोर्ट वीडियो निरीक्षण से मेल खाती है।
- निष्कर्ष: वर्तमान exporter आउटपुट में ऑडियो ट्रैक नहीं है; dialogue/ambience/music वास्तविक रूप से mux नहीं होते। 10-मिनट की कहानी अपने-आप 10-मिनट के वीडियो में नहीं बदली—भेजा गया आउटपुट लगभग 17 सेकंड है।
- अगली प्राथमिकताएँ: (1) character full-body framing और leg/foot rendering सुधारना, (2) audio pipeline को अलग से डिजाइन/implement करना—dialogue TTS, ambience/music sources और MP4 muxing सहित, (3) scene-duration/total-duration validation, (4) हर बदलाव पर CI तथा फोन पर पुनः परीक्षण।
- सावधानी: केवल scene text में ध्वनि का सुझाव लिखना ऑडियो बनाना नहीं है। जब तक वास्तविक audio stream जाँची न जाए, आवाज़/संगीत सुविधा को पूर्ण न बताया जाए।
- अभी कोई नया APK या फोन पर सुधार सत्यापित नहीं हुआ है।


## v0.87 — CI build verification update (31 दिसंबर 2026)

- Latest register/source commit `cd998fb0ead409d99b6c0ee4be813a029f5c5634` पर GitHub Actions run `52896697576` completed with conclusion `success`।
- Artifact ID `18301547870`; artifact ZIP size 932,881 bytes; GitHub artifact digest `sha256:95363b912f520996cb297b6b4474f983f182963ec7e683048ba0b4860d8c1e3c`।
- CI build और artifact upload सफल हैं। ZIP के अंदर APK की अलग integrity जाँच और Vivo Y16 पर install/export/cancel/playback test अभी बाकी हैं।
- यह final release नहीं है।

## v0.88 — MP4 में पैरों और जूतों की दृश्यता (31 दिसंबर 2026)

- Branch: `v0.88-avatar-feet-framing`, v0.87 से।
- उपयोगकर्ता के MP4 निरीक्षण में पैरों/जूते अस्पष्ट दिखने के बाद exporter के `drawStyledAvatar()` में leg endpoints अलग किए और दोनों पैरों के लिए अलग vector shoes तथा sole lines जोड़ीं।
- `ScenePreviewView.drawPerson()` में भी दोनों पैरों के नीचे जूते जोड़े; walk/run preview में जूते पैर के swing के साथ चलते हैं।
- बदलाव MP4 export और live storyboard preview दोनों में है।
- Live preview में पात्र को ground contact point के आसपास 1.32× scale किया, ताकि छोटा दिखने वाला शरीर अधिक स्पष्ट हो; पैर/जूते जमीन के contact point के साथ बने रहें।
- Documentation: `docs/V0.88_AVATAR_FEET_FRAMING_HI.md`।
- Workflow में v0.88 branch जोड़ी गई।
- Latest preview scale change commit `fceb1ab6a09c990e59d5e6db44c925d37f43fc90` पर CI run `52897247019` सफल; artifact ID `18302540301`, ZIP आकार 932,995 bytes, artifact digest `sha256:a9e13a330dd70d7e9eb12e4d4f94e4bc1f1c1465c826bd6c4a5c3c79ed870ac0`। यह APK artifact upload का प्रमाण है; ZIP के अंदर APK की अलग integrity जाँच और फोन पर परीक्षण बाकी।
- पहले के intermediate CI artifacts: `18301114652`, `18301828253`, `18302135808`।
- Vivo Y16 पर install, export, playback, framing और performance परीक्षण बाकी हैं।
- Audio/TTS/music अभी इस बदलाव में शामिल नहीं; पिछले user MP4 में audio stream नहीं थी। इसे ठीक हुआ नहीं माना जाएगा।
- ऐप अभी final release नहीं है और अभी भी procedural 2D renderer है, वास्तविक generative AI/Google Flow जैसा video generator नहीं।


## v0.89 — ऑफलाइन MP4 ऑडियो पाइपलाइन की तकनीकी योजना (31 दिसंबर 2026)

- `StoryboardVideoExporter` का निरीक्षण किया: वर्तमान exporter में AVC video encoder और MediaMuxer video track है; audio encoder/track/sample writing नहीं है।
- इसलिए scene dialogue text से अभी वास्तविक आवाज़ नहीं बनती और MP4 में audio stream नहीं आती।
- अगला चरण दस्तावेज़ित: Android on-device TTS availability, dialogue staging, AAC encoding, audio/video timestamps, MediaMuxer में दोनों tracks, local ambience/music और cancel cleanup।
- स्वीकृति जाँच में MP4 audio stream, Hindi dialogue playback, sync, duration, cancellation cleanup और Vivo Y16 पर वास्तविक playback शामिल हैं।
- Documentation: `docs/V0.89_AUDIO_PIPELINE_PLAN_HI.md`.
- यह केवल तकनीकी योजना है; TTS/AAC/audio muxing अभी implement नहीं हुआ। कोई audio feature complete नहीं माना जाएगा।


### v0.89 — Hindi TTS readiness सुधार

- Voice Studio में TTS initialization को संभाला; Hindi locale support missing/unsupported होने पर अब default language में चुपचाप fallback नहीं होगा।
- Hindi TTS तैयार होने तक repeated tap पर स्पष्ट संदेश; engine/voice अनुपलब्ध होने पर कारण बताने वाला संदेश।
- TTS preview और MP4 audio export को अलग रखा है: इस बदलाव से MP4 में audio track नहीं जुड़ता।
- Source commit: `1c8bc8646faef07c2f5aefe96d71a45f046a17a7`.
- CI run इस commit पर अभी प्राप्त/सत्यापित नहीं; फोन पर हिंदी voice परीक्षण बाकी।


### v0.88 CI verification — latest framing source commit

- Source commit `fceb1ab6a09c990e59d5e6db44c925d37f43fc90` पर run `52897247019` completed success; Build debug APK और Upload APK steps दोनों सफल।
- Artifact ID `18302540301`; ZIP 932,995 bytes; digest `sha256:a9e13a330dd70d7e9eb12e4d4f94e4bc1f1c1465c826bd6c4a5c3c79ed870ac0`।
- यह CI build/artifact upload verification है। APK archive की अलग integrity जाँच, Vivo Y16 installation और वास्तविक MP4 playback अभी बाकी हैं।


### v0.89 — MP4 ऑडियो स्थिति स्पष्ट करना

- MP4 export confirmation स्क्रीन पर स्पष्ट चेतावनी जोड़ी: वर्तमान MP4 में dialogue audio और background music शामिल नहीं हैं; output silent होगा।
- Voice Studio में अलग से TTS dialogue सुनना MP4 audio export के समान नहीं है।
- Source commit: `8b031a105849553a16a249db712b302dbe55637c`.
- CI run और फोन पर UI परीक्षण अभी बाकी।


### v0.89 — टाइमलाइन अवधि MP4 export में लागू

- Exporter अब `plannedDurationSeconds` लेता है; fallback में पुराना `durationSeconds`; scene सीमा 1–600 सेकंड।
- MP4 export preflight की duration और file-size estimate भी planned duration से match की।
- इससे 10 मिनट की planned timeline अब केवल स्क्रीन पर दिखने के बजाय export duration calculation में भी उपयोग होगी। यह लंबे वीडियो के render time/storage को बढ़ाएगी और अभी भी procedural visual preview है; full story motion/audio generation नहीं।
- Source commits: `7389763d53b70a58c6acf857994442e5ae921963`, `ffc6805adf9e80ead846a588ef57e6e305b4e7ed`.
- CI/phone tests pending; MP4 audio pipeline अभी implement नहीं हुई।


### v0.89 CI परिणाम — TTS readiness और silent-export warning

- Run `52897389246` सफल; artifact `18302392198`, ZIP 933,225 bytes, digest `sha256:c7e5bd8d974754fabe42bc8db4f0a95ee098f5073fc3f06d2ed0856c2999a574`.
- Run `52897409241` सफल; artifact `18302455424`, ZIP 933,223 bytes, digest `sha256:3852b9504da1136a755845964eb7c9bf05373664094df80f44429b4b8835a54d`.
- Run `52897502136` सफल; artifact `18301931886`, ZIP 933,343 bytes, digest `sha256:c18ab78749fa3671d3aabecdd4ae8e611d47345fd2217bab18ca32a6cf34cdb8`.
- ये artifacts TTS readiness और silent MP4 warning वाले intermediate source commits के हैं। नवीनतम planned-duration बदलाव का CI run `52897627973` भी सफल हुआ।
- तीनों CI सफल होने से Vivo Y16 पर TTS, video duration, audio, playback या performance की पुष्टि नहीं होती।


### v0.89 CI परिणाम — planned timeline duration (31 दिसंबर 2026)

- Source commit `ffc6805adf9e80ead846a588ef57e6e305b4e7ed` पर CI run `52897627973` सफल; Build debug APK और Upload APK दोनों सफल।
- Artifact ID `18302094044`; ZIP आकार 933,359 bytes; digest `sha256:f1bfd6624a1316af71b3b416ddf3d648f0719228a6b33292ec65b9889114c4cf`।
- यह CI build और artifact upload की पुष्टि है; APK के अंदर की अलग integrity जाँच और Vivo Y16 पर install/10-मिनट export/playback/performance परीक्षण अभी बाकी हैं।
- Duration code अब planned timeline के आधार पर frame count बनाता है, लेकिन इससे अपने-आप कहानी के अनुसार नए दृश्य/गतियाँ/आवाज़ उत्पन्न नहीं होतीं। वर्तमान exporter procedural 2D visuals है और MP4 में audio track अभी नहीं है।


### v0.90 — स्टोरीबोर्ड टाइमलाइन में planned duration दिखाना (31 दिसंबर 2026)

- पहले स्टोरीबोर्ड टाइमलाइन UI पुराने `durationSeconds` (1–30 सेकंड) को दिखा रही थी, जबकि MP4 exporter `plannedDurationSeconds` (1–600 सेकंड) पढ़ता है। इससे स्क्रीन पर दिखने वाली अवधि और export अवधि अलग हो सकती थी।
- अब स्टोरीबोर्ड टाइमलाइन प्रत्येक सीन के लिए वही `plannedDurationSeconds` प्राथमिकता से दिखाती है जो MP4 exporter उपयोग करता है; पुराना duration केवल fallback है।
- UI पर स्पष्ट नोट जोड़ा कि अभी दृश्य procedural 2D animation हैं, कहानी के हर वाक्य के लिए अलग AI-generated shot नहीं बनता।
- Source commit: `34c7c822334511bc104fba5d9abfbbf9170b2823`।
- CI workflow में `v0.90-planned-timeline-display` branch जोड़ी गई। CI परिणाम अभी pending; फोन पर timeline और export अवधि की तुलना बाकी।


### v0.90 — CI और APK archive सत्यापन (31 दिसंबर 2026)

- Source/register commit `90571ea69970ae6d3caa139ac4fdadda549e08c8` पर CI run `52897854832` completed success; Build debug APK और Upload APK दोनों सफल।
- Artifact ID `18301873844`; ZIP आकार 932,964 bytes; GitHub digest `sha256:0a6cc13e3e86d23f946fdde7b2909f06fb9a5e8d17a4713bd1f3f08ea991d11f`।
- ZIP डाउनलोड करके integrity जाँची: ZIP test PASS; इसमें `app-debug.apk` मौजूद है, आकार 940,768 bytes। डाउनलोड किए गए ZIP का SHA256 GitHub digest से match हुआ।
- CI build और archive/APK file verification सफल हैं; Vivo Y16 पर install, timeline display, वास्तविक MP4 duration, playback, audio और performance परीक्षण अभी बाकी हैं। इसे final release या फोन पर सफल परीक्षण नहीं माना जाएगा।


## v0.91 — ऐप संस्करण संख्या का मिलान (31 दिसंबर 2026)

- Android Gradle metadata में versionCode को 91 और versionName को 0.91.0 किया।
- होम स्क्रीन पर दिखने वाला ऐप संस्करण भी 0.91.0 किया, ताकि स्क्रीन और Android package metadata में अलग-अलग पुराने version न दिखें।
- Branch: `v0.91-version-label-sync`। Workflow में branch trigger जोड़ा गया।
- यह version-label/metadata consistency सुधार है; इससे नया audio feature नहीं जुड़ता। MP4 audio track अभी भी implement नहीं हुआ है।
- CI build और APK archive verification लंबित; Vivo Y16 पर परीक्षण नहीं हुआ।


### v0.91 — CI और APK archive सत्यापन (31 दिसंबर 2026)

- Branch: `v0.91-version-label-sync`; CI run `52900095180` completed success; Build debug APK और Upload APK दोनों सफल।
- Artifact ID: `18303502002`; ZIP आकार 933,002 bytes; GitHub digest `sha256:3b0b387442a1401c70995e1cdeb0da726363ad920a41048b52d0e5cef8dfcc52`।
- ZIP डाउनलोड करके integrity test PASS; ZIP में `app-debug.apk` मौजूद, आकार 940,768 bytes; डाउनलोड किए गए ZIP का SHA256 GitHub digest से match हुआ।
- CI build और APK archive verification सफल हैं। Vivo Y16 पर install, version label, timeline, 10-मिनट export, audio, playback और performance परीक्षण अभी बाकी हैं।
- यह final release नहीं है। MP4 में वास्तविक dialogue/background audio अभी नहीं जुड़ा है; procedural 2D renderer को generative AI video न समझें।


## v0.92 — सीन के सभी संवादों का क्रमिक कैप्शन (31 दिसंबर 2026)

- MP4 exporter पहले हर सीन से केवल पहला dialogue entry पढ़ता था; अब सभी non-empty dialogue entries speaker नाम सहित रखता है।
- कैप्शन लगभग हर 4 सेकंड पर अगले संवाद पर बदलता है, ताकि एक सीन में कई संवाद हों तो वे भी दृश्य में दिखें।
- Source commit: `1595f9e2d83d8893ed4227862c77b615cdbb547f`; branch: `v0.92-dialogue-caption-sequencing`.
- Documentation: `docs/V0.92_DIALOGUE_CAPTION_SEQUENCING_HI.md`.
- यह दृश्य caption सुधार है, वास्तविक TTS/AAC audio या background music नहीं। लंबे संवाद 76 अक्षरों पर कट सकते हैं और fixed 4-second timing वास्तविक speech duration नहीं है।
- CI build/APK verification और Vivo Y16 पर MP4 export परीक्षण pending।


### v0.92 — ऐप संस्करण संख्या का मिलान

- Android package metadata: `versionCode = 92`, `versionName = 0.92.0`.
- Home screen version label भी `0.92.0` किया।
- यह केवल version consistency है; audio pipeline इससे पूरी नहीं होती।


### v0.92 — CI और APK archive सत्यापन (31 दिसंबर 2026)

- CI run `52900385159` completed success; Build debug APK और Upload APK दोनों सफल।
- Artifact ID: `18302168967`; ZIP आकार 933,411 bytes; GitHub digest `sha256:a86bcc5ad5796fe2b835f3e223e9562174d6ef7554c8d56a2c4950f2e07d6bd3`।
- ZIP डाउनलोड करके integrity test PASS; ZIP में `app-debug.apk` मौजूद, आकार 941,228 bytes; डाउनलोड किए गए ZIP का SHA256 GitHub digest से match हुआ।
- यह CI build और archive/APK file verification है। Vivo Y16 पर install, v0.92 version label, सभी-dialogue captions, MP4 duration/playback और performance परीक्षण अभी बाकी हैं।
- MP4 में वास्तविक dialogue TTS, AAC audio track और background music अभी नहीं हैं। यह final release नहीं है।


## v0.93 — संवाद कैप्शन का समय और लंबा पाठ (31 दिसंबर 2026)

- हर सीन की कुल timeline अवधि को सभी संवादों में बाँटा; कैप्शन अब fixed 4-second loop के बजाय क्रम से आगे बढ़ता है और अंतिम संवाद सीन के अंत तक रहता है।
- कैप्शन को दो पंक्तियों में दिखाने का प्रयास; कुल अधिकतम 124 अक्षर, इससे लंबे संवाद अभी भी कटेंगे।
- Source commit: `ac5dbfec9aeaa7e14ab1dd0166e1e57b377852d7`.
- Documentation: `docs/V0.93_DIALOGUE_CAPTION_DURATION_WRAP_HI.md`.
- App version metadata और home label को `0.93.0` / versionCode 93 किया।
- यह केवल दृश्य caption timing/layout सुधार है; वास्तविक TTS, AAC audio track, lip-sync या background music अभी नहीं जोड़े गए।
- CI build/APK verification लंबित; Vivo Y16 पर install/export/playback परीक्षण नहीं हुआ। ऐप final release नहीं है।


### v0.93 — CI workflow trigger सुधार स्थिति (31 दिसंबर 2026)

- पहले CI trigger list में v0.93 branch गलत YAML पंक्ति में जुड़ गई थी; इसी कारण runs 52901759528, 52901768817, 52901776706, 52901788694 और 52901799964 workflow parse/start स्तर पर fail हुए; कोई APK artifact नहीं बना।
- YAML trigger list को सही करके v0.93 branch उसी सूची के अंदर जोड़ी गई। सुधार commit: `3541f6d1fab2dc2ea3307495040f25d55bfb9bc6`.
- सुधार के बाद नया CI run `52901823415` (run 408) queue में है। Build outcome और APK artifact अभी उपलब्ध नहीं; अगला कदम इस run को पूरा होने तक जाँचना है।
- पहले के failed runs को सफल build नहीं माना जाएगा।


### v0.93 — CI और APK archive सत्यापन (31 दिसंबर 2026)

- CI run `52901823415` (run 408) completed success; Build debug APK और Upload APK दोनों सफल।
- Artifact ID: `18304440436`; ZIP आकार 933,665 bytes; GitHub digest `sha256:f52f82fe5bcfad710c951679a1ddcb2b1ec359c04f946bbf331a5bde7bbbc358`।
- Artifact ZIP डाउनलोड किया; ZIP integrity test PASS; इसमें `app-debug.apk` मौजूद है, आकार 941,472 bytes; डाउनलोड किए गए ZIP का SHA256 GitHub digest से match हुआ। APK स्वयं ZIP container integrity test भी PASS।
- CI build और APK archive/file verification सफल हैं। Vivo Y16 पर install, संवाद कैप्शन, लंबा MP4 export, audio और playback परीक्षण अभी बाकी हैं।
- यह final release नहीं है। MP4 में वास्तविक dialogue TTS, AAC audio track और background music अभी नहीं हैं; procedural 2D animation को generative AI video न समझें।


## v0.94 — हिंदी TTS retry और engine cleanup (31 दिसंबर 2026)

- Branch: `v0.94-hindi-tts-retry-cleanup`, v0.93 से।
- Voice Studio में TTS initialization fail होने या हिंदी voice unsupported/missing होने पर पुराने unusable TextToSpeech engine को shutdown करके reference साफ किया जाता है; अगली कोशिश में नया initialization attempt हो सकता है।
- हिंदी voice missing होने पर स्पष्ट संदेश; किसी अन्य भाषा में silent fallback नहीं।
- Activity `onDestroy()` में stop/shutdown cleanup पहले से मौजूद था; उसे बरकरार रखा।
- App version metadata और home label: `0.94.0`, versionCode 94।
- Documentation: `docs/V0.94_HINDI_TTS_RETRY_CLEANUP_HI.md`।
- यह Voice Studio के on-device TTS preview की reliability सुधार है, MP4 audio feature नहीं। MP4 exporter अभी video-only है; AAC, audio/video muxing, background music और lip-sync अभी अधूरे हैं।
- CI build/APK archive verification pending; Vivo Y16 पर install और Hindi TTS retry test नहीं हुआ।


### v0.94 — CI और APK archive सत्यापन (31 दिसंबर 2026)

- CI run `52902308718` completed success; Build debug APK और Upload APK दोनों सफल।
- Artifact ID: `18303478268`; ZIP आकार 933,692 bytes; GitHub digest `sha256:e839dbcc0abcf6147d3a4de6c9857a08b59b2ff0911dda2bf2f033f9d04b7766`।
- Artifact ZIP डाउनलोड किया; ZIP integrity test PASS; इसमें `app-debug.apk` मौजूद है, आकार 941,468 bytes। डाउनलोड किए गए ZIP का SHA256 GitHub digest से match हुआ।
- यह CI build और archive verification है। Vivo Y16 पर install, Hindi TTS retry/voice-pack availability, MP4 export, audio और playback परीक्षण अभी बाकी हैं।
- v0.94 MP4 में dialogue audio या background music नहीं जोड़ता। Exporter अभी video-only है; यह final release नहीं है।


## v0.95 — MP4 ऑडियो pipeline architecture (31 दिसंबर 2026)

- Branch: `v0.95-audio-mux-architecture`, v0.94 से।
- `StoryboardVideoExporter.kt` और Gradle configuration की समीक्षा की; exporter में अभी H.264 video track ही है, Voice Studio TTS preview MP4 से अलग है।
- `docs/V0.95_AUDIO_MUX_ARCHITECTURE_HI.md` में dialogue manifest → Hindi TTS file staging → AAC encode → temporary video MP4 → PTS-ordered final remux → cleanup/verification का प्रस्तावित क्रम दर्ज किया।
- इस चरण में कोई MP4 audio code लागू नहीं किया गया; यह architecture/documentation gate है। AAC track, TTS-to-file, ambience/music, audio mixing, lip-sync और Vivo Y16 audio test अभी बाकी हैं।
- अगला सुरक्षित engineering gate: छोटे एक-scene/एक-dialogue clip पर TTS-to-file और AAC encoding अलग से implement/test करना; उसके बाद final mux integration।


### v0.95 — पहला Hindi TTS audio staging helper (31 दिसंबर 2026)

- Branch: `v0.95-audio-mux-architecture`।
- नया source: `HindiDialogueAudioStager.kt`; एक संवाद को installed Hindi Android TTS engine से अस्थायी audio file में synthesize करने का isolated helper।
- खाली/बहुत लंबे संवाद, Hindi voice missing/unsupported, engine init और synthesis errors तथा output file existence की जाँच; completion पर engine shutdown।
- App metadata और home label को 0.95.0 / versionCode 95 किया।
- यह helper अभी MP4 exporter से जुड़ा नहीं है; AAC encoding, WAV/PCM format validation, audio/video muxing, background ambience और lip-sync अभी लागू नहीं।
- CI compile verification और Android device पर वास्तविक TTS file generation अभी pending।

### v0.95 — CI build और APK archive verification (31 दिसंबर 2026)

- CI run `52936714231` सफल; Build debug APK और Upload APK steps completed success।
- Artifact ID: `18318305787`; ZIP आकार 936,090 bytes; GitHub digest `sha256:8b00bd754ff1906ee3bd403259a71e706fc2521dd97e6bcf79af9a011149626f`।
- ZIP डाउनलोड करके integrity test PASS; इसमें `app-debug.apk` मौजूद है, आकार 943,836 bytes। डाउनलोड ZIP SHA256 GitHub digest से match हुआ। APK container integrity test भी PASS; APK SHA256 `12150978a2afec6fee318e280d930f100ca3bccbd6883b2b3787225dfd8eafce`।
- यह केवल CI build और ZIP/APK archive integrity verification है। Vivo Y16 पर install या वास्तविक Hindi TTS file generation का परीक्षण नहीं हुआ।
- HindiDialogueAudioStager अभी isolated helper है; AAC encoding, MP4 audio track/muxing, background ambience और lip-sync अभी लागू नहीं। इसे final release न माना जाए।

### v0.95 — PCM WAV से AAC/M4A encoder helper (31 दिसंबर 2026)

- नया source: `PcmWavToAacEncoder.kt`; Android MediaCodec AAC-LC encoder और MediaMuxer के माध्यम से PCM16 WAV को M4A में बदलने का isolated helper जोड़ा।
- WAV RIFF chunk parsing, mono/stereo और sample-rate/bit-depth सीमा validation, timestamped PCM input, encoder EOS, muxer cleanup तथा failure पर output cleanup शामिल हैं।
- Helper अभी HindiDialogueAudioStager या StoryboardVideoExporter से wired नहीं है। Real device TTS WAV format, AAC output playback और A/V remux का परीक्षण बाकी है।
- Source commit: `cd6bbab9f470c5f8a46052ddfd3c3759c06b8754`; minSdk 24 के साथ unsigned WAV chunk-size parsing compatibility fix commit: `ee58ff6b755a43282736c06dcde0c610580e44ad`।
- इस encoder के बाद CI runs `52936916561` और `52936931753` अभी `in_progress` हैं; Java/Gradle/Android SDK setup सफल है, `Build debug APK` step चल रहा है। Docs run `52936969825` भी `in_progress` है। अभी compile success या नया APK artifact उपलब्ध होने का दावा नहीं किया जाएगा।

### v0.95 — AAC encoder CI/APK verification (31 दिसंबर 2026)

- AAC helper source CI run `52936916561` सफल; Build debug APK और Upload APK सफल। Artifact `18318461641`, ZIP size 941,899 bytes, digest `sha256:6de47f39bd83891acdc1f64c04df48aec3647a5ae0d3aade2acce0bc752c351e`। Downloaded ZIP SHA256 match और ZIP integrity PASS; `app-debug.apk` 949,592 bytes, APK ZIP integrity PASS।
- minSdk 24 compatibility fix CI run `52936931753` सफल; artifact `18317679489`, ZIP size 941,637 bytes, digest `sha256:2f912041646ce0014d098dfa18dcdf4b6a036baff88cc41bae1c5655b82b376e`। Downloaded ZIP SHA256 match; ZIP integrity PASS; contained APK 949,348 bytes, APK ZIP integrity PASS; APK SHA256 `4e33b29f1bc5b260bcc34519b1494355f77ccdeff9357558590ed69043b9e941`।
- Register/docs CI run `52936969825` भी सफल; artifact `18316594423` उपलब्ध।
- यह CI compile और archive integrity है; AAC का वास्तविक device encode/playback test, Hindi TTS WAV validation, exporter integration और MP4 audio/video remux अभी बाकी हैं। Vivo Y16 phone test नहीं हुआ।

### v0.95 — अलग वीडियो और AAC ऑडियो को MP4 में remux करने वाला helper (31 दिसंबर 2026)

- नया source `Mp4AudioVideoMuxer.kt`: video-only MP4 और AAC audio-only M4A से video/audio tracks चुनकर presentation timestamp के क्रम में final MP4 में sample लिखने का isolated helper जोड़ा।
- Missing track, input/output file failure और exception पर cleanup शामिल; video sample buffer 4 MiB रखा गया।
- यह helper अभी StoryboardVideoExporter या HindiDialogueAudioStager/PcmWavToAacEncoder के साथ wired नहीं है। Timestamps, track compatibility, sample-size limits, duration mismatch, cancellation, real device playback और audio-video sync की जाँच बाकी है।
- Source commit `73cce41d15c9efcd02161adb5aa353967a8447cb`; video sample buffer adjustment `a0e8bc956752df57d43eab08b7cb42d042bfdb87`।
- इस remux helper के बाद CI run और APK artifact status अभी verify होना बाकी है।
