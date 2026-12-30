# सारथी कार्टून मूवी स्टूडियो — प्रोजेक्ट रजिस्टर

अंतिम अपडेट: 30 दिसंबर 2026

## नवीनतम प्रगति

| संस्करण | काम | स्थिति |
|---|---|---|
| v0.59 | असाइन किए गए पात्रों को बिना डायलॉग वाले सीन प्रीव्यू में भी दिखाना; डायलॉग स्पीकरों को भी शामिल करना | CI build सफल; artifacts 18216388226, 18217351135 और 18216513370 उपलब्ध |
| v0.60 | तीन-पात्र सीमा में पहले डायलॉग स्पीकर दिखाना; डायलॉग में मौजूद लेकिन assigned न किए गए पात्रों के expression controls और reference preview जोड़ना | CI build सफल; run 52694447347; artifact 18217251656, 908,271 bytes (ZIP) |\n| v0.61 | सेव किए गए प्रति-पात्र रंग पैलेट को 2D सीन प्रीव्यू में लागू करना | कोड/workflow/docs commit; CI build प्रतीक्षित |
|---|---|---|
| v0.56 | expression preview parameter जोड़ना/जोड़कर build | GitHub Actions build सफल; artifact ID 18215784054 |
| v0.57 | चेहरे के भावों की स्पष्ट Canvas ड्रॉइंग | दो CI runs सफल; APK artifact ID 18217272271, 904,314 bytes; तीसरा register-only run भी सफल |
| v0.58 | हर पात्र के लिए अलग expression controls | कोड, workflow और हिंदी दस्तावेज़ commit; दो CI runs सफल; artifacts 18216403158 और 18217151942 उपलब्ध |

## v0.61 में जोड़ा गया\n\n- कैरेक्टर स्टूडियो के saved `colorPalette` text को सीन प्रीव्यू तक भेजा जाता है।\n- सीमित हिंदी/अंग्रेज़ी रंग शब्दों से प्रत्येक पात्र की कमीज़ का रंग अलग दिखता है।\n- अनपहचाने रंग पर पुराना लाल fallback रहता है।\n- यह procedural 2D rendering है; वास्तविक AI video generation नहीं।\n\n## v0.60 में जोड़ा गया

- प्रीव्यू में पहले डायलॉग बोलने वाले पात्र दिखेंगे; खाली जगह हो तो assigned पात्र जुड़ेंगे।
- डायलॉग में नाम मौजूद हो लेकिन assigned list में न हो, तब भी उसके expression controls दिखेंगे।
- ऐसे dialogue speaker का सेव reference photo भी preview lookup में शामिल होगा।
- अधिकतम तीन पात्र की सीमा बरकरार है।
- अभी procedural 2D preview; AI video generation नहीं।

## v0.59 में जोड़ा गया

- सीन में चुने गए पात्र अब डायलॉग न होने पर भी प्रीव्यू में दिखेंगे।
- डायलॉग स्पीकर और असाइन किए गए पात्रों को मिलाकर अधिकतम तीन पात्र दिखेंगे।
- पात्रों के नाम के आधार पर प्रति-पात्र expression settings लागू करने का रास्ता बना रहेगा।
- यह अभी भी procedural 2D preview है; वास्तविक AI वीडियो नहीं।

## v0.57 में जोड़ा गया

- खुशी: मुस्कान और आँखों के पास भाव-रेखाएँ।
- उदासी: झुकी भौंहें और उदास मुँह।
- आश्चर्य: उठी भौंहें और खुला मुँह।
- गुस्सा: तिरछी भौंहें और कसी हुई मुँह-रेखा।
- सामान्य: शांत आँखें और बोलने पर मुँह खुलना।

## पहले से मौजूद क्षमताएँ

- स्थानीय/procedural 2D storyboard preview और MP4 export का आधार।
- scene/dialogue preview, सीमित multi-character speaker focus।
- character reference/continuity fields और कुछ palette/style cues।
- scene-level expression override/auto keyword detection।

## अभी अधूरा / नहीं किया गया

- हर पात्र के लिए अलग-अलग expression control: v0.58 में UI और preview wiring जोड़ी गई; v0.60 build सफल, पर फोन पर व्यवहार परीक्षण बाकी।
- वास्तविक आवाज़ से phoneme/audio-synced lip-sync।
- realistic/human-like generative video; cartoon/realistic AI generation।
- उन्नत 3D animation, विस्तृत character rigging, पूर्ण Flow-जैसा AI filmmaking।
- final APK release, performance और compatibility verification।

## Build और test स्थिति

- v0.56: GitHub Actions build successful; uploaded artifact 904,195 bytes (artifact ZIP); APK phone पर test नहीं हुआ।
- v0.57: दो CI runs 52693577299 और 52693581587 सफल; APK artifact ID 18217272271, आकार 904,314 bytes; run 52693603671 भी सफल।\n- v0.58: दोनों CI runs 52693686533 और 52693690269 सफल; artifacts 18216403158 (906,302 bytes, SHA256 a2491417ee2e18531d189393b5b9a8023801c8a0def965db9a12611535efe09c) और 18217151942 (906,304 bytes, SHA256 926951dcb7a11601d9dbba9ff54a99de99b9ced060ebbb43e855f71d58c25b4d)।
- Vivo Y16 पर वास्तविक install/test: अभी नहीं हुआ।
- CI success को phone test या feature quality test नहीं माना जाएगा।

## v0.61 build\n\n- Branch: `v0.61-character-palette-preview`.\n- MainActivity और ScenePreviewView में प्रति-पात्र palette pass/render जोड़ा गया।\n- Workflow में v0.61 branch शामिल; CI build अभी प्रतीक्षित।\n- फोन परीक्षण नहीं हुआ।\n\n## v0.60 build

- Branch: `v0.60-dialogue-speaker-priority`.
- ScenePreviewView और MainActivity में dialogue-speaker priority तथा dialogue-only character controls जोड़े गए।
- Workflow में v0.60 branch जोड़ी गई।
- CI परिणाम अभी सत्यापित करना बाकी; फोन परीक्षण नहीं हुआ।

## v0.59 build

- Branch: `v0.59-assigned-character-preview`.
- ScenePreviewView, MainActivity और workflow के बदलाव commit किए गए।
- CI runs 52693925980, 52693936924 और 52693993064 सफल।
- APK artifacts 18216388226 (906,876 bytes), 18217351135 (906,875 bytes) और 18216513370 (906,871 bytes) उपलब्ध; ये artifact ZIP के आकार हैं।
- Vivo Y16 पर फोन परीक्षण अभी नहीं हुआ; APK को अंतिम रिलीज़ नहीं माना गया है।

## अगला कदम

1. v0.60 CI build जाँचना; विफलता हो तो log के आधार पर सुधार करना।
2. dialogue-speaker priority और dialogue-only controls की code review/व्यवहार जाँच।
3. बाद में Vivo Y16 पर वास्तविक परीक्षण करना।
