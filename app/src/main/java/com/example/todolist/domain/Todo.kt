package com.example.todolist.domain

data class Todo(
    val id: Int,
    val title:String,
    val description:String?,
    val isCompleted:Boolean,
    val userId: String
)

//fake objects

val todo1 = Todo(
    id = 1,
    title ="Todo",
    description = "description todo1",
    isCompleted = false,
    userId = "teste@gmail.com"
)
val todo2 = Todo(
    id = 2,
    title = "Todo2",
    description = "description todo2",
    isCompleted = true,
    userId = "teste2@gmail.com"

)
val todo3 = Todo(
    id = 3,
    title = "todo3",
    description = "description todo3",
    isCompleted = false,
    userId = "teste3@gmail.com"
)