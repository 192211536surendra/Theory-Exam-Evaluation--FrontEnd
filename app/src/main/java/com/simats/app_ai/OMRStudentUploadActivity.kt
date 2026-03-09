package com.simats.app_ai

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.simats.app_ai.models.EvaluateOMRRequest
import com.simats.app_ai.remote.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.launch
import java.util.Locale

class OMRStudentUploadActivity : AppCompatActivity() {

    private val selectedUris = mutableListOf<Uri>()
    private var expectedStudentCount = 0
    private var examId: Int = -1
    private var examName: String? = null
    
    private lateinit var etStudentCount: EditText
    private lateinit var summaryCard: CardView
    private lateinit var tvSelectionSummary: TextView
    
    private lateinit var filesContainer: LinearLayout
    private lateinit var selectedFilesCard: CardView
    private lateinit var uploadCard: CardView
    private lateinit var filesCountText: TextView
    private lateinit var uploadButton: AppCompatButton
    private lateinit var clearAllButton: AppCompatButton
    
    // Success state views
    private lateinit var successCard: CardView
    private lateinit var uploadedFilesCard: CardView
    private lateinit var uploadedFilesContainer: LinearLayout
    private lateinit var startEvaluationButton: AppCompatButton
    private lateinit var successUploadCount: TextView
    private lateinit var uploadedFilesTitle: TextView

