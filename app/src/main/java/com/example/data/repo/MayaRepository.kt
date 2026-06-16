package com.example.data.repo

import com.example.data.db.MessageDao
import com.example.data.db.TaskDao
import com.example.data.db.NoteDao
import com.example.data.model.MessageEntity
import com.example.data.model.TaskEntity
import com.example.data.model.NoteEntity
import kotlinx.coroutines.flow.Flow

class MayaRepository(
    private val messageDao: MessageDao,
    private val taskDao: TaskDao,
    private val noteDao: NoteDao
) {
    val allMessagesFlow: Flow<List<MessageEntity>> = messageDao.getAllMessagesFlow()
    val allTasksFlow: Flow<List<TaskEntity>> = taskDao.getAllTasksFlow()
    val allNotesFlow: Flow<List<NoteEntity>> = noteDao.getAllNotesFlow()

    suspend fun insertMessage(message: MessageEntity) {
        messageDao.insertMessage(message)
    }

    suspend fun clearConversation() {
        messageDao.clearAllMessages()
    }

    suspend fun insertTask(task: TaskEntity) {
        taskDao.insertTask(task)
    }

    suspend fun updateTask(task: TaskEntity) {
        taskDao.updateTask(task)
    }

    suspend fun deleteTaskById(id: Long) {
        taskDao.deleteTaskById(id)
    }

    suspend fun insertNote(note: NoteEntity) {
        noteDao.insertNote(note)
    }

    suspend fun deleteNoteById(id: Long) {
        noteDao.deleteNoteById(id)
    }
}
