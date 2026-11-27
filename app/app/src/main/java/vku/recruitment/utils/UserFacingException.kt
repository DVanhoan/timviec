package vku.recruitment.utils

/** A failure whose message for the user is already known; BaseViewModel shows [text] as is. */
class UserFacingException(val text: UiText) : Exception(text.toString())
