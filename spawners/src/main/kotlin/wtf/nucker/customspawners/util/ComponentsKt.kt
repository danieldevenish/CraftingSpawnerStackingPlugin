package wtf.nucker.customspawners.util

import net.kyori.adventure.text.Component

object ComponentsKt {
	fun Component.replaceLiteral(literalMatch: String, replacement: String): Component {
		return replaceText { it.matchLiteral(literalMatch).replacement(replacement) }
	}

	fun Component.replaceLiteral(literalMatch: String, replacement: Any) = replaceLiteral(literalMatch, replacement.toString())

	fun Component.placeholder(placeholder: String, value: String) = replaceLiteral("%$placeholder%", value)

	fun Component.placeholder(placeholder: String, value: Any) = replaceLiteral("%$placeholder%", value)
}