package com.lapordab.app.core.utils

/**
 * Sealed class untuk menangani state dari operasi async
 *
 * Penggunaan di ViewModel:
 * ```
 * when (result) {
 *     is Resource.Loading -> showLoading()
 *     is Resource.Success -> showData(result.data)
 *     is Resource.Error -> showError(result.message)
 * }
 * ```
 */
sealed class Resource<out T> {

    /**
     * State saat sedang loading/memproses
     */
    data object Loading : Resource<Nothing>()

    /**
     * State saat berhasil dengan data
     * @param data Data hasil operasi
     */
    data class Success<T>(val data: T) : Resource<T>()

    /**
     * State saat terjadi error
     * @param message Pesan error
     * @param exception Exception yang terjadi (opsional)
     */
    data class Error(
        val message: String,
        val exception: Throwable? = null
    ) : Resource<Nothing>()

    /**
     * Helper untuk cek apakah sedang loading
     */
    val isLoading: Boolean get() = this is Loading

    /**
     * Helper untuk cek apakah berhasil
     */
    val isSuccess: Boolean get() = this is Success

    /**
     * Helper untuk cek apakah error
     */
    val isError: Boolean get() = this is Error

    /**
     * Ambil data jika Success, null jika bukan
     */
    fun getOrNull(): T? = (this as? Success)?.data

    /**
     * Ambil data jika Success, default value jika bukan
     */
    fun getOrDefault(default: @UnsafeVariance T): T = getOrNull() ?: default
}

/**
 * Extension function untuk mengubah Result<T> ke Resource<T>
 */
fun <T> Result<T>.toResource(): Resource<T> {
    return fold(
        onSuccess = { Resource.Success(it) },
        onFailure = { Resource.Error(it.message ?: "Unknown error", it) }
    )
}