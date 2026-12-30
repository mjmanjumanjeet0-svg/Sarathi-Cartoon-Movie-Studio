package com.sarathi.cartoonstudio

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.graphics.Typeface
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.speech.tts.TextToSpeech
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("sarathi_studio", MODE_PRIVATE) }
    private val projects = JSONArray()
    private var activeId = ""
    private val referenceImageRequest = 7401
    private val characterImageRequest = 7402
    private var pendingCharacterIndex = -1
    private var returnToStoryboardAfterCharacterImage = false
    private lateinit var currentContent: LinearLayout
    private val green = Color.rgb(28, 112, 82)
    private val ink = Color.rgb(35, 45, 40)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            val saved = JSONArray(prefs.getString("projects", "[]") ?: "[]")
            for (i in 0 until saved.length()) projects.put(saved.getJSONObject(i))
        } catch (_: Exception) { }
        showHome()
    }

    private fun saveProjects() { prefs.edit().putString("projects", projects.toString()).apply() }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == characterImageRequest && resultCode != RESULT_OK) {
            pendingCharacterIndex = -1
            returnToStoryboardAfterCharacterImage = false
            return
        }
        if ((requestCode == referenceImageRequest || requestCode == characterImageRequest) && resultCode == RESULT_OK) {
            val uri = data?.data
            if (uri == null) {
                if (requestCode == characterImageRequest) {
                    pendingCharacterIndex = -1
                    returnToStoryboardAfterCharacterImage = false
                    Toast.makeText(this, "तस्वीर नहीं चुनी गई।", Toast.LENGTH_SHORT).show()
                }
                return
            }
            if (!ReferenceImageUriPolicy.isSupported(uri.toString())) {
                if (requestCode == characterImageRequest) {
                    pendingCharacterIndex = -1
                    returnToStoryboardAfterCharacterImage = false
                }
                Toast.makeText(this, "यह तस्वीर लिंक समर्थित नहीं है। फ़ाइल ऐप से दूसरी तस्वीर चुनें।", Toast.LENGTH_LONG).show()
                return
            }
            val grantedFlags = data.flags
            if (!ReferenceImageGrantPolicy.canPersistRead(grantedFlags)) {
                if (requestCode == characterImageRequest) {
                    pendingCharacterIndex = -1
                    returnToStoryboardAfterCharacterImage = false
                }
                Toast.makeText(this, "इस तस्वीर की स्थायी पढ़ने की अनुमति नहीं मिली। फ़ाइल ऐप से दूसरी तस्वीर चुनें।", Toast.LENGTH_LONG).show()
                return
            }
            val p = getActive()
            val ch = if (requestCode == characterImageRequest) {
                p?.optJSONArray("characters")?.optJSONObject(pendingCharacterIndex)
            } else null
            if (p == null || (requestCode == characterImageRequest && ch == null)) {
                if (requestCode == characterImageRequest) {
                    pendingCharacterIndex = -1
                    returnToStoryboardAfterCharacterImage = false
                }
                Toast.makeText(this, "प्रोजेक्ट या कैरेक्टर उपलब्ध नहीं है। तस्वीर सेव नहीं हुई।", Toast.LENGTH_LONG).show()
                return
            }
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    grantedFlags and Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                if (requestCode == characterImageRequest) {
                    ch?.put("referenceImageUri", uri.toString())
                    saveProjects()
                    if (returnToStoryboardAfterCharacterImage) showStoryboard() else showCharacters(p)
                    pendingCharacterIndex = -1
                    returnToStoryboardAfterCharacterImage = false
                } else {
                    p.put("referenceImageUri", uri.toString())
                    saveProjects()
                    showAiFilmStudio(p)
                }
            } catch (_: Exception) {
                if (requestCode == characterImageRequest) {
                    pendingCharacterIndex = -1
                    returnToStoryboardAfterCharacterImage = false
                }
                Toast.makeText(this, "तस्वीर की अनुमति सेव नहीं हो सकी। दोबारा चुनें।", Toast.LENGTH_LONG).show()
            }
        }
    }


    private fun base(title: String, subtitle: String? = null) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(248, 250, 248))
            setPadding(18, 18, 18, 18)
        }
        val scroll = ScrollView(this)
        currentContent = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        currentContent.addView(TextView(this).apply {
            text = title; textSize = 23f; setTextColor(green)
            typeface = Typeface.DEFAULT_BOLD; setPadding(4, 8, 4, 8)
        })
        if (subtitle != null) currentContent.addView(label(subtitle, 14f))
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        scroll.addView(currentContent)
        val nav = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        listOf("होम", "प्रोजेक्ट", "स्टोरीबोर्ड").forEachIndexed { index, name ->
            nav.addView(Button(this).apply {
                text = name; isAllCaps = false
                setOnClickListener { when(index) { 0 -> showHome(); 1 -> showProjects(); else -> showStoryboard() } }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(nav)
        setContentView(root)
    }

    private fun label(text: String, size: Float = 16f) =
        TextView(this).apply { this.text = text; textSize = size; setTextColor(ink); setPadding(4, 8, 4, 8) }

    private fun button(text: String, action: () -> Unit) {
        currentContent.addView(Button(this).apply {
            this.text = text; isAllCaps = false; setOnClickListener { action() }
        }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 5, 0, 5) })
    }

    private fun field(hint: String, value: String = "", minLines: Int = 1) =
        EditText(this).apply {
            this.hint = hint; setText(value); textSize = 16f; setTextColor(ink)
            setPadding(12, 8, 12, 8)
            if (minLines > 1) { setMinLines(minLines); gravity = Gravity.TOP }
        }

    private fun showHome() {
        base("✦ सारथी स्टूडियो", "AI फिल्म निर्माण • संस्करण 0.54.0")
        currentContent.addView(label("आप क्या बनाना चाहते हैं?", 21f))
        currentContent.addView(label("अपनी कहानी लिखें। सारथी उसे सीन, किरदार और फिल्म की योजना में व्यवस्थित करने में मदद करेगा।", 15f))

        val storyBox = field("यहाँ अपनी पूरी कहानी लिखें...\n\nउदाहरण: आरव जंगल जाता है। वहाँ मीरा से मिलता है। दोनों...", "", 5)
        currentContent.addView(storyBox)
        button("✦ कहानी से नई फिल्म बनाएँ") {
            val storyText = storyBox.text.toString().trim()
            if (storyText.isEmpty()) {
                Toast.makeText(this, "पहले अपनी कहानी लिखें", Toast.LENGTH_SHORT).show()
            } else {
                val p = JSONObject()
                    .put("id", System.currentTimeMillis().toString())
                    .put("name", storyText.lineSequence().firstOrNull()?.take(36)?.ifBlank { "नई फिल्म" } ?: "नई फिल्म")
                    .put("genre", "कहानी से फिल्म")
                    .put("story", storyText)
                    .put("scenes", JSONArray())
                    .put("targetDurationSeconds", 600)
                projects.put(p)
                activeId = p.getString("id")
                saveProjects()
                showProject(p)
            }
        }

        currentContent.addView(label("फिल्म का प्रकार चुनें", 18f))
        val styleOptions = listOf("3D कार्टून", "2D कार्टून", "रियलिस्टिक")
        var selectedStyle = styleOptions[0]
        val styleStatus = label("चुना गया स्टाइल: $selectedStyle", 14f)
        val tiles = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        styleOptions.forEach { choice ->
            tiles.addView(Button(this).apply {
                text = if (choice == selectedStyle) "✓ $choice" else choice
                isAllCaps = false
                setOnClickListener {
                    selectedStyle = choice
                    styleStatus.text = "चुना गया स्टाइल: $selectedStyle"
                    for (i in 0 until tiles.childCount) {
                        val child = tiles.getChildAt(i) as? Button ?: continue
                        val option = styleOptions[i]
                        child.text = if (option == selectedStyle) "✓ $option" else option
                    }
                }
            }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 3, 0, 3) })
        }
        currentContent.addView(tiles)
        currentContent.addView(styleStatus)

        button("✦ चुने हुए स्टाइल में कहानी से फिल्म बनाएँ") {
            val storyText = storyBox.text.toString().trim()
            if (storyText.isEmpty()) {
                Toast.makeText(this, "पहले अपनी कहानी लिखें", Toast.LENGTH_SHORT).show()
            } else {
                val p = JSONObject()
                    .put("id", System.currentTimeMillis().toString())
                    .put("name", storyText.lineSequence().firstOrNull()?.take(36)?.ifBlank { "नई फिल्म" } ?: "नई फिल्म")
                    .put("genre", "कहानी से फिल्म")
                    .put("story", storyText)
                    .put("visualStyle", selectedStyle)
                    .put("mode", if (selectedStyle == "रियलिस्टिक") "realistic" else "cartoon")
                    .put("scenes", JSONArray())
                    .put("targetDurationSeconds", 600)
                projects.put(p)
                activeId = p.getString("id")
                saveProjects()
                showProject(p)
            }
        }

        currentContent.addView(label("आपका क्रिएटिव स्टूडियो", 18f))
        button("👤 कैरेक्टर स्टूडियो") {
            val p = getActive()
            if (p == null) createProject() else showCharacters(p)
        }
        button("🎞️ स्टोरीबोर्ड और सीन") { showStoryboard() }
        button("🎬 मेरी फिल्में और प्रोजेक्ट") { showProjects() }
        val last = projects.optJSONObject(projects.length() - 1)
        if (last != null) button("▶ जारी रखें: " + last.optString("name")) { showProject(last) }

        currentContent.addView(label("काम करने का तरीका: कहानी लिखें → सीन तैयार करें → किरदार और आवाज़ सेट करें → टाइमलाइन एडिट करें → उपलब्ध विकल्पों से वीडियो एक्सपोर्ट करें।", 14f))
        currentContent.addView(label("महत्वपूर्ण: अभी ऐप में ऑनलाइन AI तस्वीर/वीडियो जनरेशन सेवा जुड़ी नहीं है। MP4 एक्सपोर्ट स्टोरीबोर्ड सामग्री से वीडियो बनाता है; इसे वास्तविक AI फिल्म जनरेशन न समझें।", 13f))
    }

    private fun createProject() {
        val name = field("प्रोजेक्ट का नाम")
        val genre = field("कहानी का प्रकार (जैसे कॉमेडी, एडवेंचर)")
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20, 4, 20, 4); addView(name); addView(genre) }
        AlertDialog.Builder(this).setTitle("नया प्रोजेक्ट").setView(box)
            .setNegativeButton("रद्द", null)
            .setPositiveButton("बनाएँ") { _, _ ->
                val n = name.text.toString().trim()
                if (n.isNotEmpty()) {
                    val p = JSONObject().put("id", System.currentTimeMillis().toString())
                        .put("name", n).put("genre", genre.text.toString()).put("story", "")
                        .put("scenes", JSONArray())
                    projects.put(p); activeId = p.getString("id"); saveProjects(); showProject(p)
                } else Toast.makeText(this, "प्रोजेक्ट का नाम लिखें", Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun showProjects() {
        base("मेरे प्रोजेक्ट", "आपके फोन में सेव प्रोजेक्ट")
        button("＋ नया प्रोजेक्ट") { createProject() }
        if (projects.length() == 0) currentContent.addView(label("अभी कोई प्रोजेक्ट नहीं है। नया प्रोजेक्ट बनाएँ।"))
        for (i in projects.length() - 1 downTo 0) {
            val p = projects.optJSONObject(i) ?: continue
            button(p.optString("name", "बिना नाम") + "  ›") { showProject(p) }
        }
    }

    private fun getActive(): JSONObject? {
        for (i in 0 until projects.length()) {
            val p = projects.optJSONObject(i)
            if (p?.optString("id") == activeId) return p
        }
        return projects.optJSONObject(0)
    }

    private fun applyPlannedSceneDurations(scenes: JSONArray, targetSeconds: Int): Int {
        val count = scenes.length()
        if (count == 0) return 0
        // Give every scene a usable minimum slot, while preserving the 10-minute floor.
        val safeTarget = maxOf(targetSeconds.coerceAtLeast(600), count * 10)
        val minimumPerScene = 10
        val distributableSeconds = safeTarget - (count * minimumPerScene)
        val weights = (0 until count).map { i ->
            val scene = scenes.optJSONObject(i)
            val descriptionLength = (scene?.optString("title").orEmpty().length +
                scene?.optString("description").orEmpty().length).coerceAtLeast(1)
            val dialogue = scene?.optJSONArray("dialogues")
            var dialogueLength = 0
            if (dialogue != null) {
                for (d in 0 until dialogue.length()) {
                    dialogueLength += dialogue.optJSONObject(d)?.optString("text").orEmpty().length
                }
            }
            (descriptionLength + dialogueLength * 2).coerceIn(40, 2000)
        }
        val totalWeight = weights.sum().coerceAtLeast(1)
        var assigned = 0
        for (i in 0 until count) {
            val extraSeconds = (distributableSeconds.toLong() * weights[i] / totalWeight).toInt()
            val seconds = minimumPerScene + extraSeconds
            scenes.optJSONObject(i)?.put("plannedDurationSeconds", seconds)
            assigned += seconds
        }
        var remainder = safeTarget - assigned
        var index = 0
        while (remainder > 0) {
            scenes.optJSONObject(index % count)?.let { scene ->
                scene.put("plannedDurationSeconds", scene.optInt("plannedDurationSeconds") + 1)
            }
            remainder--
            index++
        }
        return safeTarget
    }

    private fun buildSceneTitle(description: String, index: Int): String {
        // Keep titles short and remove a leading transition phrase so the scene subject stands out.
        val clean = description.trim().replace(
            Regex("""^(?:फिर|इसके बाद|उसके बाद|तभी|उसी समय|कुछ देर बाद|थोड़ी देर बाद|अगले दिन|अगली सुबह|next day|after that|then|meanwhile|later|however|finally)\s+""", RegexOption.IGNORE_CASE),
            ""
        )
        val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        val summary = words.take(5).joinToString(" ").take(42).trim().trim(',', '।', '.', ':', ';')
        return "सीन ${index + 1}: " + summary.ifBlank { "कहानी का दृश्य" }
    }

    private fun extractCharacterLook(text: String, name: String): String {
        // Only keep explicit nearby descriptions; avoid inventing visual traits.
        val escaped = Regex.escape(name)
        val parenthetical = Regex(escaped + """\\s*[（(]([^）)]{2,100})[）)]""", RegexOption.IGNORE_CASE)
        val match = parenthetical.find(text)
        if (match != null) return match.groupValues[1].trim()
        val clothing = Regex(escaped + """\\s+((?:लाल|नीली|नीला|हरा|हरी|काली|काला|सफेद|पीली|पीला|भूरी|भूरा)\\s+(?:कमीज़|कुर्ता|साड़ी|कपड़े|ड्रेस|शर्ट|पैंट)[^।,!;]{0,45})""", RegexOption.IGNORE_CASE)
        return clothing.find(text)?.groupValues?.get(1)?.trim().orEmpty()
    }

    private fun detectSceneSetting(description: String): Pair<String, String> {
        val placeRules = listOf(
            Regex("""(?:जंगल|वन|पेड़|वन में)""") to "जंगल",
            Regex("""(?:घर|कमरा|रसोई|आँगन)""") to "घर",
            Regex("""(?:स्कूल|विद्यालय|कक्षा)""") to "स्कूल",
            Regex("""(?:बाजार|दुकान|हाट)""") to "बाजार",
            Regex("""(?:नदी|तालाब|झील|समुद्र|किनारा)""") to "पानी के पास",
            Regex("""(?:सड़क|रास्ता|हाइवे|गली)""") to "सड़क",
            Regex("""(?:महल|किला)""") to "महल या किला"
        )
        val timeRules = listOf(
            Regex("""(?:सुबह|सवेरा|भोर)""") to "सुबह",
            Regex("""(?:दोपहर)""") to "दोपहर",
            Regex("""(?:शाम|सूर्यास्त)""") to "शाम",
            Regex("""(?:रात|आधी रात|अंधेरा)""") to "रात"
        )
        val place = placeRules.firstOrNull { it.first.containsMatchIn(description) }?.second ?: "कहानी में स्पष्ट नहीं"
        val time = timeRules.firstOrNull { it.first.containsMatchIn(description) }?.second ?: "कहानी में स्पष्ट नहीं"
        return Pair(place, time)
    }

    private fun splitStoryIntoSceneParts(story: String): List<String> {
        val sentences = story.split(Regex("(?<=[.!?।])\\s+|\\n+"))
            .map { it.trim() }.filter { it.length > 12 }
        if (sentences.isEmpty()) return emptyList()
        val transition = Regex(
            """^(?:फिर|इसके बाद|उसके बाद|तभी|उसी समय|कुछ देर बाद|थोड़ी देर बाद|अगले दिन|अगली सुबह|सुबह|शाम|रात|लेकिन|हालाँकि|इस बीच|आखिरकार|दूसरी ओर|next day|after that|then|meanwhile|later|however|finally|the next morning)(?:\s|[,،:：-])""",
            RegexOption.IGNORE_CASE
        )
        val scenes = mutableListOf<String>()
        var current = mutableListOf<String>()
        for (sentence in sentences) {
            val startsNewEvent = transition.containsMatchIn(sentence)
            if (current.isNotEmpty() && (startsNewEvent || current.size >= 3)) {
                scenes.add(current.joinToString(" "))
                current = mutableListOf()
            }
            current.add(sentence)
        }
        if (current.isNotEmpty()) scenes.add(current.joinToString(" "))
        return scenes
    }

    private fun extractStoryDetails(text: String): Pair<List<String>, JSONArray> {
        val names = linkedSetOf<String>()
        val dialogues = JSONArray()
        val seen = linkedSetOf<String>()
        // Speaker labels are deliberately limited to one to three words and must
        // begin at a sentence/line boundary, reducing accidental capture of prose.
        val boundary = """(?:^|[.!?।,;:\n]\s*)"""
        val speaker = """([\p{L}][\p{L}.'-]*(?:\s+[\p{L}][\p{L}.'-]*){0,2})"""
        val quote = """\s*[:：]?\s*[“"']([^”"']{1,300})[”"']"""
        // Also collect names used in simple action sentences, not only quoted dialogue.
        // This is a conservative keyword heuristic; it is not full natural-language understanding.
        val actionWords = """(?:ने|गया|गई|गए|था|थी|थे|है|हैं|जाता है|जाती है|आया|आई|आए|देखा|देखी|मिला|मिली|बोला|बोली|पूछा|दौड़ा|दौड़ी|खड़ा हुआ|खड़ी हुई|निकला|निकली|went|walked|ran|runs|came|arrived|looked|met|saw|stood|entered|left|said|asked)"""
        val mentionPattern = Regex(boundary + """(?:एक दिन\s+|फिर\s+|तभी\s+|इसके बाद\s+)?""" + speaker + """\s+""" + actionWords, RegexOption.IGNORE_CASE)
        val nonCharacterStarts = setOf("एक", "फिर", "तभी", "इसके", "उसके", "वह", "वे", "मैं", "हम", "the", "a", "an", "he", "she", "they")
        for (match in mentionPattern.findAll(text)) {
            val name = match.groupValues[1].trim().trim('.', ',', '।', ' ')
            if (name.isNotEmpty() && name.lowercase(Locale.ROOT) !in nonCharacterStarts) names.add(name)
        }
        val patterns = listOf(
            Regex(boundary + speaker + """\s+(?:ने\s+(?:कहा|पूछा|जवाब दिया|चिल्लाया|फुसफुसाया)|बोला|बोली|कहता है|कहती है|पूछा|जवाब दिया|said|says|asked|replied|shouted|whispered)""" + quote),
            Regex(boundary + speaker + quote)
        )
        for (pattern in patterns) {
            for (match in pattern.findAll(text)) {
                val name = match.groupValues[1].trim().trim('.', ',', '।', ' ')
                val words = match.groupValues[2].trim()
                val key = name.lowercase(Locale.ROOT) + "|" + words
                if (name.isNotEmpty() && words.isNotEmpty() && seen.add(key)) {
                    names.add(name)
                    dialogues.put(JSONObject().put("speaker", name).put("text", words).put("source", "story-parser"))
                }
            }
        }
        return Pair(names.toList(), dialogues)
    }

    private fun showProject(p: JSONObject) {
        activeId = p.optString("id")
        base(p.optString("name", "मेरी फिल्म"), "बस पूरी कहानी लिखें — बाकी योजना सारथी बनाएगा")
        currentContent.addView(label("1. अपनी पूरी कहानी यहाँ लिखें", 19f))
        val story = field("पूरी कहानी लिखें। जैसे: आरव (लाल कमीज़ वाला लड़का) जंगल जाता है, वहाँ मीरा से मिलता है, दोनों...", p.optString("story"), 9)
        currentContent.addView(story)
        currentContent.addView(label("कहानी में ही नाम, रूप, बोलने वाली बातें, हर कैरेक्टर का काम, जगह और घटनाएँ लिख दें। अलग-अलग कैरेक्टर भरना जरूरी नहीं।", 15f))
        currentContent.addView(label("फिल्म की न्यूनतम अवधि: 10 मिनट (600 सेकंड) — यह लक्ष्य सेव रहेगा।", 16f))
        p.put("targetDurationSeconds", 600)
        val mode = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("3D कार्टून", "2D कार्टून", "रियलिस्टिक"))
            val saved = p.optString("visualStyle", "3D कार्टून")
            setSelection(listOf("3D कार्टून", "2D कार्टून", "रियलिस्टिक").indexOf(saved).coerceAtLeast(0))
        }
        currentContent.addView(mode)
        button("✓ कहानी सेव करें") {
            p.put("story", story.text.toString())
            p.put("visualStyle", mode.selectedItem.toString())
            p.put("mode", if (mode.selectedItemPosition == 2) "realistic" else "cartoon")
            saveProjects()
            Toast.makeText(this, "आपकी कहानी सेव हो गई", Toast.LENGTH_SHORT).show()
        }
        button("✦ कहानी से सीन बाँटें") {
            val text = story.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(this, "पहले अपनी कहानी लिखें", Toast.LENGTH_SHORT).show()
            } else {
                p.put("story", text)
                p.put("visualStyle", mode.selectedItem.toString())
                p.put("mode", if (mode.selectedItemPosition == 2) "realistic" else "cartoon")
                val parts = splitStoryIntoSceneParts(text)
                val parsed = extractStoryDetails(text)
                val scenes = JSONArray()
                parts.forEachIndexed { index, part ->
                    val sceneNames = JSONArray()
                    parsed.first.filter { name ->
                        Regex("(?<![\\p{L}])" + Regex.escape(name) + "(?![\\p{L}])").containsMatchIn(part)
                    }.forEach { sceneNames.put(it) }
                    val sceneDialogues = JSONArray()
                    for (d in 0 until parsed.second.length()) {
                        val line = parsed.second.optJSONObject(d) ?: continue
                        val speaker = line.optString("speaker")
                        if (speaker.isNotBlank() && (sceneNames.toString().contains(JSONObject.quote(speaker)) ||
                                part.contains(speaker, ignoreCase = true))) {
                            sceneDialogues.put(JSONObject(line.toString()))
                        }
                    }
                    val setting = detectSceneSetting(part)
                    scenes.put(JSONObject()
                        .put("title", buildSceneTitle(part, index))
                        .put("description", part)
                        .put("locationHint", setting.first)
                        .put("timeHint", setting.second)
                        .put("characterNames", sceneNames)
                        .put("dialogues", sceneDialogues))
                }
                if (scenes.length() == 0) {
                    val sceneNames = JSONArray()
                    parsed.first.forEach { sceneNames.put(it) }
                    scenes.put(JSONObject().put("title", "सीन 1")
                        .put("description", text).put("characterNames", sceneNames))
                }
                val detectedLooks = JSONObject()
                parsed.first.forEach { candidate ->
                    val look = extractCharacterLook(text, candidate)
                    if (look.isNotBlank()) detectedLooks.put(candidate, look)
                }
                // Attach the same explicit look notes to every scene where that character appears.
                for (sceneIndex in 0 until scenes.length()) {
                    val scene = scenes.optJSONObject(sceneIndex) ?: continue
                    val sceneLooks = JSONObject()
                    val sceneNames = scene.optJSONArray("characterNames") ?: JSONArray()
                    for (nameIndex in 0 until sceneNames.length()) {
                        val characterName = sceneNames.optString(nameIndex)
                        val look = detectedLooks.optString(characterName)
                        if (look.isNotBlank()) sceneLooks.put(characterName, look)
                    }
                    scene.put("characterAppearanceNotes", sceneLooks)
                }
                p.put("detectedCharacterLooks", detectedLooks)
                p.put("detectedCharacterCandidates", JSONArray(parsed.first))
                p.put("dialogues", parsed.second)
                p.put("storyParseNote", "basic-pattern-parser")
                p.put("scenes", scenes)
                applyPlannedSceneDurations(scenes, p.optInt("targetDurationSeconds", 600))
                saveProjects()
                Toast.makeText(this, "${scenes.length()} सीन तैयार हुए", Toast.LENGTH_SHORT).show()
                showProject(p)
            }
        }
        val count = p.optJSONArray("scenes")?.length() ?: 0
        currentContent.addView(label(if (count == 0) "अभी सीन नहीं बने हैं।" else "आपकी कहानी में $count सीन हैं।", 15f))
        val detectedNames = p.optJSONArray("dialogues")?.let { lines ->
            (0 until lines.length()).mapNotNull { lines.optJSONObject(it)?.optString("speaker")?.trim()?.takeIf { name -> name.isNotEmpty() } }.distinct().size
        } ?: 0
        val candidateNames = p.optJSONArray("detectedCharacterCandidates") ?: JSONArray()
        val savedCharacters = p.optJSONArray("characters") ?: JSONArray()
        if (candidateNames.length() > 0) {
            currentContent.addView(label("कहानी से मिले संभावित कैरेक्टर", 16f))
            currentContent.addView(label("नाम अपने-आप पहचाने गए हैं; जाँच लें। सही नाम को कैरेक्टर सूची में जोड़ सकते हैं।", 13f))
            for (i in 0 until candidateNames.length()) {
                val candidateName = candidateNames.optString(i).trim()
                if (candidateName.isBlank()) continue
                val exists = (0 until savedCharacters.length()).any { j ->
                    savedCharacters.optJSONObject(j)?.optString("name")?.trim()?.equals(candidateName, ignoreCase = true) == true
                }
                val lookHint = p.optJSONObject("detectedCharacterLooks")?.optString(candidateName).orEmpty()
                currentContent.addView(label("• $candidateName" + if (exists) "  ✓ पहले से जोड़ा है" else "", 14f))
                if (lookHint.isNotBlank()) currentContent.addView(label("कहानी में दिखावट: $lookHint", 13f))
                if (!exists) button("＋ $candidateName को कैरेक्टर में जोड़ें") {
                    val updated = p.optJSONArray("characters") ?: JSONArray().also { p.put("characters", it) }
                    val duplicate = (0 until updated.length()).any { j ->
                        updated.optJSONObject(j)?.optString("name")?.trim()?.equals(candidateName, ignoreCase = true) == true
                    }
                    if (!duplicate) updated.put(JSONObject().put("name", candidateName).put("role", "").put("look", lookHint))
                    saveProjects()
                    showProject(p)
                }
            }
        } else if (count > 0) {
            currentContent.addView(label("कहानी से कैरेक्टर के नाम साफ़ तौर पर नहीं मिले। कहानी में नाम के साथ काम लिखें, जैसे: आरव जंगल गया।", 13f))
        }
        val detectedLines = p.optJSONArray("dialogues")?.length() ?: 0
        currentContent.addView(label("संवाद बोलने वाले पहचाने गए पात्र: $detectedNames • संवाद: $detectedLines", 14f))
        if (count > 0 && detectedLines == 0) {
            currentContent.addView(label("नोट: संवाद अपने-आप नहीं पहचाने गए। उदाहरण: आरव ने कहा: \"चलो चलते हैं।\" पहचान अभी सामान्य लिखावट के नियमों पर आधारित है।", 13f))
        }
        if (count > 0) button("सीन देखें और बदलें") {
            val scenes = p.optJSONArray("scenes") ?: JSONArray()
            val labels = Array(scenes.length()) { i ->
                val scene = scenes.optJSONObject(i)
                "${scene?.optString("title")} — ${scene?.optString("description")}"
            }
            AlertDialog.Builder(this).setTitle("आपकी फिल्म के सीन")
                .setItems(labels) { _, which -> editScene(p, which) }.show()
        }
        button("मेरी फिल्मों में वापस जाएँ") { showProjects() }
        button("अधिक विकल्प") {
            val choices = arrayOf("कैरेक्टर", "डायलॉग", "वॉइस", "कैमरा", "स्टोरीबोर्ड", "AI फिल्म निर्देश", "MP4 प्रीव्यू")
            AlertDialog.Builder(this).setTitle("अधिक विकल्प")
                .setItems(choices) { _, which ->
                    when (which) {
                        0 -> showCharacters(p)
                        1 -> showDialogues(p)
                        2 -> showVoiceStudio(p)
                        3 -> showCameraStudio(p)
                        4 -> showStoryboard()
                        5 -> showAiFilmStudio(p)
                        6 -> showTimeline(p)
                    }
                }.show()
        }
    }

    private fun addSceneCharacterPreviews(p: JSONObject, scene: JSONObject, container: LinearLayout) {
        val assigned = scene.optJSONArray("characterNames") ?: return
        val chars = p.optJSONArray("characters") ?: JSONArray()
        for (i in 0 until assigned.length()) {
            val wanted = assigned.optString(i).trim()
            if (wanted.isEmpty()) continue
            var match: JSONObject? = null
            var characterIndex = -1
            for (j in 0 until chars.length()) {
                val candidate = chars.optJSONObject(j) ?: continue
                if (candidate.optString("name").trim() == wanted) {
                    match = candidate
                    characterIndex = j
                    break
                }
            }
            val character = match
            if (character == null) {
                container.addView(label("⚠ $wanted: कैरेक्टर प्रोफाइल नहीं मिला।", 13f))
                continue
            }
            val role = character.optString("role").trim()
            val look = character.optString("look").trim()
            val profile = buildString {
                if (role.isNotBlank()) append("भूमिका: ").append(role).append("\\n")
                if (look.isNotBlank()) append("स्थायी पहचान/कपड़े: ").append(look)
            }.trim()
            container.addView(label(
                if (profile.isBlank()) "कैरेक्टर प्रोफाइल: $wanted — पहचान का विवरण अभी नहीं भरा है।"
                else "कैरेक्टर प्रोफाइल — $wanted\\n$profile",
                13f
            ))
            container.addView(Button(this).apply {
                text = "✎ इसी सीन से $wanted की पहचान बदलें"
                isAllCaps = false
                setOnClickListener { editCharacterProfile(p, character) }
            })
            container.addView(Button(this).apply {
                text = "▣ $wanted की रेफरेंस तस्वीर चुनें / बदलें"
                isAllCaps = false
                setOnClickListener {
                    pendingCharacterIndex = characterIndex
                    returnToStoryboardAfterCharacterImage = true
                    val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "image/*"
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                    }
                    try {
                        startActivityForResult(pick, characterImageRequest)
                    } catch (_: Exception) {
                        pendingCharacterIndex = -1
                        returnToStoryboardAfterCharacterImage = false
                        Toast.makeText(this@MainActivity, "तस्वीर चुनने वाला ऐप नहीं खुल सका।", Toast.LENGTH_LONG).show()
                    }
                }
            })
            val uriText = character.optString("referenceImageUri").trim()
            if (uriText.isNotBlank()) {
                container.addView(Button(this).apply {
                    text = "तस्वीर हटाएँ"
                    isAllCaps = false
                    setOnClickListener {
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle("रेफरेंस तस्वीर हटाएँ?")
                            .setMessage("$wanted की सेव की हुई रेफरेंस तस्वीर हट जाएगी।")
                            .setNegativeButton("रद्द", null)
                            .setPositiveButton("हटाएँ") { _, _ ->
                                releaseCharacterReferencePermission(uriText)
                                character.remove("referenceImageUri")
                                saveProjects()
                                showStoryboard()
                            }
                            .show()
                    }
                })
                val referenceBitmap = loadCharacterReferenceBitmap(uriText)
                container.addView(label(
                    ReferenceImageStatus.describe(hasReferenceUri = true, isReadable = referenceBitmap != null),
                    12f
                ))
                if (referenceBitmap != null) {
                    container.addView(ImageView(this).apply {
                        setImageBitmap(referenceBitmap)
                        adjustViewBounds = true
                        maxHeight = 280
                        scaleType = ImageView.ScaleType.FIT_CENTER
                    }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(8, 2, 8, 8) })
                } else {
                    container.addView(label("⚠ $wanted की तस्वीर नहीं खुल रही। फाइल हट गई हो सकती है या पढ़ने की अनुमति नहीं है। ऊपर दिए बटन से तस्वीर दोबारा चुनें, या तस्वीर हटाएँ।", 12f))
                }
            } else {
                container.addView(label(
                    ReferenceImageStatus.describe(hasReferenceUri = false, isReadable = false),
                    12f
                ))
            }
        }
    }

    private fun releaseCharacterReferencePermission(uriText: String) {
        try {
            contentResolver.releasePersistableUriPermission(
                Uri.parse(uriText),
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // The grant may already have been revoked; removing the saved reference must still work.
        } catch (_: Exception) {
            // A stale or malformed URI must not block removal from the project.
        }
    }

    private fun loadCharacterReferenceBitmap(uriText: String): android.graphics.Bitmap? {
        return try {
            val uri = Uri.parse(uriText)
            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            val boundsStream = contentResolver.openInputStream(uri) ?: return null
            boundsStream.use { android.graphics.BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val sampleSize = ReferenceImageSizing.sampleSize(bounds.outWidth, bounds.outHeight)
            val options = android.graphics.BitmapFactory.Options().apply { inSampleSize = sampleSize }
            contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, options) }
        } catch (_: SecurityException) {
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun editCharacterProfile(p: JSONObject, character: JSONObject) {
        val roleEdit = field("भूमिका", character.optString("role"))
        val lookEdit = field(
            "स्थायी पहचान, चेहरा/बाल, कपड़े और रंग का विवरण",
            character.optString("look"),
            4
        )
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 4, 20, 4)
            addView(roleEdit)
            addView(lookEdit)
        }
        AlertDialog.Builder(this)
            .setTitle(character.optString("name") + " की पहचान")
            .setView(box)
            .setNegativeButton("रद्द", null)
            .setPositiveButton("सेव करें") { _, _ ->
                character.put("role", roleEdit.text.toString().trim())
                character.put("look", lookEdit.text.toString().trim())
                saveProjects()
                showStoryboard()
            }
            .show()
    }

    private fun chooseSceneCharacters(p: JSONObject, target: EditText) {
        val chars = p.optJSONArray("characters") ?: JSONArray()
        val names = (0 until chars.length()).mapNotNull { index -> chars.optJSONObject(index)?.optString("name")?.trim()?.takeIf { it.isNotEmpty() } }.distinct()
        if (names.isEmpty()) {
            Toast.makeText(this, "पहले कैरेक्टर स्टूडियो में कैरेक्टर बनाएँ।", Toast.LENGTH_LONG).show()
            return
        }
        val selectedNames = target.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        val checked = BooleanArray(names.size) { names[it] in selectedNames }
        AlertDialog.Builder(this).setTitle("इस सीन के कैरेक्टर चुनें")
            .setMultiChoiceItems(names.toTypedArray(), checked) { _, which, isChecked -> checked[which] = isChecked }
            .setNegativeButton("रद्द", null)
            .setPositiveButton("चुनें") { _, _ -> target.setText(names.filterIndexed { index, _ -> checked[index] }.joinToString(", ")) }
            .show()
    }

    private fun addScene(p: JSONObject) {
        val title = field("सीन का नाम")
        val desc = field("सीन में क्या होगा?", "", 4)
        val characterNames = field("इस सीन के कैरेक्टर के नाम (कॉमा से अलग)")
        val choose = Button(this).apply { text = "सेव कैरेक्टर की सूची से चुनें"; isAllCaps = false; setOnClickListener { chooseSceneCharacters(p, characterNames) } }
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20, 4, 20, 4); addView(title); addView(desc); addView(characterNames); addView(choose) }
        AlertDialog.Builder(this).setTitle("नया सीन").setView(box)
            .setNegativeButton("रद्द", null)
            .setPositiveButton("सेव करें") { _, _ ->
                val t = title.text.toString().trim()
                if (t.isNotEmpty()) {
                    val scenes = p.optJSONArray("scenes") ?: JSONArray().also { p.put("scenes", it) }
                    val names = JSONArray()
                    characterNames.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct().forEach { names.put(it) }
                    scenes.put(JSONObject().put("title", t).put("description", desc.text.toString()).put("characterNames", names))
                    saveProjects(); showProject(p)
                    Toast.makeText(this, "सीन सेव हो गया", Toast.LENGTH_SHORT).show()
                } else Toast.makeText(this, "सीन का नाम लिखें", Toast.LENGTH_SHORT).show()
            }.show()
    }


    private fun editScene(p: JSONObject, index: Int) {
        val scenes = p.optJSONArray("scenes") ?: return
        val scene = scenes.optJSONObject(index) ?: return
        val title = field("सीन का नाम", scene.optString("title"))
        val desc = field("सीन में क्या होगा?", scene.optString("description"), 4)
        val existingNames = scene.optJSONArray("characterNames") ?: JSONArray()
        val characterNames = field("इस सीन के कैरेक्टर के नाम (कॉमा से अलग)", (0 until existingNames.length()).map { existingNames.optString(it) }.joinToString(", "))
        val choose = Button(this).apply { text = "सेव कैरेक्टर की सूची से चुनें"; isAllCaps = false; setOnClickListener { chooseSceneCharacters(p, characterNames) } }
        val appearanceNotes = scene.optJSONObject("characterAppearanceNotes") ?: JSONObject()
        val continuityText = if (appearanceNotes.length() == 0) "इस सीन के पात्रों की दिखावट का विवरण कहानी में नहीं मिला।" else
            appearanceNotes.keys().asSequence().map { name -> "$name: ${appearanceNotes.optString(name)}" }.joinToString("\\n")
        val continuity = label("कैरेक्टर की पहचान बनाए रखें:\\n$continuityText", 13f)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20, 4, 20, 4); addView(title); addView(desc); addView(characterNames); addView(choose); addView(continuity) }
        AlertDialog.Builder(this).setTitle("सीन संपादित करें").setView(box)
            .setNegativeButton("रद्द", null)
            .setNeutralButton("हटाएँ") { _, _ ->
                val updated = JSONArray()
                for (i in 0 until scenes.length()) if (i != index) updated.put(scenes.getJSONObject(i))
                p.put("scenes", updated); saveProjects(); showProject(p)
            }
            .setPositiveButton("सेव करें") { _, _ ->
                val t = title.text.toString().trim()
                if (t.isNotEmpty()) {
                    val names = JSONArray()
                    characterNames.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct().forEach { names.put(it) }
                    val refreshedAppearance = JSONObject()
                    val detectedLooks = p.optJSONObject("detectedCharacterLooks") ?: JSONObject()
                    for (nameIndex in 0 until names.length()) {
                        val characterName = names.optString(nameIndex)
                        val look = detectedLooks.optString(characterName)
                        if (look.isNotBlank()) refreshedAppearance.put(characterName, look)
                    }
                    scene.put("title", t).put("description", desc.text.toString()).put("characterNames", names)
                        .put("characterAppearanceNotes", refreshedAppearance)
                    saveProjects(); showProject(p)
                } else Toast.makeText(this, "सीन का नाम लिखें", Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun showCharacters(p: JSONObject) {
        base("कैरेक्टर स्टूडियो", p.optString("name"))
        val chars = p.optJSONArray("characters") ?: JSONArray().also { p.put("characters", it); saveProjects() }
        button("＋ नया कैरेक्टर") {
            val name = field("कैरेक्टर का नाम")
            val role = field("भूमिका (हीरो, दोस्त, विलेन आदि)")
            val look = field("दिखावट और पहचान का विवरण", "", 3)
            val box = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; setPadding(20, 4, 20, 4)
                addView(name); addView(role); addView(look)
            }
            AlertDialog.Builder(this).setTitle("नया कैरेक्टर").setView(box)
                .setNegativeButton("रद्द", null)
                .setPositiveButton("सेव करें") { _, _ ->
                    val n = name.text.toString().trim()
                    if (n.isNotEmpty()) {
                        chars.put(JSONObject().put("name", n).put("role", role.text.toString()).put("look", look.text.toString()))
                        saveProjects(); showCharacters(p)
                    } else Toast.makeText(this, "नाम लिखें", Toast.LENGTH_SHORT).show()
                }.show()
        }
        if (chars.length() == 0) currentContent.addView(label("अभी कोई कैरेक्टर नहीं है।"))
        for (i in 0 until chars.length()) {
            val ch = chars.optJSONObject(i) ?: continue
            currentContent.addView(label(ch.optString("name") + " • " + ch.optString("role") + "\nपहचान/कपड़े: " + ch.optString("look", "विवरण नहीं दिया"), 15f))
            button("✎ पहचान और कपड़े संपादित करें") {
                val roleEdit = field("भूमिका", ch.optString("role"))
                val lookEdit = field("स्थायी पहचान, चेहरा/बाल, कपड़े और रंग का विवरण", ch.optString("look"), 4)
                val editBox = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL; setPadding(20, 4, 20, 4)
                    addView(roleEdit); addView(lookEdit)
                }
                AlertDialog.Builder(this).setTitle(ch.optString("name") + " की पहचान")
                    .setView(editBox)
                    .setNegativeButton("रद्द", null)
                    .setPositiveButton("सेव करें") { _, _ ->
                        ch.put("role", roleEdit.text.toString().trim())
                        ch.put("look", lookEdit.text.toString().trim())
                        saveProjects()
                        showCharacters(p)
                    }.show()
            }
            val ref = ch.optString("referenceImageUri").trim()
            if (ref.isNotBlank()) {
                val referenceBitmap = loadCharacterReferenceBitmap(ref)
                currentContent.addView(label(
                    ReferenceImageStatus.describe(hasReferenceUri = true, isReadable = referenceBitmap != null),
                    12f
                ))
                if (referenceBitmap != null) {
                    currentContent.addView(ImageView(this).apply {
                        setImageBitmap(referenceBitmap)
                        adjustViewBounds = true
                        maxHeight = 280
                        scaleType = ImageView.ScaleType.FIT_CENTER
                    }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(8, 2, 8, 8) })
                } else {
                    currentContent.addView(label("⚠ तस्वीर नहीं खुल रही। अनुमति हट गई हो सकती है या फाइल उपलब्ध नहीं है। दोबारा चुनें या हटाएँ।", 12f))
                }
            } else {
                currentContent.addView(label(
                    ReferenceImageStatus.describe(hasReferenceUri = false, isReadable = false),
                    12f
                ))
            }
            button("कैरेक्टर की रेफरेंस तस्वीर चुनें") {
                pendingCharacterIndex = i
                val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "image/*"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
                try {
                    startActivityForResult(pick, characterImageRequest)
                } catch (_: Exception) {
                    pendingCharacterIndex = -1
                    returnToStoryboardAfterCharacterImage = false
                    Toast.makeText(this, "तस्वीर चुनने वाला ऐप नहीं खुल सका।", Toast.LENGTH_LONG).show()
                }
            }
            if (ref.isNotBlank()) button("इस कैरेक्टर की तस्वीर हटाएँ") {
                AlertDialog.Builder(this)
                    .setTitle("रेफरेंस तस्वीर हटाएँ?")
                    .setMessage(ch.optString("name") + " की सेव तस्वीर हट जाएगी।")
                    .setNegativeButton("रद्द", null)
                    .setPositiveButton("हटाएँ") { _, _ ->
                        releaseCharacterReferencePermission(ref)
                        ch.remove("referenceImageUri")
                        saveProjects()
                        showCharacters(p)
                    }
                    .show()
            }
        }
        currentContent.addView(label("नोट: यहाँ बदला गया पहचान/कपड़ों का विवरण कैरेक्टर प्रोफाइल में सेव रहेगा। यह अभी AI वीडियो में अपने-आप दृश्य बदलाव लागू नहीं करता।", 13f))
        button("प्रोजेक्ट में वापस जाएँ") { showProject(p) }
    }


    private fun showDialogues(p: JSONObject) {
        base("डायलॉग स्टूडियो", p.optString("name"))
        val lines = p.optJSONArray("dialogues") ?: JSONArray().also { p.put("dialogues", it); saveProjects() }
        button("＋ नया डायलॉग") {
            val speaker = field("किस कैरेक्टर का डायलॉग?")
            val words = field("डायलॉग यहाँ लिखें…", "", 4)
            val box = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; setPadding(20, 4, 20, 4)
                addView(speaker); addView(words)
            }
            AlertDialog.Builder(this).setTitle("नया डायलॉग").setView(box)
                .setNegativeButton("रद्द", null)
                .setPositiveButton("सेव करें") { _, _ ->
                    val text = words.text.toString().trim()
                    if (text.isNotEmpty()) {
                        lines.put(JSONObject().put("speaker", speaker.text.toString()).put("text", text))
                        saveProjects(); showDialogues(p)
                    } else Toast.makeText(this, "डायलॉग लिखें", Toast.LENGTH_SHORT).show()
                }.show()
        }
        if (lines.length() == 0) currentContent.addView(label("अभी कोई डायलॉग नहीं है।"))
        for (i in 0 until lines.length()) {
            val item = lines.optJSONObject(i) ?: continue
            button((i + 1).toString() + ". " + item.optString("speaker", "कैरेक्टर") + " — संपादित करें") {
                val speaker = field("किस कैरेक्टर का डायलॉग?", item.optString("speaker"))
                val words = field("डायलॉग यहाँ लिखें…", item.optString("text"), 4)
                val box = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL; setPadding(20, 4, 20, 4)
                    addView(speaker); addView(words)
                }
                AlertDialog.Builder(this).setTitle("डायलॉग संपादित करें").setView(box)
                    .setNegativeButton("रद्द", null)
                    .setNeutralButton("हटाएँ") { _, _ ->
                        val updated = JSONArray()
                        for (j in 0 until lines.length()) if (j != i) updated.put(lines.getJSONObject(j))
                        p.put("dialogues", updated); saveProjects(); showDialogues(p)
                    }
                    .setPositiveButton("सेव करें") { _, _ ->
                        val t = words.text.toString().trim()
                        if (t.isNotEmpty()) {
                            item.put("speaker", speaker.text.toString()).put("text", t)
                            saveProjects(); showDialogues(p)
                        } else Toast.makeText(this, "डायलॉग लिखें", Toast.LENGTH_SHORT).show()
                    }.show()
            }
            currentContent.addView(label(item.optString("text"), 14f))
        }
        currentContent.addView(label("नोट: इस संस्करण में डायलॉग लिखना और सेव करना उपलब्ध है। आवाज़ रिकॉर्डिंग, AI वॉइस और ऑडियो एक्सपोर्ट अभी नहीं हैं।", 13f))
        button("प्रोजेक्ट में वापस जाएँ") { showProject(p) }
    }


    private var voiceEngine: TextToSpeech? = null

    private fun showVoiceStudio(p: JSONObject) {
        base("वॉइस स्टूडियो", p.optString("name"))
        currentContent.addView(label("यह फोन के उपलब्ध Text-to-Speech इंजन से आपके लिखे डायलॉग पढ़ेगा। इंटरनेट या AI वॉइस की गारंटी नहीं है।"))
        val lines = p.optJSONArray("dialogues") ?: JSONArray()
        if (lines.length() == 0) {
            currentContent.addView(label("पहले डायलॉग स्टूडियो में डायलॉग जोड़ें।"))
        } else {
            for (i in 0 until lines.length()) {
                val item = lines.optJSONObject(i) ?: continue
                currentContent.addView(label(item.optString("speaker", "कैरेक्टर") + ": " + item.optString("text"), 15f))
                button("▶ डायलॉग " + (i + 1) + " सुनें") {
                    val words = item.optString("text")
                    if (words.isBlank()) {
                        Toast.makeText(this, "डायलॉग खाली है", Toast.LENGTH_SHORT).show()
                    } else {
                        if (voiceEngine == null) {
                            voiceEngine = TextToSpeech(this) { status ->
                                if (status == TextToSpeech.SUCCESS) {
                                    val result = voiceEngine?.setLanguage(Locale("hi", "IN"))
                                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                                        voiceEngine?.language = Locale.getDefault()
                                    }
                                    voiceEngine?.speak(words, TextToSpeech.QUEUE_FLUSH, null, "dialogue_" + i)
                                } else Toast.makeText(this, "फोन का वॉइस इंजन उपलब्ध नहीं है", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            voiceEngine?.stop()
                            voiceEngine?.speak(words, TextToSpeech.QUEUE_FLUSH, null, "dialogue_" + i)
                        }
                    }
                }
            }
        }
        button("■ आवाज़ रोकें") { voiceEngine?.stop() }
        button("डायलॉग संपादित करें") { showDialogues(p) }
        button("प्रोजेक्ट में वापस जाएँ") { showProject(p) }
    }


    private fun showAiFilmStudio(p: JSONObject) {
        base("AI फिल्म स्टूडियो", p.optString("name"))
        currentContent.addView(label("अपनी फिल्म के लिए AI जनरेशन निर्देश तैयार करें और सेव करें।", 16f))
        currentContent.addView(label("अभी AI मॉडल/सर्वर जुड़ा नहीं है। यह स्क्रीन केवल क्रिएशन योजना सेव करती है; वीडियो या तस्वीर जनरेट नहीं करती।", 13f))
        val modes = listOf("टेक्स्ट से वीडियो", "रेफरेंस तस्वीर से वीडियो", "तस्वीर से वीडियो")
        val mode = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, modes)
        }
        currentContent.addView(label("जनरेशन मोड"))
        currentContent.addView(mode)
        button("＋ रेफरेंस तस्वीर चुनें") {
            val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            startActivityForResult(pick, referenceImageRequest)
        }
        val savedReference = p.optString("referenceImageUri")
        if (savedReference.isNotBlank()) {
            currentContent.addView(label("रेफरेंस तस्वीर चुनी गई है। यह योजना के साथ फोन में लिंक के रूप में सेव रहेगी।"))
            try {
                currentContent.addView(ImageView(this).apply {
                    setImageURI(Uri.parse(savedReference))
                    adjustViewBounds = true
                    maxHeight = 420
                }, LinearLayout.LayoutParams(-1, -2))
            } catch (_: Exception) {
                currentContent.addView(label("तस्वीर का प्रीव्यू उपलब्ध नहीं है; दोबारा चुनें।"))
            }
            button("रेफरेंस तस्वीर हटाएँ") {
                p.remove("referenceImageUri")
                saveProjects()
                showAiFilmStudio(p)
            }
        } else {
            currentContent.addView(label("अभी कोई रेफरेंस तस्वीर नहीं चुनी गई।"))
        }
        val prompt = field("सीन का विस्तार से वर्णन करें: किरदार, जगह, गतिविधि, माहौल…", "", 6)
        currentContent.addView(label("सीन प्रॉम्प्ट"))
        currentContent.addView(prompt)
        val style = field("विजुअल स्टाइल (जैसे 3D कार्टून, सिनेमैटिक)")
        val camera = field("कैमरा/मूवमेंट (जैसे धीमा ट्रैक-इन)")
        val duration = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("5 सेकंड", "8 सेकंड", "10 सेकंड"))
        }
        val ratio = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("16:9 लैंडस्केप", "9:16 पोर्ट्रेट", "1:1 स्क्वायर"))
        }
        currentContent.addView(label("विजुअल स्टाइल")); currentContent.addView(style)
        currentContent.addView(label("कैमरा मूवमेंट")); currentContent.addView(camera)
        currentContent.addView(label("क्लिप अवधि")); currentContent.addView(duration)
        currentContent.addView(label("वीडियो अनुपात")); currentContent.addView(ratio)
        button("क्रिएशन योजना सेव करें") {
            val text = prompt.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(this, "पहले सीन का प्रॉम्प्ट लिखें", Toast.LENGTH_SHORT).show()
            } else {
                val plans = p.optJSONArray("generationBriefs") ?: JSONArray().also { p.put("generationBriefs", it) }
                plans.put(JSONObject()
                    .put("mode", mode.selectedItem.toString())
                    .put("prompt", text)
                    .put("style", style.text.toString())
                    .put("camera", camera.text.toString())
                    .put("duration", duration.selectedItem.toString())
                    .put("ratio", ratio.selectedItem.toString())
                    .put("createdAt", System.currentTimeMillis()))
                saveProjects()
                Toast.makeText(this, "क्रिएशन योजना सेव हो गई", Toast.LENGTH_SHORT).show()
                showAiFilmStudio(p)
            }
        }
        currentContent.addView(label("सेव की गई क्रिएशन योजनाएँ", 18f))
        val plans = p.optJSONArray("generationBriefs") ?: JSONArray()
        if (plans.length() == 0) currentContent.addView(label("अभी कोई योजना सेव नहीं है।"))
        for (i in 0 until plans.length()) {
            val item = plans.optJSONObject(i) ?: continue
            currentContent.addView(label("योजना ${i + 1} • ${item.optString("mode")}\n${item.optString("prompt")}\nस्टाइल: ${item.optString("style")} • कैमरा: ${item.optString("camera")}\n${item.optString("duration")} • ${item.optString("ratio")}", 14f))
            button("योजना ${i + 1} हटाएँ") {
                val updated = JSONArray()
                for (j in 0 until plans.length()) if (j != i) updated.put(plans.getJSONObject(j))
                p.put("generationBriefs", updated)
                saveProjects()
                showAiFilmStudio(p)
            }
        }
        button("＋ पहले सीन जोड़ें") { addScene(p) }
        button("प्रोजेक्ट में वापस जाएँ") { showProject(p) }
    }

    private fun showCameraStudio(p: JSONObject) {
        base("कैमरा स्टूडियो", p.optString("name"))
        val shots = p.optJSONArray("cameraShots") ?: JSONArray().also { p.put("cameraShots", it); saveProjects() }
        currentContent.addView(label("कैमरा शॉट की योजना सेव करें। यह वास्तविक कैमरा रिकॉर्डिंग नहीं है।"))
        button("＋ नया शॉट") {
            val scene = field("सीन नंबर / नाम")
            val framing = field("फ्रेम: क्लोज-अप / मीडियम / वाइड")
            val angle = field("एंगल: आई-लेवल / हाई / लो")
            val movement = field("मूवमेंट: स्टैटिक / पैन / टिल्ट / ट्रैक")
            val note = field("नोट्स", "", 3)
            val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20,4,20,4); addView(scene); addView(framing); addView(angle); addView(movement); addView(note) }
            AlertDialog.Builder(this).setTitle("कैमरा शॉट").setView(box).setNegativeButton("रद्द", null)
                .setPositiveButton("सेव") { _, _ ->
                    if (scene.text.isNotBlank()) {
                        shots.put(JSONObject().put("scene",scene.text.toString()).put("framing",framing.text.toString()).put("angle",angle.text.toString()).put("movement",movement.text.toString()).put("note",note.text.toString()))
                        saveProjects(); showCameraStudio(p)
                    } else Toast.makeText(this,"सीन का नाम लिखें",Toast.LENGTH_SHORT).show()
                }.show()
        }
        if (shots.length()==0) currentContent.addView(label("अभी कोई शॉट नहीं है।"))
        for (i in 0 until shots.length()) {
            val s=shots.optJSONObject(i) ?: continue
            currentContent.addView(label("शॉट ${i+1}: ${s.optString("scene")}\nफ्रेम: ${s.optString("framing")} • एंगल: ${s.optString("angle")}\nमूवमेंट: ${s.optString("movement")}\n${s.optString("note")}"))
            button("शॉट ${i+1} हटाएँ") {
                val a=JSONArray(); for(j in 0 until shots.length()) if(j!=i) a.put(shots.getJSONObject(j))
                p.put("cameraShots",a); saveProjects(); showCameraStudio(p)
            }
        }
        button("वापस") { showProject(p) }
    }

    private fun describeSceneSequence(scenes: JSONArray, index: Int): String {
        if (index <= 0) return "कहानी का क्रम: यह पहला सीन है।"
        val scene = scenes.optJSONObject(index) ?: return "कहानी का क्रम: सीन का विवरण उपलब्ध नहीं।"
        val description = scene.optString("description").trim()
        val opening = description.take(90)
        val connectors = listOf(
            "इसके बाद", "फिर", "तभी", "उसी समय", "अगले दिन", "कुछ देर बाद",
            "थोड़ी देर बाद", "लेकिन", "हालाँकि", "इस बीच", "सुबह", "शाम", "रात",
            "आखिरकार", "दूसरी ओर", "next day", "after that", "then", "meanwhile",
            "later", "however", "finally", "the next morning"
        )
        val matched = connectors.firstOrNull { opening.startsWith(it, ignoreCase = true) }
        return if (matched != null) {
            "कहानी का क्रम: पिछले सीन के बाद का संकेत मिला — \"$matched\"।"
        } else {
            "कहानी का क्रम: यह पिछले सीन के बाद रखा गया है। शुरुआत का संबंध कहानी में साफ़ नहीं लिखा दिखता; जरूरत हो तो जोड़ें।"
        }
    }

    private fun auditSceneSettingContinuity(scenes: JSONArray, index: Int): List<String> {
        if (index <= 0) return listOf("स्थान/समय जाँच: पहला सीन है।")
        val previous = scenes.optJSONObject(index - 1)?.optString("description").orEmpty().lowercase(Locale.ROOT)
        val current = scenes.optJSONObject(index)?.optString("description").orEmpty().lowercase(Locale.ROOT)
        fun detect(text: String, groups: List<Pair<String, List<String>>>): String? =
            groups.firstOrNull { group -> group.second.any { text.contains(it) } }?.first
        val places = listOf(
            "जंगल" to listOf("जंगल", "वन", "forest"),
            "गाँव" to listOf("गाँव", "गांव", "village"),
            "शहर" to listOf("शहर", "city"),
            "घर" to listOf("घर", "मकान", "house", "home"),
            "स्कूल" to listOf("स्कूल", "विद्यालय", "school"),
            "बाजार" to listOf("बाजार", "बाज़ार", "market"),
            "पहाड़" to listOf("पहाड़", "पर्वत", "mountain"),
            "नदी" to listOf("नदी", "river"),
            "समुद्र" to listOf("समुद्र", "समुद्र तट", "beach", "ocean", "sea")
        )
        val times = listOf(
            "सुबह" to listOf("सुबह", "भोर", "morning", "sunrise", "dawn"),
            "दोपहर" to listOf("दोपहर", "noon", "afternoon"),
            "शाम" to listOf("शाम", "सूर्यास्त", "evening", "sunset"),
            "रात" to listOf("रात", "आधी रात", "night", "midnight")
        )
        val oldPlace = detect(previous, places)
        val newPlace = detect(current, places)
        val oldTime = detect(previous, times)
        val newTime = detect(current, times)
        val notes = mutableListOf<String>()
        if (oldPlace != null && newPlace != null && oldPlace != newPlace) {
            notes.add("स्थान बदला दिख रहा है: $oldPlace → $newPlace। कहानी में यात्रा/स्थान बदलने का संकेत जाँचें।")
        }
        if (oldTime != null && newTime != null && oldTime != newTime) {
            notes.add("समय बदला दिख रहा है: $oldTime → $newTime। समय-क्रम कहानी के अनुसार है या नहीं जाँचें।")
        }
        if (notes.isEmpty()) notes.add("स्थान/समय जाँच: पिछले सीन से कोई स्पष्ट बदलाव नहीं मिला; यह नियम-आधारित जाँच है।")
        return notes
    }

    private fun auditCharacterSceneFlow(scenes: JSONArray, index: Int): List<String> {
        val current = scenes.optJSONObject(index)?.optJSONArray("characterNames") ?: JSONArray()
        val currentNames = (0 until current.length()).map { current.optString(it).trim() }
            .filter { it.isNotBlank() }.distinct()
        if (currentNames.isEmpty()) return listOf("कैरेक्टर क्रम: इस सीन में कैरेक्टर सूची खाली है।")
        val previous = scenes.optJSONObject(index - 1)?.optJSONArray("characterNames") ?: JSONArray()
        val previousNames = (0 until previous.length()).map { previous.optString(it).trim() }.toSet()
        val appearedEarlier = mutableSetOf<String>()
        for (sceneIndex in 0 until index) {
            val names = scenes.optJSONObject(sceneIndex)?.optJSONArray("characterNames") ?: continue
            for (nameIndex in 0 until names.length()) {
                names.optString(nameIndex).trim().takeIf { it.isNotBlank() }?.let { appearedEarlier.add(it) }
            }
        }
        val firstTime = currentNames.filter { it !in appearedEarlier }
        val returning = currentNames.filter { it in appearedEarlier && it !in previousNames }
        val continuing = currentNames.filter { it in previousNames }
        val notes = mutableListOf<String>()
        if (firstTime.isNotEmpty()) notes.add("पहली बार आने वाले कैरेक्टर: " + firstTime.joinToString(", "))
        if (returning.isNotEmpty()) notes.add("पहले आ चुके, अब लौटे कैरेक्टर: " + returning.joinToString(", "))
        if (continuing.isNotEmpty()) notes.add("पिछले सीन से जारी कैरेक्टर: " + continuing.joinToString(", "))
        return notes
    }

    private fun auditSceneContinuity(scene: JSONObject): List<String> {
        val notes = mutableListOf<String>()
        val assigned = scene.optJSONArray("characterNames") ?: JSONArray()
        val assignedNames = (0 until assigned.length()).map { assigned.optString(it).trim() }
            .filter { it.isNotBlank() }.toSet()
        val dialogues = scene.optJSONArray("dialogues") ?: JSONArray()
        val unassignedSpeakers = (0 until dialogues.length()).mapNotNull { index ->
            dialogues.optJSONObject(index)?.optString("speaker")?.trim()?.takeIf { it.isNotBlank() && it !in assignedNames }
        }.distinct()
        if (unassignedSpeakers.isNotEmpty()) {
            notes.add("कहानी-जाँच: डायलॉग बोलने वाले कैरेक्टर इस सीन की सूची में नहीं हैं — " + unassignedSpeakers.joinToString(", "))
        }
        val appearance = scene.optJSONObject("characterAppearanceNotes") ?: JSONObject()
        val missingAppearance = assignedNames.filter { name -> appearance.optString(name).isBlank() }
        if (missingAppearance.isNotEmpty()) {
            notes.add("पहचान-जाँच: इन पात्रों की दिखावट का नोट इस सीन में उपलब्ध नहीं — " + missingAppearance.joinToString(", "))
        }
        if (notes.isEmpty()) notes.add("कहानी-जाँच: डायलॉग और कैरेक्टर सूची में कोई साफ़ अंतर नहीं मिला।")
        return notes
    }

    private fun auditSceneNotes(p: JSONObject, scene: JSONObject): List<String> {
        val notes = mutableListOf<String>()
        val title = scene.optString("title").trim()
        val description = scene.optString("description").trim()
        if (title.isEmpty()) notes.add("जाँच: सीन का नाम नहीं लिखा है।")
        if (description.isEmpty()) notes.add("जाँच: इस सीन का विवरण खाली है।")
        val savedCharacters = p.optJSONArray("characters") ?: JSONArray()
        val savedNames = (0 until savedCharacters.length()).mapNotNull { index ->
            savedCharacters.optJSONObject(index)?.optString("name")?.trim()?.takeIf { it.isNotEmpty() }
        }.toSet()
        val assigned = scene.optJSONArray("characterNames") ?: JSONArray()
        val missing = (0 until assigned.length()).map { assigned.optString(it).trim() }
            .filter { it.isNotEmpty() && it !in savedNames }.distinct()
        if (missing.isNotEmpty()) notes.add("जाँच: इन कैरेक्टर का विवरण सेव सूची में नहीं मिला — " + missing.joinToString(", "))
        if (notes.isEmpty()) notes.add("जाँच: सीन का नाम और विवरण भरा है; कैरेक्टर नाम भी सेव सूची से मिलते हैं।")
        return notes
    }

    private fun buildProductionPlanText(p: JSONObject, scenes: JSONArray): String {
        val totalSeconds = applyPlannedSceneDurations(scenes, p.optInt("targetDurationSeconds", 600))
        val out = StringBuilder()
        out.append("SARATHI FILM PRODUCTION PLAN\n")
        out.append("फिल्म: ").append(p.optString("name", "बिना नाम")).append("\n")
        out.append("स्टाइल: ").append(p.optString("visualStyle", "3D कार्टून")).append("\n")
        out.append("नियोजित अवधि: ").append(totalSeconds / 60).append(" मिनट ")
            .append(totalSeconds % 60).append(" सेकंड\n")
        out.append("नोट: यह निर्माण योजना है, तैयार AI वीडियो नहीं।\n\n")
        out.append("मूल कहानी:\n").append(p.optString("story", "कहानी उपलब्ध नहीं है")).append("\n\n")
        for (i in 0 until scenes.length()) {
            val scene = scenes.optJSONObject(i) ?: continue
            val description = scene.optString("description")
            out.append("सीन ").append(i + 1).append(": ").append(scene.optString("title")).append("\n")
            out.append(describeSceneSequence(scenes, i)).append("\n")
            auditSceneSettingContinuity(scenes, i).forEach { out.append(it).append("\n") }
            auditCharacterSceneFlow(scenes, i).forEach { out.append(it).append("\n") }
            out.append("समय: ").append(scene.optInt("plannedDurationSeconds", 0)).append(" सेकंड\n")
            out.append("कहानी: ").append(description).append("\n")
            auditSceneNotes(p, scene).forEach { out.append(it).append("\n") }
            auditSceneContinuity(scene).forEach { out.append(it).append("\n") }
            val names = scene.optJSONArray("characterNames") ?: JSONArray()
            if (names.length() > 0) {
                out.append("कैरेक्टर: ")
                out.append((0 until names.length()).joinToString(", ") { names.optString(it) }).append("\n")
            }
            val lines = scene.optJSONArray("dialogues") ?: JSONArray()
            for (d in 0 until lines.length()) {
                val line = lines.optJSONObject(d) ?: continue
                out.append("डायलॉग — ").append(line.optString("speaker")).append(": ")
                    .append(line.optString("text")).append("\n")
            }
            out.append(suggestCharacterAction(description)).append("\n")
            out.append(suggestVisualFocus(description)).append("\n")
            out.append(suggestShotDirection(description)).append("\n")
            out.append(suggestSceneLocation(description)).append("\\n")
            out.append(suggestTimeOfDay(description)).append("\\n")
            out.append(suggestSceneLook(description)).append("\n")
            out.append(suggestMusicMood(description)).append("\n")
            out.append(suggestSceneTransition(description)).append("\n\n")
        }
        return out.toString()
    }

    private fun showTimeline(p: JSONObject) {
        base("टाइमलाइन स्टूडियो",p.optString("name"))
        val scenes=p.optJSONArray("scenes") ?: JSONArray()
        val plannedTotal = applyPlannedSceneDurations(scenes, p.optInt("targetDurationSeconds", 600))
        saveProjects()
        currentContent.addView(label("सीन का क्रम बदलने के लिए ऊपर/नीचे दबाएँ। बदलाव सेव होगा।"))
        if(scenes.length()==0) currentContent.addView(label("पहले सीन जोड़ें।"))
        else currentContent.addView(label("कुल नियोजित अवधि: ${plannedTotal / 60} मिनट ${plannedTotal % 60} सेकंड। हर सीन को कम-से-कम 10 सेकंड मिलेंगे; बाकी समय कहानी और संवाद के हिसाब से बाँटा जाएगा। यह योजना है; MP4 प्रीव्यू अभी हर सीन को 3 सेकंड दिखाता है।", 14f))
        for(i in 0 until scenes.length()) {
            val s=scenes.optJSONObject(i) ?: continue
            val description = s.optString("description")
            val auditNotes = auditSceneNotes(p, s).joinToString("\n")
            val continuityNotes = auditSceneContinuity(s).joinToString("\n")
            val sequenceNote = describeSceneSequence(scenes, i)
            val settingNotes = auditSceneSettingContinuity(scenes, i).joinToString("\n")
            val characterFlowNotes = auditCharacterSceneFlow(scenes, i).joinToString("\n")
            val productionNotes = listOf(
                suggestCharacterAction(description),
                suggestVisualFocus(description),
                suggestShotDirection(description),
                suggestSceneLocation(description),
                suggestTimeOfDay(description),
                suggestSceneLook(description),
                suggestMusicMood(description),
                suggestSceneTransition(description)
            ).joinToString("\n")
            currentContent.addView(label("${i+1}. ${s.optString("title")} • नियोजित समय: ${s.optInt("plannedDurationSeconds", 0)} सेकंड\n${description}\n\n${sequenceNote}\n${settingNotes}\n${characterFlowNotes}\n${auditNotes}\n${continuityNotes}\n\n${productionNotes}"))
            val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
            if(i>0) row.addView(Button(this).apply { text="↑ ऊपर"; isAllCaps=false; setOnClickListener { moveScene(p,i,i-1) } },LinearLayout.LayoutParams(0,-2,1f))
            if(i<scenes.length()-1) row.addView(Button(this).apply { text="↓ नीचे"; isAllCaps=false; setOnClickListener { moveScene(p,i,i+1) } },LinearLayout.LayoutParams(0,-2,1f))
            currentContent.addView(row)
        }
        button("＋ नया सीन") { addScene(p) }
        button("📄 पूरी फिल्म की योजना शेयर / सेव करें") {
            val plan = buildProductionPlanText(p, scenes)
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, p.optString("name", "Sarathi Film Plan") + " - फिल्म योजना")
                putExtra(Intent.EXTRA_TEXT, plan)
            }
            startActivity(Intent.createChooser(share, "फिल्म की योजना शेयर या सेव करें"))
        }
        button("🎞️ स्टोरीबोर्ड से MP4 वीडियो बनाएँ") {
            val snapshot = JSONArray(scenes.toString())
            Toast.makeText(this, "वीडियो बन रहा है… कृपया ऐप खुला रखें।", Toast.LENGTH_LONG).show()
            StoryboardVideoExporter.export(this, snapshot) { result, error ->
                runOnUiThread {
                    if (result != null) {
                        val saved = result.uri?.toString() ?: result.file?.absolutePath.orEmpty()
                        Toast.makeText(this, "MP4 वीडियो सेव हो गया: " + saved, Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this, error ?: "वीडियो नहीं बन सका।", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        button("वापस") { showProject(p) }
    }

    override fun onDestroy() {
        voiceEngine?.stop()
        voiceEngine?.shutdown()
        voiceEngine = null
        super.onDestroy()
    }

    private fun moveScene(p: JSONObject, from: Int, to: Int) {
        val old=p.optJSONArray("scenes") ?: return
        if(from !in 0 until old.length() || to !in 0 until old.length()) return
        val items=ArrayList<JSONObject>()
        for(i in 0 until old.length()) items.add(old.getJSONObject(i))
        val moved=items.removeAt(from); items.add(to,moved)
        val updated=JSONArray(); items.forEach { updated.put(it) }
        p.put("scenes",updated); saveProjects(); showTimeline(p)
    }

    private fun suggestShotDirection(description: String): String {
        val t = description.lowercase(Locale.ROOT)
        return when {
            listOf("दौड़", "भाग", "chase", "running", "दौड़ता", "दौड़ती").any { t.contains(it) } ->
                "कैमरा सुझाव: पात्र के साथ साइड ट्रैकिंग शॉट; गति दिखाने के लिए हल्का वाइड फ्रेम।"
            listOf("बात", "संवाद", "कहा", "पूछा", "dialogue", "talk", "बोला").any { t.contains(it) } ->
                "कैमरा सुझाव: बोलने वाले पात्र का मीडियम क्लोज-अप; जवाब पर दूसरे पात्र का रिएक्शन शॉट।"
            listOf("पहाड़", "जंगल", "शहर", "गाँव", "समुद्र", "mountain", "forest", "city", "village", "ocean").any { t.contains(it) } ->
                "कैमरा सुझाव: जगह दिखाने के लिए एस्टैब्लिशिंग वाइड शॉट; फिर धीरे-धीरे पात्र की ओर बढ़ें।"
            listOf("रोया", "दुख", "उदास", "sad", "cry").any { t.contains(it) } ->
                "कैमरा सुझाव: भाव दिखाने के लिए स्थिर क्लोज-अप और धीमा पुश-इन।"
            listOf("लड़ाई", "युद्ध", "टकराव", "fight", "battle").any { t.contains(it) } ->
                "कैमरा सुझाव: दोनों पात्रों का वाइड शॉट; एक्शन साफ दिखाने के लिए स्थिर फ्रेम।"
            else -> "कैमरा सुझाव: पहले वाइड शॉट से जगह दिखाएँ, फिर पात्र और गतिविधि पर मीडियम शॉट लें।"
        }
    }

    private fun suggestMusicMood(description: String): String {
        val t = description.lowercase(Locale.ROOT)
        return when {
            listOf("खुश", "हँसा", "जश्न", "जीत", "happy", "celebration", "victory").any { t.contains(it) } ->
                "संगीत का मूड: हल्का खुशमिजाज और उत्साह भरा बैकग्राउंड संगीत।"
            listOf("दुख", "रोया", "अकेला", "बिछड़", "sad", "cry", "lonely", "goodbye").any { t.contains(it) } ->
                "संगीत का मूड: धीमा और शांत भावनात्मक संगीत; संवाद साफ सुनाई दें।"
            listOf("रहस्य", "डर", "अंधेरा", "खतरा", "mystery", "scary", "dark", "danger").any { t.contains(it) } ->
                "संगीत का मूड: हल्का रहस्यमय तनाव; आवाज बहुत तेज न रखें।"
            listOf("दौड़", "पीछा", "लड़ाई", "युद्ध", "भाग", "chase", "fight", "battle").any { t.contains(it) } ->
                "संगीत का मूड: तेज गति वाला एक्शन रिदम; जरूरी ध्वनि प्रभावों के लिए जगह रखें।"
            listOf("प्यार", "दोस्ती", "मिलन", "परिवार", "love", "friend", "reunion", "family").any { t.contains(it) } ->
                "संगीत का मूड: गर्मजोशी भरी मधुर धुन; संवाद के नीचे धीमी आवाज रखें।"
            else -> "संगीत का मूड: दृश्य के भाव के अनुसार हल्का बैकग्राउंड संगीत; संवाद सबसे साफ रहें।"
        }
    }

    private fun suggestSceneTransition(description: String): String {
        val t = description.lowercase(Locale.ROOT)
        return when {
            listOf("अचानक", "तभी", "लेकिन", "मगर", "सामने", "suddenly", "but", "however").any { t.contains(it) } ->
                "सीन बदलाव: कहानी के इस मोड़ पर छोटा कट रखें, ताकि घटना का असर साफ रहे।"
            listOf("फिर", "इसके बाद", "अगले दिन", "सुबह", "बाद में", "then", "next day", "later").any { t.contains(it) } ->
                "सीन बदलाव: समय आगे बढ़ने का संकेत देने के लिए सॉफ्ट फेड या छोटा टाइम-जंप रखें।"
            listOf("जंगल", "शहर", "गाँव", "महल", "कमरा", "समुद्र", "forest", "city", "village", "castle", "room", "ocean").any { t.contains(it) } ->
                "सीन बदलाव: नई जगह दिखाने के लिए पहले लोकेशन का छोटा वाइड शॉट रखें।"
            listOf("सपना", "याद", "बीता हुआ", "dream", "memory", "flashback").any { t.contains(it) } ->
                "सीन बदलाव: सपना/याद दिखाने के लिए हल्का फेड और अलग रंग-टोन रखें।"
            else -> "सीन बदलाव: कहानी की गति के अनुसार साफ कट रखें; अनावश्यक ट्रांज़िशन न जोड़ें।"
        }
    }

    private fun suggestCharacterAction(description: String): String {
        val t = description.lowercase(Locale.ROOT)
        return when {
            listOf("दौड़", "भाग", "running", "chase").any { t.contains(it) } ->
                "पात्र की गतिविधि: शरीर को आगे झुकाकर दौड़ने की दिशा में स्वाभाविक कदम दिखाएँ।"
            listOf("बैठ", "कुर्सी", "बैठा", "बैठी", "sit", "sitting").any { t.contains(it) } ->
                "पात्र की गतिविधि: बैठने की मुद्रा और दूसरे पात्र/वस्तु की ओर ध्यान दिखाएँ।"
            listOf("देखा", "निहार", "देखती", "देखता", "look", "watch").any { t.contains(it) } ->
                "पात्र की गतिविधि: पहले नजर लक्ष्य की ओर जाए, फिर चेहरा उसी दिशा में मुड़े।"
            listOf("कहा", "बोला", "पूछा", "जवाब", "said", "asked", "replied").any { t.contains(it) } ->
                "पात्र की गतिविधि: बोलते समय हल्के चेहरे के भाव और स्वाभाविक हाथ के इशारे रखें।"
            listOf("उठाया", "पकड़ा", "खोला", "रखा", "picked", "held", "opened").any { t.contains(it) } ->
                "पात्र की गतिविधि: हाथ वस्तु तक पहुँचे, उसे पकड़े और काम पूरा करे—गतिविधि स्पष्ट दिखाएँ।"
            else -> "पात्र की गतिविधि: कहानी में लिखे काम को साफ, क्रमबद्ध और स्वाभाविक रूप से दिखाएँ।"
        }
    }

    private fun suggestVisualFocus(description: String): String {
        val t = description.lowercase(Locale.ROOT)
        return when {
            listOf("दरवाजा", "खिड़की", "door", "window").any { t.contains(it) } ->
                "दृश्य का मुख्य फोकस: दरवाज़ा/खिड़की और उसे इस्तेमाल करता पात्र साफ दिखे।"
            listOf("पत्र", "किताब", "चिट्ठी", "नक्शा", "book", "letter", "map").any { t.contains(it) } ->
                "दृश्य का मुख्य फोकस: जरूरी वस्तु का क्लोज-अप, फिर उसे देखते पात्र का चेहरा।"
            listOf("चेहरा", "आँख", "मुस्कुर", "रोया", "face", "eyes", "smile").any { t.contains(it) } ->
                "दृश्य का मुख्य फोकस: पात्र के चेहरे के भाव स्पष्ट दिखाएँ।"
            listOf("दौड़", "भाग", "चलता", "चलती", "running", "walk").any { t.contains(it) } ->
                "दृश्य का मुख्य फोकस: पात्र का पूरा शरीर और उसकी चलने/दौड़ने की दिशा दिखाएँ।"
            listOf("उठाया", "पकड़ा", "खोला", "रखा", "picked", "opened", "held").any { t.contains(it) } ->
                "दृश्य का मुख्य फोकस: हाथ की गतिविधि और संबंधित वस्तु एक ही फ्रेम में दिखाएँ।"
            else -> "दृश्य का मुख्य फोकस: कहानी में इस पल सबसे जरूरी पात्र और उसकी गतिविधि को साफ रखें।"
        }
    }

    private fun suggestSceneLocation(description: String): String {
        val t = description.lowercase(Locale.ROOT)
        val places = listOf(
            "जंगल" to listOf("जंगल", "वन", "forest"),
            "गाँव" to listOf("गाँव", "गांव", "village"),
            "शहर" to listOf("शहर", "city"),
            "बाजार" to listOf("बाजार", "बाज़ार", "market"),
            "घर/कमरा" to listOf("घर", "कमरा", "आँगन", "room", "home", "house"),
            "स्कूल" to listOf("स्कूल", "विद्यालय", "school"),
            "पहाड़" to listOf("पहाड़", "पर्वत", "mountain"),
            "नदी/तालाब" to listOf("नदी", "तालाब", "झील", "river", "lake", "pond"),
            "समुद्र/समुद्र तट" to listOf("समुद्र", "समुद्र तट", "beach", "ocean", "sea"),
            "खेत" to listOf("खेत", "farm", "field"),
            "महल" to listOf("महल", "किला", "palace", "castle")
        )
        val found = places.firstOrNull { entry -> entry.second.any { t.contains(it) } }
        return if (found != null) "जगह का सुझाव: ${found.first} (कहानी के शब्दों से पहचाना गया)।"
        else "जगह का सुझाव: कहानी में जगह साफ नहीं मिली; सीन संपादित करके जगह जोड़ें।"
    }

    private fun suggestTimeOfDay(description: String): String {
        val t = description.lowercase(Locale.ROOT)
        val time = when {
            listOf("आधी रात", "midnight").any { t.contains(it) } -> "आधी रात"
            listOf("सुबह", "भोर", "सूर्योदय", "morning", "sunrise", "dawn").any { t.contains(it) } -> "सुबह"
            listOf("दोपहर", "noon", "afternoon").any { t.contains(it) } -> "दोपहर"
            listOf("शाम", "सूर्यास्त", "evening", "sunset").any { t.contains(it) } -> "शाम"
            listOf("रात", "अंधेरा", "night", "dark").any { t.contains(it) } -> "रात"
            else -> "समय स्पष्ट नहीं"
        }
        return "समय: ${time} (कहानी के शब्दों से पहचाना गया)।"
    }

    private fun suggestSceneLook(description: String): String {
        val t = description.lowercase(Locale.ROOT)
        val lighting = when {
            listOf("रात", "अंधेरा", "night", "dark").any { t.contains(it) } ->
                "रोशनी: रात का नीला/हल्का चाँदनी वाला प्रकाश।"
            listOf("सुबह", "सूर्योदय", "sunrise", "morning").any { t.contains(it) } ->
                "रोशनी: सुबह की नरम सुनहरी रोशनी।"
            listOf("शाम", "सूर्यास्त", "sunset", "evening").any { t.contains(it) } ->
                "रोशनी: सूर्यास्त की गर्म नारंगी रोशनी।"
            listOf("बारिश", "वर्षा", "rain", "storm").any { t.contains(it) } ->
                "रोशनी: बादलों वाली ठंडी, मुलायम रोशनी।"
            else -> "रोशनी: दृश्य के अनुसार प्राकृतिक संतुलित रोशनी।"
        }
        val ambience = when {
            listOf("जंगल", "पेड़", "forest", "trees").any { t.contains(it) } ->
                "माहौल की ध्वनि: हल्की हवा और पक्षियों की आवाज़।"
            listOf("समुद्र", "नदी", "झील", "ocean", "river", "lake").any { t.contains(it) } ->
                "माहौल की ध्वनि: पानी की हल्की लहरें।"
            listOf("बारिश", "वर्षा", "rain").any { t.contains(it) } ->
                "माहौल की ध्वनि: हल्की बारिश और दूर की गरज।"
            listOf("शहर", "बाजार", "सड़क", "city", "market", "street").any { t.contains(it) } ->
                "माहौल की ध्वनि: हल्की शहर/बाजार की पृष्ठभूमि।"
            listOf("गाँव", "खेत", "village", "farm").any { t.contains(it) } ->
                "माहौल की ध्वनि: हवा और दूर के ग्रामीण परिवेश की आवाज़ें।"
            else -> "माहौल की ध्वनि: दृश्य के अनुरूप हल्की पृष्ठभूमि ध्वनि।"
        }
        return lighting + "\n" + ambience
    }

    private fun showContinuityAudit(p: JSONObject) {
        val scenes = p.optJSONArray("scenes") ?: JSONArray()
        val chars = p.optJSONArray("characters") ?: JSONArray()
        val knownNames = (0 until chars.length()).mapNotNull { i ->
            chars.optJSONObject(i)?.optString("name")?.trim()?.takeIf { it.isNotEmpty() }
        }.toSet()
        val counts = linkedMapOf<String, Int>()
        val issues = mutableListOf<String>()
        val missingReferenceByCharacter = linkedMapOf<String, Int>()
        var scenesWithoutCharacters = 0
        for (i in 0 until scenes.length()) {
            val scene = scenes.optJSONObject(i) ?: continue
            val assigned = scene.optJSONArray("characterNames") ?: JSONArray()
            if (assigned.length() == 0) {
                scenesWithoutCharacters++
                issues.add("सीन ${i + 1}: कोई कैरेक्टर तय नहीं है।")
            }
            for (j in 0 until assigned.length()) {
                val name = assigned.optString(j).trim()
                if (name.isBlank()) continue
                counts[name] = (counts[name] ?: 0) + 1
                if (knownNames.isNotEmpty() && name !in knownNames) {
                    issues.add("सीन ${i + 1}: '$name' कैरेक्टर स्टूडियो की सूची में नहीं मिला।")
                } else {
                    var profile: JSONObject? = null
                    for (characterIndex in 0 until chars.length()) {
                        val candidate = chars.optJSONObject(characterIndex) ?: continue
                        if (candidate.optString("name").trim() == name) {
                            profile = candidate
                            break
                        }
                    }
                    if (profile != null && profile.optString("look").isBlank()) {
                        issues.add("सीन ${i + 1}: '$name' की स्थायी पहचान/कपड़ों का विवरण खाली है।")
                    }
                    if (profile != null && profile.optString("referenceImageUri").isBlank()) {
                        missingReferenceByCharacter[name] = (missingReferenceByCharacter[name] ?: 0) + 1
                        issues.add("सीन ${i + 1}: '$name' की रेफरेंस तस्वीर मौजूद नहीं है। तस्वीर हटाई गई हो सकती है या अभी जोड़ी नहीं गई है।")
                    }
                }
            }
            val lines = scene.optJSONArray("dialogues") ?: JSONArray()
            for (j in 0 until lines.length()) {
                val speaker = lines.optJSONObject(j)?.optString("speaker").orEmpty().trim()
                if (speaker.isNotBlank() && knownNames.isNotEmpty() && speaker !in knownNames) {
                    issues.add("सीन ${i + 1}: डायलॉग बोलने वाला '$speaker' सेव कैरेक्टर में नहीं मिला।")
                }
            }
        }
        val report = StringBuilder("कैरेक्टर उपस्थिति:\\n")
        if (counts.isEmpty()) report.append("अभी सीन में कैरेक्टर असाइन नहीं हैं।\\n")
        counts.forEach { (name, count) -> report.append("• ").append(name).append(": ").append(count).append(" सीन\\n") }
        report.append("\\nरेफरेंस तस्वीर की स्थिति:\\n")
        if (missingReferenceByCharacter.isEmpty()) report.append("सभी असाइन किए गए और पहचाने गए कैरेक्टर के लिए तस्वीर का URI सेव है।\\n")
        else missingReferenceByCharacter.forEach { (name, count) ->
            report.append("• ").append(name).append(": ").append(count).append(" सीन में तस्वीर नहीं है।\\n")
        }
        report.append("बिना कैरेक्टर वाले सीन: ").append(scenesWithoutCharacters).append("\\n")
        report.append("\\nजाँच परिणाम:\\n")
        if (issues.isEmpty()) report.append("इस जाँच में कोई स्पष्ट नाम/असाइनमेंट समस्या नहीं मिली।")
        else issues.take(30).forEach { report.append("• ").append(it).append("\\n") }
        if (issues.size > 30) report.append("और ").append(issues.size - 30).append(" समस्या(एँ)।")
        AlertDialog.Builder(this).setTitle("कैरेक्टर कंटिन्यूटी जाँच")
            .setMessage(report.toString())
            .setPositiveButton("ठीक है", null)
            .show()
    }

    private fun showStoryboard() {
        val p = getActive()
        base("स्टोरीबोर्ड", p?.optString("name") ?: "पहले प्रोजेक्ट बनाएँ")
        if (p == null) {
            currentContent.addView(label("स्टोरीबोर्ड बनाने के लिए पहले प्रोजेक्ट बनाएँ।"))
            button("प्रोजेक्ट बनाएँ") { createProject() }
            return
        }
        val scenes = p.optJSONArray("scenes") ?: JSONArray()
        currentContent.addView(label("कुल सीन: " + scenes.length()))
        button("✓ कैरेक्टर कंटिन्यूटी जाँचें") { showContinuityAudit(p) }
        button("＋ नया सीन जोड़ें") { addScene(p) }
        if (scenes.length() == 0) currentContent.addView(label("सीन जोड़ने पर वे यहाँ क्रम से दिखाई देंगे।"))
        for (i in 0 until scenes.length()) {
            val s = scenes.optJSONObject(i) ?: continue
            currentContent.addView(TextView(this).apply {
                val assigned = s.optJSONArray("characterNames") ?: JSONArray()
                val names = if (assigned.length() > 0) "\nकैरेक्टर: " + (0 until assigned.length()).joinToString(", ") { assigned.optString(it) } else ""
                val sceneLines = s.optJSONArray("dialogues") ?: JSONArray()
                val dialogueText = if (sceneLines.length() > 0) "\nडायलॉग:\n" + (0 until sceneLines.length()).joinToString("\n") { d ->
                    val line = sceneLines.optJSONObject(d)
                    (line?.optString("speaker") ?: "कैरेक्टर") + ": " + (line?.optString("text") ?: "")
                } else ""
                val shotSuggestion = suggestShotDirection(s.optString("description"))
                val sceneLook = suggestSceneLook(s.optString("description"))
                val visualFocus = suggestVisualFocus(s.optString("description"))
                val characterAction = suggestCharacterAction(s.optString("description"))
                val transition = suggestSceneTransition(s.optString("description"))
                val musicMood = suggestMusicMood(s.optString("description"))
                text = "सीन " + (i + 1) + ": " + s.optString("title") + "\n" + s.optString("description") + "\nस्थान: " + s.optString("locationHint", "कहानी में स्पष्ट नहीं") + " | समय: " + s.optString("timeHint", "कहानी में स्पष्ट नहीं") + names + dialogueText + "\n\n" + characterAction + "\n" + visualFocus + "\n" + shotSuggestion + "\n" + sceneLook + "\n" + musicMood + "\n" + transition
                textSize = 16f; setTextColor(ink); setPadding(14, 14, 14, 14); setBackgroundColor(Color.WHITE)
            }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 6, 0, 6) })
            addSceneCharacterPreviews(p, s, currentContent)
            val sceneActions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            sceneActions.addView(Button(this).apply {
                text = "✎ एडिट"
                isAllCaps = false
                setOnClickListener { editScene(p, i) }
            }, LinearLayout.LayoutParams(0, -2, 1f))
            sceneActions.addView(Button(this).apply {
                text = "↑ ऊपर"
                isAllCaps = false
                isEnabled = i > 0
                setOnClickListener {
                    val updated = JSONArray()
                    for (index in 0 until scenes.length()) {
                        when (index) {
                            i - 1 -> updated.put(scenes.optJSONObject(i))
                            i -> updated.put(scenes.optJSONObject(i - 1))
                            else -> updated.put(scenes.optJSONObject(index))
                        }
                    }
                    p.put("scenes", updated)
                    saveProjects()
                    showStoryboard()
                }
            }, LinearLayout.LayoutParams(0, -2, 1f))
            sceneActions.addView(Button(this).apply {
                text = "↓ नीचे"
                isAllCaps = false
                isEnabled = i < scenes.length() - 1
                setOnClickListener {
                    val updated = JSONArray()
                    for (index in 0 until scenes.length()) {
                        when (index) {
                            i -> updated.put(scenes.optJSONObject(i + 1))
                            i + 1 -> updated.put(scenes.optJSONObject(i))
                            else -> updated.put(scenes.optJSONObject(index))
                        }
                    }
                    p.put("scenes", updated)
                    saveProjects()
                    showStoryboard()
                }
            }, LinearLayout.LayoutParams(0, -2, 1f))
            currentContent.addView(sceneActions)
        }
        button("प्रोजेक्ट में वापस जाएँ") { showProject(p) }
    }
}
