package com.avencode.android.data.chat

data class ChatAttachment(
    val displayName: String,
    val mimeType: String,
    val base64Data: String? = null,
    val extractedText: String? = null,
    val isImage: Boolean = false,
    val sizeBytes: Long = 0L,
    val localFilePath: String? = null
)
