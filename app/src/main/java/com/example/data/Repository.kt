package com.example.data

import kotlinx.coroutines.flow.Flow

class CalculatorRepository(
    private val calculationDao: CalculationDao,
    private val studyNoteDao: StudyNoteDao
) {
    val allHistory: Flow<List<CalculationHistory>> = calculationDao.getAllHistory()
    val allStudyNotes: Flow<List<AiStudyNote>> = studyNoteDao.getAllNotes()

    suspend fun insertCalculation(history: CalculationHistory) {
         calculationDao.insertCalculation(history)
    }

    suspend fun deleteHistoryItem(id: Int) {
        calculationDao.deleteHistoryItem(id)
    }

    suspend fun clearHistory() {
        calculationDao.clearAllHistory()
    }

    suspend fun insertStudyNote(note: AiStudyNote) {
        studyNoteDao.insertNote(note)
    }

    suspend fun deleteStudyNote(id: Int) {
        studyNoteDao.deleteNoteItem(id)
    }

    suspend fun clearStudyNotes() {
        studyNoteDao.clearAllNotes()
    }
}
