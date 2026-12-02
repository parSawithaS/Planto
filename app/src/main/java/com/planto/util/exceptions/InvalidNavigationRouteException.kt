package com.planto.util.exceptions

class InvalidNavigationRouteException : Exception() {
    override val message: String?
        get() = "The given navigation route doesn't exist."
}