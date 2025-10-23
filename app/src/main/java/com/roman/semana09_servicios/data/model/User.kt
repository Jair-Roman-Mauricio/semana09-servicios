package com.roman.semana09_servicios.data.model


data class User (
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String,
    val website: String,
    val company: Company = Company()
)

data class Company(
    val name: String = "",
    val catchPhrase: String = ""
)