# सारथी Cartoon Movie Studio

यह Android starter app है। यह अभी Google Flow जैसा वास्तविक AI video generator नहीं है।

## मौजूदा ऐप में उपलब्ध
- Kotlin Android app shell और प्रोजेक्ट लाइब्रेरी
- कहानी लिखना और फोन में सेव करना
- सीन जोड़ना, संपादित करना, हटाना और क्रम बदलना
- कैरेक्टर विवरण और reference image चुनना
- डायलॉग लिखना और फोन के Text-to-Speech से सुनना
- AI फिल्म के लिए generation brief सेव करना (यह AI वीडियो जनरेट नहीं करता)
- कैमरा शॉट की योजना
- storyboard के text cards से basic MP4 preview

## v0.37 groundwork
- Shot, Scene और MovieProject के Kotlin data models
- adjacent shots में location, clothing और prop continuity की शुरुआती review warnings
- ये नई classes अभी मौजूदा UI/timeline से जुड़ी नहीं हैं; integration अगला विकास चरण है।

## सीमाएँ और परीक्षण
- कोई AI image/video model या remote generation service जुड़ी नहीं है।
- MP4 preview वास्तविक animation नहीं; हर scene को title/description card के रूप में दिखाता है।
- APK build और Vivo Y16 पर installation/performance का सत्यापित परिणाम अभी उपलब्ध नहीं है।
- प्रोजेक्ट डेटा app-private SharedPreferences में रहता है; अलग backup/restore UI अभी उपलब्ध नहीं है।
- पुराने project data को सुरक्षित रखने के लिए बदलाव अलग branch `audit-fixes-v037` में किए जा रहे हैं; main branch को सीधे नहीं बदला गया।

## APK build
GitHub Actions में `Build Sarathi Cartoon Movie Studio APK` workflow को चलाएँ। सफल run के बाद Artifacts में debug APK मिलेगा।
