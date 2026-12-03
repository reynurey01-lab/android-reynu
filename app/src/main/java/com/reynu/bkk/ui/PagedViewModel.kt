package com.reynu.bkk.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reynu.bkk.data.ApiClient
import com.reynu.bkk.data.Berita
import com.reynu.bkk.data.ListResponse
import com.reynu.bkk.data.Lowongan
import com.reynu.bkk.data.Perusahaan
import com.reynu.bkk.util.ApiError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.launch

abstract class PagedViewModel<T> : ViewModel() {

    private val _items = MutableLiveData<List<T>>(emptyList())
    val items: LiveData<List<T>> = _items

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _loadingMore = MutableLiveData(false)
    val  loadingMore: LiveData<Boolean> = _loadingMore

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    var query: String? = null
    var type: String? = null

    private var started = false
    private var page = 0
    private var totalPages = 1
    private var job: Job? = null
    private var requestId = 0

    protected abstract suspend fun fetch(page: Int, perPage: Int): ListResponse<T>

    fun loadInitial() {
        if (started) return
        started = true
        refresh()
    }

    fun refresh(clear: Boolean = false) {
        started = true
        job?.cancel()
        page = 0
        totalPages = 1
        _loadingMore.value = false
        if (clear) _items.value = emptyList()
        load()
    }

    fun loadMore() {
        if (_loading.value == true || _loadingMore.value == true) return
        if (page == 0 || page >= totalPages) return
        load()
    }

    fun clearError() {
        _error.value = null
    }

    private fun load() {
        val next = page + 1
        val thisRequestId = ++requestId
        if (next == 1) _loading.value = true else _loadingMore.value = true
        _error.value = null
        job = viewModelScope.launch {
            try {
                val res = fetch(next, PER_PAGE)
                page = res.meta?.page ?: next
                totalPages = res.meta?.totalPages ?: 1
                val baru = res.data.orEmpty()
                _items.value = if (next == 1) baru else _items.value.orEmpty() + baru
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = ApiError.message(e)
            } finally {
                // Request lama yang dibatalkan saat refresh jangan mengubah
                // indikator loading milik request terbaru.
                if (thisRequestId == requestId) {
                    _loading.value = false
                    _loadingMore.value = false
                }
            }
        }
    }

    companion object {
        const val  PER_PAGE = 10
    }
}

private fun String?.orNullifBlank(): String? = this?.trim()?.takeIf { it.isNotEmpty() }

class JobsviewModel : PagedViewModel<Lowongan>() {
    override suspend fun fetch(page: Int, perPage: Int) =
        ApiClient.api.jobs(page, perPage, query.orNullifBlank(), type.orNullifBlank())

}

class NewsViewModel : PagedViewModel<Berita>() {
    override suspend fun fetch(page: Int, perPage: Int) =
        ApiClient.api.news(page, perPage, query.orNullifBlank())
}

class CompaniesViewModel : PagedViewModel<Perusahaan>() {
    override suspend fun fetch(page: Int, perPage : Int) =
        ApiClient.api.companies(page, perPage, query.orNullifBlank())
}
