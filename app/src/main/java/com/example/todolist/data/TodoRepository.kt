package com.example.todolist.data


import com.example.todolist.domain.Todo
import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    fun getAll(userId: String): Flow<List<Todo>>
    suspend fun getBy(id: Int, userId: String): Todo?
    suspend fun insert(todo: Todo)
    suspend fun update(todo: Todo)
    suspend fun delete(todo: Todo)

}