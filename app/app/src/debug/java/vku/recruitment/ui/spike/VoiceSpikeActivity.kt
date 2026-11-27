package vku.recruitment.ui.spike

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.theme.JobspotTheme

/** Phase 0 spike: Android on-device STT + TTS, with latency log. Not shipped. */
class VoiceSpikeActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JobspotTheme {
                var lang by remember { mutableStateOf("vi-VN") }
                var status by remember { mutableStateOf("Chưa bắt đầu") }
                val log = remember { mutableStateListOf<String>() }
                val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
                    status = if (it) "Đã cấp quyền mic" else "Bị từ chối quyền mic"
                }
                fun add(s: String) { log.add(0, s) }

                Screen("Voice spike (Phase 0)") {
                    Text("Ngôn ngữ: $lang", style = MaterialTheme.typography.bodyLarge)
                    Text("STT khả dụng: ${SpeechRecognizer.isRecognitionAvailable(this@VoiceSpikeActivity)}")
                    Text("Trạng thái: $status")
                    Spacer(Modifier.height(8.dp))
                    Action("Đổi ngôn ngữ (vi/en)", { lang = if (lang == "vi-VN") "en-US" else "vi-VN" }, true)
                    Action("Xin quyền mic", { perm.launch(Manifest.permission.RECORD_AUDIO) })
                    Action("Đọc to câu hỏi mẫu", {
                        val text = if (lang == "vi-VN") "Hãy giới thiệu ngắn gọn về bản thân bạn." else "Tell me about yourself."
                        speak(lang, text, ::add) { status = it }
                    })
                    Action("Nói (nhận dạng)", {
                        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
                            status = "Cần cấp quyền mic trước"
                        else listen(lang, ::add) { status = it }
                    })
                    Spacer(Modifier.height(8.dp))
                    log.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
    }

    private fun speak(lang: String, text: String, log: (String) -> Unit, st: (String) -> Unit) {
        val t0 = SystemClock.elapsedRealtime()
        tts?.shutdown()
        tts = TextToSpeech(this) { code ->
            if (code != TextToSpeech.SUCCESS) { st("TTS lỗi init"); log("TTS init lỗi $code"); return@TextToSpeech }
            val r = tts!!.setLanguage(Locale.forLanguageTag(lang))
            log("TTS setLanguage($lang)=$r; engine=${tts!!.defaultEngine}")
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                st("TTS không hỗ trợ $lang"); return@TextToSpeech
            }
            tts!!.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) = runOnUiThread { log("TTS bắt đầu phát sau ${SystemClock.elapsedRealtime() - t0} ms"); st("Đang đọc") }
                override fun onDone(id: String?) = runOnUiThread { log("TTS xong sau ${SystemClock.elapsedRealtime() - t0} ms"); st("Đã đọc xong") }
                @Deprecated("Deprecated in Java")
                override fun onError(id: String?) = runOnUiThread { log("TTS lỗi"); st("TTS lỗi") }
            })
            tts!!.speak(text, TextToSpeech.QUEUE_FLUSH, null, "q1")
        }
    }

    private fun listen(lang: String, log: (String) -> Unit, st: (String) -> Unit) {
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        var tStart = 0L
        var tEnd = 0L
        recognizer!!.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(p: Bundle?) { tStart = SystemClock.elapsedRealtime(); st("Đang nghe… hãy nói") }
            override fun onBeginningOfSpeech() { log("Phát hiện giọng sau ${SystemClock.elapsedRealtime() - tStart} ms") }
            override fun onEndOfSpeech() { tEnd = SystemClock.elapsedRealtime(); st("Đang xử lý") }
            override fun onError(e: Int) { log("STT lỗi mã $e"); st("STT lỗi $e") }
            override fun onResults(r: Bundle?) {
                val list = r?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val conf = r?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)?.firstOrNull()
                log("Kết quả (+${SystemClock.elapsedRealtime() - tEnd} ms sau khi dứt lời, conf=$conf): ${list?.firstOrNull()}")
                st("Xong")
            }
            override fun onPartialResults(p: Bundle?) {}
            override fun onRmsChanged(v: Float) {}
            override fun onBufferReceived(b: ByteArray?) {}
            override fun onEvent(t: Int, p: Bundle?) {}
        })
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        recognizer!!.startListening(i)
    }

    override fun onDestroy() {
        tts?.shutdown(); recognizer?.destroy(); super.onDestroy()
    }
}
