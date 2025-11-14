package com.example.smartcitizenconnect.network.interceptor

import com.example.smartcitizenconnect.data.model.UploadProgress
import com.example.smartcitizenconnect.data.model.UploadProgressCallback
import okhttp3.*
import okio.*
import java.io.IOException

/**
 * OkHttp interceptor for tracking upload progress
 */
class ProgressInterceptor(
    private val progressCallback: UploadProgressCallback? = null
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // Only track progress for multipart requests
        if (originalRequest.body is MultipartBody) {
            val progressRequestBody = ProgressRequestBody(
                originalRequest.body as MultipartBody,
                progressCallback
            )
            
            val newRequest = originalRequest.newBuilder()
                .method(originalRequest.method, progressRequestBody)
                .build()
            
            return chain.proceed(newRequest)
        }
        
        return chain.proceed(originalRequest)
    }
}

/**
 * Custom request body that tracks upload progress
 */
class ProgressRequestBody(
    private val multipartBody: MultipartBody,
    private val progressCallback: UploadProgressCallback?
) : RequestBody() {
    
    override fun contentType(): MediaType? = multipartBody.contentType()
    
    override fun contentLength(): Long = multipartBody.contentLength()
    
    override fun writeTo(sink: BufferedSink) {
        val countingSink = CountingSink(sink)
        val bufferedSink = countingSink.buffer()
        
        multipartBody.writeTo(bufferedSink)
        bufferedSink.flush()
    }
    
    private inner class CountingSink(delegate: Sink) : ForwardingSink(delegate) {
        private var bytesWritten = 0L
        private val contentLength = contentLength()
        
        override fun write(source: Buffer, byteCount: Long) {
            super.write(source, byteCount)
            bytesWritten += byteCount
            
            progressCallback?.onProgress(
                UploadProgress(
                    bytesUploaded = bytesWritten,
                    totalBytes = contentLength,
                    percentage = if (contentLength > 0) {
                        (bytesWritten.toFloat() / contentLength.toFloat()) * 100f
                    } else 0f
                )
            )
        }
    }
}



