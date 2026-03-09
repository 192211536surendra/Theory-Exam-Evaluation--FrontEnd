package com.simats.app_ai

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class TheoryEvaluationSetupActivity : AppCompatActivity() {

    private var isQuestionPaperUploaded = false
    private var isModelAnswerUploaded = false
    private var studentSheetsCount = 0
    private var expectedStudentCount = 0

    private var examId: Int = -1
    private var examName: String? = null
    private var courseCode: String? = null

    private var qpUri: Uri? = null
    private var maUri: Uri? = null
    private val saUris = mutableListOf<Uri>()

    private lateinit var etStudentCount: EditText
    private lateinit var qpStatusText: TextView
    private lateinit var maStatusText: TextView
    private lateinit var saStatusText: TextView
    private lateinit var startButton: Button
    
    private lateinit var summaryCard: CardView
    private lateinit var tvSelectionSummary: TextView
    
    private lateinit var progressLayout: LinearLayout
    private lateinit var progressStatus: TextView
    private lateinit var progressBar: ProgressBar

    private val qpPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            qpUri = it
            isQuestionPaperUploaded = true
            updateCardUI(findViewById(R.id.upload_question_paper_card), "Question Paper Selected")
            updateUIState()
        }
    }

    private val maPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            maUri = it
            isModelAnswerUploaded = true
            updateCardUI(findViewById(R.id.upload_model_answer_card), "Model Answer Selected")
            updateUIState()
        }
    }

    private val saPicker = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri>? ->
        if (!uris.isNullOrEmpty()) {
            if (uris.size > 150) {
                Toast.makeText(this, "Max 150 sheets allowed at a time", Toast.LENGTH_LONG).show()
                return@registerForActivityResult
            }
            saUris.clear()
            saUris.addAll(uris)
            studentSheetsCount = uris.size
            updateCardUI(findViewById(R.id.upload_student_sheets_card), "$studentSheetsCount sheets selected")
            updateUIState()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_theory_evaluation_setup)

        examId = intent.getIntExtra("EXAM_ID", -1)
        examName = intent.getStringExtra("EXAM_NAME")
        courseCode = intent.getStringExtra("COURSE_CODE")

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        findViewById<TextView>(R.id.tv_exam_details).text = "Exam: $examName ($courseCode)"

        etStudentCount = findViewById(R.id.et_student_count)
        qpStatusText = findViewById(R.id.qp_status_text)
        maStatusText = findViewById(R.id.ma_status_text)
        saStatusText = findViewById(R.id.sa_status_text)
        startButton = findViewById(R.id.start_evaluation_button)
        
        summaryCard = findViewById(R.id.summary_card)
        tvSelectionSummary = findViewById(R.id.tv_selection_summary)
        
        progressLayout = findViewById(R.id.evaluation_progress_layout)
        progressStatus = findViewById(R.id.tv_progress_status)
        progressBar = findViewById(R.id.evaluation_progress_bar)

        etStudentCount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                expectedStudentCount = s.toString().toIntOrNull() ?: 0
                if (expectedStudentCount > 150) {
                    etStudentCount.error = "Max 150 students allowed"
                }
                updateUIState()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<CardView>(R.id.upload_question_paper_card).setOnClickListener {
            qpPicker.launch("application/pdf")
        }

        findViewById<CardView>(R.id.upload_model_answer_card).setOnClickListener {
            maPicker.launch("application/pdf")
        }

        findViewById<CardView>(R.id.upload_student_sheets_card).setOnClickListener {
            saPicker.launch("application/pdf")
        }

        startButton.setOnClickListener {
            if (studentSheetsCount != expectedStudentCount) {
                Toast.makeText(this, "Uploaded files ($studentSheetsCount) must match expected students ($expectedStudentCount)", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            uploadAndStartEvaluation()
        }

        updateUIState()
    }

    private fun updateCardUI(card: CardView, status: String) {
        val layout = card.getChildAt(0) as LinearLayout
        val iconCard = layout.getChildAt(0) as CardView
        val icon = iconCard.getChildAt(0) as ImageView
        val statusText = layout.getChildAt(2) as TextView

        icon.setImageResource(android.R.drawable.checkbox_on_background)
        icon.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, android.R.color.holo_green_dark))
        iconCard.setCardBackgroundColor(Color.parseColor("#E8F5E9"))
        statusText.text = status
        statusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
    }

    private fun updateUIState() {
        if (expectedStudentCount > 0 || studentSheetsCount > 0) {
            summaryCard.visibility = View.VISIBLE
            tvSelectionSummary.text = "Selected: $studentSheetsCount / Expected: $expectedStudentCount"
            
            if (studentSheetsCount == calendarExamCount(studentSheetsCount, expectedStudentCount)) {
                summaryCard.setCardBackgroundColor(Color.parseColor("#E8F5E9"))
                tvSelectionSummary.setTextColor(Color.parseColor("#2E7D32"))
            } else {
                summaryCard.setCardBackgroundColor(Color.parseColor("#FFF3E0"))
                tvSelectionSummary.setTextColor(Color.parseColor("#E65100"))
            }
        } else {
            summaryCard.visibility = View.GONE
        }

        val isValid = isQuestionPaperUploaded && 
                      isModelAnswerUploaded && 
                      studentSheetsCount > 0 && 
                      expectedStudentCount > 0 && 
                      studentSheetsCount == expectedStudentCount &&
                      expectedStudentCount <= 150

        startButton.isEnabled = isValid
        startButton.alpha = if (isValid) 1.0f else 0.5f
    }

    private fun calendarExamCount(actual: Int, expected: Int): Int {
        return if (actual == expected) actual else -1
    }

    private fun uploadAndStartEvaluation() {
        val token = UserRepository.authToken ?: return
        startButton.visibility = View.GONE
        progressLayout.visibility = View.VISIBLE
        progressStatus.text = "Preparing files for upload..."
        progressBar.isIndeterminate = true

        lifecycleScope.launch {
            try {
                // 1. Upload Question Paper and Model Answer (Answer Key)
                val qpPart = qpUri?.let { uriToMultipartBodyPart(it, "question_paper") }
                val maPart = maUri?.let { uriToMultipartBodyPart(it, "answer_key") }

                val fileResponse = RetrofitClient.apiService.uploadTheoryFiles(token, examId, maPart, qpPart)
                if (!fileResponse.isSuccessful) {
                    throw Exception("Failed to upload exam files: ${fileResponse.message()}")
                }

                // 2. Upload Student Answer Sheets
                progressStatus.text = "Uploading student answer sheets..."
                val sheetParts = saUris.map { uriToMultipartBodyPart(it, "files")!! }
                val sheetResponse = RetrofitClient.apiService.uploadTheorySheets(token, examId, sheetParts)
                if (!sheetResponse.isSuccessful) {
                    throw Exception("Failed to upload answer sheets: ${sheetResponse.message()}")
                }

                // 3. Start Evaluation
                progressStatus.text = "Starting AI Evaluation..."
                val evalResponse = RetrofitClient.apiService.evaluateTheoryBulk(token, examId)
                if (evalResponse.isSuccessful) {
                    val result = evalResponse.body()
                    Toast.makeText(this@TheoryEvaluationSetupActivity, "Evaluation started! Success: ${result?.evaluatedSuccessfully}, Failed: ${result?.failed}", Toast.LENGTH_LONG).show()
                    
                    val intent = Intent(this@TheoryEvaluationSetupActivity, TheoryExamResultsActivity::class.java)
                    intent.putExtra("EXAM_ID", examId)
                    startActivity(intent)
                    finish()
                } else {
                    throw Exception("Evaluation request failed: ${evalResponse.message()}")
                }

            } catch (e: Exception) {
                progressLayout.visibility = View.GONE
                startButton.visibility = View.VISIBLE
                Toast.makeText(this@TheoryEvaluationSetupActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun uriToMultipartBodyPart(uri: Uri, partName: String): MultipartBody.Part? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()
            
            if (bytes != null) {
                val fileName = getFileName(uri)
                val requestFile = bytes.toRequestBody("application/pdf".toMediaTypeOrNull())
                MultipartBody.Part.createFormData(partName, fileName, requestFile)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun getFileName(uri: Uri): String {
        var name = "file_${System.currentTimeMillis()}.pdf"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex != -1) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }
}