    private val selectFilesLauncher = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            if (uris.size > 150) {
                Toast.makeText(this, "Max 150 sheets allowed at a time", Toast.LENGTH_LONG).show()
                return@registerForActivityResult
            }
            selectedUris.addAll(uris)
            updateUI()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_omr_student_upload)

        examId = intent.getIntExtra("EXAM_ID", -1)
        examName = intent.getStringExtra("EXAM_NAME") ?: "Sample Exam"

        // Initialize views
        etStudentCount = findViewById(R.id.et_student_count)
        summaryCard = findViewById(R.id.summary_card)
        tvSelectionSummary = findViewById(R.id.tv_selection_summary)
        
        filesContainer = findViewById(R.id.files_container)
        selectedFilesCard = findViewById(R.id.selected_files_card)
        uploadCard = findViewById(R.id.upload_card)
        filesCountText = findViewById(R.id.files_selected_count)
        uploadButton = findViewById(R.id.upload_button)
        clearAllButton = findViewById(R.id.clear_all_button)
        
        successCard = findViewById(R.id.success_card)
        uploadedFilesCard = findViewById(R.id.uploaded_files_card)
        uploadedFilesContainer = findViewById(R.id.uploaded_files_container)
        startEvaluationButton = findViewById(R.id.start_evaluation_button)
        successUploadCount = findViewById(R.id.success_upload_count)
        uploadedFilesTitle = findViewById(R.id.uploaded_files_title)

        findViewById<TextView>(R.id.exam_name_subtitle).text = examName

        findViewById<ImageView>(R.id.back_button).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        etStudentCount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                expectedStudentCount = s.toString().toIntOrNull() ?: 0
                if (expectedStudentCount > 150) {
                    etStudentCount.error = "Max 150 students allowed"
                }
                updateUI()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        uploadCard.setOnClickListener {
            selectFilesLauncher.launch(arrayOf("image/*", "application/pdf"))
        }

        findViewById<TextView>(R.id.add_more_text).setOnClickListener {
            selectFilesLauncher.launch(arrayOf("image/*", "application/pdf"))
        }

        clearAllButton.setOnClickListener {
            selectedUris.clear()
            updateUI()
        }

        uploadButton.setOnClickListener {
            if (selectedUris.size != expectedStudentCount) {
                Toast.makeText(this, "Selected files (${selectedUris.size}) must match expected students ($expectedStudentCount)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            uploadFilesToBackend()
        }

        startEvaluationButton.setOnClickListener {
            evaluateOMRSheets()
        }
        
        updateUI()
    }

    private fun uploadFilesToBackend() {
        val token = UserRepository.authToken ?: return
        val examIdBody = examId.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        
        val multipartFiles = selectedUris.mapNotNull { uri ->
            try {
                val inputStream = contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()
                
                if (bytes != null) {
                    val fileName = getFileName(uri)
                    val requestFile = bytes.toRequestBody("multipart/form-data".toMediaTypeOrNull())
                    MultipartBody.Part.createFormData("sheets", fileName, requestFile)
                } else null
            } catch (e: Exception) {
                null
            }
        }

        if (multipartFiles.isEmpty()) {
            Toast.makeText(this, "Failed to read files", Toast.LENGTH_SHORT).show()
            return
        }

        uploadButton.isEnabled = false
        uploadButton.text = "Uploading..."

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.uploadOMRSheets(token, examIdBody, multipartFiles)
                if (response.isSuccessful) {
                    Toast.makeText(this@OMRStudentUploadActivity, "Upload Successful", Toast.LENGTH_SHORT).show()
                    showSuccessState()
                } else {
                    Toast.makeText(this@OMRStudentUploadActivity, "Upload failed: ${response.code()}", Toast.LENGTH_SHORT).show()
                    updateUI()
                }
            } catch (e: Exception) {
                Toast.makeText(this@OMRStudentUploadActivity, "Connection error", Toast.LENGTH_SHORT).show()
                updateUI()
            }
        }
    }

    private fun evaluateOMRSheets() {
        val token = UserRepository.authToken ?: return
        val request = EvaluateOMRRequest(examId)

        startEvaluationButton.isEnabled = false
        startEvaluationButton.text = "Evaluating..."

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.evaluateOMR(token, request)
                if (response.isSuccessful) {
                    val intent = Intent(this@OMRStudentUploadActivity, OMREvaluationCompletedActivity::class.java)
                    intent.putExtra("EXAM_ID", examId)
                    intent.putExtra("EXAM_NAME", examName)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@OMRStudentUploadActivity, "Evaluation failed", Toast.LENGTH_SHORT).show()
                    startEvaluationButton.isEnabled = true
                    startEvaluationButton.text = "Start OMR Evaluation"
                }
            } catch (e: Exception) {
                Toast.makeText(this@OMRStudentUploadActivity, "Connection error", Toast.LENGTH_SHORT).show()
                startEvaluationButton.isEnabled = true
                startEvaluationButton.text = "Start OMR Evaluation"
            }
        }
    }

    private fun getFileName(uri: Uri): String {
        var name = "file_${System.currentTimeMillis()}"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex != -1) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }

    private fun showSuccessState() {
        uploadCard.visibility = View.GONE
        selectedFilesCard.visibility = View.GONE
        uploadButton.visibility = View.GONE
        clearAllButton.visibility = View.GONE
        summaryCard.visibility = View.GONE
        
        successCard.visibility = View.VISIBLE
        uploadedFilesCard.visibility = View.VISIBLE
        startEvaluationButton.visibility = View.VISIBLE
        
        successUploadCount.text = "${selectedUris.size} OMR sheets uploaded"
        uploadedFilesTitle.text = "UPLOADED FILES (${selectedUris.size})"
        
        uploadedFilesContainer.removeAllViews()
        for (uri in selectedUris) {
            addUploadedFileView(uri)
        }
    }

    private fun addUploadedFileView(uri: Uri) {
        val fileView = LayoutInflater.from(this).inflate(R.layout.item_selected_file, uploadedFilesContainer, false)
        
        val fileNameText = fileView.findViewById<TextView>(R.id.file_name)
        val fileSizeText = fileView.findViewById<TextView>(R.id.file_size)
        val removeButton = fileView.findViewById<ImageView>(R.id.remove_file)
        val iconContainer = fileView.findViewById<CardView>(R.id.file_icon_container)
        val icon = iconContainer.getChildAt(0) as ImageView

        val (name, _) = getFileNameAndSize(uri)
        fileNameText.text = name
        fileSizeText.visibility = View.GONE 
        
        icon.setImageResource(android.R.drawable.checkbox_on_background)
        icon.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_green_dark))
        iconContainer.setCardBackgroundColor(Color.TRANSPARENT)
        
        removeButton.visibility = View.GONE

        uploadedFilesContainer.addView(fileView)
    }

    private fun updateUI() {
        successCard.visibility = View.GONE
        uploadedFilesCard.visibility = View.GONE
        startEvaluationButton.visibility = View.GONE

        if (expectedStudentCount > 0 || selectedUris.isNotEmpty()) {
            summaryCard.visibility = View.VISIBLE
            tvSelectionSummary.text = "Selected: ${selectedUris.size} / Expected: $expectedStudentCount"
            
            if (selectedUris.size == expectedStudentCount && expectedStudentCount > 0) {
                summaryCard.setCardBackgroundColor(Color.parseColor("#E8F5E9"))
                tvSelectionSummary.setTextColor(Color.parseColor("#2E7D32"))
                uploadButton.isEnabled = true
                uploadButton.alpha = 1.0f
            } else {
                summaryCard.setCardBackgroundColor(Color.parseColor("#FFF3E0"))
                tvSelectionSummary.setTextColor(Color.parseColor("#E65100"))
                uploadButton.isEnabled = false
                uploadButton.alpha = 0.5f
            }
        } else {
            summaryCard.visibility = View.GONE
        }

        if (selectedUris.isEmpty()) {
            selectedFilesCard.visibility = View.GONE
            uploadButton.visibility = View.GONE
            clearAllButton.visibility = View.GONE
            uploadCard.visibility = View.VISIBLE
        } else {
            selectedFilesCard.visibility = View.VISIBLE
            uploadButton.visibility = View.VISIBLE
            clearAllButton.visibility = View.VISIBLE
            uploadCard.visibility = View.GONE

            filesCountText.text = "${selectedUris.size} files selected"
            uploadButton.text = "Upload ${selectedUris.size} Files"

            filesContainer.removeAllViews()
            for (uri in selectedUris) {
                addFileView(uri)
            }
        }
    }

    private fun addFileView(uri: Uri) {
        val fileView = LayoutInflater.from(this).inflate(R.layout.item_selected_file, filesContainer, false)
        
        val fileNameText = fileView.findViewById<TextView>(R.id.file_name)
        val fileSizeText = fileView.findViewById<TextView>(R.id.file_size)
        val removeButton = fileView.findViewById<ImageView>(R.id.remove_file)

        val (name, size) = getFileNameAndSize(uri)
        fileNameText.text = name
        fileSizeText.text = size

        removeButton.setOnClickListener {
            selectedUris.remove(uri)
            updateUI()
        }

        filesContainer.addView(fileView)
    }

    private fun getFileNameAndSize(uri: Uri): Pair<String, String> {
        var name = "Unknown"
        var size = ""
        try {
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) name = cursor.getString(nameIndex)
                    if (sizeIndex != -1) {
                        val sizeBytes = cursor.getLong(sizeIndex)
                        size = formatFileSize(sizeBytes)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return Pair(name, size)
    }

    private fun formatFileSize(size: Long): String {
        if (size <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB")
        val digitGroups = (Math.log10(size.toDouble()) / Math.log10(1024.0)).toInt()
        return String.format(Locale.getDefault(), "%.2f %s", size / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups])
    }
}
