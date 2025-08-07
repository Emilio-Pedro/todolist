package com.example.todolist.data

import com.example.todolist.domain.Todo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TodoRepositoryImpl(
    private val todoDao: TodoDao
) : TodoRepository {

    override fun getAll(userId: String): Flow<List<Todo>> {
        return todoDao.getAll(userId).map { entities ->
            entities.map { entity ->
                Todo(
                    id = entity.id,
                    userId = entity.userId,
                    title = entity.title,
                    description = entity.description,
                    isCompleted = entity.isCompleted,
                )
            }
        }
    }

    override suspend fun getBy(id: Int, userId: String): Todo? {
        val entity = todoDao.getById(id, userId)
        return entity?.let {
            Todo(
                id = it.id,
                userId = it.userId,
                title = it.title,
                description = it.description,
                isCompleted = it.isCompleted,
            )
        }
    }

    override suspend fun insert(todo: Todo) {
        val entity = TodoEntity(
            id = todo.id,
            userId = todo.userId,
            title = todo.title,
            description = todo.description,
            isCompleted = todo.isCompleted
        )
        todoDao.insert(entity)
    }

    override suspend fun update(todo: Todo) {
        val entity = TodoEntity(
            id = todo.id,
            userId = todo.userId,
            title = todo.title,
            description = todo.description,
            isCompleted = todo.isCompleted
        )
        todoDao.update(entity)
    }

    override suspend fun delete(todo: Todo) {
        val entity = TodoEntity(
            id = todo.id,
            userId = todo.userId,
            title = todo.title,
            description = todo.description,
            isCompleted = todo.isCompleted
        )
        todoDao.delete(entity)
    }
}