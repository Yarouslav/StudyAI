package com.example.studyai.data

class HistoryRepository(
    private val dao: HistoryDao
) {

    val history = dao.getAll()

    suspend fun insert(item: HistoryEntity): Long {
        return dao.insert(item)
    }

    suspend fun getById(id: Long): HistoryEntity? {
        return dao.getById(id)
    }

    suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }

    suspend fun deleteAll() {
        dao.deleteAll()
    }
}