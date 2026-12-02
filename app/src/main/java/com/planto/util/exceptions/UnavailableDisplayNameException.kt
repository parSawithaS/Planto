package com.planto.util.exceptions

class UnavailableDisplayNameException : Exception() {
    override val message: String?
        get() = "The given screen doesn't have a display name"
}