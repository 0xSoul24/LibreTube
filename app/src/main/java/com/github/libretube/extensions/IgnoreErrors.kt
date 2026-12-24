package com.github.libretube.extensions

/**
 * Run the [block] and ignore anything it throws, for actions that are allowed to fail.
 */
inline fun ignoreErrors(block: () -> Unit) {
    try {
        block()
    } catch (_: Throwable) {
    }
}
